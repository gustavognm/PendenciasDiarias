package br.edu.iftm.pendenciasdiarias.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia
import kotlinx.coroutines.flow.Flow

@Dao
interface PendenciaDao {

    @Insert
    suspend fun inserir(pendencia: Pendencia): Long

    @Update
    suspend fun atualizar(pendencia: Pendencia)

    @Delete
    suspend fun excluir(pendencia: Pendencia)

    /**
     * Devolve um Flow: sempre que a tabela mudar, o Room emite a lista nova
     * automaticamente. É isso que deixa o painel "em tempo real".
     */
    @Query("SELECT * FROM pendencias WHERE userId = :userId ORDER BY prazo ASC")
    fun pendenciasDoUsuario(userId: String): Flow<List<Pendencia>>

    @Query("SELECT * FROM pendencias WHERE id = :id AND userId = :userId")
    suspend fun buscar(id: Long, userId: String): Pendencia?

    /** Quantas pendências ativas (não concluídas) o contexto tem, sem contar a de id [ignorarId]. */
    @Query(
        """
        SELECT COUNT(*) FROM pendencias
        WHERE userId = :userId AND contexto = :contexto AND status != 'CONCLUIDA' AND id != :ignorarId
        """
    )
    suspend fun contarAtivas(userId: String, contexto: Contexto, ignorarId: Long): Int
}
