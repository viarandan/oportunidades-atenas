package cl.duoc.oportunidades_atenas.ui.oportunidades

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.model.Prioridad
import cl.duoc.oportunidades_atenas.model.TipoOportunidad
import cl.duoc.oportunidades_atenas.ui.componentes.*

@Composable
fun OportunidadesScreen(
    onVolver: () -> Unit,
    onNueva: () -> Unit,
    onAbrir: () -> Unit,
    viewModel: OportunidadesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val texto = uiState.texto
    val estado = uiState.estado
    val prioridad = uiState.prioridad

    // Cada vez que se vuelve a esta pantalla se piden los datos al microservicio
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    val filtradas = viewModel.filtradas(uiState)

    Scaffold(
        topBar = { BarraSuperior(titulo = "Oportunidades", onVolver = onVolver) }
    ) { innerPadding ->
        ContenidoPantalla(innerPadding) {
            item {
                Button(
                    onClick = {
                        viewModel.nueva()
                        onNueva()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Nueva oportunidad")
                }
            }

            // ----- Búsqueda y filtros -----
            item {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { viewModel.cambiarTexto(it) },
                    label = { Text("Buscar (nombre, organización, comuna, fecha...)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item { Titulo("Filtrar por estado") }
            item {
                SelectorOpciones(
                    opciones = EstadoOportunidad.todos,
                    elegido = estado,
                    onElegir = { viewModel.cambiarEstado(it) }
                )
            }
            item { Titulo("Filtrar por prioridad") }
            item {
                SelectorOpciones(
                    opciones = Prioridad.todas,
                    elegido = prioridad,
                    onElegir = { viewModel.cambiarPrioridad(it) }
                )
            }
            item { Titulo("Filtrar por tipo") }
            item {
                SelectorOpciones(
                    opciones = TipoOportunidad.todos,
                    elegido = uiState.tipo,
                    onElegir = { viewModel.cambiarTipo(it) }
                )
            }
            item { Text("Toca un filtro elegido otra vez para quitarlo.", style = MaterialTheme.typography.bodySmall) }

            // ----- Resultados -----
            if (uiState.cargando && uiState.oportunidades.isEmpty()) {
                item { Cargando() }
            }
            if (uiState.error.isNotBlank()) {
                item { ErrorConexion(uiState.error, onReintentar = { viewModel.cargar() }) }
            }
            item { Titulo("${filtradas.size} oportunidad(es)") }
            if (filtradas.isEmpty() && !uiState.cargando && uiState.error.isBlank()) {
                item { Text("No hay oportunidades con esos filtros.") }
            }
            items(filtradas) { item ->
                TarjetaOportunidad(
                    item = item,
                    onClick = {
                        viewModel.seleccionar(item.oportunidad.id)
                        onAbrir()
                    }
                )
            }
        }
    }
}
