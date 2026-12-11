package app.miteve.presentation.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.domain.model.Content
import coil.compose.AsyncImage

/**
 * Hero TV estilo web: backdrop full-cover con doble scrim (horizontal +
 * vertical, negro del theme hacia transparente) y contenido abajo-izquierda:
 * título, sinopsis, metadata y acciones. Vive dentro del safe-area de la
 * raíz (overscan único). El foco D-pad inicial queda en Reproducir; como
 * todo el bloque cabe en pantalla, no hay salto de scroll.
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
    Log.d("HeroTv", "hero art blank=${art.isBlank()} title=${content.title}")
    // Foco inicial en la acción primaria del hero.
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        playFocus.requestFocus()
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(TvDimens.heroHeight)
            .background(SurfaceVariantDark),
    ) {
        if (art.isBlank()) {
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
                contentDescription = content.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Scrim cinematográfico: legibilidad del texto sobre el backdrop.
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
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 24.dp),
        ) {
            Text(
                text = content.title,
                style = MaterialTheme.typography.displayLarge,
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = content.description,
                style = MaterialTheme.typography.bodyLarge,
                color = OnBackgroundDark,
                maxLines = 3,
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
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .focusRequester(playFocus),
                ) {
                    Text(text = if (content.comingSoon) "Próximamente" else "Reproducir")
                }
                OutlinedButton(
                    onClick = onDetail,
                ) {
                    Text(text = "Más información")
                }
            }
        }
    }
}
