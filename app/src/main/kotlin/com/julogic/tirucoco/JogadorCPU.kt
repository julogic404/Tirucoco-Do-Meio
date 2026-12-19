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

import kotlin.math.max
import kotlin.math.min

class JogadorCPU {

    data class Jogada(
        val indicePeca: Int,
        val celulaDestino: Int,
        val pontuacao: Int
    )

    fun encontrarMelhorJogada(
        pecasJogador: List<Int>,
        pecasCpu: List<Int>,
        dificuldade: Dificuldade
    ): Jogada? {

        val jogadas = mutableListOf<Jogada>()

        for (i in 0 until 3) {
            val from = pecasCpu[i]
            for (to in 0 until 9) {
                if (celulaLivre(to, pecasJogador, pecasCpu) && saoAdjacentes(from, to)) {
                    val pontuacao = avaliarJogada(i, to, pecasJogador, pecasCpu)
                    jogadas.add(Jogada(i, to, pontuacao))
                }
            }
        }

        if (jogadas.isEmpty()) return null

        val (skill, safe) = when (dificuldade) {
            Dificuldade.EASY -> 0.1 to false
            Dificuldade.NORMAL -> 0.55 to true
            Dificuldade.HARD -> 0.85 to true
            Dificuldade.MASTER -> 1.0 to true
        }
        ResolvedorTirucoco.escolher(pecasJogador, pecasCpu, skill, safe)?.let { return it }

        // (1) Vitória imediata SEMPRE vence
        jogadas.firstOrNull { it.pontuacao >= 10000 }?.let { return it }

        // (2) HARD -> minimax
        if (dificuldade == Dificuldade.HARD) {
            return decisaoMinimax(pecasJogador, pecasCpu) ?: jogadas.maxBy { it.pontuacao }
        }

        // (3) NORMAL -> joga bem, mas erra às vezes
        return if (Math.random() < 0.6) {
            jogadas.maxBy { it.pontuacao }
        } else {
            jogadas.random()
        }
    }

    // ===================== MINIMAX =====================

    private fun decisaoMinimax(
        pecasJogador: List<Int>,
        pecasCpu: List<Int>
    ): Jogada? {

        var melhorPontuacao = Int.MIN_VALUE
        var melhorJogada: Jogada? = null

        for (i in 0 until 3) {
            val from = pecasCpu[i]
            for (to in 0 until 9) {
                if (!celulaLivre(to, pecasJogador, pecasCpu) || !saoAdjacentes(from, to)) continue

                val proximoCpu = pecasCpu.toMutableList()
                proximoCpu[i] = to

                if (formaLinhaVitoria(proximoCpu)) {
                    return Jogada(i, to, 100000)
                }

                val pontuacao = minimax(
                    cpu = proximoCpu,
                    jogador = pecasJogador,
                    depth = 6,
                    maximizando = false,
                    alpha = Int.MIN_VALUE,
                    beta = Int.MAX_VALUE
                )

                if (pontuacao > melhorPontuacao) {
                    melhorPontuacao = pontuacao
                    melhorJogada = Jogada(i, to, pontuacao)
                }
            }
        }

        return melhorJogada
    }

    private fun minimax(
        cpu: List<Int>,
        jogador: List<Int>,
        depth: Int,
        maximizando: Boolean,
        alpha: Int,
        beta: Int
    ): Int {

        var a = alpha
        var b = beta

        if (formaLinhaVitoria(cpu)) return 10000 + depth
        if (formaLinhaVitoria(jogador)) return -10000 - depth
        if (depth == 0) return avaliarPosicao(jogador, cpu)

        if (maximizando) {
            var melhor = Int.MIN_VALUE
            for (i in 0 until 3) {
                val from = cpu[i]
                for (to in 0 until 9) {
                    if (!celulaLivre(to, jogador, cpu) || !saoAdjacentes(from, to)) continue

                    val next = cpu.toMutableList()
                    next[i] = to

                    val value = minimax(next, jogador, depth - 1, false, a, b)
                    melhor = max(melhor, value)
                    a = max(a, melhor)
                    if (b <= a) return melhor
                }
            }
            return melhor
        } else {
            var melhor = Int.MAX_VALUE
            for (i in 0 until 3) {
                val from = jogador[i]
                for (to in 0 until 9) {
                    if (!celulaLivre(to, jogador, cpu) || !saoAdjacentes(from, to)) continue

                    val next = jogador.toMutableList()
                    next[i] = to

                    val value = minimax(cpu, next, depth - 1, true, a, b)
                    melhor = min(melhor, value)
                    b = min(b, melhor)
                    if (b <= a) return melhor
                }
            }
            return melhor
        }
    }

    // ===================== HEURÍSTICA =====================

    private fun avaliarJogada(
        indicePeca: Int,
        to: Int,
        jogador: List<Int>,
        cpu: List<Int>
    ): Int {

        val testCpu = cpu.toMutableList()
        testCpu[indicePeca] = to

        if (formaLinhaVitoria(testCpu)) return 10000
        if (jogadorPodeVencerNaProxima(jogador, testCpu)) return -9000

        var pontuacao = 0

        for (combinacao in MotorJogo.COMBOS_VITORIA) {
            val contagemCpu = combinacao.count { testCpu.contains(it) }
            val contagemJogador = combinacao.count { jogador.contains(it) }

            if (contagemCpu == 2 && contagemJogador == 0) pontuacao += 3000
            if (contagemJogador == 2 && contagemCpu == 0) pontuacao += 2000
            if (contagemCpu == 1 && contagemJogador == 0) pontuacao += 400
            if (contagemJogador == 1 && contagemCpu == 0) pontuacao -= 600
        }

        if (testCpu.contains(4)) pontuacao += 500

        return pontuacao
    }

    private fun avaliarPosicao(jogador: List<Int>, cpu: List<Int>): Int {
        var pontuacao = 0

        for (combinacao in MotorJogo.COMBOS_VITORIA) {
            val contagemCpu = combinacao.count { cpu.contains(it) }
            val contagemJogador = combinacao.count { jogador.contains(it) }

            if (contagemCpu == 2 && contagemJogador == 0) pontuacao += 4000
            if (contagemJogador == 2 && contagemCpu == 0) pontuacao -= 6000
            if (contagemCpu == 1 && contagemJogador == 0) pontuacao += 300
            if (contagemJogador == 1 && contagemCpu == 0) pontuacao -= 400
        }

        if (cpu.contains(4)) pontuacao += 300
        if (jogador.contains(4)) pontuacao -= 400

        return pontuacao
    }

    // ===================== UTIL =====================

    private fun jogadorPodeVencerNaProxima(jogador: List<Int>, cpu: List<Int>): Boolean {
        for (i in 0 until 3) {
            val from = jogador[i]
            for (to in 0 until 9) {
                if (celulaLivre(to, jogador, cpu) && saoAdjacentes(from, to)) {
                    val test = jogador.toMutableList()
                    test[i] = to
                    if (formaLinhaVitoria(test)) return true
                }
            }
        }
        return false
    }

    private fun formaLinhaVitoria(pecas: List<Int>): Boolean =
        MotorJogo.COMBOS_VITORIA.any { combinacao -> combinacao.all { pecas.contains(it) } }

    private fun celulaLivre(celula: Int, jogador: List<Int>, cpu: List<Int>): Boolean =
        !jogador.contains(celula) && !cpu.contains(celula)

    private fun saoAdjacentes(from: Int, to: Int): Boolean =
        MotorJogo.MAPA_ADJACENCIA[from]?.contains(to) == true
}