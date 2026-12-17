package cl.duoc.oportunidades_atenas.ui.organizaciones

import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion

data class OrganizacionesUiState(
    val organizaciones: List<Organizacion> = emptyList(),
    val contactos: List<Contacto> = emptyList(),
    val busqueda: String = ""
)
