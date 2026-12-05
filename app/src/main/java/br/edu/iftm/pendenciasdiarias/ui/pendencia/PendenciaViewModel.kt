package br.edu.iftm.pendenciasdiarias.ui.pendencia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia
import br.edu.iftm.pendenciasdiarias.data.model.Prioridade
import br.edu.iftm.pendenciasdiarias.data.model.Status
import br.edu.iftm.pendenciasdiarias.data.repository.PendenciasRepository
import br.edu.iftm.pendenciasdiarias.data.repository.ResultadoSalvar
import br.edu.iftm.pendenciasdiarias.util.RegrasCapacidade
import br.edu.iftm.pendenciasdiarias.util.ValidadorPendencia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Quantas pendências ativas um contexto já tem e qual é o seu limite. */
data class Ocupacao(val ativas: Int, val limite: Int)

data class PendenciaUiState(
    /** Como a pendência estava salva (null = pendência nova). */
    val original: Pendencia? = null,
    val titulo: String = "",
    val contexto: Contexto? = null,
    val prioridade: Prioridade = Prioridade.MEDIA,
    val data: LocalDate? = null,
    val hora: LocalTime? = null,
    val status: Status = Status.PENDENTE,
    /** Ocupação de cada contexto, sem contar a própria pendência (atualizada em tempo real). */
    val ocupacao: Map<Contexto, Ocupacao> = emptyMap(),
    val erroTitulo: String? = null,
    val erroContexto: String? = null,
    val erroPrazo: String? = null,
    val carregando: Boolean = false,
    val salvando: Boolean = false,
    val concluido: Boolean = false,
) {
    val editando: Boolean get() = original != null

    /** Junta data e hora em milissegundos. Sem hora escolhida, vale o fim do dia (23:59). */
    val prazoMillis: Long?
        get() = data?.atTime(hora ?: FIM_DO_DIA)?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()

    /** Aviso mostrado assim que o usuário escolhe um contexto lotado (antes mesmo de salvar). */
    val avisoCapacidade: String?
        get() {
            val escolhido = contexto ?: return null
            val ocupado = ocupacao[escolhido] ?: return null
            val precisaDeVaga = RegrasCapacidade.ocupaNovaVaga(original, escolhido, status)
            return if (precisaDeVaga && !RegrasCapacidade.cabe(ocupado.ativas, ocupado.limite)) {
                RegrasCapacidade.mensagemEsgotada(escolhido, ocupado.ativas, ocupado.limite)
            } else null
        }

    companion object {
        val FIM_DO_DIA: LocalTime = LocalTime.of(23, 59)
    }
}

/**
 * Formulário de pendência. Com [id] = 0 cria uma nova; com outro id, edita.
 * [contextoInicial] já deixa um contexto marcado (atalho "+" dos cards do painel).
 */
class PendenciaViewModel(
    private val repositorio: PendenciasRepository,
    private val userId: String,
    private val id: Long,
    contextoInicial: Contexto?,
) : ViewModel() {

    private val formulario = MutableStateFlow(PendenciaUiState(contexto = contextoInicial, carregando = id != 0L))

    /** O formulário digitado + a ocupação atual de cada contexto, vinda do banco. */
    val estado: StateFlow<PendenciaUiState> =
        combine(formulario, repositorio.pendencias(userId), repositorio.limites(userId)) { form, pendencias, limites ->
            form.copy(
                ocupacao = Contexto.entries.associateWith { contexto ->
                    Ocupacao(
                        ativas = pendencias.count { it.contexto == contexto && it.status.ativa && it.id != id },
                        limite = limites.getValue(contexto),
                    )
                }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), formulario.value)

    init {
        if (id != 0L) {
            viewModelScope.launch {
                val salva = repositorio.buscar(id, userId)
                if (salva == null) {
                    formulario.update { it.copy(carregando = false, concluido = true) }
                    return@launch
                }
                val momento = Instant.ofEpochMilli(salva.prazo).atZone(ZoneId.systemDefault())
                formulario.update {
                    it.copy(
                        original = salva,
                        titulo = salva.titulo,
                        contexto = salva.contexto,
                        prioridade = salva.prioridade,
                        data = momento.toLocalDate(),
                        hora = momento.toLocalTime().withSecond(0).withNano(0),
                        status = salva.status,
                        carregando = false,
                    )
                }
            }
        }
    }

    fun alterarTitulo(texto: String) =
        formulario.update { it.copy(titulo = texto.take(ValidadorPendencia.TAMANHO_MAXIMO_TITULO), erroTitulo = null) }

    fun selecionarContexto(contexto: Contexto) = formulario.update { it.copy(contexto = contexto, erroContexto = null) }

    fun selecionarPrioridade(prioridade: Prioridade) = formulario.update { it.copy(prioridade = prioridade) }

    fun selecionarStatus(status: Status) = formulario.update { it.copy(status = status) }

    fun selecionarData(data: LocalDate) =
        formulario.update { it.copy(data = data, hora = it.hora ?: PendenciaUiState.FIM_DO_DIA, erroPrazo = null) }

    fun selecionarHora(hora: LocalTime) = formulario.update { it.copy(hora = hora, erroPrazo = null) }

    fun salvar() {
        val atual = estado.value
        if (atual.salvando) return
        val agora = System.currentTimeMillis()

        val erroTitulo = ValidadorPendencia.erroTitulo(atual.titulo)
        val erroContexto = if (atual.contexto == null) "Escolha um contexto." else null
        val erroPrazo = ValidadorPendencia.erroPrazo(atual.prazoMillis, agora, atual.original?.prazo)
        formulario.update { it.copy(erroTitulo = erroTitulo, erroContexto = erroContexto, erroPrazo = erroPrazo) }
        if (erroTitulo != null || erroContexto != null || erroPrazo != null || atual.avisoCapacidade != null) return

        viewModelScope.launch {
            formulario.update { it.copy(salvando = true) }
            val pendencia = Pendencia(
                id = id,
                userId = userId,
                titulo = atual.titulo.trim(),
                contexto = atual.contexto!!,
                prioridade = atual.prioridade,
                prazo = atual.prazoMillis!!,
                status = atual.status,
                criadaEm = atual.original?.criadaEm ?: agora,
                concluidaEm = atual.original?.concluidaEm,
            )
            when (repositorio.salvar(pendencia, atual.original)) {
                ResultadoSalvar.Salvo -> formulario.update { it.copy(salvando = false, concluido = true) }
                // Outra tela pode ter ocupado a vaga; o aviso aparece pelo avisoCapacidade.
                is ResultadoSalvar.CapacidadeEsgotada -> formulario.update { it.copy(salvando = false) }
            }
        }
    }

    fun excluir() {
        val original = estado.value.original ?: return
        viewModelScope.launch {
            repositorio.excluir(original)
            formulario.update { it.copy(concluido = true) }
        }
    }
}
