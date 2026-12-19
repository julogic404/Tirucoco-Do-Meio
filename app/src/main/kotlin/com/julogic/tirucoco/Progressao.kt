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

/** Estatísticas acumuladas (equivalente a Stats da versão web). */
data class Estatisticas(
    var vitorias: Int = 0, var derrotas: Int = 0, var empates: Int = 0, var sequencia: Int = 0, var melhorSequencia: Int = 0,
    var totalPartidas: Int = 0, var partidasLocais: Int = 0, var empatesMestre: Int = 0, var vitoriasRapidas: Int = 0,
    var vitoriasRelampago: Int = 0, var diariaConcluida: Int = 0, var semanalConcluida: Int = 0,
    val vitoriasPor: IntArray = IntArray(4)
)

class Resumo(val s: Estatisticas, val nivel: Int, val cosmeticos: Int, val avatares: Int) {
    val vitoriasPor get() = s.vitoriasPor
    val totalPartidas get() = s.totalPartidas; val vitorias get() = s.vitorias; val derrotas get() = s.derrotas
    val empates get() = s.empates; val melhorSequencia get() = s.melhorSequencia; val vitoriasRapidas get() = s.vitoriasRapidas
    val vitoriasRelampago get() = s.vitoriasRelampago; val empatesMestre get() = s.empatesMestre
    val partidasLocais get() = s.partidasLocais; val diariaConcluida get() = s.diariaConcluida; val semanalConcluida get() = s.semanalConcluida
}

class Conquista(
    val id: String, val icon: String, val target: Int, val recompensa: Int, val get: (Resumo) -> Int,
    val nomePt: String, val nomeEn: String, val descPt: String, val descEn: String
) {
    /** bronze < prata < ouro < diamante, como na versão web. */
    val tier get() = when { recompensa < 30 -> 0; recompensa < 100 -> 1; recompensa < 200 -> 2; else -> 3 }
}

private fun A(i: String, ic: String, t: Int, r: Int, g: (Resumo) -> Int, a: String, b: String, c: String, d: String) =
    Conquista(i, ic, t, r, g, a, b, c, d)

