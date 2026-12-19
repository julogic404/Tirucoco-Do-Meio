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

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.julogic.tirucoco.databinding.AtividadePrincipalBinding

class AtividadePrincipal : AppCompatActivity() {

    private lateinit var binding: AtividadePrincipalBinding
    private lateinit var prefs: GestorPreferencias
    private lateinit var gestorSons: GestorSons

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AtividadePrincipalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = GestorPreferencias(this)
        gestorSons = GestorSons(this)

        configurarInterface()
        iniciarAnimacoes()
    }

    private fun configurarInterface() {
        binding.btnJogarContraJogador.setOnClickListener {
            tocarSomClique()
            iniciarJogo(ModoJogo.PVP)
        }

        binding.btnJogarContraCpu.setOnClickListener {
            tocarSomClique()
            iniciarJogo(ModoJogo.PVC)
        }

        binding.btnPersonalizacao.setOnClickListener {
            tocarSomClique()
            DialogPersonalizacao(this, prefs) {}.show()
        }

        binding.btnConquistas.setOnClickListener {
            tocarSomClique()
            DialogConquistas(this).show()
        }

        binding.btnDefinicoes.setOnClickListener {
            tocarSomClique()
            DialogDefinicoes(
                context = this,
                prefs = prefs,
                aoAlterarTema = {
                    recreate()
                },
                aoAlterarIdioma = {
                    recreate()
                }
            ).show()
        }

        binding.btnSobre.setOnClickListener {
            tocarSomClique()
            DialogSobre(this).show()
        }
    }

    private fun iniciarAnimacoes() {
        val animSalto =
            AnimationUtils.loadAnimation(this, R.anim.logo_salto)
        binding.imgLogo.startAnimation(animSalto)
    }

    private fun iniciarJogo(mode: ModoJogo) {
        val intent = Intent(this, AtividadeJogo::class.java)
        intent.putExtra("game_mode", mode.name)
        startActivity(intent)
    }

    private fun tocarSomClique() {
        if (prefs.somAtivo()) {
            gestorSons.tocarClique()
        }
    }
}

enum class ModoJogo {
    PVP, PVC
}