package cl.duoc.oportunidades_atenas.model

// Estas clases NO son tablas. Juntan los datos del microservicio con los NOMBRES que están en Room.
// Las arma OportunidadRepository.

// Oportunidad + nombre de la organización + nombre del responsable + su contacto (si tiene)
data class OportunidadConNombres(
    val oportunidad: Oportunidad,
    val organizacion: String,
    val responsable: String,
    val contacto: Contacto? = null
)

// Seguimiento + nombre de quién lo registró
data class SeguimientoConUsuario(
    val seguimiento: Seguimiento,
    val usuario: String
)
