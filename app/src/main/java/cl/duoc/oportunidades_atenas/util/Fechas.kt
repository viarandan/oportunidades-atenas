package cl.duoc.oportunidades_atenas.util

import cl.duoc.oportunidades_atenas.model.Feriado
import java.text.SimpleDateFormat
import java.util.Date

// Funciones de ayuda para fechas en formato dd/mm/aaaa

// Fecha de hoy, ej: "20/10/2026"
fun fechaDeHoy(): String {
    return SimpleDateFormat("dd/MM/yyyy").format(Date())
}

fun esBisiesto(anio: Int): Boolean {
    return (anio % 4 == 0 && anio % 100 != 0) || anio % 400 == 0
}

fun diasDelMes(mes: Int, anio: Int): Int {
    return when (mes) {
        2 -> if (esBisiesto(anio)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
}

// "24/10/2026" → 20261024 (sirve para comparar y ordenar fechas)
fun fechaComoNumero(fecha: String): Int {
    val partes = fecha.split("/")
    if (partes.size != 3) return 0
    val dia = partes[0].toIntOrNull() ?: 0
    val mes = partes[1].toIntOrNull() ?: 0
    val anio = partes[2].toIntOrNull() ?: 0
    return anio * 10000 + mes * 100 + dia
}

// Cuenta los días desde el 01/01/2020 hasta la fecha (sirve para restar fechas)
fun numeroDeDia(fecha: String): Int {
    val partes = fecha.split("/")
    if (partes.size != 3) return 0
    val dia = partes[0].toIntOrNull() ?: return 0
    val mes = partes[1].toIntOrNull() ?: return 0
    val anio = partes[2].toIntOrNull() ?: return 0

    var total = dia
    for (a in 2020 until anio) {
        total += if (esBisiesto(a)) 366 else 365
    }
    for (m in 1 until mes) {
        total += diasDelMes(m, anio)
    }
    return total
}

// Días que faltan desde hoy hasta la fecha (negativo = ya pasó)
fun diasHasta(fecha: String, hoy: String): Int {
    return numeroDeDia(fecha) - numeroDeDia(hoy)
}

// La API de feriados usa "aaaa-mm-dd". La pasamos a "dd/mm/aaaa" como el resto de la app.
// "2026-09-18" -> "18/09/2026"
fun fechaIsoATexto(fecha: String): String {
    val partes = fecha.split("-")
    if (partes.size != 3) return fecha
    return "${partes[2]}/${partes[1]}/${partes[0]}"
}

// ¿La fecha del evento (dd/mm/aaaa) cae en uno de los feriados?
fun esFeriado(fecha: String, feriados: List<Feriado>): Boolean {
    return feriados.any { fechaIsoATexto(it.date) == fecha.trim() }
}
