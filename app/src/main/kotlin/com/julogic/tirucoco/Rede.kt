/*
 * Copyright 2026 JuLogic 404
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Tirucocô do Meio · Poop Outta Middle
 * Criado por JuLogic 404 · https://github.com/julogic404
 */

package com.julogic.tirucoco

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothServerSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WpsInfo
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pDevice
import android.net.wifi.p2p.WifiP2pInfo
import android.net.wifi.p2p.WifiP2pManager
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.concurrent.thread

/**
 * Ligação por linhas de texto sobre qualquer fluxo (Bluetooth RFCOMM ou socket TCP do Wi-Fi Direct).
 * As linhas recebidas antes de haver um handler ficam em fila, para não se perder nada entre ecrãs.
 */
class Ligacao(input: InputStream, private val output: OutputStream, private val fechador: () -> Unit) {
    private val main = Handler(Looper.getMainLooper())
    private val remetente = Executors.newSingleThreadExecutor()
    private val pendente = ArrayDeque<String>()
    private var handler: ((String) -> Unit)? = null
    @Volatile private var closed = false
    var aoFechar: () -> Unit = {}

    init {
        thread {
            try {
                val r = input.bufferedReader()
                while (true) {
                    val line = r.readLine() ?: break
                    main.post { handler?.invoke(line) ?: pendente.add(line) }
                }
            } catch (e: Exception) { /* ligação terminada */ }
            close()
        }
    }

    fun definirManipulador(h: ((String) -> Unit)?) {
        handler = h
        if (h != null) while (pendente.isNotEmpty()) h(pendente.removeFirst())
    }

    fun send(line: String) {
        if (closed) return
        remetente.execute { try { output.write((line + "\n").toByteArray()); output.flush() } catch (e: Exception) { close() } }
    }

    fun close() {
        if (closed) return
        closed = true
        remetente.execute { try { fechador() } catch (e: Exception) {} }   // depois de enviar o que estava em fila
        remetente.shutdown()
        main.post { aoFechar() }
    }
}

/** Sessão activa entre o lobby e o ecrã de jogo. */
object SessaoRede {
    var ligacao: Ligacao? = null
    var eAnfitriao = false
    var cleanup: (() -> Unit)? = null

    fun close() {
        ligacao?.send("BYE"); ligacao?.close(); ligacao = null
        cleanup?.invoke(); cleanup = null
    }
}

/** Bluetooth clássico (RFCOMM): o anfitrião escuta, o outro procura e liga. */
object GestorBluetooth {
    val UUID_JOGO: UUID = UUID.fromString("5b3f6f9e-7c1a-4a8e-9d55-7a6b0c1d2e3f")
    private val main = Handler(Looper.getMainLooper())

    /** Devolve a função para cancelar a espera. */
    @SuppressLint("MissingPermission")
    fun host(adapter: BluetoothAdapter, aoLigacao: (Ligacao) -> Unit, aoErro: (String) -> Unit): () -> Unit {
        var servidor: BluetoothServerSocket? = null
        thread {
            try {
                val srv = adapter.listenUsingInsecureRfcommWithServiceRecord("Tirucoco", UUID_JOGO)
                servidor = srv
                val s = srv.accept(); srv.close()
                val ligacao = Ligacao(s.inputStream, s.outputStream) { s.close() }
                main.post { aoLigacao(ligacao) }
            } catch (e: Exception) { main.post { aoErro(e.message ?: "Bluetooth") } }
        }
        return { try { servidor?.close() } catch (e: Exception) {} }
    }

    @SuppressLint("MissingPermission")
    fun connect(adapter: BluetoothAdapter, dev: BluetoothDevice, aoLigacao: (Ligacao) -> Unit, aoErro: (String) -> Unit) {
        thread {
            try {
                adapter.cancelDiscovery()
                val s = dev.createInsecureRfcommSocketToServiceRecord(UUID_JOGO)
                s.connect()
                val ligacao = Ligacao(s.inputStream, s.outputStream) { s.close() }
                main.post { aoLigacao(ligacao) }
            } catch (e: Exception) { main.post { aoErro(e.message ?: "Bluetooth") } }
        }
    }
}

