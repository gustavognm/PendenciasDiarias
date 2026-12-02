package br.edu.iftm.pendenciasdiarias.util

import br.edu.iftm.pendenciasdiarias.data.model.Status

/**
 * Nível de urgência de uma pendência, usado para escolher a cor:
 * VERDE (no prazo) -> AMARELO (vence em breve) -> VERMELHO (prazo estourado).
 * Pendências concluídas ficam em CONCLUIDA (cinza), pois não exigem mais atenção.
 */
enum class NivelUrgencia { CONCLUIDA, VERDE, AMARELO, VERMELHO }

object Urgencia {

    /** Faltando 24 horas ou menos para o prazo, a pendência fica amarela. */
    const val HORAS_ATENCAO = 24L

    private const val MINUTO = 60_000L
    private const val HORA = 60 * MINUTO
    private const val DIA = 24 * HORA

    fun nivel(prazo: Long, status: Status, agora: Long): NivelUrgencia = when {
        status == Status.CONCLUIDA -> NivelUrgencia.CONCLUIDA
        prazo < agora -> NivelUrgencia.VERMELHO
        prazo - agora <= HORAS_ATENCAO * HORA -> NivelUrgencia.AMARELO
        else -> NivelUrgencia.VERDE
    }

    /**
     * Texto curto sobre o tempo até o prazo:
     * "Vence em 40 min", "Vence em 5 h", "Vence em 3 dias", "Atrasada há 2 h".
     */
    fun descricao(prazo: Long, agora: Long): String {
        val diferenca = prazo - agora
        return if (diferenca < 0) "Atrasada há ${duracao(-diferenca)}" else "Vence em ${duracao(diferenca)}"
    }

    /** Converte milissegundos no maior pedaço inteiro que faça sentido (min, h ou dias). */
    fun duracao(millis: Long): String = when {
        millis < HORA -> "${maxOf(1, millis / MINUTO)} min"
        millis < DIA -> "${millis / HORA} h"
        millis < 2 * DIA -> "1 dia"
        else -> "${millis / DIA} dias"
    }
}
