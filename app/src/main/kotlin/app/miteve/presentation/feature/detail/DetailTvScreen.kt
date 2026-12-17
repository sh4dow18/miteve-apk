package app.miteve.presentation.feature.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.FilterChipDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text
import app.miteve.core.ui.components.HeroSkeleton
import app.miteve.core.ui.components.ListRowsSkeleton
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.Gray600
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.StarYellow
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.core.ui.theme.White90
import app.miteve.data.db.buildDownloadKey
import app.miteve.domain.model.Content
import app.miteve.domain.model.DOWNLOAD_QUALITY_FULL_HD
import app.miteve.domain.model.DOWNLOAD_QUALITY_SD
import app.miteve.domain.model.Download
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.components.TvTrailerPlayer
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun DetailTvScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    DetailTvContent(
        state = state,
        onIntent = { intent ->
            when (intent) {
                is DetailIntent.Play -> {
                    if (intent.season != null && intent.episode != null) {
                        onNavigate(playerRoute(intent.id, intent.season, intent.episode))
                    } else {
                        val content = state.content
                        if (content != null) {
                            onNavigate(playRouteForDetail(content, state.continueWatchingEntry, state.currentSeason))
                        } else {
                            onNavigate(playerRoute(intent.id))
                        }
                    }
                }
                is DetailIntent.OpenDetail -> onNavigate(detailRoute(intent.id))
                else -> viewModel.onIntent(intent)
            }
        },
        onBack = onBack,
        focusRequester = focusRequester,
    )
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvContent(
    state: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
    onBack: () -> Unit,
    focusRequester: FocusRequester,
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-detail-tv",
    ) { loading ->
        if (loading) {
            // Skeleton TV con la silueta real: hero full-bleed, episodios y similares.
            SkeletonPulse { DetailTvSkeleton() }
        } else {
            DetailTvLoadedContent(state, onIntent, onBack, focusRequester)
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvLoadedContent(
    state: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
    onBack: () -> Unit,
    focusRequester: FocusRequester,
) {
    when {
        state.content == null -> MiteveErrorTv(
            message = state.message ?: "No se pudo cargar",
            onRetry = { onIntent(DetailIntent.Retry) },
            focusRequester = focusRequester,
        )
        else -> Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(focusRequester),
            // Sin tvSafeArea: el header sangra hasta arriba y ambos bordes
            // como HeroSectionTv; el inset overscan vive en cada fila.
            contentPadding = PaddingValues(bottom = TvDimens.safeAreaVertical),
        ) {
            if (state.message != null) {
                item(key = "message") {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(
                            horizontal = TvDimens.safeAreaHorizontal,
                            vertical = 8.dp,
                        ),
                    )
                }
            }
            item(key = "header") {
                DetailTvHeader(
                    content = state.content,
                    isFavorite = state.isFavorite,
                    downloads = state.downloads,
                    continueWatchingId = state.continueWatchingId,
                    removingCw = state.removingCw,
                    playLabel = state.playLabel,
                    onPlay = { onIntent(DetailIntent.Play(state.content.id)) },
                    onToggleFavorite = { onIntent(DetailIntent.ToggleFavorite) },
                    onDownloadMovie = { onIntent(DetailIntent.AskQualityMovie) },
                    onPauseDownload = { onIntent(DetailIntent.PauseDownload(it)) },
                    onResumeDownload = { onIntent(DetailIntent.ResumeDownload(it)) },
                    onRemoveDownload = { onIntent(DetailIntent.RemoveDownload(it)) },
                    onRemoveContinueWatching = { onIntent(DetailIntent.RemoveContinueWatching) },
                    onBack = onBack,
                )
            }
            if (!state.content.note.isNullOrBlank() && !state.content.comingSoon) {
                item(key = "note") {
                    Text(
                        text = "Nota de Miteve: ${state.content.note}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnBackgroundDark,
                        modifier = Modifier.padding(
                            horizontal = TvDimens.safeAreaHorizontal,
                            vertical = 8.dp,
                        ),
                    )
                }
            }
            if (state.seasons.isNotEmpty()) {
                item(key = "seasons-title") {
                    Text(
                        text = "EPISODIOS",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnBackgroundDark,
                        modifier = Modifier.padding(
                            horizontal = TvDimens.safeAreaHorizontal,
                            vertical = TvDimens.sectionTitleVertical,
                        ),
                    )
                }
                item(key = "selector") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .padding(horizontal = TvDimens.safeAreaHorizontal)
                            .padding(bottom = 12.dp),
                    ) {
                        items(state.seasons, key = { it.id }) { season ->
                            FilterChip(
                                selected = season.seasonNumber == state.currentSeason?.seasonNumber,
                                onClick = { onIntent(DetailIntent.SelectSeason(season.seasonNumber)) },
                                colors = FilterChipDefaults.colors(
                                    containerColor = SurfaceVariantDark,
                                    contentColor = AccentRed,
                                    focusedContainerColor = OnBackgroundDark,
                                    focusedContentColor = BackgroundDark,
                                    selectedContainerColor = AccentRed,
                                    selectedContentColor = OnBackgroundDark,
                                    focusedSelectedContainerColor = OnBackgroundDark,
                                    focusedSelectedContentColor = BackgroundDark,
                                ),
                            ) {
                                Text(text = "Temporada ${season.seasonNumber}")
                            }
                        }
                    }
                }
                if (!state.content.comingSoon) {
                    item(key = "bulk") {
                        DetailTvBulkRow(
                            seasonNumber = state.currentSeason?.seasonNumber ?: 0,
                            maxEpisode = state.currentSeason?.episodes?.maxOfOrNull { it.episodeNumber } ?: 0,
                            onSeason = { onIntent(DetailIntent.DownloadSeason) },
                            onRange = { from, to -> onIntent(DetailIntent.DownloadRange(from, to)) },
                        )
                    }
                }
                val episodes = state.currentSeason?.episodes.orEmpty()
                itemsIndexed(episodes, key = { _, it -> it.id }) { index, episode ->
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = TvDimens.safeAreaHorizontal, vertical = 8.dp),
                        ) {
                            Text(
                                text = "${episode.episodeNumber}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Gray400,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(40.dp),
                            )
                            AsyncImage(
                                model = episode.cover,
                                contentDescription = episode.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(180.dp)
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 16.dp),
                            ) {
                                Text(
                                    text = "${episode.episodeNumber}. ${episode.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnBackgroundDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = episode.description.ifBlank { "Sin descripción" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Gray400,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = {
                                        onIntent(
                                            DetailIntent.Play(
                                                state.content?.id.orEmpty(),
                                                state.currentSeason?.seasonNumber,
                                                episode.episodeNumber,
                                            ),
                                        )
                                    },
                                    colors = ButtonDefaults.colors(
                                        containerColor = AccentRed,
                                        contentColor = OnBackgroundDark,
                                        focusedContainerColor = OnBackgroundDark,
                                        focusedContentColor = BackgroundDark,
                                    ),
                                    scale = ButtonDefaults.scale(focusedScale = 1f),
                                    modifier = Modifier.padding(end = 8.dp),
                                ) {
                                    Text(text = "Ver E${episode.episodeNumber}")
                                }
                                val epKey = buildDownloadKey(
                                    state.content?.id.orEmpty(),
                                    state.currentSeason?.seasonNumber,
                                    episode.episodeNumber,
                                )
                                val dl = state.downloads.find { it.key == epKey }
                                DetailTvDownloadControl(
                                    state = dl?.state ?: "IDLE",
                                    progress = dl?.progress ?: 0,
                                    compact = true,
                                    onDownload = {
                                        onIntent(
                                            DetailIntent.AskQualityEpisode(
                                                state.currentSeason?.seasonNumber ?: 0,
                                                episode.episodeNumber,
                                            ),
                                        )
                                    },
                                    onRemove = { dl?.let { onIntent(DetailIntent.RemoveDownload(it.key)) } },
                                    onPause = { dl?.let { onIntent(DetailIntent.PauseDownload(it.key)) } },
                                    onResume = { dl?.let { onIntent(DetailIntent.ResumeDownload(it.key)) } },
                                )
                            }
                        }
                        if (index < episodes.size - 1) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = TvDimens.safeAreaHorizontal)
                                    .height(1.dp)
                                    .background(OnBackgroundDark.copy(alpha = 0.05f)),
                            )
                        }
                    }
                }
            }
            if (state.similar.isNotEmpty()) {
                item(key = "similar") {
                    ContentRowTv(
                        title = "También te podría gustar",
                        items = state.similar,
                        onItemClick = { onIntent(DetailIntent.OpenDetail(it)) },
                        modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal),
                    )
                }
            }
            }
            if (state.qualityPicker != null) {
                DownloadQualityDialogTv(
                    onFullHd = { onIntent(DetailIntent.ConfirmQuality(DOWNLOAD_QUALITY_FULL_HD)) },
                    onSd = { onIntent(DetailIntent.ConfirmQuality(DOWNLOAD_QUALITY_SD)) },
                    onDismiss = { onIntent(DetailIntent.DismissQuality) },
                )
            }
        }
    }
}

