package app.miteve.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.AssistChip
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.MiteveDimens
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = MiteveDimens.OverscanHorizontalTv,
                vertical = MiteveDimens.OverscanVerticalTv,
            ),
    ) {
        AsyncImage(
            model = content.background.ifBlank { content.displayArtwork },
            contentDescription = content.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
        )
        Text(
            text = content.title,
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        Row {
            Text(text = "★ ${content.rating}  +${content.age}  ${content.year}")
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
