package app.miteve.presentation.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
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

            val profileId = try {
                sessionRepository.session.first().profile?.id?.toLongOrNull()
            } catch (_: Exception) {
                null
            }

            val cw = if (profileId != null) {
                (repository.continueWatchingEntries(profileId) as? ApiResult.Success)?.data.orEmpty()
            } else {
                emptyList()
            }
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
                    message = if (recentItems.isEmpty() && comingSoonItems.isEmpty()) error else null,
                )
            }
        }
    }
}
