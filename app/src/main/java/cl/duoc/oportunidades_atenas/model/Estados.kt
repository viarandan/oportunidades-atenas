package cl.duoc.oportunidades_atenas.model

// Valores fijos que se guardan como texto en la base de datos.
// Usamos "object" (una sola instancia) para no escribir el texto a mano cada vez.

object Perfil {
    const val EJECUTIVO = "EJECUTIVO"     // integrante del equipo comercial
    const val SUPERVISOR = "SUPERVISOR"   // responsable del equipo comercial
}

// Estados principales de una oportunidad (los del caso)
object EstadoOportunidad {
    const val IDENTIFICADA = "Evento identificado"
    const val CONTACTO_PENDIENTE = "Contacto pendiente"
    const val CONTACTO_REALIZADO = "Contacto realizado"
    const val PROPUESTA_ENVIADA = "Propuesta enviada"
    const val EN_ESPERA = "En espera de respuesta"
    const val CONFIRMADA = "Participación confirmada"
    const val DESCARTADA = "Oportunidad descartada"

    // Estados finales (del caso, "para mejorar la trazabilidad"):
    // solo se llega a ellos registrando el resultado de una participación confirmada
    const val REALIZADA = "Activación realizada"
    const val CANCELADA = "Activación cancelada"

    // Los que se eligen en "Cambiar estado"
    val gestion = listOf(
        IDENTIFICADA, CONTACTO_PENDIENTE, CONTACTO_REALIZADO,
        PROPUESTA_ENVIADA, EN_ESPERA, CONFIRMADA, DESCARTADA
    )

    val finales = listOf(REALIZADA, CANCELADA)

    // Todos (para los filtros)
    val todos = gestion + finales
}

// Evaluación general del resultado de una activación
object Evaluacion {
    val todas = listOf("Excelente", "Buena", "Regular", "Deficiente")
}

object Prioridad {
    const val ALTA = "Alta"
    const val MEDIA = "Media"
    const val BAJA = "Baja"

    val todas = listOf(ALTA, MEDIA, BAJA)
}

object TipoOportunidad {
    val todos = listOf(
        "Evento corporativo", "Feria empresarial", "Actividad municipal",
        "Jornada de beneficios", "Feria institucional", "Actividad de trabajadores",
        "Activación comercial", "Otra instancia relevante"
    )
}

object TipoOrganizacion {
    val todos = listOf(
        "Empresa", "Municipalidad", "Institución pública",
        "Institución privada", "Organizador de eventos", "Centro comercial",
        "Asociación", "Otra entidad"
    )
}

object AreaContacto {
    val todas = listOf(
        "Eventos", "Activaciones", "Marketing", "Comunicaciones",
        "Recursos Humanos", "Bienestar", "Beneficios", "Administración"
    )
}

object TipoAccion {
    const val CAMBIO_ESTADO = "Cambio de estado"            // se registra solo al cambiar el estado
    const val RESULTADO = "Resultado de la activación"      // se registra solo al registrar el resultado

    // Tipos de acción del caso
    val todos = listOf(
        "Investigación inicial", "Búsqueda de contacto", "Primer contacto", "Envío de presentación",
        "Envío de propuesta", "Solicitud de antecedentes", "Reunión", "Llamada",
        "Seguimiento", "Recepción de respuesta", "Confirmación", "Cierre"
    )
}
