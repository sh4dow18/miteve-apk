package app.miteve.core.ui.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceColors
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.compose.ui.graphics.Color
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens

/**
 * Foco D-pad unificado estilo Netflix: anillo blanco 2dp + escala.
 * Todo clicable TV usa este borde + escala ([TvDimens.focusBorderWidth],
 * [TvDimens.focusedScale]) en cards y botones: sin fondos blancos.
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

    /**
     * Colores explícitos: contenedor transparente en TODOS los estados
     * (el inverseSurface por defecto pintaba la card de blanco al enfocar).
     */
    @Composable
    fun surfaceColors(): ClickableSurfaceColors = ClickableSurfaceDefaults.colors(
        containerColor = Color.Transparent,
        contentColor = OnBackgroundDark,
        focusedContainerColor = Color.Transparent,
        focusedContentColor = OnBackgroundDark,
        pressedContainerColor = Color.Transparent,
        pressedContentColor = OnBackgroundDark,
        disabledContainerColor = Color.Transparent,
        disabledContentColor = Gray400,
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
