package br.edu.iftm.pendenciasdiarias.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.edu.iftm.pendenciasdiarias.R
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia
import br.edu.iftm.pendenciasdiarias.data.model.Prioridade
import br.edu.iftm.pendenciasdiarias.data.model.Status
import br.edu.iftm.pendenciasdiarias.ui.theme.corDaPrioridade
import br.edu.iftm.pendenciasdiarias.ui.theme.corDaUrgencia
import br.edu.iftm.pendenciasdiarias.ui.theme.corTextoUrgencia
import br.edu.iftm.pendenciasdiarias.util.Formatador
import br.edu.iftm.pendenciasdiarias.util.NivelUrgencia
import br.edu.iftm.pendenciasdiarias.util.Urgencia

/**
 * Card de uma pendência. A faixa colorida à esquerda mostra a urgência
 * (verde, amarelo ou vermelho) e o chip de status abre um menu para trocá-lo.
 */
@Composable
fun ItemPendencia(
    pendencia: Pendencia,
    agora: Long,
    aoAbrir: () -> Unit,
    aoAlterarStatus: (Status) -> Unit,
) {
    val nivel = Urgencia.nivel(pendencia.prazo, pendencia.status, agora)
    val cor = corDaUrgencia(nivel)
    val concluida = pendencia.status == Status.CONCLUIDA

    Card(Modifier.fillMaxWidth().clickable(onClick = aoAbrir)) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(cor))
            Row(
                Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconeContexto(pendencia.contexto, tamanho = 36.dp)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(
                        pendencia.titulo,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (concluida) TextDecoration.LineThrough else null,
                        color = if (concluida) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SeloPrioridade(pendencia.prioridade)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            Formatador.dataHora(pendencia.prazo),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!concluida) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (nivel == NivelUrgencia.VERMELHO) {
                                Icone(R.drawable.ic_alerta, descricao = "Atrasada", tamanho = 14.dp, cor = cor)
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                Urgencia.descricao(pendencia.prazo, agora),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = corTextoUrgencia(nivel),
                            )
                        }
                    }
                }
                SeletorStatus(pendencia.status, aoAlterarStatus)
            }
        }
    }
}

/** Bandeira + nome da prioridade, na cor da prioridade. */
@Composable
fun SeloPrioridade(prioridade: Prioridade) {
    val cor = corDaPrioridade(prioridade)
    Row(
        Modifier.background(cor.copy(alpha = 0.12f), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icone(R.drawable.ic_prioridade, descricao = null, tamanho = 12.dp, cor = cor)
        Spacer(Modifier.width(3.dp))
        Text(prioridade.rotulo, style = MaterialTheme.typography.labelSmall, color = cor, fontWeight = FontWeight.Bold)
    }
}

/** Chip com o status atual; ao tocar, abre um menu com os três status. */
@Composable
fun SeletorStatus(atual: Status, aoEscolher: (Status) -> Unit) {
    var aberto by remember { mutableStateOf(false) }
    Box {
        AssistChip(
            onClick = { aberto = true },
            label = { Text(atual.rotulo, style = MaterialTheme.typography.labelSmall) },
            trailingIcon = { Icone(R.drawable.ic_expandir, descricao = "Trocar status", tamanho = 16.dp) },
        )
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            Status.entries.forEach { status ->
                DropdownMenuItem(
                    text = { Text(status.rotulo, fontWeight = if (status == atual) FontWeight.Bold else FontWeight.Normal) },
                    onClick = {
                        aberto = false
                        if (status != atual) aoEscolher(status)
                    },
                )
            }
        }
    }
}

/** Barra de progresso arredondada na cor pedida. */
@Composable
fun BarraProgresso(fracao: Float, cor: Color, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { fracao.coerceIn(0f, 1f) },
        color = cor,
        trackColor = cor.copy(alpha = 0.2f),
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
        modifier = modifier.fillMaxWidth().height(10.dp),
    )
}

/** Pede confirmação antes de apagar uma pendência. */
@Composable
fun DialogoExcluirPendencia(pendencia: Pendencia, aoConfirmar: () -> Unit, aoCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text("Excluir pendência?") },
        text = { Text(pendencia.titulo) },
        confirmButton = {
            TextButton(onClick = aoConfirmar) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } },
    )
}

