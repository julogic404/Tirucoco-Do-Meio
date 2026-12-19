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
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.content.res.ResourcesCompat
import java.util.Locale

/** Sistema visual da versão web (azul-marinho, dourado, painéis com contorno azul) em views nativas. */
object Visual {
    const val OURO = 0xFFFFCC00.toInt(); const val CYAN = 0xFF00D4FF.toInt(); const val SUAVE = 0xFFA0B0D0.toInt()
    const val GREEN = 0xFF2EE6A8.toInt()
    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()
    /** 0 regular, 1 semibold (botões), 2 bold (títulos): Montserrat, como na versão web. */
    fun font(c: Context, kind: Int): Typeface = ResourcesCompat.getFont(c, when (kind) {
        2 -> R.font.montserrat_alternada_negrito; 1 -> R.font.montserrat_alternada_seminegrito; else -> R.font.montserrat_normal
    }) ?: if (kind == 0) Typeface.DEFAULT else Typeface.DEFAULT_BOLD
    fun logo(c: Context, larguraDp: Int) = ImageView(c).apply {
        setImageResource(R.drawable.logo_home); adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER
        layoutParams = LinearLayout.LayoutParams(dp(c, larguraDp), -2).apply { gravity = Gravity.CENTER_HORIZONTAL }
    }
    fun icon(c: Context, res: Int, tamanhoDp: Int, color: Int) = ImageView(c).apply {
        setImageResource(res); imageTintList = android.content.res.ColorStateList.valueOf(color)
        layoutParams = LinearLayout.LayoutParams(dp(c, tamanhoDp), dp(c, tamanhoDp))
    }
    fun iconeConquista(key: String) = when (key) {
        "play" -> R.drawable.ic_jogar; "flag" -> R.drawable.ic_bandeira; "trophy" -> R.drawable.ic_trofeu; "award" -> R.drawable.ic_premio
        "gem" -> R.drawable.ic_gema; "flame" -> R.drawable.ic_chama; "sparkles" -> R.drawable.ic_brilhos; "shield" -> R.drawable.ic_escudo
        "target" -> R.drawable.ic_alvo; "zap" -> R.drawable.ic_raio; "people" -> R.drawable.ic_pessoas; "grid" -> R.drawable.ic_grelha
        "crown" -> R.drawable.ic_coroa; "calendar" -> R.drawable.ic_calendario; "palette" -> R.drawable.ic_paleta; else -> R.drawable.ic_estrela
    }
    /** Botão do menu: ícone vectorial à esquerda, texto ao centro, seta à direita. */
    fun botaoMenu(c: Context, label: String, recursoIcone: Int, primary: Boolean, alturaDp: Int, chevron: Boolean = true, onClick: () -> Unit): LinearLayout {
        val fg = if (primary) 0xFF2B1A00.toInt() else Color.WHITE
        return LinearLayout(c).apply {
            gravity = Gravity.CENTER_VERTICAL; minimumHeight = dp(c, alturaDp); isClickable = true
            setPadding(dp(c, 14), 0, dp(c, 12), 0)
            background = if (primary) degrade(c, 0xFFFFD54A.toInt(), 0xFFF2A100.toInt(), 16)
                else GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(0xFF17358F.toInt(), 0xFF0B1F63.toInt())).apply { cornerRadius = dp(c, 16).toFloat(); setStroke(dp(c, 1), 0x884A7BFF.toInt()) }
            addView(icon(c, recursoIcone, 20, fg))
            addView(TextView(c).apply { text = label; textSize = 14f; typeface = font(c, 1); setTextColor(fg); gravity = Gravity.CENTER; maxLines = 1 }, LinearLayout.LayoutParams(0, -2, 1f))
            if (chevron) addView(icon(c, R.drawable.ic_seta, 16, fg)) else addView(View(c), LinearLayout.LayoutParams(dp(c, 20), 1))
            setOnClickListener { onClick() }
        }
    }
    fun pt() = Locale.getDefault().language == "pt"
    fun t(pt: String, en: String) = if (pt()) pt else en
    fun azulMarinho() = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(0xFF050B1A.toInt(), 0xFF0A1630.toInt(), 0xFF122045.toInt()))
    fun degrade(c: Context, top: Int, bottom: Int, radius: Int = 16) =
        GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(top, bottom)).apply { cornerRadius = dp(c, radius).toFloat() }
    fun painel(c: Context, alpha: Boolean = true) = GradientDrawable().apply {
        setColor(if (alpha) 0xD10F1F3F.toInt() else 0xFF0F1F3F.toInt()); cornerRadius = dp(c, 18).toFloat(); setStroke(dp(c, 1), 0x804A7BFF.toInt())
    }
    fun text(c: Context, s: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) = TextView(c).apply {
        text = s; textSize = size; setTextColor(color); typeface = font(c, if (bold) 2 else 0)
    }
    /** kind: 0 dourado, 1 azul, 2 roxo. */
    fun button(c: Context, label: String, kind: Int, onClick: () -> Unit) = TextView(c).apply {
        text = label; textSize = 18f; typeface = font(c, 1); gravity = Gravity.CENTER
        setPadding(dp(c, 16), dp(c, 15), dp(c, 16), dp(c, 15))
        when (kind) {
            0 -> { setTextColor(0xFF3B2300.toInt()); background = degrade(c, 0xFFFFE066.toInt(), 0xFFFF9900.toInt(), 22) }
            1 -> { setTextColor(Color.WHITE); background = degrade(c, 0xFF4A7BFF.toInt(), 0xFF2F56D1.toInt(), 22) }
            else -> { setTextColor(Color.WHITE); background = degrade(c, 0xFF6C5CE7.toInt(), 0xFF4A3BB8.toInt(), 22) }
        }
        setOnClickListener { onClick() }
    }
    fun bar(c: Context, frac: Float, color: Int = OURO) = LinearLayout(c).apply {
        background = GradientDrawable().apply { setColor(0x33789FFF); cornerRadius = dp(c, 6).toFloat() }
        val f = frac.coerceIn(0f, 1f)
        addView(View(c).apply { background = degrade(c, color, color, 6) }, LinearLayout.LayoutParams(0, -1, f))
        addView(View(c), LinearLayout.LayoutParams(0, -1, 1f - f))
    }
    fun lp(c: Context, top: Int = 0, h: Int = -2) = LinearLayout.LayoutParams(-1, h).apply { topMargin = dp(c, top) }

    /** Ecrã com cabeçalho "‹ título" e conteúdo em scroll. */
    fun screen(a: Activity, title: String): LinearLayout {
        val col = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(a, 18), dp(a, 8), dp(a, 18), dp(a, 24)) }
        val head = LinearLayout(a).apply { gravity = Gravity.CENTER_VERTICAL }
        head.addView(icon(a, R.drawable.ic_voltar, 26, OURO).apply { layoutParams = LinearLayout.LayoutParams(dp(a, 40), dp(a, 26)); scaleType = ImageView.ScaleType.FIT_START; setOnClickListener { a.finish() } })
        head.addView(text(a, title, 24f, Color.WHITE, true))
        val root = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; background = azulMarinho(); fitsSystemWindows = true }
        root.addView(head, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(a, 18), dp(a, 8), 0, 0) })
        root.addView(ScrollView(a).apply { addView(col) }, LinearLayout.LayoutParams(-1, 0, 1f))
        a.setContentView(root); return col
    }
    fun chip(a: Activity, p: Progressao): LinearLayout {
        val box = LinearLayout(a).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; background = painel(a); setPadding(dp(a, 14), dp(a, 12), dp(a, 14), dp(a, 12)) }
        val prefs = GestorPreferencias(a)
        box.addView(ImageView(a).apply {
            setImageResource(GestorEstilos(a).obterImagemEstilo(prefs.obterEstiloJogadorSelecionado())); scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setStroke(dp(a, 3), OURO) }; clipToOutline = true
        }, LinearLayout.LayoutParams(dp(a, 56), dp(a, 56)))
        val info = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(a, 14), 0, 0, 0) }
        val lv = p.nivel; val into = p.xp - Progressao.xpTotalParaNivel(lv); val need = Progressao.xpParaNivel(lv)
        info.addView(text(a, t("Nível $lv", "Level $lv"), 18f, OURO, true))
        info.addView(bar(a, p.progressoNivel), lp(a, 6, dp(a, 8)))
        info.addView(text(a, "$into / $need XP", 12f, SUAVE).apply { setPadding(0, dp(a, 4), 0, 0) })
        box.addView(info, LinearLayout.LayoutParams(0, -2, 1f)); return box
    }
}
