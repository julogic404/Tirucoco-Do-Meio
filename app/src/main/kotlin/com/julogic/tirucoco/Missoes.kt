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
import java.text.SimpleDateFormat
import java.util.*

class Missao(val id: String, val event: String, val target: Int, val recompensa: Int, val pt: String, val en: String)

/** Missões diárias (3) e semanais (3), escolhidas de forma determinística e guardadas por dia/semana. */
class Missoes(context: Context, private val prog: Progressao) {
    private val sp = context.applicationContext.getSharedPreferences("tirucoco_missions", Context.MODE_PRIVATE)
    private val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val day: String; private val semana: String
    val diaria: List<Missao>; val semanal: List<Missao>

    init {
        val c = Calendar.getInstance(); day = fmt.format(c.time)
        c.add(Calendar.DAY_OF_YEAR, -((c.get(Calendar.DAY_OF_WEEK) + 5) % 7)); semana = fmt.format(c.time)
        if (sp.getString("day", "") != day) { clear("d:"); sp.edit().putString("day", day).apply() }
        if (sp.getString("week", "") != semana) { clear("w:"); sp.edit().putString("week", semana).apply() }
        diaria = pick(DIARIA, 3, (System.currentTimeMillis() / 86400000L).toInt())
        semanal = pick(SEMANAL, 3, (System.currentTimeMillis() / 604800000L).toInt())
    }

    private fun clear(prefix: String) { val e = sp.edit(); sp.all.keys.filter { it.startsWith(prefix) }.forEach { e.remove(it) }; e.apply() }
    private fun pick(pool: List<Missao>, n: Int, seed: Int): List<Missao> {
        fun h(s: String): Long { var x = 2166136261L.toInt() xor seed; for (ch in s) x = (x xor ch.code) * 16777619; return (x.toLong() and 0xFFFFFFFFL) % 100000 }
        return pool.sortedBy { h(it.id) }.take(n)
    }
    private fun key(m: Missao) = (if (m in diaria) "d:" else "w:") + m.id
    fun progress(m: Missao) = minOf(sp.getInt(key(m), 0), m.target)
    fun done(m: Missao) = progress(m) >= m.target

    /** Chamar no fim de cada partida. */
    fun aoPartida(contraCpu: Boolean, dificuldade: Int, result: Int, meiasJogadas: Int) {
        val ev = ArrayList<String>()
        ev.add(if (contraCpu) "play_cpu" else "play_pvp")
        if (contraCpu && result == 1) { ev.add("win_cpu"); if (dificuldade >= 1) ev.add("win_med"); if (dificuldade >= 2) ev.add("win_hard")
            if (dificuldade >= 3) ev.add("win_master"); if (meiasJogadas in 1..10) ev.add("win_quick") }
        if (contraCpu && result == 0) ev.add("draw_cpu")
        ev.forEach { pulsar(it) }
    }
    private fun pulsar(event: String) {
        for (m in diaria + semanal) if (m.event == event && !done(m)) {
            sp.edit().putInt(key(m), progress(m) + 1).apply()
            if (done(m)) {
                prog.adicionarXp(m.recompensa)
                if (m in diaria) { prog.estatisticas.diariaConcluida++; pulsar("daily_done") } else prog.estatisticas.semanalConcluida++
                prog.persistir()
            }
        }
    }
    companion object {
        val DIARIA = listOf(
        Missao("d-play3", "play_cpu", 3, 20, "Jogue 3 partidas contra o computador", "Play 3 matches against the computer"),
        Missao("d-win2", "win_cpu", 2, 30, "Ganhe 2 partidas contra o computador", "Win 2 matches against the computer"),
        Missao("d-win3", "win_cpu", 3, 50, "Ganhe 3 partidas contra o computador", "Win 3 matches against the computer"),
        Missao("d-med", "win_med", 1, 40, "Vença o nível Médio ou superior", "Beat Medium level or higher"),
        Missao("d-quick", "win_quick", 1, 40, "Ganhe uma partida em 10 jogadas ou menos", "Win a match in 10 plies or fewer"),
        Missao("d-pvp", "play_pvp", 1, 15, "Jogue 1 partida local a dois", "Play 1 local two-player match"),
        Missao("d-draw", "draw_cpu", 1, 25, "Empate uma partida contra o computador", "Draw a match against the computer")
        )
        val SEMANAL = listOf(
        Missao("w-win10", "win_cpu", 10, 150, "Ganhe 10 partidas contra o computador", "Win 10 matches against the computer"),
        Missao("w-play15", "play_cpu", 15, 100, "Jogue 15 partidas contra o computador", "Play 15 matches against the computer"),
        Missao("w-hard4", "win_hard", 4, 200, "Vença 4 vezes o nível Difícil ou superior", "Beat Hard level or higher 4 times"),
        Missao("w-master", "win_master", 1, 150, "Vença o nível Mestre", "Beat the Master level"),
        Missao("w-daily5", "daily_done", 5, 120, "Conclua 5 missões diárias", "Complete 5 daily missions"),
        Missao("w-quick3", "win_quick", 3, 120, "Ganhe 3 partidas em 10 jogadas ou menos", "Win 3 matches in 10 plies or fewer")
        )
    }
}
