package cl.duoc.oportunidades_atenas.ui.resultado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.OportunidadRepository
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.model.ResultadoRequest
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import cl.duoc.oportunidades_atenas.util.fechaDeHoy
import cl.duoc.oportunidades_atenas.util.fechaNoFutura
import cl.duoc.oportunidades_atenas.util.puedeRegistrarResultado
import cl.duoc.oportunidades_atenas.util.validarCantidad
import cl.duoc.oportunidades_atenas.util.validarFecha
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Registrar (o corregir) el resultado FICTICIO de una activación confirmada:
// asistentes, contactos generados, interesados, inscripciones, evaluación y aprendizajes.
// PUT /oportunidades/{id}/resultado: el servidor cambia el estado y lo deja en el historial.
class ResultadoViewModel(
    private val repository: OportunidadRepository = Dependencias.oportunidadRepository
) : ViewModel() {

    private val oportunidadId = Sesion.oportunidadSeleccionada
    private val hoy = fechaDeHoy()

    private val _uiState = MutableStateFlow(ResultadoUiState(fechaRealizacion = hoy))
    val uiState: StateFlow<ResultadoUiState> = _uiState.asStateFlow()

    // El formulario carga una sola vez (en init): así no se borra lo que el usuario está escribiendo
    init {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val op = repository.obtenerPorId(oportunidadId).oportunidad
                val esSuya = Sesion.esSupervisor() || op.responsableId == Sesion.idUsuario()
                if (!esSuya || !puedeRegistrarResultado(op)) {
                    // Solo el responsable o el supervisor, y solo si la participación está confirmada
                    _uiState.update { it.copy(sinAcceso = true, cargando = false) }
                } else if (op.fechaRealizacion.isNotBlank()) {
                    // Ya tenía resultado: se cargan los datos para corregirlos
                    _uiState.update {
                        it.copy(
                            nombreOportunidad = op.nombre, estadoFinal = op.estado,
                            fechaRealizacion = op.fechaRealizacion, asistentes = op.asistentes.toString(),
                            contactos = op.contactosGenerados.toString(), interesados = op.interesados.toString(),
                            inscripciones = op.inscripciones.toString(), evaluacion = op.evaluacion,
                            aprendizajes = op.aprendizajes, cargando = false
                        )
                    }
                } else {
                    // Nuevo: se sugiere la fecha del evento y el público esperado
                    _uiState.update {
                        it.copy(
                            nombreOportunidad = op.nombre, fechaRealizacion = op.fechaEvento,
                            asistentes = op.publicoEsperado.toString(), cargando = false
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(cargando = false, mensaje = ERROR_CONEXION, mensajeEsError = true) }
            }
        }
    }

    // ---------- Cambios en los campos ----------
    fun cambiarEstadoFinal(valor: String) { _uiState.update { it.copy(estadoFinal = valor, errorEstadoFinal = false) } }
    fun cambiarFecha(valor: String) { _uiState.update { it.copy(fechaRealizacion = valor, errorFecha = "") } }
    fun cambiarAsistentes(valor: String) { _uiState.update { it.copy(asistentes = valor, errorAsistentes = false) } }
    fun cambiarContactos(valor: String) { _uiState.update { it.copy(contactos = valor, errorContactos = "") } }
    fun cambiarInteresados(valor: String) { _uiState.update { it.copy(interesados = valor, errorInteresados = "") } }
    fun cambiarInscripciones(valor: String) { _uiState.update { it.copy(inscripciones = valor, errorInscripciones = "") } }
    fun cambiarEvaluacion(valor: String) { _uiState.update { it.copy(evaluacion = valor, errorEvaluacion = false) } }
    fun cambiarAprendizajes(valor: String) { _uiState.update { it.copy(aprendizajes = valor) } }

    // Una cantidad válida y que no supere a los asistentes
    private fun errorCantidad(texto: String, asistentes: Int?): String {
        if (!validarCantidad(texto)) return "Ingrese un número entre 0 y 1.000.000"
        if (asistentes != null && texto.trim().toInt() > asistentes) return "No puede superar a los asistentes"
        return ""
    }

    // ---------- Guardar ----------
    fun guardar() {
        val estado = _uiState.value
        val errorEstadoFinal = estado.estadoFinal.isBlank()
        val errorEvaluacion = estado.evaluacion.isBlank()
        val errorAsistentes = !validarCantidad(estado.asistentes)
        val asistentes = if (errorAsistentes) null else estado.asistentes.trim().toInt()

        // La activación ya ocurrió: fecha válida y no futura
        val errorFecha = if (!validarFecha(estado.fechaRealizacion)) {
            "Use el formato dd/mm/aaaa"
        } else if (!fechaNoFutura(estado.fechaRealizacion.trim(), hoy)) {
            "La fecha no puede ser futura"
        } else {
            ""
        }
        val errorContactos = errorCantidad(estado.contactos, asistentes)
        val errorInteresados = errorCantidad(estado.interesados, asistentes)
        val errorInscripciones = errorCantidad(estado.inscripciones, asistentes)

        _uiState.update {
            it.copy(
                errorEstadoFinal = errorEstadoFinal, errorFecha = errorFecha, errorAsistentes = errorAsistentes,
                errorContactos = errorContactos, errorInteresados = errorInteresados,
                errorInscripciones = errorInscripciones, errorEvaluacion = errorEvaluacion, mensaje = ""
            )
        }

        val formularioValido = !errorEstadoFinal && !errorEvaluacion && !errorAsistentes && errorFecha == "" &&
                errorContactos == "" && errorInteresados == "" && errorInscripciones == ""
        if (!formularioValido) {
            _uiState.update { it.copy(mensaje = "Revisa los campos marcados en rojo", mensajeEsError = true) }
            return
        }

        val datos = ResultadoRequest(
            estadoFinal = estado.estadoFinal,
            fechaRealizacion = estado.fechaRealizacion.trim(),
            asistentes = estado.asistentes.trim().toInt(),
            contactosGenerados = estado.contactos.trim().toInt(),
            interesados = estado.interesados.trim().toInt(),
            inscripciones = estado.inscripciones.trim().toInt(),
            evaluacion = estado.evaluacion,
            aprendizajes = estado.aprendizajes.trim(),
            usuarioId = Sesion.idUsuario()
        )

        viewModelScope.launch {
            try {
                repository.registrarResultado(oportunidadId, datos)
                _uiState.update { it.copy(guardado = true, mensaje = "Resultado registrado en el historial", mensajeEsError = false) }
            } catch (e: Exception) {
                e.printStackTrace()   // el detalle del error queda en el Logcat
                _uiState.update { it.copy(mensaje = "No se pudo registrar el resultado. Intenta nuevamente.", mensajeEsError = true) }
            }
        }
    }
}
