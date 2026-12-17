package app.miteve.presentation.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.model.ContinueWatchingEntry
import app.miteve.domain.repository.ContentRepository
import app.miteve.domain.session.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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
            val trending = trendingDeferred.await()
            // The hero depends on the chosen content: it is requested in parallel
            // while comingSoon is still in flight. recent details
            // usually come without a trailer; trending ones do bring one, so the
            // pool mixes both rows and details with a trailer and
            // images are preferred. Up to 6 details in parallel: network depth
            // remains 1 RTT after recent/trending, same as before, so
            // the first paint is not delayed.
            val heroDeferred = async {
                val recentPool = (recent as? ApiResult.Success)?.data.orEmpty()
                val trendingPool = (trending as? ApiResult.Success)?.data.orEmpty()
                val pool = (recentPool + trendingPool)
                    .distinctBy { it.id }
                    .shuffled()
                if (pool.isEmpty()) {
                    null
                } else {
                    val candidates = pool.take(6)
                    val details = candidates
                        .map { candidate ->
                            async {
                                (repository.contentById(candidate.id) as? ApiResult.Success)?.data
                            }
                        }
                        .awaitAll()
                    val paired = candidates.zip(details)
                    paired.firstOrNull { (_, detail) ->
                        detail != null && detail.trailer.isNotBlank() && detail.hasImages
                    }?.second
                        ?: paired.firstOrNull { (_, detail) -> detail?.hasImages == true }?.second
                        ?: paired.firstOrNull { (_, detail) -> detail != null }?.second
                        ?: candidates.firstOrNull { it.hasImages }
                        ?: candidates.firstOrNull()
                }
            }
            val comingSoon = comingSoonDeferred.await()
            val hero = heroDeferred.await()

            val error = (recent as? ApiResult.Error)?.message
                ?: (comingSoon as? ApiResult.Error)?.message
                ?: (trending as? ApiResult.Error)?.message

            val recentItems = (recent as? ApiResult.Success)?.data.orEmpty()
            val comingSoonItems = (comingSoon as? ApiResult.Success)?.data.orEmpty()
            val trendingItems = (trending as? ApiResult.Success)?.data.orEmpty()

            // First emission: as soon as the core rows (hero/trending/
            // recent/coming soon) are ready the skeleton is hidden; the
            // personalized rows arrive in a second update.
            _uiState.update {
                it.copy(
                    isLoading = false,
                    items = recentItems,
                    recent = recentItems,
                    comingSoon = comingSoonItems,
                    trending = trendingItems,
                    hero = hero,
                    message = if (recentItems.isEmpty() && comingSoonItems.isEmpty()) error else null,
                )
            }

            val sessionProfileId = readSessionProfileId()
            val profileId = sessionProfileId?.toLongOrNull()
            val personalizedRecsDeferred = async { readPersonalizedRecs(sessionProfileId) }
            val cwDeferred = async { readContinueWatching(profileId) }
            val recDeferred = async {
                if (profileId != null) {
                    (repository.recommendations(profileId) as? ApiResult.Success)?.data.orEmpty()
                } else {
                    emptyList()
                }
            }
            val favDeferred = async {
                if (profileId != null) {
                    (repository.favorites(profileId) as? ApiResult.Success)?.data.orEmpty()
                } else {
                    emptyList()
                }
            }
            val againDeferred = async {
                if (profileId != null) {
                    (repository.watchAgain(profileId) as? ApiResult.Success)?.data.orEmpty()
                } else {
                    emptyList()
                }
            }
            // All personalized rows are requested in parallel; if any
            // fails it returns an empty list without touching what was already painted from the core.
            val (rec, fav, again) = awaitAll(recDeferred, favDeferred, againDeferred)
            val cw = cwDeferred.await()
            val personalizedRecs = personalizedRecsDeferred.await()

            _uiState.update {
                it.copy(
                    continueWatching = cw,
                    recommendations = rec,
                    favorites = fav,
                    watchAgain = again,
                    personalizedRecs = personalizedRecs,
                )
            }
        }
    }

    /**
     * Reloads ONLY continue-watching (TV invokes it on ON_RESUME when returning to
     * Inicio): hero/containers/recommendations are not touched. Also re-reads the
     * personalizedRecs flag in case it changed in Cuenta; the recommendations list remains
     * intact.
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
