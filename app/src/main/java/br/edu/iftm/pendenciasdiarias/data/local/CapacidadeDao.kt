package br.edu.iftm.pendenciasdiarias.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import br.edu.iftm.pendenciasdiarias.data.model.Capacidade
import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import kotlinx.coroutines.flow.Flow

@Dao
interface CapacidadeDao {

    /** Insere ou atualiza (se o contexto já tiver capacidade salva). */
    @Upsert
    suspend fun salvar(capacidades: List<Capacidade>)

    @Query("SELECT * FROM capacidades WHERE userId = :userId")
    fun capacidadesDoUsuario(userId: String): Flow<List<Capacidade>>

    @Query("SELECT limite FROM capacidades WHERE userId = :userId AND contexto = :contexto")
    suspend fun limite(userId: String, contexto: Contexto): Int?
}
