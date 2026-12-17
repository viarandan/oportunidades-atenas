package cl.duoc.oportunidades_atenas

import android.content.Context
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.room3.Room
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.oportunidades_atenas.data.AppDatabase
import cl.duoc.oportunidades_atenas.data.OrganizacionRepository
import cl.duoc.oportunidades_atenas.data.UsuarioRepository
import kotlinx.coroutines.runBlocking

// Base de datos Room REAL (en el emulador) pero con otro nombre, para no tocar los datos de la app.
// Cada prueba la crea vacía y la borra al terminar.
class BaseDePrueba(private val nombre: String) {

    private val contexto: Context = InstrumentationRegistry.getInstrumentation().targetContext
    val db: AppDatabase

    init {
        contexto.deleteDatabase(nombre)
        db = Room.databaseBuilder(contexto, AppDatabase::class.java, nombre).build()
    }

    val usuarioRepository = UsuarioRepository(db.usuarioDao(), db.organizacionDao())
    val organizacionRepository = OrganizacionRepository(db.organizacionDao())

    fun cerrar() {
        db.close()
        contexto.deleteDatabase(nombre)
    }
}

// Las pantallas usan LazyColumn: lo que está fuera de la pantalla no existe hasta que se baja.
// Esta función baja la lista hasta el texto indicado antes de tocarlo o revisarlo.
fun SemanticsNodeInteractionsProvider.desplazarHasta(texto: String) {
    onNode(hasScrollToNodeAction()).performScrollToNode(hasText(texto))
}

// Para ejecutar funciones suspend (las del DAO) dentro de una prueba
fun prueba(bloque: suspend () -> Unit) {
    runBlocking { bloque() }
}
