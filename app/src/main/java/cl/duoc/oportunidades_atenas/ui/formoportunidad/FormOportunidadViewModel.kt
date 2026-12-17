package cl.duoc.oportunidades_atenas.ui.formoportunidad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.OportunidadRepository
import cl.duoc.oportunidades_atenas.data.OrganizacionRepository
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.data.UsuarioRepository
import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Oportunidad
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import cl.duoc.oportunidades_atenas.util.fechaDeHoy
import cl.duoc.oportunidades_atenas.util.validarCosto
import cl.duoc.oportunidades_atenas.util.validarFecha
import cl.duoc.oportunidades_atenas.util.validarNombre
import cl.duoc.oportunidades_atenas.util.validarPublico
import cl.duoc.oportunidades_atenas.util.validarTexto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Un solo formulario para CREAR y para EDITAR una oportunidad
// Oportunidades -> microservicio. Organizaciones y ejecutivos (para elegir) -> Room.
class FormOportunidadViewModel(
    private val oportunidadRepository: OportunidadRepository = Dependencias.oportunidadRepository,
    private val organizacionRepository: OrganizacionRepository = Dependencias.organizacionRepository,
    private val usuarioRepository: UsuarioRepository = Dependencias.usuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormOportunidadUiState(oportunidadId = Sesion.oportunidadSeleccionada))
    val uiState: StateFlow<FormOportunidadUiState> = _uiState.asStateFlow()

    // Oportunidad original cuando se edita (para conservar su estado y fechas)
    private var original: Oportunidad? = null

    val esSupervisor = Sesion.esSupervisor()

    // El formulario carga una sola vez (en init): así no se borra lo que el usuario está escribiendo
    init {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val organizaciones = organizacionRepository.obtenerOrganizaciones()
                val ejecutivos = if (esSupervisor) usuarioRepository.obtenerEjecutivos() else emptyList()
                val contactos = organizacionRepository.obtenerContactos()
                _uiState.update { it.copy(organizaciones = organizaciones, ejecutivos = ejecutivos, contactos = contactos) }

                val id = _uiState.value.oportunidadId
                if (id == 0 && Sesion.qrLeido.isNotBlank()) {
                    // Viene desde "Escanear QR": el contenido queda como fuente en las observaciones
                    _uiState.update { it.copy(observaciones = "Fuente (QR): ${Sesion.qrLeido}") }
                    Sesion.qrLeido = ""
                }
                if (id != 0) {
                    // Editar: se pide la oportunidad al microservicio (GET /oportunidades/{id})
                    val op = oportunidadRepository.obtenerPorId(id).oportunidad
                    // El ejecutivo solo edita las suyas; el supervisor, todas
                    if (!esSupervisor && op.responsableId != Sesion.idUsuario()) {
                        _uiState.update { it.copy(sinAcceso = true) }
                    } else {
                        original = op
                        _uiState.update {
                            it.copy(
                                nombre = op.nombre, tipo = op.tipo, organizacionId = op.organizacionId,
                                descripcion = op.descripcion, fechaEvento = op.fechaEvento, horario = op.horario,
                                comuna = op.comuna, region = op.region, publico = op.publicoEsperado.toString(),
                                prioridad = op.prioridad, responsableId = op.responsableId,
                                condiciones = op.condiciones, observaciones = op.observaciones, fotoUri = op.fotoUri,
                                contactoId = op.contactoId,
                                costo = if (op.costoReferencial == 0) "" else op.costoReferencial.toString()
                            )
                        }
                    }
                }
                _uiState.update { it.copy(cargando = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(cargando = false, mensaje = ERROR_CONEXION, mensajeEsError = true) }
            }
        }
    }

    fun esEdicion(): Boolean = _uiState.value.oportunidadId != 0

    // ---------- Cambios en los campos ----------
    fun cambiarNombre(valor: String) { _uiState.update { it.copy(nombre = valor, errorNombre = false) } }
    fun cambiarTipo(valor: String) { _uiState.update { it.copy(tipo = valor, errorTipo = false) } }
    fun cambiarDescripcion(valor: String) { _uiState.update { it.copy(descripcion = valor, errorDescripcion = false) } }
    fun cambiarFecha(valor: String) { _uiState.update { it.copy(fechaEvento = valor, errorFecha = false) } }
    fun cambiarHorario(valor: String) { _uiState.update { it.copy(horario = valor, errorHorario = false) } }
    fun cambiarComuna(valor: String) { _uiState.update { it.copy(comuna = valor, errorComuna = false) } }
    fun cambiarRegion(valor: String) { _uiState.update { it.copy(region = valor, errorRegion = false) } }
    fun cambiarPublico(valor: String) { _uiState.update { it.copy(publico = valor, errorPublico = false) } }
    fun cambiarPrioridad(valor: String) { _uiState.update { it.copy(prioridad = valor, errorPrioridad = false) } }
    fun cambiarCondiciones(valor: String) { _uiState.update { it.copy(condiciones = valor) } }
    fun cambiarObservaciones(valor: String) { _uiState.update { it.copy(observaciones = valor) } }
    fun cambiarCosto(valor: String) { _uiState.update { it.copy(costo = valor, errorCosto = false) } }

    // Se elige por el nombre que se ve en el botón y se guarda el id.
    // Si cambia la organización, el contacto elegido deja de servir (era de la otra).
    fun elegirOrganizacion(nombre: String) {
        val elegida = _uiState.value.organizaciones.find { it.nombre == nombre } ?: return
        _uiState.update {
            val contactoSirve = it.contactos.any { c -> c.id == it.contactoId && c.organizacionId == elegida.id }
            it.copy(
                organizacionId = elegida.id,
                contactoId = if (contactoSirve) it.contactoId else 0,
                errorOrganizacion = false
            )
        }
    }

    // ---------- Contacto (opcional): solo los de la organización elegida ----------
    fun contactosDeOrganizacion(): List<Contacto> {
        val estado = _uiState.value
        return estado.contactos.filter { it.organizacionId == estado.organizacionId }
    }

    // Tocar el contacto elegido otra vez lo quita
    fun elegirContacto(nombre: String) {
        val elegido = contactosDeOrganizacion().find { it.nombre == nombre } ?: return
        _uiState.update { it.copy(contactoId = if (it.contactoId == elegido.id) 0 else elegido.id) }
    }

    fun nombreContacto(): String {
        val estado = _uiState.value
        return estado.contactos.find { it.id == estado.contactoId }?.nombre ?: ""
    }

    fun elegirResponsable(nombre: String) {
        val elegido = _uiState.value.ejecutivos.find { it.nombre == nombre } ?: return
        _uiState.update { it.copy(responsableId = elegido.id) }
    }

    fun nombreOrganizacion(): String {
        val estado = _uiState.value
        return estado.organizaciones.find { it.id == estado.organizacionId }?.nombre ?: ""
    }

    fun nombreResponsable(): String {
        val estado = _uiState.value
        return estado.ejecutivos.find { it.id == estado.responsableId }?.nombre ?: ""
    }

    // ---------- Foto (cámara o galería): recibimos un URI ----------
    fun cambiarFoto(uri: String) {
        _uiState.update { it.copy(fotoUri = uri) }
    }

    fun quitarFoto() {
        _uiState.update { it.copy(fotoUri = "") }
    }

    // ---------- Guardar ----------
    fun guardar() {
        val estado = _uiState.value
        val errorNombre = !validarNombre(estado.nombre)
        val errorTipo = estado.tipo.isBlank()
        val errorOrganizacion = estado.organizacionId == 0
        val errorDescripcion = !validarTexto(estado.descripcion)
        val errorFecha = !validarFecha(estado.fechaEvento)
        val errorHorario = !validarTexto(estado.horario)
        val errorComuna = !validarTexto(estado.comuna)
        val errorRegion = !validarTexto(estado.region)
        val errorPublico = !validarPublico(estado.publico)
        val errorPrioridad = estado.prioridad.isBlank()
        val errorCosto = !validarCosto(estado.costo)

        _uiState.update {
            it.copy(
                errorNombre = errorNombre, errorTipo = errorTipo, errorOrganizacion = errorOrganizacion,
                errorDescripcion = errorDescripcion, errorFecha = errorFecha, errorHorario = errorHorario,
                errorComuna = errorComuna, errorRegion = errorRegion, errorPublico = errorPublico,
                errorPrioridad = errorPrioridad, errorCosto = errorCosto, mensaje = ""
            )
        }

        val formularioValido = !errorNombre && !errorTipo && !errorOrganizacion && !errorDescripcion &&
                !errorFecha && !errorHorario && !errorComuna && !errorRegion && !errorPublico && !errorPrioridad && !errorCosto
        if (!formularioValido) {
            _uiState.update { it.copy(mensaje = "Revisa los campos marcados en rojo", mensajeEsError = true) }
            return
        }

        val hoy = fechaDeHoy()
        // Si el supervisor eligió un responsable se usa ese; si no, queda a cargo quien la crea
        val responsable = if (esSupervisor && estado.responsableId != 0) estado.responsableId
        else original?.responsableId ?: Sesion.idUsuario()

        val anterior = original
        val base = anterior ?: Oportunidad(
            nombre = "", tipo = "", descripcion = "", organizacionId = 0, responsableId = 0,
            prioridad = "", fechaDeteccion = hoy, fechaEvento = "", horario = "",
            comuna = "", region = "", publicoEsperado = 0
        )
        val oportunidad = base.copy(
            nombre = estado.nombre.trim(),
            tipo = estado.tipo,
            descripcion = estado.descripcion.trim(),
            organizacionId = estado.organizacionId,
            responsableId = responsable,
            prioridad = estado.prioridad,
            fechaEvento = estado.fechaEvento.trim(),
            horario = estado.horario.trim(),
            comuna = estado.comuna.trim(),
            region = estado.region.trim(),
            publicoEsperado = estado.publico.trim().toInt(),
            condiciones = estado.condiciones.trim(),
            costoReferencial = if (estado.costo.isBlank()) 0 else estado.costo.trim().toInt(),
            contactoId = estado.contactoId,
            observaciones = estado.observaciones.trim(),
            fotoUri = estado.fotoUri,
            fechaActualizacion = hoy
        )

        viewModelScope.launch {
            try {
                oportunidadRepository.guardar(oportunidad)
                val texto = if (anterior != null) "Cambios guardados correctamente" else "Oportunidad registrada"
                _uiState.update { it.copy(guardada = true, mensaje = texto, mensajeEsError = false) }
            } catch (e: Exception) {
                e.printStackTrace()   // el detalle del error queda en el Logcat
                // Ej.: servidor apagado, o 409 si la oportunidad está descartada
                _uiState.update { it.copy(mensaje = "No se pudo guardar. Intenta nuevamente.", mensajeEsError = true) }
            }
        }
    }
}
