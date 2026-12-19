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
import android.content.SharedPreferences

class GestorPreferencias(context: Context) {
    
    companion object {
        private const val NOME_PREFS = "tirucoco_prefs"
        private const val CHAVE_SOM_ATIVO = "sound_enabled"
        private const val CHAVE_MUSICA_ATIVA = "music_enabled"
        private const val CHAVE_TEMA_ESCURO = "dark_theme"
        private const val CHAVE_DIFICULDADE_DIFICIL = "hard_difficulty"
        private const val CHAVE_TOTAL_VITORIAS = "total_wins"
        private const val CHAVE_ESTILO_JOGADOR_SELECIONADO = "selected_player_skin"
        private const val CHAVE_ESTILO_CPU_SELECIONADO = "selected_cpu_skin"
        private const val CHAVE_ESTILO_TABULEIRO_SELECIONADO = "selected_board_skin"
        private const val CHAVE_CONQUISTAS_DESBLOQUEADAS = "unlocked_achievements"
        private const val CHAVE_IDIOMA = "language"
    }
    
    private val prefs: SharedPreferences = 
        context.getSharedPreferences(NOME_PREFS, Context.MODE_PRIVATE)
    
    fun somAtivo(): Boolean = prefs.getBoolean(CHAVE_SOM_ATIVO, true)
    fun definirSomAtivo(enabled: Boolean) = prefs.edit().putBoolean(CHAVE_SOM_ATIVO, enabled).apply()
    
    fun musicaAtiva(): Boolean = prefs.getBoolean(CHAVE_MUSICA_ATIVA, true)
    fun definirMusicaAtiva(enabled: Boolean) = prefs.edit().putBoolean(CHAVE_MUSICA_ATIVA, enabled).apply()
    
    fun temaEscuro(): Boolean = prefs.getBoolean(CHAVE_TEMA_ESCURO, true)
    fun definirTemaEscuro(escuro: Boolean) = prefs.edit().putBoolean(CHAVE_TEMA_ESCURO, escuro).apply()
    
    fun obterNivelDificuldade(): Int = if (prefs.contains("difficulty_level")) prefs.getInt("difficulty_level", 1) else if (dificuldadeDificil()) 2 else 1
    fun definirNivelDificuldade(nivel: Int) = prefs.edit().putInt("difficulty_level", nivel.coerceIn(0, 3)).apply()
    fun dificuldadeDificil(): Boolean = prefs.getBoolean(CHAVE_DIFICULDADE_DIFICIL, false)
    fun definirDificuldadeDificil(dificil: Boolean) = prefs.edit().putBoolean(CHAVE_DIFICULDADE_DIFICIL, dificil).apply()
    
    fun obterTotalVitorias(): Int = prefs.getInt(CHAVE_TOTAL_VITORIAS, 0)
    fun incrementarTotalVitorias(): Int {
        val novasVitorias = obterTotalVitorias() + 1
        prefs.edit().putInt(CHAVE_TOTAL_VITORIAS, novasVitorias).apply()
        return novasVitorias
    }
    
    fun obterEstiloJogadorSelecionado(): Int = prefs.getInt(CHAVE_ESTILO_JOGADOR_SELECIONADO, 0)
    fun definirEstiloJogadorSelecionado(idEstilo: Int) = prefs.edit().putInt(CHAVE_ESTILO_JOGADOR_SELECIONADO, idEstilo).apply()
    
    fun obterEstiloCpuSelecionado(): Int = prefs.getInt(CHAVE_ESTILO_CPU_SELECIONADO, 1)
    fun definirEstiloCpuSelecionado(idEstilo: Int) = prefs.edit().putInt(CHAVE_ESTILO_CPU_SELECIONADO, idEstilo).apply()
    
    fun obterEstiloTabuleiroSelecionado(): Int = prefs.getInt(CHAVE_ESTILO_TABULEIRO_SELECIONADO, 0)
    fun definirEstiloTabuleiroSelecionado(idTabuleiro: Int) = prefs.edit().putInt(CHAVE_ESTILO_TABULEIRO_SELECIONADO, idTabuleiro).apply()
    
    // Idioma - padrão português
    fun obterIdioma(): String = prefs.getString(CHAVE_IDIOMA, "pt") ?: "pt"
    fun definirIdioma(lang: String) = prefs.edit().putString(CHAVE_IDIOMA, lang).apply()
    
    fun obterConquistasDesbloqueadas(): Set<String> = 
        prefs.getStringSet(CHAVE_CONQUISTAS_DESBLOQUEADAS, emptySet()) ?: emptySet()
    
    fun adicionarConquistaDesbloqueada(idConquista: String) {
        val current = obterConquistasDesbloqueadas().toMutableSet()
        current.add(idConquista)
        prefs.edit().putStringSet(CHAVE_CONQUISTAS_DESBLOQUEADAS, current).apply()
    }
}