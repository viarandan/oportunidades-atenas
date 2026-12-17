package cl.duoc.oportunidades_atenas.ui.formoportunidad

import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion
import cl.duoc.oportunidades_atenas.model.Usuario

data class FormOportunidadUiState(
    // 0 = oportunidad nueva; otro número = id de la que se está editando
    val oportunidadId: Int = 0,

    // Opciones para elegir
    val organizaciones: List<Organizacion> = emptyList(),
    val ejecutivos: List<Usuario> = emptyList(),      // solo los usa el supervisor
    val contactos: List<Contacto> = emptyList(),      // todos; se muestran los de la organización elegida

    // Variables del formulario
    val nombre: String = "",
    val tipo: String = "",
    val organizacionId: Int = 0,
    val contactoId: Int = 0,           // 0 = sin contacto (opcional)
    val descripcion: String = "",
    val fechaEvento: String = "",
    val horario: String = "",
    val comuna: String = "",
    val region: String = "",
    val publico: String = "",          // se escribe como texto y se valida que sea número
    val prioridad: String = "",
    val responsableId: Int = 0,
    val condiciones: String = "",
    val costo: String = "",            // costo referencial ficticio (opcional)
    val observaciones: String = "",
    val fotoUri: String = "",

    // Estados de error
    val errorNombre: Boolean = false,
    val errorTipo: Boolean = false,
    val errorOrganizacion: Boolean = false,
    val errorDescripcion: Boolean = false,
    val errorFecha: Boolean = false,
    val errorHorario: Boolean = false,
    val errorComuna: Boolean = false,
    val errorRegion: Boolean = false,
    val errorPublico: Boolean = false,
    val errorPrioridad: Boolean = false,
    val errorCosto: Boolean = false,

    // Estado de la pantalla
    val sinAcceso: Boolean = false,
    val cargando: Boolean = false,
    val guardada: Boolean = false,
    val mensaje: String = "",
    val mensajeEsError: Boolean = false
)
