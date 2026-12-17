package cl.duoc.oportunidades_atenas.viewmodel

import cl.duoc.oportunidades_atenas.MainDispatcherRule
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.ui.seguimiento.SeguimientoViewModel
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import cl.duoc.oportunidades_atenas.util.fechaDeHoy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SeguimientoViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val escenario = Escenario()

    @After
    fun limpiar() {
        Sesion.cerrar()
    }

    private fun formulario(usuario: Int = Escenario.VALENTINA, oportunidad: Int = Escenario.EXPO): SeguimientoViewModel {
        escenario.entrarComo(usuario, oportunidad)
        return SeguimientoViewModel(escenario.oportunidadRepository)
    }

    private fun llenarValido(viewModel: SeguimientoViewModel) {
        viewModel.cambiarTipo("Llamada")
        viewModel.cambiarFecha(fechaDeHoy())
        viewModel.cambiarResultado("Se agendó una reunión")
        viewModel.cambiarProximaAccion("Reunión")
        viewModel.cambiarFechaProxima("01/01/2099")
    }

    @Test
    fun carga_el_nombre_de_la_oportunidad() {
        val viewModel = formulario()
        assertEquals("Expo Pyme primavera", viewModel.uiState.value.nombreOportunidad)
        assertEquals(fechaDeHoy(), viewModel.uiState.value.fecha)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun ejecutivo_de_otra_oportunidad_no_tiene_acceso() {
        val viewModel = formulario(usuario = Escenario.DIEGO)
        assertTrue(viewModel.uiState.value.sinAcceso)
    }

    @Test
    fun supervisor_tiene_acceso() {
        val viewModel = formulario(usuario = Escenario.CAMILA)
        assertFalse(viewModel.uiState.value.sinAcceso)
    }

    @Test
    fun servidor_apagado_al_abrir() {
        escenario.apagarServidor()
        val viewModel = formulario()
        assertEquals(ERROR_CONEXION, viewModel.uiState.value.mensaje)
    }

    @Test
    fun campos_vacios_marcan_error() {
        val viewModel = formulario()
        viewModel.cambiarFecha("")

        viewModel.guardar()

        val estado = viewModel.uiState.value
        assertTrue(estado.errorTipo)
        assertTrue(estado.errorResultado)
        assertEquals("Use el formato dd/mm/aaaa", estado.errorFecha)
        assertEquals("Revisa los campos marcados en rojo", estado.mensaje)
    }

    @Test
    fun la_accion_no_puede_ser_futura() {
        val viewModel = formulario()
        llenarValido(viewModel)
        viewModel.cambiarFecha("01/01/2099")

        viewModel.guardar()

        assertEquals("La acción no puede tener fecha futura", viewModel.uiState.value.errorFecha)
    }

    @Test
    fun proxima_accion_necesita_fecha_valida_y_no_pasada() {
        val viewModel = formulario()
        llenarValido(viewModel)

        viewModel.cambiarFechaProxima("")
        viewModel.guardar()
        assertEquals("Indique la fecha de la próxima acción (dd/mm/aaaa)", viewModel.uiState.value.errorFechaProxima)

        viewModel.cambiarFechaProxima("01/01/2021")
        viewModel.guardar()
        assertEquals("La fecha no puede estar en el pasado", viewModel.uiState.value.errorFechaProxima)
    }

    @Test
    fun guardar_valido_registra_en_el_historial() {
        val viewModel = formulario()
        llenarValido(viewModel)

        viewModel.guardar()

        assertTrue(viewModel.uiState.value.guardado)
        val guardado = escenario.seguimientoApi.seguimientos.last()
        assertEquals(Escenario.EXPO, guardado.oportunidadId)
        assertEquals(Escenario.VALENTINA, guardado.usuarioId)
    }

    @Test
    fun sin_proxima_accion_tambien_se_guarda() {
        val viewModel = formulario()
        llenarValido(viewModel)
        viewModel.cambiarProximaAccion("")
        viewModel.cambiarFechaProxima("")

        viewModel.guardar()

        assertTrue(viewModel.uiState.value.guardado)
    }

    @Test
    fun servidor_rechaza_la_accion() {
        val viewModel = formulario()
        llenarValido(viewModel)
        escenario.seguimientoApi.rechazar = true

        viewModel.guardar()

        assertFalse(viewModel.uiState.value.guardado)
        assertEquals("No se pudo registrar la acción. Intenta nuevamente.", viewModel.uiState.value.mensaje)
    }
}
