package cl.duoc.oportunidades_atenas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Teal80,
    secondary = Naranjo80,
    tertiary = Gris80
)

private val LightColorScheme = lightColorScheme(
    primary = Teal40,
    secondary = Naranjo40,
    tertiary = Gris40,
    error = ColorError
)

@Composable
fun OportunidadesAtenasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // No usamos colores dinámicos: queremos la misma identidad visual en todos los equipos
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
