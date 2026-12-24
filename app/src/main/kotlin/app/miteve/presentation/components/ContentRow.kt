package app.miteve.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.domain.model.Content

@Composable
fun ContentRow(
    title: String,
    items: List<Content>,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    timeLabelFor: (Content) -> String? = { null },
    episodeLabelFor: (Content) -> String? = { null },
) {
    if (items.isEmpty()) {
        return
    }
    Column(
        modifier = modifier,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(
                horizontal = MiteveDimens.ScreenPaddingPhone,
                vertical = 8.dp,
            ),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = MiteveDimens.ScreenPaddingPhone),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { it.id }) { item ->
                ContentCard(
                    title = item.title,
                    artworkUrl = item.displayArtwork,
                    progress = item.progress,
                    onClick = { onItemClick(item.id) },
                    timeLabel = timeLabelFor(item),
                    episodeLabel = episodeLabelFor(item),
                    modifier = Modifier.width(MiteveDimens.CardWidthPhone),
                )
            }
        }
    }
}
