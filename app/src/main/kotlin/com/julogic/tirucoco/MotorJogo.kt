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

import kotlinx.coroutines.*

class MotorJogo(
    private val modoJogo: ModoJogo,
    var dificuldade: Dificuldade,
    private val listener: OuvinteJogo
) {
    
    interface OuvinteJogo {
        fun aoSelecionarPeca(indicePeca: Int)
        fun aoMoverPeca(from: Int, to: Int)
        fun aoMudarVez(vezDoJogador: Boolean)
        fun aoCpuAPensar(aPensar: Boolean)
        fun aoVitoria(vencedor: Vencedor)
        fun aoEmpate()
    }
    
    companion object {
        val COMBOS_VITORIA = listOf(
            listOf(0, 4, 8),
            listOf(2, 4, 6),
            listOf(1, 4, 7),
            listOf(3, 4, 5)
        )
        
        val MAPA_ADJACENCIA = mapOf(
            0 to listOf(1, 3, 4),
            1 to listOf(0, 2, 4),
            2 to listOf(1, 4, 5),
            3 to listOf(0, 4, 6),
            4 to listOf(0, 1, 2, 3, 5, 6, 7, 8),
            5 to listOf(2, 4, 8),
            6 to listOf(3, 4, 7),
            7 to listOf(4, 6, 8),
            8 to listOf(4, 5, 7)
        )
    }
    
    var pecasJogador = mutableListOf(6, 7, 8)
        private set
    var pecasCpu = mutableListOf(0, 1, 2)
        private set
    var indicePecaSelecionada: Int? = null
        private set
    var vezDoJogador = true
        private set
    /** Quem começa a próxima partida: o vencedor da anterior (num empate, alterna). A 1.ª partida é do jogador. */
    private var jogadorComeca = true
    var pontosJogador = 0
        private set
    var pontosCpu = 0
        private set
    
    private val jogadorCpu = JogadorCPU()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var tarefaCpu: Job? = null
    
    private val vistas = HashMap<String, Int>()
    private var contadorJogadas = 0

    /** Empate: mesma posição 3 vezes ou 60 jogadas sem vencedor. */
    private fun empatou(): Boolean {
        contadorJogadas++
        val k = pecasJogador.sorted().toString() + pecasCpu.sorted() + vezDoJogador
        val n = (vistas[k] ?: 0) + 1; vistas[k] = n
        return n >= 3 || contadorJogadas >= 60
    }

    fun reiniciarTabuleiro() {
        vistas.clear(); contadorJogadas = 0
        tarefaCpu?.cancel()
        pecasJogador = mutableListOf(6, 7, 8)
        pecasCpu = mutableListOf(0, 1, 2)
        indicePecaSelecionada = null
        vezDoJogador = jogadorComeca
        listener.aoMudarVez(vezDoJogador)
        if (modoJogo == ModoJogo.PVC && !vezDoJogador) agendarVezCpu()
    }
    
    /** Online: lado deste dispositivo (0 = jogador de baixo/anfitrião, 1 = adversário); -1 = ambos (mesmo dispositivo). */
    var ladoLocal = -1
    private var aplicandoJogadaRemota = false

    /** Aplica uma jogada recebida do outro dispositivo. */
    fun aplicarJogadaRemota(from: Int, to: Int) {
        aplicandoJogadaRemota = true
        try { aoClicarCelula(from); aoClicarCelula(to) } finally { aplicandoJogadaRemota = false }
    }

    fun aoClicarCelula(indiceCelula: Int) {
        if (ladoLocal >= 0 && !aplicandoJogadaRemota && (if (vezDoJogador) 0 else 1) != ladoLocal) return
        if (modoJogo == ModoJogo.PVC && !vezDoJogador) return
        
        if (vezDoJogador) {
            tratarCliqueJogador(indiceCelula, pecasJogador)
        } else if (modoJogo == ModoJogo.PVP) {
            tratarCliqueJogador(indiceCelula, pecasCpu)
        }
    }
    
    private fun tratarCliqueJogador(indiceCelula: Int, pecas: MutableList<Int>) {
        val indicePeca = pecas.indexOf(indiceCelula)
        
        if (indicePecaSelecionada == null) {
            if (indicePeca != -1) {
                indicePecaSelecionada = indicePeca
                listener.aoSelecionarPeca(indicePeca)
            }
        } else {
            if (indicePeca != -1) {
                indicePecaSelecionada = indicePeca
                listener.aoSelecionarPeca(indicePeca)
                return
            }
            
            val from = pecas[indicePecaSelecionada!!]
            if (celulaLivre(indiceCelula) && saoAdjacentes(from, indiceCelula)) {
                val posicaoAntiga = pecas[indicePecaSelecionada!!]
                pecas[indicePecaSelecionada!!] = indiceCelula
                listener.aoMoverPeca(posicaoAntiga, indiceCelula)
                
                if (verificarVitoria(pecas)) {
                    val vencedor = if (vezDoJogador) Vencedor.PLAYER else 
                        if (modoJogo == ModoJogo.PVP) Vencedor.PLAYER2 else Vencedor.CPU
                    if (vencedor == Vencedor.PLAYER) pontosJogador++ else pontosCpu++
                    jogadorComeca = vencedor == Vencedor.PLAYER
                    listener.aoVitoria(vencedor)
                    return
                }
                
                indicePecaSelecionada = null
                vezDoJogador = !vezDoJogador
                if (empatou()) { jogadorComeca = !jogadorComeca; listener.aoEmpate(); return }
                listener.aoMudarVez(vezDoJogador)
                
                if (modoJogo == ModoJogo.PVC && !vezDoJogador) {
                    agendarVezCpu()
                }
            }
        }
    }
    
    private fun agendarVezCpu() {
        listener.aoCpuAPensar(true)
        
        tarefaCpu = scope.launch {
            // Delay mínimo para feedback visual
            val atrasoMinimo = if (dificuldade == Dificuldade.HARD) 400L else 300L
            val horaInicio = System.currentTimeMillis()
            
            // Executa cálculo da CPU em background
            val jogada = withContext(Dispatchers.Default) {
                jogadorCpu.encontrarMelhorJogada(
                    pecasJogador.toList(),
                    pecasCpu.toList(),
                    dificuldade
                )
            }
            
            // Garante delay mínimo para UX
            val decorrido = System.currentTimeMillis() - horaInicio
            if (decorrido < atrasoMinimo) {
                delay(atrasoMinimo - decorrido)
            }
            
            listener.aoCpuAPensar(false)
            executarVezCpu(jogada)
        }
    }
    
    private fun executarVezCpu(jogada: JogadorCPU.Jogada?) {
        if (jogada != null) {
            val posicaoAntiga = pecasCpu[jogada.indicePeca]
            pecasCpu[jogada.indicePeca] = jogada.celulaDestino
            listener.aoMoverPeca(posicaoAntiga, jogada.celulaDestino)
            
            if (verificarVitoria(pecasCpu)) {
                pontosCpu++
                jogadorComeca = false
                listener.aoVitoria(Vencedor.CPU)
                return
            }
        }
        
        vezDoJogador = true
        if (empatou()) { jogadorComeca = !jogadorComeca; listener.aoEmpate(); return }
        listener.aoMudarVez(true)
    }
    
    fun celulaLivre(indiceCelula: Int): Boolean {
        return !pecasJogador.contains(indiceCelula) && !pecasCpu.contains(indiceCelula)
    }
    
    fun saoAdjacentes(from: Int, to: Int): Boolean {
        return MAPA_ADJACENCIA[from]?.contains(to) == true
    }
    
    fun obterJogadasDisponiveis(): List<Int> {
        val pecas = if (vezDoJogador) pecasJogador else pecasCpu
        
        if (indicePecaSelecionada == null) {
            return pecas.toList()
        }
        
        val from = pecas[indicePecaSelecionada!!]
        return (0..8).filter { celulaLivre(it) && saoAdjacentes(from, it) }
    }
    
    private fun verificarVitoria(pecas: List<Int>): Boolean {
        return COMBOS_VITORIA.any { combinacao ->
            combinacao.all { pecas.contains(it) }
        }
    }
    
    fun onDestroy() {
        scope.cancel()
    }
}