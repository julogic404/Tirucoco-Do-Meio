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

import kotlin.random.Random

/** Solução completa do jogo (análise retrógrada). Com jogo perfeito, o início é empate. */
object ResolvedorTirucoco {
    private val ADJ = arrayOf(intArrayOf(1, 3, 4), intArrayOf(0, 2, 4), intArrayOf(1, 4, 5), intArrayOf(0, 4, 6),
        intArrayOf(0, 1, 2, 3, 5, 6, 7, 8), intArrayOf(2, 4, 8), intArrayOf(3, 4, 7), intArrayOf(4, 6, 8), intArrayOf(4, 5, 7))
    private val LINHAS = intArrayOf(273, 84, 146, 56)
    private class Lance(val f: Int, val t: Int, val m: Int)
    private fun vencer(m: Int) = LINHAS.any { (m and it) == it }
    private fun key(a: Int, b: Int) = (a shl 9) or b
    private fun jogadas(a: Int, b: Int): List<Lance> {
        val r = ArrayList<Lance>()
        for (f in 0..8) if ((a shr f) and 1 == 1) for (t in ADJ[f]) if (((a or b) shr t) and 1 == 0) r.add(Lance(f, t, a xor (1 shl f) xor (1 shl t)))
        return r
    }
    /** valor > 0: vitória em d jogadas; < 0: derrota em d; ausente: empate. */
    private val table: HashMap<Int, Int> by lazy {
        val ms = (0 until 512).filter { Integer.bitCount(it) == 3 && !vencer(it) }
        val estados = ArrayList<IntArray>()
        for (a in ms) for (b in ms) if (a and b == 0) estados.add(intArrayOf(a, b))
        val v = HashMap<Int, Int>()
        var d = 1; var changed = true
        while (changed) {
            changed = false; val add = HashMap<Int, Int>()
            for (s in estados) {
                val k = key(s[0], s[1]); if (v.containsKey(k)) continue
                val mv = jogadas(s[0], s[1]); var w = false; var all = mv.isNotEmpty()
                for (x in mv) { val c = v[key(s[1], x.m)]; if (vencer(x.m) || (c != null && c < 0)) { w = true; break }; if (c == null || c < 0) all = false }
                if (w) add[k] = d else if (all) add[k] = -d
            }
            for ((k, x) in add) { v[k] = x; changed = true }
            d++
        }
        v
    }
    private fun rate(b: Int, x: Lance): Int {
        if (vencer(x.m)) return 10000
        val v = table[key(b, x.m)]
        if (v != null) return if (v < 0) 5000 + v else -5000 + v   // preferir vitórias rápidas / derrotas lentas
        val o = jogadas(b, x.m); if (o.isEmpty()) return 0
        return o.count { (table[key(x.m, it.m)] ?: 0) < 0 } * 100 / o.size   // armadilhas
    }
    private fun celulas(l: List<Int>) = l.fold(0) { m, c -> m or (1 shl c) }

    /** skill 1.0 = perfeito (nunca perde); menor = comete erros aleatórios sem entregar o jogo de borla. */
    fun escolher(jogador: List<Int>, cpu: List<Int>, skill: Double, safe: Boolean = true): JogadorCPU.Jogada? {
        val a = celulas(cpu); val b = celulas(jogador)
        val l = jogadas(a, b).map { it to rate(b, it) }; if (l.isEmpty()) return null
        val pick = if (Random.nextDouble() < skill) { val top = l.maxOf { it.second }; l.filter { it.second == top }.random() }
                   else (if (safe) l.filter { it.second > -4999 }.ifEmpty { l } else l).random()
        return JogadorCPU.Jogada(cpu.indexOf(pick.first.f), pick.first.t, pick.second)
    }
}
