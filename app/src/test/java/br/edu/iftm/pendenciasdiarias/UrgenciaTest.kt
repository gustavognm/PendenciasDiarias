package br.edu.iftm.pendenciasdiarias

import br.edu.iftm.pendenciasdiarias.data.model.Status
import br.edu.iftm.pendenciasdiarias.util.NivelUrgencia
import br.edu.iftm.pendenciasdiarias.util.Urgencia
import org.junit.Assert.assertEquals
import org.junit.Test

class UrgenciaTest {

    private val agora = 1_800_000_000_000L
    private val minuto = 60_000L
    private val hora = 60 * minuto
    private val dia = 24 * hora

    @Test fun verdeComMaisDe24h() = assertEquals(NivelUrgencia.VERDE, Urgencia.nivel(agora + 25 * hora, Status.PENDENTE, agora))
    @Test fun amareloComExatas24h() = assertEquals(NivelUrgencia.AMARELO, Urgencia.nivel(agora + 24 * hora, Status.PENDENTE, agora))
    @Test fun amareloFaltandoMinutos() = assertEquals(NivelUrgencia.AMARELO, Urgencia.nivel(agora + 5 * minuto, Status.EM_ANDAMENTO, agora))
    @Test fun amareloNoMinutoDoPrazo() = assertEquals(NivelUrgencia.AMARELO, Urgencia.nivel(agora, Status.PENDENTE, agora))
    @Test fun vermelhoAoEstourar() = assertEquals(NivelUrgencia.VERMELHO, Urgencia.nivel(agora - 1, Status.PENDENTE, agora))
    @Test fun concluidaNaoFicaVermelha() = assertEquals(NivelUrgencia.CONCLUIDA, Urgencia.nivel(agora - dia, Status.CONCLUIDA, agora))

    @Test fun descricaoMinutos() = assertEquals("Vence em 40 min", Urgencia.descricao(agora + 40 * minuto, agora))
    @Test fun descricaoMenosDeUmMinuto() = assertEquals("Vence em 1 min", Urgencia.descricao(agora + 10_000, agora))
    @Test fun descricaoHoras() = assertEquals("Vence em 5 h", Urgencia.descricao(agora + 5 * hora + 30 * minuto, agora))
    @Test fun descricaoUmDia() = assertEquals("Vence em 1 dia", Urgencia.descricao(agora + 30 * hora, agora))
    @Test fun descricaoDias() = assertEquals("Vence em 3 dias", Urgencia.descricao(agora + 3 * dia + hora, agora))
    @Test fun descricaoAtrasada() = assertEquals("Atrasada há 2 h", Urgencia.descricao(agora - 2 * hora, agora))
}
