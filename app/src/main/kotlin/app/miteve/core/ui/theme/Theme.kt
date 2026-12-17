package app.miteve.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkScheme = darkColorScheme(
    primary = MiteveRed,
    onPrimary = OnBackgroundDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Gray300,
    secondary = OnBackgroundDark,
    secondaryContainer = AccentRed,
    onSecondaryContainer = OnBackgroundDark,
    surfaceContainer = SurfaceDark,
    tertiary = Gray400,
)

private val LightScheme = lightColorScheme(
    primary = MiteveRed,
    background = BackgroundDark,
    surface = SurfaceDark,
)

@Composable
fun MiteveTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = MiteveTypography,
        content = content,
    )
}
