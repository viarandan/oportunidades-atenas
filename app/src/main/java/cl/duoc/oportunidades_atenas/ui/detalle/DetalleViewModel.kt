package cl.duoc.oportunidades_atenas.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.OportunidadRepository
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import cl.duoc.oportunidades_atenas.util.estaCerrada
import cl.duoc.oportunidades_atenas.util.puedeRegistrarResultado
import cl.duoc.oportunidades_atenas.util.fechaComoNumero
import cl.duoc.oportunidades_atenas.util.fechaDeHoy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Detalle de una oportunidad: datos, cambio de estado, historial y eliminar
class DetalleViewModel(
    private val repository: OportunidadRepository = Dependencias.oportunidadRepository
) : ViewModel() {

    // La oportunidad que se tocó en la pantalla anterior
    private val oportunidadId = Sesion.oportunidadSeleccionada
    val esSupervisor = Sesion.esSupervisor()
    val hoy = fechaDeHoy()

    private val _uiState = MutableStateFlow(DetalleUiState())
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    // La pantalla lo llama cada vez que se muestra (ON_RESUME): al volver de registrar una acción se ve el historial nuevo
    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val datos = repository.obtenerPorId(oportunidadId)
                // Control de acceso: el ejecutivo solo ve las que tiene asignadas
                if (!esSupervisor && datos.oportunidad.responsableId != Sesion.idUsuario()) {
                    _uiState.update { it.copy(sinAcceso = true, cargando = false) }
                    return@launch
                }
                val seguimientos = repository.obtenerSeguimientos(oportunidadId)
                _uiState.update {
                    it.copy(oportunidad = datos, seguimientos = seguimientos, cargando = false, error = "")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(cargando = false, error = ERROR_CONEXION) }
            }
        }
    }

    // Solo el supervisor puede descartar una oportunidad.
    // "Activación realizada / cancelada" no se eligen aquí: se llega registrando el resultado.
    fun estadosPermitidos(): List<String> {
        return if (esSupervisor) EstadoOportunidad.gestion
        else EstadoOportunidad.gestion.filter { it != EstadoOportunidad.DESCARTADA }
    }

    // Descartada o con resultado: ya no se edita ni recibe acciones
    fun cerrada(): Boolean {
        val actual = _uiState.value.oportunidad ?: return false
        return estaCerrada(actual.oportunidad)
    }

    fun puedeRegistrarResultado(): Boolean {
        val actual = _uiState.value.oportunidad ?: return false
        return puedeRegistrarResultado(actual.oportunidad)
    }

    fun seguimientoAtrasado(fechaProxima: String): Boolean {
        return fechaProxima.isNotBlank() && fechaComoNumero(fechaProxima) < fechaComoNumero(hoy)
    }

    // PUT /oportunidades/{id}/estado: el servidor lo deja en el historial
    fun cambiarEstado(nuevoEstado: String) {
        val actual = _uiState.value.oportunidad ?: return
        if (actual.oportunidad.estado == nuevoEstado) return

        viewModelScope.launch {
            try {
                repository.cambiarEstado(oportunidadId, nuevoEstado, Sesion.idUsuario())
                _uiState.update { it.copy(mensaje = "Estado actualizado: $nuevoEstado", mensajeEsError = false) }
                cargar()   // vuelve a pedir la oportunidad y el historial
            } catch (e: Exception) {
                e.printStackTrace()   // el detalle del error queda en el Logcat
                _uiState.update { it.copy(mensaje = "No se pudo cambiar el estado.", mensajeEsError = true) }
            }
        }
    }

    // ---------- Eliminar (DELETE /oportunidades/{id}) ----------

    // Regla del negocio: solo el supervisor puede eliminar una oportunidad
    fun puedeEliminar(): Boolean {
        return esSupervisor && _uiState.value.oportunidad != null
    }

    fun pedirEliminar() {
        _uiState.update { it.copy(confirmarEliminar = true, mensaje = "") }
    }

    fun cancelarEliminar() {
        _uiState.update { it.copy(confirmarEliminar = false) }
    }

    // Si sale bien, la pantalla vuelve atrás (onEliminada)
    fun eliminar(onEliminada: () -> Unit) {
        if (!puedeEliminar()) return
        viewModelScope.launch {
            try {
                repository.eliminar(oportunidadId)
                _uiState.update { it.copy(confirmarEliminar = false) }
                onEliminada()
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update {
                    it.copy(confirmarEliminar = false, mensaje = "No se pudo eliminar la oportunidad.", mensajeEsError = true)
                }
            }
        }
    }
}
