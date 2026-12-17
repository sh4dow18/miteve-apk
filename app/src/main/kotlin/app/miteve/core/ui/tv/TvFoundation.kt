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
 * Netflix-style D-pad focus: 2dp white ring, no scaling or washes.
 * Every TV clickable uses this border ([TvDimens.focusBorderWidth]).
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
    fun scaleNone() = ClickableSurfaceDefaults.scale(
        focusedScale = 1f,
    )

    /**
     * Explicit colors: transparent container in ALL states
     * (the default inverseSurface painted the card white on focus).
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
 * TV safe-area (single overscan). Lives ONLY on the root container of each
 * TV screen; inner components (rows, hero, cards) do not repeat padding.
 */
fun Modifier.tvSafeArea(): Modifier = padding(
    horizontal = TvDimens.safeAreaHorizontal,
    vertical = TvDimens.safeAreaVertical,
)
