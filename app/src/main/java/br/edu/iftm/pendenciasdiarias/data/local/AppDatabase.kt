package br.edu.iftm.pendenciasdiarias.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import br.edu.iftm.pendenciasdiarias.data.model.Capacidade
import br.edu.iftm.pendenciasdiarias.data.model.Pendencia

@Database(entities = [Pendencia::class, Capacidade::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pendenciaDao(): PendenciaDao
    abstract fun capacidadeDao(): CapacidadeDao

    companion object {
        fun criar(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "pendencias.db").build()
    }
}
