package br.edu.iftm.pendenciasdiarias.ui.capacidades

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.iftm.pendenciasdiarias.R
import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.ui.componentes.BotaoVoltar
import br.edu.iftm.pendenciasdiarias.ui.componentes.Icone
import br.edu.iftm.pendenciasdiarias.ui.componentes.IconeContexto
import br.edu.iftm.pendenciasdiarias.ui.theme.AmareloAtencao
import br.edu.iftm.pendenciasdiarias.util.RegrasCapacidade

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapacidadesScreen(viewModel: CapacidadesViewModel, aoVoltar: () -> Unit) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LaunchedEffect(estado.salvo) { if (estado.salvo) aoVoltar() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Capacidade diária") },
                navigationIcon = { BotaoVoltar(aoVoltar) },
            )
        },
    ) { espacos ->
        if (estado.carregando) {
            Column(Modifier.fillMaxSize().padding(espacos).padding(32.dp)) { CircularProgressIndicator() }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacos)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Quantas pendências você consegue manter ativas ao mesmo tempo em cada contexto? " +
                    "Ao atingir o limite, conclua algo antes de começar uma nova (limite WIP).",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Contexto.entries.forEach { contexto ->
                LinhaCapacidade(
                    contexto = contexto,
                    limite = estado.limites.getValue(contexto),
                    ativas = estado.ativas[contexto] ?: 0,
                    aoDiminuir = { viewModel.diminuir(contexto) },
                    aoAumentar = { viewModel.aumentar(contexto) },
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Capacidade total")
                    Text(
                        "${estado.capacidadeTotal} pendências ativas",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Button(onClick = viewModel::salvar, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Salvar capacidades")
            }
            TextButton(onClick = viewModel::restaurarPadroes, modifier = Modifier.fillMaxWidth()) {
                Text("Restaurar padrões (3, 4 e 2)")
            }
        }
    }
}

/** Um contexto com os botões - e + para ajustar o limite. */
@Composable
private fun LinhaCapacidade(
    contexto: Contexto,
    limite: Int,
    ativas: Int,
    aoDiminuir: () -> Unit,
    aoAumentar: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconeContexto(contexto, tamanho = 40.dp)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(contexto.rotulo, fontWeight = FontWeight.SemiBold)
                    Text(
                        "$ativas ativas agora",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalIconButton(onClick = aoDiminuir, enabled = limite > RegrasCapacidade.LIMITE_MINIMO) {
                    Icone(R.drawable.ic_remover, descricao = "Diminuir limite de ${contexto.rotulo}")
                }
                Text(
                    "$limite",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = 40.dp),
                )
                FilledTonalIconButton(onClick = aoAumentar, enabled = limite < RegrasCapacidade.LIMITE_MAXIMO) {
                    Icone(R.drawable.ic_adicionar, descricao = "Aumentar limite de ${contexto.rotulo}")
                }
            }
            if (ativas > limite) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icone(R.drawable.ic_alerta, descricao = null, tamanho = 16.dp, cor = AmareloAtencao)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Você já tem $ativas ativas. Novas pendências ficarão bloqueadas até concluir ${ativas - limite + 1}.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
