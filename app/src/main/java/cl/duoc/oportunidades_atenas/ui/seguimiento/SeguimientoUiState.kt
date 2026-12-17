package cl.duoc.oportunidades_atenas.ui.seguimiento

data class SeguimientoUiState(
    val nombreOportunidad: String = "",

    // Variables del formulario
    val tipoAccion: String = "",
    val fecha: String = "",
    val resultado: String = "",
    val proximaAccion: String = "",
    val fechaProxima: String = "",

    // Estados de error
    val errorTipo: Boolean = false,
    val errorFecha: String = "",          // "" = sin error; si no, el mensaje
    val errorResultado: Boolean = false,
    val errorFechaProxima: String = "",

    // Estado de la pantalla
    val sinAcceso: Boolean = false,
    val cargando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String = "",
    val mensajeEsError: Boolean = false
)
