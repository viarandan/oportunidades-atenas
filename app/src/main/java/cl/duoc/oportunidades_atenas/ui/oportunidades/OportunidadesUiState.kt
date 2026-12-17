package cl.duoc.oportunidades_atenas.ui.oportunidades

import cl.duoc.oportunidades_atenas.model.OportunidadConNombres

data class OportunidadesUiState(
    val oportunidades: List<OportunidadConNombres> = emptyList(),

    // Filtros ("" = todos)
    val texto: String = "",
    val estado: String = "",
    val prioridad: String = "",
    val tipo: String = "",

    // Estado de la pantalla
    val cargando: Boolean = false,
    val error: String = ""
)
