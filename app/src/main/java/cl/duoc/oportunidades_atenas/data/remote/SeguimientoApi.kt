package cl.duoc.oportunidades_atenas.data.remote

import cl.duoc.oportunidades_atenas.model.Seguimiento
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

// Endpoints del microservicio de seguimientos (http://10.0.2.2:8080/seguimientos)
interface SeguimientoApi {

    @GET("seguimientos")
    suspend fun listar(@Query("oportunidadId") oportunidadId: Int): List<Seguimiento>

    @POST("seguimientos")
    suspend fun crear(@Body seguimiento: Seguimiento): Response<Seguimiento>
}
