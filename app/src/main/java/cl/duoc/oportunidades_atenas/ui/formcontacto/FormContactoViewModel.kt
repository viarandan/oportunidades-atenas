package cl.duoc.oportunidades_atenas.ui.formcontacto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.OrganizacionRepository
import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.util.validarCorreo
import cl.duoc.oportunidades_atenas.util.validarNombre
import cl.duoc.oportunidades_atenas.util.validarTelefono
import cl.duoc.oportunidades_atenas.util.validarTexto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Registrar un contacto corporativo FICTICIO y asociarlo a una organización
class FormContactoViewModel(
    private val repository: OrganizacionRepository = Dependencias.organizacionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormContactoUiState())
    val uiState: StateFlow<FormContactoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val lista = repository.obtenerOrganizaciones()
            _uiState.update { it.copy(organizaciones = lista) }
        }
    }

    fun elegirOrganizacion(nombre: String) {
        val elegida = _uiState.value.organizaciones.find { it.nombre == nombre } ?: return
        _uiState.update { it.copy(organizacionId = elegida.id, errorOrganizacion = false) }
    }

    fun nombreOrganizacion(): String {
        val estado = _uiState.value
        return estado.organizaciones.find { it.id == estado.organizacionId }?.nombre ?: ""
    }

    fun cambiarNombre(valor: String) { _uiState.update { it.copy(nombre = valor, errorNombre = false) } }
    fun cambiarCargo(valor: String) { _uiState.update { it.copy(cargo = valor, errorCargo = false) } }
    fun cambiarArea(valor: String) { _uiState.update { it.copy(area = valor, errorArea = false) } }
    fun cambiarCorreo(valor: String) { _uiState.update { it.copy(correo = valor, errorCorreo = false) } }
    fun cambiarTelefono(valor: String) { _uiState.update { it.copy(telefono = valor, errorTelefono = false) } }

    fun guardar() {
        val estado = _uiState.value
        val errorOrganizacion = estado.organizacionId == 0
        val errorNombre = !validarNombre(estado.nombre)
        val errorCargo = !validarTexto(estado.cargo)
        val errorArea = estado.area.isBlank()
        val errorCorreo = !validarCorreo(estado.correo)
        val errorTelefono = !validarTelefono(estado.telefono)

        _uiState.update {
            it.copy(
                errorOrganizacion = errorOrganizacion, errorNombre = errorNombre, errorCargo = errorCargo,
                errorArea = errorArea, errorCorreo = errorCorreo, errorTelefono = errorTelefono, mensaje = ""
            )
        }
        val formularioValido = !errorOrganizacion && !errorNombre && !errorCargo &&
                !errorArea && !errorCorreo && !errorTelefono
        if (!formularioValido) {
            _uiState.update { it.copy(mensaje = "Revisa los campos marcados en rojo", mensajeEsError = true) }
            return
        }

        viewModelScope.launch {
            try {
                repository.guardarContacto(
                    Contacto(
                        organizacionId = estado.organizacionId,
                        nombre = estado.nombre.trim(),
                        cargo = estado.cargo.trim(),
                        area = estado.area,
                        correo = estado.correo.trim().lowercase(),
                        telefono = estado.telefono.trim().replace(" ", "")
                    )
                )
                _uiState.update { it.copy(guardado = true, mensaje = "Contacto registrado", mensajeEsError = false) }
            } catch (e: Exception) {
                e.printStackTrace()   // el detalle del error queda en el Logcat
                _uiState.update { it.copy(mensaje = "No se pudo guardar. Intenta nuevamente.", mensajeEsError = true) }
            }
        }
    }
}
