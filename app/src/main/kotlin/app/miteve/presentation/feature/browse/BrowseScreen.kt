package app.miteve.presentation.feature.browse

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveCircleIconButton
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MitevePrimaryButton
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbTitle
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.components.TvTrailerPlayer
import coil.compose.AsyncImage

/**
 * Detalle TMDB táctil espejo de BrowseTvScreen: héroe full-bleed con
 * tráiler + mute, scrims, botón Solicitar → motivo → Enviar → 'Ya se
 * solicitó' y slider de Similares. Sin cadena de foco D-pad.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    onBack: () -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
    viewModel: BrowseViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        BrowseContent(
            state = state,
            onIntent = viewModel::onIntent,
            onBack = onBack,
            onOpenBrowse = onOpenBrowse,
        )
        // Formulario de solicitud como hoja inferior (igual que el menú Más):
        // sube desde abajo con el campo de motivo y el botón de enviar.
        if (state.showForm && !state.sent && !state.alreadyRequested) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.onIntent(BrowseIntent.ToggleForm) },
                sheetState = sheetState,
                containerColor = SurfaceVariantDark,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp, bottom = 24.dp),
                ) {
                    Text(
                        text = "¿Por qué lo quieres ver? (opcional)",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnBackgroundDark,
                    )
                    OutlinedTextField(
                        value = state.message,
                        onValueChange = { viewModel.onIntent(BrowseIntent.Message(it.take(2000))) },
                        label = { Text(text = "Motivo (máx. 2000)") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                    )
                    state.error?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    MitevePrimaryButton(
                        text = if (state.sending) "Enviando…" else "Enviar solicitud",
                        onClick = { viewModel.onIntent(BrowseIntent.Submit) },
                        enabled = !state.sending,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BrowseContent(
    state: BrowseUiState,
    onIntent: (BrowseIntent) -> Unit,
    onBack: () -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-browse",
    ) { loading ->
        if (loading) {
            // Skeleton con la silueta del héroe (backdrop 260 dp), meta, CTA y similares.
            SkeletonPulse { BrowseSkeleton() }
        } else {
            BrowseLoadedContent(state, onIntent, onBack, onOpenBrowse)
        }
    }
}

@Composable
private fun BrowseLoadedContent(
    state: BrowseUiState,
    onIntent: (BrowseIntent) -> Unit,
    onBack: () -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
) {
    when {
        state.detail == null -> MiteveError(
            message = state.error ?: "No se pudo cargar",
            onRetry = { onIntent(BrowseIntent.Retry) },
        )
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "hero") {
                BrowseHero(
                    detail = state.detail,
                    sent = state.sent,
                    alreadyRequested = state.alreadyRequested,
                    sending = state.sending,
                    onBack = onBack,
                    onToggleForm = { onIntent(BrowseIntent.ToggleForm) },
                )
            }
            if (state.sent) {
                item(key = "sent") {
                    Text(
                        text = "¡Solicitud enviada! Gracias.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnBackgroundDark,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }
            if (state.similarLoading) {
                item {
                    SkeletonPulse {
                        RowCardsSkeleton(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            cardWidth = 96.dp,
                            cardHeight = 144.dp,
                        )
                    }
                }
            } else if (state.similar.isNotEmpty()) {
                item(key = "similar") {
                    ContentRow(
                        title = "Similares",
                        items = state.similar.map {
                            app.miteve.domain.model.Content(
                                id = "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}",
                                title = it.title,
                                cover = it.poster,
                                year = it.year,
                                rating = it.rating,
                            )
                        },
                        onItemClick = { id ->
                            val item =
                                state.similar.find { "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}" == id }
                            if (item != null) {
                                onOpenBrowse(item)
                            }
                        },
                    )
                }
            } else {
                item(key = "empty") {
                    MiteveEmpty(message = "Sin similares por ahora")
                }
            }
        }
    }
}

@Composable
private fun BrowseSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Backdrop full-bleed de 260 dp como BrowseHero.
        SkeletonBox(
            modifier = Modifier.fillMaxWidth().height(260.dp),
            cornerRadius = 0.dp,
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            SkeletonBox(modifier = Modifier.width(220.dp).height(26.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBox(modifier = Modifier.width(120.dp).height(18.dp), cornerRadius = 6.dp)
                SkeletonBox(modifier = Modifier.width(60.dp).height(18.dp), cornerRadius = 6.dp)
            }
            Spacer(Modifier.height(8.dp))
            SkeletonBox(modifier = Modifier.width(150.dp).height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(8.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth().height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(6.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(12.dp))
            SkeletonBox(modifier = Modifier.width(200.dp).height(44.dp), cornerRadius = 22.dp)
        }
        Spacer(Modifier.height(12.dp))
        RowCardsSkeleton(
            modifier = Modifier.padding(horizontal = 16.dp),
            cardWidth = 96.dp,
            cardHeight = 144.dp,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun BrowseHero(
    detail: TmdbDetail,
    sent: Boolean,
    alreadyRequested: Boolean,
    sending: Boolean,
    onBack: () -> Unit,
    onToggleForm: () -> Unit,
) {
    var muted by rememberSaveable { mutableStateOf(true) }
    Box(
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        val art = detail.backdrop.ifBlank { detail.poster }
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(SurfaceVariantDark),
            ) {
                if (art.isNotBlank()) {
                    AsyncImage(
                        model = art,
                        contentDescription = detail.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (detail.trailerKey.isNotBlank()) {
                    TvTrailerPlayer(
                        url = detail.trailerKey,
                        muted = muted,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to BackgroundDark.copy(alpha = 0.9f),
                            ),
                        ),
                )
                MiteveCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    onClick = onBack,
                    primary = false,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                )
                if (detail.trailerKey.isNotBlank()) {
                    MiteveCircleIconButton(
                        icon = if (muted) {
                            Icons.AutoMirrored.Filled.VolumeOff
                        } else {
                            Icons.AutoMirrored.Filled.VolumeUp
                        },
                        contentDescription = if (muted) "Activar sonido" else "Silenciar",
                        onClick = { muted = !muted },
                        primary = false,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(
                    text = detail.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnBackgroundDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    MiteveStars(rating = detail.rating)
                    if (detail.year > 0) {
                        Text(
                            text = "${detail.year}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnBackgroundDark,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                    if (detail.runtimeLabel.isNotBlank()) {
                        Text(
                            text = detail.runtimeLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnBackgroundDark,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
                if (detail.genres.isNotEmpty()) {
                    Text(
                        text = detail.genres.joinToString(" • "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray400,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Text(
                    text = detail.overview.ifBlank { "Sin descripción" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundDark,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
                when {
                    sent || alreadyRequested -> {
                        MitevePrimaryButton(
                            text = "Ya se solicitó",
                            onClick = {},
                            enabled = false,
                            leadingIcon = Icons.AutoMirrored.Filled.Send,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                    else -> {
                        MitevePrimaryButton(
                            text = if (sending) "Enviando…" else "Solicitar contenido",
                            onClick = onToggleForm,
                            leadingIcon = Icons.AutoMirrored.Filled.Send,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

private val TmdbDetail.runtimeLabel: String
    get() = when {
        movie -> runtimeMinutes?.let { formatRuntime(it) }.orEmpty()
        else -> runtimeMinutes?.let { "$it min / episodio" }.orEmpty()
    }

private fun formatRuntime(totalMinutes: Int): String {
    if (totalMinutes <= 0) {
        return ""
    }
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

@Preview(showBackground = true)
@Composable
private fun BrowseContentPreview() {
    MiteveTheme {
        BrowseContent(
            state = BrowseUiState(isLoading = false),
            onIntent = {},
            onBack = {},
            onOpenBrowse = {},
        )
    }
}
