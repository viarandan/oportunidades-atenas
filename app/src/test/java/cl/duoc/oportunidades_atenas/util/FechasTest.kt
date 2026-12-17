package cl.duoc.oportunidades_atenas.util

import cl.duoc.oportunidades_atenas.model.Feriado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FechasTest {

    @Test
    fun hoy_tiene_formato_valido() {
        assertTrue(validarFecha(fechaDeHoy()))
    }

    @Test
    fun anios_bisiestos() {
        assertTrue(esBisiesto(2028))
        assertTrue(esBisiesto(2000))
        assertFalse(esBisiesto(2100))
        assertFalse(esBisiesto(2026))
    }

    @Test
    fun dias_de_cada_mes() {
        assertEquals(31, diasDelMes(1, 2026))
        assertEquals(28, diasDelMes(2, 2026))
        assertEquals(29, diasDelMes(2, 2028))
        assertEquals(30, diasDelMes(11, 2026))
    }

    @Test
    fun fecha_como_numero_sirve_para_comparar() {
        assertEquals(20261024, fechaComoNumero("24/10/2026"))
        assertEquals(0, fechaComoNumero("24-10-2026"))
        assertEquals(20261000, fechaComoNumero("xx/10/2026"))
    }

    @Test
    fun numero_de_dia_y_dias_hasta() {
        assertEquals(1, numeroDeDia("01/01/2020"))
        assertEquals(367, numeroDeDia("01/01/2021"))     // 2020 fue bisiesto
        assertEquals(0, numeroDeDia("fecha"))
        assertEquals(0, numeroDeDia("aa/01/2021"))
        assertEquals(0, numeroDeDia("01/aa/2021"))
        assertEquals(0, numeroDeDia("01/01/aaaa"))
        assertEquals(7, diasHasta("01/12/2026", "24/11/2026"))
        assertEquals(-1, diasHasta("23/11/2026", "24/11/2026"))
    }

    @Test
    fun fecha_de_la_api_a_texto() {
        assertEquals("18/09/2026", fechaIsoATexto("2026-09-18"))
        assertEquals("fecha-mala-x-y", fechaIsoATexto("fecha-mala-x-y"))
    }

    @Test
    fun evento_en_feriado() {
        val feriados = listOf(Feriado("2026-09-18", "Día de la Independencia"))
        assertTrue(esFeriado("18/09/2026", feriados))
        assertTrue(esFeriado(" 18/09/2026 ", feriados))
        assertFalse(esFeriado("17/09/2026", feriados))
        assertFalse(esFeriado("18/09/2026", emptyList()))
    }
}
