package cl.duoc.oportunidades_atenas.ui.organizaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.OrganizacionRepository
import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Organizaciones con sus contactos corporativos (ficticios). Están en Room.
class OrganizacionesViewModel(
    private val repository: OrganizacionRepository = Dependencias.organizacionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrganizacionesUiState())
    val uiState: StateFlow<OrganizacionesUiState> = _uiState.asStateFlow()

    // La pantalla lo llama cada vez que se muestra (ON_RESUME): al volver de un formulario se ve lo nuevo
    fun cargar() {
        viewModelScope.launch {
            val organizaciones = repository.obtenerOrganizaciones()
            val contactos = repository.obtenerContactos()
            _uiState.update { it.copy(organizaciones = organizaciones, contactos = contactos) }
        }
    }

    fun cambiarBusqueda(texto: String) {
        _uiState.update { it.copy(busqueda = texto) }
    }

    // Busca por nombre, tipo, comuna o región
    fun filtradas(lista: List<Organizacion>, texto: String): List<Organizacion> {
        val buscar = texto.trim()
        return lista.filter {
            buscar.isBlank() ||
                    it.nombre.contains(buscar, ignoreCase = true) ||
                    it.tipo.contains(buscar, ignoreCase = true) ||
                    it.comuna.contains(buscar, ignoreCase = true) ||
                    it.region.contains(buscar, ignoreCase = true)
        }
    }

    // Contactos de una organización (por su clave foránea)
    fun contactosDe(organizacionId: Int, contactos: List<Contacto>): List<Contacto> {
        return contactos.filter { it.organizacionId == organizacionId }
    }
}
