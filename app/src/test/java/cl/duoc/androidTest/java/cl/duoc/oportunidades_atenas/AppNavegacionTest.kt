package cl.duoc.oportunidades_atenas

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.oportunidades_atenas.data.Sesion
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// La app completa: se abre MainActivity y se navega como lo haría una persona.
// No necesita el microservicio encendido: si el servidor está apagado, Inicio muestra el aviso con "Reintentar".
@RunWith(AndroidJUnit4::class)
class AppNavegacionTest {

    @get:Rule
    val regla = createAndroidComposeRule<MainActivity>()

    @Before
    fun cerrarSesionPrevia() {
        Sesion.cerrar()
    }

    @After
    fun limpiar() {
        Sesion.cerrar()
    }

    @Test
    fun la_app_abre_en_el_login() {
        regla.onNodeWithText("Agencia Atenas").assertIsDisplayed()
        regla.onNodeWithText("Iniciar sesión").assertIsDisplayed()
    }

    @Test
    fun el_login_correcto_lleva_a_la_pantalla_de_inicio() {
        regla.desplazarHasta("Ejecutivo: Diego Soto")
        regla.onNodeWithText("Ejecutivo: Diego Soto").performClick()
        regla.desplazarHasta("Ingresar")
        regla.onNodeWithText("Ingresar").performClick()

        regla.waitUntil(timeoutMillis = 10_000) {
            regla.onAllNodesWithText("Hola, Diego Soto").fetchSemanticsNodes().isNotEmpty()
        }

        regla.onNodeWithText("Hola, Diego Soto").assertIsDisplayed()
        regla.onNodeWithText("Ejecutivo comercial").assertIsDisplayed()
    }
}
