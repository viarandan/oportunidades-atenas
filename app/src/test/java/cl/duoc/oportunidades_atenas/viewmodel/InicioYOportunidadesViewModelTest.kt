package cl.duoc.oportunidades_atenas.viewmodel

import cl.duoc.oportunidades_atenas.MainDispatcherRule
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.ui.inicio.InicioViewModel
import cl.duoc.oportunidades_atenas.ui.oportunidades.OportunidadesViewModel
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Inicio (dashboard) y lista de oportunidades: leen del microservicio según el perfil
class InicioYOportunidadesViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val escenario = Escenario()

    @After
    fun limpiar() {
        Sesion.cerrar()
    }

    // ---------- Inicio ----------

    @Test
    fun supervisor_ve_todo_el_equipo() {
        escenario.entrarComo(Escenario.CAMILA)
        val viewModel = InicioViewModel(escenario.oportunidadRepository)

        viewModel.cargar()

        val estado = viewModel.uiState.value
        assertEquals(4, estado.oportunidades.size)
        assertFalse(estado.cargando)
        assertEquals("Supervisor comercial", viewModel.nombrePerfil())
    }

    @Test
    fun ejecutivo_ve_solo_lo_suyo_y_sus_alertas() {
        escenario.entrarComo(Escenario.DIEGO)
        val viewModel = InicioViewModel(escenario.oportunidadRepository)

        viewModel.cargar()

        val lista = viewModel.uiState.value.oportunidades
        assertEquals(2, lista.size)
        assertEquals("Ejecutivo comercial", viewModel.nombrePerfil())
        assertEquals(2, viewModel.indicadores(lista).enGestion)
        assertEquals(1, viewModel.sinContactar(lista).size)
        assertEquals(1, viewModel.sinRespuesta(lista).size)
        // Las fechas del escenario ya pasaron respecto de hoy: no hay eventos próximos
        assertTrue(viewModel.proximos(lista).isEmpty())
        assertEquals(1, viewModel.atrasados(lista).size)
        assertTrue(viewModel.sinResultado(lista).isEmpty())
    }

    @Test
    fun supervisor_ve_resultados_pendientes() {
        escenario.entrarComo(Escenario.CAMILA)
        val viewModel = InicioViewModel(escenario.oportunidadRepository)

        viewModel.cargar()

        // El aniversario está confirmado y su evento ya pasó
        val pendientes = viewModel.sinResultado(viewModel.uiState.value.oportunidades)
        assertEquals(listOf(Escenario.ANIVERSARIO), pendientes.map { it.id })
    }

    @Test
    fun inicio_con_servidor_apagado_muestra_error() {
        escenario.entrarComo(Escenario.DIEGO)
        escenario.apagarServidor()
        val viewModel = InicioViewModel(escenario.oportunidadRepository)

        viewModel.cargar()

        assertEquals(ERROR_CONEXION, viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun seleccionar_y_cerrar_sesion() {
        escenario.entrarComo(Escenario.DIEGO)
        val viewModel = InicioViewModel(escenario.oportunidadRepository)

        viewModel.seleccionar(Escenario.FERIA)
        assertEquals(Escenario.FERIA, Sesion.oportunidadSeleccionada)

        viewModel.cerrarSesion()
        assertNull(Sesion.usuario)
    }

    // ---------- Lista de oportunidades ----------

    @Test
    fun lista_con_filtros() {
        escenario.entrarComo(Escenario.CAMILA)
        val viewModel = OportunidadesViewModel(escenario.oportunidadRepository)
        viewModel.cargar()

        viewModel.cambiarTexto("expo")
        viewModel.cambiarPrioridad("Baja")
        viewModel.cambiarEstado(EstadoOportunidad.IDENTIFICADA)
        viewModel.cambiarTipo("Feria empresarial")

        assertEquals(1, viewModel.filtradas(viewModel.uiState.value).size)

        viewModel.cambiarTipo("Feria empresarial")      // tocar otra vez lo quita
        assertEquals("", viewModel.uiState.value.tipo)
    }

    @Test
    fun tocar_el_filtro_otra_vez_lo_quita() {
        escenario.entrarComo(Escenario.CAMILA)
        val viewModel = OportunidadesViewModel(escenario.oportunidadRepository)

        viewModel.cambiarEstado(EstadoOportunidad.CONFIRMADA)
        viewModel.cambiarEstado(EstadoOportunidad.CONFIRMADA)
        viewModel.cambiarPrioridad("Alta")
        viewModel.cambiarPrioridad("Alta")

        assertEquals("", viewModel.uiState.value.estado)
        assertEquals("", viewModel.uiState.value.prioridad)
    }

    @Test
    fun ejecutiva_sin_oportunidades() {
        escenario.entrarComo(Escenario.FERNANDA)
        val viewModel = OportunidadesViewModel(escenario.oportunidadRepository)

        viewModel.cargar()

        assertTrue(viewModel.uiState.value.oportunidades.isEmpty())
        assertEquals("", viewModel.uiState.value.error)
    }

    @Test
    fun lista_con_servidor_apagado() {
        escenario.entrarComo(Escenario.DIEGO)
        escenario.apagarServidor()
        val viewModel = OportunidadesViewModel(escenario.oportunidadRepository)

        viewModel.cargar()

        assertEquals(ERROR_CONEXION, viewModel.uiState.value.error)
    }

    @Test
    fun nueva_y_seleccionar() {
        escenario.entrarComo(Escenario.DIEGO)
        val viewModel = OportunidadesViewModel(escenario.oportunidadRepository)

        viewModel.seleccionar(Escenario.JORNADA)
        assertEquals(Escenario.JORNADA, Sesion.oportunidadSeleccionada)

        viewModel.nueva()
        assertEquals(0, Sesion.oportunidadSeleccionada)
    }
}
