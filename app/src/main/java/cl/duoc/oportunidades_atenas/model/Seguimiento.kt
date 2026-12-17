package cl.duoc.oportunidades_atenas.model

// Acción de seguimiento sobre una oportunidad (llamada, reunión, propuesta...).
// También guarda los cambios de estado, para tener el historial completo.
// Se guarda en el MICROSERVICIO. El nombre de quién la hizo se busca en Room con usuarioId.
data class Seguimiento(
    val id: Int = 0,
    val oportunidadId: Int,
    val usuarioId: Int,
    val tipoAccion: String,            // TipoAccion
    val fecha: String,                 // dd/mm/aaaa
    val resultado: String,
    val proximaAccion: String = "",
    val fechaProxima: String = ""
)
