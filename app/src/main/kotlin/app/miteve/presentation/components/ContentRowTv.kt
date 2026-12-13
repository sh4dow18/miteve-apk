package app.miteve.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.domain.model.Content
import kotlinx.coroutines.launch

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ContentRowTv(
    title: String,
    items: List<Content>,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    timeLabelFor: (Content) -> String? = { null },
) {
    if (items.isEmpty()) {
        return
    }
    val scope = rememberCoroutineScope()
    Column(
        modifier = modifier,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = OnBackgroundDark,
            // Sin padding horizontal: el safe-area vive solo en la raíz (overscan único).
            modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
        )
        LazyRow(
            // Scroll inicial en índice 0: el foco entra siempre por la primera card.
            state = rememberLazyListState(),
            // Respiro en ambos bordes (más vertical) para que el anillo de foco
            // de la primera/última card nunca se recorte contra el viewport.
            contentPadding = PaddingValues(
                start = TvDimens.cardSpacing,
                end = TvDimens.cardSpacing,
                top = TvDimens.focusRingPadding,
                bottom = TvDimens.focusRingPadding,
            ),
            horizontalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
            modifier = if (focusRequester != null) {
                Modifier.focusRequester(focusRequester)
            } else {
                Modifier
            },
        ) {
            items(items, key = { it.id }) { item ->
                // Seguimiento del foco (patrón BringIntoViewRequester del hero):
                // al enfocar una card la fila desplaza y queda visible. Si ya
                // está visible es no-op, así que no interfiere con el resto.
                val cardBiv = remember { BringIntoViewRequester() }
                ContentCardTv(
                    title = item.title,
                    artworkUrl = item.displayArtwork,
                    progress = item.progress,
                    onClick = { onItemClick(item.id) },
                    timeLabel = timeLabelFor(item),
                    modifier = Modifier
                        .bringIntoViewRequester(cardBiv)
                        .onFocusChanged {
                            if (it.isFocused) {
                                scope.launch { cardBiv.bringIntoView() }
                            }
                        },
                )
            }
        }
    }
}
