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

import android.app.Activity
import android.app.Dialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

/** Diálogo de actualização: novidades, progresso do download dentro da app e instalação. */
class DialogAtualizacao(private val atividade: Activity, private val info: GestorAtualizacoes.InfoAtualizacao, private val obrigatoria: Boolean) : Dialog(atividade) {
    private lateinit var status: TextView
    private lateinit var bar: ProgressBar
    private lateinit var primary: TextView
    private var maisTarde: TextView? = null
    private var transferido: Uri? = null
    private var ocupado = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        val c = context; val dp = { v: Int -> Visual.dp(c, v) }
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            background = Visual.painel(c, false); setPadding(dp(22), dp(20), dp(22), dp(18)) }
        col.addView(Visual.icon(c, R.drawable.ic_brilhos, 28, Visual.OURO))
        col.addView(Visual.text(c, Visual.t("Nova versão disponível", "New version available"), 18f, Visual.OURO, true).apply { gravity = Gravity.CENTER; setPadding(0, dp(8), 0, 0) })
        col.addView(Visual.text(c, Visual.t("Versão ${info.version}  (atual ${GestorAtualizacoes.versaoAtual(c)})", "Version ${info.version}  (current ${GestorAtualizacoes.versaoAtual(c)})"), 12f, Visual.SUAVE).apply { gravity = Gravity.CENTER })
        if (info.notasVersao.isNotBlank()) {
            val txt = Visual.text(c, info.notasVersao, 13f, Color.WHITE).apply { setPadding(0, dp(12), 0, 0) }
            if (info.notasVersao.length > 140) col.addView(ScrollView(c).apply { addView(txt) }, LinearLayout.LayoutParams(-1, dp(110))) else col.addView(txt)
        }
        if (obrigatoria) col.addView(Visual.text(c, Visual.t("Esta atualização é obrigatória.", "This update is required."), 12f, Visual.OURO, true).apply { setPadding(0, dp(10), 0, 0) })
        bar = ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; visibility = View.GONE; progressTintList = ColorStateList.valueOf(Visual.OURO)
        }
        col.addView(bar, Visual.lp(c, 14, dp(8)))
        status = Visual.text(c, "", 12f, Visual.SUAVE).apply { gravity = Gravity.CENTER; visibility = View.GONE; setPadding(0, dp(6), 0, 0) }
        col.addView(status)
        primary = Visual.button(c, Visual.t("Atualizar agora", "Update now"), 0) { sobrePrimaria() }.apply { textSize = 15f }
        col.addView(primary, Visual.lp(c, 16))
        if (!obrigatoria) {
            maisTarde = Visual.button(c, Visual.t("Mais tarde", "Later"), 1) { dismiss() }.apply { textSize = 14f }
            col.addView(maisTarde, Visual.lp(c, 8))
        }
        setContentView(col)
        setCancelable(!obrigatoria); setCanceledOnTouchOutside(false)
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        window?.setLayout((atividade.resources.displayMetrics.widthPixels * 0.9f).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun sobrePrimaria() {
        if (ocupado) return
        transferido?.let { GestorAtualizacoes.install(atividade, it); return }
        if (!GestorAtualizacoes.garantirPermissaoArmazenamento(atividade)) {
            show(Visual.t("Conceda a permissão de armazenamento e toque de novo.", "Grant the storage permission and tap again."))
            return
        }
        ocupado = true; primary.alpha = 0.5f; maisTarde?.visibility = View.GONE
        bar.visibility = View.VISIBLE; bar.isIndeterminate = true; show(Visual.t("A iniciar download…", "Starting download…"))
        GestorAtualizacoes.download(atividade, info.urlApk, "Tirucoco-${info.version}.apk", info.sha256,
            aoProgresso = { read, total ->
                if (total > 0) { bar.isIndeterminate = false; bar.progress = (read * 100 / total).toInt()
                    show("${read * 100 / total}%  ·  ${mb(read)} / ${mb(total)} MB") } else show("${mb(read)} MB")
            },
            onDone = { uri ->
                ocupado = false; transferido = uri; primary.alpha = 1f; primary.text = Visual.t("Instalar", "Install")
                show(Visual.t("Download concluído (pasta Download).", "Download complete (Download folder)."))
                GestorAtualizacoes.install(atividade, uri)
            },
            aoErro = { msg ->
                ocupado = false; primary.alpha = 1f; primary.text = Visual.t("Tentar de novo", "Try again"); maisTarde?.visibility = View.VISIBLE
                bar.visibility = View.GONE; show(Visual.t("Falha no download: $msg", "Download failed: $msg"))
            })
    }

    private fun show(t: String) { status.text = t; status.visibility = View.VISIBLE }
    private fun mb(b: Long) = String.format(Locale.US, "%.1f", b / 1048576.0)
}
