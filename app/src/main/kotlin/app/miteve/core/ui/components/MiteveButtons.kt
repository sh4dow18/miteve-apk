package app.miteve.core.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.GrayOverlay
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.OnBackgroundDark

/**
 * Botones táctiles reutilizables, espejo pressed del patrón TV (Fase 1):
 * primario rojo [MiteveRed]→blanco invertido en pressed, secundario gris
 * [GrayOverlay] con el mismo swap. Sin escala, sin lavados.
 * ContentPadding h=32 v=8, altura mínima táctil 44dp.
 */
@Composable
fun MitevePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    MiteveButtonBase(
        text = text,
        onClick = onClick,
        idleContainer = MiteveRed,
        idleContent = OnBackgroundDark,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun MiteveSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    MiteveButtonBase(
        text = text,
        onClick = onClick,
        idleContainer = GrayOverlay,
        idleContent = OnBackgroundDark,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
private fun MiteveButtonBase(
    text: String,
    onClick: () -> Unit,
    idleContainer: androidx.compose.ui.graphics.Color,
    idleContent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (pressed) OnBackgroundDark else idleContainer,
            contentColor = if (pressed) BackgroundDark else idleContent,
            disabledContainerColor = idleContainer.copy(alpha = 0.4f),
            disabledContentColor = idleContent.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
        modifier = modifier.heightIn(min = 44.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
    }
}
