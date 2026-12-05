package br.edu.iftm.pendenciasdiarias.ui.pendencia

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.iftm.pendenciasdiarias.R
import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.data.model.Prioridade
import br.edu.iftm.pendenciasdiarias.data.model.Status
import br.edu.iftm.pendenciasdiarias.ui.componentes.BotaoIcone
import br.edu.iftm.pendenciasdiarias.ui.componentes.BotaoVoltar
import br.edu.iftm.pendenciasdiarias.ui.componentes.DialogoExcluirPendencia
import br.edu.iftm.pendenciasdiarias.ui.componentes.Icone
import br.edu.iftm.pendenciasdiarias.ui.theme.corDaPrioridade
import br.edu.iftm.pendenciasdiarias.ui.theme.corTextoUrgencia
import br.edu.iftm.pendenciasdiarias.util.Formatador
import br.edu.iftm.pendenciasdiarias.util.Urgencia
import br.edu.iftm.pendenciasdiarias.util.ValidadorPendencia
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PendenciaScreen(viewModel: PendenciaViewModel, aoVoltar: () -> Unit) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LaunchedEffect(estado.concluido) { if (estado.concluido) aoVoltar() }

    var mostrarCalendario by remember { mutableStateOf(false) }
    var mostrarRelogio by remember { mutableStateOf(false) }
    var confirmarExclusao by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (estado.editando) "Editar pendência" else "Nova pendência") },
                navigationIcon = { BotaoVoltar(aoVoltar) },
                actions = {
                    if (estado.editando) {
                        BotaoIcone(R.drawable.ic_excluir, "Excluir", MaterialTheme.colorScheme.error) { confirmarExclusao = true }
                    }
                },
            )
        },
    ) { espacos ->
        if (estado.carregando) {
            Column(Modifier.fillMaxSize().padding(espacos), Arrangement.Center, Alignment.CenterHorizontally) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacos)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = estado.titulo,
                onValueChange = viewModel::alterarTitulo,
                label = { Text("Título *") },
                placeholder = { Text(estado.contexto?.exemploTitulo ?: "Ex.: Estudar para a prova de Cálculo") },
                singleLine = true,
                isError = estado.erroTitulo != null,
                supportingText = {
                    Text(estado.erroTitulo ?: "${estado.titulo.length}/${ValidadorPendencia.TAMANHO_MAXIMO_TITULO}")
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )

            Titulo("Contexto *")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Contexto.entries.forEach { contexto ->
                    val ocupacao = estado.ocupacao[contexto]
                    FilterChip(
                        selected = estado.contexto == contexto,
                        onClick = { viewModel.selecionarContexto(contexto) },
                        label = {
                            Text(contexto.rotulo + (ocupacao?.let { "  ${it.ativas}/${it.limite}" } ?: ""))
                        },
                        leadingIcon = { Icone(contexto.icone, descricao = null, tamanho = 18.dp) },
                    )
                }
            }
            MensagemErro(estado.erroContexto)
            estado.avisoCapacidade?.let { AvisoCapacidade(it) }

            Titulo("Prioridade *")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Prioridade.entries.forEach { prioridade ->
                    FilterChip(
                        selected = estado.prioridade == prioridade,
                        onClick = { viewModel.selecionarPrioridade(prioridade) },
                        label = { Text(prioridade.rotulo) },
                        leadingIcon = {
                            Icone(R.drawable.ic_prioridade, descricao = null, tamanho = 18.dp, cor = corDaPrioridade(prioridade))
                        },
                    )
                }
            }

            Titulo("Prazo *")
            val hoje = LocalDate.now()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Hoje" to hoje, "Amanhã" to hoje.plusDays(1), "Em 7 dias" to hoje.plusDays(7)).forEach { (rotulo, dia) ->
                    FilterChip(
                        selected = estado.data == dia,
                        onClick = { viewModel.selecionarData(dia) },
                        label = { Text(rotulo) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { mostrarCalendario = true }, modifier = Modifier.weight(1.6f)) {
                    Icone(R.drawable.ic_calendario, descricao = null, tamanho = 18.dp, cor = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(estado.data?.let(Formatador::data) ?: "Escolher data")
                }
                OutlinedButton(onClick = { mostrarRelogio = true }, modifier = Modifier.weight(1f)) {
                    Icone(R.drawable.ic_relogio, descricao = null, tamanho = 18.dp, cor = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(Formatador.hora(estado.hora ?: PendenciaUiState.FIM_DO_DIA))
                }
            }
            if (estado.erroPrazo != null) {
                MensagemErro(estado.erroPrazo)
            } else {
                estado.prazoMillis?.let { prazo ->
                    val agora = System.currentTimeMillis()
                    Text(
                        Urgencia.descricao(prazo, agora),
                        color = corTextoUrgencia(Urgencia.nivel(prazo, Status.PENDENTE, agora)),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Titulo("Status atual")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Status.entries.forEach { status ->
                    FilterChip(
                        selected = estado.status == status,
                        onClick = { viewModel.selecionarStatus(status) },
                        label = { Text(status.rotulo) },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = viewModel::salvar,
                enabled = !estado.salvando,
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) { Text(if (estado.editando) "Salvar alterações" else "Salvar pendência") }
        }
    }

    if (mostrarCalendario) {
        SeletorData(
            inicial = estado.data,
            aoEscolher = { viewModel.selecionarData(it); mostrarCalendario = false },
            aoCancelar = { mostrarCalendario = false },
        )
    }
    if (mostrarRelogio) {
        SeletorHora(
            inicial = estado.hora ?: PendenciaUiState.FIM_DO_DIA,
            aoEscolher = { viewModel.selecionarHora(it); mostrarRelogio = false },
            aoCancelar = { mostrarRelogio = false },
        )
    }
    if (confirmarExclusao) {
        estado.original?.let { original ->
            DialogoExcluirPendencia(
                pendencia = original,
                aoConfirmar = { confirmarExclusao = false; viewModel.excluir() },
                aoCancelar = { confirmarExclusao = false },
            )
        }
    }
}

/**
 * Calendário que não deixa escolher dias passados. O DatePicker trabalha com
 * datas em UTC, por isso a conversão usa ZoneOffset.UTC.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorData(inicial: LocalDate?, aoEscolher: (LocalDate) -> Unit, aoCancelar: () -> Unit) {
    val hojeUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val estado = rememberDatePickerState(
        initialSelectedDateMillis = inicial?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= hojeUtc
            override fun isSelectableYear(year: Int) = year >= LocalDate.now().year
        },
    )
    DatePickerDialog(
        onDismissRequest = aoCancelar,
        confirmButton = {
            TextButton(
                onClick = {
                    estado.selectedDateMillis?.let {
                        aoEscolher(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                },
                enabled = estado.selectedDateMillis != null,
            ) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } },
    ) {
        DatePicker(state = estado)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorHora(inicial: LocalTime, aoEscolher: (LocalTime) -> Unit, aoCancelar: () -> Unit) {
    val estado = rememberTimePickerState(initialHour = inicial.hour, initialMinute = inicial.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text("Hora do prazo") },
        text = { TimePicker(state = estado) },
        confirmButton = { TextButton(onClick = { aoEscolher(LocalTime.of(estado.hour, estado.minute)) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } },
    )
}

@Composable
private fun AvisoCapacidade(texto: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icone(R.drawable.ic_alerta, descricao = null, tamanho = 20.dp, cor = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(8.dp))
            Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

@Composable
private fun Titulo(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun MensagemErro(texto: String?) {
    if (texto != null) Text(texto, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
