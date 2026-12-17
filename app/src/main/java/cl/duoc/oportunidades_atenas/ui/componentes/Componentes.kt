package cl.duoc.oportunidades_atenas.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.model.OportunidadConNombres
import cl.duoc.oportunidades_atenas.model.Prioridad
import cl.duoc.oportunidades_atenas.ui.theme.ColorAdvertencia
import cl.duoc.oportunidades_atenas.ui.theme.ColorDeshabilitado
import cl.duoc.oportunidades_atenas.ui.theme.ColorError
import cl.duoc.oportunidades_atenas.ui.theme.ColorExito
import cl.duoc.oportunidades_atenas.ui.theme.ColorInformacion
import cl.duoc.oportunidades_atenas.ui.theme.ColorTextoClaro
import coil3.compose.AsyncImage

// Composables pequeños que reutilizamos en varias pantallas.

// Contenido con scroll de todas las pantallas.
// En un teléfono usa todo el ancho; en una tablet se limita a 600 dp y queda centrado.
@Composable
fun ContenidoPantalla(
    innerPadding: PaddingValues,
    contenido: LazyListScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido
        )
    }
}

@Composable
fun Titulo(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
}

// Ícono rojo que se pone al final de un campo con error (trailingIcon)
@Composable
fun IconoError() {
    Icon(
        imageVector = Icons.Filled.Error,
        contentDescription = "Error",
        tint = MaterialTheme.colorScheme.error
    )
}

// Texto de error con ícono (para errores que no son de un solo campo)
@Composable
fun TextoError(texto: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconoError()
        Text(texto, color = MaterialTheme.colorScheme.error)
    }
}

// Mensaje de confirmación (verde, con ✓) o de error de operación (rojo, con !)
@Composable
fun Mensaje(texto: String, esError: Boolean = false) {
    val color = if (esError) MaterialTheme.colorScheme.error else ColorExito
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (esError) Icons.Filled.Error else Icons.Filled.CheckCircle,
            contentDescription = if (esError) "Error" else "Correcto",
            tint = color
        )
        Text(text = texto, color = color, fontWeight = FontWeight.Bold)
    }
}

// Rectángulo de color con un texto (para estados y prioridades)
@Composable
fun Etiqueta(texto: String, color: Color) {
    Text(
        text = texto,
        color = ColorTextoClaro,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

// Color según el estado de la oportunidad (colores semánticos del tema)
fun colorEstado(estado: String): Color {
    return when (estado) {
        EstadoOportunidad.CONFIRMADA, EstadoOportunidad.REALIZADA -> ColorExito
        EstadoOportunidad.DESCARTADA, EstadoOportunidad.CANCELADA -> ColorError
        EstadoOportunidad.CONTACTO_PENDIENTE -> ColorAdvertencia
        EstadoOportunidad.IDENTIFICADA -> ColorDeshabilitado
        else -> ColorInformacion
    }
}

fun colorPrioridad(prioridad: String): Color {
    return when (prioridad) {
        Prioridad.ALTA -> ColorError
        Prioridad.MEDIA -> ColorAdvertencia
        else -> ColorDeshabilitado
    }
}

// Botón para elegir una opción: relleno si está elegida, con borde si no
@Composable
fun BotonOpcion(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val relleno = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    if (seleccionado) {
        Button(onClick = onClick, modifier = modifier, contentPadding = relleno) {
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier, contentPadding = relleno) {
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

// Grupo de opciones en filas de 2 botones (chunked(2) parte la lista de a 2)
@Composable
fun SelectorOpciones(
    opciones: List<String>,
    elegido: String,
    onElegir: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (fila in opciones.chunked(2)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (opcion in fila) {
                    BotonOpcion(
                        texto = opcion,
                        seleccionado = opcion == elegido,
                        onClick = { onElegir(opcion) },
                        modifier = Modifier.weight(1f)
                    )
                }
                // si la fila quedó con un solo botón, se rellena el espacio
                if (fila.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// Recuadro con un número grande (indicadores del inicio)
@Composable
fun TarjetaIndicador(valor: Int, etiqueta: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(etiqueta, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun TarjetaOportunidad(item: OportunidadConNombres, onClick: () -> Unit) {
    val op = item.oportunidad
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiqueta(op.estado, colorEstado(op.estado))
                Etiqueta("Prioridad ${op.prioridad}", colorPrioridad(op.prioridad))
            }
            Text(op.nombre, style = MaterialTheme.typography.titleMedium)
            Text("${item.organizacion} · ${op.tipo}")
            Text("${op.fechaEvento} · ${op.comuna}, ${op.region}")
            Text("Responsable: ${item.responsable}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

// Muestra una fotografía a partir de su URI, igual que en FotoMotion (Coil)
@Composable
fun FotoEvento(uri: String) {
    AsyncImage(
        model = uri,
        contentDescription = "Foto del evento",
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp)),
        contentScale = ContentScale.Fit
    )
}

// Se muestra cuando alguien intenta ver algo que no le corresponde
@Composable
fun SinAcceso(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextoError("No tienes acceso a esta información.")
    }
}

// ---------- Estados de carga y error del microservicio ----------

// Se muestra mientras se esperan los datos del microservicio
@Composable
fun Cargando(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

// Servidor apagado o sin conexión: mensaje y botón para intentar otra vez
@Composable
fun ErrorConexion(texto: String, onReintentar: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextoError(texto)
        OutlinedButton(onClick = onReintentar) {
            Text("Reintentar")
        }
    }
}

// Pregunta "¿Eliminar...?" con los botones Sí / Cancelar
@Composable
fun ConfirmarEliminar(pregunta: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextoError(pregunta)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f)
            ) {
                Text("Sí, eliminar")
            }
            OutlinedButton(onClick = onCancelar, modifier = Modifier.weight(1f)) {
                Text("Cancelar")
            }
        }
    }
}