val CONQUISTAS: List<Conquista> = listOf(
        A("first-match", "play", 1, 10, { s -> s.totalPartidas }, "Primeiros passos", "First steps", "Jogue a sua primeira partida.", "Play your first match."),
        A("first-loss", "flag", 1, 5, { s -> s.derrotas }, "Aprender a perder", "Learning to lose", "Perca uma partida. Também se aprende!", "Lose a match. You learn too!"),
        A("first-win", "trophy", 1, 25, { s -> s.vitorias }, "Primeira vitória", "First victory", "Ganhe a sua primeira partida.", "Win your first match."),
        A("wins-10", "award", 10, 40, { s -> s.vitorias }, "Em ascensão", "Rising", "Ganhe 10 partidas.", "Win 10 matches."),
        A("wins-25", "award", 25, 80, { s -> s.vitorias }, "Competidor", "Contender", "Ganhe 25 partidas.", "Win 25 matches."),
        A("wins-50", "award", 50, 150, { s -> s.vitorias }, "Campeão", "Champion", "Ganhe 50 partidas.", "Win 50 matches."),
        A("wins-100", "gem", 100, 300, { s -> s.vitorias }, "Lenda", "Legend", "Ganhe 100 partidas.", "Win 100 matches."),
        A("streak-3", "flame", 3, 50, { s -> s.melhorSequencia }, "Em chamas", "On fire", "Ganhe 3 partidas seguidas.", "Win 3 matches in a row."),
        A("streak-5", "flame", 5, 100, { s -> s.melhorSequencia }, "Imparável", "Unstoppable", "Ganhe 5 partidas seguidas.", "Win 5 matches in a row."),
        A("streak-10", "flame", 10, 200, { s -> s.melhorSequencia }, "Invencível", "Invincible", "Ganhe 10 partidas seguidas.", "Win 10 matches in a row."),
        A("beat-easy", "sparkles", 1, 15, { s -> s.vitoriasPor[0] }, "Aprendiz", "Apprentice", "Vença o computador no nível Fácil.", "Beat the computer on Easy."),
        A("beat-medium", "shield", 1, 30, { s -> s.vitoriasPor[1] }, "Estratega", "Strategist", "Vença o computador no nível Médio.", "Beat the computer on Medium."),
        A("beat-hard", "shield", 1, 60, { s -> s.vitoriasPor[2] }, "Veterano", "Veteran", "Vença o computador no nível Difícil.", "Beat the computer on Hard."),
        A("beat-master", "target", 1, 150, { s -> s.vitoriasPor[3] }, "Mestre dos Mestres", "Master of Masters", "Vença o computador no nível Mestre.", "Beat the computer on Master."),
        A("quick-win", "zap", 1, 40, { s -> s.vitoriasRapidas }, "Rápido", "Quick", "Ganhe uma partida em 8 jogadas ou menos (somando as de ambos).", "Win a match in 8 plies or fewer (both sides combined)."),
        A("lightning", "zap", 1, 80, { s -> s.vitoriasRelampago }, "Relâmpago", "Lightning", "Ganhe uma partida em 6 jogadas ou menos (somando as de ambos).", "Win a match in 6 plies or fewer (both sides combined)."),
        A("draws-5", "people", 5, 30, { s -> s.empates }, "Equilibrista", "Tightrope walker", "Empate 5 partidas.", "Draw 5 matches."),
        A("draw-master", "grid", 1, 80, { s -> s.empatesMestre }, "Mente fria", "Cool head", "Empate contra o nível Mestre.", "Draw against the Master level."),
        A("matches-25", "award", 25, 50, { s -> s.totalPartidas }, "Habitual", "Regular", "Jogue 25 partidas.", "Play 25 matches."),
        A("matches-100", "award", 100, 150, { s -> s.totalPartidas }, "Dedicado", "Dedicated", "Jogue 100 partidas.", "Play 100 matches."),
        A("pvp-5", "people", 5, 25, { s -> s.partidasLocais }, "Entre amigos", "Among friends", "Jogue 5 partidas locais a dois.", "Play 5 local two-player matches."),
        A("level-5", "star", 5, 50, { s -> s.nivel }, "Estrela nascente", "Rising star", "Alcance o nível 5.", "Reach level 5."),
        A("level-10", "star", 10, 100, { s -> s.nivel }, "Estrela", "Star", "Alcance o nível 10.", "Reach level 10."),
        A("level-20", "crown", 20, 200, { s -> s.nivel }, "Realeza", "Royalty", "Alcance o nível 20.", "Reach level 20."),
        A("daily-5", "calendar", 5, 60, { s -> s.diariaConcluida }, "Disciplinado", "Disciplined", "Conclua 5 missões diárias.", "Complete 5 daily missions."),
        A("daily-20", "calendar", 20, 150, { s -> s.diariaConcluida }, "Rotina de ferro", "Iron routine", "Conclua 20 missões diárias.", "Complete 20 daily missions."),
        A("weekly-1", "target", 1, 100, { s -> s.semanalConcluida }, "Meta semanal", "Weekly goal", "Conclua uma missão semanal.", "Complete a weekly mission."),
        A("weekly-5", "target", 5, 200, { s -> s.semanalConcluida }, "Pontaria certeira", "Sharpshooter", "Conclua 5 missões semanais.", "Complete 5 weekly missions."),
        A("collector", "palette", 8, 80, { s -> s.cosmeticos }, "Colecionador", "Collector", "Desbloqueie 8 tabuleiros e modelos de peças.", "Unlock 8 boards and piece models."),
        A("avatars-8", "people", 8, 60, { s -> s.avatares }, "Mil caras", "Many faces", "Desbloqueie 8 avatares.", "Unlock 8 avatars.")
)

/** XP, níveis e conquistas, guardados em SharedPreferences. */
class Progressao(context: Context) {
    private val ctx = context.applicationContext
    private val sp = context.applicationContext.getSharedPreferences("tirucoco_progress", Context.MODE_PRIVATE)
    val estatisticas = Estatisticas()
    var xp = 0; private set
    private val desbloqueados = HashSet<String>()

    init {
        xp = sp.getInt("xp", 0)
        estatisticas.apply {
            vitorias = sp.getInt("wins", 0); derrotas = sp.getInt("losses", 0); empates = sp.getInt("draws", 0)
            sequencia = sp.getInt("streak", 0); melhorSequencia = sp.getInt("best", 0); totalPartidas = sp.getInt("total", 0)
            partidasLocais = sp.getInt("local", 0); empatesMestre = sp.getInt("dm", 0); vitoriasRapidas = sp.getInt("qw", 0)
            vitoriasRelampago = sp.getInt("lw", 0); diariaConcluida = sp.getInt("dd", 0); semanalConcluida = sp.getInt("wd", 0)
            for (i in 0..3) vitoriasPor[i] = sp.getInt("wb$i", 0)
        }
        desbloqueados.addAll(sp.getStringSet("ach", emptySet())!!)
    }

