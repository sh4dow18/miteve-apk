package app.miteve.core.ui.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Glow
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens

/**
 * Foco D-pad unificado (Fase A réplica web: anillo blanco 2dp + sombra).
 * Todo clicable TV usa este borde + escala + glow: mismos tokens
 * ([TvDimens.focusBorderWidth], [TvDimens.focusedScale],
 * [TvDimens.focusGlowElevation]) en cards, botones y chips.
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

    fun glow() = ClickableSurfaceDefaults.glow(
        glow = Glow.None,
        focusedGlow = Glow(
            elevationColor = OnBackgroundDark,
            elevation = TvDimens.focusGlowElevation,
        ),
        pressedGlow = Glow(
            elevationColor = OnBackgroundDark,
            elevation = TvDimens.focusGlowElevation,
        ),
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
