package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.Black60
import app.miteve.core.ui.theme.Gray300
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.TvFocus
import coil.compose.AsyncImage

/**
 * Top 10 espejo de TopTenCardTV web: número gigante con contorno blanco
 * tenue detrás (sin Webkit) y póster al 62% a la derecha. Todo el conjunto
 * es un solo foco con overlay + título como la card web.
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
    var focused by remember { mutableStateOf(false) }
    Surface(
        onClick = onClick,
        border = TvFocus.border(),
        scale = TvFocus.scale(),
        glow = TvFocus.glow(),
        modifier = modifier
            .width(TvDimens.cardWidth + TvDimens.cardSpacing * 2)
            .onFocusChanged { focused = it.isFocused },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "$rank",
                style = TextStyle(
                    fontWeight = FontWeight.Black,
                    fontSize = 150.sp,
                    lineHeight = 150.sp,
                    color = Color.White.copy(alpha = 0.18f),
                    drawStyle = Stroke(width = 3f),
                ),
                modifier = Modifier.align(Alignment.BottomStart),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(TvDimens.cardWidth * 0.62f)
                    .padding(8.dp),
            ) {
                Box {
                    AsyncImage(
                        model = artworkUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    if (focused) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Black60),
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (focused) OnBackgroundDark else Gray300,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}