@Composable
private fun DetailTvSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Hero full-bleed TV (460 dp) con acciones; debajo episodios y similares con overscan.
        HeroSkeleton(backdropHeight = TvDimens.heroHeight, showActions = true)
        Column(modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal)) {
            Spacer(Modifier.height(16.dp))
            SkeletonBox(modifier = Modifier.width(220.dp).height(22.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(10.dp))
            SkeletonBox(modifier = Modifier.width(150.dp).height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(8.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth().height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(6.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(24.dp))
            SkeletonBox(modifier = Modifier.width(140.dp).height(20.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(12.dp))
            ListRowsSkeleton(count = 4, rowHeight = 117.dp, thumbSize = 101.dp)
            Spacer(Modifier.height(24.dp))
            RowCardsSkeleton(
                modifier = Modifier.fillMaxWidth(),
                titleWidth = 140.dp,
                cardWidth = TvDimens.cardWidth,
                cardHeight = 180.dp,
            )
            Spacer(Modifier.height(TvDimens.safeAreaVertical))
        }
    }
}

/**
 * Hero de detalle espejo de DetailTV web: tráiler (mute por defecto,
 * autoplay silenciado) o backdrop full-cover con scrims, atrás + mute
 * visibles arriba y abajo título, metadata y fila de acciones completa
 * (Play / Quitar de continuar viendo / Favorito / Descarga). Tagline,
 * sinopsis, géneros y nota van debajo como contenido con scroll.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvHeader(
    content: Content,
    isFavorite: Boolean,
    downloads: List<Download>,
    continueWatchingId: Long?,
    removingCw: Boolean,
    playLabel: String,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownloadMovie: () -> Unit,
    onPauseDownload: (String) -> Unit,
    onResumeDownload: (String) -> Unit,
    onRemoveDownload: (String) -> Unit,
    onRemoveContinueWatching: () -> Unit,
    onBack: () -> Unit,
) {
    val art = content.background.ifBlank { content.displayArtwork }
    val trailer = content.trailer
    var muted by rememberSaveable { mutableStateOf(true) }
    // Con el sonido activado se ocultan slogan y descripción para ver el
    // tráiler; al reactivar el mute vuelven.
    val soundOn = !muted && trailer.isNotBlank()
    var bannerFocused by remember { mutableStateOf(false) }
    var backFocused by remember { mutableStateOf(false) }
    var playFocused by remember { mutableStateOf(false) }
    var downloadFocused by remember { mutableStateOf(false) }
    var muteFocused by remember { mutableStateOf(false) }
    val heroBiv = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val showFullHero: () -> Unit = { scope.launch { heroBiv.bringIntoView() } }
    val heroFocus = Modifier.onFocusChanged { if (it.isFocused) showFullHero() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(TvDimens.heroHeight)
            .background(SurfaceVariantDark)
            .bringIntoViewRequester(heroBiv),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onFocusChanged {
                    bannerFocused = it.isFocused
                    if (it.isFocused) showFullHero()
                }
                .focusable()
                .semantics(mergeDescendants = true) {
                    contentDescription = content.title
                    role = Role.Image
                }
                .border(
                    width = if (bannerFocused) TvDimens.focusBorderWidth else 0.dp,
                    color = if (bannerFocused) OnBackgroundDark else Color.Transparent,
                ),
        ) {
            if (art.isBlank() && trailer.isBlank()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = content.title.firstOrNull()?.uppercase() ?: "•",
                        style = MaterialTheme.typography.displayLarge,
                        color = Gray400,
                    )
                }
            } else {
                AsyncImage(
                    model = art,
                    contentDescription = content.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (trailer.isNotBlank()) {
                    TvTrailerPlayer(
                        url = trailer,
                        muted = muted,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to BackgroundDark.copy(alpha = 0.88f),
                        0.55f to BackgroundDark.copy(alpha = 0.25f),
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
                        0.5f to Color.Transparent,
                        1f to BackgroundDark.copy(alpha = 0.92f),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
            Spacer(modifier = Modifier.weight(1f))
            if (trailer.isNotBlank()) {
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
                    end = 24.dp,
                    top = 16.dp,
                    bottom = 20.dp,
                ),
        ) {
            Text(
                text = content.title,
                style = MaterialTheme.typography.headlineLarge,
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                DetailTvStars(rating = content.rating)
                Text(
                    text = "(${"%.1f".format(java.util.Locale.US, content.rating)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                    modifier = Modifier.padding(start = 6.dp),
                )
                Text(
                    text = "+${content.age}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundDark,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .border(
                            width = 2.dp,
                            color = Gray400,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                )
                Text(
                    text = "${content.year}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundDark,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            val tagline = content.tagline?.takeIf { it.isNotBlank() }
            AnimatedVisibility(
                visible = !soundOn && tagline != null,
                enter = fadeIn(tween(250)) + expandVertically(tween(250)),
                exit = fadeOut(tween(250)) + shrinkVertically(tween(250)),
            ) {
                tagline?.let { tagline ->
                    Text(
                        text = "\"$tagline\"",
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = White90,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            AnimatedVisibility(
                visible = !soundOn,
                enter = fadeIn(tween(250)) + expandVertically(tween(250)),
                exit = fadeOut(tween(250)) + shrinkVertically(tween(250)),
            ) {
                Text(
                    text = content.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = White90,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            if (content.genres.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 12.dp),
                ) {
                    content.genres.forEach { genre ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceVariantDark)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = genre.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnBackgroundDark,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 16.dp),
            ) {
                Button(
                    onClick = onPlay,
                    enabled = !content.comingSoon,
                    colors = ButtonDefaults.colors(
                        containerColor = if (playFocused) OnBackgroundDark else AccentRed,
                        contentColor = if (playFocused) BackgroundDark else OnBackgroundDark,
                        focusedContainerColor = if (playFocused) OnBackgroundDark else AccentRed,
                        focusedContentColor = if (playFocused) BackgroundDark else OnBackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .heightIn(min = 40.dp)
                        .onFocusChanged {
                            playFocused = it.isFocused
                            if (it.isFocused) showFullHero()
                        },
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = if (playFocused) BackgroundDark else OnBackgroundDark,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = playLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                if (continueWatchingId != null) {
                    OutlinedButton(
                        onClick = onRemoveContinueWatching,
                        enabled = !removingCw,
                        colors = OutlinedButtonDefaults.colors(
                            containerColor = Color.Transparent,
                            contentColor = OnBackgroundDark,
                            focusedContainerColor = OnBackgroundDark,
                            focusedContentColor = BackgroundDark,
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .then(heroFocus),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (removingCw) "Quitando…" else "Quitar de Continuar viendo",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
                OutlinedButton(
                    onClick = onToggleFavorite,
                    colors = OutlinedButtonDefaults.colors(
                        containerColor = Color.Transparent,
                        contentColor = OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .then(heroFocus),
                ) {
                    Icon(
                        imageVector = if (isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Filled.FavoriteBorder
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Favorito",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                if (!content.comingSoon && content.type == "movie") {
                    val movieKey = buildDownloadKey(content.id)
                    val dl = downloads.find { it.key == movieKey }
                    val dlState = dl?.state ?: "IDLE"
                    val dlProgress = dl?.progress ?: 0
                    val dlText = when (dlState) {
                        "DONE" -> "Descargado"
                        "DOWNLOADING", "QUEUED" -> "Descargando $dlProgress%"
                        "PAUSED" -> "Reanudar $dlProgress%"
                        "FAILED" -> "Reintentar"
                        else -> "Descargar"
                    }
                    val dlOnClick: () -> Unit = when (dlState) {
                        "DONE" -> ({ dl?.let { onRemoveDownload(it.key) } })
                        "DOWNLOADING", "QUEUED" -> ({ dl?.let { onPauseDownload(it.key) } })
                        "PAUSED" -> ({ dl?.let { onResumeDownload(it.key) } })
                        else -> onDownloadMovie
                    }
                    Button(
                        onClick = dlOnClick,
                        colors = ButtonDefaults.colors(
                            containerColor = if (downloadFocused) {
                                OnBackgroundDark
                            } else {
                                Color(0xFF6B7280).copy(alpha = 0.7f)
                            },
                            contentColor = if (downloadFocused) BackgroundDark else OnBackgroundDark,
                            focusedContainerColor = if (downloadFocused) {
                                OnBackgroundDark
                            } else {
                                Color(0xFF6B7280).copy(alpha = 0.7f)
                            },
                            focusedContentColor = if (downloadFocused) BackgroundDark else OnBackgroundDark,
                        ),
                        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .onFocusChanged {
                                downloadFocused = it.isFocused
                                if (it.isFocused) showFullHero()
                            },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDownload,
                            contentDescription = null,
                            tint = if (downloadFocused) BackgroundDark else OnBackgroundDark,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = dlText,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Estrellas web (10 fijas en escala 0-10): espejo de TvHeroStars del hero
 * para que el detalle comparta el mismo lenguaje que el home.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvStars(rating: Float) {
    val full = rating.toInt().coerceIn(0, 10)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(10) { index ->
            Icon(
                imageVector = if (index < full) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = if (index < full) StarYellow else Gray600,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Diálogo TV de calidad de descarga (D-pad): Full HD o SD antes de encolar.
 * La calidad elegida se persiste en Room y el worker la usa al descargar.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DownloadQualityDialogTv(
    onFullHd: () -> Unit,
    onSd: () -> Unit,
    onDismiss: () -> Unit,
) {
    val fullHdFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { fullHdFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark.copy(alpha = 0.7f)),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceVariantDark)
                .padding(horizontal = 32.dp, vertical = 24.dp),
        ) {
            Text(
                text = "Calidad de descarga",
                style = MaterialTheme.typography.titleLarge,
                color = OnBackgroundDark,
            )
            Text(
                text = "Full HD descarga todas las variantes; SD solo la variante ≤720p.",
                style = MaterialTheme.typography.bodyMedium,
                color = Gray400,
                modifier = Modifier.padding(top = 8.dp),
            )
            Button(
                onClick = onFullHd,
                colors = ButtonDefaults.colors(
                    containerColor = AccentRed,
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
                modifier = Modifier
                    .padding(top = 16.dp)
                    .heightIn(min = 48.dp)
                    .focusRequester(fullHdFocus),
            ) {
                Text(text = "Full HD")
            }
            OutlinedButton(
                onClick = onSd,
                colors = OutlinedButtonDefaults.colors(
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .heightIn(min = 48.dp),
            ) {
                Text(text = "SD")
            }
            OutlinedButton(
                onClick = onDismiss,
                colors = OutlinedButtonDefaults.colors(
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .heightIn(min = 48.dp),
            ) {
                Text(text = "Cancelar")
            }
        }
    }
}

/**
 * Espejo TV de DownloadButton de phone: mismos estados y textos, con botones
 * tv enfocables por D-pad.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvDownloadControl(
    state: String,
    progress: Int,
    onDownload: () -> Unit,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    var idleFocused by remember { mutableStateOf(false) }
    when (state) {
        "DONE" -> OutlinedButton(
            onClick = onRemove,
            colors = OutlinedButtonDefaults.colors(
                containerColor = Color.Transparent,
                contentColor = OnBackgroundDark,
                focusedContainerColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            modifier = modifier,
        ) {
            Text(text = if (compact) "✓" else "Descargado ✓")
        }
        "DOWNLOADING", "QUEUED" -> OutlinedButton(
            onClick = onPause,
            colors = OutlinedButtonDefaults.colors(
                containerColor = Color.Transparent,
                contentColor = OnBackgroundDark,
                focusedContainerColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            modifier = modifier,
        ) {
            Text(text = if (compact) "$progress% II" else "Descargando $progress% II")
        }
        "PAUSED" -> Button(
            onClick = onResume,
            colors = ButtonDefaults.colors(
                containerColor = Color(0xFF6B7280).copy(alpha = 0.7f),
                contentColor = OnBackgroundDark,
                focusedContainerColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            modifier = modifier,
        ) {
            Text(text = if (compact) "▶ $progress%" else "Reanudar $progress%")
        }
        "FAILED" -> Button(
            onClick = onDownload,
            colors = ButtonDefaults.colors(
                containerColor = Color(0xFF6B7280).copy(alpha = 0.7f),
                contentColor = OnBackgroundDark,
                focusedContainerColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            modifier = modifier,
        ) {
            Text(text = if (compact) "↻" else "Reintentar")
        }
        else -> Button(
            onClick = onDownload,
            colors = ButtonDefaults.colors(
                containerColor = Color(0xFF6B7280).copy(alpha = 0.7f),
                contentColor = OnBackgroundDark,
                focusedContainerColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            modifier = modifier.onFocusChanged { idleFocused = it.isFocused },
        ) {
            if (compact) {
                Icon(
                    imageVector = Icons.Filled.CloudDownload,
                    contentDescription = "Descargar",
                    tint = if (idleFocused) BackgroundDark else OnBackgroundDark,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Text(text = "Descargar")
            }
        }
    }
}

/**
 * Espejo TV de la descarga masiva de phone: temporada directa y rango por
 * capítulos con campos inline (en TV no hay patrón de diálogo).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvBulkRow(
    seasonNumber: Int,
    maxEpisode: Int,
    onSeason: () -> Unit,
    onRange: (Int, Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var from by remember(seasonNumber) { mutableStateOf("1") }
    var to by remember(maxEpisode) { mutableStateOf("$maxEpisode") }
    Column(modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal, vertical = 8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onSeason,
                colors = ButtonDefaults.colors(
                    containerColor = Color(0xFF6B7280).copy(alpha = 0.7f),
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                scale = ButtonDefaults.scale(focusedScale = 1f),
            ) {
                Text(text = "Descargar capítulos")
            }
            OutlinedButton(
                onClick = { expanded = !expanded },
                colors = OutlinedButtonDefaults.colors(
                    containerColor = Color.Transparent,
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
            ) {
                Text(text = "Rango")
            }
            Text(
                text = "Descarga un rango (ej. 1-10). Si algún capítulo falta, se descargarán los demás.",
                style = MaterialTheme.typography.bodySmall,
                color = Gray400,
                modifier = Modifier.weight(1f),
            )
        }
        if (expanded) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                androidx.compose.material3.OutlinedTextField(
                    value = from,
                    onValueChange = { from = it.filter(Char::isDigit).take(3) },
                    label = { androidx.compose.material3.Text(text = "Desde") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                androidx.compose.material3.OutlinedTextField(
                    value = to,
                    onValueChange = { to = it.filter(Char::isDigit).take(3) },
                    label = { androidx.compose.material3.Text(text = "Hasta") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        val f = from.toIntOrNull() ?: 1
                        val t = to.toIntOrNull() ?: maxEpisode
                        expanded = false
                        onRange(f, t)
                    },
                    colors = ButtonDefaults.colors(
                        containerColor = Color(0xFF6B7280).copy(alpha = 0.7f),
                        contentColor = OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    scale = ButtonDefaults.scale(focusedScale = 1f),
                ) {
                    Text(text = "Descargar")
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "id:tv_1080p")
@Composable
private fun DetailTvContentPreview() {
    TvMiteveTheme {
        DetailTvContent(
            state = DetailUiState(
                isLoading = false,
                content = Content(id = "1", title = "Preview"),
            ),
            onIntent = {},
            onBack = {},
            focusRequester = remember { FocusRequester() },
        )
    }
}
