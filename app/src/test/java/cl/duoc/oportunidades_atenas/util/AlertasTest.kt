package cl.duoc.oportunidades_atenas.util

import cl.duoc.oportunidades_atenas.fakes.Escenario
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.model.OportunidadConNombres
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Indicadores, alertas internas y filtros (con las 4 oportunidades del escenario)
class AlertasTest {

    private val lista = Escenario.oportunidadesIniciales()
    private val hoy = "20/10/2026"

    @Test
    fun indicadores_del_inicio() {
        val descartada = lista[3].copy(estado = EstadoOportunidad.DESCARTADA)
        val realizada = lista[1].copy(estado = EstadoOportunidad.REALIZADA)
        val cancelada = lista[0].copy(id = 9, estado = EstadoOportunidad.CANCELADA)
        val indicadores = calcularIndicadores(listOf(lista[0], realizada, lista[2], descartada, cancelada))

        assertEquals(5, indicadores.total)
        assertEquals(1, indicadores.enGestion)
        assertEquals(1, indicadores.confirmadas)
        assertEquals(1, indicadores.realizadas)
        assertEquals(2, indicadores.descartadas)     // descartada + cancelada
    }

    @Test
    fun cerrada_y_terminada() {
        assertFalse(estaCerrada(lista[2]))                     // confirmada: todavía falta el resultado
        assertTrue(estaTerminada(lista[2]))
        assertTrue(estaCerrada(lista[0].copy(estado = EstadoOportunidad.DESCARTADA)))
        assertTrue(estaCerrada(lista[0].copy(estado = EstadoOportunidad.REALIZADA)))
        assertTrue(estaTerminada(lista[0].copy(estado = EstadoOportunidad.CANCELADA)))
        assertFalse(estaTerminada(lista[0]))
    }

    @Test
    fun resultado_solo_de_una_participacion_confirmada() {
        assertTrue(puedeRegistrarResultado(lista[2]))
        assertTrue(puedeRegistrarResultado(lista[2].copy(estado = EstadoOportunidad.REALIZADA)))
        assertFalse(puedeRegistrarResultado(lista[0]))
        assertFalse(puedeRegistrarResultado(lista[0].copy(estado = EstadoOportunidad.DESCARTADA)))
    }

    @Test
    fun resultados_pendientes_de_eventos_ya_pasados() {
        // El aniversario (confirmado) fue el 07/11
        assertEquals(listOf(Escenario.ANIVERSARIO), resultadosPendientes(lista, "08/11/2026").map { it.id })
        assertTrue(resultadosPendientes(lista, "07/11/2026").isEmpty())
    }

    @Test
    fun eventos_de_los_proximos_7_dias() {
        // La feria es el 24/10: faltan 4 días
        val proximos = eventosProximos(lista, hoy)
        assertEquals(listOf(Escenario.FERIA), proximos.map { it.id })

        // Si está descartada ya no avisa
        val descartada = listOf(lista[0].copy(estado = EstadoOportunidad.DESCARTADA))
        assertTrue(eventosProximos(descartada, hoy).isEmpty())
        val cancelada = listOf(lista[0].copy(estado = EstadoOportunidad.CANCELADA))
        assertTrue(eventosProximos(cancelada, hoy).isEmpty())
    }

    @Test
    fun seguimientos_atrasados() {
        // La feria tenía próxima acción el 18/10 y hoy es 20/10
        assertEquals(listOf(Escenario.FERIA), seguimientosAtrasados(lista, hoy).map { it.id })
        assertTrue(seguimientosAtrasados(lista, "18/10/2026").isEmpty())
    }

    @Test
    fun sin_contacto_y_sin_respuesta() {
        assertEquals(listOf(Escenario.JORNADA, Escenario.EXPO), sinContacto(lista).map { it.id })
        assertEquals(listOf(Escenario.FERIA), propuestasSinRespuesta(lista).map { it.id })
    }

    @Test
    fun filtrar_por_texto_estado_y_prioridad() {
        val conNombres = lista.map { OportunidadConNombres(it, "Org ${it.organizacionId}", "Responsable ${it.responsableId}") }

        assertEquals(4, filtrarOportunidades(conNombres, "", "", "").size)
        assertEquals(1, filtrarOportunidades(conNombres, "expo", "", "").size)
        assertEquals(1, filtrarOportunidades(conNombres, "Org 3", "", "").size)
        assertEquals(1, filtrarOportunidades(conNombres, "viña", "", "").size)
        assertEquals(1, filtrarOportunidades(conNombres, "valparaíso", "", "").size)
        assertEquals(1, filtrarOportunidades(conNombres, "empresarial", "", "").size)
        assertEquals(2, filtrarOportunidades(conNombres, "Responsable 2", "", "").size)
        assertEquals(1, filtrarOportunidades(conNombres, "13/11", "", "").size)
        assertEquals(1, filtrarOportunidades(conNombres, "", EstadoOportunidad.CONFIRMADA, "").size)
        assertEquals(2, filtrarOportunidades(conNombres, "", "", "Alta").size)
        assertEquals(0, filtrarOportunidades(conNombres, "inexistente", "", "").size)
        assertEquals(1, filtrarOportunidades(conNombres, "", "", "", "Feria empresarial").size)
        assertEquals(0, filtrarOportunidades(conNombres, "", "", "Alta", "Feria empresarial").size)
    }
}
