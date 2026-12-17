package cl.duoc.oportunidades_atenas.model

// Lo que se envía en el body de PUT /oportunidades/{id}/estado
// (los nombres deben ser iguales a los del DTO del backend)
data class EstadoRequest(
    val estado: String,
    val usuarioId: Int
)
