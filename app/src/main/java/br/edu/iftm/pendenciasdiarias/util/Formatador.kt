package br.edu.iftm.pendenciasdiarias.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatador {

    private val brasil: Locale = Locale.forLanguageTag("pt-BR")
    private val dataHora = DateTimeFormatter.ofPattern("dd/MM 'às' HH:mm", brasil)
    private val dataCompleta = DateTimeFormatter.ofPattern("EEE, dd/MM/yyyy", brasil)
    private val hora = DateTimeFormatter.ofPattern("HH:mm", brasil)

    /** 06/12 às 18:00 */
    fun dataHora(millis: Long): String =
        dataHora.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

    /** "sáb., 06/12/2026" -> "Sáb., 06/12/2026" */
    fun data(dia: LocalDate): String = dataCompleta.format(dia).replaceFirstChar { it.titlecase(brasil) }

    fun hora(horario: LocalTime): String = hora.format(horario)

    /** 1 -> "1 pendência", 3 -> "3 pendências" */
    fun plural(quantidade: Int, singular: String, plural: String): String =
        "$quantidade ${if (quantidade == 1) singular else plural}"
}
