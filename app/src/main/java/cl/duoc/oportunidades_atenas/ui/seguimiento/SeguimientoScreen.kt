package cl.duoc.oportunidades_atenas.ui.seguimiento

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.oportunidades_atenas.model.TipoAccion
import cl.duoc.oportunidades_atenas.ui.componentes.*

@Composable
fun SeguimientoScreen(
    onVolver: () -> Unit,
    viewModel: SeguimientoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { BarraSuperior(titulo = "Registrar acción", onVolver = onVolver) }
    ) { innerPadding ->
        if (uiState.sinAcceso) {
            SinAcceso(Modifier.padding(innerPadding))
        } else {
            ContenidoPantalla(innerPadding) {
                if (uiState.cargando) {
                    item { Cargando() }
                }
                item { Titulo(uiState.nombreOportunidad) }

                item { Text("Tipo de acción") }
                item {
                    SelectorOpciones(
                        opciones = TipoAccion.todos,
                        elegido = uiState.tipoAccion,
                        onElegir = { viewModel.cambiarTipo(it) }
                    )
                }
                if (uiState.errorTipo) {
                    item { TextoError("Elige el tipo de acción") }
                }

                item {
                    OutlinedTextField(
                        value = uiState.fecha,
                        onValueChange = { viewModel.cambiarFecha(it) },
                        label = { Text("Fecha de la acción (dd/mm/aaaa)") },
                        isError = uiState.errorFecha != "",
                        supportingText = { if (uiState.errorFecha != "") Text(uiState.errorFecha) },
                        trailingIcon = { if (uiState.errorFecha != "") IconoError() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = uiState.resultado,
                        onValueChange = { viewModel.cambiarResultado(it) },
                        label = { Text("Resultado (¿qué pasó?)") },
                        isError = uiState.errorResultado,
                        supportingText = { if (uiState.errorResultado) Text("El resultado es obligatorio") },
                        trailingIcon = { if (uiState.errorResultado) IconoError() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item { Titulo("Próxima acción (opcional)") }
                item {
                    OutlinedTextField(
                        value = uiState.proximaAccion,
                        onValueChange = { viewModel.cambiarProximaAccion(it) },
                        label = { Text("¿Qué hay que hacer después?") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = uiState.fechaProxima,
                        onValueChange = { viewModel.cambiarFechaProxima(it) },
                        label = { Text("Fecha de la próxima acción (dd/mm/aaaa)") },
                        isError = uiState.errorFechaProxima != "",
                        supportingText = { if (uiState.errorFechaProxima != "") Text(uiState.errorFechaProxima) },
                        trailingIcon = { if (uiState.errorFechaProxima != "") IconoError() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (!uiState.guardado) {
                    item {
                        Button(onClick = { viewModel.guardar() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Guardar acción")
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
