package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import app.miteve.R
import app.miteve.core.ui.theme.Black60
import app.miteve.core.ui.theme.Gray300
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.TvFocus
import coil.compose.AsyncImage

/**
 * Netflix-style TV card: 2/3 aspect poster always visible, focus with
 * white ring (no scaling) and single-line title (gray out of focus,
 * white on focus). No washes or overlays.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ContentCardTv(
    title: String,
    artworkUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progress: Float = 0f,
    timeLabel: String? = null,
    episodeLabel: String? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        onClick = onClick,
        border = TvFocus.border(),
        scale = TvFocus.scaleNone(),
        colors = TvFocus.surfaceColors(),
        modifier = modifier
            .width(TvDimens.cardWidth)
            .onFocusChanged { focused = it.isFocused },
    ) {
        Column {
            Box {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = title,
                    placeholder = painterResource(R.drawable.ic_image_placeholder),
                    error = painterResource(R.drawable.ic_image_placeholder),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f),
                )
                if (progress > 0f) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = MiteveRed,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                    )
                }
                if (timeLabel != null) {
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnBackgroundDark,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Black60)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                if (focused) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = OnBackgroundDark,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(40.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (focused) OnBackgroundDark else Gray300,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 12.dp,
                    bottom = if (episodeLabel != null) 2.dp else 12.dp,
                ),
            )
            if (episodeLabel != null) {
                Text(
                    text = episodeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (focused) OnBackgroundDark else Gray300,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                )
            }
        }
    }
}
