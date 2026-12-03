package br.edu.iftm.pendenciasdiarias.util

import java.time.Instant
import java.time.ZoneId

/** Validação do formulário de pendência. Cada função devolve a mensagem de erro, ou null se estiver tudo certo. */
object ValidadorPendencia {

    const val TAMANHO_MINIMO_TITULO = 3
    const val TAMANHO_MAXIMO_TITULO = 60
    const val ANOS_MAXIMOS_PRAZO = 2L

    fun erroTitulo(titulo: String): String? {
        val limpo = titulo.trim()
        return when {
            limpo.isEmpty() -> "Informe o título da pendência."
            limpo.length < TAMANHO_MINIMO_TITULO -> "Use pelo menos $TAMANHO_MINIMO_TITULO caracteres."
            limpo.length > TAMANHO_MAXIMO_TITULO -> "Use no máximo $TAMANHO_MAXIMO_TITULO caracteres."
            limpo.none { it.isLetter() } -> "O título precisa ter pelo menos uma letra."
            else -> null
        }
    }

    /**
     * @param prazo dia e hora escolhidos (null = não escolhido).
     * @param prazoOriginal prazo salvo antes, na edição. Uma pendência que já
     * venceu pode ser editada sem trocar o prazo; só não se aceita um NOVO prazo no passado.
     */
    fun erroPrazo(
        prazo: Long?,
        agora: Long,
        prazoOriginal: Long? = null,
        zona: ZoneId = ZoneId.systemDefault(),
    ): String? {
        if (prazo == null) return "Escolha a data do prazo."
        if (prazo == prazoOriginal) return null
        if (prazo < agora) return "O prazo não pode estar no passado."
        val maximo = Instant.ofEpochMilli(agora).atZone(zona).plusYears(ANOS_MAXIMOS_PRAZO).toInstant().toEpochMilli()
        if (prazo > maximo) return "O prazo pode ser de no máximo $ANOS_MAXIMOS_PRAZO anos."
        return null
    }
}
