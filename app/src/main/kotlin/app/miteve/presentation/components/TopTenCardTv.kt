package app.miteve.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.tv.TvFocus
import coil.compose.AsyncImage

/**
 * Card Top 10 espejo web: número gigante con contorno (outline vía
 * drawStyle, sin Webkit) + póster. Todo el conjunto es un único foco D-pad.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TopTenCardTv(
    rank: Int,
    title: String,
    artworkUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        border = TvFocus.border(),
        scale = TvFocus.scale(),
        glow = TvFocus.glow(),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.padding(8.dp),
        ) {
            androidx.tv.material3.Text(
                text = "$rank",
                style = TextStyle(
                    fontWeight = FontWeight.Black,
                    fontSize = 88.sp,
                    lineHeight = 88.sp,
                    color = OnBackgroundDark,
                    drawStyle = Stroke(width = 3f),
                ),
                modifier = Modifier.padding(end = 4.dp),
            )
            AsyncImage(
                model = artworkUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(110.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp)),
            )
        }
    }
}
