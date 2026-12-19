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

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.julogic.tirucoco.databinding.AtividadeJogoBinding

class AtividadeJogo : AppCompatActivity(), MotorJogo.OuvinteJogo {
    
    private lateinit var binding: AtividadeJogoBinding
    private lateinit var prefs: GestorPreferencias
    private lateinit var gestorSons: GestorSons
    private lateinit var gestorEstilos: GestorEstilos
    private lateinit var gestorConquistas: GestorConquistas
    private lateinit var motorJogo: MotorJogo
    
    private var modoJogo: ModoJogo = ModoJogo.PVC
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AtividadeJogoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        prefs = GestorPreferencias(this)
        gestorSons = GestorSons(this)
        gestorEstilos = GestorEstilos(this)
        gestorConquistas = GestorConquistas(this)
        
        modoJogo = ModoJogo.valueOf(intent.getStringExtra("game_mode") ?: "PVC")
        online = intent.getBooleanExtra("online", false) && SessaoRede.ligacao != null
        souAnfitriao = SessaoRede.eAnfitriao
        if (online) modoJogo = ModoJogo.PVP
        idEstiloAdversario = prefs.obterEstiloCpuSelecionado()
        
        val dificuldade = Dificuldade.values()[prefs.obterNivelDificuldade()]
        motorJogo = MotorJogo(modoJogo, dificuldade, this)
        
