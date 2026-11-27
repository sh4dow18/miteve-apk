package app.miteve.presentation.feature.profiles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveDimens

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfilesTvScreen(
    onDone: () -> Unit,
    viewModel: ProfilesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val errorMessage = state.message
    val latestOnDone by rememberUpdatedState(onDone)
    LaunchedEffect(viewModel) {
        viewModel.onSelected = { latestOnDone() }
    }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    when {
        state.isLoading -> MiteveLoading()
        errorMessage != null && state.profiles.isEmpty() -> MiteveError(
            message = errorMessage,
            onRetry = { viewModel.onIntent(ProfilesIntent.Retry) },
        )
        else -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = MiteveDimens.OverscanHorizontalTv,
                    vertical = MiteveDimens.OverscanVerticalTv,
                )
                .focusRequester(focusRequester),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(text = "¿Quién está viendo?")
            if (state.profiles.isEmpty()) {
                MiteveEmpty(message = "Sin perfiles")
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.padding(top = 24.dp),
                ) {
                    items(state.profiles, key = { it.id }) { profile ->
                        Card(
                            onClick = { viewModel.onIntent(ProfilesIntent.Select(profile)) },
                        ) {
                            Text(
                                text = profile.name,
                                modifier = Modifier.padding(24.dp),
                            )
                        }
                    }
                }
            }
            if (state.profiles.size < 5) {
                Button(
                    onClick = { viewModel.onIntent(ProfilesIntent.OpenDialog) },
                    modifier = Modifier.padding(top = 24.dp),
                ) {
                    Text(text = "Agregar perfil")
                }
            }
        }
    }
}
