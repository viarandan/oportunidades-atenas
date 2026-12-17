package cl.duoc.oportunidades_atenas.ui.resultado

data class ResultadoUiState(
    val nombreOportunidad: String = "",

    // Variables del formulario (las cantidades se escriben como texto y se validan)
    val estadoFinal: String = "",
    val fechaRealizacion: String = "",
    val asistentes: String = "",
    val contactos: String = "",
    val interesados: String = "",
    val inscripciones: String = "",
    val evaluacion: String = "",
    val aprendizajes: String = "",

    // Estados de error ("" = sin error; si no, el mensaje)
    val errorEstadoFinal: Boolean = false,
    val errorFecha: String = "",
    val errorAsistentes: Boolean = false,
    val errorContactos: String = "",
    val errorInteresados: String = "",
    val errorInscripciones: String = "",
    val errorEvaluacion: Boolean = false,

    // Estado de la pantalla
    val sinAcceso: Boolean = false,
    val cargando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String = "",
    val mensajeEsError: Boolean = false
)
