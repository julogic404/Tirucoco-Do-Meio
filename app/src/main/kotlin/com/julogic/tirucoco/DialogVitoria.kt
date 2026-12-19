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
import android.os.Handler
import android.os.Looper
import android.view.Window
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import com.julogic.tirucoco.databinding.DialogVitoriaBinding

class DialogVitoria(
    context: Context,
    private val message: String,
    private val foiVitoria: Boolean,
    private val extra: String = "",
    private val empatou: Boolean = false,
    private val aoDispensar: () -> Unit  // Callback para resetar após fechar
) : Dialog(context) {
    
    private lateinit var binding: DialogVitoriaBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogVitoriaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        setCancelable(false)
        
        configurarInterface()
        iniciarAnimacoes()
        
        // Após 2.5 segundos, fecha o dialog e reseta o tabuleiro
        Handler(Looper.getMainLooper()).postDelayed({
            dismiss()
            aoDispensar()  // Chama o callback para resetar as peças
        }, if (extra.isEmpty()) 2500 else 3800)
    }
    
    private fun configurarInterface() {
        binding.txtMensagemVitoria.text = message
        if (extra.isNotEmpty()) { binding.txtExtraVitoria.text = extra; binding.txtExtraVitoria.visibility = android.view.View.VISIBLE }
        
        val recursoIcone = if (foiVitoria || empatou) R.drawable.ic_coroa else R.drawable.ic_caveira
        val recursoCor = if (empatou) R.color.destaque else if (foiVitoria) R.color.primaria else R.color.destrutivo
        
        binding.imgIconeVitoria.setImageResource(recursoIcone)
        binding.imgIconeVitoria.setColorFilter(ContextCompat.getColor(context, recursoCor))
        binding.txtMensagemVitoria.setTextColor(ContextCompat.getColor(context, recursoCor))
    }
    
    private fun iniciarAnimacoes() {
        val animEscala = AnimationUtils.loadAnimation(context, R.anim.entrada_escala)
        binding.contentorIcone.startAnimation(animEscala)
    }
}