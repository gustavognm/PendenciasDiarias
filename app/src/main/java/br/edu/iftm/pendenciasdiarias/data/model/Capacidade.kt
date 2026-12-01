package br.edu.iftm.pendenciasdiarias.data.model

import androidx.room.Entity

/**
 * Capacidade (limite WIP) de UM contexto para UM usuário: quantas pendências
 * podem ficar ativas ao mesmo tempo. A chave é o par (userId, contexto).
 */
@Entity(tableName = "capacidades", primaryKeys = ["userId", "contexto"])
data class Capacidade(
    val userId: String,
    val contexto: Contexto,
    val limite: Int,
)
