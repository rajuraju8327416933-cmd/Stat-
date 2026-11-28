package com.videostar.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videostar.app.data.model.Video
import com.videostar.app.data.repository.VideoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val selectedCategory: String = "All",
    val results: List<Video> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val isSearching: Boolean = false,
    val errorMessage: String? = null
)

class SearchViewModel(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        triggerSearch(newQuery, _uiState.value.selectedCategory)
    }

    fun onCategoryChange(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        triggerSearch(_uiState.value.query, category)
    }

    fun submitQuery(query: String) {
        val clean = query.trim()
        if (clean.isNotBlank()) {
            _uiState.update { state ->
                val updated = (listOf(clean) + state.recentSearches).distinct().take(8)
                state.copy(query = clean, recentSearches = updated)
            }
        }
        triggerSearch(clean, _uiState.value.selectedCategory, immediate = true)
    }

    private fun triggerSearch(query: String, category: String, immediate: Boolean = false) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (!immediate) delay(250L)
            _uiState.update { it.copy(isSearching = true, errorMessage = null) }
            videoRepository.searchPublishedVideos(query, category)
                .onSuccess { matches ->
                    _uiState.update { it.copy(results = matches, isSearching = false) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSearching = false,
                            errorMessage = error.localizedMessage ?: "Search unavailable until Firebase is configured."
                        )
                    }
                }
        }
    }
}
