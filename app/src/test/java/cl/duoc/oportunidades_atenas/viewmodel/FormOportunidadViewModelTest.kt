package cl.duoc.oportunidades_atenas.viewmodel

import cl.duoc.oportunidades_atenas.MainDispatcherRule
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.ui.formoportunidad.FormOportunidadViewModel
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FormOportunidadViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val escenario = Escenario()

    @After
    fun limpiar() {
        Sesion.cerrar()
    }

    private fun formulario(usuario: Int, oportunidad: Int = 0): FormOportunidadViewModel {
        escenario.entrarComo(usuario, oportunidad)
        return FormOportunidadViewModel(
            escenario.oportunidadRepository,
            escenario.organizacionRepository,
            escenario.usuarioRepository
        )
    }

    private fun llenarValido(viewModel: FormOportunidadViewModel) {
        viewModel.cambiarNombre("Feria de invierno")
        viewModel.cambiarTipo("Feria institucional")
        viewModel.elegirOrganizacion("Expo Pyme Chile")
        viewModel.cambiarDescripcion("Feria de prueba")
        viewModel.cambiarFecha("15/07/2027")
        viewModel.cambiarHorario("10:00 a 18:00")
        viewModel.cambiarComuna("Santiago")
        viewModel.cambiarRegion("Metropolitana")
        viewModel.cambiarPublico("500")
        viewModel.cambiarPrioridad("Media")
        viewModel.cambiarCondiciones("Stand pequeño")
        viewModel.cambiarObservaciones("Sin observaciones")
    }

    @Test
    fun ejecutivo_carga_organizaciones_pero_no_ejecutivos() {
        val viewModel = formulario(Escenario.DIEGO)

        assertEquals(4, viewModel.uiState.value.organizaciones.size)
        assertTrue(viewModel.uiState.value.ejecutivos.isEmpty())
        assertFalse(viewModel.esEdicion())
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun qr_queda_como_fuente_en_observaciones() {
        Sesion.qrLeido = "https://feria.ficticia.cl"
        escenario.entrarComo(Escenario.DIEGO)
        Sesion.qrLeido = "https://feria.ficticia.cl"
        val viewModel = FormOportunidadViewModel(escenario.oportunidadRepository, escenario.organizacionRepository, escenario.usuarioRepository)

        assertEquals("Fuente (QR): https://feria.ficticia.cl", viewModel.uiState.value.observaciones)
        assertEquals("", Sesion.qrLeido)
    }

    @Test
    fun formulario_vacio_marca_todos_los_errores() {
        val viewModel = formulario(Escenario.DIEGO)

        viewModel.guardar()

        val estado = viewModel.uiState.value
        assertTrue(estado.errorNombre && estado.errorTipo && estado.errorOrganizacion && estado.errorDescripcion)
        assertTrue(estado.errorFecha && estado.errorHorario && estado.errorComuna && estado.errorRegion)
        assertTrue(estado.errorPublico && estado.errorPrioridad)
        assertTrue(estado.mensajeEsError)
    }

    @Test
    fun ejecutivo_crea_oportunidad_a_su_nombre() {
        val viewModel = formulario(Escenario.DIEGO)
        llenarValido(viewModel)
        viewModel.cambiarFoto("content://foto/1")

        viewModel.guardar()

        assertTrue(viewModel.uiState.value.guardada)
        assertEquals("Oportunidad registrada", viewModel.uiState.value.mensaje)
        val creada = escenario.oportunidadApi.oportunidades.last()
        assertEquals("Feria de invierno", creada.nombre)
        assertEquals(Escenario.DIEGO, creada.responsableId)
        assertEquals(4, creada.organizacionId)
        assertEquals("content://foto/1", creada.fotoUri)
        assertEquals("Expo Pyme Chile", viewModel.nombreOrganizacion())
    }

    @Test
    fun contacto_solo_de_la_organizacion_elegida() {
        val viewModel = formulario(Escenario.DIEGO)
        assertTrue(viewModel.contactosDeOrganizacion().isEmpty())   // todavía sin organización

        viewModel.elegirOrganizacion("Municipalidad de Los Aromos")
        assertEquals(listOf("Paula Fernández"), viewModel.contactosDeOrganizacion().map { it.nombre })

        viewModel.elegirContacto("Rodrigo Pérez")          // es de otra organización: se ignora
        assertEquals("", viewModel.nombreContacto())
        viewModel.elegirContacto("Paula Fernández")
        assertEquals("Paula Fernández", viewModel.nombreContacto())

        viewModel.elegirOrganizacion("Municipalidad de Los Aromos")   // la misma: se mantiene
        assertEquals(1, viewModel.uiState.value.contactoId)

        viewModel.elegirOrganizacion("Constructora Andes Sur")        // otra: se quita el contacto
        assertEquals(0, viewModel.uiState.value.contactoId)
    }

    @Test
    fun tocar_el_contacto_otra_vez_lo_quita() {
        val viewModel = formulario(Escenario.DIEGO)
        viewModel.elegirOrganizacion("Municipalidad de Los Aromos")
        viewModel.elegirContacto("Paula Fernández")
        viewModel.elegirContacto("Paula Fernández")
        assertEquals(0, viewModel.uiState.value.contactoId)
    }

    @Test
    fun guarda_contacto_y_costo() {
        val viewModel = formulario(Escenario.DIEGO)
        llenarValido(viewModel)
        viewModel.elegirOrganizacion("Municipalidad de Los Aromos")
        viewModel.elegirContacto("Paula Fernández")
        viewModel.cambiarCosto(" 250000 ")

        viewModel.guardar()

        val creada = escenario.oportunidadApi.oportunidades.last()
        assertEquals(1, creada.contactoId)
        assertEquals(250000, creada.costoReferencial)
    }

    @Test
    fun costo_invalido_marca_error() {
        val viewModel = formulario(Escenario.DIEGO)
        llenarValido(viewModel)
        viewModel.cambiarCosto("ciento cincuenta")

        viewModel.guardar()

        assertTrue(viewModel.uiState.value.errorCosto)
        assertFalse(viewModel.uiState.value.guardada)
    }

    @Test
    fun quitar_foto() {
        val viewModel = formulario(Escenario.DIEGO)
        viewModel.cambiarFoto("content://foto/1")
        viewModel.quitarFoto()
        assertEquals("", viewModel.uiState.value.fotoUri)
    }

    @Test
    fun supervisor_asigna_responsable() {
        val viewModel = formulario(Escenario.CAMILA)
        llenarValido(viewModel)

        assertEquals(4, viewModel.uiState.value.ejecutivos.size)
        viewModel.elegirResponsable("Ignacio Vera")
        viewModel.elegirResponsable("No existe")       // se ignora
        viewModel.elegirOrganizacion("No existe")      // se ignora
        assertEquals("Ignacio Vera", viewModel.nombreResponsable())

        viewModel.guardar()

        assertEquals(5, escenario.oportunidadApi.oportunidades.last().responsableId)
    }

    @Test
    fun supervisor_sin_elegir_responsable_queda_a_su_cargo() {
        val viewModel = formulario(Escenario.CAMILA)
        llenarValido(viewModel)

        viewModel.guardar()

        assertEquals(Escenario.CAMILA, escenario.oportunidadApi.oportunidades.last().responsableId)
    }

    @Test
    fun editar_carga_los_datos_y_guarda_con_put() {
        val viewModel = formulario(Escenario.DIEGO, Escenario.JORNADA)
        assertTrue(viewModel.esEdicion())
        assertEquals("Jornada de bienestar Andes Sur", viewModel.uiState.value.nombre)
        assertEquals("400", viewModel.uiState.value.publico)
        assertEquals(2, viewModel.uiState.value.contactoId)
        assertEquals("80000", viewModel.uiState.value.costo)

        viewModel.cambiarNombre("Jornada editada")
        viewModel.guardar()

        assertEquals("Cambios guardados correctamente", viewModel.uiState.value.mensaje)
        val editada = escenario.oportunidadApi.oportunidades.first { it.id == Escenario.JORNADA }
        assertEquals("Jornada editada", editada.nombre)
        assertEquals(EstadoOportunidad.CONTACTO_PENDIENTE, editada.estado)   // el estado no cambia
        assertEquals(Escenario.DIEGO, editada.responsableId)
    }

    @Test
    fun ejecutivo_no_edita_oportunidades_de_otro() {
        val viewModel = formulario(Escenario.DIEGO, Escenario.EXPO)
        assertTrue(viewModel.uiState.value.sinAcceso)
    }

    @Test
    fun servidor_apagado_al_abrir_para_editar() {
        escenario.apagarServidor()
        val viewModel = formulario(Escenario.DIEGO, Escenario.JORNADA)

        assertEquals(ERROR_CONEXION, viewModel.uiState.value.mensaje)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun servidor_rechaza_al_guardar() {
        val viewModel = formulario(Escenario.DIEGO)
        llenarValido(viewModel)
        escenario.oportunidadApi.rechazar = true

        viewModel.guardar()

        assertFalse(viewModel.uiState.value.guardada)
        assertEquals("No se pudo guardar. Intenta nuevamente.", viewModel.uiState.value.mensaje)
    }
}
