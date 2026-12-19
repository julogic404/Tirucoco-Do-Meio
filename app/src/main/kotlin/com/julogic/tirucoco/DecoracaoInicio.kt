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

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.view.View
import android.widget.*

/** Fundo do menu: azul-marinho com feixes de luz e riscas douradas nos cantos. */
class DecoracaoInicio(c: Context) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private fun faixa(cv: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, bw: Float) {
        val path = Path().apply { moveTo(x0, y0); lineTo(x0 + bw, y0); lineTo(x1 + bw, y1); lineTo(x1, y1); close() }
        cv.drawPath(path, p)
    }
    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat(); val d = resources.displayMetrics.density
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF00061F.toInt(), 0xFF000E38.toInt(), 0xFF00061F.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, p); p.shader = null
        p.color = 0x1A2A5CFF; faixa(canvas, -w * 0.1f, h * 0.32f, w * 0.6f, 0f, w * 0.2f); faixa(canvas, w * 0.4f, h, w * 1.1f, h * 0.6f, w * 0.22f)
        p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND; p.color = 0xFFFFCC00.toInt()
        val s = floatArrayOf(w * 0.10f, w * 0.17f, w * 0.30f); val t = floatArrayOf(5f * d, 3f * d, 1.5f * d)
        for (i in 0..2) {
            p.strokeWidth = t[i]; p.alpha = if (i == 2) 120 else 255
            canvas.drawLine(0f, s[i], s[i], 0f, p); canvas.drawLine(w, h - s[i], w - s[i], h, p)
        }
    }
}
