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

package com.julogic.tirucoco.adaptadores

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.julogic.tirucoco.R
import com.julogic.tirucoco.GestorEstilos
import com.julogic.tirucoco.databinding.ItemEstiloUnificadoBinding

class AdaptadorEstiloUnificado(
    private val estilos: List<GestorEstilos.InfoEstilo>,
    private var idJogadorSelecionado: Int,
    private var idCpuSelecionado: Int,
    private val gestorEstilos: GestorEstilos,
    private val aoSelecionarJogador: (GestorEstilos.InfoEstilo) -> Unit,
    private val aoSelecionarCpu: (GestorEstilos.InfoEstilo) -> Unit
) : RecyclerView.Adapter<AdaptadorEstiloUnificado.ViewHolder>() {
    
    inner class ViewHolder(val binding: ItemEstiloUnificadoBinding) : 
        RecyclerView.ViewHolder(binding.root)
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEstiloUnificadoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val estilo = estilos[position]
        val desbloqueado = gestorEstilos.estiloDesbloqueado(estilo)
        val jogadorSelecionado = estilo.id == idJogadorSelecionado
        val cpuSelecionado = estilo.id == idCpuSelecionado
        
        holder.binding.imgEstilo.setImageResource(estilo.idRecursoImagem)
        
        // Background baseado na seleção
        holder.binding.contentorEstilo.setBackgroundResource(
            when {
                jogadorSelecionado && cpuSelecionado -> R.drawable.item_estilo_ambos_selecionado
                jogadorSelecionado -> R.drawable.item_estilo_jogador_selecionado
                cpuSelecionado -> R.drawable.item_estilo_cpu_selecionado
                !desbloqueado -> R.drawable.item_estilo_bloqueado
                else -> R.drawable.fundo_item_estilo
            }
        )
        
        // Indicadores de seleção
        holder.binding.indicadorJogador.visibility = if (jogadorSelecionado) View.VISIBLE else View.GONE
        holder.binding.indicadorCpu.visibility = if (cpuSelecionado) View.VISIBLE else View.GONE
        
        holder.binding.imgCadeado.visibility = if (!desbloqueado) View.VISIBLE else View.GONE
        holder.binding.imgEstilo.alpha = if (desbloqueado) 1f else 0.4f
        
        // Clique único = selecionar para Player
        holder.itemView.setOnClickListener {
            if (desbloqueado) {
                val selecionadoAntigo = idJogadorSelecionado
                idJogadorSelecionado = estilo.id
                notifyItemChanged(estilos.indexOfFirst { it.id == selecionadoAntigo })
                notifyItemChanged(position)
                aoSelecionarJogador(estilo)
            }
        }
        
        // Long press = selecionar para CPU
        holder.itemView.setOnLongClickListener {
            if (desbloqueado) {
                val selecionadoAntigo = idCpuSelecionado
                idCpuSelecionado = estilo.id
                notifyItemChanged(estilos.indexOfFirst { it.id == selecionadoAntigo })
                notifyItemChanged(position)
                aoSelecionarCpu(estilo)
                true
            } else {
                false
            }
        }
    }
    
    override fun getItemCount() = estilos.size
    
    fun atualizarSelecaoJogador(novoId: Int) {
        val indiceAntigo = estilos.indexOfFirst { it.id == idJogadorSelecionado }
        val novoIndice = estilos.indexOfFirst { it.id == novoId }
        idJogadorSelecionado = novoId
        if (indiceAntigo >= 0) notifyItemChanged(indiceAntigo)
        if (novoIndice >= 0) notifyItemChanged(novoIndice)
    }
    
    fun atualizarSelecaoCpu(novoId: Int) {
        val indiceAntigo = estilos.indexOfFirst { it.id == idCpuSelecionado }
        val novoIndice = estilos.indexOfFirst { it.id == novoId }
        idCpuSelecionado = novoId
        if (indiceAntigo >= 0) notifyItemChanged(indiceAntigo)
        if (novoIndice >= 0) notifyItemChanged(novoIndice)
    }
}