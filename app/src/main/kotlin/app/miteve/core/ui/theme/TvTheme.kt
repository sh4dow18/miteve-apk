package app.miteve.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme as TvMaterialTheme
import androidx.tv.material3.darkColorScheme as tvDarkColorScheme

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvMiteveTheme(content: @Composable () -> Unit) {
    TvMaterialTheme(
        colorScheme = tvDarkColorScheme(
            primary = MiteveRed,
            background = BackgroundDark,
            surface = SurfaceDark,
            onSurface = OnSurfaceDark,
        ),
        content = content,
    )
}
