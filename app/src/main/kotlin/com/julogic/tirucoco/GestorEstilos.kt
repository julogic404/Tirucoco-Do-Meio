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

class GestorEstilos(private val context: Context) {
    
    private val prefs = GestorPreferencias(context)
    
    data class InfoEstilo(
        val id: Int,
        val idNome: Int,
        val idRecursoImagem: Int,
        val requisitoDesbloqueio: Int
    )
    
    // Peças (jogador e computador usam a mesma lista); desbloqueiam por vitórias contra o computador
    val todosEstilos = listOf(
        InfoEstilo(0, R.string.estilo_1, R.drawable.skin_1, 0),
        InfoEstilo(1, R.string.estilo_2, R.drawable.skin_2, 0),
        InfoEstilo(2, R.string.estilo_3, R.drawable.skin_3, 3),
        InfoEstilo(3, R.string.estilo_4, R.drawable.skin_4, 5),
        InfoEstilo(4, R.string.estilo_5, R.drawable.skin_5, 10),
        InfoEstilo(5, R.string.estilo_6, R.drawable.skin_6, 10),
        InfoEstilo(6, R.string.estilo_7, R.drawable.skin_7, 15),
        InfoEstilo(7, R.string.estilo_8, R.drawable.skin_8, 15),
        InfoEstilo(8, R.string.estilo_9, R.drawable.skin_9, 20),
        InfoEstilo(9, R.string.estilo_10, R.drawable.skin_10, 25),
        InfoEstilo(10, R.string.estilo_11, R.drawable.skin_11, 30),
        InfoEstilo(11, R.string.estilo_12, R.drawable.skin_12, 40),
        InfoEstilo(12, R.string.estilo_13, R.drawable.skin_13, 50),
        InfoEstilo(13, R.string.estilo_14, R.drawable.skin_14, 75),
        InfoEstilo(14, R.string.estilo_15, R.drawable.skin_15, 100),
        InfoEstilo(15, R.string.estilo_16, R.drawable.skin_16, 150),
        InfoEstilo(16, R.string.estilo_17, R.drawable.skin_17, 200),
        InfoEstilo(17, R.string.estilo_18, R.drawable.skin_18, 250),
        InfoEstilo(18, R.string.estilo_19, R.drawable.skin_19, 300),
        InfoEstilo(19, R.string.estilo_20, R.drawable.skin_20, 500)
    )

    // Tabuleiros: textura da placa; desbloqueiam por nível
    val estilosTabuleiro = listOf(
        InfoEstilo(0, R.string.tabuleiro_1, R.drawable.board_1, 1),
        InfoEstilo(1, R.string.tabuleiro_2, R.drawable.board_2, 2),
        InfoEstilo(2, R.string.tabuleiro_3, R.drawable.board_3, 3),
        InfoEstilo(3, R.string.tabuleiro_4, R.drawable.board_4, 5),
        InfoEstilo(4, R.string.tabuleiro_5, R.drawable.board_5, 7),
        InfoEstilo(5, R.string.tabuleiro_6, R.drawable.board_6, 9),
        InfoEstilo(6, R.string.tabuleiro_7, R.drawable.board_7, 12),
        InfoEstilo(7, R.string.tabuleiro_8, R.drawable.board_8, 15),
        InfoEstilo(8, R.string.tabuleiro_9, R.drawable.board_9, 18),
        InfoEstilo(9, R.string.tabuleiro_10, R.drawable.board_10, 22)
    )

    // Fundos (ambiente do ecrã de jogo): todos livres
    val estilosFundo = listOf(
        InfoEstilo(0, R.string.fundo_1, R.drawable.background_1, 0),
        InfoEstilo(1, R.string.fundo_2, R.drawable.background_2, 0),
        InfoEstilo(2, R.string.fundo_3, R.drawable.background_3, 0),
        InfoEstilo(3, R.string.fundo_4, R.drawable.background_4, 0),
        InfoEstilo(4, R.string.fundo_5, R.drawable.background_5, 0),
        InfoEstilo(5, R.string.fundo_6, R.drawable.background_6, 0),
        InfoEstilo(6, R.string.fundo_7, R.drawable.background_7, 0),
        InfoEstilo(7, R.string.fundo_8, R.drawable.background_8, 0),
        InfoEstilo(8, R.string.fundo_9, R.drawable.background_9, 0),
        InfoEstilo(9, R.string.fundo_10, R.drawable.background_10, 0)
    )

    /** Em builds de debug tudo vem desbloqueado, para testar à vontade. */
    private fun modoDepuracao() = (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0

    /** Tabuleiros desbloqueiam por nível (como na versão web). */
    fun tabuleiroDesbloqueado(estilo: InfoEstilo): Boolean = modoDepuracao() || Progressao(context).nivel >= estilo.requisitoDesbloqueio

    fun estiloDesbloqueado(estilo: InfoEstilo): Boolean = modoDepuracao() || estiloDesbloqueadoReal(estilo)

    /** Regra verdadeira de desbloqueio (usada nas conquistas, mesmo em debug). */
    fun estiloDesbloqueadoReal(estilo: InfoEstilo): Boolean = prefs.obterTotalVitorias() >= estilo.requisitoDesbloqueio
    
    fun obterImagemEstilo(idEstilo: Int): Int {
        return todosEstilos.find { it.id == idEstilo }?.idRecursoImagem 
            ?: R.drawable.skin_1
    }
    
    fun obterImagemEstiloTabuleiro(idTabuleiro: Int): Int {
        return estilosTabuleiro.find { it.id == idTabuleiro }?.idRecursoImagem 
            ?: R.drawable.board_1
    }
    
    fun obterImagemFundo(id: Int): Int =
        estilosFundo.find { it.id == id }?.idRecursoImagem ?: R.drawable.background_1

    fun obterEstiloPorId(idEstilo: Int): InfoEstilo? {
        return todosEstilos.find { it.id == idEstilo }
    }
}