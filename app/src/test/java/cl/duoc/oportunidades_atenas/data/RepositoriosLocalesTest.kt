package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.fakes.FakeOrganizacionDao
import cl.duoc.oportunidades_atenas.fakes.FakeUsuarioDao
import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Repositorios que siguen en Room: usuarios (login), organizaciones y contactos
class RepositoriosLocalesTest {

    private val escenario = Escenario()

    @Test
    fun datos_de_prueba_se_cargan_una_sola_vez() = runTest {
        val usuarioDao = FakeUsuarioDao()
        val organizacionDao = FakeOrganizacionDao()
        val repository = UsuarioRepository(usuarioDao, organizacionDao)

        repository.prepararDatos()
        repository.prepararDatos()

        assertEquals(6, usuarioDao.usuarios.size)
        assertEquals(4, organizacionDao.organizaciones.size)
        assertEquals(3, organizacionDao.contactos.size)
    }

    @Test
    fun buscar_por_correo_sin_mayusculas_ni_espacios() = runTest {
        val usuario = escenario.usuarioRepository.buscarPorCorreo("  Diego.Soto@Atenas.cl ")
        assertEquals("Diego Soto", usuario?.nombre)
        assertNull(escenario.usuarioRepository.buscarPorCorreo("nadie@atenas.cl"))
    }

    @Test
    fun ejecutivos_ordenados_por_nombre() = runTest {
        val ejecutivos = escenario.usuarioRepository.obtenerEjecutivos()
        assertEquals(listOf("Diego Soto", "Fernanda Castillo", "Ignacio Vera", "Valentina Muñoz"), ejecutivos.map { it.nombre })
    }

    @Test
    fun organizaciones_y_contactos() = runTest {
        val repository = escenario.organizacionRepository

        repository.guardarOrganizacion(Organizacion(nombre = "Club Deportivo Ficticio", tipo = "Institución privada", comuna = "Maipú", region = "Metropolitana"))
        repository.guardarContacto(Contacto(organizacionId = 5, nombre = "Ana Prueba", cargo = "Jefa", area = "Eventos", correo = "ana@club.cl", telefono = "+56944444444"))

        assertEquals(5, repository.obtenerOrganizaciones().size)
        assertEquals(4, repository.obtenerContactos().size)
        assertTrue(repository.existe(" Club Deportivo Ficticio "))
        assertFalse(repository.existe("Otra"))
    }
}
