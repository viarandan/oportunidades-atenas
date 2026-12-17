package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.model.ResultadoRequest
import cl.duoc.oportunidades_atenas.model.Seguimiento
import cl.duoc.oportunidades_atenas.model.TipoAccion
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException

// Repositorio que junta el microservicio (oportunidades, historial) con Room (nombres)
class OportunidadRepositoryTest {

    private val escenario = Escenario()
    private val repository = escenario.oportunidadRepository

    @Test
    fun supervisor_obtiene_todas_con_nombres() = runTest {
        val lista = repository.obtenerTodas()

        assertEquals(4, lista.size)
        val expo = lista.first()              // el servidor las entrega de la más nueva a la más antigua
        assertEquals("Expo Pyme primavera", expo.oportunidad.nombre)
        assertEquals("Expo Pyme Chile", expo.organizacion)
        assertEquals("Valentina Muñoz", expo.responsable)
    }

    @Test
    fun trae_el_contacto_de_la_oportunidad() = runTest {
        assertEquals("Paula Fernández", repository.obtenerPorId(Escenario.FERIA).contacto?.nombre)
        assertEquals(null, repository.obtenerPorId(Escenario.EXPO).contacto)      // sin contacto
    }

    @Test
    fun ejecutivo_obtiene_solo_las_suyas() = runTest {
        val lista = repository.obtenerDeResponsable(Escenario.DIEGO)

        assertEquals(2, lista.size)
        assertTrue(lista.all { it.responsable == "Diego Soto" })
        assertTrue(repository.obtenerDeResponsable(Escenario.FERNANDA).isEmpty())
    }

    @Test
    fun nombres_por_defecto_si_no_estan_en_room() = runTest {
        escenario.oportunidadApi.oportunidades[0] =
            escenario.oportunidadApi.oportunidades[0].copy(organizacionId = 99, responsableId = 99)

        val datos = repository.obtenerPorId(Escenario.FERIA)

        assertEquals("Organización", datos.organizacion)
        assertEquals("Usuario", datos.responsable)
    }

    @Test
    fun historial_con_nombre_de_quien_lo_hizo() = runTest {
        val historial = repository.obtenerSeguimientos(Escenario.FERIA)

        assertEquals(2, historial.size)
        assertEquals("Envío de propuesta", historial[0].seguimiento.tipoAccion)   // más nuevo primero
        assertEquals("Diego Soto", historial[0].usuario)
    }

    @Test
    fun guardar_nueva_hace_post() = runTest {
        val nueva = Escenario.oportunidadesIniciales()[0].copy(id = 0, nombre = "Feria nueva")

        repository.guardar(nueva)

        val creada = escenario.oportunidadApi.oportunidades.last()
        assertEquals(5, creada.id)
        assertEquals(EstadoOportunidad.IDENTIFICADA, creada.estado)
    }

    @Test
    fun guardar_existente_hace_put() = runTest {
        val editada = Escenario.oportunidadesIniciales()[1].copy(nombre = "Jornada editada")

        repository.guardar(editada)

        assertEquals("Jornada editada", repository.obtenerPorId(Escenario.JORNADA).oportunidad.nombre)
    }

    @Test
    fun error_del_servidor_lanza_excepcion() = runTest {
        escenario.oportunidadApi.rechazar = true
        try {
            repository.guardar(Escenario.oportunidadesIniciales()[0])
            fail("Debía lanzar HttpException")
        } catch (e: HttpException) {
            assertEquals(409, e.code())
        }
    }

    @Test
    fun cambiar_estado_queda_en_el_historial() = runTest {
        repository.cambiarEstado(Escenario.JORNADA, EstadoOportunidad.CONTACTO_REALIZADO, Escenario.DIEGO)

        assertEquals(EstadoOportunidad.CONTACTO_REALIZADO, repository.obtenerPorId(Escenario.JORNADA).oportunidad.estado)
        val historial = repository.obtenerSeguimientos(Escenario.JORNADA)
        assertEquals(TipoAccion.CAMBIO_ESTADO, historial[0].seguimiento.tipoAccion)
    }

    @Test
    fun registrar_seguimiento() = runTest {
        repository.registrarSeguimiento(
            Seguimiento(oportunidadId = Escenario.EXPO, usuarioId = Escenario.VALENTINA, tipoAccion = "Llamada",
                fecha = "20/11/2026", resultado = "Sin respuesta")
        )

        assertEquals(1, repository.obtenerSeguimientos(Escenario.EXPO).size)
    }

    @Test
    fun registrar_resultado_cierra_la_activacion() = runTest {
        repository.registrarResultado(
            Escenario.ANIVERSARIO,
            ResultadoRequest(EstadoOportunidad.REALIZADA, "07/11/2026", 7000, 300, 120, 45, "Excelente", "", Escenario.VALENTINA)
        )

        val datos = repository.obtenerPorId(Escenario.ANIVERSARIO).oportunidad
        assertEquals(EstadoOportunidad.REALIZADA, datos.estado)
        assertEquals(45, datos.inscripciones)
        assertEquals(TipoAccion.RESULTADO, repository.obtenerSeguimientos(Escenario.ANIVERSARIO)[0].seguimiento.tipoAccion)
    }

    @Test
    fun resultado_de_una_no_confirmada_responde_409() = runTest {
        try {
            repository.registrarResultado(
                Escenario.FERIA,
                ResultadoRequest(EstadoOportunidad.REALIZADA, "24/10/2026", 10, 1, 1, 1, "Buena", "", Escenario.DIEGO)
            )
            fail("Debía lanzar HttpException")
        } catch (e: HttpException) {
            assertEquals(409, e.code())
        }
    }

    @Test
    fun eliminar_borra_la_oportunidad_y_su_historial() = runTest {
        repository.eliminar(Escenario.FERIA)

        assertEquals(3, repository.obtenerTodas().size)
        assertTrue(escenario.seguimientoApi.seguimientos.none { it.oportunidadId == Escenario.FERIA })
    }

    @Test
    fun eliminar_inexistente_responde_404() = runTest {
        try {
            repository.eliminar(99)
            fail("Debía lanzar HttpException")
        } catch (e: HttpException) {
            assertEquals(404, e.code())
        }
    }

    @Test
    fun servidor_apagado_lanza_ioexception() = runTest {
        escenario.apagarServidor()
        var fallo = false
        try {
            repository.obtenerTodas()
        } catch (e: IOException) {
            fallo = true
        }
        assertTrue(fallo)
        assertFalse(escenario.oportunidadApi.oportunidades.isEmpty())
    }
}
