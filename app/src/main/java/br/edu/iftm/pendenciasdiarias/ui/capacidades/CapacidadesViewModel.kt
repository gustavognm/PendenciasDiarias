package br.edu.iftm.pendenciasdiarias.ui.capacidades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.data.repository.PendenciasRepository
import br.edu.iftm.pendenciasdiarias.util.RegrasCapacidade
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CapacidadesUiState(
    /** Limite escolhido para cada contexto. */
    val limites: Map<Contexto, Int> = Contexto.entries.associateWith { it.limitePadrao },
    /** Pendências ativas hoje em cada contexto (para avisar se o novo limite ficar abaixo). */
    val ativas: Map<Contexto, Int> = emptyMap(),
    val carregando: Boolean = true,
    val salvo: Boolean = false,
) {
    val capacidadeTotal: Int get() = limites.values.sum()
}

class CapacidadesViewModel(
    private val repositorio: PendenciasRepository,
    private val userId: String,
) : ViewModel() {

    private val _estado = MutableStateFlow(CapacidadesUiState())
    val estado: StateFlow<CapacidadesUiState> = _estado.asStateFlow()

    init {
        // Preenche com os limites já salvos (ou os padrões) e conta as ativas.
        viewModelScope.launch {
            val limites = repositorio.limites(userId).first()
            val pendencias = repositorio.pendencias(userId).first()
            _estado.update {
                it.copy(
                    limites = limites,
                    ativas = Contexto.entries.associateWith { c -> pendencias.count { p -> p.contexto == c && p.status.ativa } },
                    carregando = false,
                )
            }
        }
    }

    fun aumentar(contexto: Contexto) = mudar(contexto, +1)
    fun diminuir(contexto: Contexto) = mudar(contexto, -1)

    /** Os botões só deixam o limite ficar entre 1 e 10, então não há valor inválido para salvar. */
    private fun mudar(contexto: Contexto, passo: Int) = _estado.update {
        val novo = (it.limites.getValue(contexto) + passo)
            .coerceIn(RegrasCapacidade.LIMITE_MINIMO, RegrasCapacidade.LIMITE_MAXIMO)
        it.copy(limites = it.limites + (contexto to novo))
    }

    fun restaurarPadroes() = _estado.update { it.copy(limites = Contexto.entries.associateWith { c -> c.limitePadrao }) }

    fun salvar() {
        viewModelScope.launch {
            repositorio.salvarLimites(userId, _estado.value.limites)
            _estado.update { it.copy(salvo = true) }
        }
    }
}
