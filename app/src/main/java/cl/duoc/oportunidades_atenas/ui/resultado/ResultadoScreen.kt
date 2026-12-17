package cl.duoc.oportunidades_atenas.ui.resultado

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.model.Evaluacion
import cl.duoc.oportunidades_atenas.ui.componentes.*

// Resultado de la activación (datos ficticios)
@Composable
fun ResultadoScreen(
    onVolver: () -> Unit,
    viewModel: ResultadoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { BarraSuperior(titulo = "Resultado de la activación", onVolver = onVolver) }
    ) { innerPadding ->
        if (uiState.sinAcceso) {
            SinAcceso(Modifier.padding(innerPadding))
        } else {
            ContenidoPantalla(innerPadding) {
                if (uiState.cargando) {
                    item { Cargando() }
                }
                item { Titulo(uiState.nombreOportunidad) }

                // ----- Estado final -----
                item { Text("¿Cómo terminó la activación?") }
                item {
                    SelectorOpciones(
                        opciones = EstadoOportunidad.finales,
                        elegido = uiState.estadoFinal,
                        onElegir = { viewModel.cambiarEstadoFinal(it) }
                    )
                }
                if (uiState.errorEstadoFinal) {
                    item { TextoError("Elige si se realizó o se canceló") }
                }

                item {
                    OutlinedTextField(
                        value = uiState.fechaRealizacion,
                        onValueChange = { viewModel.cambiarFecha(it) },
                        label = { Text("Fecha de realización (dd/mm/aaaa)") },
                        isError = uiState.errorFecha != "",
                        supportingText = { if (uiState.errorFecha != "") Text(uiState.errorFecha) },
                        trailingIcon = { if (uiState.errorFecha != "") IconoError() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // ----- Cantidades (ficticias) -----
                item { Titulo("Resultados") }
                item {
                    CampoNumero(
                        valor = uiState.asistentes,
                        onCambiar = { viewModel.cambiarAsistentes(it) },
                        etiqueta = "Cantidad estimada de asistentes",
                        error = if (uiState.errorAsistentes) "Ingrese un número entre 0 y 1.000.000" else ""
                    )
                }
                item {
                    CampoNumero(
                        valor = uiState.contactos,
                        onCambiar = { viewModel.cambiarContactos(it) },
                        etiqueta = "Contactos generados",
                        error = uiState.errorContactos
                    )
                }
                item {
                    CampoNumero(
                        valor = uiState.interesados,
                        onCambiar = { viewModel.cambiarInteresados(it) },
                        etiqueta = "Personas interesadas",
                        error = uiState.errorInteresados
                    )
                }
                item {
                    CampoNumero(
                        valor = uiState.inscripciones,
                        onCambiar = { viewModel.cambiarInscripciones(it) },
                        etiqueta = "Inscripciones",
                        error = uiState.errorInscripciones
                    )
                }

                // ----- Evaluación -----
                item { Titulo("Evaluación general") }
                item {
                    SelectorOpciones(
                        opciones = Evaluacion.todas,
                        elegido = uiState.evaluacion,
                        onElegir = { viewModel.cambiarEvaluacion(it) }
                    )
                }
                if (uiState.errorEvaluacion) {
                    item { TextoError("Elige una evaluación") }
                }
                item {
                    OutlinedTextField(
                        value = uiState.aprendizajes,
                        onValueChange = { viewModel.cambiarAprendizajes(it) },
                        label = { Text("Observaciones y aprendizajes (opcional)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (!uiState.guardado) {
                    item {
                        Button(onClick = { viewModel.guardar() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Guardar resultado")
                        }
                    }
                }
                item {
                    AnimatedVisibility(
                        visible = uiState.mensaje.isNotBlank(),
                        enter = fadeIn(animationSpec = tween(500)) + expandVertically(animationSpec = tween(500))
                    ) {
                        Mensaje(uiState.mensaje, esError = uiState.mensajeEsError)
                    }
                }
                if (uiState.guardado) {
                    item {
                        Button(onClick = { onVolver() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Volver")
                        }
                    }
                }
            }
        }
    }
}

// Campo de texto con teclado numérico y su mensaje de error
@Composable
fun CampoNumero(valor: String, onCambiar: (String) -> Unit, etiqueta: String, error: String) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambiar,
        label = { Text(etiqueta) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = error != "",
        supportingText = { if (error != "") Text(error) },
        trailingIcon = { if (error != "") IconoError() },
        modifier = Modifier.fillMaxWidth()
    )
}