    val nivel: Int get() { var l = 1; while (xp >= xpTotalParaNivel(l + 1)) l++; return l }
    val progressoNivel: Float get() { val a = xpTotalParaNivel(nivel); return (xp - a).toFloat() / (xpTotalParaNivel(nivel + 1) - a) }
    fun adicionarXp(n: Int) { xp += n }
    fun persistir() = save()
    fun desbloqueado(id: String) = id in desbloqueados
    fun progressoDe(a: Conquista) = minOf(a.get(resumo()), a.target)

    /** Valor com que se começa de origem (nível 1 e itens grátis): não conta como progresso. */
    private fun inicio(a: Conquista): Int = when (a.id) {
        "level-5", "level-10", "level-20" -> 1
        "collector" -> GestorEstilos(ctx).estilosTabuleiro.count { it.requisitoDesbloqueio <= 1 }
        "avatars-8" -> GestorEstilos(ctx).todosEstilos.count { it.requisitoDesbloqueio <= 0 }
        else -> 0
    }

    /** Fração 0..1 da barra: só conta o que foi ganho depois do início, por isso começa vazia. */
    fun fracaoDe(a: Conquista): Float {
        val i = inicio(a); val total = a.target - i
        if (total <= 0) return 1f
        return (minOf(a.get(resumo()), a.target) - i).coerceAtLeast(0).toFloat() / total
    }
    private fun resumo(): Resumo {
        val sm = GestorEstilos(ctx); val lv = nivel
        return Resumo(estatisticas, lv, sm.estilosTabuleiro.count { lv >= it.requisitoDesbloqueio }, sm.todosEstilos.count { sm.estiloDesbloqueadoReal(it) })
    }

    /** result: 1 vitória, 0 empate, -1 derrota. difficulty 0..3 (só no modo vs computador). */
    fun registarPartida(contraCpu: Boolean, dificuldade: Int, result: Int, meiasJogadas: Int): List<Conquista> {
        estatisticas.totalPartidas++
        if (!contraCpu) estatisticas.partidasLocais++
        val d = dificuldade.coerceIn(0, 3)
        when (result) {
            1 -> { estatisticas.vitorias++; estatisticas.sequencia++; estatisticas.melhorSequencia = maxOf(estatisticas.melhorSequencia, estatisticas.sequencia)
                if (contraCpu) estatisticas.vitoriasPor[d]++; if (meiasJogadas in 1..8) estatisticas.vitoriasRapidas++; if (meiasJogadas in 1..6) estatisticas.vitoriasRelampago++ }
            0 -> { estatisticas.empates++; if (contraCpu && d == 3) estatisticas.empatesMestre++ }
            else -> { estatisticas.derrotas++; estatisticas.sequencia = 0 }
        }
        if (contraCpu) xp += when (result) { 1 -> VITORIA[d]; 0 -> EMPATE[d]; else -> DERROTA[d] }
        val novas = ArrayList<Conquista>()
        var novamente = true
        while (novamente) { // recompensas podem subir de nível e desbloquear mais
            novamente = false
            for (a in CONQUISTAS) if (a.id !in desbloqueados && a.get(resumo()) >= a.target) {
                desbloqueados.add(a.id); xp += a.recompensa; novas.add(a); novamente = true
            }
        }
        save(); return novas
    }

    private fun save() = sp.edit().apply {
        putInt("xp", xp); putInt("wins", estatisticas.vitorias); putInt("losses", estatisticas.derrotas); putInt("draws", estatisticas.empates)
        putInt("streak", estatisticas.sequencia); putInt("best", estatisticas.melhorSequencia); putInt("total", estatisticas.totalPartidas)
        putInt("local", estatisticas.partidasLocais); putInt("dm", estatisticas.empatesMestre); putInt("qw", estatisticas.vitoriasRapidas)
        putInt("lw", estatisticas.vitoriasRelampago); putInt("dd", estatisticas.diariaConcluida); putInt("wd", estatisticas.semanalConcluida)
        for (i in 0..3) putInt("wb$i", estatisticas.vitoriasPor[i])
        putStringSet("ach", HashSet(desbloqueados))
    }.apply()

    companion object {
        private val VITORIA = intArrayOf(10, 20, 35, 60); private val EMPATE = intArrayOf(2, 4, 6, 10); private val DERROTA = intArrayOf(1, 2, 3, 4)
        fun xpParaNivel(l: Int) = 100 + (l - 1) * 60
        fun xpTotalParaNivel(l: Int): Int { var t = 0; for (i in 1 until l) t += xpParaNivel(i); return t }
    }
}
