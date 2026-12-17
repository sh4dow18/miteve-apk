package app.miteve.presentation.feature.browse

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbTitle
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.components.TvTrailerPlayer
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/**
 * Detalle TMDB estilo página detalle web: héroe full-bleed (backdrop TMDB,
 * título, metadata con géneros/duración, tráiler autoplay silenciado) +
 * botón Solicitar que abre el panel de motivo y envía el POST. Si ya se
 * solicitó muestra "Ya se solicitó" y deshabilita el envío. Cadena de foco
 * explícita Solicitar → Motivo → Enviar → Similares (y de vuelta por
 * espacial + up explícitos), sin tocar layout ni lógica de envío.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun BrowseTvScreen(
    onBack: () -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
    viewModel: BrowseViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = state.detail
    val focusRequester = remember { FocusRequester() }
    val requestFocus = remember { FocusRequester() }
    val motivoFocus = remember { FocusRequester() }
    BrowseTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenBrowse = onOpenBrowse,
        onBack = onBack,
        focusRequester = focusRequester,
        requestFocus = requestFocus,
    )
    // Diálogo centrado de motivo (TV): aparece al tocar Solicitar, con el
    // campo y los botones siempre visibles dentro del área segura.
    if (state.showForm && !state.sent && !state.alreadyRequested) {
        LaunchedEffect(state.showForm) {
            runCatching { motivoFocus.requestFocus() }
        }
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(BrowseIntent.ToggleForm) },
            title = {
                Text(
                    text = "¿Por qué lo quieres ver? (opcional)",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnBackgroundDark,
                )
            },
            text = {
                Column {
                    androidx.compose.material3.OutlinedTextField(
                        value = state.message,
                        onValueChange = { viewModel.onIntent(BrowseIntent.Message(it.take(2000))) },
                        label = { androidx.compose.material3.Text(text = "Motivo (máx. 2000)") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(motivoFocus),
                    )
                    state.error?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.onIntent(BrowseIntent.Submit) },
                    enabled = !state.sending,
                    colors = ButtonDefaults.colors(
                        containerColor = AccentRed,
                        contentColor = OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
                    modifier = Modifier.heightIn(min = 52.dp),
                ) {
                    Text(text = if (state.sending) "Enviando…" else "Solicitar")
                }
            },
            dismissButton = {
                Button(
                    onClick = { viewModel.onIntent(BrowseIntent.ToggleForm) },
                ) {
                    Text(text = "Cancelar")
                }
            },
        )
    }
    // Foco inicial en Solicitar cuando hay detalle; si no, raíz.
    LaunchedEffect(detail?.id) {
        if (detail != null) {
            runCatching { requestFocus.requestFocus() }
        } else {
            runCatching { focusRequester.requestFocus() }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun BrowseTvContent(
    state: BrowseUiState,
    onIntent: (BrowseIntent) -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
    onBack: () -> Unit,
    focusRequester: FocusRequester,
    requestFocus: FocusRequester,
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-browse-tv",
    ) { loading ->
        if (loading) {
            // Skeleton TV: hero full-bleed 460 dp, meta, CTA y fila de similares.
            SkeletonPulse { BrowseTvSkeleton() }
        } else {
            BrowseTvLoadedContent(
                state = state,
                onIntent = onIntent,
                onOpenBrowse = onOpenBrowse,
                onBack = onBack,
                focusRequester = focusRequester,
                requestFocus = requestFocus,

            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun BrowseTvLoadedContent(
    state: BrowseUiState,
    onIntent: (BrowseIntent) -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
    onBack: () -> Unit,
    focusRequester: FocusRequester,
    requestFocus: FocusRequester,
) {
    val detail = state.detail
    val heroBiv = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val showFullHero: () -> Unit = { scope.launch { heroBiv.bringIntoView() } }
    var backFocused by remember { mutableStateOf(false) }
    var muted by rememberSaveable { mutableStateOf(true) }
    var muteFocused by remember { mutableStateOf(false) }
    when {
        detail == null -> MiteveErrorTv(
            message = state.error ?: "No se pudo cargar",
            onRetry = { onIntent(BrowseIntent.Retry) },
            focusRequester = focusRequester,
        )
        else -> androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester),
            contentPadding = PaddingValues(bottom = TvDimens.safeAreaVertical),
        ) {
            item(key = "hero") {
                // Con el sonido activado se oculta la descripción para ver el
                // tráiler; al reactivar el mute vuelve.
                val soundOn = !muted && detail.trailerKey.isNotBlank()
                // Full-bleed como HeroSectionTv y el resto de heros: sin
                // insets laterales/superiores, mismos scrims y layout.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(TvDimens.heroHeight)
                        .background(SurfaceVariantDark)
                        .bringIntoViewRequester(heroBiv),
                ) {
                    val art = detail.backdrop.ifBlank { detail.poster }
                    if (art.isNotBlank()) {
                        AsyncImage(
                            model = art,
                            contentDescription = detail.title,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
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
                                Brush.horizontalGradient(
                                    0f to BackgroundDark,
                                    0.5f to BackgroundDark.copy(alpha = 0.1f),
                                    1f to Color.Transparent,
                                ),
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.55f to Color.Transparent,
                                    1f to BackgroundDark,
                                ),
                            ),
                    )
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.colors(
                            containerColor = if (backFocused) OnBackgroundDark else Color(0xFF6B7280).copy(alpha = 0.7f),
                            contentColor = if (backFocused) BackgroundDark else OnBackgroundDark,
                            focusedContainerColor = OnBackgroundDark,
                            focusedContentColor = BackgroundDark,
                        ),
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(
                                start = TvDimens.safeAreaHorizontal,
                                top = TvDimens.safeAreaVertical,
                            )
                            .heightIn(min = 48.dp)
                            .onFocusChanged {
                                backFocused = it.isFocused
                                if (it.isFocused) showFullHero()
                            },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = if (backFocused) BackgroundDark else OnBackgroundDark,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (detail.trailerKey.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 16.dp, end = 16.dp),
                        ) {
                            Button(
                                onClick = { muted = !muted },
                                colors = ButtonDefaults.colors(
                                    containerColor = if (muteFocused) OnBackgroundDark else Color(0xFF6B7280).copy(alpha = 0.7f),
                                    contentColor = if (muteFocused) BackgroundDark else OnBackgroundDark,
                                    focusedContainerColor = OnBackgroundDark,
                                    focusedContentColor = BackgroundDark,
                                ),
                                contentPadding = PaddingValues(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .onFocusChanged {
                                        muteFocused = it.isFocused
                                        if (it.isFocused) showFullHero()
                                    },
                            ) {
                                Icon(
                                    imageVector = if (muted) {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    },
                                    contentDescription = if (muted) "Activar sonido" else "Silenciar",
                                    tint = if (muteFocused) BackgroundDark else OnBackgroundDark,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(
                                start = TvDimens.safeAreaHorizontal + 8.dp,
                                end = 280.dp,
                                top = 24.dp,
                                bottom = 24.dp,
                            ),
                    ) {
                        Text(
                            text = detail.title,
                            style = MaterialTheme.typography.headlineLarge,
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
                        AnimatedVisibility(
                            visible = !soundOn,
                            enter = fadeIn(tween(250)) + expandVertically(tween(250)),
                            exit = fadeOut(tween(250)) + shrinkVertically(tween(250)),
                        ) {
                            Text(
                                text = detail.overview.ifBlank { "Sin descripción" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnBackgroundDark,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        when {
                            state.sent || state.alreadyRequested -> {
                                Button(
                                    onClick = {},
                                    enabled = false,
                                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .padding(top = 16.dp)
                                        .heightIn(min = 44.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Ya se solicitó",
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .align(Alignment.CenterVertically)
                                            .padding(start = 8.dp),
                                    )
                                }
                            }
                            else -> {
                                // Solicitar abre el diálogo centrado de motivo.
                                Button(
                                    onClick = { onIntent(BrowseIntent.ToggleForm) },
                                    colors = ButtonDefaults.colors(
                                        containerColor = AccentRed,
                                        contentColor = OnBackgroundDark,
                                        focusedContainerColor = OnBackgroundDark,
                                        focusedContentColor = BackgroundDark,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .padding(top = 16.dp)
                                        .heightIn(min = 44.dp)
                                        .focusRequester(requestFocus)
                                        .onFocusChanged {
                                            if (it.isFocused) showFullHero()
                                        },
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Solicitar",
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .align(Alignment.CenterVertically)
                                            .padding(start = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (state.sent) {
                item(key = "sent") {
                    Text(
                        text = "¡Solicitud enviada! Gracias.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnBackgroundDark,
                        modifier = Modifier.padding(
                            horizontal = TvDimens.safeAreaHorizontal,
                            vertical = 12.dp,
                        ),
                    )
                }
            }
            if (state.similarLoading) {
                item {
                    SkeletonPulse {
                        RowCardsSkeleton(
                            modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal),
                            cardWidth = TvDimens.cardWidth,
                            cardHeight = 180.dp,
                        )
                    }
                }
            } else if (state.similar.isNotEmpty()) {
                item(key = "similar") {
                    ContentRowTv(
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
                            val item = state.similar.find { "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}" == id }
                            if (item != null) {
                                onOpenBrowse(item)
                            }
                        },
                        modifier = Modifier
                            .padding(horizontal = TvDimens.safeAreaHorizontal),
                    )
                }
            } else {
                item(key = "empty") {
                    MiteveEmptyTv(message = "Sin similares por ahora")
                }
            }
        }
    }
}

@Composable
private fun BrowseTvSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Hero full-bleed TV (460 dp) seguido de meta, CTA y fila de similares con overscan.
        SkeletonBox(
            modifier = Modifier.fillMaxWidth().height(TvDimens.heroHeight),
            cornerRadius = 0.dp,
        )
        Column(
            modifier = Modifier.padding(
                start = TvDimens.safeAreaHorizontal + 8.dp,
                end = TvDimens.safeAreaHorizontal,
                top = 24.dp,
            ),
        ) {
            SkeletonBox(modifier = Modifier.width(280.dp).height(32.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(12.dp))
            SkeletonBox(modifier = Modifier.width(180.dp).height(16.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(10.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth().height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(6.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(16.dp))
            SkeletonBox(modifier = Modifier.width(200.dp).height(48.dp), cornerRadius = 24.dp)
        }
        Spacer(Modifier.height(24.dp))
        RowCardsSkeleton(
            modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal),
            cardWidth = TvDimens.cardWidth,
            cardHeight = 180.dp,
        )
        Spacer(Modifier.height(TvDimens.safeAreaVertical))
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
