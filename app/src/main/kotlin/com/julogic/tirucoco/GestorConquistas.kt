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

import android.content.Context
import android.widget.Toast

class GestorConquistas(private val context: Context) {
    
    private val prefs = GestorPreferencias(context)
    
    data class Conquista(
        val id: String,
        val idNome: Int,
        val idDescricao: Int,
        val idRecursoIcone: Int,
        val requisito: Int
    )
    
    val conquistas = listOf(
        Conquista("first_win", R.string.conquista_primeira_vitoria, R.string.conquista_primeira_vitoria_desc, R.drawable.ic_trofeu, 1),
        Conquista("wins_5", R.string.conquista_principiante, R.string.conquista_principiante_desc, R.drawable.ic_estrela, 5),
        Conquista("wins_10", R.string.conquista_competidor, R.string.conquista_competidor_desc, R.drawable.ic_brilhos, 10),
        Conquista("wins_25", R.string.conquista_veterano, R.string.conquista_veterano_desc, R.drawable.ic_raio, 25),
        Conquista("wins_50", R.string.conquista_especialista, R.string.conquista_especialista_desc, R.drawable.ic_chama, 50),
        Conquista("wins_100", R.string.conquista_mestre, R.string.conquista_mestre_desc, R.drawable.ic_coroa, 100),
        Conquista("wins_200", R.string.conquista_lenda, R.string.conquista_lenda_desc, R.drawable.ic_gema, 200),
        Conquista("wins_500", R.string.conquista_imortal, R.string.conquista_imortal_desc, R.drawable.ic_premio, 500)
    )
    
    fun desbloqueado(idConquista: String): Boolean {
        return prefs.obterConquistasDesbloqueadas().contains(idConquista)
    }
    
    fun obterTotalDesbloqueadas(): Int {
        return prefs.obterConquistasDesbloqueadas().size
    }
    
    fun obterTotal(): Int = conquistas.size
    
    fun verificarNovasConquistas(novasVitorias: Int) {
        val desbloqueados = prefs.obterConquistasDesbloqueadas()
        
        for (conquista in conquistas) {
            if (novasVitorias >= conquista.requisito && !desbloqueados.contains(conquista.id)) {
                prefs.adicionarConquistaDesbloqueada(conquista.id)
                mostrarAvisoConquista(conquista)
            }
        }
    }
    
    private fun mostrarAvisoConquista(conquista: Conquista) {
        val name = context.getString(conquista.idNome)
        Toast.makeText(
            context,
            "Conquista: $name!",
            Toast.LENGTH_LONG
        ).show()
    }
}