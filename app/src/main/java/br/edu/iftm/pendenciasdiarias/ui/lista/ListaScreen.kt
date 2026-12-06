package br.edu.iftm.pendenciasdiarias.ui.lista

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.iftm.pendenciasdiarias.R
import br.edu.iftm.pendenciasdiarias.data.model.Prioridade
import br.edu.iftm.pendenciasdiarias.data.model.Status
import br.edu.iftm.pendenciasdiarias.ui.componentes.BotaoVoltar
import br.edu.iftm.pendenciasdiarias.ui.componentes.Icone
import br.edu.iftm.pendenciasdiarias.ui.componentes.ItemPendencia
import br.edu.iftm.pendenciasdiarias.ui.theme.corDaPrioridade
import br.edu.iftm.pendenciasdiarias.util.Formatador

/** Todas as pendências, com filtros rápidos por status e por prioridade. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(viewModel: ListaViewModel, irParaEdicao: (Long) -> Unit, aoVoltar: () -> Unit) {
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
                        Text("Pendências")
                        Text(
                            Formatador.plural(estado.pendencias.size, "resultado", "resultados"),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
                navigationIcon = { BotaoVoltar(aoVoltar) },
                actions = {
                    if (estado.filtros != Filtros()) TextButton(onClick = viewModel::limparFiltros) { Text("Limpar") }
                },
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Rotulo("Status") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(estado.filtros.status == null, { viewModel.filtrarStatus(null) }, { Text("Todos") })
                    }
                    items(Status.entries) { status ->
                        FilterChip(
                            selected = estado.filtros.status == status,
                            onClick = { viewModel.filtrarStatus(status) },
                            label = { Text(status.rotulo) },
                        )
                    }
                }
            }
            item { Rotulo("Prioridade") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(estado.filtros.prioridade == null, { viewModel.filtrarPrioridade(null) }, { Text("Todas") })
                    }
                    items(Prioridade.entries) { prioridade ->
                        FilterChip(
                            selected = estado.filtros.prioridade == prioridade,
                            onClick = { viewModel.filtrarPrioridade(prioridade) },
                            label = { Text(prioridade.rotulo) },
                            leadingIcon = {
                                Icone(R.drawable.ic_prioridade, descricao = null, tamanho = 18.dp, cor = corDaPrioridade(prioridade))
                            },
                        )
                    }
                }
            }

            if (estado.pendencias.isEmpty()) {
                item {
                    Text(
                        if (estado.totalSemFiltro == 0) "Nenhuma pendência registrada ainda."
                        else "Nenhuma pendência com esses filtros.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            items(estado.pendencias, key = { it.id }) { pendencia ->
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

@Composable
private fun Rotulo(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
}
