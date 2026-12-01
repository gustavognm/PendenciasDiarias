package br.edu.iftm.pendenciasdiarias.data.model

import androidx.annotation.DrawableRes
import br.edu.iftm.pendenciasdiarias.R

/**
 * Contextos (categorias) em que as pendências são organizadas.
 *
 * Cada contexto tem uma capacidade padrão (limite WIP), usada enquanto o
 * usuário não definir a sua: 3 em Estudos/Trabalho, 4 em Casa/Pessoal e 2 em Urgências.
 *
 * O ícone é um SVG convertido para Vector Drawable (res/drawable, originais em docs/icones).
 */
enum class Contexto(
    val rotulo: String,
    @param:DrawableRes val icone: Int,
    val limitePadrao: Int,
    val exemploTitulo: String,
) {
    ESTUDOS_TRABALHO("Estudos/Trabalho", R.drawable.ic_trabalho, 3, "Ex.: Entregar relatório de estágio"),
    CASA_PESSOAL("Casa/Pessoal", R.drawable.ic_casa, 4, "Ex.: Trocar o filtro da torneira"),
    URGENCIAS("Urgências", R.drawable.ic_urgencia, 2, "Ex.: Pagar boleto que vence hoje"),
}
