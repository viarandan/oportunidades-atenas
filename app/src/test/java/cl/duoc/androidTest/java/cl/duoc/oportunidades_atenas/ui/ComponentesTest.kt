package cl.duoc.oportunidades_atenas.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.oportunidades_atenas.ui.componentes.ConfirmarEliminar
import cl.duoc.oportunidades_atenas.ui.componentes.ErrorConexion
import cl.duoc.oportunidades_atenas.ui.componentes.Mensaje
import cl.duoc.oportunidades_atenas.ui.componentes.SelectorOpciones
import cl.duoc.oportunidades_atenas.ui.componentes.SinAcceso
import cl.duoc.oportunidades_atenas.ui.componentes.TarjetaIndicador
import cl.duoc.oportunidades_atenas.ui.theme.OportunidadesAtenasTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Composables reutilizables de ui/componentes, probados solos (sin base de datos ni servidor).
@RunWith(AndroidJUnit4::class)
class ComponentesTest {

    @get:Rule
    val regla = createComposeRule()

    @Test
    fun error_de_conexion_muestra_el_texto_y_el_boton_reintentar() {
        var reintentos = 0
        regla.setContent {
            OportunidadesAtenasTheme {
                ErrorConexion(texto = "Servidor apagado", onReintentar = { reintentos++ })
            }
        }

        regla.onNodeWithText("Servidor apagado").assertIsDisplayed()
        regla.onNodeWithText("Reintentar").performClick()

        assertEquals(1, reintentos)
    }

    @Test
    fun confirmar_eliminar_avisa_si_se_confirma() {
        var confirmado = 0
        var cancelado = 0
        regla.setContent {
            OportunidadesAtenasTheme {
                ConfirmarEliminar(
                    pregunta = "¿Eliminar esta oportunidad?",
                    onConfirmar = { confirmado++ },
                    onCancelar = { cancelado++ }
                )
            }
        }

        regla.onNodeWithText("¿Eliminar esta oportunidad?").assertIsDisplayed()
        regla.onNodeWithText("Sí, eliminar").performClick()

        assertEquals(1, confirmado)
        assertEquals(0, cancelado)
    }

    @Test
    fun confirmar_eliminar_avisa_si_se_cancela() {
        var confirmado = 0
        var cancelado = 0
        regla.setContent {
            OportunidadesAtenasTheme {
                ConfirmarEliminar(
                    pregunta = "¿Eliminar esta oportunidad?",
                    onConfirmar = { confirmado++ },
                    onCancelar = { cancelado++ }
                )
            }
        }

        regla.onNodeWithText("Cancelar").performClick()

        assertEquals(0, confirmado)
        assertEquals(1, cancelado)
    }

    @Test
    fun mensaje_de_exito_usa_el_icono_correcto() {
        regla.setContent {
            OportunidadesAtenasTheme { Mensaje("Organización registrada") }
        }

        regla.onNodeWithText("Organización registrada").assertIsDisplayed()
        regla.onNodeWithContentDescription("Correcto").assertIsDisplayed()
    }

    @Test
    fun mensaje_de_error_usa_el_icono_de_error() {
        regla.setContent {
            OportunidadesAtenasTheme { Mensaje("No se pudo guardar", esError = true) }
        }

        regla.onNodeWithText("No se pudo guardar").assertIsDisplayed()
        regla.onNodeWithContentDescription("Error").assertIsDisplayed()
    }

    @Test
    fun selector_de_opciones_entrega_la_opcion_tocada() {
        var elegida = ""
        regla.setContent {
            OportunidadesAtenasTheme {
                var actual by remember { mutableStateOf("Alta") }
                SelectorOpciones(
                    opciones = listOf("Alta", "Media", "Baja"),
                    elegido = actual,
                    onElegir = {
                        actual = it
                        elegida = it
                    }
                )
            }
        }

        regla.onNodeWithText("Media").performClick()

        assertEquals("Media", elegida)
    }

    @Test
    fun tarjeta_de_indicador_muestra_el_numero_y_su_etiqueta() {
        regla.setContent {
            OportunidadesAtenasTheme { TarjetaIndicador(valor = 5, etiqueta = "Confirmadas") }
        }

        regla.onNodeWithText("5").assertIsDisplayed()
        regla.onNodeWithText("Confirmadas").assertIsDisplayed()
    }

    @Test
    fun sin_acceso_muestra_el_aviso() {
        regla.setContent {
            OportunidadesAtenasTheme { SinAcceso() }
        }

        regla.onNodeWithText("No tienes acceso a esta información.").assertIsDisplayed()
    }
}
