package cl.duoc.oportunidades_atenas.ui.inicio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.oportunidades_atenas.ui.componentes.*
import cl.duoc.oportunidades_atenas.ui.theme.ColorAdvertencia
import cl.duoc.oportunidades_atenas.ui.theme.ColorError
import cl.duoc.oportunidades_atenas.util.diasHasta

// Inicio (dashboard) para los dos perfiles
@Composable
fun InicioScreen(
    onNuevaOportunidad: () -> Unit,
    onVerOportunidades: () -> Unit,
    onAbrirOportunidad: () -> Unit,
    onOrganizaciones: () -> Unit,
    onEscanearQr: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: InicioViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val oportunidades = uiState.oportunidades

    // Cada vez que se vuelve a esta pantalla se piden los datos al microservicio
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    val indicadores = viewModel.indicadores(oportunidades)
    val proximos = viewModel.proximos(oportunidades)
    val atrasados = viewModel.atrasados(oportunidades)
    val sinContacto = viewModel.sinContactar(oportunidades)
    val sinRespuesta = viewModel.sinRespuesta(oportunidades)
    val sinResultado = viewModel.sinResultado(oportunidades)
    val hayAlertas = proximos.isNotEmpty() || atrasados.isNotEmpty() ||
            sinContacto.isNotEmpty() || sinRespuesta.isNotEmpty() || sinResultado.isNotEmpty()

    Scaffold(
        topBar = { BarraSuperior(titulo = "Hola, ${viewModel.usuario?.nombre ?: ""}") }
    ) { innerPadding ->
        ContenidoPantalla(innerPadding) {
            // ----- Perfil -----
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Titulo(viewModel.nombrePerfil())
                        Text("Correo: ${viewModel.usuario?.correo ?: ""}")
                        Text("Zona: ${viewModel.usuario?.zona ?: ""}")
                        Text("Hoy: ${viewModel.hoy}")
                    }
                }
            }

            // ----- Estado de la carga desde el microservicio -----
            if (uiState.cargando && oportunidades.isEmpty()) {
                item { Cargando() }
            }
            if (uiState.error.isNotBlank()) {
                item { ErrorConexion(uiState.error, onReintentar = { viewModel.cargar() }) }
            }

            // ----- Indicadores -----
            item { Titulo("Resumen: ${indicadores.total} oportunidad(es)") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TarjetaIndicador(indicadores.enGestion, "En gestión", Modifier.weight(1f))
                    TarjetaIndicador(indicadores.confirmadas, "Confirmadas", Modifier.weight(1f))
                    TarjetaIndicador(indicadores.realizadas, "Realizadas", Modifier.weight(1f))
                    TarjetaIndicador(indicadores.descartadas, "Descartadas", Modifier.weight(1f))
                }
            }

            // ----- Botones -----
            item {
                Button(onClick = { onNuevaOportunidad() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Nueva oportunidad")
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onVerOportunidades() }, modifier = Modifier.weight(1f)) {
                        Text("Oportunidades")
                    }
                    OutlinedButton(onClick = { onOrganizaciones() }, modifier = Modifier.weight(1f)) {
                        Text("Organizaciones")
                    }
                }
            }
            item {
                OutlinedButton(onClick = { onEscanearQr() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Escanear QR de un afiche o invitación")
                }
            }

            // ----- Alertas internas (aparecen con una animación suave) -----
            item {
                AnimatedVisibility(
                    visible = hayAlertas,
                    enter = fadeIn(animationSpec = tween(500)) + expandVertically(animationSpec = tween(500))
                ) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Titulo("Alertas")
                            for (op in proximos) {
                                LineaAlerta(
                                    texto = "Evento en ${diasHasta(op.fechaEvento, viewModel.hoy)} día(s): ${op.nombre}",
                                    color = ColorAdvertencia,
                                    onClick = {
                                        viewModel.seleccionar(op.id)
                                        onAbrirOportunidad()
                                    }
                                )
                            }
                            for (op in atrasados) {
                                LineaAlerta(
                                    texto = "Seguimiento atrasado (${op.fechaProximaAccion}): ${op.nombre}",
                                    color = ColorError,
                                    onClick = {
                                        viewModel.seleccionar(op.id)
                                        onAbrirOportunidad()
                                    }
                                )
                            }
                            for (op in sinContacto) {
                                LineaAlerta(
                                    texto = "Sin contacto: ${op.nombre}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    onClick = {
                                        viewModel.seleccionar(op.id)
                                        onAbrirOportunidad()
                                    }
                                )
                            }
                            for (op in sinResultado) {
                                LineaAlerta(
                                    texto = "Registrar resultado (evento del ${op.fechaEvento}): ${op.nombre}",
                                    color = ColorAdvertencia,
                                    onClick = {
                                        viewModel.seleccionar(op.id)
                                        onAbrirOportunidad()
                                    }
                                )
                            }
                            for (op in sinRespuesta) {
                                LineaAlerta(
                                    texto = "Esperando respuesta: ${op.nombre}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    onClick = {
                                        viewModel.seleccionar(op.id)
                                        onAbrirOportunidad()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        viewModel.cerrarSesion()
                        onCerrarSesion()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar sesión")
                }
            }
        }
    }
}

// Una línea de alerta que se puede tocar para abrir la oportunidad
@Composable
fun LineaAlerta(texto: String, color: Color, onClick: () -> Unit) {
    Text(
        text = "• $texto",
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    )
}
