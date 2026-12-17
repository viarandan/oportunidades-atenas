package cl.duoc.oportunidades_atenas.ui.formorganizacion

data class FormOrganizacionUiState(
    // Variables
    val nombre: String = "",
    val tipo: String = "",
    val comuna: String = "",
    val region: String = "",

    // Estados de error
    val errorNombre: Boolean = false,
    val errorTipo: Boolean = false,
    val errorComuna: Boolean = false,
    val errorRegion: Boolean = false,
    val errorRepetida: Boolean = false,

    // Estado de la pantalla
    val guardada: Boolean = false,
    val mensaje: String = "",
    val mensajeEsError: Boolean = false
)
