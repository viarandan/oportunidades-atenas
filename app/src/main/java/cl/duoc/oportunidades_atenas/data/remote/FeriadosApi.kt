package cl.duoc.oportunidades_atenas.data.remote

import cl.duoc.oportunidades_atenas.model.Feriado
import retrofit2.http.GET
import retrofit2.http.Path

// API EXTERNA Nager.Date: https://date.nager.at/api/v3/PublicHolidays/2026/CL
// Solo se LEE (GET). No guarda nada en Room ni en el microservicio.
interface FeriadosApi {

    @GET("api/v3/PublicHolidays/{anio}/CL")
    suspend fun feriadosDeChile(@Path("anio") anio: Int): List<Feriado>
}
