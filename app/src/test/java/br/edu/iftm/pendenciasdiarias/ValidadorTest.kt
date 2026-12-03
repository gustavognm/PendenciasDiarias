package br.edu.iftm.pendenciasdiarias

import br.edu.iftm.pendenciasdiarias.util.ValidadorCampos
import br.edu.iftm.pendenciasdiarias.util.ValidadorPendencia
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class ValidadorTest {

    private val zona = ZoneId.of("America/Sao_Paulo")
    private val agora = LocalDateTime.of(2026, 12, 2, 10, 0).atZone(zona).toInstant().toEpochMilli()
    private val hora = 3_600_000L

    // Título
    @Test fun tituloValido() = assertNull(ValidadorPendencia.erroTitulo("Lavar o carro"))
    @Test fun tituloVazio() = assertNotNull(ValidadorPendencia.erroTitulo(""))
    @Test fun tituloSoEspacos() = assertNotNull(ValidadorPendencia.erroTitulo("    "))
    @Test fun tituloCurto() = assertNotNull(ValidadorPendencia.erroTitulo("ab"))
    @Test fun tituloSemLetras() = assertNotNull(ValidadorPendencia.erroTitulo("1234!"))
    @Test fun tituloLongo() = assertNotNull(ValidadorPendencia.erroTitulo("a".repeat(61)))
    @Test fun tituloComEspacosNasPontas() = assertNull(ValidadorPendencia.erroTitulo("  Pagar luz  "))

    // Prazo
    @Test fun prazoAusente() = assertNotNull(ValidadorPendencia.erroPrazo(null, agora, zona = zona))
    @Test fun prazoFuturo() = assertNull(ValidadorPendencia.erroPrazo(agora + hora, agora, zona = zona))
    @Test fun prazoNoPassado() = assertNotNull(ValidadorPendencia.erroPrazo(agora - hora, agora, zona = zona))
    @Test fun prazoMuitoDistante() =
        assertNotNull(ValidadorPendencia.erroPrazo(agora + 3L * 365 * 24 * hora, agora, zona = zona))
    @Test fun edicaoMantemPrazoVencido() =
        assertNull(ValidadorPendencia.erroPrazo(agora - hora, agora, prazoOriginal = agora - hora, zona = zona))
    @Test fun edicaoNaoAceitaNovoPrazoNoPassado() =
        assertNotNull(ValidadorPendencia.erroPrazo(agora - 2 * hora, agora, prazoOriginal = agora - hora, zona = zona))

    // Login e cadastro
    @Test fun emailValido() = assertNull(ValidadorCampos.erroEmail("aluno@iftm.edu.br"))
    @Test fun emailInvalido() = assertNotNull(ValidadorCampos.erroEmail("aluno@"))
    @Test fun senhaCurta() = assertNotNull(ValidadorCampos.erroSenha("123"))
    @Test fun senhaOk() = assertNull(ValidadorCampos.erroSenha("123456"))
}
