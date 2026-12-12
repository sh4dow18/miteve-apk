package app.miteve.presentation.feature.bugreport

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.core.ui.tv.tvSafeArea

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun BugTvScreen(
    viewModel: BugViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .tvSafeArea()
            .focusRequester(focusRequester),
    ) {
        Text(
            text = "Reportar un Bug",
            style = MaterialTheme.typography.headlineSmall,
            color = OnBackgroundDark,
        )
        if (state.sent) {
            Text(
                text = "Reporte enviado. ¡Gracias!",
                style = MaterialTheme.typography.bodyLarge,
                color = OnBackgroundDark,
                modifier = Modifier.padding(top = 8.dp),
            )
            OutlinedButton(
                onClick = { viewModel.onIntent(BugIntent.Reset) },
                colors = OutlinedButtonDefaults.colors(
                    contentColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(
                    text = "Enviar otro",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        } else {
            androidx.compose.material3.OutlinedTextField(
                value = state.message,
                onValueChange = { viewModel.onIntent(BugIntent.Message(it.take(2000))) },
                label = { androidx.compose.material3.Text(text = "Descripción") },
                minLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SearchFieldBackground,
                    unfocusedContainerColor = SearchFieldBackground,
                    focusedBorderColor = AccentRed,
                    unfocusedBorderColor = AccentRed.copy(alpha = 0.6f),
                    focusedTextColor = OnBackgroundDark,
                    unfocusedTextColor = OnBackgroundDark,
                    cursorColor = OnBackgroundDark,
                    focusedLabelColor = Gray400,
                    unfocusedLabelColor = Gray400,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .focusRequester(focusRequester),
            )
            state.error?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Button(
                onClick = { viewModel.onIntent(BugIntent.Submit) },
                colors = ButtonDefaults.colors(
                    containerColor = AccentRed,
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(
                    text = "Enviar reporte",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
