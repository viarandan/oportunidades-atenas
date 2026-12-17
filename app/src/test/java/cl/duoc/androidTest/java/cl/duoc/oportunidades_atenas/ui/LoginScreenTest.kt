package cl.duoc.oportunidades_atenas.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.oportunidades_atenas.BaseDePrueba
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.desplazarHasta
import cl.duoc.oportunidades_atenas.ui.login.LoginScreen
import cl.duoc.oportunidades_atenas.ui.login.LoginViewModel
import cl.duoc.oportunidades_atenas.ui.theme.OportunidadesAtenasTheme
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Pantalla de login + LoginViewModel + Room real, todo junto en el emulador.
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val regla = createComposeRule()

    private lateinit var base: BaseDePrueba
    private val ingreso = AtomicBoolean(false)

    @Before
    fun preparar() {
        Sesion.cerrar()
        base = BaseDePrueba("prueba_login.db")
        val viewModel = LoginViewModel(base.usuarioRepository)
        regla.setContent {
            OportunidadesAtenasTheme {
                LoginScreen(onIngreso = { ingreso.set(true) }, viewModel = viewModel)
            }
        }
    }

    @After
    fun limpiar() {
        Sesion.cerrar()
        base.cerrar()
    }

    @Test
    fun muestra_el_formulario_de_login() {
        regla.onNodeWithText("Agencia Atenas").assertIsDisplayed()
        regla.onNodeWithText("Iniciar sesión").assertIsDisplayed()
        regla.onNodeWithText("Correo").assertIsDisplayed()
        regla.onNodeWithText("Contraseña").assertIsDisplayed()
        regla.desplazarHasta("Ingresar")
        regla.onNodeWithText("Ingresar").assertIsDisplayed()
    }

    @Test
    fun el_boton_de_cuenta_de_prueba_rellena_el_correo() {
        regla.desplazarHasta("Ejecutivo: Diego Soto")
        regla.onNodeWithText("Ejecutivo: Diego Soto").performClick()

        regla.onNodeWithText("diego.soto@atenas.cl").assertIsDisplayed()
    }

    @Test
    fun ingresar_con_los_campos_vacios_marca_los_errores() {
        regla.desplazarHasta("Ingresar")
        regla.onNodeWithText("Ingresar").performClick()

        regla.onNodeWithText("Ingrese un correo válido (ej: nombre@atenas.cl)").assertIsDisplayed()
        regla.onNodeWithText("Debe contener al menos 8 caracteres").assertIsDisplayed()
        regla.onAllNodesWithContentDescription("Error")[0].assertIsDisplayed()
        assertFalse(ingreso.get())
    }

    @Test
    fun contrasena_incorrecta_muestra_el_mensaje_y_no_entra() {
        regla.onNodeWithText("Correo").performTextInput("diego.soto@atenas.cl")
        regla.onNodeWithText("Contraseña").performTextInput("clavemala1")
        regla.desplazarHasta("Ingresar")
        regla.onNodeWithText("Ingresar").performClick()

        regla.waitUntil(timeoutMillis = 5_000) {
            regla.onAllNodesWithText("Correo o contraseña incorrectos").fetchSemanticsNodes().isNotEmpty()
        }

        regla.onNodeWithText("Correo o contraseña incorrectos").assertIsDisplayed()
        assertFalse(ingreso.get())
        assertNull(Sesion.usuario)
    }

    @Test
    fun login_correcto_inicia_la_sesion_y_carga_los_datos_ficticios() {
        regla.desplazarHasta("Supervisora: Camila Rojas")
        regla.onNodeWithText("Supervisora: Camila Rojas").performClick()
        regla.desplazarHasta("Ingresar")
        regla.onNodeWithText("Ingresar").performClick()

        regla.waitUntil(timeoutMillis = 5_000) { ingreso.get() }

        assertTrue(Sesion.esSupervisor())
        assertEquals("camila.rojas@atenas.cl", Sesion.usuario?.correo)
        // la primera vez el login también dejó cargados los usuarios ficticios en Room
        assertEquals(6, runBlocking { base.db.usuarioDao().contar() })
    }
}
