package cl.duoc.oportunidades_atenas.model

// Oportunidad de activación: un evento de una organización en el que la agencia podría participar.
// Ya NO es una tabla de Room: se guarda en el MICROSERVICIO (Spring Boot + MySQL)
// y llega a la app como JSON por Retrofit (Gson lo convierte en este data class).
// organizacionId y responsableId apuntan a las tablas que siguen en Room.
data class Oportunidad(
    val id: Int = 0,                   // 0 = todavía no existe en el servidor
    val nombre: String,
    val tipo: String,                  // TipoOportunidad
    val descripcion: String,
    val organizacionId: Int,
    val responsableId: Int,            // ejecutivo a cargo
    val prioridad: String,             // Prioridad
    val estado: String = EstadoOportunidad.IDENTIFICADA,
    val fechaDeteccion: String,        // dd/mm/aaaa
    val fechaEvento: String,           // dd/mm/aaaa
    val horario: String,               // ej: "10:00 a 18:00"
    val comuna: String,
    val region: String,
    val publicoEsperado: Int,          // cantidad estimada de asistentes
    val condiciones: String = "",      // condiciones de participación
    val costoReferencial: Int = 0,     // costo FICTICIO en pesos (0 = sin costo)
    val contactoId: Int = 0,           // contacto (Room) con quien se gestiona; 0 = sin contacto
    val fotoUri: String = "",          // foto del afiche o del lugar (cámara o galería)
    val fechaProximaAccion: String = "",
    val observaciones: String = "",
    val fechaActualizacion: String = "",

    // Resultado de la activación ("" en fechaRealizacion = todavía no se registra)
    val fechaRealizacion: String = "",
    val asistentes: Int = 0,
    val contactosGenerados: Int = 0,
    val interesados: Int = 0,
    val inscripciones: Int = 0,
    val evaluacion: String = "",
    val aprendizajes: String = ""
)
