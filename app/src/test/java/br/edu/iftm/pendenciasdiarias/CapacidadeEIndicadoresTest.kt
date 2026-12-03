package br.edu.iftm.pendenciasdiarias

import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia
import br.edu.iftm.pendenciasdiarias.data.model.Prioridade
import br.edu.iftm.pendenciasdiarias.data.model.Status
import br.edu.iftm.pendenciasdiarias.util.Indicadores
import br.edu.iftm.pendenciasdiarias.util.NivelUrgencia
import br.edu.iftm.pendenciasdiarias.util.RegrasCapacidade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class CapacidadeEIndicadoresTest {

    private val zona = ZoneId.of("America/Sao_Paulo")
    private val hora = 3_600_000L

    /** Quarta-feira, 02/12/2026, 10:00. */
    private val agora = LocalDateTime.of(2026, 12, 2, 10, 0).atZone(zona).toInstant().toEpochMilli()

    private fun pendencia(
        contexto: Contexto = Contexto.ESTUDOS_TRABALHO,
        status: Status = Status.PENDENTE,
        prazo: Long = agora + 48 * hora,
        concluidaEm: Long? = null,
        prioridade: Prioridade = Prioridade.MEDIA,
        id: Long = 0,
    ) = Pendencia(id, "u1", "Tarefa", contexto, prioridade, prazo, status, criadaEm = agora - 72 * hora, concluidaEm = concluidaEm)

    // Limite WIP

    @Test fun cabeAbaixoDoLimite() = assertTrue(RegrasCapacidade.cabe(ativas = 2, limite = 3))
    @Test fun naoCabeNoLimite() = assertFalse(RegrasCapacidade.cabe(ativas = 3, limite = 3))

    @Test fun pendenciaNovaAtivaOcupaVaga() =
        assertTrue(RegrasCapacidade.ocupaNovaVaga(null, Contexto.URGENCIAS, Status.PENDENTE))

    @Test fun pendenciaNovaJaConcluidaNaoOcupaVaga() =
        assertFalse(RegrasCapacidade.ocupaNovaVaga(null, Contexto.URGENCIAS, Status.CONCLUIDA))

    @Test fun editarSemMudarContextoNaoOcupaVaga() =
        assertFalse(RegrasCapacidade.ocupaNovaVaga(pendencia(), Contexto.ESTUDOS_TRABALHO, Status.EM_ANDAMENTO))

    @Test fun mudarDeContextoOcupaVaga() =
        assertTrue(RegrasCapacidade.ocupaNovaVaga(pendencia(), Contexto.CASA_PESSOAL, Status.PENDENTE))

    @Test fun reabrirConcluidaOcupaVaga() =
        assertTrue(RegrasCapacidade.ocupaNovaVaga(pendencia(status = Status.CONCLUIDA), Contexto.ESTUDOS_TRABALHO, Status.PENDENTE))

    // Indicadores

    @Test fun inicioDaSemanaESegundaMeiaNoite() {
        val esperado = LocalDateTime.of(2026, 11, 30, 0, 0).atZone(zona).toInstant().toEpochMilli()
        assertEquals(esperado, Indicadores.inicioDaSemana(agora, zona))
    }

    @Test fun resumoGlobal() {
        val lista = listOf(
            pendencia(status = Status.PENDENTE),
            pendencia(status = Status.EM_ANDAMENTO, prazo = agora - hora),            // atrasada
            pendencia(status = Status.PENDENTE, prazo = agora + 3 * hora),            // vence em 24 h
            pendencia(status = Status.CONCLUIDA, concluidaEm = agora - 24 * hora),    // nesta semana
            pendencia(status = Status.CONCLUIDA, concluidaEm = agora - 7 * 24 * hora), // semana passada
        )
        val resumo = Indicadores.resumo(lista, agora, zona)
        assertEquals(3, resumo.abertas)
        assertEquals(1, resumo.concluidasNaSemana)
        assertEquals(40, resumo.taxaResolucao) // 2 de 5
        assertEquals(1, resumo.atrasadas)
        assertEquals(1, resumo.vencendo)
    }

    @Test fun taxaZeroSemPendencias() = assertEquals(0, Indicadores.resumo(emptyList(), agora, zona).taxaResolucao)

    @Test fun cargaPorContextoUsaLimitePadraoEPiorUrgencia() {
        val lista = listOf(
            pendencia(Contexto.URGENCIAS, Status.PENDENTE, prazo = agora - hora),
            pendencia(Contexto.URGENCIAS, Status.CONCLUIDA, concluidaEm = agora),
            pendencia(Contexto.CASA_PESSOAL, Status.PENDENTE, prazo = agora + 2 * hora),
        )
        val cargas = Indicadores.cargas(lista, limites = mapOf(Contexto.CASA_PESSOAL to 1), agora = agora)
            .associateBy { it.contexto }

        val urgencias = cargas.getValue(Contexto.URGENCIAS)
        assertEquals(2, urgencias.limite)        // padrão
        assertEquals(50, urgencias.percentual)   // 1 de 2 concluídas
        assertEquals(NivelUrgencia.VERMELHO, urgencias.nivel)
        assertFalse(urgencias.lotado)

        val casa = cargas.getValue(Contexto.CASA_PESSOAL)
        assertTrue(casa.lotado)                  // 1 de 1
        assertEquals(NivelUrgencia.AMARELO, casa.nivel)

        assertEquals(0f, cargas.getValue(Contexto.ESTUDOS_TRABALHO).progresso)
    }

    @Test fun ordemDeAtencaoPoeAtivasPrimeiroPorPrazoEPrioridade() {
        val a = pendencia(id = 1, prazo = agora + 5 * hora, prioridade = Prioridade.BAIXA)
        val b = pendencia(id = 2, prazo = agora + 5 * hora, prioridade = Prioridade.ALTA)
        val c = pendencia(id = 3, prazo = agora - hora)
        val d = pendencia(id = 4, status = Status.CONCLUIDA, prazo = agora - 50 * hora, concluidaEm = agora)
        val ordenadas = listOf(d, a, b, c).sortedWith(Indicadores.ordemDeAtencao).map { it.id }
        assertEquals(listOf(3L, 2L, 1L, 4L), ordenadas)
    }
}
