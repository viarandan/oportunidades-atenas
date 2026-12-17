package cl.duoc.oportunidades_atenas.fakes

import cl.duoc.oportunidades_atenas.data.remote.OportunidadApi
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.model.EstadoRequest
import cl.duoc.oportunidades_atenas.model.Oportunidad
import cl.duoc.oportunidades_atenas.model.ResultadoRequest
import cl.duoc.oportunidades_atenas.model.Seguimiento
import cl.duoc.oportunidades_atenas.model.TipoAccion
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.io.IOException

// "Microservicio falso": responde como el backend, pero con una lista en memoria.
// Así las pruebas no necesitan Spring Boot ni internet.
// Recibe el historial falso porque, igual que el backend, el cambio de estado queda registrado ahí.
class FakeOportunidadApi(
    iniciales: List<Oportunidad>,
    private val historial: FakeSeguimientoApi
) : OportunidadApi {

    val oportunidades = iniciales.toMutableList()

    var sinConexion = false     // true = simula que el servidor está apagado (IOException)
    var rechazar = false        // true = simula que el servidor responde 409 (regla de negocio)

    private fun revisarConexion() {
        if (sinConexion) throw IOException("No se pudo conectar con el servidor")
    }

    private fun <T> respuestaError(codigo: Int): Response<T> {
        return Response.error(codigo, "{\"error\":\"Regla de negocio\"}".toResponseBody(null))
    }

    private fun posicion(id: Int): Int {
        return oportunidades.indexOfFirst { it.id == id }
    }

    override suspend fun listar(responsableId: Int?): List<Oportunidad> {
        revisarConexion()
        return oportunidades
            .filter { responsableId == null || it.responsableId == responsableId }
            .sortedByDescending { it.id }
    }

    override suspend fun buscar(id: Int): Oportunidad {
        revisarConexion()
        return oportunidades.first { it.id == id }
    }

    override suspend fun crear(oportunidad: Oportunidad): Response<Oportunidad> {
        revisarConexion()
        if (rechazar) return respuestaError(409)
        // Igual que el backend: el estado inicial siempre es "Evento identificado"
        val nueva = oportunidad.copy(
            id = (oportunidades.maxOfOrNull { it.id } ?: 0) + 1,
            estado = EstadoOportunidad.IDENTIFICADA
        )
        oportunidades.add(nueva)
        return Response.success(nueva)
    }

    override suspend fun actualizar(id: Int, oportunidad: Oportunidad): Response<Oportunidad> {
        revisarConexion()
        val i = posicion(id)
        if (rechazar || oportunidades[i].estado == EstadoOportunidad.DESCARTADA) return respuestaError(409)
        // Igual que el backend: no cambia el estado (eso se hace con /estado)
        oportunidades[i] = oportunidad.copy(id = id, estado = oportunidades[i].estado)
        return Response.success(oportunidades[i])
    }

    override suspend fun cambiarEstado(id: Int, datos: EstadoRequest): Response<Oportunidad> {
        revisarConexion()
        val i = posicion(id)
        val anterior = oportunidades[i].estado
        if (rechazar || datos.estado == anterior || datos.estado !in EstadoOportunidad.todos) {
            return respuestaError(409)
        }
        oportunidades[i] = oportunidades[i].copy(estado = datos.estado)
        historial.seguimientos.add(
            Seguimiento(
                id = (historial.seguimientos.maxOfOrNull { it.id } ?: 0) + 1,
                oportunidadId = id,
                usuarioId = datos.usuarioId,
                tipoAccion = TipoAccion.CAMBIO_ESTADO,
                fecha = "24/11/2026",
                resultado = "$anterior → ${datos.estado}"
            )
        )
        return Response.success(oportunidades[i])
    }

    override suspend fun registrarResultado(id: Int, datos: ResultadoRequest): Response<Oportunidad> {
        revisarConexion()
        val i = posicion(id)
        val anterior = oportunidades[i].estado
        // Igual que el backend: solo una participación confirmada (o una ya cerrada con resultado)
        val puede = anterior == EstadoOportunidad.CONFIRMADA || anterior in EstadoOportunidad.finales
        if (rechazar || !puede) return respuestaError(409)
        oportunidades[i] = oportunidades[i].copy(
            estado = datos.estadoFinal,
            fechaRealizacion = datos.fechaRealizacion,
            asistentes = datos.asistentes,
            contactosGenerados = datos.contactosGenerados,
            interesados = datos.interesados,
            inscripciones = datos.inscripciones,
            evaluacion = datos.evaluacion,
            aprendizajes = datos.aprendizajes
        )
        historial.seguimientos.add(
            Seguimiento(
                id = (historial.seguimientos.maxOfOrNull { it.id } ?: 0) + 1,
                oportunidadId = id,
                usuarioId = datos.usuarioId,
                tipoAccion = TipoAccion.RESULTADO,
                fecha = "24/11/2026",
                resultado = "$anterior → ${datos.estadoFinal}"
            )
        )
        return Response.success(oportunidades[i])
    }

    override suspend fun eliminar(id: Int): Response<Void> {
        revisarConexion()
        val i = posicion(id)
        if (i == -1) return respuestaError(404)
        oportunidades.removeAt(i)
        historial.seguimientos.removeAll { it.oportunidadId == id }
        return Response.success<Void>(null)
    }
}
