package br.edu.iftm.pendenciasdiarias.data.repository

import br.edu.iftm.pendenciasdiarias.data.local.CapacidadeDao
import br.edu.iftm.pendenciasdiarias.data.local.PendenciaDao
import br.edu.iftm.pendenciasdiarias.data.model.Capacidade
import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia
import br.edu.iftm.pendenciasdiarias.data.model.Status
import br.edu.iftm.pendenciasdiarias.util.RegrasCapacidade
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Resultado de uma tentativa de salvar: ou deu certo, ou o contexto estava lotado. */
sealed interface ResultadoSalvar {
    data object Salvo : ResultadoSalvar
    data class CapacidadeEsgotada(val contexto: Contexto, val ativas: Int, val limite: Int) : ResultadoSalvar {
        val mensagem: String get() = RegrasCapacidade.mensagemEsgotada(contexto, ativas, limite)
    }
}

/** Acesso aos dados de pendências e capacidades (Room), com a regra do limite WIP. */
class PendenciasRepository(
    private val pendenciaDao: PendenciaDao,
    private val capacidadeDao: CapacidadeDao,
) {

    fun pendencias(userId: String): Flow<List<Pendencia>> = pendenciaDao.pendenciasDoUsuario(userId)

    /** Limite de cada contexto; quem ainda não foi definido usa o valor padrão. */
    fun limites(userId: String): Flow<Map<Contexto, Int>> =
        capacidadeDao.capacidadesDoUsuario(userId).map { salvas ->
            val porContexto = salvas.associate { it.contexto to it.limite }
            Contexto.entries.associateWith { porContexto[it] ?: it.limitePadrao }
        }

    suspend fun buscar(id: Long, userId: String): Pendencia? = pendenciaDao.buscar(id, userId)

    /**
     * Salva uma pendência nova (id = 0) ou editada, respeitando a capacidade do contexto.
     * @param original como a pendência estava antes (null se for nova).
     */
    suspend fun salvar(pendencia: Pendencia, original: Pendencia?): ResultadoSalvar {
        if (RegrasCapacidade.ocupaNovaVaga(original, pendencia.contexto, pendencia.status)) {
            val limite = capacidadeDao.limite(pendencia.userId, pendencia.contexto) ?: pendencia.contexto.limitePadrao
            val ativas = pendenciaDao.contarAtivas(pendencia.userId, pendencia.contexto, ignorarId = pendencia.id)
            if (!RegrasCapacidade.cabe(ativas, limite)) {
                return ResultadoSalvar.CapacidadeEsgotada(pendencia.contexto, ativas, limite)
            }
        }

        val ajustada = pendencia.copy(concluidaEm = momentoDaConclusao(pendencia, original))
        if (ajustada.id == 0L) pendenciaDao.inserir(ajustada) else pendenciaDao.atualizar(ajustada)
        return ResultadoSalvar.Salvo
    }

    /** Troca só o status (atalho usado nas listas). */
    suspend fun alterarStatus(pendencia: Pendencia, novo: Status): ResultadoSalvar =
        salvar(pendencia.copy(status = novo), original = pendencia)

    suspend fun excluir(pendencia: Pendencia) = pendenciaDao.excluir(pendencia)

    suspend fun salvarLimites(userId: String, limites: Map<Contexto, Int>) {
        capacidadeDao.salvar(limites.map { (contexto, limite) -> Capacidade(userId, contexto, limite) })
    }

    /** Guarda quando a pendência foi concluída (conta para o "concluídas na semana"). */
    private fun momentoDaConclusao(pendencia: Pendencia, original: Pendencia?): Long? = when {
        pendencia.status != Status.CONCLUIDA -> null
        original?.status == Status.CONCLUIDA -> original.concluidaEm ?: System.currentTimeMillis()
        else -> System.currentTimeMillis()
    }
}
