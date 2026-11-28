package com.videostar.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videostar.app.data.model.WatchHistoryItem
import com.videostar.app.data.repository.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val items: List<WatchHistoryItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class HistoryViewModel(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            videoRepository.observeWatchHistory()
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.localizedMessage)
                    }
                }
                .collect { items ->
                    _uiState.update { it.copy(items = items, isLoading = false, errorMessage = null) }
                }
        }
    }

    fun removeItem(videoId: String) {
        viewModelScope.launch {
            videoRepository.clearWatchHistoryItem(videoId)
        }
    }
}
