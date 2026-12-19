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

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import kotlin.concurrent.thread

/**
 * Ecrã de arranque: aquece o solver da IA, carrega o progresso e mostra as etapas.
 * O tempo mínimo é medido com o relógio do sistema (e não com um ValueAnimator), por isso
 * a splash aparece sempre, mesmo com "Escala de duração da animação" desligada nas opções de programador
 * ou com o poupar-bateria ativo (nesses casos o ValueAnimator terminava logo e a splash saltava).
 */
class AtividadeSplash : AppCompatActivity() {
    @Volatile private var pronto = false
    private var iniciada = false
    private val handler = Handler(Looper.getMainLooper())
    private var iniciadoEm = 0L
    private lateinit var bar: ProgressBar
    private lateinit var stage: TextView
    private lateinit var labels: Array<String>

    private val tick = object : Runnable {
        override fun run() {
            if (isFinishing || isDestroyed) return
            val p = ((SystemClock.uptimeMillis() - iniciadoEm) * 100 / MIN_MS).toInt().coerceIn(0, 100)
            bar.progress = if (!pronto && p > 90) 90 else p
            stage.text = labels[(bar.progress / 26).coerceAtMost(3)]
            if (p >= 100 && pronto) irParaMenu() else handler.postDelayed(this, 16)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dp = resources.displayMetrics.density
        val title = Visual.logo(this, 280)
        stage = TextView(this).apply { textSize = 14f; typeface = Visual.font(context, 0); setTextColor(Color.parseColor("#B8C0D0")); gravity = Gravity.CENTER; setPadding(0, (16 * dp).toInt(), 0, 0) }
        bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; progressTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primaria))
        }
        val centro = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setBackgroundColor(ContextCompat.getColor(context, R.color.fundo)); setPadding((48 * dp).toInt(), 0, (48 * dp).toInt(), 0)
            addView(title, LinearLayout.LayoutParams((280 * dp).toInt(), -2)); addView(bar, LinearLayout.LayoutParams(-1, (6 * dp).toInt()).apply { topMargin = (28 * dp).toInt() }); addView(stage)
        }
        // créditos discretos no rodapé
        val credit = TextView(this).apply {
            text = "by JuLogic 404"; textSize = 11f; typeface = Visual.font(context, 0); letterSpacing = 0.12f
            setTextColor(0x99B8C0D0.toInt()); gravity = Gravity.CENTER; setPadding(0, 0, 0, (24 * dp).toInt())
        }
        setContentView(FrameLayout(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.fundo)); fitsSystemWindows = true
            addView(centro, FrameLayout.LayoutParams(-1, -1))
            addView(credit, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
        })
        labels = arrayOf(getString(R.string.nome_app), "IA…", Visual.t("Progresso…", "Progress…"), Visual.t("Pronto", "Ready"))
        iniciadoEm = SystemClock.uptimeMillis()
        thread { try { ResolvedorTirucoco.escolher(listOf(6, 7, 8), listOf(0, 1, 2), 1.0); Progressao(applicationContext) } finally { pronto = true } }
        handler.post(tick)
    }

    private fun irParaMenu() {
        if (iniciada || isFinishing) return
        iniciada = true
        startActivity(Intent(this, AtividadeMenu::class.java)); finish()
    }

    override fun onDestroy() { handler.removeCallbacksAndMessages(null); super.onDestroy() }

    private companion object { const val MIN_MS = 1600L }
}
