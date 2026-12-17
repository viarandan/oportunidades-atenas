package cl.duoc.oportunidades_atenas.ui.seguimiento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.OportunidadRepository
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.model.Seguimiento
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import cl.duoc.oportunidades_atenas.util.fechaDeHoy
import cl.duoc.oportunidades_atenas.util.fechaNoFutura
import cl.duoc.oportunidades_atenas.util.fechaNoPasada
import cl.duoc.oportunidades_atenas.util.validarFecha
import cl.duoc.oportunidades_atenas.util.validarTexto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Registrar una acción de seguimiento (llamada, reunión, propuesta...)
class SeguimientoViewModel(
    private val repository: OportunidadRepository = Dependencias.oportunidadRepository
) : ViewModel() {

    private val oportunidadId = Sesion.oportunidadSeleccionada
    private val hoy = fechaDeHoy()

    private val _uiState = MutableStateFlow(SeguimientoUiState(fecha = hoy))
    val uiState: StateFlow<SeguimientoUiState> = _uiState.asStateFlow()

    // El formulario carga una sola vez (en init): así no se borra lo que el usuario está escribiendo
    init {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val datos = repository.obtenerPorId(oportunidadId)
                if (!Sesion.esSupervisor() && datos.oportunidad.responsableId != Sesion.idUsuario()) {
                    _uiState.update { it.copy(sinAcceso = true, cargando = false) }
                } else {
                    _uiState.update { it.copy(nombreOportunidad = datos.oportunidad.nombre, cargando = false) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(cargando = false, mensaje = ERROR_CONEXION, mensajeEsError = true) }
            }
        }
    }

    fun cambiarTipo(valor: String) { _uiState.update { it.copy(tipoAccion = valor, errorTipo = false) } }
    fun cambiarFecha(valor: String) { _uiState.update { it.copy(fecha = valor, errorFecha = "") } }
    fun cambiarResultado(valor: String) { _uiState.update { it.copy(resultado = valor, errorResultado = false) } }
    fun cambiarProximaAccion(valor: String) { _uiState.update { it.copy(proximaAccion = valor, errorFechaProxima = "") } }
    fun cambiarFechaProxima(valor: String) { _uiState.update { it.copy(fechaProxima = valor, errorFechaProxima = "") } }

    fun guardar() {
        val estado = _uiState.value
        val errorTipo = estado.tipoAccion.isBlank()
        val errorResultado = !validarTexto(estado.resultado)

        // La acción ya ocurrió: fecha válida y no futura
        val errorFecha = if (!validarFecha(estado.fecha)) {
            "Use el formato dd/mm/aaaa"
        } else if (!fechaNoFutura(estado.fecha.trim(), hoy)) {
            "La acción no puede tener fecha futura"
        } else {
            ""
        }

        // La próxima acción es opcional, pero si se escribe necesita una fecha de hoy en adelante
        val errorFechaProxima = if (estado.proximaAccion.isBlank() && estado.fechaProxima.isBlank()) {
            ""
        } else if (!validarFecha(estado.fechaProxima)) {
            "Indique la fecha de la próxima acción (dd/mm/aaaa)"
        } else if (!fechaNoPasada(estado.fechaProxima.trim(), hoy)) {
            "La fecha no puede estar en el pasado"
        } else {
            ""
        }

        _uiState.update {
            it.copy(
                errorTipo = errorTipo, errorResultado = errorResultado,
                errorFecha = errorFecha, errorFechaProxima = errorFechaProxima, mensaje = ""
            )
        }

        val formularioValido = !errorTipo && !errorResultado && errorFecha == "" && errorFechaProxima == ""
        if (!formularioValido) {
            _uiState.update { it.copy(mensaje = "Revisa los campos marcados en rojo", mensajeEsError = true) }
            return
        }

        val seguimiento = Seguimiento(
            oportunidadId = oportunidadId,
            usuarioId = Sesion.idUsuario(),
            tipoAccion = estado.tipoAccion,
            fecha = estado.fecha.trim(),
            resultado = estado.resultado.trim(),
            proximaAccion = estado.proximaAccion.trim(),
            fechaProxima = estado.fechaProxima.trim()
        )

        viewModelScope.launch {
            try {
                repository.registrarSeguimiento(seguimiento)
                _uiState.update { it.copy(guardado = true, mensaje = "Acción registrada en el historial", mensajeEsError = false) }
            } catch (e: Exception) {
                e.printStackTrace()   // el detalle del error queda en el Logcat
                // Ej.: el servidor responde 409 si la oportunidad está descartada
                _uiState.update { it.copy(mensaje = "No se pudo registrar la acción. Intenta nuevamente.", mensajeEsError = true) }
            }
        }
    }
}
