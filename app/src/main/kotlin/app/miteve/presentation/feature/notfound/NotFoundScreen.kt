package app.miteve.presentation.feature.notfound

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.miteve.core.ui.theme.MiteveTheme

@Composable
fun NotFoundScreen(
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "404", style = MaterialTheme.typography.displayLarge.copy(fontSize = 96.sp))
        Text(
            text = "SEÑAL PERDIDA",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "Esta escena no existe",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "La página que buscas fue cortada en la edición final, o nunca formó parte del guión.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(
            onClick = onHome,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Text(text = "Ir al inicio")
        }
        OutlinedButton(
            onClick = onSearch,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Buscar contenido")
        }
        TextButton(onClick = onBack) {
            Text(text = "Volver a la página anterior")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotFoundPreview() {
    MiteveTheme {
        NotFoundScreen(onHome = {}, onSearch = {}, onBack = {})
    }
}
