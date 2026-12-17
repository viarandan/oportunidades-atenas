package cl.duoc.oportunidades_atenas.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatosTest {

    @Test
    fun pesos_con_puntos_de_miles() {
        assertEquals("$0", formatearPesos(0))
        assertEquals("$950", formatearPesos(950))
        assertEquals("$1.000", formatearPesos(1000))
        assertEquals("$150.000", formatearPesos(150000))
        assertEquals("$12.345.678", formatearPesos(12345678))
    }
}
