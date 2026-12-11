package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        AsyncImage(
            model = content.background.ifBlank { content.displayArtwork },
            contentDescription = content.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(TvDimens.heroHeight),
        )
        Text(
            text = content.title,
            style = MaterialTheme.typography.displaySmall,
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
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceVariantDark)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
            Text(
                text = "${content.year}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        content.tagline?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = "\"$it\"",
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        Text(
            text = content.description,
            style = MaterialTheme.typography.bodyLarge,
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
