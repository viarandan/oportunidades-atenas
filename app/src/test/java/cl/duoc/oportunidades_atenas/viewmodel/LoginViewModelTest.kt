package cl.duoc.oportunidades_atenas.viewmodel

import cl.duoc.oportunidades_atenas.MainDispatcherRule
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.ui.login.LoginViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val escenario = Escenario()
    private val viewModel = LoginViewModel(escenario.usuarioRepository)

    @After
    fun limpiar() {
        Sesion.cerrar()
    }

    @Test
    fun campos_invalidos_marcan_error_y_no_entra() {
        var entro = false
        viewModel.cambiarCorreo("correo-malo")
        viewModel.cambiarPassword("123")

        viewModel.ingresar { entro = true }

        assertTrue(viewModel.uiState.value.errorCorreo)
        assertTrue(viewModel.uiState.value.errorPassword)
        assertFalse(entro)
    }

    @Test
    fun escribir_quita_el_error() {
        viewModel.ingresar { }
        viewModel.cambiarCorreo("a")
        viewModel.cambiarPassword("b")

        assertFalse(viewModel.uiState.value.errorCorreo)
        assertFalse(viewModel.uiState.value.errorPassword)
    }

    @Test
    fun credenciales_correctas_inician_sesion() {
        var entro = false
        viewModel.usarCuentaDePrueba("camila.rojas@atenas.cl")

        viewModel.ingresar { entro = true }

        assertTrue(entro)
        assertTrue(Sesion.esSupervisor())
        assertEquals("", viewModel.uiState.value.correo)     // formulario limpio
    }

    @Test
    fun password_incorrecta_muestra_mensaje() {
        viewModel.cambiarCorreo("diego.soto@atenas.cl")
        viewModel.cambiarPassword("otraclave1")

        viewModel.ingresar { }

        assertEquals("Correo o contraseña incorrectos", viewModel.uiState.value.mensajeError)
        assertNull(Sesion.usuario)
    }

    @Test
    fun usuario_que_no_existe() {
        viewModel.usarCuentaDePrueba("nadie@atenas.cl")
        viewModel.ingresar { }
        assertEquals("Correo o contraseña incorrectos", viewModel.uiState.value.mensajeError)
    }

    @Test
    fun error_de_base_de_datos_no_cierra_la_app() {
        escenario.usuarioDao.fallar = true
        viewModel.usarCuentaDePrueba("diego.soto@atenas.cl")

        viewModel.ingresar { }

        assertEquals("No se pudo iniciar sesión. Intenta nuevamente.", viewModel.uiState.value.mensajeError)
    }
}
