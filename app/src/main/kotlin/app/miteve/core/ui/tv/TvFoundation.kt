package app.miteve.core.ui.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens

/**
 * Foco D-pad unificado (Fase 2). Todo clicable TV usa este borde + escala:
 * mismos tokens ([TvDimens.focusBorderWidth], [TvDimens.focusedScale]) en
 * cards, botones y chips, para que el foco se vea igual en toda la app.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
object TvFocus {
    @Composable
    fun border() = ClickableSurfaceDefaults.border(
        focusedBorder = Border(
            border = BorderStroke(TvDimens.focusBorderWidth, OnBackgroundDark),
        ),
    )

    @Composable
    fun scale() = ClickableSurfaceDefaults.scale(
        focusedScale = TvDimens.focusedScale,
    )
}

/**
 * Safe-area TV (overscan único). Vive SOLO en el contenedor raíz de cada
 * pantalla TV; los componentes internos (rows, hero, cards) no repiten padding.
 */
fun Modifier.tvSafeArea(): Modifier = padding(
    horizontal = TvDimens.safeAreaHorizontal,
    vertical = TvDimens.safeAreaVertical,
)
