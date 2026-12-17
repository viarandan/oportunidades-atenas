package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.fakes.FakeFeriadosApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FeriadosRepositoryTest {

    private val api = FakeFeriadosApi()
    private val repository = FeriadosRepository(api)

    @Test
    fun deja_solo_los_feriados_del_mes() = runTest {
        val octubre = repository.feriadosDelMes(10, 2026)

        assertEquals(2026, api.anioPedido)
        assertEquals(listOf("Encuentro de Dos Mundos", "Día de las Iglesias Evangélicas y Protestantes"), octubre.map { it.localName })
    }

    @Test
    fun mes_sin_feriados() = runTest {
        assertEquals(0, repository.feriadosDelMes(2, 2026).size)
    }
}
