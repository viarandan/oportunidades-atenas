package cl.duoc.oportunidades_atenas.ui.detalle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.model.TipoAccion
import cl.duoc.oportunidades_atenas.ui.componentes.*
import cl.duoc.oportunidades_atenas.ui.feriados.SeccionFeriados
import cl.duoc.oportunidades_atenas.ui.theme.ColorError
import cl.duoc.oportunidades_atenas.util.formatearPesos

@Composable
fun DetalleScreen(
    onVolver: () -> Unit,
    onEditar: () -> Unit,
    onNuevoSeguimiento: () -> Unit,
    onRegistrarResultado: () -> Unit,
    viewModel: DetalleViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val seguimientos = uiState.seguimientos

    // Cada vez que se vuelve a esta pantalla (por ejemplo, después de registrar una acción)
    // se pide otra vez la oportunidad y su historial al microservicio
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Oportunidad", onVolver = onVolver) }
    ) { innerPadding ->
        val item = uiState.oportunidad
        if (uiState.sinAcceso) {
            SinAcceso(Modifier.padding(innerPadding))
        } else if (item == null) {
            // Todavía no llegan los datos, o el servidor no respondió
            ContenidoPantalla(innerPadding) {
                if (uiState.error.isNotBlank()) {
                    item { ErrorConexion(uiState.error, onReintentar = { viewModel.cargar() }) }
                } else {
                    item { Cargando() }
                }
            }
        } else {
            val op = item.oportunidad
            // Una oportunidad cerrada (descartada o con resultado) ya no se edita ni recibe acciones
            // (el servidor responde 409)
            val cerrada = viewModel.cerrada()

            ContenidoPantalla(innerPadding) {
                // ----- Información -----
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Crossfade: al cambiar el estado, la etiqueta cambia con un desvanecimiento
                                Crossfade(
                                    targetState = op.estado,
                                    animationSpec = tween(500),
                                    label = "Estado de la oportunidad"
                                ) { estado ->
                                    Etiqueta(estado, colorEstado(estado))
                                }
                                Etiqueta("Prioridad ${op.prioridad}", colorPrioridad(op.prioridad))
                            }
                            Text(op.nombre, style = MaterialTheme.typography.titleLarge)
                            Text("${op.tipo} · ${item.organizacion}")
                            Text(op.descripcion)
                            Text("Fecha del evento: ${op.fechaEvento} (${op.horario})")
                            Text("Ubicación: ${op.comuna}, ${op.region}")
                            Text("Público esperado: ${op.publicoEsperado} personas")
                            Text("Responsable: ${item.responsable}")
                            Text("Detectada el ${op.fechaDeteccion} · actualizada el ${op.fechaActualizacion}")
                            if (op.condiciones.isNotBlank()) Text("Condiciones: ${op.condiciones}")
                            if (op.costoReferencial > 0) Text("Costo referencial (ficticio): ${formatearPesos(op.costoReferencial)}")
                            if (op.observaciones.isNotBlank()) Text("Observaciones: ${op.observaciones}")
                            if (op.fechaProximaAccion.isNotBlank()) {
                                Text(
                                    text = "Próxima acción: ${op.fechaProximaAccion}" +
                                            if (viewModel.seguimientoAtrasado(op.fechaProximaAccion)) " (atrasada)" else "",
                                    color = if (viewModel.seguimientoAtrasado(op.fechaProximaAccion)) ColorError
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                // ----- Contacto de la organización -----
                val contacto = item.contacto
                if (contacto != null) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Titulo("Contacto")
                                Text("${contacto.nombre} · ${contacto.cargo} (${contacto.area})")
                                Text("${contacto.correo} · ${contacto.telefono}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (op.fotoUri.isNotBlank()) {
                    item { FotoEvento(op.fotoUri) }
                }

                // ----- Feriados del mes del evento (API externa) -----
                item { SeccionFeriados(fechaEvento = op.fechaEvento) }

                // ----- Error al recargar (se siguen viendo los últimos datos) -----
                if (uiState.error.isNotBlank()) {
                    item { ErrorConexion(uiState.error, onReintentar = { viewModel.cargar() }) }
                }

                // ----- Acciones -----
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onEditar() },
                            enabled = !cerrada,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Editar")
                        }
                        Button(
                            onClick = { onNuevoSeguimiento() },
                            enabled = !cerrada,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Registrar acción")
                        }
                    }
                }
                if (cerrada) {
                    item { Text("Oportunidad cerrada (${op.estado}): ya no se puede editar ni registrar acciones.", style = MaterialTheme.typography.bodySmall) }
                }

                // ----- Resultado de la activación -----
                if (op.fechaRealizacion.isNotBlank()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Titulo("Resultado de la activación")
                                Text("Realizada el ${op.fechaRealizacion} · Evaluación: ${op.evaluacion}")
                                Text("Asistentes: ${op.asistentes}")
                                Text("Contactos generados: ${op.contactosGenerados}")
                                Text("Personas interesadas: ${op.interesados}")
                                Text("Inscripciones: ${op.inscripciones}")
                                if (op.aprendizajes.isNotBlank()) Text("Aprendizajes: ${op.aprendizajes}")
                            }
                        }
                    }
                }
                if (viewModel.puedeRegistrarResultado()) {
                    item {
                        Button(onClick = { onRegistrarResultado() }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (op.fechaRealizacion.isBlank()) "Registrar resultado de la activación" else "Corregir resultado")
                        }
                    }
                }

                // ----- Eliminar (solo supervisor, DELETE /oportunidades/{id}) -----
                if (viewModel.puedeEliminar()) {
                    item {
                        if (uiState.confirmarEliminar) {
                            ConfirmarEliminar(
                                pregunta = "¿Eliminar esta oportunidad y todo su historial?",
                                onConfirmar = { viewModel.eliminar(onEliminada = onVolver) },
                                onCancelar = { viewModel.cancelarEliminar() }
                            )
                        } else {
                            OutlinedButton(
                                onClick = { viewModel.pedirEliminar() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorError),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Eliminar oportunidad")
                            }
                        }
                    }
                }

                // ----- Cambiar estado (no cuando ya tiene resultado) -----
                if (op.estado !in EstadoOportunidad.finales) {
                    item { Titulo("Cambiar estado") }
                    if (!viewModel.esSupervisor) {
                        item { Text("Solo el supervisor puede descartar una oportunidad.", style = MaterialTheme.typography.bodySmall) }
                    }
                    item {
                        SelectorOpciones(
                            opciones = viewModel.estadosPermitidos(),
                            elegido = op.estado,
                            onElegir = { viewModel.cambiarEstado(it) }
                        )
                    }
                }
                // Mensaje de confirmación o de error: aparece suavemente
                item {
                    AnimatedVisibility(
                        visible = uiState.mensaje.isNotBlank(),
                        enter = fadeIn(animationSpec = tween(500)) + expandVertically(animationSpec = tween(500))
                    ) {
                        Mensaje(uiState.mensaje, esError = uiState.mensajeEsError)
                    }
                }

                // ----- Historial -----
                item { Titulo("Historial de gestiones") }
                if (seguimientos.isEmpty()) {
                    item { Text("Todavía no hay acciones registradas.") }
                }
                items(seguimientos) { registro ->
                    val seg = registro.seguimiento
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                "${seg.fecha} · ${seg.tipoAccion}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (seg.tipoAccion == TipoAccion.CAMBIO_ESTADO || seg.tipoAccion == TipoAccion.RESULTADO) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(seg.resultado)
                            if (seg.proximaAccion.isNotBlank()) {
                                Text("Próxima: ${seg.proximaAccion} (${seg.fechaProxima})", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("Por: ${registro.usuario}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
