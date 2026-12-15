package app.miteve.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.FullHdBlue
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SdAmber
import app.miteve.core.ui.theme.SurfaceVariantDark

/**
 * Píldoras y chips táctiles, espejo de la TV (Fase 1 TV→móvil, sin foco
 * D-pad): píldora de resolución con los colores TV (Full HD [FullHdBlue],
 * SD [SdAmber], AUTO [Gray400], fondo [BackgroundDark] al 50%, borde 1dp,
 * radio 50) y chip con seleccionado [AccentRed].
 */

/** Calidad renderizada, con los mismos cortes y colores que la TV. */
enum class MobileResolution {
    FULL_HD,
    SD,
    AUTO,
}

@Composable
fun MiteveResolutionPill(
    resolution: MobileResolution,
    modifier: Modifier = Modifier,
) {
    val label: String
    val tint: Color
    when (resolution) {
        MobileResolution.FULL_HD -> {
            label = "Full HD"
            tint = FullHdBlue
        }

        MobileResolution.SD -> {
            label = "SD"
            tint = SdAmber
        }

        MobileResolution.AUTO -> {
            label = "AUTO"
            tint = Gray400
        }
    }
    MitevePill(
        text = label,
        accent = tint,
        modifier = modifier,
    )
}

@Composable
fun MitevePill(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, accent, RoundedCornerShape(50))
            .background(BackgroundDark.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = if (accent == Gray400) OnBackgroundDark else accent,
        )
    }
}

@Composable
fun MiteveSelectChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    // Espejo del chipColors TV (SuggestTvScreen 134-143): reposo gris neutro
    // sólido (BackgroundDark al 40% quedaba casi invisible y con tinte frío
    // sobre fondos oscuros), seleccionado rojo, y foco/pressed en blanco
    // con contenido oscuro. Sin zoom, sin lavados.
    val active = pressed || focused
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier.onFocusChanged { focused = it.isFocused },
        enabled = enabled,
        interactionSource = interactionSource,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = if (active) OnBackgroundDark else SurfaceVariantDark,
            labelColor = if (active) BackgroundDark else OnBackgroundDark,
            selectedContainerColor = if (active) OnBackgroundDark else AccentRed,
            selectedLabelColor = if (active) BackgroundDark else OnBackgroundDark,
            disabledContainerColor = SurfaceVariantDark.copy(alpha = 0.4f),
            disabledLabelColor = Gray400,
        ),
        label = label,
    )
}
