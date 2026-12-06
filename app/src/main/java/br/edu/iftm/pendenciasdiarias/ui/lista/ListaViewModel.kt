package br.edu.iftm.pendenciasdiarias.ui.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia
import br.edu.iftm.pendenciasdiarias.data.model.Prioridade
import br.edu.iftm.pendenciasdiarias.data.model.Status
import br.edu.iftm.pendenciasdiarias.data.repository.PendenciasRepository
import br.edu.iftm.pendenciasdiarias.data.repository.ResultadoSalvar
import br.edu.iftm.pendenciasdiarias.util.Indicadores
import br.edu.iftm.pendenciasdiarias.util.relogio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Filtros escolhidos nos chips; null = sem filtro. */
data class Filtros(val status: Status? = null, val prioridade: Prioridade? = null)

data class ListaUiState(
    val filtros: Filtros = Filtros(),
    /** Pendências já filtradas e ordenadas (mais urgentes primeiro). */
    val pendencias: List<Pendencia> = emptyList(),
    val totalSemFiltro: Int = 0,
    val agora: Long = System.currentTimeMillis(),
    val carregando: Boolean = true,
)

class ListaViewModel(
    private val repositorio: PendenciasRepository,
    userId: String,
) : ViewModel() {

    private val filtros = MutableStateFlow(Filtros())

    /** Junta pendências, filtros e relógio; muda sozinho quando qualquer um muda. */
    val estado: StateFlow<ListaUiState> =
        combine(repositorio.pendencias(userId), filtros, relogio()) { todas, filtro, agora ->
            ListaUiState(
                filtros = filtro,
                pendencias = todas
                    .filter { filtro.status == null || it.status == filtro.status }
                    .filter { filtro.prioridade == null || it.prioridade == filtro.prioridade }
                    .sortedWith(Indicadores.ordemDeAtencao),
                totalSemFiltro = todas.size,
                agora = agora,
                carregando = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListaUiState())

    private val _mensagem = MutableStateFlow<String?>(null)
    val mensagem: StateFlow<String?> = _mensagem.asStateFlow()

    fun filtrarStatus(status: Status?) = filtros.update { it.copy(status = status) }
    fun filtrarPrioridade(prioridade: Prioridade?) = filtros.update { it.copy(prioridade = prioridade) }
    fun limparFiltros() = filtros.update { Filtros() }

    fun alterarStatus(pendencia: Pendencia, novo: Status) {
        viewModelScope.launch {
            val resultado = repositorio.alterarStatus(pendencia, novo)
            if (resultado is ResultadoSalvar.CapacidadeEsgotada) _mensagem.update { resultado.mensagem }
        }
    }

    fun mensagemMostrada() = _mensagem.update { null }
}
