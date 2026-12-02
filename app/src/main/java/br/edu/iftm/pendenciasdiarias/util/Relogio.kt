package br.edu.iftm.pendenciasdiarias.util

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Emite a hora atual de tempos em tempos. Combinado com as pendências, faz as
 * cores mudarem sozinhas (verde -> amarelo -> vermelho) mesmo sem nada mudar no banco.
 */
fun relogio(intervaloMillis: Long = 30_000): Flow<Long> = flow {
    while (true) {
        emit(System.currentTimeMillis())
        delay(intervaloMillis)
    }
}
