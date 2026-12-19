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
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.julogic.tirucoco.databinding.DialogConquistasBinding
import com.julogic.tirucoco.databinding.ItemConquistaBinding

class DialogConquistas(context: Context) : Dialog(context) {
    
    private lateinit var binding: DialogConquistasBinding
    private lateinit var gestorConquistas: GestorConquistas
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogConquistasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        gestorConquistas = GestorConquistas(context)
        
        configurarInterface()
    }
    
    private fun configurarInterface() {
        binding.btnFechar.setOnClickListener {
            dismiss()
        }
        
        binding.txtProgresso.text = "${gestorConquistas.obterTotalDesbloqueadas()}/${gestorConquistas.obterTotal()}"
        
        binding.rvConquistas.layoutManager = LinearLayoutManager(context)
        binding.rvConquistas.adapter = AdaptadorConquistas(
            gestorConquistas.conquistas,
            gestorConquistas
        )
    }
    
    private inner class AdaptadorConquistas(
        private val conquistas: List<GestorConquistas.Conquista>,
        private val manager: GestorConquistas
    ) : RecyclerView.Adapter<AdaptadorConquistas.ViewHolder>() {
        
        inner class ViewHolder(val binding: ItemConquistaBinding) : 
            RecyclerView.ViewHolder(binding.root)
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemConquistaBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return ViewHolder(binding)
        }
        
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val conquista = conquistas[position]
            val desbloqueado = manager.desbloqueado(conquista.id)
            
            holder.binding.txtNomeConquista.text = context.getString(conquista.idNome)
            holder.binding.txtDescricaoConquista.text = context.getString(conquista.idDescricao)
            holder.binding.imgIconeConquista.setImageResource(conquista.idRecursoIcone)
            
            if (desbloqueado) {
                holder.binding.imgDesbloqueado.setImageResource(R.drawable.ic_trofeu)
                holder.binding.imgDesbloqueado.setColorFilter(
                    ContextCompat.getColor(context, R.color.primaria)
                )
                holder.binding.root.alpha = 1f
            } else {
                holder.binding.imgDesbloqueado.setImageResource(R.drawable.ic_cadeado)
                holder.binding.imgDesbloqueado.setColorFilter(
                    ContextCompat.getColor(context, R.color.texto_suave)
                )
                holder.binding.root.alpha = 0.6f
            }
        }
        
        override fun getItemCount() = conquistas.size
    }
}