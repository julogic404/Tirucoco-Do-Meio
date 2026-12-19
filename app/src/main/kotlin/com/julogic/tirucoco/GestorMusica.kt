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
import android.media.MediaPlayer

/**
 * Música de fundo em loop sem corte audível: dois MediaPlayer ligados com setNextMediaPlayer.
 * Quando o primeiro chega ao fim, o segundo (já preparado) arranca de imediato; o que acabou é
 * libertado e substituído por um novo, pronto para a volta seguinte.
 * Se não for possível criar o segundo player, cai para o isLooping normal.
 */
class GestorMusica(private val context: Context) {

    private var current: MediaPlayer? = null
    private var next: MediaPlayer? = null

    init {
        current = create()
        next = create()
        cadeia()
    }

    private fun create(): MediaPlayer? = try {
        MediaPlayer.create(context, R.raw.musica)
    } catch (e: Exception) {
        e.printStackTrace(); null
    }

    /** Liga o player actual ao seguinte e prepara a troca quando o actual terminar. */
    private fun cadeia() {
        val c = current ?: return
        val n = next
        try {
            if (n == null) {
                c.isLooping = true                      // alternativa: loop simples
                return
            }
            c.isLooping = false
            c.setNextMediaPlayer(n)
            c.setOnCompletionListener { finished ->
                // o "next" já arrancou sozinho: passa a ser o actual
                current = next
                next = create()
                finished.release()
                cadeia()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            c.isLooping = true
        }
    }

    fun play() {
        try {
            current?.let { if (!it.isPlaying) it.start() }
        } catch (e: Exception) { e.printStackTrace() }
    }

    fun pause() {
        try {
            current?.let { if (it.isPlaying) it.pause() }
        } catch (e: Exception) { e.printStackTrace() }
    }

    /** Pára e volta ao início, deixando tudo pronto para um novo play(). */
    fun stop() {
        libertarReprodutores()
        current = create()
        next = create()
        cadeia()
    }

    fun release() = libertarReprodutores()

    fun isPlaying(): Boolean = try { current?.isPlaying == true } catch (e: Exception) { false }

    private fun libertarReprodutores() {
        try { current?.setOnCompletionListener(null); current?.release() } catch (e: Exception) { e.printStackTrace() }
        try { next?.release() } catch (e: Exception) { e.printStackTrace() }
        current = null; next = null
    }
}
