package app.miteve.presentation.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.FilterChipDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text as TvText
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute

/**
 * Espejo TV de [SearchScreen]: campo, chips de géneros (filtran en el mismo
 * sitio, sin navegar) y un único slider horizontal [ContentRowTv], igual que
 * los sliders de Home/Películas/Series: recomendaciones sin query, resultados
 * con query, o la lista del género elegido. El foco inicial va al campo: en TV
 * pulsar OK abre el IME del sistema (adaptación D-pad; sin botón limpiar: el
 * teclado ya trae borrado). Al volver de un resultado el foco retorna al campo
 * (recomposición + foco inicial).
 */
@Composable
fun SearchTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val chipsFocus = remember { FocusRequester() }
    SearchTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenDetail = { onNavigate(detailRoute(it)) },
        onPlay = { onNavigate(playerRoute(it)) },
        focusRequester = focusRequester,
        chipsFocus = chipsFocus,
    )
    LaunchedEffect(Unit) {
        // Optimista: si los chips ya están, foco al primero sin pasar por
        // el input (enfocarlo abre el IME y atrapa el D-pad).
        chipsFocus.requestFocus()
    }
    LaunchedEffect(state.genres.isNotEmpty()) {
        if (state.genres.isNotEmpty()) {
            chipsFocus.requestFocus()
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SearchTvContent(
    state: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
    onPlay: (String) -> Unit,
    focusRequester: FocusRequester,
    chipsFocus: FocusRequester,
) {
    val errorMessage = state.message
    val focusManager = LocalFocusManager.current
    // El EditText consume DPAD_DOWN y atrapa el foco: el salto al primer chip
    // se intercepta a nivel raíz en preview (el modificador del propio campo
    // no siempre ve la tecla), solo cuando el foco está en el input. Los
    // chips y el slider usan búsqueda espacial normal.
    var inputFocused by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .tvSafeArea()
            .onPreviewKeyEvent { event ->
                if (inputFocused && event.key == Key.DirectionDown &&
                    event.type == KeyEventType.KeyDown
                ) {
                    if (state.genres.isNotEmpty()) {
                        chipsFocus.requestFocus()
                    } else {
                        focusManager.moveFocus(FocusDirection.Down)
                    }
                    true
                } else {
                    false
                }
            },
    ) {
        // Título visible como en mobile (el Text TV sin color salía negro).
        TvText(
            text = "Buscar",
            style = MaterialTheme.typography.titleLarge,
            color = OnBackgroundDark,
        )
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
                .focusRequester(focusRequester)
                .onFocusChanged { inputFocused = it.isFocused }
                // Respaldo declarativo por si la tecla sí propaga: el siguiente
                // foco hacia abajo es el primer chip.
                .focusProperties { down = chipsFocus },
        )
        if (state.genres.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 12.dp),
            ) {
                itemsIndexed(state.genres, key = { _, genre -> genre.id }) { index, genre ->
                    FilterChip(
                        selected = genre.id == state.selectedGenre?.id,
                        onClick = { onIntent(SearchIntent.SelectGenre(genre.id)) },
                        modifier = if (index == 0) Modifier.focusRequester(chipsFocus) else Modifier,
                        colors = FilterChipDefaults.colors(
                            selectedContainerColor = AccentRed,
                            selectedContentColor = OnBackgroundDark,
                            focusedSelectedContainerColor = AccentRed,
                            focusedSelectedContentColor = OnBackgroundDark,
                        ),
                    ) {
                        TvText(text = genre.name)
                    }
                }
            }
        }
        // El VM no marca isLoading en la carga inicial (géneros + recomendaciones/
        // tendencias); sin datos aún y sin interacción se trata como carga.
        val initialLoading = !state.hasSubmitted && state.selectedGenre == null &&
            state.defaultItems.isEmpty() && state.results.isEmpty() && state.message == null
        when {
            // Carga: skeleton de fila con las mismas cards TV que el slider.
            state.isLoading || initialLoading -> SkeletonPulse {
                RowCardsSkeleton(
                    cardWidth = TvDimens.cardWidth,
                    cardHeight = TvDimens.cardWidth * 1.5f,
                    spacing = TvDimens.cardSpacing,
                    titleWidth = 180.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TvDimens.cardSpacing),
                )
            }
            errorMessage != null && state.selectedGenre != null && state.genreItems.isEmpty() -> MiteveErrorTv(
                message = errorMessage,
                onRetry = { onIntent(SearchIntent.Retry) },
            )
            errorMessage != null && state.selectedGenre == null &&
                state.results.isEmpty() && state.hasSubmitted -> MiteveErrorTv(
                message = errorMessage,
                onRetry = { onIntent(SearchIntent.Retry) },
            )
            state.selectedGenre != null -> {
                // Género elegido: el slider muestra su lista (título = género).
                // Limpiar el chip vuelve a recomendaciones/resultados.
                if (state.genreItems.isEmpty()) {
                    MiteveEmptyTv(message = "No hay títulos en este género")
                } else {
                    ContentRowTv(
                        title = state.selectedGenre.name,
                        items = state.genreItems,
                        onItemClick = onOpenDetail,
                    )
                }
            }
            !state.hasSubmitted -> {
                if (state.defaultItems.isEmpty()) {
                    MiteveEmptyTv(message = "Escribe al menos 3 letras para buscar")
                } else {
                    // Sin query: slider de recomendaciones, mismo componente
                    // que Home/Películas/Series (título "Recomendado para ti").
                    ContentRowTv(
                        title = state.defaultTitle,
                        items = state.defaultItems,
                        onItemClick = onOpenDetail,
                    )
                }
            }
            state.results.isEmpty() -> MiteveEmptyTv(message = "No encontramos resultados")
            // Con query: el mismo slider muestra los resultados.
            else -> ContentRowTv(
                title = state.resultLabel,
                items = state.results,
                onItemClick = onOpenDetail,
            )
        }
    }
}
