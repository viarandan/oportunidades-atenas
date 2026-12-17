package cl.duoc.oportunidades_atenas.util

// Montos en pesos chilenos para mostrar en pantalla: 150000 -> "$150.000"
fun formatearPesos(valor: Int): String {
    val digitos = valor.toString()
    val conPuntos = StringBuilder()
    for (i in digitos.indices) {
        // se pone un punto cada 3 dígitos, contando desde la derecha
        if (i > 0 && (digitos.length - i) % 3 == 0) conPuntos.append('.')
        conPuntos.append(digitos[i])
    }
    return "$" + conPuntos
}
