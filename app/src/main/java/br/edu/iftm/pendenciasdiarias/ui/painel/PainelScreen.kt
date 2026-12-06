package br.edu.iftm.pendenciasdiarias.ui.painel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.iftm.pendenciasdiarias.R
import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.ui.componentes.BarraProgresso
import br.edu.iftm.pendenciasdiarias.ui.componentes.BotaoIcone
import br.edu.iftm.pendenciasdiarias.ui.componentes.Icone
import br.edu.iftm.pendenciasdiarias.ui.componentes.IconeContexto
import br.edu.iftm.pendenciasdiarias.ui.componentes.ItemPendencia
import br.edu.iftm.pendenciasdiarias.ui.theme.AmareloAtencao
import br.edu.iftm.pendenciasdiarias.ui.theme.VermelhoAtrasada
import br.edu.iftm.pendenciasdiarias.ui.theme.corDaUrgencia
import br.edu.iftm.pendenciasdiarias.ui.theme.corTextoUrgencia
import br.edu.iftm.pendenciasdiarias.util.CargaContexto
import br.edu.iftm.pendenciasdiarias.util.Formatador
import br.edu.iftm.pendenciasdiarias.util.ResumoGlobal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PainelScreen(
    viewModel: PainelViewModel,
    emailUsuario: String?,
    irParaNovaPendencia: (Contexto?) -> Unit,
    irParaEdicao: (Long) -> Unit,
    irParaCapacidades: () -> Unit,
    irParaLista: () -> Unit,
    aoSair: () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val mensagem by viewModel.mensagem.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(mensagem) {
        mensagem?.let { snackbar.showSnackbar(it); viewModel.mensagemMostrada() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Minhas pendências", fontWeight = FontWeight.Bold)
                        emailUsuario?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                actions = {
                    BotaoIcone(R.drawable.ic_lista, "Todas as pendências", aoClicar = irParaLista)
                    BotaoIcone(R.drawable.ic_capacidade, "Capacidade por contexto", aoClicar = irParaCapacidades)
                    BotaoIcone(R.drawable.ic_sair, "Sair", aoClicar = aoSair)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { irParaNovaPendencia(null) },
                icon = { Icone(R.drawable.ic_adicionar, descricao = null, cor = MaterialTheme.colorScheme.onPrimaryContainer) },
                text = { Text("Nova pendência") },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { espacos ->
        if (estado.carregando) {
            Column(Modifier.fillMaxSize().padding(espacos), Arrangement.Center, Alignment.CenterHorizontally) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(espacos),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { CartaoResumo(estado.resumo) }

            item {
                Text("Carga por contexto", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(estado.cargas, key = { it.contexto.name }) { carga ->
                CartaoContexto(carga, aoAdicionar = { irParaNovaPendencia(carga.contexto) })
            }

            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    Arrangement.SpaceBetween,
                    Alignment.CenterVertically,
                ) {
                    Text("Próximos vencimentos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = irParaLista) { Text("Ver todas") }
                }
            }
            if (estado.proximas.isEmpty()) {
                item {
                    Text(
                        "Nenhuma pendência ativa. Toque em \"Nova pendência\" para registrar a primeira.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(estado.proximas, key = { it.id }) { pendencia ->
                ItemPendencia(
                    pendencia = pendencia,
                    agora = estado.agora,
                    aoAbrir = { irParaEdicao(pendencia.id) },
                    aoAlterarStatus = { viewModel.alterarStatus(pendencia, it) },
                )
            }
        }
    }
}

/** Resumo operacional global: abertas, concluídas na semana e taxa de resolução. */
@Composable
private fun CartaoResumo(resumo: ResumoGlobal) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth(),
    ) {
        val corTexto = MaterialTheme.colorScheme.onPrimary
        Column(Modifier.padding(20.dp)) {
            Text("Resumo operacional", color = corTexto, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                Indicador("${resumo.abertas}", "Abertas", corTexto, Modifier.weight(1f))
                Indicador("${resumo.concluidasNaSemana}", "Concluídas\nna semana", corTexto, Modifier.weight(1f))
                Indicador("${resumo.taxaResolucao}%", "Taxa de\nresolução", corTexto, Modifier.weight(1f))
            }
            if (resumo.atrasadas > 0 || resumo.vencendo > 0) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = corTexto.copy(alpha = 0.3f))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (resumo.atrasadas > 0) {
                        Selo(Formatador.plural(resumo.atrasadas, "atrasada", "atrasadas"), VermelhoAtrasada, Color.White)
                    }
                    if (resumo.vencendo > 0) {
                        Selo("${resumo.vencendo} vence${if (resumo.vencendo > 1) "m" else ""} em 24 h", AmareloAtencao, Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun Indicador(valor: String, rotulo: String, cor: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = cor)
        Text(rotulo, style = MaterialTheme.typography.bodySmall, color = cor, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Selo(texto: String, fundo: Color, cor: Color) {
    Surface(color = fundo, shape = RoundedCornerShape(50)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icone(R.drawable.ic_alerta, descricao = null, tamanho = 14.dp, cor = cor)
            Spacer(Modifier.width(4.dp))
            Text(texto, style = MaterialTheme.typography.labelMedium, color = cor, fontWeight = FontWeight.SemiBold)
        }
    }
}

/**
 * Card de um contexto: capacidade usada (ativas / limite), barra de progresso
 * das concluídas e alerta de urgência na cor do item mais urgente.
 */
@Composable
private fun CartaoContexto(carga: CargaContexto, aoAdicionar: () -> Unit) {
    val cor = corDaUrgencia(carga.nivel)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                IconeContexto(carga.contexto, tamanho = 36.dp)
                Column(Modifier.weight(1f)) {
                    Text(carga.contexto.rotulo, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${carga.ativas} de ${carga.limite} ativas" +
                            if (carga.lotado) " (capacidade esgotada)" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (carga.lotado) VermelhoAtrasada else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (carga.lotado) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
                FilledTonalIconButton(onClick = aoAdicionar, enabled = !carga.lotado) {
                    Icone(
                        R.drawable.ic_adicionar,
                        descricao = "Nova pendência em ${carga.contexto.rotulo}",
                        cor = if (carga.lotado) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        else MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            VagasCapacidade(carga)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text(
                    "${carga.concluidas} de ${carga.total} concluídas",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text("${carga.percentual}%", color = corTextoUrgencia(carga.nivel), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            BarraProgresso(carga.progresso, cor)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (carga.atrasadas > 0) {
                    Icone(R.drawable.ic_alerta, descricao = "Alerta", tamanho = 16.dp, cor = cor)
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    textoAlerta(carga),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (carga.atrasadas + carga.vencendo > 0) corTextoUrgencia(carga.nivel)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (carga.atrasadas + carga.vencendo > 0) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

/** Uma "vaga" por posição do limite: preenchida = ocupada por uma pendência ativa. */
@Composable
private fun VagasCapacidade(carga: CargaContexto) {
    val corOcupada = if (carga.lotado) VermelhoAtrasada else MaterialTheme.colorScheme.primary
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
        repeat(maxOf(carga.limite, carga.ativas)) { indice ->
            Surface(
                color = if (indice < carga.ativas) corOcupada else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.weight(1f).height(8.dp),
            ) {}
        }
    }
}

private fun textoAlerta(carga: CargaContexto): String = when {
    carga.total == 0 -> "Nenhuma pendência registrada"
    carga.atrasadas > 0 && carga.vencendo > 0 ->
        "${Formatador.plural(carga.atrasadas, "atrasada", "atrasadas")} e ${carga.vencendo} vencendo em 24 h"
    carga.atrasadas > 0 -> Formatador.plural(carga.atrasadas, "pendência atrasada", "pendências atrasadas")
    carga.vencendo > 0 -> "Atenção: ${Formatador.plural(carga.vencendo, "pendência vence", "pendências vencem")} em 24 h"
    carga.ativas == 0 -> "Tudo concluído"
    else -> "Tudo dentro do prazo"
}
