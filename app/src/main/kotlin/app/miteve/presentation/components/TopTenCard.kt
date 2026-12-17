package app.miteve.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vercel.miteve.twa.R
import app.miteve.core.ui.theme.Gray300
import app.miteve.core.ui.theme.OnBackgroundDark
import coil.compose.AsyncImage

/**
 * Top 10 táctil, espejo de [TopTenCardTv] sin foco D-pad: número gigante
 * con contorno blanco tenue detrás y póster al 62% a la derecha.
 */
@Composable
fun TopTenCard(
    rank: Int,
    title: String,
    artworkUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(150.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "$rank",
                style = TextStyle(
                    fontWeight = FontWeight.Black,
                    fontSize = 110.sp,
                    lineHeight = 110.sp,
                    color = Color.White.copy(alpha = 0.18f),
                    drawStyle = Stroke(width = 3f),
                ),
                modifier = Modifier.align(Alignment.BottomStart),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(150.dp * 0.62f)
                    .padding(8.dp),
            ) {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = title,
                    placeholder = painterResource(R.drawable.ic_image_placeholder),
                    error = painterResource(R.drawable.ic_image_placeholder),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(8.dp)),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = Gray300,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
