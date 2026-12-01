package br.edu.iftm.pendenciasdiarias.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Uma pendência registrada pelo usuário (tarefa, compromisso, conserto etc.).
 *
 * As datas são guardadas em milissegundos (System.currentTimeMillis()), o que
 * deixa simples comparar "prazo < agora" e buscar intervalos com BETWEEN.
 */
@Entity(tableName = "pendencias", indices = [Index("userId", "status")])
data class Pendencia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val titulo: String,
    val contexto: Contexto,
    val prioridade: Prioridade,
    /** Prazo limite (deadline): dia e hora. */
    val prazo: Long,
    val status: Status,
    val criadaEm: Long,
    /** Quando foi marcada como concluída; null enquanto estiver ativa. */
    val concluidaEm: Long? = null,
)
