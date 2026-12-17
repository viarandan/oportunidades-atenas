package cl.duoc.oportunidades_atenas.navigation

// Nombres de todas las pantallas (destinos) en un solo lugar: 11 pantallas
object Rutas {
    const val LOGIN = "login"
    const val INICIO = "inicio"                          // perfil, indicadores y alertas
    const val OPORTUNIDADES = "oportunidades"            // lista, búsqueda, filtros e historial
    const val FORM_OPORTUNIDAD = "form_oportunidad"      // crear y editar (con foto)
    const val DETALLE = "detalle"                        // datos, estado e historial de gestiones
    const val SEGUIMIENTO = "seguimiento"                // registrar una acción
    const val RESULTADO = "resultado"                    // resultado de la activación
    const val ORGANIZACIONES = "organizaciones"          // organizaciones y contactos
    const val FORM_ORGANIZACION = "form_organizacion"
    const val FORM_CONTACTO = "form_contacto"
    const val ESCANEAR_QR = "escanear_qr"                // cámara: leer el QR de un afiche o invitación
}
