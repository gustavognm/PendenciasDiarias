package br.edu.iftm.pendenciasdiarias.util

import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia
import br.edu.iftm.pendenciasdiarias.data.model.Status
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt

/** Situação de um contexto, mostrada em um card do painel. */
data class CargaContexto(
    val contexto: Contexto,
    val total: Int,
    val concluidas: Int,
    val ativas: Int,
    val limite: Int,
    val atrasadas: Int,
    val vencendo: Int,
) {
    /** 0.0 = nada concluído, 1.0 = tudo concluído. */
    val progresso: Float get() = if (total == 0) 0f else concluidas.toFloat() / total
    val percentual: Int get() = (progresso * 100).roundToInt()
    val lotado: Boolean get() = !RegrasCapacidade.cabe(ativas, limite)
    val vagas: Int get() = (limite - ativas).coerceAtLeast(0)

    /** A cor do card segue o item mais urgente do contexto. */
    val nivel: NivelUrgencia
        get() = when {
            atrasadas > 0 -> NivelUrgencia.VERMELHO
            vencendo > 0 -> NivelUrgencia.AMARELO
            ativas > 0 -> NivelUrgencia.VERDE
            else -> NivelUrgencia.CONCLUIDA
        }
}

/** Números consolidados de todas as pendências do usuário. */
data class ResumoGlobal(
    val abertas: Int = 0,
    val concluidasNaSemana: Int = 0,
    val concluidas: Int = 0,
    val total: Int = 0,
    val atrasadas: Int = 0,
    val vencendo: Int = 0,
) {
    /** Percentual de pendências resolvidas (concluídas / registradas). */
    val taxaResolucao: Int get() = if (total == 0) 0 else (concluidas * 100.0 / total).roundToInt()
}

object Indicadores {

    fun cargas(pendencias: List<Pendencia>, limites: Map<Contexto, Int>, agora: Long): List<CargaContexto> =
        Contexto.entries.map { contexto ->
            val doContexto = pendencias.filter { it.contexto == contexto }
            val niveis = doContexto.map { Urgencia.nivel(it.prazo, it.status, agora) }
            CargaContexto(
                contexto = contexto,
                total = doContexto.size,
                concluidas = doContexto.count { it.status == Status.CONCLUIDA },
                ativas = doContexto.count { it.status.ativa },
                limite = limites[contexto] ?: contexto.limitePadrao,
                atrasadas = niveis.count { it == NivelUrgencia.VERMELHO },
                vencendo = niveis.count { it == NivelUrgencia.AMARELO },
            )
        }

    fun resumo(pendencias: List<Pendencia>, agora: Long, zona: ZoneId = ZoneId.systemDefault()): ResumoGlobal {
        val inicioSemana = inicioDaSemana(agora, zona)
        val niveis = pendencias.map { Urgencia.nivel(it.prazo, it.status, agora) }
        return ResumoGlobal(
            abertas = pendencias.count { it.status.ativa },
            concluidasNaSemana = pendencias.count {
                it.status == Status.CONCLUIDA && (it.concluidaEm ?: 0) >= inicioSemana
            },
            concluidas = pendencias.count { it.status == Status.CONCLUIDA },
            total = pendencias.size,
            atrasadas = niveis.count { it == NivelUrgencia.VERMELHO },
            vencendo = niveis.count { it == NivelUrgencia.AMARELO },
        )
    }

    /** Segunda-feira 00:00 da semana em que [agora] está. */
    fun inicioDaSemana(agora: Long, zona: ZoneId = ZoneId.systemDefault()): Long =
        Instant.ofEpochMilli(agora).atZone(zona).toLocalDate()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .atStartOfDay(zona).toInstant().toEpochMilli()

    /**
     * Ordem usada nas listas: primeiro as ativas, das atrasadas para as mais
     * distantes; empate no prazo é decidido pela prioridade. Concluídas vão para o fim.
     */
    val ordemDeAtencao: Comparator<Pendencia> =
        compareBy<Pendencia> { !it.status.ativa }
            .thenBy { if (it.status.ativa) it.prazo else -(it.concluidaEm ?: it.prazo) }
            .thenBy { it.prioridade.peso }
}
