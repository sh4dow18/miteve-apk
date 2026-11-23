package app.miteve.presentation.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.usecase.GetContinueWatchingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getContinueWatching: GetContinueWatchingUseCase,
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
            getContinueWatching().collect { result ->
                _uiState.update {
                    when (result) {
                        is ApiResult.Loading -> it.copy(isLoading = true, message = null)
                        is ApiResult.Success -> it.copy(
                            isLoading = false,
                            items = result.data,
                            message = null,
                        )
                        is ApiResult.Error -> it.copy(isLoading = false, message = result.message)
                    }
                }
            }
        }
    }
}
