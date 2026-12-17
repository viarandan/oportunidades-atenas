package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.fakes.Escenario
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SesionTest {

    private val escenario = Escenario()

    @After
    fun limpiar() {
        Sesion.cerrar()
    }

    @Test
    fun sin_sesion_no_hay_usuario() {
        assertEquals(0, Sesion.idUsuario())
        assertFalse(Sesion.esSupervisor())
    }

    @Test
    fun supervisor_y_ejecutivo() {
        escenario.entrarComo(Escenario.CAMILA)
        assertTrue(Sesion.esSupervisor())
        assertEquals(1, Sesion.idUsuario())

        escenario.entrarComo(Escenario.DIEGO)
        assertFalse(Sesion.esSupervisor())
    }

    @Test
    fun cerrar_limpia_todo() {
        escenario.entrarComo(Escenario.DIEGO, Escenario.FERIA)
        Sesion.qrLeido = "https://evento.ficticio.cl"

        Sesion.cerrar()

        assertNull(Sesion.usuario)
        assertEquals(0, Sesion.oportunidadSeleccionada)
        assertEquals("", Sesion.qrLeido)
    }

    @Test
    fun qr_quita_espacios() {
        assertEquals("Feria 2026", QrRepository().processQrContent("  Feria 2026  ").content)
    }
}
