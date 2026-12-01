package br.edu.iftm.pendenciasdiarias.data.model

enum class Status(val rotulo: String) {
    PENDENTE("Pendente"),
    EM_ANDAMENTO("Em andamento"),
    CONCLUIDA("Concluída"),
    ;

    /** Pendente e Em andamento ocupam espaço na capacidade do contexto. */
    val ativa: Boolean get() = this != CONCLUIDA
}
