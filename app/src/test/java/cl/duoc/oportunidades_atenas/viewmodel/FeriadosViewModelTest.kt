package cl.duoc.oportunidades_atenas.viewmodel

import cl.duoc.oportunidades_atenas.MainDispatcherRule
import cl.duoc.oportunidades_atenas.data.FeriadosRepository
import cl.duoc.oportunidades_atenas.fakes.FakeFeriadosApi
import cl.duoc.oportunidades_atenas.ui.feriados.FeriadosUiState
import cl.duoc.oportunidades_atenas.ui.feriados.FeriadosViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// API externa: feriados del mes del evento
class FeriadosViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val api = FakeFeriadosApi()
    private val viewModel = FeriadosViewModel(FeriadosRepository(api))

    @Test
    fun empieza_cargando() {
        assertTrue(viewModel.uiState.value is FeriadosUiState.Cargando)
    }

    @Test
    fun exito_con_los_feriados_del_mes_del_evento() {
        viewModel.cargar("24/09/2026")

        val estado = viewModel.uiState.value
        assertTrue(estado is FeriadosUiState.Exito)
        assertEquals(2, (estado as FeriadosUiState.Exito).feriados.size)
        assertEquals(2026, api.anioPedido)
    }

    @Test
    fun fecha_invalida_no_llama_a_la_api() {
        viewModel.cargar("sin fecha")

        assertTrue(viewModel.uiState.value is FeriadosUiState.Error)
        assertEquals(0, api.anioPedido)
    }

    @Test
    fun error_sin_internet() {
        api.sinConexion = true
        viewModel.cargar("24/09/2026")
        assertTrue(viewModel.uiState.value is FeriadosUiState.Error)
    }
}
