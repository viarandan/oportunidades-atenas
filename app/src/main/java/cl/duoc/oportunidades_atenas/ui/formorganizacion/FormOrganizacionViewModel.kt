package cl.duoc.oportunidades_atenas.ui.formorganizacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.OrganizacionRepository
import cl.duoc.oportunidades_atenas.model.Organizacion
import cl.duoc.oportunidades_atenas.util.validarNombre
import cl.duoc.oportunidades_atenas.util.validarTexto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormOrganizacionViewModel(
    private val repository: OrganizacionRepository = Dependencias.organizacionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormOrganizacionUiState())
    val uiState: StateFlow<FormOrganizacionUiState> = _uiState.asStateFlow()

    fun cambiarNombre(valor: String) { _uiState.update { it.copy(nombre = valor, errorNombre = false, errorRepetida = false) } }
    fun cambiarTipo(valor: String) { _uiState.update { it.copy(tipo = valor, errorTipo = false) } }
    fun cambiarComuna(valor: String) { _uiState.update { it.copy(comuna = valor, errorComuna = false) } }
    fun cambiarRegion(valor: String) { _uiState.update { it.copy(region = valor, errorRegion = false) } }

    fun guardar() {
        val estado = _uiState.value
        val errorNombre = !validarNombre(estado.nombre)
        val errorTipo = estado.tipo.isBlank()
        val errorComuna = !validarTexto(estado.comuna)
        val errorRegion = !validarTexto(estado.region)

        _uiState.update {
            it.copy(errorNombre = errorNombre, errorTipo = errorTipo, errorComuna = errorComuna, errorRegion = errorRegion, mensaje = "")
        }
        if (errorNombre || errorTipo || errorComuna || errorRegion) {
            _uiState.update { it.copy(mensaje = "Revisa los campos marcados en rojo", mensajeEsError = true) }
            return
        }

        viewModelScope.launch {
            try {
                // No se repiten organizaciones con el mismo nombre
                if (repository.existe(estado.nombre)) {
                    _uiState.update { it.copy(errorRepetida = true) }
                    return@launch
                }
                repository.guardarOrganizacion(
                    Organizacion(
                        nombre = estado.nombre.trim(),
                        tipo = estado.tipo,
                        comuna = estado.comuna.trim(),
                        region = estado.region.trim()
                    )
                )
                _uiState.update { it.copy(guardada = true, mensaje = "Organización registrada", mensajeEsError = false) }
            } catch (e: Exception) {
                e.printStackTrace()   // el detalle del error queda en el Logcat
                _uiState.update { it.copy(mensaje = "No se pudo guardar. Intenta nuevamente.", mensajeEsError = true) }
            }
        }
    }
}
