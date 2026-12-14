package app.miteve.core.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.GrayOverlay
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.OnBackgroundDark

/**
 * Botones táctiles reutilizables, espejo del patrón TV (Fase 1 + Fase A):
 * primario rojo [MiteveRed]→blanco invertido en pressed/foco, secundario
 * gris [GrayOverlay] con el mismo swap. Sin escala, sin lavados.
 * ContentPadding h=32 v=8, altura mínima táctil 44dp (`compact = true`:
 * h=20 v=6, 40dp, texto bodyMedium para filas de una línea como el hero).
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

/** Botón circular solo-icono (mute, play compacto): mismo swap en pressed/foco. */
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
            style = if (compact) {
                MaterialTheme.typography.bodyMedium
            } else {
                MaterialTheme.typography.titleMedium
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = if (leadingIcon != null) {
                Modifier.padding(start = 8.dp)
            } else {
                Modifier
            },
        )
    }
}
