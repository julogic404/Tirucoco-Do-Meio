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
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AtividadePerfil : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = Progressao(this); val m = Missoes(this, p); val col = Visual.screen(this, Visual.t("Perfil e missões", "Profile & missions"))
        col.addView(Visual.chip(this, p))
        val medalhas = listOf(Triple(R.drawable.ic_premio, 0xFFCD7F32.toInt(), 2), Triple(R.drawable.ic_premio, 0xFFC0C8D8.toInt(), 5), Triple(R.drawable.ic_premio, Visual.OURO, 10), Triple(R.drawable.ic_gema, Visual.CYAN, 18), Triple(R.drawable.ic_coroa, Visual.OURO, 30))
        val mr = LinearLayout(this).apply { gravity = Gravity.CENTER; background = Visual.painel(this@AtividadePerfil); setPadding(0, Visual.dp(this@AtividadePerfil, 12), 0, Visual.dp(this@AtividadePerfil, 12)) }
        medalhas.forEach { (r, c, l) -> mr.addView(Visual.icon(this, r, 30, c).apply { alpha = if (p.nivel >= l) 1f else 0.25f }, LinearLayout.LayoutParams(0, Visual.dp(this, 30), 1f)) }
        col.addView(mr, Visual.lp(this, 12))
        fun secao(title: String, list: List<Missao>) {
            col.addView(Visual.text(this, title, 18f, Visual.OURO, true).apply { setPadding(0, Visual.dp(this@AtividadePerfil, 20), 0, 0) })
            for (x in list) {
                val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = Visual.painel(this@AtividadePerfil); alpha = if (m.done(x)) 0.7f else 1f
                    setPadding(Visual.dp(this@AtividadePerfil, 14), Visual.dp(this@AtividadePerfil, 10), Visual.dp(this@AtividadePerfil, 14), Visual.dp(this@AtividadePerfil, 12)) }
                box.addView(Visual.text(this, Visual.t(x.pt, x.en), 14f, Color.WHITE, true))
                box.addView(Visual.bar(this, m.progress(x).toFloat() / x.target, if (m.done(x)) Visual.GREEN else Visual.CYAN), Visual.lp(this, 8, Visual.dp(this, 7)))
                box.addView(Visual.text(this, (if (m.done(x)) Visual.t("Concluída  ·  ", "Done  ·  ") else "") + "${m.progress(x)}/${x.target}  ·  +${x.recompensa} XP", 12f, Visual.SUAVE).apply { setPadding(0, Visual.dp(this@AtividadePerfil, 4), 0, 0) })
                col.addView(box, Visual.lp(this, 8))
            }
        }
        secao(Visual.t("Missões diárias", "Daily missions"), m.diaria); secao(Visual.t("Missões semanais", "Weekly missions"), m.semanal)
    }
}
