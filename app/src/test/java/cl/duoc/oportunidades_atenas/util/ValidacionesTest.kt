package cl.duoc.oportunidades_atenas.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de las reglas de validación (Arrange – Act – Assert en una línea cada una)
class ValidacionesTest {

    @Test
    fun correo_valido_e_invalido() {
        assertTrue(validarCorreo("diego.soto@atenas.cl"))
        assertTrue(validarCorreo("  diego.soto@atenas.cl  "))
        assertFalse(validarCorreo(""))
        assertFalse(validarCorreo("diego.atenas.cl"))
        assertFalse(validarCorreo("diego@atenas"))
        assertFalse(validarCorreo("diego soto@atenas.cl"))
    }

    @Test
    fun password_de_al_menos_8_caracteres() {
        assertTrue(validarPassword("12345678"))
        assertFalse(validarPassword("1234567"))
    }

    @Test
    fun telefono_chileno_ficticio() {
        assertTrue(validarTelefono("+56912345678"))
        assertTrue(validarTelefono("+569 1234 5678"))
        assertFalse(validarTelefono("912345678"))
        assertFalse(validarTelefono("+56812345678"))
        assertFalse(validarTelefono("+5691234567a"))
    }

    @Test
    fun texto_obligatorio() {
        assertTrue(validarTexto("Algo"))
        assertFalse(validarTexto("   "))
    }

    @Test
    fun nombre_entre_3_y_60_caracteres() {
        assertTrue(validarNombre("Expo"))
        assertFalse(validarNombre("Ex"))
        assertFalse(validarNombre("a".repeat(61)))
    }

    @Test
    fun publico_esperado_entre_1_y_1000000() {
        assertTrue(validarPublico("1"))
        assertTrue(validarPublico(" 1000000 "))
        assertFalse(validarPublico("0"))
        assertFalse(validarPublico("1000001"))
        assertFalse(validarPublico("mil"))
    }

    @Test
    fun cantidad_entre_0_y_1000000() {
        assertTrue(validarCantidad("0"))
        assertTrue(validarCantidad(" 250 "))
        assertFalse(validarCantidad("-1"))
        assertFalse(validarCantidad("1000001"))
        assertFalse(validarCantidad(""))
    }

    @Test
    fun costo_opcional_entre_0_y_100_millones() {
        assertTrue(validarCosto(""))
        assertTrue(validarCosto("150000"))
        assertFalse(validarCosto("150.000"))     // sin puntos
        assertFalse(validarCosto("-5"))
        assertFalse(validarCosto("100000001"))
    }

    @Test
    fun fecha_con_formato_dd_mm_aaaa() {
        assertTrue(validarFecha("24/10/2026"))
        assertTrue(validarFecha("29/02/2028"))     // bisiesto
        assertFalse(validarFecha("29/02/2026"))    // no bisiesto
        assertFalse(validarFecha("31/04/2026"))    // abril tiene 30
        assertFalse(validarFecha("24-10-2026"))
        assertFalse(validarFecha("4/10/2026"))
        assertFalse(validarFecha("aa/10/2026"))
        assertFalse(validarFecha("10/aa/2026"))
        assertFalse(validarFecha("10/10/aaaa"))
        assertFalse(validarFecha("10/13/2026"))
        assertFalse(validarFecha("10/10/2019"))
        assertFalse(validarFecha("10/10/2101"))
    }

    @Test
    fun fecha_no_pasada_y_no_futura() {
        assertTrue(fechaNoPasada("25/11/2026", "24/11/2026"))
        assertTrue(fechaNoPasada("24/11/2026", "24/11/2026"))
        assertFalse(fechaNoPasada("23/11/2026", "24/11/2026"))

        assertTrue(fechaNoFutura("23/11/2026", "24/11/2026"))
        assertFalse(fechaNoFutura("25/11/2026", "24/11/2026"))
    }
}
