package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.components.MiteveCircleIconButton
import app.miteve.core.ui.components.MitevePrimaryButton
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.Gray600
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.StarYellow
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.White90
import app.miteve.domain.model.Content
import coil.compose.AsyncImage
import java.util.Locale

/**
 * Héroe móvil espejo de [HeroSectionTv] (Fase 2 TV→móvil): backdrop
 * full-bleed + tráiler ([TvTrailerPlayer], agnóstico a TV) con mute táctil,
 * doble scrim, 10 estrellas fijas + `(x.x)`, CTAs táctiles y colchón
 * anti-solape abajo para la primera fila.
 *
 * [playLabel] permite etiquetas dinámicas (detalle: "Continuar Viendo…").
 * Con [showInfoButton] = false y [extraActions] el detalle reutiliza el
 * mismo hero con favorito/descarga (Fase 3).
 */
@Composable
fun HeroSectionMobile(
    content: Content,
    onPlay: () -> Unit,
    onDetail: () -> Unit,
    modifier: Modifier = Modifier,
    playLabel: String = "Reproducir",
    showInfoButton: Boolean = true,
    extraActions: (@Composable RowScope.() -> Unit)? = null,
    commentsLabel: String? = null,
    onCommentsClick: (() -> Unit)? = null,
) {
    val art = content.background.ifBlank { content.displayArtwork }
    val trailer = content.trailer
    var muted by rememberSaveable { mutableStateOf(true) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 400.dp)
            .clipToBounds()
            .background(SurfaceVariantDark),
    ) {
        if (art.isBlank() && trailer.isBlank()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = content.title.firstOrNull()?.uppercase() ?: "•",
                    style = MaterialTheme.typography.displayLarge,
                    color = Gray400,
                )
            }
        } else {
            AsyncImage(
                model = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (trailer.isNotBlank()) {
                TvTrailerPlayer(
                    url = trailer,
                    muted = muted,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        if (trailer.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 8.dp, end = 16.dp),
            ) {
                MiteveCircleIconButton(
                    icon = if (muted) {
                        Icons.AutoMirrored.Filled.VolumeOff
                    } else {
                        Icons.AutoMirrored.Filled.VolumeUp
                    },
                    contentDescription = if (muted) "Activar sonido" else "Silenciar",
                    onClick = { muted = !muted },
                    primary = false,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to BackgroundDark,
                        0.5f to BackgroundDark.copy(alpha = 0.1f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to Color.Transparent,
                        1f to BackgroundDark,
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 64.dp),
        ) {
            Text(
                text = content.title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.8f),
                        offset = Offset(2f, 3f),
                        blurRadius = 6f,
                    ),
                ),
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = content.description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.95f),
                        offset = Offset(2f, 3f),
                        blurRadius = 8f,
                    ),
                ),
                color = White90,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                HeroStars(rating = content.rating)
                Text(
                    text = "(%.1f)".format(Locale.US, content.rating),
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                    modifier = Modifier.padding(start = 6.dp),
                )
                if (content.age > 0) {
                    Text(
                        text = "+${content.age}",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnBackgroundDark,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .border(
                                width = 2.dp,
                                color = Gray400,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
                if (content.year > 0) {
                    Text(
                        text = "${content.year}",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnBackgroundDark,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                if (commentsLabel != null && onCommentsClick != null) {
                    Text(
                        text = commentsLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = Gray400,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clickable(onClick = onCommentsClick),
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(top = 16.dp)
                    .horizontalScroll(rememberScrollState()),
            ) {
                MitevePrimaryButton(
                    text = if (content.comingSoon) "Próximamente" else playLabel,
                    onClick = onPlay,
                    enabled = !content.comingSoon,
                    leadingIcon = Icons.Filled.PlayArrow,
                    compact = true,
                )
                if (showInfoButton) {
                    MiteveSecondaryButton(
                        text = "Más información",
                        onClick = onDetail,
                        leadingIcon = Icons.Filled.Info,
                        compact = true,
                    )
                }
                extraActions?.invoke(this)
            }
        }
    }
}

/**
 * Estrellas web (Stars.tsx): 10 fijas en escala 0-10, amarillas las
 * completas y grises el resto. Espejo táctil de TvHeroStars.
 */
@Composable
private fun HeroStars(rating: Float) {
    val full = rating.toInt().coerceIn(0, 10)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(10) { index ->
            Icon(
                imageVector = if (index < full) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = if (index < full) StarYellow else Gray600,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
