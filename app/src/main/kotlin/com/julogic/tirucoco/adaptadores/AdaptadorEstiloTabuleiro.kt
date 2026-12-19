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
import com.julogic.tirucoco.databinding.ItemEstiloTabuleiroBinding

class AdaptadorEstiloTabuleiro(
    private val estilosTabuleiro: List<GestorEstilos.InfoEstilo>,
    private var idSelecionado: Int,
    private val gestorEstilos: GestorEstilos,
    private val aoSelecionarTabuleiro: (GestorEstilos.InfoEstilo) -> Unit
) : RecyclerView.Adapter<AdaptadorEstiloTabuleiro.ViewHolder>() {
    
    inner class ViewHolder(val binding: ItemEstiloTabuleiroBinding) : 
        RecyclerView.ViewHolder(binding.root)
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEstiloTabuleiroBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val estiloTabuleiro = estilosTabuleiro[position]
        val isSelected = estiloTabuleiro.id == idSelecionado
        
        holder.binding.imgEstiloTabuleiro.setImageResource(estiloTabuleiro.idRecursoImagem)
        holder.binding.sobreposicaoSelecionado.visibility = if (isSelected) View.VISIBLE else View.GONE
        
        val desbloqueados = gestorEstilos.tabuleiroDesbloqueado(estiloTabuleiro)
        holder.binding.imgEstiloTabuleiro.alpha = if (desbloqueados) 1f else 0.3f
        holder.itemView.setOnClickListener {
            if (!desbloqueados) {
                val c = holder.itemView.context
                android.widget.Toast.makeText(c, c.getString(R.string.tabuleiro_bloqueado, estiloTabuleiro.requisitoDesbloqueio), android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val selecionadoAntigo = idSelecionado
            idSelecionado = estiloTabuleiro.id
            notifyItemChanged(estilosTabuleiro.indexOfFirst { it.id == selecionadoAntigo })
            notifyItemChanged(position)
            aoSelecionarTabuleiro(estiloTabuleiro)
        }
    }
    
    override fun getItemCount() = estilosTabuleiro.size
    
    fun atualizarSelecao(novoIdSelecionado: Int) {
        val indiceAntigo = estilosTabuleiro.indexOfFirst { it.id == idSelecionado }
        val novoIndice = estilosTabuleiro.indexOfFirst { it.id == novoIdSelecionado }
        idSelecionado = novoIdSelecionado
        if (indiceAntigo >= 0) notifyItemChanged(indiceAntigo)
        if (novoIndice >= 0) notifyItemChanged(novoIndice)
    }
}