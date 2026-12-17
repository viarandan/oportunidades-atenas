package cl.duoc.oportunidades_atenas.ui.feriados

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.LaunchedEffect
import cl.duoc.oportunidades_atenas.ui.componentes.Cargando
import cl.duoc.oportunidades_atenas.ui.componentes.Titulo
import cl.duoc.oportunidades_atenas.ui.theme.ColorAdvertencia
import cl.duoc.oportunidades_atenas.util.esFeriado
import cl.duoc.oportunidades_atenas.util.fechaIsoATexto

// Tarjeta con los feriados del mes del evento (API externa).
// Sirve para planificar: un evento en feriado puede cambiar el público o la logística.
@Composable
fun SeccionFeriados(
    fechaEvento: String,
    viewModel: FeriadosViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Se piden los feriados al mostrar la tarjeta (y de nuevo si cambia la fecha del evento)
    LaunchedEffect(fechaEvento) {
        viewModel.cargar(fechaEvento)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Titulo("Feriados del mes del evento")
            Text(
                "Fuente: API externa Nager.Date",
                style = MaterialTheme.typography.bodySmall
            )

            when (val actual = estado) {
                is FeriadosUiState.Cargando -> {
                    Cargando()
                }

                is FeriadosUiState.Error -> {
                    Text(actual.mensaje, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { viewModel.cargar(fechaEvento) }) {
                        Text("Reintentar")
                    }
                }

                is FeriadosUiState.Exito -> {
                    if (esFeriado(fechaEvento, actual.feriados)) {
                        Text(
                            "Atención: el evento cae en un día feriado",
                            color = ColorAdvertencia,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (actual.feriados.isEmpty()) {
                        Text("No hay feriados este mes.")
                    }
                    for (feriado in actual.feriados) {
                        Text("${fechaIsoATexto(feriado.date)}: ${feriado.localName}")
                    }
                }
            }
        }
    }
}
