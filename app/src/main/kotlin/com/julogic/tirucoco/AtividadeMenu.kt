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
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AtividadeMenu : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GestorAtualizacoes.verificarUmaVez(this)          // consulta automática ao abrir o ecrã inicial
    }

    override fun onResume() { super.onResume(); build(); GestorAtualizacoes.retomarPendente(this) }

    private fun escolhaDoisJogadores() {
        val d = android.app.Dialog(this); d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        val dp = { v: Int -> Visual.dp(this, v) }
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = Visual.painel(this@AtividadeMenu, false); setPadding(dp(20), dp(18), dp(20), dp(18)) }
        col.addView(Visual.text(this, Visual.t("2 jogadores", "2 players"), 18f, Visual.OURO, true).apply { gravity = Gravity.CENTER })
        col.addView(Visual.botaoMenu(this, Visual.t("Jogar neste dispositivo", "Play on this device"), R.drawable.ic_pessoas, true, 46) {
            d.dismiss(); startActivity(Intent(this, AtividadeJogo::class.java).putExtra("game_mode", "PVP"))
        }, Visual.lp(this, 14))
        col.addView(Visual.botaoMenu(this, Visual.t("Cada um no seu dispositivo", "Each on their own device"), R.drawable.ic_wifi, false, 46) {
            d.dismiss(); startActivity(Intent(this, AtividadeOnline::class.java))
        }, Visual.lp(this, 10))
        d.setContentView(col)
        d.window?.setBackgroundDrawableResource(android.R.color.transparent)
        d.window?.setLayout((resources.displayMetrics.widthPixels * 0.9f).toInt(), android.view.ViewGroup.LayoutParams.WRAP_CONTENT)
        d.show()
    }

    private fun build() {
        val p = Progressao(this); val dp = { v: Int -> Visual.dp(this, v) }
        val root = FrameLayout(this)
        root.addView(DecoracaoInicio(this), FrameLayout.LayoutParams(-1, -1))
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; fitsSystemWindows = true; setPadding(dp(20), dp(8), dp(20), dp(6)) }

        // topo: avatar reduzido + nível
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(ImageView(this).apply {
            setImageResource(GestorEstilos(this@AtividadeMenu).obterImagemEstilo(GestorPreferencias(this@AtividadeMenu).obterEstiloJogadorSelecionado()))
            scaleType = ImageView.ScaleType.CENTER_CROP; clipToOutline = true
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setStroke(dp(2), Visual.OURO) }
        }, LinearLayout.LayoutParams(dp(36), dp(36)))
        val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8), 0, 0, 0) }
        info.addView(Visual.text(this, Visual.t("Nível ${p.nivel}", "Level ${p.nivel}"), 12f, Visual.OURO, true))
        info.addView(Visual.text(this, "${p.xp - Progressao.xpTotalParaNivel(p.nivel)} / ${Progressao.xpParaNivel(p.nivel)} XP", 10f, Visual.SUAVE))
        top.addView(info); col.addView(top)

        // logótipo: ocupa o espaço que sobra, por isso nada fica abaixo da dobra
        col.addView(ImageView(this).apply { setImageResource(R.drawable.logo_home); scaleType = ImageView.ScaleType.FIT_CENTER }, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(4) })

        fun add(label: String, icon: Int, primary: Boolean, h: Int, f: () -> Unit) = col.addView(Visual.botaoMenu(this, label, icon, primary, h, true, f), Visual.lp(this, 8))
        val got = CONQUISTAS.count { p.desbloqueado(it.id) }
        add(Visual.t("Jogar contra o computador", "Play vs computer"), R.drawable.ic_jogar, true, 46) { startActivity(Intent(this, AtividadeJogo::class.java).putExtra("game_mode", "PVC")) }
        add(Visual.t("2 jogadores", "2 players"), R.drawable.ic_pessoas, false, 42) { escolhaDoisJogadores() }
        add(Visual.t("Conquistas", "Achievements") + "   $got/${CONQUISTAS.size}", R.drawable.ic_trofeu, false, 42) { startActivity(Intent(this, AtividadeConquistas::class.java)) }
        add(Visual.t("Perfil e missões", "Profile & missions"), R.drawable.ic_pessoa, false, 42) { startActivity(Intent(this, AtividadePerfil::class.java)) }
        add(Visual.t("Personalizar", "Customize"), R.drawable.ic_paleta, false, 42) { DialogPersonalizacao(this, GestorPreferencias(this)) { }.show() }
        val row = LinearLayout(this)
        row.addView(Visual.botaoMenu(this, Visual.t("Definições", "Settings"), R.drawable.ic_definicoes, false, 40, false) {
            DialogDefinicoes(context = this, prefs = GestorPreferencias(this), aoAlterarTema = { recreate() }, aoAlterarIdioma = { recreate() }).show()
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(5) })
        row.addView(Visual.botaoMenu(this, Visual.t("Sobre", "About"), R.drawable.ic_info, false, 40, false) { DialogSobre(this).show() }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(5) })
        col.addView(row, Visual.lp(this, 8))

        // rodapé
        val foot = LinearLayout(this).apply { gravity = Gravity.CENTER; setPadding(0, dp(10), 0, dp(4)) }
        fun line() = View(this).apply { setBackgroundColor(0x66FFCC00) }
        foot.addView(line(), LinearLayout.LayoutParams(0, dp(1), 1f))
        foot.addView(Visual.icon(this, R.drawable.ic_coroa, 16, Visual.OURO), LinearLayout.LayoutParams(dp(16), dp(16)).apply { setMargins(dp(8), 0, dp(8), 0) })
        foot.addView(line(), LinearLayout.LayoutParams(0, dp(1), 1f))
        col.addView(foot)
        col.addView(Visual.text(this, Visual.t("JOGUE  ·  APRENDA  ·  VENÇA", "PLAY  ·  LEARN  ·  WIN"), 10f, Visual.OURO, true).apply { gravity = Gravity.CENTER; letterSpacing = 0.2f })

        root.addView(col, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }
}
