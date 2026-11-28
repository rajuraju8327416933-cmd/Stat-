package com.videostar.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videostar.app.data.model.Comment
import com.videostar.app.data.model.Video
import com.videostar.app.data.model.VideoQuality
import com.videostar.app.data.repository.VideoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VideoPlayerUiState(
    val video: Video? = null,
    val selectedQuality: VideoQuality = VideoQuality.FULL_HD_1080P,
    val isFullscreen: Boolean = false,
    val isLiked: Boolean = false,
    val comments: List<Comment> = emptyList(),
    val relatedVideos: List<Video> = emptyList(),
    val commentDraft: String = "",
    val isLoading: Boolean = true,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class VideoPlayerViewModel(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VideoPlayerUiState())
    val uiState: StateFlow<VideoPlayerUiState> = _uiState.asStateFlow()

    private var commentsJob: Job? = null
    private var relatedJob: Job? = null
    private var viewCountedForId: String? = null

    fun loadVideo(videoId: String) {
        if (videoId.isBlank()) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            videoRepository.getVideoById(videoId)
                .onSuccess { video ->
                    val defaultQuality = if (video.videoUrl1080p.isNotBlank()) {
                        VideoQuality.FULL_HD_1080P
                    } else {
                        VideoQuality.HD_720P
                    }
                    val liked = videoRepository.isVideoLikedByCurrentUser(videoId)

                    _uiState.update {
                        it.copy(
                            video = video,
                            selectedQuality = defaultQuality,
                            isLiked = liked,
                            isLoading = false,
                            errorMessage = null
                        )
                    }

                    if (viewCountedForId != videoId) {
                        viewCountedForId = videoId
                        videoRepository.incrementViewCount(videoId)
                        videoRepository.recordWatchHistory(video, progressSec = 0L)
                    }

                    observeComments(videoId)
                    observeRelated(video.category, excludeId = videoId)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Unable to load video."
                        )
                    }
                }
        }
    }

    private fun observeComments(videoId: String) {
        commentsJob?.cancel()
        commentsJob = viewModelScope.launch {
            videoRepository.observeComments(videoId)
                .catch { /* keep existing state */ }
                .collect { list ->
                    _uiState.update { it.copy(comments = list) }
                }
        }
    }

    private fun observeRelated(category: String, excludeId: String) {
        relatedJob?.cancel()
        relatedJob = viewModelScope.launch {
            videoRepository.observePublishedVideos(category)
                .catch { /* keep existing state */ }
                .collect { list ->
                    _uiState.update { state ->
                        state.copy(relatedVideos = list.filter { it.id != excludeId }.take(8))
                    }
                }
        }
    }

    fun selectQuality(quality: VideoQuality) {
        _uiState.update { it.copy(selectedQuality = quality) }
    }

    fun setFullscreen(fullscreen: Boolean) {
        _uiState.update { it.copy(isFullscreen = fullscreen) }
    }

    fun toggleLike() {
        val current = _uiState.value
        val video = current.video ?: return

        viewModelScope.launch {
            videoRepository.toggleLike(video.id, current.isLiked)
                .onSuccess { nowLiked ->
                    val delta = if (nowLiked) 1L else -1L
                    _uiState.update { state ->
                        state.copy(
                            isLiked = nowLiked,
                            video = state.video?.copy(likeCount = (video.likeCount + delta).coerceAtLeast(0L)),
                            statusMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(statusMessage = error.localizedMessage ?: "Sign in to like videos.") }
                }
        }
    }

    fun onCommentDraftChanged(text: String) {
        _uiState.update { it.copy(commentDraft = text.take(1000)) }
    }

    fun postComment() {
        val current = _uiState.value
        val video = current.video ?: return
        if (current.commentDraft.isBlank()) return

        viewModelScope.launch {
            videoRepository.postComment(video.id, current.commentDraft)
                .onSuccess {
                    _uiState.update { it.copy(commentDraft = "", statusMessage = "Comment posted.") }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(statusMessage = error.localizedMessage ?: "Unable to post comment.") }
                }
        }
    }

    fun saveWatchProgress(positionSec: Long) {
        val video = _uiState.value.video ?: return
        viewModelScope.launch {
            videoRepository.recordWatchHistory(video, positionSec)
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