/** Wi-Fi Direct: o anfitrião cria o grupo e abre um socket TCP; o outro descobre, liga ao grupo e depois ao socket. */
@SuppressLint("MissingPermission")
class WifiDireto(private val ctx: Context) {
    private val mgr = ctx.getSystemService(Context.WIFI_P2P_SERVICE) as WifiP2pManager
    private val ch = mgr.initialize(ctx, Looper.getMainLooper(), null)
    private val main = Handler(Looper.getMainLooper())
    private var registado = false
    private var aAnfitriar = false
    private var done = false
    private var servidor: ServerSocket? = null

    var aoPares: (List<WifiP2pDevice>) -> Unit = {}
    var aoLigacao: (Ligacao) -> Unit = {}
    var aoErro: (String) -> Unit = {}

    private fun listener(ok: () -> Unit = {}, fail: (Int) -> Unit = {}) = object : WifiP2pManager.ActionListener {
        override fun onSuccess() = ok()
        override fun onFailure(reason: Int) = fail(reason)
    }

    private val recetor = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            when (i.action) {
                WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION -> mgr.requestPeers(ch) { aoPares(it.deviceList.toList()) }
                WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION -> mgr.requestConnectionInfo(ch) { info -> aoLigar(info) }
            }
        }
    }

    fun register() {
        if (registado) return
        val f = IntentFilter().apply {
            addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION); addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION)
        }
        ContextCompat.registerReceiver(ctx, recetor, f, ContextCompat.RECEIVER_NOT_EXPORTED); registado = true
    }

    fun host() {
        aAnfitriar = true
        mgr.removeGroup(ch, listener({ createGroup() }, { createGroup() }))
    }

    private fun createGroup() {
        mgr.createGroup(ch, listener({ iniciarServidor() }, { aoErro("Wi-Fi Direct: erro $it") }))
    }

    private fun iniciarServidor() {
        thread {
            try {
                val srv = ServerSocket(PORTA); servidor = srv
                val s = srv.accept(); srv.close()
                done = true
                val ligacao = Ligacao(s.inputStream, s.outputStream) { s.close() }
                main.post { aoLigacao(ligacao) }
            } catch (e: Exception) { main.post { aoErro(e.message ?: "Wi-Fi Direct") } }
        }
    }

    fun discover() = mgr.discoverPeers(ch, listener({}, { aoErro("Wi-Fi Direct: erro $it (ative o Wi-Fi e a localização)") }))

    fun connect(dev: WifiP2pDevice) {
        val cfg = WifiP2pConfig().apply { deviceAddress = dev.deviceAddress; wps.setup = WpsInfo.PBC; groupOwnerIntent = 0 }
        mgr.connect(ch, cfg, listener({}, { aoErro("Wi-Fi Direct: não foi possível ligar ($it)") }))
    }

    private fun aoLigar(info: WifiP2pInfo) {
        if (aAnfitriar || done || !info.groupFormed || info.isGroupOwner) return
        val endereco = info.groupOwnerAddress ?: return
        done = true
        thread {
            var last: Exception? = null
            repeat(10) {
                try {
                    val s = Socket(); s.connect(InetSocketAddress(endereco, PORTA), 3000)
                    val ligacao = Ligacao(s.getInputStream(), s.getOutputStream()) { s.close() }
                    main.post { aoLigacao(ligacao) }
                    return@thread
                } catch (e: Exception) { last = e; Thread.sleep(700) }
            }
            main.post { aoErro(last?.message ?: "Wi-Fi Direct") }
        }
    }

    fun cleanup() {
        try { servidor?.close() } catch (e: Exception) {}
        try { mgr.stopPeerDiscovery(ch, null) } catch (e: Exception) {}
        try { mgr.removeGroup(ch, null) } catch (e: Exception) {}
        if (registado) { try { ctx.unregisterReceiver(recetor) } catch (e: Exception) {}; registado = false }
    }

    companion object { const val PORTA = 8988 }
}
