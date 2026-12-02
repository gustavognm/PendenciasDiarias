package br.edu.iftm.pendenciasdiarias.util

import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia
import br.edu.iftm.pendenciasdiarias.data.model.Status

/**
 * Regras do limite WIP ("Work In Progress"): cada contexto aceita no máximo
 * N pendências ativas (Pendente ou Em andamento) ao mesmo tempo.
 */
object RegrasCapacidade {

    const val LIMITE_MINIMO = 1
    const val LIMITE_MAXIMO = 10

    /**
     * A alteração vai ocupar uma vaga NOVA no contexto?
     * Sim quando a pendência fica ativa e antes não ocupava vaga ali:
     * é nova, estava concluída ou mudou de contexto.
     */
    fun ocupaNovaVaga(original: Pendencia?, novoContexto: Contexto, novoStatus: Status): Boolean =
        novoStatus.ativa && (original == null || !original.status.ativa || original.contexto != novoContexto)

    /** Ainda cabe mais uma pendência ativa? */
    fun cabe(ativas: Int, limite: Int): Boolean = ativas < limite

    fun mensagemEsgotada(contexto: Contexto, ativas: Int, limite: Int): String =
        "Capacidade de ${contexto.rotulo} esgotada ($ativas de $limite ativas). " +
            "Conclua uma pendência desse contexto ou aumente o limite."
}
