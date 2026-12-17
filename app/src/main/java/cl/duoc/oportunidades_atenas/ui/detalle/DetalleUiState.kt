package cl.duoc.oportunidades_atenas.ui.detalle

import cl.duoc.oportunidades_atenas.model.OportunidadConNombres
import cl.duoc.oportunidades_atenas.model.SeguimientoConUsuario

data class DetalleUiState(
    val oportunidad: OportunidadConNombres? = null,
    val seguimientos: List<SeguimientoConUsuario> = emptyList(),   // historial, del más nuevo al más antiguo

    // Estado de la pantalla
    val sinAcceso: Boolean = false,
    val cargando: Boolean = false,
    val error: String = "",                // no se pudo cargar desde el servidor
    val confirmarEliminar: Boolean = false, // true = se muestra "¿Eliminar?" con Sí / Cancelar
    val mensaje: String = "",              // confirmación o error de la operación
    val mensajeEsError: Boolean = false
)
