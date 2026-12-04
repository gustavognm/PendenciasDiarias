package br.edu.iftm.pendenciasdiarias

import android.app.Application
import br.edu.iftm.pendenciasdiarias.data.local.AppDatabase
import br.edu.iftm.pendenciasdiarias.data.repository.AuthRepository
import br.edu.iftm.pendenciasdiarias.data.repository.PendenciasRepository

/**
 * Classe que vive enquanto o app estiver aberto. Cria UMA vez o banco e os
 * repositórios, e os ViewModels os pegam daqui (injeção de dependência manual).
 */
class PendenciasApp : Application() {

    val authRepository by lazy { AuthRepository() }

    val pendenciasRepository by lazy {
        val banco = AppDatabase.criar(this)
        PendenciasRepository(banco.pendenciaDao(), banco.capacidadeDao())
    }
}
