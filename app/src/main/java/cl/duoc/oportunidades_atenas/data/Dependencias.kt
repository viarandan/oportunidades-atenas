package cl.duoc.oportunidades_atenas.data

import android.content.Context
import cl.duoc.oportunidades_atenas.data.remote.RetrofitClient

// Crea los repositorios UNA sola vez para toda la app.
// MainActivity llama a iniciar() al abrir la app (Room necesita el Context).
// Los ViewModel los reciben como parámetro con valor por defecto:
//   class LoginViewModel(private val repository: UsuarioRepository = Dependencias.usuarioRepository)
// Así, en las pruebas unitarias se les puede pasar un repositorio con datos falsos.
object Dependencias {

    private lateinit var database: AppDatabase

    fun iniciar(context: Context) {
        database = AppDatabase.getInstance(context)
    }

    // Room (datos locales)
    val usuarioRepository: UsuarioRepository by lazy {
        UsuarioRepository(database.usuarioDao(), database.organizacionDao())
    }

    val organizacionRepository: OrganizacionRepository by lazy {
        OrganizacionRepository(database.organizacionDao())
    }

    // Microservicio (Retrofit) + Room para los nombres
    val oportunidadRepository: OportunidadRepository by lazy {
        OportunidadRepository(
            RetrofitClient.oportunidadApi,
            RetrofitClient.seguimientoApi,
            database.usuarioDao(),
            database.organizacionDao()
        )
    }
}
