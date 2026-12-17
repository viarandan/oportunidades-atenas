package cl.duoc.oportunidades_atenas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.navigation.Navegacion
import cl.duoc.oportunidades_atenas.ui.theme.OportunidadesAtenasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Prepara Room y los repositorios antes de mostrar las pantallas
        Dependencias.iniciar(applicationContext)
        enableEdgeToEdge()
        setContent {
            OportunidadesAtenasTheme {
                // Igual que en la clase de Navegación: el Main solo llama a Navegacion().
                // Cada pantalla tiene su propio Scaffold.
                Navegacion()
            }
        }
    }
}
