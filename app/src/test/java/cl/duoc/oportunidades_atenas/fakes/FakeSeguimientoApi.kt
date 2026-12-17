package cl.duoc.oportunidades_atenas.fakes

import cl.duoc.oportunidades_atenas.data.remote.SeguimientoApi
import cl.duoc.oportunidades_atenas.model.Seguimiento
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.io.IOException

// "Microservicio falso" de seguimientos (historial), con una lista en memoria
class FakeSeguimientoApi(iniciales: List<Seguimiento>) : SeguimientoApi {

    val seguimientos = iniciales.toMutableList()

    var sinConexion = false     // true = simula que el servidor está apagado
    var rechazar = false        // true = simula un 409 (ej.: oportunidad descartada)

    override suspend fun listar(oportunidadId: Int): List<Seguimiento> {
        if (sinConexion) throw IOException("No se pudo conectar con el servidor")
        return seguimientos.filter { it.oportunidadId == oportunidadId }.sortedByDescending { it.id }
    }

    override suspend fun crear(seguimiento: Seguimiento): Response<Seguimiento> {
        if (sinConexion) throw IOException("No se pudo conectar con el servidor")
        if (rechazar) {
            return Response.error(409, "{\"error\":\"Oportunidad descartada\"}".toResponseBody(null))
        }
        val nuevo = seguimiento.copy(id = (seguimientos.maxOfOrNull { it.id } ?: 0) + 1)
        seguimientos.add(nuevo)
        return Response.success(nuevo)
    }
}
