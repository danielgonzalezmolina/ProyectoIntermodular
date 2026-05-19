package com.dandare.proyectointermodular.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

/**
 * Enumerado que representa los modos de tema disponibles en la aplicación.
 *
 * @author Daniel González Molina
 */
enum class ThemeMode {
    /** Tema claro forzado. */
    LIGHT,
    /** Tema oscuro forzado. */
    DARK,
    /** Sigue el tema configurado en el sistema operativo. */
    SYSTEM
}

val LocalThemeModeState: ProvidableCompositionLocal<MutableState<ThemeMode>> = staticCompositionLocalOf {
    error("No ThemeModeState provided")
}

private val GameVaultDarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = Error,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

private val GameVaultLightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0FFF8),
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Color(0xFF475E78),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3E4FF),
    onSecondaryContainer = Color(0xFF001C38),
    background = Color(0xFFF8FAFF),
    surface = Color.White,
    onBackground = Color(0xFF0B1326),
    onSurface = Color(0xFF0B1326),
    surfaceVariant = Color(0xFFE2E2E6),
    onSurfaceVariant = Color(0xFF44474E),
    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC4C6D0)
)

/**
 * Tema principal de la aplicación GameVault basado en Material Design 3.
 *
 * Proporciona el esquema de colores y tipografía a todo el árbol de Composables.
 * El modo de tema se gestiona mediante un estado mutable accesible a través de
 * [LocalThemeModeState], lo que permite cambiarlo desde cualquier pantalla sin reiniciar.
 *
 * @param content Contenido Composable al que se aplica el tema.
 *
 * @author Daniel González Molina
 */
@Composable
fun ProyectoIntermodularTheme(
    content: @Composable () -> Unit
) {
    val themeModeState = remember { mutableStateOf(ThemeMode.DARK) }
    
    val colorScheme = when (themeModeState.value) {
        ThemeMode.LIGHT -> GameVaultLightColorScheme
        ThemeMode.DARK -> GameVaultDarkColorScheme
        ThemeMode.SYSTEM -> if (isSystemInDarkTheme()) GameVaultDarkColorScheme else GameVaultLightColorScheme
    }

    CompositionLocalProvider(LocalThemeModeState provides themeModeState) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
