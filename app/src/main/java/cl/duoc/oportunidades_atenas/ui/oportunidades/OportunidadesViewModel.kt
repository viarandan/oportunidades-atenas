package cl.duoc.oportunidades_atenas.ui.oportunidades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.OportunidadRepository
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.model.OportunidadConNombres
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import cl.duoc.oportunidades_atenas.util.filtrarOportunidades
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Lista (e historial) de oportunidades con búsqueda y filtros
class OportunidadesViewModel(
    private val repository: OportunidadRepository = Dependencias.oportunidadRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OportunidadesUiState())
    val uiState: StateFlow<OportunidadesUiState> = _uiState.asStateFlow()

    // La pantalla lo llama cada vez que se muestra (ON_RESUME)
    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val lista = if (Sesion.esSupervisor()) repository.obtenerTodas()
                else repository.obtenerDeResponsable(Sesion.idUsuario())
                _uiState.update { it.copy(oportunidades = lista, cargando = false, error = "") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(cargando = false, error = ERROR_CONEXION) }
            }
        }
    }

    fun cambiarTexto(valor: String) {
        _uiState.update { it.copy(texto = valor) }
    }

    // Tocar el filtro elegido otra vez lo quita
    fun cambiarEstado(valor: String) {
        _uiState.update { it.copy(estado = if (it.estado == valor) "" else valor) }
    }

    fun cambiarPrioridad(valor: String) {
        _uiState.update { it.copy(prioridad = if (it.prioridad == valor) "" else valor) }
    }

    fun cambiarTipo(valor: String) {
        _uiState.update { it.copy(tipo = if (it.tipo == valor) "" else valor) }
    }

    fun filtradas(estado: OportunidadesUiState): List<OportunidadConNombres> {
        return filtrarOportunidades(estado.oportunidades, estado.texto, estado.estado, estado.prioridad, estado.tipo)
    }

    fun seleccionar(id: Int) {
        Sesion.oportunidadSeleccionada = id
    }

    // 0 = el formulario crea una oportunidad nueva
    fun nueva() {
        Sesion.oportunidadSeleccionada = 0
    }
}
