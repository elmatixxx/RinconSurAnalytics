package cl.duocuc.rinconsuranalytics.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Claro = lightColorScheme(
    primary = Petroleo,
    onPrimary = Color.White,
    primaryContainer = PetroleoClaro,
    onPrimaryContainer = PetroleoOscuro,
    secondary = Naranjo,
    onSecondary = Color.White,
    secondaryContainer = NaranjoClaro,
    onSecondaryContainer = Color(0xFF4A1E00),
    background = Arena,
    surface = Arena,
    surfaceVariant = ArenaOscura,
    surfaceContainerLow = Color.White,          // tarjetas
    surfaceContainer = ArenaOscura,             // barra inferior y menús
    surfaceContainerHigh = Arena,               // diálogos
    surfaceContainerHighest = ArenaOscura
)

private val Oscuro = darkColorScheme(
    primary = Celeste,
    onPrimary = PetroleoOscuro,
    primaryContainer = Petroleo,
    onPrimaryContainer = PetroleoClaro,
    secondary = NaranjoSuave,
    onSecondary = Color(0xFF4A1E00),
    secondaryContainer = Color(0xFF6B3208),
    onSecondaryContainer = NaranjoClaro,
    background = Noche,
    surface = Noche,
    surfaceVariant = NocheClara,
    surfaceContainerLow = NocheClara,
    surfaceContainer = NocheClara,
    surfaceContainerHigh = NocheClara,
    surfaceContainerHighest = NocheClara
)

/** No usa los colores dinámicos de Android 12+ para mantener la marca en todos los teléfonos. */
@Composable
fun RinconSurAnalyticsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) Oscuro else Claro,
        typography = Typography,
        content = content
    )
}