        configurarInterface()
        atualizarEstilos()
        atualizarVez(true)
        atualizarPontuacao()
    }
    
    private fun configurarInterface() {
        binding.btnVoltar.setOnClickListener {
            tocarSomClique()
            finish()
        }
        
        binding.btnReiniciar.setOnClickListener {
            tocarSomClique()
            motorJogo.reiniciarTabuleiro()
            atualizarVez(motorJogo.vezDoJogador)
            binding.vistaTabuleiro.invalidate()
        }
        
        binding.btnDefinicoesJogo.setOnClickListener {
            tocarSomClique()
            DialogDefinicoes(
    context = this,
    prefs = prefs,
    aoAlterarTema = {
        motorJogo.dificuldade =
            Dificuldade.values()[prefs.obterNivelDificuldade()]
    },
    aoAlterarIdioma = {
        recreate()
    }
).apply { setOnDismissListener { aplicarAspetoTabuleiro(); binding.vistaTabuleiro.invalidate() } }.show()
        }
        
        binding.btnPersonalizacaoJogo.setOnClickListener {
            tocarSomClique()
            DialogPersonalizacao(this, prefs) {
                atualizarEstilos()
            }.show()
        }
        
        binding.vistaTabuleiro.definirMotorJogo(motorJogo)
        if (online) {
            motorJogo.ladoLocal = if (souAnfitriao) 0 else 1
            binding.vistaTabuleiro.invertido = !souAnfitriao
            binding.btnReiniciar.visibility = android.view.View.GONE
            SessaoRede.ligacao?.let { l ->
                l.aoFechar = {
                    if (!isFinishing) {
                        android.widget.Toast.makeText(this, Visual.t("O adversário desligou-se.", "Opponent disconnected."), android.widget.Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
                l.definirManipulador { line -> aoLinhaRede(line) }
                l.send("HELLO ${prefs.obterEstiloJogadorSelecionado()}")
            }
        }
        binding.vistaTabuleiro.definirOuvinteCliqueCelula { indiceCelula ->
            motorJogo.aoClicarCelula(indiceCelula)
            binding.vistaTabuleiro.invalidate()
        }
        
        // Board background
        aplicarAspetoTabuleiro()
    }
    
    /** Textura da placa = tabuleiro escolhido; fundo do ecrã = ambiente escolhido (ou o mesmo do tabuleiro). */
    private fun aplicarAspetoTabuleiro() {
        ConfigCamara.load(this)
        val recursoTabuleiro = gestorEstilos.obterImagemEstiloTabuleiro(prefs.obterEstiloTabuleiroSelecionado())
        val recursoAmbiente = gestorEstilos.obterImagemFundo(if (ConfigCamara.ambiente == ConfigCamara.AUTO) prefs.obterEstiloTabuleiroSelecionado() else ConfigCamara.ambiente)
        binding.imgFundoTabuleiro.setImageResource(recursoAmbiente)
        binding.vistaTabuleiro.definirTexturaTabuleiro(recursoTabuleiro)
    }

    private fun atualizarEstilos() {
        if (online) {                                   // cada um vê a sua peça e a do adversário
            val mine = gestorEstilos.obterImagemEstilo(prefs.obterEstiloJogadorSelecionado()); val adversario = gestorEstilos.obterImagemEstilo(idEstiloAdversario)
            val p = if (souAnfitriao) mine else adversario; val c = if (souAnfitriao) adversario else mine
            binding.imgPecaJogador.setImageResource(p); binding.imgPecaCpu.setImageResource(c)
            binding.vistaTabuleiro.definirEstiloJogador(p); binding.vistaTabuleiro.definirEstiloCpu(c)
            aplicarAspetoTabuleiro(); return
        }
        val recursoEstiloJogador = gestorEstilos.obterImagemEstilo(prefs.obterEstiloJogadorSelecionado())
val recursoEstiloCpu = gestorEstilos.obterImagemEstilo(prefs.obterEstiloCpuSelecionado())
        
        binding.imgPecaJogador.setImageResource(recursoEstiloJogador)
        binding.imgPecaCpu.setImageResource(recursoEstiloCpu)
        
        binding.vistaTabuleiro.definirEstiloJogador(recursoEstiloJogador)
        binding.vistaTabuleiro.definirEstiloCpu(recursoEstiloCpu)
        
        aplicarAspetoTabuleiro()
    }
    
    private fun atualizarPontuacao() {
        binding.txtPontosJogador.text = motorJogo.pontosJogador.toString()
        binding.txtPontosCpu.text = motorJogo.pontosCpu.toString()
    }
    
    private fun tocarSomClique() {
        if (prefs.somAtivo()) {
            gestorSons.tocarClique()
        }
    }
    
    private fun tocarSomJogada() {
        if (prefs.somAtivo()) {
            gestorSons.tocarJogada()
        }
    }
    
    private fun tocarSomVitoria() {
        if (prefs.somAtivo()) {
            gestorSons.tocarVitoria()
        }
    }
    
    private fun tocarSomDerrota() {
        if (prefs.somAtivo()) {
            gestorSons.tocarDerrota()
        }
    }
    
    // MotorJogo.OuvinteJogo
    
    override fun aoSelecionarPeca(indicePeca: Int) {
        tocarSomClique()
        binding.vistaTabuleiro.invalidate()
    }
    
    private var meiasJogadas = 0
    private var online = false
    private var souAnfitriao = true
    private var aplicandoRemoto = false
    private var idEstiloAdversario = 1
    private val progression by lazy { Progressao(this) }

    override fun aoMoverPeca(from: Int, to: Int) {
        meiasJogadas++
        if (online && !aplicandoRemoto) SessaoRede.ligacao?.send("MOVE $from $to")
        tocarSomJogada()
        binding.vistaTabuleiro.invalidate()
    }
    
    private fun aoLinhaRede(line: String) {
        val p = line.split(" ")
        when (p[0]) {
            "MOVE" -> if (p.size >= 3) {
                aplicandoRemoto = true
                try { motorJogo.aplicarJogadaRemota(p[1].toInt(), p[2].toInt()) } finally { aplicandoRemoto = false }
            }
            "HELLO" -> { idEstiloAdversario = p.getOrNull(1)?.toIntOrNull() ?: idEstiloAdversario; atualizarEstilos() }
        }
    }

    private fun atualizarVez(vezDoJogador: Boolean) {
        if (online) {
            binding.txtVez.text = Visual.t(if (vezDoJogador == souAnfitriao) "A sua vez" else "Vez do adversário", if (vezDoJogador == souAnfitriao) "Your turn" else "Opponent's turn")
            return
        }
        binding.txtVez.text = if (modoJogo == ModoJogo.PVC) Visual.t(if (vezDoJogador) "A sua vez" else "Computador a pensar…", if (vezDoJogador) "Your turn" else "Computer thinking…")
            else Visual.t(if (vezDoJogador) "Vez do Jogador 1" else "Vez do Jogador 2", if (vezDoJogador) "Player 1's turn" else "Player 2's turn")
    }

    override fun aoMudarVez(vezDoJogador: Boolean) {
        atualizarVez(vezDoJogador)
        binding.vistaTabuleiro.invalidate()
    }
    
    override fun aoCpuAPensar(aPensar: Boolean) {
        binding.indicadorCpuAPensar.visibility = if (aPensar) 
            android.view.View.VISIBLE else android.view.View.GONE
    }
    
    override fun aoVitoria(vencedor: Vencedor) {
        atualizarPontuacao()
        
        val jogadorVenceu = if (online) ((vencedor == Vencedor.PLAYER) == souAnfitriao) else vencedor == Vencedor.PLAYER
        
        if (jogadorVenceu) {
            tocarSomVitoria()
            if (modoJogo == ModoJogo.PVC) {
                val novasVitorias = prefs.incrementarTotalVitorias()
                gestorConquistas.verificarNovasConquistas(novasVitorias)
            }
        } else {
            tocarSomDerrota()
        }
        
        val xpAntes = progression.xp
        val desbloqueadosAgora = progression.registarPartida(modoJogo == ModoJogo.PVC, motorJogo.dificuldade.ordinal,
            if (jogadorVenceu) 1 else -1, meiasJogadas)
        Missoes(this, progression).aoPartida(modoJogo == ModoJogo.PVC, motorJogo.dificuldade.ordinal, if (jogadorVenceu) 1 else -1, meiasJogadas)
        meiasJogadas = 0
        val extra = if (modoJogo != ModoJogo.PVC) "" else
            "+${progression.xp - xpAntes} XP  ·  " + Visual.t("Nível", "Level") + " ${progression.nivel}" +
            desbloqueadosAgora.joinToString("") { "\n" + Visual.t("Conquista: ", "Achievement: ") + Visual.t(it.nomePt, it.nomeEn) + " +" + it.recompensa }

        val message = if (online) Visual.t(if (jogadorVenceu) "Venceu!" else "Perdeu", if (jogadorVenceu) "You win!" else "You lose") else when (vencedor) {
            Vencedor.PLAYER -> if (modoJogo == ModoJogo.PVP) 
                getString(R.string.jogador1_venceu) else getString(R.string.venceu)
            Vencedor.CPU, Vencedor.PLAYER2 -> if (modoJogo == ModoJogo.PVP) 
                getString(R.string.jogador2_venceu) else getString(R.string.cpu_venceu)
        }
        
        // Mostra o dialog de vitória e reseta as peças após fechar
        DialogVitoria(this, message, jogadorVenceu, extra) {
            // Callback: reseta as peças para as posições iniciais após vitória
            motorJogo.reiniciarTabuleiro()
            atualizarVez(motorJogo.vezDoJogador)
            binding.vistaTabuleiro.invalidate()
        }.show()
    }
    
    override fun aoEmpate() {
        val pvc = modoJogo == ModoJogo.PVC; val d = motorJogo.dificuldade.ordinal; val xpAntes = progression.xp
        val novas = progression.registarPartida(pvc, d, 0, meiasJogadas)
        Missoes(this, progression).aoPartida(pvc, d, 0, meiasJogadas)
        meiasJogadas = 0
        val extra = if (!pvc) "" else "+${progression.xp - xpAntes} XP  ·  " + Visual.t("Nível", "Level") + " ${progression.nivel}" +
            novas.joinToString("") { "\n" + Visual.t("Conquista: ", "Achievement: ") + Visual.t(it.nomePt, it.nomeEn) + " +" + it.recompensa }
        DialogVitoria(this, Visual.t("Empate", "Draw"), false, extra, true) {
            motorJogo.reiniciarTabuleiro()
            atualizarVez(motorJogo.vezDoJogador)
            binding.vistaTabuleiro.invalidate()
        }.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        motorJogo.onDestroy()
        if (online) { SessaoRede.ligacao?.aoFechar = {}; SessaoRede.close() }
    }
}

enum class Vencedor {
    PLAYER, CPU, PLAYER2
}

enum class Dificuldade {
    EASY, NORMAL, HARD, MASTER
}