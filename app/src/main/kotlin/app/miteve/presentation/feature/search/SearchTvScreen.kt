package app.miteve.presentation.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.Text as TvText
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.presentation.components.ContentCardTv
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.genreRoute
import app.miteve.presentation.navigation.playerRoute

/**
 * Espejo TV de [SearchScreen]: mismo orden (campo, géneros, etiqueta de
 * resultado, sugerencias iniciales o resultados en grid). El foco inicial va
 * al campo: en TV pulsar OK abre el IME del sistema (adaptación D-pad; sin
 * botón limpiar: el teclado ya trae borrado). Al volver de un resultado o
 * género el foco retorna al campo (recomposición + foco inicial).
 */
@Composable
fun SearchTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    SearchTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenDetail = { onNavigate(detailRoute(it)) },
        onOpenGenre = { onNavigate(genreRoute(it)) },
        onPlay = { onNavigate(playerRoute(it)) },
        focusRequester = focusRequester,
    )
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SearchTvContent(
    state: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenGenre: (Long) -> Unit,
    onPlay: (String) -> Unit,
    focusRequester: FocusRequester,
) {
    val errorMessage = state.message
    Column(
        modifier = Modifier
            .fillMaxSize()
            .tvSafeArea(),
    ) {
        TvText(text = "Buscar")
        // Form web: alto 56dp, borde rojo, fondo #061534. El borde rojo
        // también es el indicador de foco (1dp tenue → 2dp pleno).
        OutlinedTextField(
            value = state.query,
            onValueChange = { onIntent(SearchIntent.QueryChange(it)) },
            label = { Text(text = "Buscar película o serie") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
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
                .height(56.dp)
                .focusRequester(focusRequester),
        )
        if (state.genres.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 12.dp),
            ) {
                items(state.genres, key = { it.id }) { genre ->
                    FilterChip(
                        selected = false,
                        onClick = { onOpenGenre(genre.id) },
                    ) {
                        TvText(text = genre.name)
                    }
                }
            }
        }
        TvText(
            text = state.resultLabel,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        when {
            state.isLoading -> MiteveLoadingTv()
            errorMessage != null && state.results.isEmpty() && state.hasSubmitted -> MiteveErrorTv(
                message = errorMessage,
                onRetry = { onIntent(SearchIntent.Retry) },
            )
            !state.hasSubmitted -> {
                if (state.defaultItems.isEmpty()) {
                    MiteveEmptyTv(message = "Escribe al menos 3 letras para buscar")
                } else {
                    TvText(
                        text = state.defaultTitle,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                        horizontalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(state.defaultItems, key = { it.id }) { item ->
                            ContentCardTv(
                                title = "${item.title} • ${item.year}",
                                artworkUrl = item.displayArtwork,
                                onClick = { onOpenDetail(item.id) },
                            )
                        }
                    }
                }
            }
            state.results.isEmpty() -> MiteveEmptyTv(message = "No encontramos resultados")
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                horizontalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                modifier = Modifier.weight(1f),
            ) {
                items(state.results, key = { it.id }) { item ->
                    ContentCardTv(
                        title = "${item.title} • ${item.year}",
                        artworkUrl = item.displayArtwork,
                        onClick = { onOpenDetail(item.id) },
                    )
                }
            }
        }
    }
}
