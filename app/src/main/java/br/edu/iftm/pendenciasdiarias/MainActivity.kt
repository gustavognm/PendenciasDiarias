package br.edu.iftm.pendenciasdiarias

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.edu.iftm.pendenciasdiarias.ui.navegacao.AppNavHost
import br.edu.iftm.pendenciasdiarias.ui.theme.PendenciasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PendenciasTheme {
                AppNavHost()
            }
        }
    }
}
