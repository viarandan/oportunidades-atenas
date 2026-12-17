package cl.duoc.oportunidades_atenas.data

import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion
import cl.duoc.oportunidades_atenas.model.Perfil
import cl.duoc.oportunidades_atenas.model.Usuario
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// PRUEBA INSTRUMENTADA: corre en el emulador con la base Room REAL.
// Se usa una base "en memoria": se crea para cada prueba y se borra al terminar,
// así no toca los datos de la app.
@RunWith(AndroidJUnit4::class)
class BaseDeDatosTest {

    private lateinit var db: AppDatabase
    private lateinit var usuarioDao: UsuarioDao
    private lateinit var organizacionDao: OrganizacionDao

    @Before
    fun crearBase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        usuarioDao = db.usuarioDao()
        organizacionDao = db.organizacionDao()
    }

    @After
    fun cerrarBase() {
        db.close()
    }

    @Test
    fun insertar_y_buscar_usuario_por_correo() = runBlocking {
        // Arrange
        val usuario = Usuario(
            nombre = "Usuario Prueba", correo = "prueba@atenas.cl", password = "12345678",
            perfil = Perfil.EJECUTIVO, zona = "Santiago"
        )

        // Act
        usuarioDao.insertar(usuario)
        val encontrado = usuarioDao.buscarPorCorreo("prueba@atenas.cl")

        // Assert
        assertNotNull(encontrado)
        assertEquals("Usuario Prueba", encontrado?.nombre)
    }

    @Test
    fun correo_que_no_existe_devuelve_null() = runBlocking {
        assertNull(usuarioDao.buscarPorCorreo("nadie@atenas.cl"))
    }

    @Test
    fun datos_de_prueba_se_cargan_una_sola_vez() = runBlocking {
        DatosDePrueba.cargarSiEstaVacia(usuarioDao, organizacionDao)
        val despuesDeLaPrimera = usuarioDao.contar()

        DatosDePrueba.cargarSiEstaVacia(usuarioDao, organizacionDao)   // segunda vez: no debe duplicar

        assertEquals(6, despuesDeLaPrimera)
        assertEquals(6, usuarioDao.contar())
        assertNotNull(usuarioDao.buscarPorCorreo("camila.rojas@atenas.cl"))
    }

    @Test
    fun solo_lista_ejecutivos() = runBlocking {
        DatosDePrueba.cargarSiEstaVacia(usuarioDao, organizacionDao)

        val ejecutivos = usuarioDao.obtenerEjecutivos()

        assertTrue(ejecutivos.isNotEmpty())
        assertTrue(ejecutivos.all { it.perfil == Perfil.EJECUTIVO })
    }

    @Test
    fun insertar_organizacion_y_su_contacto() = runBlocking {
        val id = organizacionDao.insertarOrganizacion(
            Organizacion(nombre = "Club Prueba", tipo = "Empresa", comuna = "Santiago", region = "Metropolitana")
        ).toInt()

        organizacionDao.insertarContacto(
            Contacto(organizacionId = id, nombre = "Ana Prueba", cargo = "Jefa", area = "Eventos",
                correo = "ana@club.cl", telefono = "+56944444444")
        )

        assertEquals("Club Prueba", organizacionDao.obtenerPorId(id)?.nombre)
        assertEquals(1, organizacionDao.contarConNombre("Club Prueba"))
        assertEquals("Ana Prueba", organizacionDao.obtenerContactos().first().nombre)
    }

    @Test
    fun contacto_con_organizacion_inexistente_es_rechazado() = runBlocking {
        // organizacionId es CLAVE FORÁNEA: no se puede guardar un contacto de una organización que no existe
        var fallo = false
        try {
            organizacionDao.insertarContacto(
                Contacto(organizacionId = 999, nombre = "Sin Org", cargo = "X", area = "Eventos",
                    correo = "x@x.cl", telefono = "+56900000000")
            )
        } catch (e: Exception) {
            fallo = true
        }
        assertTrue(fallo)
    }
}
