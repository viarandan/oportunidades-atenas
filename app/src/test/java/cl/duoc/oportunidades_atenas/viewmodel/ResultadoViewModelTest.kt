package cl.duoc.oportunidades_atenas.viewmodel

import cl.duoc.oportunidades_atenas.MainDispatcherRule
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.ui.resultado.ResultadoViewModel
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Resultado de la activación (Aniversario Plaza Oriente: confirmada, de Valentina)
class ResultadoViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val escenario = Escenario()

    @After
    fun limpiar() {
        Sesion.cerrar()
    }

    private fun formulario(usuario: Int = Escenario.VALENTINA, oportunidad: Int = Escenario.ANIVERSARIO): ResultadoViewModel {
        escenario.entrarComo(usuario, oportunidad)
        return ResultadoViewModel(escenario.oportunidadRepository)
    }

    private fun llenarValido(viewModel: ResultadoViewModel) {
        viewModel.cambiarEstadoFinal(EstadoOportunidad.REALIZADA)
        viewModel.cambiarFecha("07/11/2026")
        viewModel.cambiarAsistentes("7000")
        viewModel.cambiarContactos("300")
        viewModel.cambiarInteresados("120")
        viewModel.cambiarInscripciones("45")
        viewModel.cambiarEvaluacion("Excelente")
        viewModel.cambiarAprendizajes("  Llevar más folletos  ")
    }

    @Test
    fun nuevo_resultado_sugiere_fecha_y_publico() {
        val viewModel = formulario()

        val estado = viewModel.uiState.value
        assertEquals("Aniversario Plaza Oriente", estado.nombreOportunidad)
        assertEquals("07/11/2026", estado.fechaRealizacion)
        assertEquals("8000", estado.asistentes)
        assertFalse(estado.cargando)
        assertFalse(estado.sinAcceso)
    }

    @Test
    fun otro_ejecutivo_no_tiene_acceso() {
        assertTrue(formulario(usuario = Escenario.DIEGO).uiState.value.sinAcceso)
    }

    @Test
    fun supervisor_tiene_acceso() {
        assertFalse(formulario(usuario = Escenario.CAMILA).uiState.value.sinAcceso)
    }

    @Test
    fun oportunidad_no_confirmada_no_tiene_resultado() {
        assertTrue(formulario(usuario = Escenario.DIEGO, oportunidad = Escenario.FERIA).uiState.value.sinAcceso)
    }

    @Test
    fun servidor_apagado_al_abrir() {
        escenario.apagarServidor()
        assertEquals(ERROR_CONEXION, formulario().uiState.value.mensaje)
    }

    @Test
    fun formulario_vacio_marca_errores() {
        val viewModel = formulario()
        viewModel.cambiarFecha("")
        viewModel.cambiarAsistentes("")

        viewModel.guardar()

        val estado = viewModel.uiState.value
        assertTrue(estado.errorEstadoFinal && estado.errorEvaluacion && estado.errorAsistentes)
        assertEquals("Use el formato dd/mm/aaaa", estado.errorFecha)
        assertEquals("Ingrese un número entre 0 y 1.000.000", estado.errorContactos)
        assertEquals("Revisa los campos marcados en rojo", estado.mensaje)
    }

    @Test
    fun fecha_futura_y_cantidades_mayores_que_los_asistentes() {
        val viewModel = formulario()
        llenarValido(viewModel)
        viewModel.cambiarFecha("01/01/2099")
        viewModel.cambiarAsistentes("100")
        viewModel.cambiarInscripciones("101")

        viewModel.guardar()

        val estado = viewModel.uiState.value
        assertEquals("La fecha no puede ser futura", estado.errorFecha)
        assertEquals("No puede superar a los asistentes", estado.errorContactos)
        assertEquals("No puede superar a los asistentes", estado.errorInscripciones)
        assertEquals("No puede superar a los asistentes", estado.errorInteresados)
    }

    @Test
    fun escribir_quita_los_errores() {
        val viewModel = formulario()
        viewModel.guardar()
        llenarValido(viewModel)

        val estado = viewModel.uiState.value
        assertFalse(estado.errorEstadoFinal || estado.errorEvaluacion || estado.errorAsistentes)
        assertEquals("", estado.errorFecha + estado.errorContactos + estado.errorInteresados + estado.errorInscripciones)
    }

    @Test
    fun guardar_registra_el_resultado_y_cierra() {
        val viewModel = formulario()
        llenarValido(viewModel)

        viewModel.guardar()

        assertTrue(viewModel.uiState.value.guardado)
        val op = escenario.oportunidadApi.oportunidades.first { it.id == Escenario.ANIVERSARIO }
        assertEquals(EstadoOportunidad.REALIZADA, op.estado)
        assertEquals(300, op.contactosGenerados)
        assertEquals("Llevar más folletos", op.aprendizajes)
    }

    @Test
    fun corregir_carga_el_resultado_anterior() {
        val i = escenario.oportunidadApi.oportunidades.indexOfFirst { it.id == Escenario.ANIVERSARIO }
        escenario.oportunidadApi.oportunidades[i] = escenario.oportunidadApi.oportunidades[i].copy(
            estado = EstadoOportunidad.CANCELADA, fechaRealizacion = "07/11/2026", asistentes = 0,
            evaluacion = "Deficiente", aprendizajes = "Se suspendió por lluvia"
        )

        val estado = formulario().uiState.value

        assertEquals(EstadoOportunidad.CANCELADA, estado.estadoFinal)
        assertEquals("0", estado.asistentes)
        assertEquals("Deficiente", estado.evaluacion)
        assertEquals("Se suspendió por lluvia", estado.aprendizajes)
    }

    @Test
    fun servidor_rechaza_el_resultado() {
        val viewModel = formulario()
        llenarValido(viewModel)
        escenario.oportunidadApi.rechazar = true

        viewModel.guardar()

        assertFalse(viewModel.uiState.value.guardado)
        assertEquals("No se pudo registrar el resultado. Intenta nuevamente.", viewModel.uiState.value.mensaje)
    }
}
