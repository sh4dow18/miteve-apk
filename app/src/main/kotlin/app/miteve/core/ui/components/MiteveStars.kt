package app.miteve.core.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.StarYellow

@Composable
fun MiteveStars(
    rating: Float,
    modifier: Modifier = Modifier,
    showValue: Boolean = true,
) {
    val filledStars = ((rating / 2f).toInt()).coerceIn(0, 5)
    val label = remember(rating) { "(%.1f)".format(rating) }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 1..5) {
            if (i <= filledStars) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = StarYellow,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.StarBorder,
                    contentDescription = null,
                    tint = Gray400,
                )
            }
        }
        if (showValue) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Gray400,
            )
        }
    }
}
