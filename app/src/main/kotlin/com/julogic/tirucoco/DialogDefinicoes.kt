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

import android.app.Dialog
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.Window
import com.julogic.tirucoco.databinding.DialogDefinicoesBinding
import java.util.Locale

class DialogDefinicoes(
    context: Context,
    private val prefs: GestorPreferencias,
    private val aoAlterarTema: () -> Unit,
    private val aoAlterarIdioma: () -> Unit
) : Dialog(context) {
    
    private lateinit var binding: DialogDefinicoesBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogDefinicoesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        // Definir largura mínima do dialog
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.9).toInt(),
            android.view.WindowManager.LayoutParams.WRAP_CONTENT
        )
        
        configurarInterface()
    }
    
    private fun configurarInterface() {
        binding.interruptorSons.isChecked = prefs.somAtivo()
        binding.interruptorMusica.isChecked = prefs.musicaAtiva()
        
        binding.interruptorSons.setOnCheckedChangeListener { _, isChecked ->
            prefs.definirSomAtivo(isChecked)
        }
        
        binding.interruptorMusica.setOnCheckedChangeListener { _, isChecked ->
            prefs.definirMusicaAtiva(isChecked)
            if (isChecked) {
                AppTirucoco.instance.gestorMusica.play()
            } else {
                AppTirucoco.instance.gestorMusica.pause()
            }
        }
        
        atualizarBotoesIdioma()
        atualizarBotoesTema()
        atualizarBotoesDificuldade()
        ocultarLinhaTema()
        construirSecaoCamara()
        
        // Idioma
        binding.btnIdiomaPt.setOnClickListener {
            aplicarLocale("pt")
            atualizarBotoesIdioma()
            aoAlterarIdioma()
            dismiss()
        }
        
        binding.btnIdiomaEn.setOnClickListener {
            aplicarLocale("en")
            atualizarBotoesIdioma()
            aoAlterarIdioma()
            dismiss()
        }
        
        binding.btnTemaClaro.setOnClickListener {
            prefs.definirTemaEscuro(false)
            atualizarBotoesTema()
            aoAlterarTema()
        }
        
        binding.btnTemaEscuro.setOnClickListener {
            prefs.definirTemaEscuro(true)
            atualizarBotoesTema()
            aoAlterarTema()
        }
        
        listOf(binding.btnDificuldadeFacil, binding.btnDificuldadeNormal, binding.btnDificuldadeDificil, binding.btnDificuldadeMestre).forEachIndexed { i, b ->
            b.setOnClickListener { prefs.definirNivelDificuldade(i); atualizarBotoesDificuldade() }
        }
    }
    
    /** Idioma por app: no Android 13+ o sistema guarda a escolha e o nome da app na lista de apps muda com ela. */
    private fun aplicarLocale(codigoIdioma: String) {
        prefs.definirIdioma(codigoIdioma)
        Locale.setDefault(Locale(codigoIdioma))
        androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
            androidx.core.os.LocaleListCompat.forLanguageTags(codigoIdioma))
    }
    
    private fun atualizarBotoesIdioma() {
        val idiomaAtual = if (Locale.getDefault().language == "en") "en" else "pt"   // o que está realmente ativo (também se mudou nas definições do sistema)
        mark(binding.btnIdiomaPt, idiomaAtual == "pt")
        mark(binding.btnIdiomaEn, idiomaAtual == "en")
    }
    
    private fun atualizarBotoesTema() {
        val escuro = prefs.temaEscuro()
        mark(binding.btnTemaClaro, !escuro)
        mark(binding.btnTemaEscuro, escuro)
    }
    
    /** Opção escolhida: botão dourado; as outras com contorno azul (como na versão web). */
    private fun mark(b: android.widget.Button, on: Boolean) {
        if (on) { b.background = Visual.degrade(context, 0xFFFFE066.toInt(), 0xFFFF9900.toInt(), 12); b.setTextColor(0xFF3B2300.toInt()) }
        else { b.setBackgroundResource(R.drawable.btn_contorno); b.setTextColor(android.graphics.Color.WHITE) }
        b.alpha = 1f
    }

    private fun ocultarLinhaTema() {   // a app usa uma única paleta escura, como a web
        val row = binding.btnTemaClaro.parent as android.view.View
        val box = row.parent as android.view.ViewGroup
        val i = box.indexOfChild(row)
        for (k in (i - 2)..i) box.getChildAt(k).visibility = android.view.View.GONE
    }

    private fun atualizarBotoesDificuldade() {
        val nivel = prefs.obterNivelDificuldade()
        listOf(binding.btnDificuldadeFacil, binding.btnDificuldadeNormal, binding.btnDificuldadeDificil, binding.btnDificuldadeMestre)
            .forEachIndexed { i, b -> mark(b, i == nivel) }
    }

    /** Personalização da câmara de visão do tabuleiro (inclinação e zoom). */
    private fun construirSecaoCamara() {
        ConfigCamara.load(context)
        val card = binding.btnDificuldadeMestre.parent.parent as android.view.ViewGroup
        val dp = { v: Int -> Visual.dp(context, v) }
        card.addView(android.view.View(context).apply { setBackgroundColor(0x334A7BFF) },
            android.widget.LinearLayout.LayoutParams(-1, 1).apply { topMargin = dp(16); bottomMargin = dp(16) })
        card.addView(Visual.text(context, Visual.t("Câmara e ambiente", "Camera & environment"), 16f, Visual.OURO, true))
        fun controloDeslizante(label: String, max: Int, value: Int, onChange: (Int) -> Unit): android.widget.SeekBar {
            card.addView(Visual.text(context, label, 13f, Visual.SUAVE).apply { setPadding(0, dp(10), 0, 0) })
            val bar = android.widget.SeekBar(context).apply {
                this.max = max; progress = value
                progressTintList = android.content.res.ColorStateList.valueOf(Visual.OURO)
                thumbTintList = android.content.res.ColorStateList.valueOf(Visual.OURO)
                setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: android.widget.SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) onChange(p) }
                    override fun onStartTrackingTouch(s: android.widget.SeekBar?) {}
                    override fun onStopTrackingTouch(s: android.widget.SeekBar?) { ConfigCamara.save(context) }
                })
            }
            card.addView(bar); return bar
        }
        val barraInclinacao = controloDeslizante(Visual.t("Inclinação (0° = vista de cima)", "Tilt (0° = top view)"), 70, ConfigCamara.inclinacao.toInt()) { ConfigCamara.inclinacao = it.toFloat() }
        val barraZoom = controloDeslizante("Zoom", 50, ((ConfigCamara.zoom - 0.7f) * 100).toInt()) { ConfigCamara.zoom = 0.7f + it / 100f }
        fun preset(label: String, inclinacao: Float, zoom: Float) = Visual.button(context, label, 1) {
            ConfigCamara.inclinacao = inclinacao; ConfigCamara.zoom = zoom; ConfigCamara.save(context)
            barraInclinacao.progress = inclinacao.toInt(); barraZoom.progress = ((zoom - 0.7f) * 100).toInt()
        }.apply { textSize = 13f; setPadding(dp(4), dp(10), dp(4), dp(10)) }
        val row = android.widget.LinearLayout(context)
        listOf(preset(Visual.t("De cima", "Top"), 0f, 1f), preset(Visual.t("Inclinada", "Tilted"), ConfigCamara.INCLINACAO_PADRAO, 1f), preset(Visual.t("Baixa", "Low"), 66f, 1f))
            .forEachIndexed { i, b -> row.addView(b, android.widget.LinearLayout.LayoutParams(0, -2, 1f).apply { if (i > 0) marginStart = dp(8) }) }
        card.addView(row, android.widget.LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })

        // Fundo do ecrã (ambiente): qualquer uma das imagens
        card.addView(Visual.text(context, Visual.t("Fundo do ecrã (Auto = combina com o tabuleiro)", "Screen background (Auto = matches the board)"), 13f, Visual.SUAVE).apply { setPadding(0, dp(16), 0, dp(6)) })
        val strip = android.widget.LinearLayout(context)
        val frames = ArrayList<Pair<Int, android.widget.FrameLayout>>()
        fun refresh() = frames.forEach { (id, f) ->
            f.background = if (id == ConfigCamara.ambiente) android.graphics.drawable.GradientDrawable().apply { setStroke(dp(3), Visual.OURO); cornerRadius = dp(10).toFloat() } else null
        }
        fun add(id: Int, v: android.view.View) {
            val f = android.widget.FrameLayout(context).apply { setPadding(dp(3), dp(3), dp(3), dp(3)); addView(v, dp(64), dp(64)); setOnClickListener { ConfigCamara.ambiente = id; ConfigCamara.save(context); refresh() } }
            frames.add(id to f); strip.addView(f, android.widget.LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) })
        }
        add(ConfigCamara.AUTO, android.widget.TextView(context).apply {   // Auto: acompanha o tabuleiro escolhido
            text = "AUTO"; textSize = 13f; typeface = Visual.font(context, 2); setTextColor(Visual.OURO); gravity = android.view.Gravity.CENTER
            background = Visual.degrade(context, 0xFF17358F.toInt(), 0xFF0B1F63.toInt(), 10)
        })
        GestorEstilos(context).estilosFundo.forEach { b ->
            add(b.id, android.widget.ImageView(context).apply { setImageResource(b.idRecursoImagem); scaleType = android.widget.ImageView.ScaleType.CENTER_CROP })
        }
        refresh()
        card.addView(android.widget.HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled = false; addView(strip) })
    }
}
