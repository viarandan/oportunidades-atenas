package cl.duoc.oportunidades_atenas.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.oportunidades_atenas.data.AppDatabase
import cl.duoc.oportunidades_atenas.data.UsuarioRepository
import cl.duoc.oportunidades_atenas.ui.login.LoginScreen
import cl.duoc.oportunidades_atenas.ui.login.LoginViewModel
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// PRUEBA DE INTERFAZ (Compose): abre la pantalla de login en el emulador
// y "toca" los botones como lo haría una persona.
// El ViewModel recibe una base Room en memoria, así no se usan los datos reales de la app.
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: AppDatabase
    private var ingreso = false

    @Before
    fun abrirPantalla() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val viewModel = LoginViewModel(UsuarioRepository(db.usuarioDao(), db.organizacionDao()))

        composeRule.setContent {
            LoginScreen(onIngreso = { ingreso = true }, viewModel = viewModel)
        }
    }

    @After
    fun cerrarBase() {
        db.close()
    }

    @Test
    fun muestra_el_formulario_de_login() {
        composeRule.onNodeWithText("Iniciar sesión").assertIsDisplayed()
        composeRule.onNodeWithText("Correo").assertIsDisplayed()
        composeRule.onNodeWithText("Contraseña").assertIsDisplayed()
        composeRule.onNodeWithText("Ingresar").assertIsDisplayed()
    }

    @Test
    fun formulario_vacio_muestra_errores() {
        composeRule.onNodeWithText("Ingresar").performClick()

        composeRule.onNodeWithText("Ingrese un correo válido (ej: nombre@atenas.cl)").assertIsDisplayed()
        composeRule.onNodeWithText("Debe contener al menos 8 caracteres").assertIsDisplayed()
    }

    @Test
    fun boton_de_cuenta_de_prueba_rellena_el_correo() {
        composeRule.onNodeWithText("Ejecutivo: Diego Soto").performClick()

        composeRule.onNodeWithText("diego.soto@atenas.cl").assertIsDisplayed()
    }

    @Test
    fun login_correcto_entra_a_la_app() {
        composeRule.onNodeWithText("Ejecutivo: Diego Soto").performClick()
        composeRule.onNodeWithText("Ingresar").performClick()

        // Room trabaja en segundo plano: se espera hasta 5 segundos a que se llame onIngreso
        composeRule.waitUntil(timeoutMillis = 5_000) { ingreso }
        assertTrue(ingreso)
    }

    @Test
    fun password_incorrecta_muestra_mensaje() {
        composeRule.onNodeWithText("Ejecutivo: Diego Soto").performClick()
        composeRule.onNodeWithText("Contraseña").performTextClearance()
        composeRule.onNodeWithText("Contraseña").performTextInput("00000000")
        composeRule.onNodeWithText("Ingresar").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Correo o contraseña incorrectos").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Correo o contraseña incorrectos").assertIsDisplayed()
    }
}
