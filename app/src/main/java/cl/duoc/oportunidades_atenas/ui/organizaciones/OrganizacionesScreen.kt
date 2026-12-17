package cl.duoc.oportunidades_atenas.ui.organizaciones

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
import cl.duoc.oportunidades_atenas.ui.componentes.*

@Composable
fun OrganizacionesScreen(
    onVolver: () -> Unit,
    onNuevaOrganizacion: () -> Unit,
    onNuevoContacto: () -> Unit,
    viewModel: OrganizacionesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val organizaciones = uiState.organizaciones
    val contactos = uiState.contactos
    val busqueda = uiState.busqueda

    // Al volver de "Nueva organización" o "Nuevo contacto" se ve lo recién guardado
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    val filtradas = viewModel.filtradas(organizaciones, busqueda)

    Scaffold(
        topBar = { BarraSuperior(titulo = "Organizaciones", onVolver = onVolver) }
    ) { innerPadding ->
        ContenidoPantalla(innerPadding) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onNuevaOrganizacion() }, modifier = Modifier.weight(1f)) {
                        Text("Nueva organización")
                    }
                    OutlinedButton(onClick = { onNuevoContacto() }, modifier = Modifier.weight(1f)) {
                        Text("Nuevo contacto")
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { viewModel.cambiarBusqueda(it) },
                    label = { Text("Buscar por nombre, tipo, comuna o región") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item { Titulo("${filtradas.size} organización(es)") }

            items(filtradas) { organizacion ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(organizacion.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("${organizacion.tipo} · ${organizacion.comuna}, ${organizacion.region}")

                        val suyos = viewModel.contactosDe(organizacion.id, contactos)
                        if (suyos.isEmpty()) {
                            Text("Sin contactos registrados.", style = MaterialTheme.typography.bodySmall)
                        }
                        for (contacto in suyos) {
                            HorizontalDivider()
                            Text(contacto.nombre, style = MaterialTheme.typography.titleSmall)
                            Text("${contacto.cargo} · Área: ${contacto.area}", style = MaterialTheme.typography.bodySmall)
                            Text("${contacto.correo} · ${contacto.telefono}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
