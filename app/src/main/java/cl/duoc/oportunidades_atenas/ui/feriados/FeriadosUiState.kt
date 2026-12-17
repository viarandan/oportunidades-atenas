package cl.duoc.oportunidades_atenas.ui.feriados

import cl.duoc.oportunidades_atenas.model.Feriado

// Igual que en la clase de Retrofit: un UiState con 3 casos posibles
sealed interface FeriadosUiState {
    data object Cargando : FeriadosUiState

    data class Exito(
        val feriados: List<Feriado>
    ) : FeriadosUiState

    data class Error(
        val mensaje: String
    ) : FeriadosUiState
}
