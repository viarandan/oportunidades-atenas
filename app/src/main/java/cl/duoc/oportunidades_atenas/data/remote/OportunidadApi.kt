package cl.duoc.oportunidades_atenas.data.remote

import cl.duoc.oportunidades_atenas.model.EstadoRequest
import cl.duoc.oportunidades_atenas.model.Oportunidad
import cl.duoc.oportunidades_atenas.model.ResultadoRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoints del microservicio de oportunidades (http://10.0.2.2:8080/oportunidades)
interface OportunidadApi {

    // @Query agrega ?responsableId=2 a la URL (si es null, no se agrega)
    @GET("oportunidades")
    suspend fun listar(@Query("responsableId") responsableId: Int?): List<Oportunidad>

    @GET("oportunidades/{id}")
    suspend fun buscar(@Path("id") id: Int): Oportunidad

    @POST("oportunidades")
    suspend fun crear(@Body oportunidad: Oportunidad): Response<Oportunidad>

    @PUT("oportunidades/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body oportunidad: Oportunidad): Response<Oportunidad>

    @PUT("oportunidades/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Int, @Body datos: EstadoRequest): Response<Oportunidad>

    @PUT("oportunidades/{id}/resultado")
    suspend fun registrarResultado(@Path("id") id: Int, @Body datos: ResultadoRequest): Response<Oportunidad>

    @DELETE("oportunidades/{id}")
    suspend fun eliminar(@Path("id") id: Int): Response<Void>
}
