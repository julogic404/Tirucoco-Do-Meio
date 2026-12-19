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

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AtividadeConquistas : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = Progressao(this); val col = Visual.screen(this, Visual.t("Conquistas", "Achievements"))
        val got = CONQUISTAS.count { p.desbloqueado(it.id) }
        col.addView(Visual.text(this, "$got / ${CONQUISTAS.size}", 15f, Visual.SUAVE))
        col.addView(Visual.bar(this, got.toFloat() / CONQUISTAS.size), Visual.lp(this, 6, Visual.dp(this, 8)))
        val escaloes = intArrayOf(0xFFCD7F32.toInt(), 0xFFC0C8D8.toInt(), Visual.OURO, Visual.CYAN)
        for (a in CONQUISTAS.sortedByDescending { p.desbloqueado(it.id) }) {
            val ok = p.desbloqueado(a.id); val row = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL; background = Visual.painel(this@AtividadeConquistas); alpha = if (ok) 1f else 0.62f
                setPadding(Visual.dp(this@AtividadeConquistas, 12), Visual.dp(this@AtividadeConquistas, 10), Visual.dp(this@AtividadeConquistas, 12), Visual.dp(this@AtividadeConquistas, 10)) }
            val selo = FrameLayout(this).apply { background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(0x33000000); setStroke(Visual.dp(this@AtividadeConquistas, 2), if (ok) escaloes[a.tier] else 0x40789FFF) } }
            selo.addView(Visual.icon(this, Visual.iconeConquista(a.icon), 26, if (ok) escaloes[a.tier] else Visual.SUAVE).apply { layoutParams = FrameLayout.LayoutParams(Visual.dp(this@AtividadeConquistas, 26), Visual.dp(this@AtividadeConquistas, 26), Gravity.CENTER) })
            row.addView(selo, LinearLayout.LayoutParams(Visual.dp(this, 52), Visual.dp(this, 52)))
            val mid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(Visual.dp(this@AtividadeConquistas, 12), 0, 0, 0) }
            mid.addView(Visual.text(this, Visual.t(a.nomePt, a.nomeEn), 16f, Color.WHITE, true))
            mid.addView(Visual.text(this, Visual.t(a.descPt, a.descEn), 12f, Visual.SUAVE))
            mid.addView(Visual.bar(this, p.fracaoDe(a), if (ok) Visual.GREEN else Visual.CYAN), Visual.lp(this, 6, Visual.dp(this, 6)))
            row.addView(mid, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(if (ok) Visual.icon(this, R.drawable.ic_visto, 22, Visual.GREEN) else Visual.text(this, "+${a.recompensa} XP", 13f, Visual.OURO, true))
            col.addView(row, Visual.lp(this, 10))
        }
    }
}
