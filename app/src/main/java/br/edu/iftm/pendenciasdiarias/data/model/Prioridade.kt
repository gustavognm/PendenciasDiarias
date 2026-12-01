package br.edu.iftm.pendenciasdiarias.data.model

/** Nível de prioridade. O [peso] serve para ordenar (Alta aparece primeiro). */
enum class Prioridade(val rotulo: String, val peso: Int) {
    ALTA("Alta", 0),
    MEDIA("Média", 1),
    BAIXA("Baixa", 2),
}
