package cl.duoc.oportunidades_atenas.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.oportunidades_atenas.BaseDePrueba
import cl.duoc.oportunidades_atenas.desplazarHasta
import cl.duoc.oportunidades_atenas.model.Organizacion
import cl.duoc.oportunidades_atenas.ui.formorganizacion.FormOrganizacionScreen
import cl.duoc.oportunidades_atenas.ui.formorganizacion.FormOrganizacionViewModel
import cl.duoc.oportunidades_atenas.ui.theme.OportunidadesAtenasTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Formulario "Nueva organización": validaciones visibles + guardado en Room real.
@RunWith(AndroidJUnit4::class)
class FormOrganizacionScreenTest {

    @get:Rule
    val regla = createComposeRule()

    private lateinit var base: BaseDePrueba

    @Before
    fun preparar() {
        base = BaseDePrueba("prueba_form_organizacion.db")
        val viewModel = FormOrganizacionViewModel(base.organizacionRepository)
        regla.setContent {
            OportunidadesAtenasTheme {
                FormOrganizacionScreen(onVolver = { }, viewModel = viewModel)
            }
        }
    }

    @After
    fun limpiar() {
        base.cerrar()
    }

    private fun escribirTexto(etiqueta: String, valor: String) {
        regla.desplazarHasta(etiqueta)
        regla.onNodeWithText(etiqueta).performTextInput(valor)
    }

    private fun tocar(texto: String) {
        regla.desplazarHasta(texto)
        regla.onNodeWithText(texto).performClick()
    }

    private fun llenarFormulario(nombre: String) {
        escribirTexto("Nombre de la organización (ficticio)", nombre)
        tocar("Municipalidad")
        escribirTexto("Comuna", "Puente Alto")
        escribirTexto("Región", "Metropolitana")
    }

    @Test
    fun muestra_el_titulo_y_los_campos() {
        regla.onNodeWithText("Nueva organización").assertIsDisplayed()
        regla.onNodeWithText("Nombre de la organización (ficticio)").assertIsDisplayed()
        regla.desplazarHasta("Guardar organización")
        regla.onNodeWithText("Guardar organización").assertIsDisplayed()
    }

    @Test
    fun guardar_vacio_marca_todos_los_errores() {
        tocar("Guardar organización")

        regla.desplazarHasta("Entre 3 y 60 caracteres")
        regla.onNodeWithText("Entre 3 y 60 caracteres").assertIsDisplayed()
        regla.desplazarHasta("Elige el tipo de organización")
        regla.onNodeWithText("Elige el tipo de organización").assertIsDisplayed()
        regla.desplazarHasta("Comuna")
        regla.onAllNodesWithText("Obligatoria").assertCountEquals(2)
        regla.desplazarHasta("Revisa los campos marcados en rojo")
        regla.onNodeWithText("Revisa los campos marcados en rojo").assertIsDisplayed()
        assertEquals(0, runBlocking { base.organizacionRepository.obtenerOrganizaciones().size })
    }

    @Test
    fun guardar_correctamente_deja_la_organizacion_en_room() {
        llenarFormulario("Servicios Demo Limitada")
        tocar("Guardar organización")

        regla.waitUntil(timeoutMillis = 5_000) {
            regla.onAllNodesWithText("Organización registrada").fetchSemanticsNodes().isNotEmpty()
        }
        regla.desplazarHasta("Volver")
        regla.onNodeWithText("Volver").assertIsDisplayed()

        val guardadas = runBlocking { base.organizacionRepository.obtenerOrganizaciones() }
        assertEquals(1, guardadas.size)
        assertEquals("Servicios Demo Limitada", guardadas[0].nombre)
        assertEquals("Municipalidad", guardadas[0].tipo)
        assertEquals("Puente Alto", guardadas[0].comuna)
        assertEquals("Metropolitana", guardadas[0].region)
    }

    @Test
    fun no_deja_repetir_el_nombre_de_una_organizacion() {
        runBlocking {
            base.organizacionRepository.guardarOrganizacion(
                Organizacion(nombre = "Constructora Demo", tipo = "Empresa", comuna = "Las Condes", region = "Metropolitana")
            )
        }

        llenarFormulario("Constructora Demo")
        tocar("Guardar organización")

        regla.waitUntil(timeoutMillis = 5_000) {
            regla.onAllNodesWithText("Ya existe una organización con ese nombre").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(1, runBlocking { base.organizacionRepository.obtenerOrganizaciones().size })
    }
}
