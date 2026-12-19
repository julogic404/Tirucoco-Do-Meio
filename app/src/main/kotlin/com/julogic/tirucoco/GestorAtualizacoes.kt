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
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.concurrent.thread

/** Verificação de actualizações (JSON remoto), download para a pasta Download e instalação do APK. */
object GestorAtualizacoes {
    const val URL = "https://julogic404.github.io/apps/remoto/tirucoco.json"
    private const val MIME_APK = "application/vnd.android.package-archive"
    private val main = Handler(Looper.getMainLooper())
    private var checked = false

    /** APK já descarregado à espera de a permissão "fontes desconhecidas" ser dada. */
    var instalacaoPendente: Uri? = null

    data class InfoAtualizacao(val version: String, val notasVersao: String, val force: Boolean, val minimaSuportada: String, val urlApk: String, val sha256: String = "")

    fun versaoAtual(c: Context): String =
        try { c.packageManager.getPackageInfo(c.packageName, 0).versionName ?: "0" } catch (e: Exception) { "0" }

    /** Compara versões do tipo 1.2.3 (< 0, 0, > 0). */
    fun comparar(a: String, b: String): Int {
        val x = a.split('.', '-').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val y = b.split('.', '-').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(x.size, y.size)) {
            val d = (x.getOrElse(i) { 0 }).compareTo(y.getOrElse(i) { 0 }); if (d != 0) return d
        }
        return 0
    }

    /** Resultado de uma consulta ao JSON remoto. */
    sealed class Resultado {
        object EmDia : Resultado()
        class Disponivel(val info: InfoAtualizacao, val obrigatoria: Boolean) : Resultado()
        class Erro(val message: String) : Resultado()
    }

    /** Consulta o JSON em segundo plano; o callback corre na thread principal. Nunca falha em silêncio: devolve Resultado.Erro com o motivo. */
    fun consultar(ctx: Context, aoResultado: (Resultado) -> Unit) {
        thread {
            val r: Resultado = try {
                val conn = URL("$URL?t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection
                conn.connectTimeout = 10000; conn.readTimeout = 10000; conn.useCaches = false; conn.instanceFollowRedirects = true
                conn.setRequestProperty("Cache-Control", "no-cache"); conn.setRequestProperty("Accept", "application/json")
                if (conn.responseCode !in 200..299) {
                    Resultado.Erro("HTTP ${conn.responseCode}")
                } else {
                    val text = conn.inputStream.bufferedReader().use { it.readText() }.trim().removePrefix("\uFEFF")
                    val j = JSONObject(text)
                    val version = j.optString("version", "").ifBlank { j.optString("versionName", "") }.trim()
                    val apk = j.optString("apk_url", "").ifBlank { j.optString("apkUrl", "") }.ifBlank { j.optString("url", "") }.trim()
                    if (version.isBlank()) Resultado.Erro(Visual.t("O JSON não tem o campo \"version\".", "The JSON has no \"version\" field."))
                    else {
                        val info = InfoAtualizacao(version, j.optString("changelog", ""), j.optBoolean("force", false), j.optString("min_supported", "0"), apk, j.optString("sha256", ""))
                        val current = versaoAtual(ctx)
                        when {
                            comparar(info.version, current) <= 0 -> Resultado.EmDia
                            !(apk.startsWith("https://") || apk.startsWith("http://")) ->
                                Resultado.Erro(Visual.t("Há uma versão nova (${info.version}), mas o JSON não tem um \"apk_url\" válido.", "A new version (${info.version}) exists, but the JSON has no valid \"apk_url\"."))
                            else -> Resultado.Disponivel(info, info.force || comparar(current, info.minimaSuportada) < 0)
                        }
                    }
                }
            } catch (e: java.net.UnknownHostException) {
                Resultado.Erro(Visual.t("Sem ligação à internet.", "No internet connection."))
            } catch (e: org.json.JSONException) {
                Resultado.Erro(Visual.t("O JSON de atualização é inválido.", "The update JSON is invalid."))
            } catch (e: Exception) {
                Resultado.Erro(e.message ?: e.javaClass.simpleName)
            }
            main.post { aoResultado(r) }
        }
    }

    /** Consulta automática (uma vez por execução da app, repete se falhar), chamada no ecrã inicial. */
    fun verificarUmaVez(atividade: Activity) {
        if (checked) return
        consultar(atividade) { r ->
            if (r !is Resultado.Erro) checked = true
            if (r is Resultado.Disponivel && !atividade.isFinishing && !atividade.isDestroyed) DialogAtualizacao(atividade, r.info, r.obrigatoria).show()
        }
    }

    /** Verificação manual (botão no Sobre): mostra sempre o resultado. */
    fun verificarManual(atividade: Activity, aoResultado: (Resultado) -> Unit) = consultar(atividade) { r ->
        aoResultado(r)
        if (r is Resultado.Disponivel && !atividade.isFinishing && !atividade.isDestroyed) DialogAtualizacao(atividade, r.info, r.obrigatoria).show()
    }

    // ------------------------------------------------------------------ permissões
    /** Android 6 a 9 precisam de permissão de escrita para gravar em Download/. Devolve false se acabou de a pedir. */
    fun garantirPermissaoArmazenamento(atividade: Activity): Boolean {
        if (Build.VERSION.SDK_INT >= 29) return true
        if (ContextCompat.checkSelfPermission(atividade, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) return true
        ActivityCompat.requestPermissions(atividade, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1001)
        return false
    }

    // ------------------------------------------------------------------ download
    private class Destino(val out: OutputStream, val finish: () -> Uri, val cancel: () -> Unit)

    private fun abrirDestino(ctx: Context, name: String): Destino {
        if (Build.VERSION.SDK_INT >= 29) {          // Download/ via MediaStore (sem permissões)
            val v = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name); put(MediaStore.Downloads.MIME_TYPE, MIME_APK)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS); put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val r = ctx.contentResolver
            val uri = r.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v) ?: throw IOException("MediaStore")
            return Destino(r.openOutputStream(uri) ?: throw IOException("MediaStore"),
                { r.update(uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null); uri },
                { r.delete(uri, null, null) })
        }
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS); dir.mkdirs()
        val f = File(dir, name)
        return Destino(FileOutputStream(f),
            { if (Build.VERSION.SDK_INT >= 24) FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", f) else Uri.fromFile(f) },
            { f.delete() })
    }

    /** Descarrega o APK para a pasta Download. Os callbacks correm na thread principal. */
    fun download(ctx: Context, url: String, nomeFicheiro: String, sha256Esperado: String = "", aoProgresso: (Long, Long) -> Unit, onDone: (Uri) -> Unit, aoErro: (String) -> Unit) {
        thread {
            var target: Destino? = null
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 15000; conn.readTimeout = 30000; conn.instanceFollowRedirects = true; conn.connect()
                if (conn.responseCode !in 200..299) throw IOException("HTTP ${conn.responseCode}")
                val total = conn.getHeaderField("Content-Length")?.toLongOrNull() ?: -1L
                val t = abrirDestino(ctx, nomeFicheiro); target = t
                var read = 0L; var last = 0L
                conn.inputStream.use { input ->
                    t.out.use { out ->
                        val buf = ByteArray(32 * 1024); var n: Int
                        while (input.read(buf).also { n = it } != -1) {
                            out.write(buf, 0, n); read += n
                            val now = System.currentTimeMillis()
                            if (now - last > 100) { last = now; val r = read; main.post { aoProgresso(r, total) } }
                        }
                    }
                }
                val uri = t.finish()
                verify(ctx, uri, sha256Esperado)?.let { t.cancel(); throw IOException(it) }
                main.post { aoProgresso(read, total); onDone(uri) }
            } catch (e: Exception) {
                try { target?.cancel?.invoke() } catch (_: Exception) {}
                main.post { aoErro(e.message ?: e.javaClass.simpleName) }
            }
        }
    }

    // ------------------------------------------------------------------ segurança
    @Suppress("DEPRECATION")
    private fun sigs(pi: PackageInfo?): Set<String> {
        if (pi == null) return emptySet()
        val arr = if (Build.VERSION.SDK_INT >= 28) pi.signingInfo?.apkContentsSigners else pi.signatures
        return arr?.map { it.toCharsString() }?.toSet() ?: emptySet()
    }

    /** Antes de instalar: SHA-256 (se vier no JSON) e assinatura igual à da app instalada. Devolve o erro, ou null se estiver tudo bem. */
    private fun verify(ctx: Context, uri: Uri, sha256: String): String? {
        try {
            if (sha256.isNotBlank()) {
                val md = MessageDigest.getInstance("SHA-256")
                ctx.contentResolver.openInputStream(uri)?.use { s ->
                    val b = ByteArray(64 * 1024); var n: Int
                    while (s.read(b).also { n = it } != -1) md.update(b, 0, n)
                } ?: return "Não foi possível ler o APK."
                val hex = md.digest().joinToString("") { "%02x".format(it) }
                if (!hex.equals(sha256.trim(), ignoreCase = true)) return "Ficheiro corrompido ou alterado (SHA-256 diferente)."
            }
            val pm = ctx.packageManager
            val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
            val pfd = ctx.contentResolver.openFileDescriptor(uri, "r") ?: return "Não foi possível verificar o APK."
            pfd.use {
                val archive = pm.getPackageArchiveInfo("/proc/self/fd/${it.fd}", flags) ?: return "APK inválido."
                if (archive.packageName != ctx.packageName) return "O APK não é desta aplicação."
                val mine = sigs(pm.getPackageInfo(ctx.packageName, flags))
                val theirs = sigs(archive)
                if (theirs.isEmpty() || theirs != mine) return "Assinatura do APK diferente da app instalada. Instalação bloqueada."
            }
            return null
        } catch (e: Exception) {
            return "Não foi possível verificar o APK: ${e.message}"
        }
    }

    // ------------------------------------------------------------------ instalação
    /** Abre o instalador. Se faltar a permissão "fontes desconhecidas", abre a definição e retoma ao voltar. */
    fun install(atividade: Activity, uri: Uri): Boolean {
        if (Build.VERSION.SDK_INT >= 26 && !atividade.packageManager.canRequestPackageInstalls()) {
            instalacaoPendente = uri
            atividade.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${atividade.packageName}")))
            return false
        }
        instalacaoPendente = null
        atividade.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, MIME_APK)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
        return true
    }

    /** Chamar em onResume: se o utilizador acabou de dar a permissão, continua a instalação. */
    fun retomarPendente(atividade: Activity) {
        val u = instalacaoPendente ?: return
        if (Build.VERSION.SDK_INT < 26 || atividade.packageManager.canRequestPackageInstalls()) install(atividade, u)
    }
}
