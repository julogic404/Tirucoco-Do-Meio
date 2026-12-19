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

import android.app.Activity
import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.view.Window
import com.julogic.tirucoco.databinding.DialogSobreBinding

class DialogSobre(private val atividade: Activity) : Dialog(atividade) {

    private lateinit var binding: DialogSobreBinding
    private var verificando = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogSobreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawableResource(android.R.color.transparent)

        binding.btnRepositorio.setOnClickListener {
            try {
                context.startActivity(
                    android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(context.getString(R.string.url_github)))
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (e: Exception) { /* sem navegador instalado */ }
        }

        binding.btnVerificarAtualizacao.setOnClickListener { verificarAtualizacoes() }

        binding.btnFechar.setOnClickListener {
            dismiss()
        }
    }

    private fun verificarAtualizacoes() {
        if (verificando) return
        verificando = true
        status(Visual.t("A verificar…", "Checking…"))
        GestorAtualizacoes.verificarManual(atividade) { r ->
            verificando = false
            if (!isShowing) return@verificarManual
            when (r) {
                is GestorAtualizacoes.Resultado.EmDia ->
                    status(Visual.t("Já tem a versão mais recente (${GestorAtualizacoes.versaoAtual(atividade)}).", "You already have the latest version (${GestorAtualizacoes.versaoAtual(atividade)})."))
                is GestorAtualizacoes.Resultado.Disponivel -> dismiss()   // o DialogAtualizacao abre por cima do ecrã inicial
                is GestorAtualizacoes.Resultado.Erro ->
                    status(Visual.t("Não foi possível verificar: ${r.message}", "Couldn't check: ${r.message}"))
            }
        }
    }

    private fun status(t: String) { binding.txtEstadoAtualizacao.text = t; binding.txtEstadoAtualizacao.visibility = View.VISIBLE }
}
