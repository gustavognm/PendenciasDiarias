package br.edu.iftm.pendenciasdiarias.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import br.edu.iftm.pendenciasdiarias.data.model.Prioridade
import br.edu.iftm.pendenciasdiarias.util.NivelUrgencia

// Cores de urgência (mesmas do protótipo no Figma)
val VerdeNoPrazo = Color(0xFF2E7D32)
val AmareloAtencao = Color(0xFFF9A825)
val VermelhoAtrasada = Color(0xFFC62828)
val CinzaConcluida = Color(0xFF9E9E9E)

fun corDaUrgencia(nivel: NivelUrgencia): Color = when (nivel) {
    NivelUrgencia.VERDE -> VerdeNoPrazo
    NivelUrgencia.AMARELO -> AmareloAtencao
    NivelUrgencia.VERMELHO -> VermelhoAtrasada
    NivelUrgencia.CONCLUIDA -> CinzaConcluida
}

/**
 * Cor para TEXTO de urgência. O amarelo puro fica apagado sobre fundo claro,
 * então textos usam um âmbar escuro; faixas e barras continuam no amarelo.
 */
fun corTextoUrgencia(nivel: NivelUrgencia): Color =
    if (nivel == NivelUrgencia.AMARELO) AmbarTexto else corDaUrgencia(nivel)

val AmbarTexto = Color(0xFF9A6700)

fun corDaPrioridade(prioridade: Prioridade): Color = when (prioridade) {
    Prioridade.ALTA -> Color(0xFFD84315)
    Prioridade.MEDIA -> Color(0xFF5C6BC0)
    Prioridade.BAIXA -> Color(0xFF78909C)
}

private val CoresClaras = lightColorScheme(
    primary = Color(0xFF283593),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF0E1A5C),
    secondary = Color(0xFF455A64),
    background = Color(0xFFF5F6FA),
    surface = Color.White,
    error = VermelhoAtrasada,
)

private val CoresEscuras = darkColorScheme(
    primary = Color(0xFFB9C3FF),
    onPrimary = Color(0xFF0E1A5C),
    primaryContainer = Color(0xFF34418F),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFFB0BEC5),
    error = Color(0xFFEF9A9A),
)

@Composable
fun PendenciasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) CoresEscuras else CoresClaras,
        content = content,
    )
}
