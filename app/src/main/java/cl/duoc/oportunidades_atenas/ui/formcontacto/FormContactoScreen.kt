package cl.duoc.oportunidades_atenas.ui.formcontacto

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
import cl.duoc.oportunidades_atenas.model.AreaContacto
import cl.duoc.oportunidades_atenas.ui.componentes.*

@Composable
fun FormContactoScreen(
    onVolver: () -> Unit,
    viewModel: FormContactoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { BarraSuperior(titulo = "Nuevo contacto", onVolver = onVolver) }
    ) { innerPadding ->
        ContenidoPantalla(innerPadding) {
            item { Text("Usa solo datos ficticios (nunca datos reales).", style = MaterialTheme.typography.bodySmall) }

            item { Titulo("Organización") }
            item {
                SelectorOpciones(
                    opciones = uiState.organizaciones.map { it.nombre },
                    elegido = viewModel.nombreOrganizacion(),
                    onElegir = { viewModel.elegirOrganizacion(it) }
                )
            }
            if (uiState.errorOrganizacion) {
                item { TextoError("Elige una organización") }
            }

            item { Titulo("Datos del contacto") }
            item {
                OutlinedTextField(
                    value = uiState.nombre,
                    onValueChange = { viewModel.cambiarNombre(it) },
                    label = { Text("Nombre") },
                    isError = uiState.errorNombre,
                    supportingText = { if (uiState.errorNombre) Text("Entre 3 y 60 caracteres") },
                    trailingIcon = { if (uiState.errorNombre) IconoError() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = uiState.cargo,
                    onValueChange = { viewModel.cambiarCargo(it) },
                    label = { Text("Cargo o función") },
                    isError = uiState.errorCargo,
                    supportingText = { if (uiState.errorCargo) Text("El cargo es obligatorio") },
                    trailingIcon = { if (uiState.errorCargo) IconoError() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item { Text("Área") }
            item {
                SelectorOpciones(
                    opciones = AreaContacto.todas,
                    elegido = uiState.area,
                    onElegir = { viewModel.cambiarArea(it) }
                )
            }
            if (uiState.errorArea) {
                item { TextoError("Elige el área") }
            }
            item {
                OutlinedTextField(
                    value = uiState.correo,
                    onValueChange = { viewModel.cambiarCorreo(it) },
                    label = { Text("Correo (ficticio)") },
                    isError = uiState.errorCorreo,
                    supportingText = { if (uiState.errorCorreo) Text("Ingrese un correo válido (ej: nombre@empresa.cl)") },
                    trailingIcon = { if (uiState.errorCorreo) IconoError() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = uiState.telefono,
                    onValueChange = { viewModel.cambiarTelefono(it) },
                    label = { Text("Teléfono (ficticio, ej: +56912345678)") },
                    isError = uiState.errorTelefono,
                    supportingText = { if (uiState.errorTelefono) Text("Formato: +569 seguido de 8 dígitos") },
                    trailingIcon = { if (uiState.errorTelefono) IconoError() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!uiState.guardado) {
                item {
                    Button(onClick = { viewModel.guardar() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Guardar contacto")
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
