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

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.wifi.p2p.WifiP2pDevice
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/** Lobby do multijogador offline: escolher Bluetooth ou Wi-Fi Direct, depois iniciar ou procurar partida. */
@SuppressLint("MissingPermission")
class AtividadeOnline : AppCompatActivity() {
    private lateinit var col: LinearLayout
    private var kind = 0                         // 0 = Bluetooth, 1 = Wi-Fi Direct
    private var entregue = false
    private var cancelarAnfitriao: (() -> Unit)? = null
    private var wifi: WifiDireto? = null
    private var recetorBt: BroadcastReceiver? = null
    private var aposPermissao: (() -> Unit)? = null
    private var status: TextView? = null
    private var caixaLista: LinearLayout? = null
    private val found = LinkedHashMap<String, Any>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        col = Visual.screen(this, Visual.t("Cada um no seu dispositivo", "Each on their own device"))
        passoTipo()
    }

    private fun clear(title: String, hint: String) {
        col.removeAllViews()
        col.addView(Visual.text(this, title, 18f, Visual.OURO, true))
        col.addView(Visual.text(this, hint, 13f, Visual.SUAVE).apply { setPadding(0, Visual.dp(this@AtividadeOnline, 6), 0, Visual.dp(this@AtividadeOnline, 10)) })
    }

    private fun passoTipo() {
        clear(Visual.t("Como querem ligar?", "How do you want to connect?"),
            Visual.t("Funciona sem internet e sem servidores. Os dois dispositivos devem estar perto um do outro.", "Works without internet or servers. Keep both devices close."))
        col.addView(Visual.botaoMenu(this, "Bluetooth", R.drawable.ic_bluetooth, true, 48) { kind = 0; passoPapel() }, Visual.lp(this, 8))
        col.addView(Visual.botaoMenu(this, "Wi-Fi Direct", R.drawable.ic_wifi, false, 48) { kind = 1; passoPapel() }, Visual.lp(this, 10))
    }

    private fun passoPapel() {
        pararTudo()
        clear(if (kind == 0) "Bluetooth" else "Wi-Fi Direct",
            Visual.t("Um jogador inicia a partida e o outro procura-a.", "One player starts the match and the other searches for it."))
        col.addView(Visual.botaoMenu(this, Visual.t("Iniciar partida", "Start match"), R.drawable.ic_jogar, true, 48) { comPermissoes { passoAnfitriao() } }, Visual.lp(this, 8))
        col.addView(Visual.botaoMenu(this, Visual.t("Procurar partidas", "Find matches"), R.drawable.ic_pessoas, false, 48) { comPermissoes { passoProcura() } }, Visual.lp(this, 10))
    }

    // ---------------------------------------------------------------- permissões
    private fun needed(): Array<String> = if (kind == 0) {
        if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
        else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    } else {
        if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES) else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun comPermissoes(go: () -> Unit) {
        val miss = needed().filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (miss.isEmpty()) go() else { aposPermissao = go; ActivityCompat.requestPermissions(this, miss.toTypedArray(), 77) }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != 77) return
        if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) aposPermissao?.invoke()
        else Toast.makeText(this, Visual.t("São precisas as permissões de dispositivos próximos.", "Nearby devices permissions are required."), Toast.LENGTH_LONG).show()
        aposPermissao = null
    }

    private fun adaptadorBt(): BluetoothAdapter? {
        val ad = (getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
        if (ad == null) { Toast.makeText(this, Visual.t("Este dispositivo não tem Bluetooth.", "This device has no Bluetooth."), Toast.LENGTH_LONG).show(); return null }
        if (!ad.isEnabled) {
            Toast.makeText(this, Visual.t("Ative o Bluetooth e tente de novo.", "Turn Bluetooth on and try again."), Toast.LENGTH_LONG).show()
            startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)); return null
        }
        return ad
    }

    // ---------------------------------------------------------------- anfitrião
    private fun passoAnfitriao() {
        if (kind == 0) { val ad = adaptadorBt() ?: return; ecraAnfitriao(); anfitriaoBt(ad) } else { ecraAnfitriao(); anfitriaoWifi() }
    }

    private fun ecraAnfitriao() {
        clear(Visual.t("A aguardar adversário…", "Waiting for opponent…"),
            if (kind == 0) Visual.t("O outro jogador deve escolher «Procurar partidas». Aceite o pedido para ficar visível.", "The other player must choose “Find matches”. Accept the request to become visible.")
            else Visual.t("O outro jogador deve escolher «Procurar partidas». Aceite o convite de ligação quando aparecer.", "The other player must choose “Find matches”. Accept the connection invitation when it appears."))
        status = Visual.text(this, Visual.t("A preparar…", "Preparing…"), 13f, Visual.CYAN, true)
        col.addView(status)
        col.addView(Visual.botaoMenu(this, Visual.t("Cancelar", "Cancel"), R.drawable.ic_fechar, false, 44, false) { passoPapel() }, Visual.lp(this, 16))
    }

    private fun anfitriaoBt(ad: BluetoothAdapter) {
        startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 180))
        cancelarAnfitriao = GestorBluetooth.host(ad, { connected(it, true) }, { status?.text = it })
        status?.text = Visual.t("Visível por 3 minutos…", "Visible for 3 minutes…")
    }

    private fun anfitriaoWifi() {
        val w = WifiDireto(this); wifi = w
        w.aoLigacao = { connected(it, true) }; w.aoErro = { status?.text = it }
        w.register(); w.host()
        status?.text = Visual.t("Grupo Wi-Fi Direct criado. A aguardar…", "Wi-Fi Direct group created. Waiting…")
    }

    // ---------------------------------------------------------------- procurar
    private fun passoProcura() {
        clear(Visual.t("Partidas encontradas", "Matches found"), Visual.t("Toque no dispositivo do jogador que iniciou a partida.", "Tap the device of the player who started the match."))
        status = Visual.text(this, Visual.t("A procurar…", "Searching…"), 13f, Visual.CYAN, true)
        col.addView(status)
        caixaLista = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(caixaLista, Visual.lp(this, 10))
        col.addView(Visual.botaoMenu(this, Visual.t("Procurar de novo", "Search again"), R.drawable.ic_reiniciar, false, 44, false) { found.clear(); desenharLista(); comPermissoes { passoProcura() } }, Visual.lp(this, 12))
        found.clear()
        if (kind == 0) procurarBt() else procurarWifi()
    }

    private fun procurarBt() {
        val ad = adaptadorBt() ?: return
        ad.bondedDevices?.forEach { found[it.address] = it }
        val r = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                when (i.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        @Suppress("DEPRECATION") val d = i.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
                        if (d != null) { found[d.address] = d; desenharLista() }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> status?.text = Visual.t("Pesquisa terminada.", "Search finished.")
                }
            }
        }
        recetorBt = r
        ContextCompat.registerReceiver(this, r, IntentFilter().apply { addAction(BluetoothDevice.ACTION_FOUND); addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED) }, ContextCompat.RECEIVER_EXPORTED)
        ad.startDiscovery(); desenharLista()
    }

    private fun procurarWifi() {
        val w = WifiDireto(this); wifi = w
        w.aoPares = { list -> found.clear(); list.forEach { found[it.deviceAddress] = it }; desenharLista() }
        w.aoLigacao = { connected(it, false) }; w.aoErro = { status?.text = it }
        w.register(); w.discover()
    }

    private fun desenharLista() {
        val box = caixaLista ?: return
        box.removeAllViews()
        if (found.isEmpty()) { box.addView(Visual.text(this, Visual.t("Nenhum dispositivo ainda…", "No devices yet…"), 13f, Visual.SUAVE)); return }
        for (d in found.values) {
            val name = when (d) { is BluetoothDevice -> d.name ?: d.address; is WifiP2pDevice -> d.deviceName.ifBlank { d.deviceAddress }; else -> "?" }
            box.addView(Visual.botaoMenu(this, name, if (kind == 0) R.drawable.ic_bluetooth else R.drawable.ic_wifi, false, 44) { join(d, name) }, Visual.lp(this, 8))
        }
    }

    private fun join(d: Any, name: String) {
        status?.text = Visual.t("A ligar a $name…", "Connecting to $name…")
        if (d is BluetoothDevice) { val ad = adaptadorBt() ?: return; GestorBluetooth.connect(ad, d, { connected(it, false) }, { status?.text = it }) }
        else if (d is WifiP2pDevice) wifi?.connect(d)
    }

    // ---------------------------------------------------------------- ligado
    private fun connected(ligacao: Ligacao, host: Boolean) {
        if (entregue) { ligacao.close(); return }
        entregue = true
        SessaoRede.ligacao = ligacao; SessaoRede.eAnfitriao = host
        val w = wifi; SessaoRede.cleanup = if (w != null) ({ w.cleanup() }) else null
        startActivity(Intent(this, AtividadeJogo::class.java).putExtra("game_mode", "PVP").putExtra("online", true))
        finish()
    }

    private fun pararTudo() {
        cancelarAnfitriao?.invoke(); cancelarAnfitriao = null
        recetorBt?.let { try { unregisterReceiver(it) } catch (e: Exception) {} }; recetorBt = null
        try { (getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter?.cancelDiscovery() } catch (e: Exception) {}
        wifi?.cleanup(); wifi = null
    }

    override fun onDestroy() {
        super.onDestroy()
        if (entregue) {
            recetorBt?.let { try { unregisterReceiver(it) } catch (e: Exception) {} }
        } else pararTudo()
    }
}
