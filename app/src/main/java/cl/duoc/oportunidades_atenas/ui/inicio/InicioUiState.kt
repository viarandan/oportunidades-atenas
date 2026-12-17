package cl.duoc.oportunidades_atenas.ui.inicio

import cl.duoc.oportunidades_atenas.model.OportunidadConNombres

data class InicioUiState(
    // Microservicio: todas (supervisor) o solo las suyas (ejecutivo)
    val oportunidades: List<OportunidadConNombres> = emptyList(),

    // Estado de la pantalla
    val cargando: Boolean = false,
    val error: String = ""              // "" = sin error
)
