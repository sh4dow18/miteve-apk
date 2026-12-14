package app.miteve.presentation.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.model.DOWNLOAD_QUALITY_SD
import app.miteve.domain.model.Download
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.EnqueueEpisodeDownloadUseCase
import app.miteve.domain.usecase.EnqueueMovieDownloadUseCase
import app.miteve.domain.usecase.GetCommentsUseCase
import app.miteve.domain.usecase.GetContinueWatchingEntriesUseCase
import app.miteve.domain.usecase.GetDetailUseCase
import app.miteve.domain.usecase.GetFavoritesUseCase
import app.miteve.domain.usecase.GetSeasonsUseCase
import app.miteve.domain.usecase.GetSimilarUseCase
import app.miteve.domain.usecase.ObserveDownloadsUseCase
import app.miteve.domain.usecase.PauseDownloadUseCase
import app.miteve.domain.usecase.PostCommentUseCase
import app.miteve.domain.usecase.RemoveContinueWatchingUseCase
import app.miteve.domain.usecase.RemoveDownloadUseCase
import app.miteve.domain.usecase.ResumeDownloadUseCase
import app.miteve.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getDetail: GetDetailUseCase,
    private val getSeasons: GetSeasonsUseCase,
    private val getSimilar: GetSimilarUseCase,
    private val getFavorites: GetFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val getComments: GetCommentsUseCase,
    private val postComment: PostCommentUseCase,
    private val sessionRepository: SessionRepository,
    private val observeDownloads: ObserveDownloadsUseCase,
    private val enqueueMovie: EnqueueMovieDownloadUseCase,
    private val enqueueEpisode: EnqueueEpisodeDownloadUseCase,
    private val pauseDownload: PauseDownloadUseCase,
    private val resumeDownload: ResumeDownloadUseCase,
    private val removeDownload: RemoveDownloadUseCase,
    private val getContinueWatching: GetContinueWatchingEntriesUseCase,
    private val removeContinueWatching: RemoveContinueWatchingUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val contentId: String = checkNotNull(savedStateHandle["contentId"]) {
        "DetailViewModel requires contentId"
    }

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onIntent(intent: DetailIntent) {
        when (intent) {
            is DetailIntent.Retry -> load()
            is DetailIntent.SelectSeason -> _uiState.update {
                it.copy(selectedSeason = intent.seasonNumber)
            }
            is DetailIntent.ToggleFavorite -> toggleFav()
            is DetailIntent.CommentChange -> _uiState.update { it.copy(commentDraft = intent.value) }
            is DetailIntent.CommentRate -> _uiState.update {
                it.copy(commentRating = intent.value.coerceIn(0, 10))
            }
            is DetailIntent.SendComment -> sendComment()
            is DetailIntent.RemoveContinueWatching -> removeContinueWatchingEntry()
            is DetailIntent.DownloadMovie -> downloadMovie()
            is DetailIntent.DownloadEpisode -> downloadEpisode(intent.season, intent.episode)
            is DetailIntent.AskQualityMovie -> _uiState.update {
                it.copy(qualityPicker = DownloadQualityRequest())
            }
            is DetailIntent.AskQualityEpisode -> _uiState.update {
                it.copy(qualityPicker = DownloadQualityRequest(intent.season, intent.episode))
            }
            is DetailIntent.ConfirmQuality -> confirmQuality(intent.quality)
            is DetailIntent.DismissQuality -> _uiState.update { it.copy(qualityPicker = null) }
            is DetailIntent.DownloadSeason -> downloadSeason()
            is DetailIntent.DownloadRange -> downloadRange(intent.from, intent.to)
            is DetailIntent.PauseDownload -> pauseDl(intent.key)
            is DetailIntent.ResumeDownload -> resumeDl(intent.key)
            is DetailIntent.RemoveDownload -> removeDl(intent.key)
            else -> Unit
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            val detail = getDetail(contentId)
            if (detail is ApiResult.Error) {
                _uiState.update { it.copy(isLoading = false, message = detail.message) }
                return@launch
            }
            val content = (detail as ApiResult.Success).data
            val seasons = (getSeasons(contentId) as? ApiResult.Success)?.data.orEmpty()
            val similar = (getSimilar(contentId) as? ApiResult.Success)?.data.orEmpty()
            val comments = (getComments(contentId) as? ApiResult.Success)?.data.orEmpty()
            val profileId = try {
                sessionRepository.session.first().profile?.id?.toLongOrNull()
            } catch (_: Exception) {
                null
            }
            val isFav = if (profileId != null) {
                (getFavorites(profileId) as? ApiResult.Success)?.data?.any { it.id == contentId } == true
            } else {
                false
            }
            val cwEntries = if (profileId != null) {
                (getContinueWatching(profileId) as? ApiResult.Success)?.data.orEmpty()
            } else {
                emptyList()
            }
            val episodeIds = seasons.flatMap { season -> season.episodes.map { it.id } }.toSet()
            val cwId = resolveContinueWatchingEntry(cwEntries, contentId, episodeIds)
            val cwEntry = cwEntries.find { it.id == cwId }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    content = content,
                    seasons = seasons,
                    selectedSeason = seasons.firstOrNull()?.seasonNumber,
                    similar = similar,
                    isFavorite = isFav,
                    comments = comments,
                    continueWatchingId = cwId,
                    continueWatchingEntry = cwEntry,
                )
            }
        }
    }

    private fun toggleFav() {
        viewModelScope.launch {
            val profileId = try {
                sessionRepository.session.first().profile?.id?.toLongOrNull()
            } catch (_: Exception) {
                null
            } ?: return@launch
            val currentlyFav = _uiState.value.isFavorite
            val result = if (currentlyFav) {
                toggleFavorite.remove(profileId, contentId)
            } else {
                toggleFavorite.add(profileId, contentId)
            }
            if (result is ApiResult.Success) {
                _uiState.update { it.copy(isFavorite = !currentlyFav) }
            }
        }
    }

    private fun sendComment() {
        viewModelScope.launch {
            val draft = _uiState.value.commentDraft.trim()
            if (draft.length < 2) {
                return@launch
            }
            val rating = _uiState.value.commentRating
            if (rating !in 1..10) {
                _uiState.update { it.copy(message = "Elige una valoración de 1 a 10") }
                return@launch
            }
            val profileId = try {
                sessionRepository.session.first().profile?.id?.toLongOrNull()
            } catch (_: Exception) {
                null
            } ?: return@launch
            when (postComment(profileId, contentId, draft, rating)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(commentDraft = "", commentRating = 0) }
                    val comments = (getComments(contentId) as? ApiResult.Success)?.data.orEmpty()
                    _uiState.update { it.copy(comments = comments, message = null) }
                }
                else -> Unit
            }
        }
    }

    private fun removeContinueWatchingEntry() {
        val id = _uiState.value.continueWatchingId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(removingCw = true) }
            when (removeContinueWatching(id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        continueWatchingId = null,
                        continueWatchingEntry = null,
                        removingCw = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        removingCw = false,
                        message = "No se pudo quitar de Continuar viendo",
                    )
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun downloadMovie(quality: String = DOWNLOAD_QUALITY_SD) {
        viewModelScope.launch {
            val content = _uiState.value.content ?: return@launch
            try {
                when (val r = enqueueMovie(content.id, content.title, content.displayArtwork, "", quality, content.description)) {
                    is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
                    else -> Unit
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun downloadEpisode(season: Int, episode: Int, quality: String = DOWNLOAD_QUALITY_SD) {
        viewModelScope.launch {
            val content = _uiState.value.content ?: return@launch
            val ep = _uiState.value.currentSeason?.episodes?.find { it.episodeNumber == episode }
            try {
                when (
                    val r = enqueueEpisode(
                        content.id,
                        content.title,
                        ep?.cover?.ifBlank { content.displayArtwork } ?: content.displayArtwork,
                        "",
                        season,
                        episode,
                        ep?.title.orEmpty(),
                        quality,
                        ep?.description.orEmpty(),
                    )
                ) {
                    is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
                    else -> Unit
                }
            } catch (_: Exception) {
            }
        }
    }

    /** Confirma el diálogo de calidad TV y encola con la calidad elegida. */
    private fun confirmQuality(quality: String) {
        val request = _uiState.value.qualityPicker
        _uiState.update { it.copy(qualityPicker = null) }
        if (request == null) {
            return
        }
        if (request.season > 0 && request.episode > 0) {
            downloadEpisode(request.season, request.episode, quality)
        } else {
            downloadMovie(quality)
        }
    }

    private fun downloadSeason() {
        viewModelScope.launch {
            val content = _uiState.value.content ?: return@launch
            val season = _uiState.value.currentSeason ?: return@launch
            var blocked = 0
            season.episodes.forEach { ep ->
                try {
                    when (
                        val r = enqueueEpisode(
                            content.id,
                            content.title,
                            ep.cover.ifBlank { content.displayArtwork },
                            "",
                            season.seasonNumber,
                            ep.episodeNumber,
                            ep.title,
                            description = ep.description,
                        )
                    ) {
                        is ApiResult.Error -> blocked++
                        else -> Unit
                    }
                } catch (_: Exception) {
                }
            }
            if (blocked > 0) {
                _uiState.update { it.copy(message = "Cuota de descargas llena. Libera espacio o aumenta la cuota en Descargas.") }
            }
        }
    }

    private fun downloadRange(from: Int, to: Int) {
        viewModelScope.launch {
            val content = _uiState.value.content ?: return@launch
            val season = _uiState.value.currentSeason ?: return@launch
            val lo = minOf(from, to).coerceAtLeast(1)
            val hi = maxOf(from, to)
            var blocked = 0
            season.episodes.filter { it.episodeNumber in lo..hi }.forEach { ep ->
                try {
                    when (
                        val r = enqueueEpisode(
                            content.id,
                            content.title,
                            ep.cover.ifBlank { content.displayArtwork },
                            "",
                            season.seasonNumber,
                            ep.episodeNumber,
                            ep.title,
                            description = ep.description,
                        )
                    ) {
                        is ApiResult.Error -> blocked++
                        else -> Unit
                    }
                } catch (_: Exception) {
                }
            }
            if (blocked > 0) {
                _uiState.update { it.copy(message = "Cuota de descargas llena. Libera espacio o aumenta la cuota en Descargas.") }
            }
        }
    }

    private fun pauseDl(key: String) {
        viewModelScope.launch {
            try {
                pauseDownload(key)
            } catch (_: Exception) {
            }
        }
    }

    private fun resumeDl(key: String) {
        viewModelScope.launch {
            try {
                resumeDownload(key)
            } catch (_: Exception) {
            }
        }
    }

    private fun removeDl(key: String) {
        viewModelScope.launch {
            try {
                removeDownload(key)
            } catch (_: Exception) {
            }
        }
    }

    init {
        viewModelScope.launch {
            try {
                observeDownloads().collect { list ->
                    _uiState.update { it.copy(downloads = list) }
                }
            } catch (_: Exception) {
            }
        }
    }
}

/**
 * Resuelve el id de la entrada de Continuar viendo del contenido actual:
 * película por contentId sin episodio; serie por episodeId dentro de sus temporadas
 * (con fallback a coincidencia de contenido).
 */
fun resolveContinueWatchingEntry(
    entries: List<app.miteve.domain.model.ContinueWatchingEntry>,
    contentId: String,
    episodeIds: Set<String>,
): Long? {
    val mine = entries.filter { it.content.id == contentId }
    if (mine.isEmpty()) {
        return null
    }
    if (episodeIds.isEmpty()) {
        return mine.firstOrNull { it.episodeId == null }?.id
    }
    return mine.firstOrNull { it.episodeId != null && episodeIds.contains(it.episodeId) }?.id
}
