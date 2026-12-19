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
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.abs
import kotlin.math.min

class VistaTabuleiro @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    private var motorJogo: MotorJogo? = null
    private var ouvinteCliqueCelula: ((Int) -> Unit)? = null
    
    private var recursoEstiloJogador: Int = R.drawable.skin_1
    private var recursoEstiloCpu: Int = R.drawable.skin_2
    
    private var bitmapJogador: Bitmap? = null
    private var bitmapCpu: Bitmap? = null
    
    // Linha principal (vertical e horizontal central)
    private val pincelLinhaPrincipal = Paint().apply {
        color = 0xFF00D4FF.toInt()
        alpha = 220
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    
    // Linhas diagonais
    private val pincelDiagonal = Paint().apply {
        color = 0xFF00D4FF.toInt()
        alpha = 170
        strokeWidth = 5f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    
    private val pincelSelecionado = Paint().apply {
        color = ContextCompat.getColor(context, R.color.primaria)
        alpha = 255
        style = Paint.Style.STROKE
        strokeWidth = 5f
        isAntiAlias = true
    }
    
    private val pincelJogadasDisponiveis = Paint().apply {
        color = ContextCompat.getColor(context, R.color.destaque)
        alpha = 110
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    
    // Pontos onde as peças podem ficar (interseções das linhas)
    private val pincelNo = Paint().apply {
        color = 0xFF050B1A.toInt()
        alpha = 200
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    
    private var tamanhoTabuleiro = 0f
    private var padding = 0f
    
    // Coordenadas dos 9 nós (pontos de interseção)
    // Layout do tabuleiro (linhas formam uma cruz com diagonais):
    //
    //   0 --------- 1 --------- 2
    //     \         |         /
    //       \       |       /
    //         \     |     /
    //   3 ------- ( 4 ) ------- 5
    //         /     |     \
    //       /       |       \
    //     /         |         \
    //   6 --------- 7 --------- 8
    //
    // Linhas:
    // - Horizontal: 3 -- 4 -- 5
    // - Vertical:   1 -- 4 -- 7
    // - Diagonal 1: 0 -- 4 -- 8
    // - Diagonal 2: 2 -- 4 -- 6
    
    private val coordenadasNos = Array(9) { PointF(0f, 0f) }
    
    fun definirMotorJogo(motor: MotorJogo) {
        motorJogo = motor
        invalidate()
    }
    
    fun definirOuvinteCliqueCelula(listener: (Int) -> Unit) {
        ouvinteCliqueCelula = listener
    }
    
    fun definirEstiloJogador(idRecurso: Int) {
        recursoEstiloJogador = idRecurso
        bitmapJogador = null
        invalidate()
    }
    
    fun definirEstiloCpu(idRecurso: Int) {
        recursoEstiloCpu = idRecurso
        bitmapCpu = null
        invalidate()
    }
    
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        tamanhoTabuleiro = min(w, h).toFloat()
        padding = tamanhoTabuleiro * 0.12f
        
        val tamanhoEfetivo = tamanhoTabuleiro - padding * 2
        val metadeTamanho = tamanhoEfetivo / 2
        
        // Centro do tabuleiro
        val centroX = w / 2f
        val centroY = h / 2f
        
        // Calcula as coordenadas dos 9 nós (grid 3x3)
        for (i in 0..8) {
            val col = i % 3
            val row = i / 3
            coordenadasNos[i] = PointF(
                centroX - metadeTamanho + metadeTamanho * col,
                centroY - metadeTamanho + metadeTamanho * row
            )
        }
        
        // Reload bitmaps
        bitmapJogador = null
        bitmapCpu = null
        disporCena(w, h)
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        desenharCena(canvas)
    }
    
    private fun desenharLinhas(canvas: Canvas) {
        // IMPORTANTE: O tabuleiro do jogo "Tirucoco do Meio" é formado por:
        // - 2 linhas diagonais (passam pelo centro)
        // - 1 linha vertical (centro)
        // - 1 linha horizontal (centro)
        // As peças ficam nas 9 intersecções (cantos, centro das bordas, e centro)
        
        // Diagonal principal: 0 -> 4 -> 8 (top-left to bottom-right)
        canvas.drawLine(
            coordenadasNos[0].x, coordenadasNos[0].y,
            coordenadasNos[8].x, coordenadasNos[8].y,
            pincelDiagonal
        )
        
        // Diagonal secundária: 2 -> 4 -> 6 (top-right to bottom-left)
        canvas.drawLine(
            coordenadasNos[2].x, coordenadasNos[2].y,
            coordenadasNos[6].x, coordenadasNos[6].y,
            pincelDiagonal
        )
        
        // Linha vertical central: 1 -> 4 -> 7
        canvas.drawLine(
            coordenadasNos[1].x, coordenadasNos[1].y,
            coordenadasNos[7].x, coordenadasNos[7].y,
            pincelLinhaPrincipal
        )
        
        // Linha horizontal central: 3 -> 4 -> 5
        canvas.drawLine(
            coordenadasNos[3].x, coordenadasNos[3].y,
            coordenadasNos[5].x, coordenadasNos[5].y,
            pincelLinhaPrincipal
        )
    }
    
    private fun desenharNos(canvas: Canvas) {
        // Desenha pequenos círculos nos 9 pontos de interseção
        val raioNo = tamanhoTabuleiro * 0.018f
        for (i in 0..8) {
            canvas.drawCircle(coordenadasNos[i].x, coordenadasNos[i].y, raioNo, pincelNo)
        }
    }
    
    private fun desenharJogadasDisponiveis(canvas: Canvas) {
        val motor = motorJogo ?: return
        val jogadasDisponiveis = motor.obterJogadasDisponiveis()
        
        if (motor.indicePecaSelecionada != null) {
            val raioJogada = tamanhoTabuleiro * 0.06f
            for (indiceCelula in jogadasDisponiveis) {
                canvas.drawCircle(
                    coordenadasNos[indiceCelula].x, 
                    coordenadasNos[indiceCelula].y, 
                    raioJogada, 
                    pincelJogadasDisponiveis
                )
            }
        }
    }
    
    private fun desenharPecas(canvas: Canvas) {
        val motor = motorJogo ?: return
        
        // Load bitmaps if needed (circular)
        if (bitmapJogador == null) {
            bitmapJogador = carregarBitmapCircular(recursoEstiloJogador)
        }
        if (bitmapCpu == null) {
            bitmapCpu = carregarBitmapCircular(recursoEstiloCpu)
        }
        
        val tamanhoPeca = tamanhoTabuleiro * 0.15f
        
        // Draw player pieces
        for ((index, indiceCelula) in motor.pecasJogador.withIndex()) {
            val cx = coordenadasNos[indiceCelula].x
            val cy = coordenadasNos[indiceCelula].y
            val isSelected = motor.vezDoJogador && motor.indicePecaSelecionada == index
            
            if (isSelected) {
                canvas.drawCircle(cx, cy, tamanhoPeca * 0.65f, pincelSelecionado)
            }
            
            bitmapJogador?.let { bitmap ->
                val rect = RectF(
                    cx - tamanhoPeca / 2,
                    cy - tamanhoPeca / 2,
                    cx + tamanhoPeca / 2,
                    cy + tamanhoPeca / 2
                )
                canvas.drawBitmap(bitmap, null, rect, null)
            }
        }
        
        // Draw CPU pieces
        for ((index, indiceCelula) in motor.pecasCpu.withIndex()) {
            val cx = coordenadasNos[indiceCelula].x
            val cy = coordenadasNos[indiceCelula].y
            val isSelected = !motor.vezDoJogador && motor.indicePecaSelecionada == index
            
            if (isSelected) {
                canvas.drawCircle(cx, cy, tamanhoPeca * 0.65f, pincelSelecionado)
            }
            
            bitmapCpu?.let { bitmap ->
                val rect = RectF(
                    cx - tamanhoPeca / 2,
                    cy - tamanhoPeca / 2,
                    cx + tamanhoPeca / 2,
                    cy + tamanhoPeca / 2
                )
                canvas.drawBitmap(bitmap, null, rect, null)
            }
        }
    }
    
    private fun carregarBitmapCircular(idRecurso: Int): Bitmap? {
        return try {
            val drawable = ContextCompat.getDrawable(context, idRecurso)
            val size = (tamanhoTabuleiro * 0.15f).toInt().coerceAtLeast(1)
            
            // Criar bitmap quadrado
            val srcBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val srcCanvas = Canvas(srcBitmap)
            drawable?.setBounds(0, 0, size, size)
            drawable?.draw(srcCanvas)
            
            // Criar bitmap circular
            val bitmapCircular = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmapCircular)
            
            val paint = Paint().apply {
                isAntiAlias = true
                shader = BitmapShader(srcBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            }
            
            val radius = size / 2f
            canvas.drawCircle(radius, radius, radius, paint)
            
            bitmapCircular
        } catch (e: Exception) {
            null
        }
    }
    
    private fun obterCelulaDoToque(x: Float, y: Float): Int {
        // Encontra o nó mais próximo do toque
        var noMaisProximo = 0
        var distMinima = Float.MAX_VALUE
        
        for (i in 0..8) {
            val dx = x - coordenadasNos[i].x
            val dy = y - coordenadasNos[i].y
            val distancia = dx * dx + dy * dy
            if (distancia < distMinima) {
                distMinima = distancia
                noMaisProximo = i
            }
        }
        
        // Só aceita se estiver razoavelmente perto
        val limiar = tamanhoTabuleiro * 0.15f
        return if (distMinima < limiar * limiar) disp(noMaisProximo) else -1
    }
    
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val indiceCelula = obterCelulaDoToque(event.x, event.y)
            if (indiceCelula >= 0) {
                ouvinteCliqueCelula?.invoke(indiceCelula)
            }
            return true
        }
        return true
    }

    // ---------------------------------------------------------------- cena em perspectiva (3D)
    private var cosP = 0.62f
    private var sinP = 0.79f
    private var ultimaChaveCam = -1f
    /** Convidado vê o tabuleiro virado, para ter as suas peças em baixo. */
    var invertido = false
    private fun disp(c: Int) = if (invertido) 8 - c else c
    private var texturaTabuleiro: Bitmap? = null

    fun definirTexturaTabuleiro(idRecurso: Int) { texturaTabuleiro = BitmapFactory.decodeResource(resources, idRecurso); invalidate() }
    private var sceneR = 0f; private var sceneCx = 0f; private var sceneCy = 0f
    private val ax = FloatArray(6); private val ay = FloatArray(6); private var animInicial = false
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val pincelBitmap = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val pt = FloatArray(3)

    /** Projecta (u, v, altura) do mundo para o ecrã: tabuleiro inclinado com perspectiva. */
    private fun proj(u: Float, v: Float, h: Float, out: FloatArray = pt) {
        val y2 = v * cosP - h * sinP
        val z = -v * sinP - h * cosP
        val s = 4f / (4f + z)
        out[0] = sceneCx + u * s * sceneR; out[1] = sceneCy + y2 * s * sceneR; out[2] = s
    }

    private fun disporCena(w: Int, h: Int) {
        ConfigCamara.load(context)
        val a = Math.toRadians(ConfigCamara.inclinacao.toDouble())
        cosP = Math.cos(a).toFloat(); sinP = Math.sin(a).toFloat()
        val escalaProxima = 4f / (4f - 1.12f * sinP)                       // a aresta mais próxima não pode sair do ecrã
        sceneR = minOf(w * 0.34f * ConfigCamara.zoom, w * 0.48f / (1.12f * escalaProxima)); sceneCx = w / 2f; sceneCy = h / 2f
        ultimaChaveCam = ConfigCamara.inclinacao * 1000f + ConfigCamara.zoom
        for (i in 0..8) { proj((i % 3 - 1) * 0.85f, (i / 3 - 1) * 0.85f, 0f); coordenadasNos[i] = PointF(pt[0], pt[1]) }
        animInicial = false
    }

    private fun bloco(hh: Float): Path {
        val e = 1.12f; val p = Path(); val c = arrayOf(-e to -e, e to -e, e to e, -e to e)
        c.forEachIndexed { i, (u, v) -> proj(u, v, hh); if (i == 0) p.moveTo(pt[0], pt[1]) else p.lineTo(pt[0], pt[1]) }
        p.close(); return p
    }

    private fun oval(canvas: Canvas, x: Float, y: Float, rx: Float, ry: Float, paint: Paint) =
        canvas.drawOval(RectF(x - rx, y - ry, x + rx, y + ry), paint)

    private fun desenharCena(canvas: Canvas) {
        if (ConfigCamara.inclinacao * 1000f + ConfigCamara.zoom != ultimaChaveCam) disporCena(width, height)
        val eng = motorJogo
        fill.style = Paint.Style.FILL
        fill.color = 0xFF8A5A00.toInt(); canvas.drawPath(bloco(-0.16f), fill)                       // espessura
        val top = bloco(0f)
        val tex = texturaTabuleiro
        if (tex != null) {                                    // a imagem do tabuleiro cobre a placa, em perspectiva
            val e = 1.12f; val dst = FloatArray(8); var k = 0
            for ((u, v) in listOf(-e to -e, e to -e, e to e, -e to e)) { proj(u, v, 0f); dst[k++] = pt[0]; dst[k++] = pt[1] }
            val tw = tex.width.toFloat(); val th = tex.height.toFloat()
            val m = Matrix(); m.setPolyToPoly(floatArrayOf(0f, 0f, tw, 0f, tw, th, 0f, th), 0, dst, 0, 4)
            canvas.save(); canvas.clipPath(top)
            canvas.drawBitmap(tex, m, pincelBitmap)
            fill.color = 0x66050B1A; canvas.drawPath(top, fill)                                      // escurece p/ as linhas se lerem
            canvas.restore()
        } else { fill.color = 0xD9091430.toInt(); canvas.drawPath(top, fill) }
        stroke.color = 0xFFFFCC00.toInt(); stroke.strokeWidth = tamanhoTabuleiro * 0.012f; stroke.strokeJoin = Paint.Join.ROUND; canvas.drawPath(top, stroke)
        desenharLinhas(canvas); desenharNos(canvas)
        if (eng == null) return

        val t = (System.currentTimeMillis() % 100000L) / 160f
        var animando = eng.indicePecaSelecionada != null
        if (eng.indicePecaSelecionada != null) {                           // destinos possíveis a pulsar
            for (celula in eng.obterJogadasDisponiveis()) {
                fill.color = 0xFF00D4FF.toInt(); fill.alpha = (90 + 60 * Math.sin(t.toDouble())).toInt()
                oval(canvas, coordenadasNos[disp(celula)].x, coordenadasNos[disp(celula)].y, tamanhoTabuleiro * 0.075f, tamanhoTabuleiro * 0.045f, fill)
            }
        }
        if (bitmapJogador == null) bitmapJogador = carregarBitmapCircular(recursoEstiloJogador)
        if (bitmapCpu == null) bitmapCpu = carregarBitmapCircular(recursoEstiloCpu)
        for (id in 0..5) {
            val celula = if (id < 3) eng.pecasJogador[id] else eng.pecasCpu[id - 3]
            val dc = disp(celula); val tu = (dc % 3 - 1) * 0.85f; val tv = (dc / 3 - 1) * 0.85f
            if (!animInicial) { ax[id] = tu; ay[id] = tv }
            ax[id] += (tu - ax[id]) * 0.28f; ay[id] += (tv - ay[id]) * 0.28f
            if (abs(tu - ax[id]) > 0.003f || abs(tv - ay[id]) > 0.003f) animando = true
        }
        animInicial = true
        for (id in (0..5).sortedBy { ay[it] }) {                        // de trás para a frente
            val mine = id < 3
            val sel = eng.indicePecaSelecionada == (if (mine) id else id - 3) && eng.vezDoJogador == mine
            val oscilacao = if (sel) 0.10f + 0.04f * Math.sin(t.toDouble()).toFloat() else 0.03f
            proj(ax[id], ay[id], 0f); val gx = pt[0]; val gy = pt[1]; val s = pt[2]
            proj(ax[id], ay[id], oscilacao + 0.17f); val cx = pt[0]; val cy = pt[1]
            val size = tamanhoTabuleiro * 0.155f * s
            val team = ContextCompat.getColor(context, if (mine) R.color.jogo_jogador else R.color.jogo_cpu)
            fill.color = 0x66000000; fill.alpha = (102 - oscilacao * 200).toInt().coerceIn(30, 102)       // sombra
            oval(canvas, gx, gy, size * 0.5f, size * 0.17f, fill)
            if (sel) { stroke.color = 0xFFFFCC00.toInt(); stroke.strokeWidth = size * 0.07f; oval(canvas, gx, gy, size * 0.6f, size * 0.22f, stroke) }
            (if (mine) bitmapJogador else bitmapCpu)?.let { canvas.drawBitmap(it, null, RectF(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2), pincelBitmap) }
            stroke.color = team; stroke.strokeWidth = size * 0.07f; canvas.drawCircle(cx, cy, size / 2, stroke)
        }
        if (animando) postInvalidateOnAnimation()
    }
}
