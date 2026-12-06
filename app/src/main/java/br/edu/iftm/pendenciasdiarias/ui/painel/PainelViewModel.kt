package br.edu.iftm.pendenciasdiarias.ui.painel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia
import br.edu.iftm.pendenciasdiarias.data.model.Status
import br.edu.iftm.pendenciasdiarias.data.repository.PendenciasRepository
import br.edu.iftm.pendenciasdiarias.data.repository.ResultadoSalvar
import br.edu.iftm.pendenciasdiarias.util.CargaContexto
import br.edu.iftm.pendenciasdiarias.util.Indicadores
import br.edu.iftm.pendenciasdiarias.util.ResumoGlobal
import br.edu.iftm.pendenciasdiarias.util.relogio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PainelUiState(
    val resumo: ResumoGlobal = ResumoGlobal(),
    val cargas: List<CargaContexto> = emptyList(),
    /** Pendências ativas mais urgentes (atrasadas primeiro). */
    val proximas: List<Pendencia> = emptyList(),
    val agora: Long = System.currentTimeMillis(),
    val carregando: Boolean = true,
)

class PainelViewModel(
    private val repositorio: PendenciasRepository,
    userId: String,
) : ViewModel() {

    /**
     * Junta (combine) três fontes: as pendências, os limites e o relógio.
     * Se QUALQUER uma mudar (nova pendência, novo limite ou simplesmente o tempo
     * passar), o estado é recalculado e a tela se redesenha sozinha.
     */
    val estado: StateFlow<PainelUiState> =
        combine(repositorio.pendencias(userId), repositorio.limites(userId), relogio()) { pendencias, limites, agora ->
            PainelUiState(
                resumo = Indicadores.resumo(pendencias, agora),
                cargas = Indicadores.cargas(pendencias, limites, agora),
                proximas = pendencias.filter { it.status.ativa }
                    .sortedWith(Indicadores.ordemDeAtencao)
                    .take(QTD_PROXIMAS),
                agora = agora,
                carregando = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PainelUiState(),
        )

    /** Mensagem rápida (Snackbar), ex.: capacidade esgotada ao reabrir uma pendência. */
    private val _mensagem = MutableStateFlow<String?>(null)
    val mensagem: StateFlow<String?> = _mensagem.asStateFlow()

    fun alterarStatus(pendencia: Pendencia, novo: Status) {
        viewModelScope.launch {
            val resultado = repositorio.alterarStatus(pendencia, novo)
            if (resultado is ResultadoSalvar.CapacidadeEsgotada) _mensagem.update { resultado.mensagem }
        }
    }

    fun mensagemMostrada() = _mensagem.update { null }

    companion object {
        /** Quantas pendências aparecem em "Próximos vencimentos" (a lista completa fica na tela Pendências). */
        const val QTD_PROXIMAS = 4
    }
}
