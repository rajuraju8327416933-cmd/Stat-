package com.videostar.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videostar.app.data.model.Video
import com.videostar.app.data.repository.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExploreUiState(
    val selectedCategory: String = "All",
    val trendingVideos: List<Video> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class ExploreViewModel(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        loadTrending()
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    private fun loadTrending() {
        viewModelScope.launch {
            videoRepository.observeTrendingVideos()
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Failed to load trending feed.")
                    }
                }
                .collect { list ->
                    _uiState.update {
                        it.copy(trendingVideos = list, isLoading = false, errorMessage = null)
                    }
                }
        }
    }
}
