package br.edu.iftm.pendenciasdiarias.ui.navegacao

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.edu.iftm.pendenciasdiarias.PendenciasApp
import br.edu.iftm.pendenciasdiarias.data.model.Contexto
import br.edu.iftm.pendenciasdiarias.ui.auth.AuthViewModel
import br.edu.iftm.pendenciasdiarias.ui.auth.CadastroScreen
import br.edu.iftm.pendenciasdiarias.ui.auth.LoginScreen
import br.edu.iftm.pendenciasdiarias.ui.capacidades.CapacidadesScreen
import br.edu.iftm.pendenciasdiarias.ui.capacidades.CapacidadesViewModel
import br.edu.iftm.pendenciasdiarias.ui.lista.ListaScreen
import br.edu.iftm.pendenciasdiarias.ui.lista.ListaViewModel
import br.edu.iftm.pendenciasdiarias.ui.painel.PainelScreen
import br.edu.iftm.pendenciasdiarias.ui.painel.PainelViewModel
import br.edu.iftm.pendenciasdiarias.ui.pendencia.PendenciaScreen
import br.edu.iftm.pendenciasdiarias.ui.pendencia.PendenciaViewModel

/** Nomes das telas (rotas) do app. */
object Rotas {
    const val LOGIN = "login"
    const val CADASTRO = "cadastro"
    const val PAINEL = "painel"
    const val PENDENCIA = "pendencia/{id}?contexto={contexto}"
    const val CAPACIDADES = "capacidades"
    const val LISTA = "lista"

    /** id 0 = nova pendência; contexto opcional já vem marcado no formulário. */
    fun pendencia(id: Long = 0, contexto: Contexto? = null): String =
        "pendencia/$id" + (contexto?.let { "?contexto=${it.name}" } ?: "")
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val app = LocalContext.current.applicationContext as PendenciasApp
    val auth = app.authRepository

    // Se já existe usuário logado, abre direto no painel.
    val inicio = if (auth.uidAtual != null) Rotas.PAINEL else Rotas.LOGIN

    fun abrirPainel() = navController.navigate(Rotas.PAINEL) {
        popUpTo(navController.graph.id) { inclusive = true } // remove login/cadastro da pilha
    }

    NavHost(navController = navController, startDestination = inicio) {

        composable(Rotas.LOGIN) {
            LoginScreen(
                viewModel = viewModel { AuthViewModel(auth) },
                aoAutenticar = ::abrirPainel,
                irParaCadastro = { navController.navigate(Rotas.CADASTRO) },
            )
        }

        composable(Rotas.CADASTRO) {
            CadastroScreen(
                viewModel = viewModel { AuthViewModel(auth) },
                aoAutenticar = ::abrirPainel,
                voltarParaLogin = { navController.voltar() },
            )
        }

        composable(Rotas.PAINEL) {
            val uid = auth.uidAtual ?: return@composable
            PainelScreen(
                viewModel = viewModel { PainelViewModel(app.pendenciasRepository, uid) },
                emailUsuario = auth.emailAtual,
                irParaNovaPendencia = { contexto -> navController.navigate(Rotas.pendencia(contexto = contexto)) },
                irParaEdicao = { id -> navController.navigate(Rotas.pendencia(id)) },
                irParaCapacidades = { navController.navigate(Rotas.CAPACIDADES) },
                irParaLista = { navController.navigate(Rotas.LISTA) },
                aoSair = {
                    auth.sair()
                    navController.navigate(Rotas.LOGIN) { popUpTo(navController.graph.id) { inclusive = true } }
                },
            )
        }

        composable(
            Rotas.PENDENCIA,
            arguments = listOf(
                navArgument("id") { type = NavType.LongType },
                navArgument("contexto") { type = NavType.StringType; nullable = true; defaultValue = null },
            ),
        ) { entrada ->
            val uid = auth.uidAtual ?: return@composable
            val id = entrada.arguments?.getLong("id") ?: 0L
            val contexto = entrada.arguments?.getString("contexto")?.let { nome -> Contexto.entries.find { it.name == nome } }
            PendenciaScreen(
                viewModel = viewModel { PendenciaViewModel(app.pendenciasRepository, uid, id, contexto) },
                aoVoltar = { navController.voltar() },
            )
        }

        composable(Rotas.LISTA) {
            val uid = auth.uidAtual ?: return@composable
            ListaScreen(
                viewModel = viewModel { ListaViewModel(app.pendenciasRepository, uid) },
                irParaEdicao = { id -> navController.navigate(Rotas.pendencia(id)) },
                aoVoltar = { navController.voltar() },
            )
        }

        composable(Rotas.CAPACIDADES) {
            val uid = auth.uidAtual ?: return@composable
            CapacidadesScreen(
                viewModel = viewModel { CapacidadesViewModel(app.pendenciasRepository, uid) },
                aoVoltar = { navController.voltar() },
            )
        }
    }
}

/** Volta uma tela, ignorando cliques repetidos durante a animação de saída. */
private fun NavHostController.voltar() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) popBackStack()
}
