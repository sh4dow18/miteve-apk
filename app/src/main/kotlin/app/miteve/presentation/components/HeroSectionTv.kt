package app.miteve.presentation.components

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.domain.model.Content
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/**
 * Hero TV espejo web: vídeo del tráiler (o backdrop) full-cover con doble
 * scrim y contenido abajo-izquierda: título, sinopsis, metadata y acciones
 * (Reproducir blanco / Más información gris) + mute enfocable. Vive dentro
 * del safe-area de la raíz (overscan único).
 *
 * - El banner es alcanzable por D-pad (informativo, sin onClick ni ripple).
 * - El foco D-pad inicial queda en Reproducir (una sola vez por pantalla);
 *   al recibir foco cualquier elemento se encuadra el bloque completo.
 * - Botones con colores y medidas explícitos (defaults tv = píldoras grises).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HeroSectionTv(
    content: Content,
    onPlay: () -> Unit,
    onDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val art = content.background.ifBlank { content.displayArtwork }
    val trailer = content.trailer
    var muted by rememberSaveable { mutableStateOf(true) }
    Log.d("HeroTv", "build=hero-web-c trailer=${trailer.isNotBlank()} art blank=${art.isBlank()}")
    val playFocus = remember { FocusRequester() }
    var initialFocusDone by rememberSaveable { mutableStateOf(false) }
    val heroBiv = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val showFullHero: () -> Unit = { scope.launch { heroBiv.bringIntoView() } }
    LaunchedEffect(Unit) {
        if (!initialFocusDone) {
            initialFocusDone = true
            playFocus.requestFocus()
            heroBiv.bringIntoView()
        }
    }
    var bannerFocused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(TvDimens.heroHeight)
            .background(SurfaceVariantDark)
            .bringIntoViewRequester(heroBiv),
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onFocusChanged {
                    bannerFocused = it.isFocused
                    if (it.isFocused) showFullHero()
                }
                .focusable()
                .semantics(mergeDescendants = true) {
                    contentDescription = content.title
                    role = Role.Image
                }
                .border(
                    width = if (bannerFocused) TvDimens.focusBorderWidth else 0.dp,
                    color = if (bannerFocused) OnBackgroundDark else Color.Transparent,
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to BackgroundDark.copy(alpha = 0.88f),
                        0.55f to BackgroundDark.copy(alpha = 0.25f),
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
                        0.5f to Color.Transparent,
                        1f to BackgroundDark.copy(alpha = 0.92f),
                    ),
                ),
        )
        if (trailer.isNotBlank()) {
            Button(
                onClick = { muted = !muted },
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .onFocusChanged { if (it.isFocused) showFullHero() },
            ) {
                Icon(
                    imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (muted) "Activar sonido" else "Silenciar",
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp),
        ) {
            Text(
                text = content.title,
                style = MaterialTheme.typography.displaySmall,
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = content.description,
                style = MaterialTheme.typography.bodyLarge,
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                MiteveStars(rating = content.rating)
                Text(
                    text = "+${content.age}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundDark,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceVariantDark)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Text(
                    text = "${content.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundDark,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Row(
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.colors(
                        containerColor = OnBackgroundDark,
                        contentColor = BackgroundDark,
                        focusedContainerColor = MiteveRed,
                        focusedContentColor = OnBackgroundDark,
                    ),
                    border = ButtonDefaults.border(
                        focusedBorder = Border(
                            border = BorderStroke(TvDimens.focusBorderWidth, OnBackgroundDark),
                        ),
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .heightIn(min = 52.dp)
                        .onFocusChanged { if (it.isFocused) showFullHero() }
                        .focusRequester(playFocus),
                ) {
                    Text(
                        text = if (content.comingSoon) "Próximamente" else "Reproducir",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                OutlinedButton(
                    onClick = onDetail,
                    colors = OutlinedButtonDefaults.colors(
                        contentColor = Gray400,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .onFocusChanged { if (it.isFocused) showFullHero() },
                ) {
                    Text(
                        text = "Más información",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}
