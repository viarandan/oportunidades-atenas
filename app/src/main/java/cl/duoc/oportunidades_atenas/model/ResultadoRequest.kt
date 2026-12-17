package cl.duoc.oportunidades_atenas.model

// Body de PUT /oportunidades/{id}/resultado (datos FICTICIOS).
// El servidor cambia el estado a estadoFinal y lo deja en el historial.
data class ResultadoRequest(
    val estadoFinal: String,           // EstadoOportunidad.REALIZADA o CANCELADA
    val fechaRealizacion: String,      // dd/mm/aaaa
    val asistentes: Int,
    val contactosGenerados: Int,
    val interesados: Int,
    val inscripciones: Int,
    val evaluacion: String,            // Evaluacion.todas
    val aprendizajes: String,
    val usuarioId: Int
)
