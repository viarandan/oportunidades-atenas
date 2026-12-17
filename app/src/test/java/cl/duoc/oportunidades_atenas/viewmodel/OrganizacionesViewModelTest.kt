package cl.duoc.oportunidades_atenas.viewmodel

import cl.duoc.oportunidades_atenas.MainDispatcherRule
import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.ui.formcontacto.FormContactoViewModel
import cl.duoc.oportunidades_atenas.ui.formorganizacion.FormOrganizacionViewModel
import cl.duoc.oportunidades_atenas.ui.organizaciones.OrganizacionesViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Organizaciones y contactos (Room)
class OrganizacionesViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val escenario = Escenario()

    // ---------- Lista ----------

    @Test
    fun lista_busqueda_y_contactos() {
        val viewModel = OrganizacionesViewModel(escenario.organizacionRepository)
        viewModel.cargar()
        viewModel.cambiarBusqueda("viña")

        val estado = viewModel.uiState.value
        assertEquals(4, estado.organizaciones.size)
        assertEquals("viña", estado.busqueda)
        assertEquals(1, viewModel.filtradas(estado.organizaciones, estado.busqueda).size)
        assertEquals(4, viewModel.filtradas(estado.organizaciones, "").size)
        assertEquals(1, viewModel.filtradas(estado.organizaciones, "municipalidad").size)
        assertEquals(3, viewModel.filtradas(estado.organizaciones, "metropolitana").size)
        assertEquals(1, viewModel.contactosDe(1, estado.contactos).size)
        assertTrue(viewModel.contactosDe(4, estado.contactos).isEmpty())
    }

    // ---------- Nueva organización ----------

    @Test
    fun organizacion_vacia_marca_errores() {
        val viewModel = FormOrganizacionViewModel(escenario.organizacionRepository)

        viewModel.guardar()

        val estado = viewModel.uiState.value
        assertTrue(estado.errorNombre && estado.errorTipo && estado.errorComuna && estado.errorRegion)
    }

    private fun organizacionValida(viewModel: FormOrganizacionViewModel, nombre: String) {
        viewModel.cambiarNombre(nombre)
        viewModel.cambiarTipo("Empresa")
        viewModel.cambiarComuna("Maipú")
        viewModel.cambiarRegion("Metropolitana")
    }

    @Test
    fun guardar_organizacion() {
        val viewModel = FormOrganizacionViewModel(escenario.organizacionRepository)
        organizacionValida(viewModel, "Club Deportivo Ficticio")

        viewModel.guardar()

        assertTrue(viewModel.uiState.value.guardada)
        assertEquals(5, escenario.organizacionDao.organizaciones.size)
    }

    @Test
    fun no_se_repite_el_nombre() {
        val viewModel = FormOrganizacionViewModel(escenario.organizacionRepository)
        organizacionValida(viewModel, "Expo Pyme Chile")

        viewModel.guardar()

        assertTrue(viewModel.uiState.value.errorRepetida)
        assertFalse(viewModel.uiState.value.guardada)
    }

    @Test
    fun error_al_guardar_organizacion() {
        val viewModel = FormOrganizacionViewModel(escenario.organizacionRepository)
        organizacionValida(viewModel, "Club Deportivo Ficticio")
        escenario.organizacionDao.fallar = true

        viewModel.guardar()

        assertEquals("No se pudo guardar. Intenta nuevamente.", viewModel.uiState.value.mensaje)
    }

    // ---------- Nuevo contacto ----------

    private fun contactoValido(viewModel: FormContactoViewModel) {
        viewModel.elegirOrganizacion("Expo Pyme Chile")
        viewModel.elegirOrganizacion("No existe")      // se ignora
        viewModel.cambiarNombre("Tomás Prueba")
        viewModel.cambiarCargo("Coordinador")
        viewModel.cambiarArea("Eventos")
        viewModel.cambiarCorreo(" TOMAS@EXPOPYME.CL ")
        viewModel.cambiarTelefono("+569 5555 5555")
    }

    @Test
    fun contacto_vacio_marca_errores() {
        val viewModel = FormContactoViewModel(escenario.organizacionRepository)

        viewModel.guardar()

        val estado = viewModel.uiState.value
        assertEquals(4, estado.organizaciones.size)
        assertTrue(estado.errorOrganizacion && estado.errorNombre && estado.errorCargo)
        assertTrue(estado.errorArea && estado.errorCorreo && estado.errorTelefono)
    }

    @Test
    fun guardar_contacto_normaliza_correo_y_telefono() {
        val viewModel = FormContactoViewModel(escenario.organizacionRepository)
        contactoValido(viewModel)
        assertEquals("Expo Pyme Chile", viewModel.nombreOrganizacion())

        viewModel.guardar()

        assertTrue(viewModel.uiState.value.guardado)
        val contacto = escenario.organizacionDao.contactos.last()
        assertEquals(4, contacto.organizacionId)
        assertEquals("tomas@expopyme.cl", contacto.correo)
        assertEquals("+56955555555", contacto.telefono)
    }

    @Test
    fun error_al_guardar_contacto() {
        val viewModel = FormContactoViewModel(escenario.organizacionRepository)
        contactoValido(viewModel)
        escenario.organizacionDao.fallar = true

        viewModel.guardar()

        assertFalse(viewModel.uiState.value.guardado)
        assertTrue(viewModel.uiState.value.mensajeEsError)
    }
}
