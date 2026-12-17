package cl.duoc.oportunidades_atenas.ui.formoportunidad

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.oportunidades_atenas.model.Prioridad
import cl.duoc.oportunidades_atenas.model.TipoOportunidad
import cl.duoc.oportunidades_atenas.ui.componentes.*
import cl.duoc.oportunidades_atenas.ui.theme.ColorExito
import cl.duoc.oportunidades_atenas.util.crearUriFotografia

@Composable
fun FormOportunidadScreen(
    onVolver: () -> Unit,
    viewModel: FormOportunidadViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val esEdicion = viewModel.esEdicion()

    // ===== RECURSOS NATIVOS (igual que en FotoMotion) =====
    val context = LocalContext.current

    // 1. Photo Picker: elegir una foto de la galería, sin pedir permisos
    val selectorFotos = rememberLauncherForActivityResult(
        contract = PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            // Permiso PERSISTENTE: la foto se sigue viendo aunque se cierre la app
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            viewModel.cambiarFoto(uri.toString())
        }
    }

    // 2. Cámara: la app de cámara guarda la foto en el URI que le damos
    var uriPendiente by rememberSaveable { mutableStateOf<Uri?>(null) }
    val camaraLauncher = rememberLauncherForActivityResult(
        contract = TakePicture()
    ) { exito ->
        val uri = uriPendiente
        if (exito && uri != null) viewModel.cambiarFoto(uri.toString())
        uriPendiente = null
    }

    // ===== ANIMACIÓN: los botones de foto cambian de color cuando ya hay foto =====
    val hayFoto = uiState.fotoUri.isNotBlank()
    val colorBotonFoto by animateColorAsState(
        targetValue = if (hayFoto) ColorExito else MaterialTheme.colorScheme.primary,
        animationSpec = tween(durationMillis = 600),
        label = "Color de los botones de foto"
    )

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = if (esEdicion) "Editar oportunidad" else "Nueva oportunidad",
                onVolver = onVolver
            )
        }
    ) { innerPadding ->
        if (uiState.sinAcceso) {
            SinAcceso(Modifier.padding(innerPadding))
        } else {
            ContenidoPantalla(innerPadding) {
                // Mientras se piden los datos (organizaciones y, al editar, la oportunidad)
                if (uiState.cargando) {
                    item { Cargando() }
                }
                // ----- 1. Datos generales -----
                item { Titulo("1. Datos de la oportunidad") }
                item {
                    OutlinedTextField(
                        value = uiState.nombre,
                        onValueChange = { viewModel.cambiarNombre(it) },
                        label = { Text("Nombre del evento") },
                        isError = uiState.errorNombre,
                        supportingText = { if (uiState.errorNombre) Text("Entre 3 y 60 caracteres") },
                        trailingIcon = { if (uiState.errorNombre) IconoError() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = uiState.descripcion,
                        onValueChange = { viewModel.cambiarDescripcion(it) },
                        label = { Text("Descripción") },
                        isError = uiState.errorDescripcion,
                        supportingText = { if (uiState.errorDescripcion) Text("La descripción es obligatoria") },
                        trailingIcon = { if (uiState.errorDescripcion) IconoError() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item { Text("Tipo de evento") }
                item {
                    SelectorOpciones(
                        opciones = TipoOportunidad.todos,
                        elegido = uiState.tipo,
                        onElegir = { viewModel.cambiarTipo(it) }
                    )
                }
                if (uiState.errorTipo) {
                    item { TextoError("Elige el tipo de evento") }
                }

                // ----- 2. Organización -----
                item { Titulo("2. Organización responsable") }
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

                // Contacto ficticio de esa organización (opcional)
                if (uiState.organizacionId != 0) {
                    val contactos = viewModel.contactosDeOrganizacion()
                    item { Text("Contacto de la organización (opcional)") }
                    if (contactos.isEmpty()) {
                        item {
                            Text(
                                "Esta organización no tiene contactos. Puedes agregarlos en Organizaciones → Nuevo contacto.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        item {
                            SelectorOpciones(
                                opciones = contactos.map { it.nombre },
                                elegido = viewModel.nombreContacto(),
                                onElegir = { viewModel.elegirContacto(it) }
                            )
                        }
                    }
                }

                // ----- 3. Fecha y ubicación -----
                item { Titulo("3. Fecha y ubicación") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = uiState.fechaEvento,
                            onValueChange = { viewModel.cambiarFecha(it) },
                            label = { Text("Fecha (dd/mm/aaaa)") },
                            isError = uiState.errorFecha,
                            supportingText = { if (uiState.errorFecha) Text("Fecha inválida") },
                            trailingIcon = { if (uiState.errorFecha) IconoError() },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = uiState.horario,
                            onValueChange = { viewModel.cambiarHorario(it) },
                            label = { Text("Horario") },
                            isError = uiState.errorHorario,
                            supportingText = { if (uiState.errorHorario) Text("Obligatorio") },
                            trailingIcon = { if (uiState.errorHorario) IconoError() },
                            modifier = Modifier.weight(1f)
                        )
                    }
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

                // ----- 4. Público y prioridad -----
                item { Titulo("4. Público y prioridad") }
                item {
                    OutlinedTextField(
                        value = uiState.publico,
                        onValueChange = { viewModel.cambiarPublico(it) },
                        label = { Text("Público esperado (personas)") },
                        isError = uiState.errorPublico,
                        supportingText = { if (uiState.errorPublico) Text("Ingresa un número entre 1 y 1.000.000") },
                        trailingIcon = { if (uiState.errorPublico) IconoError() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    SelectorOpciones(
                        opciones = Prioridad.todas,
                        elegido = uiState.prioridad,
                        onElegir = { viewModel.cambiarPrioridad(it) }
                    )
                }
                if (uiState.errorPrioridad) {
                    item { TextoError("Elige la prioridad") }
                }

                // ----- Solo el supervisor asigna el responsable -----
                if (viewModel.esSupervisor) {
                    item { Titulo("Responsable (ejecutivo)") }
                    item {
                        SelectorOpciones(
                            opciones = uiState.ejecutivos.map { it.nombre },
                            elegido = viewModel.nombreResponsable(),
                            onElegir = { viewModel.elegirResponsable(it) }
                        )
                    }
                }

                // ----- 5. Condiciones y observaciones (opcionales) -----
                item { Titulo("5. Condiciones y observaciones") }
                item {
                    OutlinedTextField(
                        value = uiState.condiciones,
                        onValueChange = { viewModel.cambiarCondiciones(it) },
                        label = { Text("Condiciones: espacio, requisitos... (opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = uiState.costo,
                        onValueChange = { viewModel.cambiarCosto(it) },
                        label = { Text("Costo referencial ficticio en pesos (opcional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = uiState.errorCosto,
                        supportingText = { if (uiState.errorCosto) Text("Ingresa un número entre 0 y 100.000.000, sin puntos") },
                        trailingIcon = { if (uiState.errorCosto) IconoError() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = uiState.observaciones,
                        onValueChange = { viewModel.cambiarObservaciones(it) },
                        label = { Text("Observaciones (opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // ----- 6. Foto del afiche o del lugar -----
                item { Titulo("6. Foto del afiche o del lugar (opcional)") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                selectorFotos.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colorBotonFoto),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Galería")
                        }
                        Button(
                            onClick = {
                                try {
                                    val nuevaUri = crearUriFotografia(context)
                                    uriPendiente = nuevaUri
                                    camaraLauncher.launch(nuevaUri)
                                } catch (e: Exception) {
                                    uriPendiente = null
                                    e.printStackTrace()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colorBotonFoto),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cámara")
                        }
                    }
                }
                item {
                    // La foto aparece de forma progresiva
                    AnimatedVisibility(
                        visible = hayFoto,
                        enter = fadeIn(animationSpec = tween(600)) + expandVertically(animationSpec = tween(600)),
                        exit = fadeOut(animationSpec = tween(300)) + shrinkVertically(animationSpec = tween(300))
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FotoEvento(uiState.fotoUri)
                            TextButton(onClick = { viewModel.quitarFoto() }) {
                                Text("Quitar foto")
                            }
                        }
                    }
                }

                // ----- Guardar -----
                if (!uiState.guardada) {
                    item {
                        Button(onClick = { viewModel.guardar() }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (esEdicion) "Guardar cambios" else "Registrar oportunidad")
                        }
                    }
                }
                // Confirmación (verde) o error (rojo): aparece suavemente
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
}
