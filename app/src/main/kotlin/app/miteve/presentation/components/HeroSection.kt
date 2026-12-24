package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.miteve.R
import app.miteve.core.ui.components.MiteveCircleIconButton
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray300
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.domain.model.Content
import coil.compose.AsyncImage

@Composable
fun HeroSection(
    content: Content,
    onPlay: () -> Unit,
    onDetail: () -> Unit,
    modifier: Modifier = Modifier,
    showActions: Boolean = true,
) {
    val art = content.background.ifBlank { content.displayArtwork }
    // Autoplay always muted at start; the button tap is the user gesture
    // that allows re-enabling audio (see TvTrailerPlayer).
    var muted by rememberSaveable { mutableStateOf(true) }
    // "Más información": light gray + black letters at rest and on focus.
    val infoInteraction = remember { MutableInteractionSource() }
    val infoPressed by infoInteraction.collectIsPressedAsState()
    var infoFocused by remember { mutableStateOf(false) }
    val infoActive = infoPressed || infoFocused
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
        ) {
            AsyncImage(
                model = art,
                contentDescription = content.title,
                placeholder = painterResource(R.drawable.ic_image_placeholder),
                error = painterResource(R.drawable.ic_image_placeholder),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (content.trailer.isNotBlank()) {
                TvTrailerPlayer(
                    url = content.trailer,
                    muted = muted,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            // TV-style bottom gradient: blends the backdrop to BackgroundDark
            // so no face/object from the art touches the buttons.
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
            if (content.trailer.isNotBlank()) {
                MiteveCircleIconButton(
                    icon = if (muted) {
                        Icons.AutoMirrored.Filled.VolumeOff
                    } else {
                        Icons.AutoMirrored.Filled.VolumeUp
                    },
                    contentDescription = if (muted) "Activar sonido" else "Silenciar",
                    onClick = { muted = !muted },
                    primary = false,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 16.dp),
                )
            }
        }
        Text(
            text = content.title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            MiteveStars(rating = content.rating)
            AssistChip(
                onClick = {},
                label = { Text(text = "+${content.age}") },
                modifier = Modifier.padding(start = 8.dp),
            )
            Text(
                text = "${content.year}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        content.tagline?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = "\"$it\"",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        Text(
            text = content.description,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        // Detail mounts its own 2x2 grid (see DetailScreen hero-actions).
        if (showActions) {
            Row(
                modifier = Modifier.padding(16.dp),
            ) {
            Button(
                onClick = onPlay,
                enabled = !content.comingSoon,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = if (content.comingSoon) "Próximamente" else "Reproducir",
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Button(
                onClick = onDetail,
                interactionSource = infoInteraction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (infoActive) OnBackgroundDark else Gray300,
                    contentColor = BackgroundDark,
                    disabledContainerColor = Gray300.copy(alpha = 0.4f),
                    disabledContentColor = BackgroundDark.copy(alpha = 0.6f),
                ),
                modifier = Modifier.onFocusChanged { infoFocused = it.isFocused },
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Más información",
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            }
        }
    }
}
