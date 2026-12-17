package cl.duoc.oportunidades_atenas.ui.feriados

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.FeriadosRepository
import cl.duoc.oportunidades_atenas.util.validarFecha
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// API EXTERNA (Nager.Date): feriados de Chile del mes del evento.
// Es solo informativo: no se guarda nada en Room ni en el microservicio.
class FeriadosViewModel(
    private val repository: FeriadosRepository = FeriadosRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<FeriadosUiState>(FeriadosUiState.Cargando)
    val uiState: StateFlow<FeriadosUiState> = _uiState.asStateFlow()

    // fechaEvento viene como "dd/mm/aaaa": usamos el mes y el año
    fun cargar(fechaEvento: String) {
        if (!validarFecha(fechaEvento)) {
            _uiState.value = FeriadosUiState.Error("La oportunidad no tiene una fecha de evento válida.")
            return
        }
        val partes = fechaEvento.trim().split("/")
        val mes = partes[1].toInt()
        val anio = partes[2].toInt()

        viewModelScope.launch {
            _uiState.value = FeriadosUiState.Cargando
            try {
                val feriados = repository.feriadosDelMes(mes, anio)
                _uiState.value = FeriadosUiState.Exito(feriados)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = FeriadosUiState.Error("No se pudieron cargar los feriados. Revisa tu conexión a internet.")
            }
        }
    }
}
