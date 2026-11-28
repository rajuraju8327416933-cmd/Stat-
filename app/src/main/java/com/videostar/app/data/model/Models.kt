package com.videostar.app.data.model

enum class VideoQuality(val label: String) {
    HD_720P("720p HD"),
    FULL_HD_1080P("1080p Full HD")
}

enum class VideoStatus(val firestoreValue: String) {
    PUBLISHED("PUBLISHED"),
    DRAFT("DRAFT"),
    UNLISTED("UNLISTED");

    companion object {
        fun fromValue(value: String?): VideoStatus =
            entries.firstOrNull { it.firestoreValue == value } ?: DRAFT
    }
}

enum class UserRole {
    GUEST,
    VIEWER,
    OWNER_ADMIN
}

object VideoCategories {
    val all = listOf(
        "All",
        "Featured",
        "Cinema",
        "Music",
        "Technology",
        "Gaming",
        "Sports",
        "Documentary",
        "Education",
        "Podcasts"
    )

    val uploadChoices = all.filter { it != "All" }
}

data class Video(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Featured",
    val tags: List<String> = emptyList(),
    val thumbnailUrl: String = "",
    val videoUrl720p: String = "",
    val videoUrl1080p: String = "",
    val durationSec: Long = 0L,
    val status: VideoStatus = VideoStatus.PUBLISHED,
    val viewCount: Long = 0L,
    val likeCount: Long = 0L,
    val commentCount: Long = 0L,
    val ownerUid: String = "",
    val creatorName: String = "VideoStar Originals",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val publishedAtMillis: Long? = null
) {
    fun streamUrlFor(quality: VideoQuality): String {
        return when (quality) {
            VideoQuality.FULL_HD_1080P -> videoUrl1080p.ifBlank { videoUrl720p }
            VideoQuality.HD_720P -> videoUrl720p.ifBlank { videoUrl1080p }
        }
    }

    fun availableQualities(): List<VideoQuality> {
        val list = mutableListOf<VideoQuality>()
        if (videoUrl720p.isNotBlank()) list.add(VideoQuality.HD_720P)
        if (videoUrl1080p.isNotBlank()) list.add(VideoQuality.FULL_HD_1080P)
        return list
    }

    fun formattedDuration(): String {
        val hours = durationSec / 3600
        val minutes = (durationSec % 3600) / 60
        val seconds = durationSec % 60
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    fun formattedViews(): String {
        return when {
            viewCount >= 1_000_000 -> String.format("%.1fM views", viewCount / 1_000_000.0)
            viewCount >= 1_000 -> String.format("%.1fK views", viewCount / 1_000.0)
            else -> "$viewCount views"
        }
    }
}

data class Comment(
    val id: String = "",
    val videoId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val text: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class WatchHistoryItem(
    val videoId: String = "",
    val title: String = "",
    val thumbnailUrl: String = "",
    val category: String = "",
    val creatorName: String = "VideoStar Originals",
    val durationSec: Long = 0L,
    val progressSec: Long = 0L,
    val watchedAtMillis: Long = System.currentTimeMillis()
) {
    val progressFraction: Float
        get() = if (durationSec > 0L) (progressSec.toFloat() / durationSec.toFloat()).coerceIn(0f, 1f) else 0f
}

data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val preferredQuality: VideoQuality = VideoQuality.FULL_HD_1080P,
    val role: UserRole = UserRole.GUEST
)

data class UploadProgressState(
    val isUploading: Boolean = false,
    val stageLabel: String = "",
    val progressFraction: Float = 0f,
    val errorMessage: String? = null,
    val completedVideoId: String? = null
)

data class AdminDashboardStats(
    val totalVideos: Int = 0,
    val publishedVideos: Int = 0,
    val draftVideos: Int = 0,
    val totalViews: Long = 0L,
    val totalLikes: Long = 0L
)
