package cl.duoc.oportunidades_atenas.util

import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.model.Oportunidad
import cl.duoc.oportunidades_atenas.model.OportunidadConNombres

// Indicadores del inicio (dashboard)
data class Indicadores(
    val total: Int,
    val enGestion: Int,
    val confirmadas: Int,
    val realizadas: Int,
    val descartadas: Int        // descartadas o activaciones canceladas
)

fun calcularIndicadores(lista: List<Oportunidad>): Indicadores {
    val confirmadas = lista.count { it.estado == EstadoOportunidad.CONFIRMADA }
    val realizadas = lista.count { it.estado == EstadoOportunidad.REALIZADA }
    val descartadas = lista.count {
        it.estado == EstadoOportunidad.DESCARTADA || it.estado == EstadoOportunidad.CANCELADA
    }
    return Indicadores(
        total = lista.size,
        enGestion = lista.size - confirmadas - realizadas - descartadas,
        confirmadas = confirmadas,
        realizadas = realizadas,
        descartadas = descartadas
    )
}

// Cerrada = descartada o con su resultado registrado: ya no se edita ni recibe acciones
fun estaCerrada(oportunidad: Oportunidad): Boolean {
    return oportunidad.estado == EstadoOportunidad.DESCARTADA ||
            oportunidad.estado in EstadoOportunidad.finales
}

// Terminada = ya no necesita seguimiento comercial (confirmada o cerrada)
fun estaTerminada(oportunidad: Oportunidad): Boolean {
    return oportunidad.estado == EstadoOportunidad.CONFIRMADA || estaCerrada(oportunidad)
}

// El resultado se registra para una participación confirmada (o se corrige si ya estaba)
fun puedeRegistrarResultado(oportunidad: Oportunidad): Boolean {
    return oportunidad.estado == EstadoOportunidad.CONFIRMADA ||
            oportunidad.estado in EstadoOportunidad.finales
}

// ---------- Alertas internas (recordatorios) ----------

// Eventos que ocurren en los próximos 7 días (sin contar los cerrados)
fun eventosProximos(lista: List<Oportunidad>, hoy: String): List<Oportunidad> {
    return lista.filter {
        !estaCerrada(it) && diasHasta(it.fechaEvento, hoy) in 0..7
    }
}

// Participación confirmada cuyo evento ya pasó: falta registrar el resultado
fun resultadosPendientes(lista: List<Oportunidad>, hoy: String): List<Oportunidad> {
    return lista.filter {
        it.estado == EstadoOportunidad.CONFIRMADA && diasHasta(it.fechaEvento, hoy) < 0
    }
}

// La fecha de la próxima acción ya pasó y la oportunidad sigue abierta
fun seguimientosAtrasados(lista: List<Oportunidad>, hoy: String): List<Oportunidad> {
    return lista.filter {
        !estaTerminada(it) && it.fechaProximaAccion.isNotBlank() &&
                fechaComoNumero(it.fechaProximaAccion) < fechaComoNumero(hoy)
    }
}

// Todavía nadie se contactó con la organización
fun sinContacto(lista: List<Oportunidad>): List<Oportunidad> {
    return lista.filter {
        it.estado == EstadoOportunidad.IDENTIFICADA || it.estado == EstadoOportunidad.CONTACTO_PENDIENTE
    }
}

// Se envió la propuesta y se espera respuesta
fun propuestasSinRespuesta(lista: List<Oportunidad>): List<Oportunidad> {
    return lista.filter {
        it.estado == EstadoOportunidad.PROPUESTA_ENVIADA || it.estado == EstadoOportunidad.EN_ESPERA
    }
}

// ---------- Búsqueda y filtros ----------
// Texto vacío o filtro vacío = no filtrar por eso
fun filtrarOportunidades(
    lista: List<OportunidadConNombres>,
    texto: String,
    estado: String,
    prioridad: String,
    tipo: String = ""
): List<OportunidadConNombres> {
    val buscar = texto.trim()
    return lista.filter { item ->
        val op = item.oportunidad
        val coincideTexto = buscar.isBlank() ||
                op.nombre.contains(buscar, ignoreCase = true) ||
                item.organizacion.contains(buscar, ignoreCase = true) ||
                op.comuna.contains(buscar, ignoreCase = true) ||
                op.region.contains(buscar, ignoreCase = true) ||
                op.tipo.contains(buscar, ignoreCase = true) ||
                item.responsable.contains(buscar, ignoreCase = true) ||
                op.fechaEvento.contains(buscar)
        coincideTexto &&
                (estado.isBlank() || op.estado == estado) &&
                (prioridad.isBlank() || op.prioridad == prioridad) &&
                (tipo.isBlank() || op.tipo == tipo)
    }
}
