package cl.duoc.oportunidades_atenas.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.oportunidades_atenas.BaseDePrueba
import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion
import cl.duoc.oportunidades_atenas.model.Perfil
import cl.duoc.oportunidades_atenas.model.Usuario
import cl.duoc.oportunidades_atenas.prueba
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Room de verdad: se prueba con una base de datos SQLite real en el emulador (no con fakes).
@RunWith(AndroidJUnit4::class)
class RoomInstrumentadoTest {

    private lateinit var base: BaseDePrueba

    @Before
    fun crearBase() {
        base = BaseDePrueba("prueba_room.db")
    }

    @After
    fun cerrarBase() {
        base.cerrar()
    }

    private fun usuario(nombre: String, correo: String, perfil: String = Perfil.EJECUTIVO) =
        Usuario(nombre = nombre, correo = correo, password = "12345678", perfil = perfil, zona = "Santiago")

    // ---------- UsuarioDao ----------

    @Test
    fun inserta_y_busca_un_usuario_por_correo() = prueba {
        val dao = base.db.usuarioDao()
        val id = dao.insertar(usuario("Ana Prueba", "ana@atenas.cl"))

        val encontrado = dao.buscarPorCorreo("ana@atenas.cl")

        assertNotNull(encontrado)
        assertEquals("Ana Prueba", encontrado?.nombre)
        assertEquals(id.toInt(), encontrado?.id)
    }

    @Test
    fun correo_que_no_existe_devuelve_null() = prueba {
        assertNull(base.db.usuarioDao().buscarPorCorreo("nadie@atenas.cl"))
    }

    @Test
    fun el_correo_no_se_puede_repetir() = prueba {
        val dao = base.db.usuarioDao()
        dao.insertar(usuario("Ana Prueba", "ana@atenas.cl"))

        var fallo = false
        try {
            dao.insertar(usuario("Otra Ana", "ana@atenas.cl"))
        } catch (e: Exception) {
            fallo = true      // el índice único de "correo" rechaza el duplicado
        }

        assertTrue(fallo)
        assertEquals(1, dao.contar())
    }

    @Test
    fun obtiene_solo_ejecutivos_ordenados_por_nombre() = prueba {
        val dao = base.db.usuarioDao()
        dao.insertar(usuario("Zoe Prueba", "zoe@atenas.cl"))
        dao.insertar(usuario("Ana Prueba", "ana@atenas.cl"))
        dao.insertar(usuario("Sara Jefa", "sara@atenas.cl", Perfil.SUPERVISOR))

        val ejecutivos = dao.obtenerEjecutivos().map { it.nombre }

        assertEquals(listOf("Ana Prueba", "Zoe Prueba"), ejecutivos)
    }

    @Test
    fun busca_un_usuario_por_id() = prueba {
        val dao = base.db.usuarioDao()
        val id = dao.insertar(usuario("Ana Prueba", "ana@atenas.cl")).toInt()

        assertEquals("ana@atenas.cl", dao.obtenerPorId(id)?.correo)
        assertNull(dao.obtenerPorId(999))
    }

    // ---------- OrganizacionDao ----------

    @Test
    fun guarda_una_organizacion_con_su_contacto() = prueba {
        val dao = base.db.organizacionDao()
        val idOrganizacion = dao.insertarOrganizacion(
            Organizacion(nombre = "Empresa Demo", tipo = "Empresa", comuna = "Las Condes", region = "Metropolitana")
        ).toInt()
        dao.insertarContacto(
            Contacto(
                organizacionId = idOrganizacion, nombre = "Paula Demo", cargo = "Encargada",
                area = "Eventos", correo = "paula@demo.cl", telefono = "+56911111111"
            )
        )

        val contactos = dao.obtenerContactos()

        assertEquals(1, contactos.size)
        assertEquals(idOrganizacion, contactos[0].organizacionId)
        assertEquals("Empresa Demo", dao.obtenerPorId(idOrganizacion)?.nombre)
    }

    @Test
    fun un_contacto_de_una_organizacion_inexistente_es_rechazado() = prueba {
        val dao = base.db.organizacionDao()

        var fallo = false
        try {
            dao.insertarContacto(
                Contacto(
                    organizacionId = 999, nombre = "Sin Dueño", cargo = "Nadie",
                    area = "Eventos", correo = "x@demo.cl", telefono = "+56911111111"
                )
            )
        } catch (e: Exception) {
            fallo = true      // la clave foránea contactos.organizacionId lo impide
        }

        assertTrue(fallo)
        assertEquals(0, dao.obtenerContactos().size)
    }

    @Test
    fun cuenta_las_organizaciones_con_un_nombre() = prueba {
        val dao = base.db.organizacionDao()
        dao.insertarOrganizacion(Organizacion(nombre = "Empresa Demo", tipo = "Empresa", comuna = "Las Condes", region = "Metropolitana"))

        assertEquals(1, dao.contarConNombre("Empresa Demo"))
        assertEquals(0, dao.contarConNombre("Otra Empresa"))
    }

    // ---------- Datos de prueba y repositorios (Room + lógica juntos) ----------

    @Test
    fun carga_los_datos_ficticios_la_primera_vez() = prueba {
        base.usuarioRepository.prepararDatos()

        assertEquals(6, base.db.usuarioDao().contar())
        assertEquals(4, base.organizacionRepository.obtenerOrganizaciones().size)
        assertEquals(3, base.organizacionRepository.obtenerContactos().size)
    }

    @Test
    fun cargar_los_datos_dos_veces_no_los_duplica() = prueba {
        base.usuarioRepository.prepararDatos()
        base.usuarioRepository.prepararDatos()

        assertEquals(6, base.db.usuarioDao().contar())
        assertEquals(4, base.organizacionRepository.obtenerOrganizaciones().size)
    }

    @Test
    fun el_login_encuentra_el_correo_aunque_venga_con_mayusculas_y_espacios() = prueba {
        base.usuarioRepository.prepararDatos()

        val usuario = base.usuarioRepository.buscarPorCorreo("  DIEGO.SOTO@atenas.cl ")

        assertNotNull(usuario)
        assertEquals("Diego Soto", usuario?.nombre)
    }

    @Test
    fun los_ejecutivos_de_los_datos_ficticios_son_cuatro_y_ordenados() = prueba {
        base.usuarioRepository.prepararDatos()

        val nombres = base.usuarioRepository.obtenerEjecutivos().map { it.nombre }

        assertEquals(
            listOf("Diego Soto", "Fernanda Castillo", "Ignacio Vera", "Valentina Muñoz"),
            nombres
        )
    }

    @Test
    fun existe_detecta_una_organizacion_repetida() = prueba {
        base.usuarioRepository.prepararDatos()

        assertTrue(base.organizacionRepository.existe("Expo Pyme Chile"))
        assertTrue(base.organizacionRepository.existe("  Expo Pyme Chile  "))
        assertFalse(base.organizacionRepository.existe("Empresa Que No Existe"))
    }
}
