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

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.Window
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.julogic.tirucoco.adaptadores.AdaptadorEstiloTabuleiro
import com.julogic.tirucoco.adaptadores.AdaptadorEstiloUnificado
import com.julogic.tirucoco.databinding.DialogPersonalizacaoBinding

class DialogPersonalizacao(
    context: Context,
    private val prefs: GestorPreferencias,
    private val aoAlterarPersonalizacao: () -> Unit
) : Dialog(context) {
    
    private lateinit var binding: DialogPersonalizacaoBinding
    private lateinit var gestorEstilos: GestorEstilos
    private lateinit var adaptadorEstilo: AdaptadorEstiloUnificado
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogPersonalizacaoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        // Definir largura mínima do dialog
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.92).toInt(),
            android.view.WindowManager.LayoutParams.WRAP_CONTENT
        )
        
        gestorEstilos = GestorEstilos(context)
        
        configurarInterface()
    }
    
    private fun configurarInterface() {
        binding.btnFechar.setOnClickListener {
            dismiss()
        }
        
        binding.txtTotalVitorias.text = prefs.obterTotalVitorias().toString()
        
        // Board Skins
        binding.rvEstilosTabuleiro.layoutManager = LinearLayoutManager(
            context, LinearLayoutManager.HORIZONTAL, false
        )
        binding.rvEstilosTabuleiro.adapter = AdaptadorEstiloTabuleiro(
            gestorEstilos.estilosTabuleiro,
            prefs.obterEstiloTabuleiroSelecionado(),
            gestorEstilos
        ) { estiloTabuleiro ->
            prefs.definirEstiloTabuleiroSelecionado(estiloTabuleiro.id)
            (binding.rvEstilosTabuleiro.adapter as AdaptadorEstiloTabuleiro).atualizarSelecao(estiloTabuleiro.id)
            aoAlterarPersonalizacao()
        }
        
        // Skins unificadas (toque = player, long press = CPU)
        binding.rvEstilosPeca.layoutManager = GridLayoutManager(context, 5)
        adaptadorEstilo = AdaptadorEstiloUnificado(
            gestorEstilos.todosEstilos,
            prefs.obterEstiloJogadorSelecionado(),
            prefs.obterEstiloCpuSelecionado(),
            gestorEstilos,
            aoSelecionarJogador = { estilo ->
                if (gestorEstilos.estiloDesbloqueado(estilo)) {
                    prefs.definirEstiloJogadorSelecionado(estilo.id)
                    atualizarIndicadoresSelecionados()
                    aoAlterarPersonalizacao()
                }
            },
            aoSelecionarCpu = { estilo ->
                if (gestorEstilos.estiloDesbloqueado(estilo)) {
                    prefs.definirEstiloCpuSelecionado(estilo.id)
                    atualizarIndicadoresSelecionados()
                    aoAlterarPersonalizacao()
                }
            }
        )
        binding.rvEstilosPeca.adapter = adaptadorEstilo
        
        atualizarIndicadoresSelecionados()
    }
    
    private fun atualizarIndicadoresSelecionados() {
        val estiloJogador = gestorEstilos.obterEstiloPorId(prefs.obterEstiloJogadorSelecionado())
        val estiloCpu = gestorEstilos.obterEstiloPorId(prefs.obterEstiloCpuSelecionado())
        
        estiloJogador?.let {
            binding.imgSelecionadoJogador.setImageResource(it.idRecursoImagem)
        }
        estiloCpu?.let {
            binding.imgSelecionadoCpu.setImageResource(it.idRecursoImagem)
        }
    }
}