package app.miteve.core.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.GrayOverlay
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.OnBackgroundDark

/**
 * Reusable touch buttons, mirror of the TV pattern (Phase 1 + Phase A):
 * primary red [MiteveRed]→inverted white on pressed/focus, secondary
 * gray [GrayOverlay] with the same swap. No scale, no washes.
 * ContentPadding h=32 v=8, minimum touch height 44dp (`compact = true`:
 * h=20 v=6, 40dp, bodyMedium text for single-line rows like the hero).
 */
@Composable
fun MitevePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    compact: Boolean = false,
) {
    MiteveButtonBase(
        text = text,
        onClick = onClick,
        idleContainer = MiteveRed,
        idleContent = OnBackgroundDark,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = leadingIcon,
        compact = compact,
    )
}

@Composable
fun MiteveSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    compact: Boolean = false,
) {
    MiteveButtonBase(
        text = text,
        onClick = onClick,
        idleContainer = GrayOverlay,
        idleContent = OnBackgroundDark,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = leadingIcon,
        compact = compact,
    )
}

/** Icon-only circular button (mute, compact play): same swap on pressed/focus. */
@Composable
fun MiteveCircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var focused by remember { mutableStateOf(false) }
    val active = pressed || focused
    val idleContainer = if (primary) GrayOverlay else BackgroundDark.copy(alpha = 0.4f)
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) OnBackgroundDark else idleContainer,
            contentColor = if (active) BackgroundDark else OnBackgroundDark,
            disabledContainerColor = idleContainer.copy(alpha = 0.4f),
            disabledContentColor = OnBackgroundDark.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .onFocusChanged { focused = it.isFocused },
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun MiteveButtonBase(
    text: String,
    onClick: () -> Unit,
    idleContainer: androidx.compose.ui.graphics.Color,
    idleContent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    compact: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var focused by remember { mutableStateOf(false) }
    val active = pressed || focused
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) OnBackgroundDark else idleContainer,
            contentColor = if (active) BackgroundDark else idleContent,
            disabledContainerColor = idleContainer.copy(alpha = 0.4f),
            disabledContentColor = idleContent.copy(alpha = 0.6f),
        ),
        contentPadding = if (compact) {
            PaddingValues(horizontal = 20.dp, vertical = 6.dp)
        } else {
            PaddingValues(horizontal = 32.dp, vertical = 8.dp)
        },
        modifier = modifier
            .heightIn(min = if (compact) 40.dp else 44.dp)
            .onFocusChanged { focused = it.isFocused },
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = text,
            // includeFontPadding=false + trimmed line height: without it the
            // font's asymmetric top padding shifts glyphs above center in Y.
            style = (if (compact) {
                MaterialTheme.typography.bodyMedium
            } else {
                MaterialTheme.typography.titleMedium
            }).copy(
                lineHeight = (if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium).fontSize,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.None,
                ),
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            // Optical Y-centering: glyphs sit ~4dp above pill center (measured
            // on device); offset shifts them without growing the pill.
            modifier = (if (leadingIcon != null) {
                Modifier.padding(start = 8.dp)
            } else {
                Modifier
            }).offset(y = 4.dp),
        )
    }
}
