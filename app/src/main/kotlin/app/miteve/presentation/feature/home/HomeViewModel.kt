package app.miteve.presentation.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.model.ContinueWatchingEntry
import app.miteve.domain.repository.ContentRepository
import app.miteve.domain.session.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ContentRepository,
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onIntent(intent: HomeIntent) {
        if (intent is HomeIntent.Retry) {
            load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            val recentDeferred = async { repository.recentContents() }
            val comingSoonDeferred = async { repository.comingSoon() }
            val trendingDeferred = async { repository.topWatched() }

            val recent = recentDeferred.await()
            val comingSoon = comingSoonDeferred.await()
            val trending = trendingDeferred.await()

            val error = (recent as? ApiResult.Error)?.message
                ?: (comingSoon as? ApiResult.Error)?.message
                ?: (trending as? ApiResult.Error)?.message

            val recentItems = (recent as? ApiResult.Success)?.data.orEmpty()
            val comingSoonItems = (comingSoon as? ApiResult.Success)?.data.orEmpty()
            val trendingItems = (trending as? ApiResult.Success)?.data.orEmpty()
            val randomRecent = recentItems.randomOrNull()
            val hero = if (randomRecent != null) {
                (repository.contentById(randomRecent.id) as? ApiResult.Success)?.data
                    ?: randomRecent
            } else {
                null
            }

            val sessionProfileId = readSessionProfileId()
            val profileId = sessionProfileId?.toLongOrNull()
            val personalizedRecs = readPersonalizedRecs(sessionProfileId)

            val cw = readContinueWatching(profileId)
            val rec = if (profileId != null) {
                (repository.recommendations(profileId) as? ApiResult.Success)?.data.orEmpty()
            } else {
                emptyList()
            }
            val fav = if (profileId != null) {
                (repository.favorites(profileId) as? ApiResult.Success)?.data.orEmpty()
            } else {
                emptyList()
            }
            val again = if (profileId != null) {
                (repository.watchAgain(profileId) as? ApiResult.Success)?.data.orEmpty()
            } else {
                emptyList()
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    items = recentItems,
                    recent = recentItems,
                    comingSoon = comingSoonItems,
                    trending = trendingItems,
                    hero = hero,
                    continueWatching = cw,
                    recommendations = rec,
                    favorites = fav,
                    watchAgain = again,
                    personalizedRecs = personalizedRecs,
                    message = if (recentItems.isEmpty() && comingSoonItems.isEmpty()) error else null,
                )
            }
        }
    }

    /**
     * Recarga SOLO continue-watching (TV la invoca en ON_RESUME al volver al
     * Inicio): hero/containers/recomendados no se tocan. Relee también el flag
     * personalizedRecs por si cambió en Cuenta; la lista de recomendados queda
     * intacta.
     */
    fun refreshContinueWatching() {
        viewModelScope.launch {
            val sessionProfileId = readSessionProfileId()
            val cw = readContinueWatching(sessionProfileId?.toLongOrNull())
            val personalizedRecs = readPersonalizedRecs(sessionProfileId)
            _uiState.update { it.copy(continueWatching = cw, personalizedRecs = personalizedRecs) }
        }
    }

    private suspend fun readSessionProfileId(): String? = try {
        sessionRepository.session.first().profile?.id
    } catch (_: Exception) {
        null
    }

    private suspend fun readPersonalizedRecs(sessionProfileId: String?): Boolean = sessionProfileId?.let {
        try {
            sessionRepository.profilePrefs(it).first().personalizedRecs
        } catch (_: Exception) {
            true
        }
    } ?: true

    private suspend fun readContinueWatching(profileId: Long?): List<ContinueWatchingEntry> {
        if (profileId == null) {
            return emptyList()
        }
        return (repository.continueWatchingEntries(profileId) as? ApiResult.Success)?.data.orEmpty()
    }
}
