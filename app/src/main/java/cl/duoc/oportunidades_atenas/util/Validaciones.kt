package cl.duoc.oportunidades_atenas.util

// Reglas de validación. Igual que en clases: cada función devuelve Boolean (true = válido).
// No saben nada de la pantalla: solo responden preguntas.

// ---------- Login y contactos ----------
fun validarCorreo(correo: String): Boolean {
    val limpio = correo.trim()
    return limpio.isNotBlank() &&
            limpio.contains("@") &&
            limpio.contains(".") &&
            !limpio.contains(" ")
}

fun validarPassword(password: String): Boolean {
    return password.length >= 8
}

// Teléfono chileno ficticio: +569 seguido de 8 dígitos (ej: +56912345678)
fun validarTelefono(telefono: String): Boolean {
    val limpio = telefono.trim().replace(" ", "")
    return limpio.length == 12 &&
            limpio.startsWith("+569") &&
            limpio.substring(1).all { it.isDigit() }
}

// ---------- Textos ----------
fun validarTexto(texto: String): Boolean {
    return texto.isNotBlank()
}

fun validarNombre(nombre: String): Boolean {
    return nombre.trim().length in 3..60
}

// ---------- Números ----------
// Público esperado: un número entero entre 1 y 1.000.000
fun validarPublico(texto: String): Boolean {
    val numero = texto.trim().toIntOrNull()
    return numero != null && numero in 1..1000000
}

// Cantidades del resultado (asistentes, contactos, inscripciones): número entero de 0 a 1.000.000
fun validarCantidad(texto: String): Boolean {
    val numero = texto.trim().toIntOrNull()
    return numero != null && numero in 0..1000000
}

// Costo referencial FICTICIO (opcional): vacío = sin costo; si se escribe, de 0 a 100.000.000
fun validarCosto(texto: String): Boolean {
    if (texto.isBlank()) return true
    val numero = texto.trim().toIntOrNull()
    return numero != null && numero in 0..100000000
}

// ---------- Fechas (formato dd/mm/aaaa) ----------
fun validarFecha(fecha: String): Boolean {
    val partes = fecha.trim().split("/")
    if (partes.size != 3) return false
    if (partes[0].length != 2 || partes[1].length != 2 || partes[2].length != 4) return false

    val dia = partes[0].toIntOrNull() ?: return false
    val mes = partes[1].toIntOrNull() ?: return false
    val anio = partes[2].toIntOrNull() ?: return false

    if (anio < 2020 || anio > 2100) return false
    if (mes < 1 || mes > 12) return false
    return dia in 1..diasDelMes(mes, anio)
}

// La próxima acción no puede quedar en el pasado
fun fechaNoPasada(fecha: String, hoy: String): Boolean {
    return fechaComoNumero(fecha) >= fechaComoNumero(hoy)
}

// Una acción ya realizada no puede tener fecha futura
fun fechaNoFutura(fecha: String, hoy: String): Boolean {
    return fechaComoNumero(fecha) <= fechaComoNumero(hoy)
}
