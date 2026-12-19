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

/** Câmara do tabuleiro: inclinação (0° = vista de cima) e zoom. Guardada em SharedPreferences. */
object ConfigCamara {
    const val INCLINACAO_PADRAO = 52f
    var inclinacao = INCLINACAO_PADRAO
    var zoom = 1f
    /** Fundo do ecrã: id de um fundo (GestorEstilos.estilosFundo) ou AUTO (-1) = o fundo que combina com o tabuleiro escolhido. */
    const val AUTO = -1
    var ambiente = AUTO
    private var loaded = false

    fun load(c: Context) {
        if (loaded) return
        val sp = c.applicationContext.getSharedPreferences("tirucoco_camera", Context.MODE_PRIVATE)
        inclinacao = sp.getFloat("tilt", INCLINACAO_PADRAO); zoom = sp.getFloat("zoom", 1f); ambiente = sp.getInt("env", AUTO); loaded = true
    }

    fun save(c: Context) {
        c.applicationContext.getSharedPreferences("tirucoco_camera", Context.MODE_PRIVATE).edit()
            .putFloat("tilt", inclinacao).putFloat("zoom", zoom).putInt("env", ambiente).apply()
    }
}
