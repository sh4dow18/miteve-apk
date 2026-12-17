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
 * Touch equivalent of [app.miteve.core.ui.tv.TvFocus] (Phase 1 TV→mobile):
 * pressed/selected are read via a subtle border highlight, no scale,
 * no washes and transparent container by default.
 */
object TouchStates {
    /** Subtle pressed/selected ring (TV uses solid 2dp white). */
    val BorderWidth = 1.dp

    /** Near-white border over dark background, barely visible at rest. */
    const val HighlightAlpha = 0.6f

    @Composable
    fun borderColor(active: Boolean): Color =
        if (active) {
            OnBackgroundDark.copy(alpha = HighlightAlpha)
        } else {
            Color.Transparent
        }

    /**
     * Rounded outline that only appears on pressed/selected. The
     * container is provided by each component (transparent by default).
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
