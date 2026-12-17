package cl.duoc.oportunidades_atenas.ui.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.oportunidades_atenas.ui.componentes.BarraSuperior
import cl.duoc.oportunidades_atenas.ui.componentes.ContenidoPantalla
import cl.duoc.oportunidades_atenas.ui.componentes.IconoError
import cl.duoc.oportunidades_atenas.ui.componentes.Mensaje

@Composable
fun LoginScreen(
    onIngreso: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    // variable para mantener la sincronización de los estados
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { BarraSuperior(titulo = "Agencia Atenas") }
    ) { innerPadding ->
        ContenidoPantalla(innerPadding) {
            item {
                Text(
                    text = "Iniciar sesión",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.correo,
                    onValueChange = {
                        viewModel.cambiarCorreo(it)
                    },
                    label = {
                        Text("Correo")
                    },
                    isError = uiState.errorCorreo,
                    supportingText = {
                        if (uiState.errorCorreo) {
                            Text("Ingrese un correo válido (ej: nombre@atenas.cl)")
                        }
                    },
                    trailingIcon = { if (uiState.errorCorreo) IconoError() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = {
                        viewModel.cambiarPassword(it)
                    },
                    label = {
                        Text("Contraseña")
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = uiState.errorPassword,
                    supportingText = {
                        if (uiState.errorPassword) {
                            Text("Debe contener al menos 8 caracteres")
                        }
                    },
                    trailingIcon = { if (uiState.errorPassword) IconoError() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // El error aparece con un desvanecimiento suave
            item {
                AnimatedVisibility(
                    visible = uiState.mensajeError.isNotBlank(),
                    enter = fadeIn(animationSpec = tween(400)),
                    exit = fadeOut(animationSpec = tween(400))
                ) {
                    Mensaje(uiState.mensajeError, esError = true)
                }
            }

            item {
                Button(
                    onClick = {
                        viewModel.ingresar(onIngreso = { onIngreso() })
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ingresar")
                }
            }

            // Ayuda para la demostración: cuentas ficticias
            item { Text("Cuentas de prueba (contraseña 12345678):") }
            item {
                TextButton(onClick = { viewModel.usarCuentaDePrueba("diego.soto@atenas.cl") }) {
                    Text("Ejecutivo: Diego Soto")
                }
            }
            item {
                TextButton(onClick = { viewModel.usarCuentaDePrueba("valentina.munoz@atenas.cl") }) {
                    Text("Ejecutiva: Valentina Muñoz")
                }
            }
            item {
                TextButton(onClick = { viewModel.usarCuentaDePrueba("camila.rojas@atenas.cl") }) {
                    Text("Supervisora: Camila Rojas")
                }
            }
            item {
                TextButton(onClick = { viewModel.usarCuentaDePrueba("andres.morales@atenas.cl") }) {
                    Text("Supervisor: Andrés Morales")
                }
            }
            item {
                TextButton(onClick = { viewModel.usarCuentaDePrueba("ignacio.vera@atenas.cl") }) {
                    Text("Ejecutivo: Ignacio Vera")
                }
            }
            item {
                TextButton(onClick = { viewModel.usarCuentaDePrueba("fernanda.castillo@atenas.cl") }) {
                    Text("Ejecutiva sin oportunidades: Fernanda Castillo")
                }
            }
        }
    }
}
