package app.miteve.core.ui.touch

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.theme.OnBackgroundDark

/**
 * Equivalente táctil de [app.miteve.core.ui.tv.TvFocus] (Fase 1 TV→móvil):
 * pressed/selected se leen por un highlight de borde sutil, sin escala,
 * sin lavados y con contenedor transparente por defecto.
 */
object TouchStates {
    /** Anillo sutil de pressed/selected (TV usa 2dp blanco sólido). */
    val BorderWidth = 1.dp

    /** Borde casi blanco sobre fondo oscuro, apenas visible en reposo. */
    const val HighlightAlpha = 0.6f

    @Composable
    fun borderColor(active: Boolean): Color =
        if (active) {
            OnBackgroundDark.copy(alpha = HighlightAlpha)
        } else {
            Color.Transparent
        }

    /**
     * Contorno redondeado que solo aparece en pressed/selected. El
     * contenedor lo pone cada componente (transparente por defecto).
     */
    @Composable
    fun Modifier.touchOutline(
        active: Boolean,
        shape: Shape = RoundedCornerShape(12.dp),
    ): Modifier = border(
        BorderStroke(BorderWidth, borderColor(active)),
        shape,
    )
}
