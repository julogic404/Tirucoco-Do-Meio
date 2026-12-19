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
import android.media.AudioAttributes
import android.media.SoundPool
import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class GestorSons(private val context: Context) {
    
    private val soundPool: SoundPool
    private var somClique: Int = 0
    private var somJogada: Int = 0
    private var somVitoria: Int = 0
    private var somDerrota: Int = 0
    private var carregado = false
    
    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }
    
    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(audioAttributes)
            .build()
        
        // Carrega os sons da pasta res/raw/
        // Se os arquivos não existirem, usa feedback háptico
        try {
            somClique = soundPool.load(context, R.raw.sound_click, 1)
            somJogada = soundPool.load(context, R.raw.sound_move, 1)
            somVitoria = soundPool.load(context, R.raw.sound_win, 1)
            somDerrota = soundPool.load(context, R.raw.sound_lose, 1)
            carregado = true
        } catch (e: Exception) {
            // Sons não encontrados, usará vibração
            carregado = false
        }
        
        soundPool.setOnLoadCompleteListener { _, _, status ->
            carregado = status == 0
        }
    }
    
    fun tocarClique() {
        if (carregado && somClique != 0) {
            soundPool.play(somClique, 0.5f, 0.5f, 1, 0, 1.0f)
        }
        vibrarCurta()
    }
    
    fun tocarJogada() {
        if (carregado && somJogada != 0) {
            soundPool.play(somJogada, 0.6f, 0.6f, 1, 0, 1.0f)
        }
        vibrarMedia()
    }
    
    fun tocarVitoria() {
        if (carregado && somVitoria != 0) {
            soundPool.play(somVitoria, 1.0f, 1.0f, 1, 0, 1.0f)
        }
        vibrarSucesso()
    }
    
    fun tocarDerrota() {
        if (carregado && somDerrota != 0) {
            soundPool.play(somDerrota, 0.8f, 0.8f, 1, 0, 1.0f)
        }
        vibrarFalha()
    }
    
    private fun vibrarCurta() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(30)
        }
    }
    
    private fun vibrarMedia() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }
    
    private fun vibrarSucesso() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pattern = longArrayOf(0, 100, 50, 100, 50, 150)
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 100, 50, 100, 50, 150), -1)
        }
    }
    
    private fun vibrarFalha() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(200)
        }
    }
    
    fun release() {
        soundPool.release()
    }
}