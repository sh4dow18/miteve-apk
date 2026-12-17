package app.miteve.presentation.feature.series

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.usecase.GetContentUseCase
import app.miteve.domain.usecase.GetSeriesContainersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeriesViewModel @Inject constructor(
    private val getSeries: GetSeriesContainersUseCase,
    private val getContent: GetContentUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SeriesUiState())
    val uiState: StateFlow<SeriesUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onIntent(intent: SeriesIntent) {
        if (intent is SeriesIntent.Retry) {
            load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            when (val result = getSeries()) {
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, message = result.message)
                }
                is ApiResult.Success -> {
                    val containers = result.data
                    // Parity with pickRandomContainerContent.ts
                    val randomContainer = containers.randomOrNull()
                    val randomContent = randomContainer?.items?.randomOrNull()
                    // Same as Home (detail with images): the detail is only
                    // valid if it carries a backdrop; otherwise, the list item (cover) and
                    // ultimately the first item with images.
                    val hero = randomContent?.let { pick ->
                        (getContent(pick.id) as? ApiResult.Success)?.data
                            ?.takeIf { it.hasImages }
                            ?: pick.takeIf { it.hasImages }
                    } ?: containers.asSequence().flatMap { it.items }.firstOrNull { it.hasImages }
                    // A single emission with the hero included: if the rows are
                    // painted first, the hero is inserted late at the top and
                    // shifts all the content (visible jump on entry).
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            containers = containers,
                            hero = hero,
                        )
                    }
                }
            }
        }
    }
}
