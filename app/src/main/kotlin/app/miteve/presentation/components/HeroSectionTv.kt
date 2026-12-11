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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.domain.model.Content
import coil.compose.AsyncImage

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HeroSectionTv(
    content: Content,
    onPlay: () -> Unit,
    onDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Sin padding de safe-area: lo aplica la raíz de cada pantalla (overscan único).
    // El arte se resuelve igual que en phone; si viene vacío se muestra un
    // placeholder con la inicial (nunca un hueco negro) y se deja traza en
    // Logcat (tag HeroTv) para verificar la URL en el test.
    val art = content.background.ifBlank { content.displayArtwork }
    Log.d("HeroTv", "hero art blank=${art.isBlank()} title=${content.title}")
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TvDimens.heroHeight)
                .background(SurfaceVariantDark),
            contentAlignment = Alignment.Center,
        ) {
            if (art.isBlank()) {
                Text(
                    text = content.title.firstOrNull()?.uppercase() ?: "•",
                    style = MaterialTheme.typography.displayLarge,
                    color = Gray400,
                )
            } else {
                AsyncImage(
                    model = art,
                    contentDescription = content.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Text(
            text = content.title,
            style = MaterialTheme.typography.displaySmall,
            color = OnBackgroundDark,
            modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
        )
        // Misma metadata que el hero de phone (stars + edad + año). El chip de
        // edad es decorativo (sin onClick) para no atrapar el foco del D-pad.
        Row(
            verticalAlignment = Alignment.CenterVertically,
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
        content.tagline?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = "\"$it\"",
                style = MaterialTheme.typography.bodyMedium,
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        Text(
            text = content.description,
            style = MaterialTheme.typography.bodyLarge,
            color = OnBackgroundDark,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(bottom = 16.dp),
        )
        Row {
            Button(
                onClick = onPlay,
                modifier = Modifier.padding(end = 12.dp),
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
