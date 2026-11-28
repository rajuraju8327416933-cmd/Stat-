package com.videostar.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videostar.app.data.model.AdminDashboardStats
import com.videostar.app.data.model.UploadProgressState
import com.videostar.app.data.model.Video
import com.videostar.app.data.model.VideoStatus
import com.videostar.app.data.repository.AuthRepository
import com.videostar.app.data.repository.VideoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val isOwnerVerified: Boolean = false,
    val ownerEmail: String = "",
    val isAuthenticating: Boolean = false,
    val videos: List<Video> = emptyList(),
    val stats: AdminDashboardStats = AdminDashboardStats(),
    val editingVideo: Video? = null,
    val uploadProgress: UploadProgressState = UploadProgressState(),
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

class AdminViewModel(
    private val authRepository: AuthRepository,
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private var catalogJob: Job? = null

    init {
        verifyCurrentSession()
    }

    fun verifyCurrentSession() {
        viewModelScope.launch {
            val isOwner = authRepository.verifyOwnerAdminOnBackend()
            _uiState.update { it.copy(isOwnerVerified = isOwner) }
            if (isOwner) {
                observeCatalog()
            }
        }
    }

    fun signInAsOwner(email: String, password: String, onSuccess: () -> Unit) {
        _uiState.update { it.copy(isAuthenticating = true, errorMessage = null, feedbackMessage = null) }
        viewModelScope.launch {
            authRepository.signInOwnerAdmin(email, password)
                .onSuccess { profile ->
                    _uiState.update {
                        it.copy(
                            isOwnerVerified = true,
                            ownerEmail = profile.email,
                            isAuthenticating = false,
                            errorMessage = null
                        )
                    }
                    observeCatalog()
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isOwnerVerified = false,
                            isAuthenticating = false,
                            errorMessage = error.localizedMessage ?: "Owner verification failed."
                        )
                    }
                }
        }
    }

    private fun observeCatalog() {
        catalogJob?.cancel()
        catalogJob = viewModelScope.launch {
            videoRepository.observeAllVideosForOwner()
                .catch { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.localizedMessage ?: "Permission denied by Firestore rules.")
                    }
                }
                .collect { videos ->
                    val stats = AdminDashboardStats(
                        totalVideos = videos.size,
                        publishedVideos = videos.count { it.status == VideoStatus.PUBLISHED },
                        draftVideos = videos.count { it.status != VideoStatus.PUBLISHED },
                        totalViews = videos.sumOf { it.viewCount },
                        totalLikes = videos.sumOf { it.likeCount }
                    )
                    _uiState.update { it.copy(videos = videos, stats = stats) }
                }
        }
    }

    fun loadVideoForEdit(videoId: String) {
        viewModelScope.launch {
            videoRepository.getVideoById(videoId)
                .onSuccess { video ->
                    _uiState.update { it.copy(editingVideo = video) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(errorMessage = error.localizedMessage) }
                }
        }
    }

    fun togglePublishStatus(video: Video) {
        val nextStatus = if (video.status == VideoStatus.PUBLISHED) VideoStatus.DRAFT else VideoStatus.PUBLISHED
        viewModelScope.launch {
            videoRepository.updateVideoStatus(video, nextStatus)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            feedbackMessage = if (nextStatus == VideoStatus.PUBLISHED) {
                                "Published \"${video.title}\"."
                            } else {
                                "Moved \"${video.title}\" to drafts."
                            }
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(errorMessage = error.localizedMessage ?: "Failed to update status.") }
                }
        }
    }

    fun deleteVideo(video: Video) {
        viewModelScope.launch {
            videoRepository.deleteVideo(video.id)
                .onSuccess {
                    _uiState.update { it.copy(feedbackMessage = "Deleted \"${video.title}\".") }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(errorMessage = error.localizedMessage ?: "Delete rejected by backend.") }
                }
        }
    }

    fun uploadOrUpdateVideo(
        existingVideoId: String?,
        title: String,
        description: String,
        category: String,
        tagsRaw: String,
        durationSec: Long,
        publishImmediately: Boolean,
        thumbnailUri: Uri?,
        video720pUri: Uri?,
        video1080pUri: Uri?,
        onCompleted: () -> Unit
    ) {
        val existing = _uiState.value.editingVideo
        val tags = tagsRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }

        viewModelScope.launch {
            videoRepository.uploadAndSaveVideo(
                existingVideoId = existingVideoId,
                title = title,
                description = description,
                category = category,
                tags = tags,
                durationSec = durationSec,
                publishImmediately = publishImmediately,
                thumbnailUri = thumbnailUri,
                video720pUri = video720pUri,
                video1080pUri = video1080pUri,
                existingThumbnailUrl = existing?.thumbnailUrl.orEmpty(),
                existingUrl720p = existing?.videoUrl720p.orEmpty(),
                existingUrl1080p = existing?.videoUrl1080p.orEmpty(),
                onProgress = { progress ->
                    _uiState.update { it.copy(uploadProgress = progress) }
                }
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        feedbackMessage = if (existingVideoId == null) "Video uploaded successfully." else "Video updated.",
                        errorMessage = null
                    )
                }
                onCompleted()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        uploadProgress = UploadProgressState(
                            isUploading = false,
                            errorMessage = error.localizedMessage ?: "Upload failed."
                        ),
                        errorMessage = error.localizedMessage ?: "Upload rejected by Firebase Security Rules."
                    )
                }
            }
        }
    }

    fun signOutAdmin() {
        catalogJob?.cancel()
        authRepository.signOut()
        _uiState.value = AdminUiState()
    }
}
