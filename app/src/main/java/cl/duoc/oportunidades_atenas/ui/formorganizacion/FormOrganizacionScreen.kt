package cl.duoc.oportunidades_atenas.ui.formorganizacion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.oportunidades_atenas.model.TipoOrganizacion
import cl.duoc.oportunidades_atenas.ui.componentes.*

@Composable
fun FormOrganizacionScreen(
    onVolver: () -> Unit,
    viewModel: FormOrganizacionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { BarraSuperior(titulo = "Nueva organización", onVolver = onVolver) }
    ) { innerPadding ->
        ContenidoPantalla(innerPadding) {
            item {
                OutlinedTextField(
                    value = uiState.nombre,
                    onValueChange = { viewModel.cambiarNombre(it) },
                    label = { Text("Nombre de la organización (ficticio)") },
                    isError = uiState.errorNombre,
                    supportingText = { if (uiState.errorNombre) Text("Entre 3 y 60 caracteres") },
                    trailingIcon = { if (uiState.errorNombre) IconoError() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (uiState.errorRepetida) {
                item { TextoError("Ya existe una organización con ese nombre") }
            }
            item { Text("Tipo de organización") }
            item {
                SelectorOpciones(
                    opciones = TipoOrganizacion.todos,
                    elegido = uiState.tipo,
                    onElegir = { viewModel.cambiarTipo(it) }
                )
            }
            if (uiState.errorTipo) {
                item { TextoError("Elige el tipo de organización") }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.comuna,
                        onValueChange = { viewModel.cambiarComuna(it) },
                        label = { Text("Comuna") },
                        isError = uiState.errorComuna,
                        supportingText = { if (uiState.errorComuna) Text("Obligatoria") },
                        trailingIcon = { if (uiState.errorComuna) IconoError() },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = uiState.region,
                        onValueChange = { viewModel.cambiarRegion(it) },
                        label = { Text("Región") },
                        isError = uiState.errorRegion,
                        supportingText = { if (uiState.errorRegion) Text("Obligatoria") },
                        trailingIcon = { if (uiState.errorRegion) IconoError() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (!uiState.guardada) {
                item {
                    Button(onClick = { viewModel.guardar() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Guardar organización")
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
            if (uiState.guardada) {
                item {
                    Button(onClick = { onVolver() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Volver")
                    }
                }
            }
        }
    }
}
