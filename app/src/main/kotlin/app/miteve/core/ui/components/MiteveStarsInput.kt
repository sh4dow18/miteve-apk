package app.miteve.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.StarYellow

@Composable
fun MiteveStarsInput(
    value: Int,
    onValueChange: (Int) -> Unit,
    max: Int = 10,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 1..max) {
            IconButton(
                onClick = { onValueChange(if (i == value) 0 else i) },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = if (i <= value) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = "$i de $max",
                    tint = if (i <= value) StarYellow else Gray400,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
