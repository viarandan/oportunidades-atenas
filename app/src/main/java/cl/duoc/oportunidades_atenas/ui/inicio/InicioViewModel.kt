package cl.duoc.oportunidades_atenas.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.OportunidadRepository
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.model.Oportunidad
import cl.duoc.oportunidades_atenas.model.OportunidadConNombres
import cl.duoc.oportunidades_atenas.model.Perfil
import cl.duoc.oportunidades_atenas.util.ERROR_CONEXION
import cl.duoc.oportunidades_atenas.util.Indicadores
import cl.duoc.oportunidades_atenas.util.calcularIndicadores
import cl.duoc.oportunidades_atenas.util.eventosProximos
import cl.duoc.oportunidades_atenas.util.fechaDeHoy
import cl.duoc.oportunidades_atenas.util.propuestasSinRespuesta
import cl.duoc.oportunidades_atenas.util.resultadosPendientes
import cl.duoc.oportunidades_atenas.util.seguimientosAtrasados
import cl.duoc.oportunidades_atenas.util.sinContacto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Inicio (dashboard): perfil, indicadores y alertas internas
class InicioViewModel(
    private val repository: OportunidadRepository = Dependencias.oportunidadRepository
) : ViewModel() {

    val usuario = Sesion.usuario
    val hoy = fechaDeHoy()

    private val _uiState = MutableStateFlow(InicioUiState())
    val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()

    // La pantalla lo llama cada vez que se muestra (ON_RESUME), así ve los cambios del servidor.
    // El supervisor ve todo el equipo; el ejecutivo solo lo que tiene asignado.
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

    fun nombrePerfil(): String {
        return if (usuario?.perfil == Perfil.SUPERVISOR) "Supervisor comercial" else "Ejecutivo comercial"
    }

    // ---------- Cálculos (los hace util/Alertas.kt) ----------
    // .map { it.oportunidad } saca la Oportunidad de cada OportunidadConNombres
    fun indicadores(lista: List<OportunidadConNombres>): Indicadores {
        return calcularIndicadores(lista.map { it.oportunidad })
    }

    fun proximos(lista: List<OportunidadConNombres>): List<Oportunidad> {
        return eventosProximos(lista.map { it.oportunidad }, hoy)
    }

    fun atrasados(lista: List<OportunidadConNombres>): List<Oportunidad> {
        return seguimientosAtrasados(lista.map { it.oportunidad }, hoy)
    }

    fun sinContactar(lista: List<OportunidadConNombres>): List<Oportunidad> {
        return sinContacto(lista.map { it.oportunidad })
    }

    fun sinRespuesta(lista: List<OportunidadConNombres>): List<Oportunidad> {
        return propuestasSinRespuesta(lista.map { it.oportunidad })
    }

    fun sinResultado(lista: List<OportunidadConNombres>): List<Oportunidad> {
        return resultadosPendientes(lista.map { it.oportunidad }, hoy)
    }

    fun seleccionar(id: Int) {
        Sesion.oportunidadSeleccionada = id
    }

    fun cerrarSesion() {
        Sesion.cerrar()
    }
}
