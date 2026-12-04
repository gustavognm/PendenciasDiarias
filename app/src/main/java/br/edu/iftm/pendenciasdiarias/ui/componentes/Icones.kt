package br.edu.iftm.pendenciasdiarias.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.edu.iftm.pendenciasdiarias.R
import br.edu.iftm.pendenciasdiarias.data.model.Contexto

/** Desenha um ícone vetorial (SVG convertido) com a cor e o tamanho pedidos. */
@Composable
fun Icone(
    @DrawableRes id: Int,
    descricao: String?,
    modifier: Modifier = Modifier,
    tamanho: Dp = 24.dp,
    cor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Icon(
        painter = painterResource(id),
        contentDescription = descricao,
        tint = cor,
        modifier = modifier.size(tamanho),
    )
}

/** Ícone do contexto dentro de um círculo colorido. */
@Composable
fun IconeContexto(contexto: Contexto, modifier: Modifier = Modifier, tamanho: Dp = 40.dp) {
    Box(
        modifier = modifier
            .size(tamanho)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icone(
            id = contexto.icone,
            descricao = contexto.rotulo,
            tamanho = tamanho * 0.55f,
            cor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

/** Botão de ícone com descrição para acessibilidade (barra superior). */
@Composable
fun BotaoIcone(@DrawableRes id: Int, descricao: String, cor: Color = MaterialTheme.colorScheme.onSurface, aoClicar: () -> Unit) {
    IconButton(onClick = aoClicar) {
        Icone(id, descricao = descricao, cor = cor)
    }
}

/** Botão de voltar da barra superior. */
@Composable
fun BotaoVoltar(aoVoltar: () -> Unit) = BotaoIcone(R.drawable.ic_voltar, "Voltar", aoClicar = aoVoltar)
