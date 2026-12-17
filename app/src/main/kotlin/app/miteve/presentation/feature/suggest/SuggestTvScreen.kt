package app.miteve.presentation.feature.suggest

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Border
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.FilterChipDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.TmdbTitle
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.navigation.browseRoute

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SuggestTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: SuggestViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val tabsFocus = remember { FocusRequester() }
    SuggestTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBrowse = { onNavigate(browseRoute(it.movie, it.id)) },
        focusRequester = focusRequester,
        tabsFocus = tabsFocus,
    )
    LaunchedEffect(Unit) {
        // Initial focus on the first tab, not the input: focusing the field
        // opens the IME and the EditText consumes the D-pad (does not let it exit).
        tabsFocus.requestFocus()
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SuggestTvContent(
    state: SuggestUiState,
    onIntent: (SuggestIntent) -> Unit,
    onBrowse: (TmdbTitle) -> Unit,
    focusRequester: FocusRequester,
    tabsFocus: FocusRequester,
) {
    val focusManager = LocalFocusManager.current
    // The EditText consumes DPAD_DOWN and traps focus: the escape is intercepted
    // at root level in preview (the field's own modifier does not always see
    // the key), only when focus is in the input. Below there are sliders or
    // the manual form depending on state, so it is delegated to normal
    // spatial search instead of a fixed destination.
    var inputFocused by remember { mutableStateOf(false) }
    // Explicit tint per chip: the icon must accompany the text in every
    // state (white background on focus/selection → dark icon).
    var moviesFocused by remember { mutableStateOf(false) }
    var seriesFocused by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .tvSafeArea()
            .focusRequester(focusRequester)
            .onPreviewKeyEvent { event ->
                if (inputFocused && event.key == Key.DirectionDown &&
                    event.type == KeyEventType.KeyDown
                ) {
                    focusManager.moveFocus(FocusDirection.Down)
                    true
                } else {
                    false
                }
            },
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Solicitar Contenido",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnBackgroundDark,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(end = 12.dp),
                ) {
                    val chipColors = FilterChipDefaults.colors(
                        containerColor = SurfaceVariantDark,
                        contentColor = OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                        selectedContainerColor = AccentRed,
                        selectedContentColor = OnBackgroundDark,
                        focusedSelectedContainerColor = OnBackgroundDark,
                        focusedSelectedContentColor = BackgroundDark,
                    )
                    // Single pill for background and border: the default border
                    // uses another shape and looked duplicated over the background.
                    // No border (transparent): focus reads through the white
                    // background, same on both chips.
                    val pill = RoundedCornerShape(50)
                    val noBorder = Border(BorderStroke(0.dp, Color.Transparent), 0.dp, pill)
                    val pillShape = FilterChipDefaults.shape(
                        pill,
                        pill,
                        pill,
                        pill,
                        pill,
                        pill,
                        pill,
                        pill,
                        pill,
                        pill,
                    )
                    val pillBorder = FilterChipDefaults.border(
                        noBorder,
                        noBorder,
                        noBorder,
                        noBorder,
                        noBorder,
                        noBorder,
                        noBorder,
                        noBorder,
                        noBorder,
                        noBorder,
                    )
                    FilterChip(
                        selected = state.movie,
                        onClick = { onIntent(SuggestIntent.Type(true)) },
                        modifier = Modifier
                            .focusRequester(tabsFocus)
                            .onFocusChanged { moviesFocused = it.isFocused },
                        colors = chipColors,
                        shape = pillShape,
                        border = pillBorder,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Movie,
                                contentDescription = null,
                                tint = if (moviesFocused) BackgroundDark else OnBackgroundDark,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Películas",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    FilterChip(
                        selected = !state.movie,
                        onClick = { onIntent(SuggestIntent.Type(false)) },
                        modifier = Modifier.onFocusChanged { seriesFocused = it.isFocused },
                        colors = chipColors,
                        shape = pillShape,
                        border = pillBorder,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tv,
                                contentDescription = null,
                                tint = if (seriesFocused) BackgroundDark else OnBackgroundDark,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Series",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
        item {
            SuggestField(
                value = state.query,
                onValueChange = { onIntent(SuggestIntent.Query(it)) },
                label = "Buscar en TMDB",
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .onFocusChanged { inputFocused = it.isFocused },
            )
        }
        if (state.query.trim().length >= 3) {
            if (state.searching) {
                // Loading: skeleton of the "Resultados" row with ContentRowTv TV cards.
                item {
                    SkeletonPulse {
                        RowCardsSkeleton(
                            cardWidth = TvDimens.cardWidth,
                            cardHeight = TvDimens.cardWidth * 1.5f,
                            spacing = TvDimens.cardSpacing,
                            titleWidth = 180.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = TvDimens.cardSpacing,
                                    end = TvDimens.cardSpacing,
                                    top = 16.dp,
                                ),
                        )
                    }
                }
            } else if (state.searchResults.isEmpty()) {
                item { MiteveEmptyTv(message = "Sin resultados en TMDB") }
            } else {
                // A single slider with the results, like the rest of the pages.
                item(key = "results") {
                    val byId = state.searchResults.associateBy { "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}" }
                    ContentRowTv(
                        title = "Resultados",
                        items = state.searchResults.map {
                            app.miteve.domain.model.Content(
                                id = "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}",
                                title = it.title,
                                cover = it.poster,
                                year = it.year,
                                rating = it.rating,
                            )
                        },
                        onItemClick = { id ->
                            byId[id]?.let { onBrowse(it) }
                        },
                    )
                }
            }
        } else {
            if (state.rowsLoading) {
                // Loading: skeleton of sliders per genre with ContentRowTv TV cards.
                item {
                    SkeletonPulse {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = TvDimens.cardSpacing,
                                    end = TvDimens.cardSpacing,
                                    top = 16.dp,
                                ),
                            verticalArrangement = Arrangement.spacedBy(TvDimens.rowSpacing),
                        ) {
                            repeat(3) {
                                RowCardsSkeleton(
                                    cardWidth = TvDimens.cardWidth,
                                    cardHeight = TvDimens.cardWidth * 1.5f,
                                    spacing = TvDimens.cardSpacing,
                                    titleWidth = 180.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            } else if (state.rowsError != null && state.rows.isEmpty()) {
                item {
                    MiteveErrorTv(message = state.rowsError, onRetry = { onIntent(SuggestIntent.RetryRows) })
                }
            } else {
                items(state.rows, key = { it.genreId }) { row ->
                    ContentRowTv(
                        title = row.genreName,
                        items = row.items.map {
                            app.miteve.domain.model.Content(
                                id = "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}",
                                title = it.title,
                                cover = it.poster,
                                year = it.year,
                                rating = it.rating,
                            )
                        },
                        onItemClick = { id ->
                            val item = row.items.find { "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}" == id }
                            if (item != null) {
                                onBrowse(item)
                            }
                        },
                    )
                }
            }
        }
    }
}

/** Web-style TV text field: #061534 background, red border (focus included). */
@Composable
private fun SuggestField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { androidx.compose.material3.Text(text = label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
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
        modifier = modifier,
    )
}
