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
import com.julogic.tirucoco.databinding.ItemEstiloPecaBinding

class AdaptadorEstiloPeca(
    private val estilos: List<GestorEstilos.InfoEstilo>,
    private var idSelecionado: Int,
    private val gestorEstilos: GestorEstilos,
    private val aoSelecionarEstilo: (GestorEstilos.InfoEstilo) -> Unit
) : RecyclerView.Adapter<AdaptadorEstiloPeca.ViewHolder>() {
    
    inner class ViewHolder(val binding: ItemEstiloPecaBinding) : 
        RecyclerView.ViewHolder(binding.root)
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEstiloPecaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val estilo = estilos[position]
        val desbloqueado = gestorEstilos.estiloDesbloqueado(estilo)
        val isSelected = estilo.id == idSelecionado
        
        holder.binding.imgEstilo.setImageResource(estilo.idRecursoImagem)
        
        holder.binding.contentorEstilo.setBackgroundResource(
            when {
                isSelected -> R.drawable.item_estilo_selecionado
                !desbloqueado -> R.drawable.item_estilo_bloqueado
                else -> R.drawable.fundo_item_estilo
            }
        )
        
        holder.binding.imgCadeado.visibility = if (!desbloqueado) View.VISIBLE else View.GONE
        holder.binding.imgEstilo.alpha = if (desbloqueado) 1f else 0.4f
        
        holder.itemView.setOnClickListener {
            if (desbloqueado) {
                val selecionadoAntigo = idSelecionado
                idSelecionado = estilo.id
                notifyItemChanged(estilos.indexOfFirst { it.id == selecionadoAntigo })
                notifyItemChanged(position)
                aoSelecionarEstilo(estilo)
            }
        }
    }
    
    override fun getItemCount() = estilos.size
}