package cl.duoc.oportunidades_atenas.viewmodel

import cl.duoc.oportunidades_atenas.MainDispatcherRule
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.ui.detalle.DetalleViewModel
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetalleViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val escenario = Escenario()

    @After
    fun limpiar() {
        Sesion.cerrar()
    }

    private fun detalle(usuario: Int, oportunidad: Int): DetalleViewModel {
        escenario.entrarComo(usuario, oportunidad)
        val viewModel = DetalleViewModel(escenario.oportunidadRepository)
        viewModel.cargar()
        return viewModel
    }

    @Test
    fun carga_la_oportunidad_y_su_historial() {
        val viewModel = detalle(Escenario.DIEGO, Escenario.FERIA)

        val estado = viewModel.uiState.value
        assertEquals("Feria de beneficios vecinales", estado.oportunidad?.oportunidad?.nombre)
        assertEquals("Municipalidad de Los Aromos", estado.oportunidad?.organizacion)
        assertEquals(2, estado.seguimientos.size)
        assertFalse(estado.sinAcceso)
    }

    @Test
    fun ejecutivo_no_ve_oportunidades_de_otro() {
        val viewModel = detalle(Escenario.DIEGO, Escenario.EXPO)
        assertTrue(viewModel.uiState.value.sinAcceso)
    }

    @Test
    fun servidor_apagado_muestra_error() {
        escenario.apagarServidor()
        val viewModel = detalle(Escenario.DIEGO, Escenario.FERIA)
        assertEquals(ERROR_CONEXION, viewModel.uiState.value.error)
    }

    @Test
    fun solo_el_supervisor_puede_descartar() {
        val ejecutivo = detalle(Escenario.DIEGO, Escenario.FERIA)
        assertFalse(EstadoOportunidad.DESCARTADA in ejecutivo.estadosPermitidos())

        val supervisor = detalle(Escenario.CAMILA, Escenario.FERIA)
        assertTrue(EstadoOportunidad.DESCARTADA in supervisor.estadosPermitidos())
    }

    @Test
    fun estados_finales_no_se_eligen_a_mano() {
        val supervisor = detalle(Escenario.CAMILA, Escenario.ANIVERSARIO)
        assertFalse(EstadoOportunidad.REALIZADA in supervisor.estadosPermitidos())
    }

    @Test
    fun confirmada_puede_registrar_resultado() {
        val viewModel = detalle(Escenario.VALENTINA, Escenario.ANIVERSARIO)
        assertTrue(viewModel.puedeRegistrarResultado())
        assertFalse(viewModel.cerrada())

        val otra = detalle(Escenario.DIEGO, Escenario.FERIA)
        assertFalse(otra.puedeRegistrarResultado())
    }

    @Test
    fun descartada_queda_cerrada() {
        escenario.oportunidadApi.oportunidades[0] =
            escenario.oportunidadApi.oportunidades[0].copy(estado = EstadoOportunidad.DESCARTADA)
        val viewModel = detalle(Escenario.DIEGO, Escenario.FERIA)
        assertTrue(viewModel.cerrada())
    }

    @Test
    fun sin_datos_no_esta_cerrada_ni_registra_resultado() {
        escenario.entrarComo(Escenario.DIEGO, Escenario.FERIA)
        val viewModel = DetalleViewModel(escenario.oportunidadRepository)   // sin cargar()
        assertFalse(viewModel.cerrada())
        assertFalse(viewModel.puedeRegistrarResultado())
    }

    @Test
    fun seguimiento_atrasado() {
        val viewModel = detalle(Escenario.DIEGO, Escenario.FERIA)
        assertTrue(viewModel.seguimientoAtrasado("01/01/2021"))
        assertFalse(viewModel.seguimientoAtrasado("01/01/2099"))
        assertFalse(viewModel.seguimientoAtrasado(""))
    }

    @Test
    fun cambiar_estado_recarga_y_queda_en_el_historial() {
        val viewModel = detalle(Escenario.DIEGO, Escenario.JORNADA)

        viewModel.cambiarEstado(EstadoOportunidad.CONTACTO_REALIZADO)

        val estado = viewModel.uiState.value
        assertEquals(EstadoOportunidad.CONTACTO_REALIZADO, estado.oportunidad?.oportunidad?.estado)
        assertEquals(1, estado.seguimientos.size)
        assertEquals("Estado actualizado: ${EstadoOportunidad.CONTACTO_REALIZADO}", estado.mensaje)
        assertFalse(estado.mensajeEsError)
    }

    @Test
    fun mismo_estado_no_hace_nada() {
        val viewModel = detalle(Escenario.DIEGO, Escenario.JORNADA)

        viewModel.cambiarEstado(EstadoOportunidad.CONTACTO_PENDIENTE)

        assertEquals("", viewModel.uiState.value.mensaje)
    }

    @Test
    fun cambiar_estado_rechazado_muestra_error() {
        val viewModel = detalle(Escenario.DIEGO, Escenario.JORNADA)
        escenario.oportunidadApi.rechazar = true

        viewModel.cambiarEstado(EstadoOportunidad.CONTACTO_REALIZADO)

        assertEquals("No se pudo cambiar el estado.", viewModel.uiState.value.mensaje)
        assertTrue(viewModel.uiState.value.mensajeEsError)
    }

    @Test
    fun cambiar_estado_sin_datos_no_hace_nada() {
        escenario.entrarComo(Escenario.DIEGO, Escenario.FERIA)
        val viewModel = DetalleViewModel(escenario.oportunidadRepository)   // sin cargar()

        viewModel.cambiarEstado(EstadoOportunidad.CONTACTO_REALIZADO)

        assertEquals("", viewModel.uiState.value.mensaje)
    }

    // ---------- Eliminar ----------

    @Test
    fun ejecutivo_no_puede_eliminar() {
        val viewModel = detalle(Escenario.DIEGO, Escenario.FERIA)
        var eliminada = false

        viewModel.eliminar { eliminada = true }

        assertFalse(viewModel.puedeEliminar())
        assertFalse(eliminada)
        assertEquals(4, escenario.oportunidadApi.oportunidades.size)
    }

    @Test
    fun supervisor_elimina_con_confirmacion() {
        val viewModel = detalle(Escenario.CAMILA, Escenario.FERIA)
        var eliminada = false

        viewModel.pedirEliminar()
        assertTrue(viewModel.uiState.value.confirmarEliminar)

        viewModel.eliminar { eliminada = true }

        assertTrue(eliminada)
        assertFalse(viewModel.uiState.value.confirmarEliminar)
        assertEquals(3, escenario.oportunidadApi.oportunidades.size)
    }

    @Test
    fun cancelar_eliminar() {
        val viewModel = detalle(Escenario.CAMILA, Escenario.FERIA)

        viewModel.pedirEliminar()
        viewModel.cancelarEliminar()

        assertFalse(viewModel.uiState.value.confirmarEliminar)
    }

    @Test
    fun eliminar_con_servidor_apagado() {
        val viewModel = detalle(Escenario.CAMILA, Escenario.FERIA)
        escenario.apagarServidor()
        var eliminada = false

        viewModel.eliminar { eliminada = true }

        assertFalse(eliminada)
        assertEquals("No se pudo eliminar la oportunidad.", viewModel.uiState.value.mensaje)
    }
}
