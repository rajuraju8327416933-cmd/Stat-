package com.videostar.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videostar.app.data.model.Video
import com.videostar.app.data.repository.VideoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val selectedCategory: String = "All",
    val videos: List<Video> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var feedJob: Job? = null

    init {
        selectCategory("All")
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category, isLoading = true, errorMessage = null) }
        feedJob?.cancel()
        feedJob = viewModelScope.launch {
            videoRepository.observePublishedVideos(category)
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Unable to load videos.")
                    }
                }
                .collect { videos ->
                    _uiState.update {
                        it.copy(videos = videos, isLoading = false, errorMessage = null)
                    }
                }
        }
    }
}
