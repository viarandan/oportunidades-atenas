package cl.duoc.oportunidades_atenas.ui.formcontacto

import cl.duoc.oportunidades_atenas.model.Organizacion

data class FormContactoUiState(
    val organizaciones: List<Organizacion> = emptyList(),

    // Variables
    val organizacionId: Int = 0,
    val nombre: String = "",
    val cargo: String = "",
    val area: String = "",
    val correo: String = "",
    val telefono: String = "",

    // Estados de error
    val errorOrganizacion: Boolean = false,
    val errorNombre: Boolean = false,
    val errorCargo: Boolean = false,
    val errorArea: Boolean = false,
    val errorCorreo: Boolean = false,
    val errorTelefono: Boolean = false,

    // Estado de la pantalla
    val guardado: Boolean = false,
    val mensaje: String = "",
    val mensajeEsError: Boolean = false
)
