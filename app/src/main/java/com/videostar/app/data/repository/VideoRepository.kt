package com.videostar.app.data.repository

import android.net.Uri
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.videostar.app.data.firebase.FirebaseServiceProvider
import com.videostar.app.data.model.Comment
import com.videostar.app.data.model.UploadProgressState
import com.videostar.app.data.model.Video
import com.videostar.app.data.model.VideoStatus
import com.videostar.app.data.model.WatchHistoryItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Cloud Firestore + Cloud Storage repository for VideoStar.
 *
 * Security Enforcement:
 * - Normal viewer queries explicitly filter `status == "PUBLISHED"` to satisfy `firestore.rules`.
 * - Video creation, updates, publish/unpublish, deletion, and Cloud Storage uploads are enforced
 *   on the backend by `firestore.rules` and `storage.rules` (`isOwnerAdmin()`).
 */
class VideoRepository(private val firebase: FirebaseServiceProvider) {

    fun observePublishedVideos(category: String = "All"): Flow<List<Video>> {
        val db = firebase.firestore ?: return flowOf(emptyList())

        return callbackFlow {
            var query: Query = db.collection("videos")
                .whereEqualTo("status", VideoStatus.PUBLISHED.firestoreValue)

            if (category != "All") {
                query = query.whereEqualTo("category", category)
            }

            query = query.orderBy("publishedAt", Query.Direction.DESCENDING).limit(50)

            val registration = query.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val videos = snapshot?.documents?.mapNotNull { it.toVideoModel() }.orEmpty()
                trySend(videos)
            }
            awaitClose { registration.remove() }
        }
    }

    fun observeTrendingVideos(): Flow<List<Video>> {
        val db = firebase.firestore ?: return flowOf(emptyList())

        return callbackFlow {
            val query = db.collection("videos")
                .whereEqualTo("status", VideoStatus.PUBLISHED.firestoreValue)
                .orderBy("viewCount", Query.Direction.DESCENDING)
                .limit(30)

            val registration = query.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.documents?.mapNotNull { it.toVideoModel() }.orEmpty())
            }
            awaitClose { registration.remove() }
        }
    }

    /**
     * Owner-only catalog observer (includes PUBLISHED, DRAFT, and UNLISTED videos).
     * Rejected by Firestore rules if invoked by any non-owner account.
     */
    fun observeAllVideosForOwner(): Flow<List<Video>> {
        val db = firebase.firestore ?: return flowOf(emptyList())

        return callbackFlow {
            val query = db.collection("videos")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(100)

            val registration = query.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.documents?.mapNotNull { it.toVideoModel() }.orEmpty())
            }
            awaitClose { registration.remove() }
        }
    }

    suspend fun getVideoById(videoId: String): Result<Video> {
        val db = firebase.firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured."))
        return runCatching {
            val doc = db.collection("videos").document(videoId).get().await()
            doc.toVideoModel() ?: error("Video not found.")
        }
    }

    suspend fun searchPublishedVideos(queryText: String, category: String = "All"): Result<List<Video>> {
        val db = firebase.firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured."))

        return runCatching {
            val normalized = queryText.trim().lowercase()
            var query: Query = db.collection("videos")
                .whereEqualTo("status", VideoStatus.PUBLISHED.firestoreValue)

            if (category != "All") {
                query = query.whereEqualTo("category", category)
            }

            val docs = query.orderBy("publishedAt", Query.Direction.DESCENDING)
                .limit(100)
                .get()
                .await()

            val all = docs.documents.mapNotNull { it.toVideoModel() }
            if (normalized.isBlank()) {
                all
            } else {
                all.filter { video ->
                    video.title.lowercase().contains(normalized) ||
                        video.description.lowercase().contains(normalized) ||
                        video.category.lowercase().contains(normalized) ||
                        video.tags.any { it.lowercase().contains(normalized) }
                }
            }
        }
    }

    suspend fun incrementViewCount(videoId: String): Result<Unit> {
        val db = firebase.firestore ?: return Result.success(Unit)
        return runCatching {
            db.collection("videos").document(videoId)
                .update("viewCount", FieldValue.increment(1L))
                .await()
        }
    }

    suspend fun isVideoLikedByCurrentUser(videoId: String): Boolean {
        val db = firebase.firestore ?: return false
        val uid = firebase.auth?.currentUser?.uid ?: return false
        return try {
            db.collection("videos").document(videoId)
                .collection("likes").document(uid)
                .get().await().exists()
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Atomically toggles a like using a Firestore WriteBatch so `likes/{uid}` and `likeCount`
     * remain synchronized and satisfy the `existsAfter` security rule invariant.
     */
    suspend fun toggleLike(videoId: String, currentlyLiked: Boolean): Result<Boolean> {
        val db = firebase.firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured."))
        val uid = firebase.auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Please sign in to like videos."))

        return runCatching {
            val videoRef = db.collection("videos").document(videoId)
            val likeRef = videoRef.collection("likes").document(uid)

            val batch = db.batch()
            if (currentlyLiked) {
                batch.delete(likeRef)
                batch.update(videoRef, "likeCount", FieldValue.increment(-1L))
            } else {
                batch.set(likeRef, mapOf("uid" to uid, "createdAt" to FieldValue.serverTimestamp()))
                batch.update(videoRef, "likeCount", FieldValue.increment(1L))
            }
            batch.commit().await()
            !currentlyLiked
        }
    }

    fun observeComments(videoId: String): Flow<List<Comment>> {
        val db = firebase.firestore ?: return flowOf(emptyList())

        return callbackFlow {
            val registration = db.collection("videos").document(videoId)
                .collection("comments")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val comments = snapshot?.documents?.map { doc ->
                        Comment(
                            id = doc.getString("id") ?: doc.id,
                            videoId = doc.getString("videoId") ?: videoId,
                            authorUid = doc.getString("authorUid").orEmpty(),
                            authorName = doc.getString("authorName") ?: "Viewer",
                            text = doc.getString("text").orEmpty(),
                            createdAtMillis = doc.getTimestamp("createdAt")?.toDate()?.time
                                ?: System.currentTimeMillis()
                        )
                    }.orEmpty()
                    trySend(comments)
                }
            awaitClose { registration.remove() }
        }
    }

    suspend fun postComment(videoId: String, text: String): Result<Unit> {
        val db = firebase.firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured."))
        val user = firebase.auth?.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in to post a comment."))

        val cleanText = text.trim().take(1000)
        if (cleanText.isBlank()) {
            return Result.failure(IllegalArgumentException("Comment cannot be empty."))
        }

        return runCatching {
            val commentId = "cmt_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val videoRef = db.collection("videos").document(videoId)
            val commentRef = videoRef.collection("comments").document(commentId)

            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "id" to commentId,
                    "videoId" to videoId,
                    "authorUid" to user.uid,
                    "authorName" to (user.displayName?.take(80)?.ifBlank { null }
                        ?: user.email?.substringBefore("@") ?: "Viewer"),
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(videoRef, "commentCount", FieldValue.increment(1L))
            batch.commit().await()
        }
    }

    fun observeWatchHistory(): Flow<List<WatchHistoryItem>> {
        val db = firebase.firestore ?: return flowOf(emptyList())
        val uid = firebase.auth?.currentUser?.uid ?: return flowOf(emptyList())

        return callbackFlow {
            val registration = db.collection("users").document(uid)
                .collection("watchHistory")
                .orderBy("watchedAt", Query.Direction.DESCENDING)
                .limit(50)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val items = snapshot?.documents?.map { doc ->
                        WatchHistoryItem(
                            videoId = doc.getString("videoId") ?: doc.id,
                            title = doc.getString("title").orEmpty(),
                            thumbnailUrl = doc.getString("thumbnailUrl").orEmpty(),
                            category = doc.getString("category").orEmpty(),
                            creatorName = doc.getString("creatorName") ?: "VideoStar Originals",
                            durationSec = doc.getLong("durationSec") ?: 0L,
                            progressSec = doc.getLong("progressSec") ?: 0L,
                            watchedAtMillis = doc.getTimestamp("watchedAt")?.toDate()?.time
                                ?: System.currentTimeMillis()
                        )
                    }.orEmpty()
                    trySend(items)
                }
            awaitClose { registration.remove() }
        }
    }

    suspend fun recordWatchHistory(video: Video, progressSec: Long): Result<Unit> {
        val db = firebase.firestore ?: return Result.success(Unit)
        val uid = firebase.auth?.currentUser?.uid ?: return Result.success(Unit)

        return runCatching {
            db.collection("users").document(uid)
                .collection("watchHistory").document(video.id)
                .set(
                    mapOf(
                        "videoId" to video.id,
                        "title" to video.title.take(140),
                        "thumbnailUrl" to video.thumbnailUrl,
                        "category" to video.category,
                        "creatorName" to video.creatorName,
                        "durationSec" to video.durationSec,
                        "progressSec" to progressSec.coerceIn(0L, video.durationSec.coerceAtLeast(0L)),
                        "watchedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
    }

    suspend fun clearWatchHistoryItem(videoId: String): Result<Unit> {
        val db = firebase.firestore ?: return Result.success(Unit)
        val uid = firebase.auth?.currentUser?.uid ?: return Result.success(Unit)
        return runCatching {
            db.collection("users").document(uid)
                .collection("watchHistory").document(videoId)
                .delete()
                .await()
        }
    }

    // -------------------------------------------------------------------------
    // OWNER-ONLY OPERATIONS (Enforced by Firebase Firestore & Storage Rules)
    // -------------------------------------------------------------------------

    suspend fun uploadAndSaveVideo(
        existingVideoId: String?,
        title: String,
        description: String,
        category: String,
        tags: List<String>,
        durationSec: Long,
        publishImmediately: Boolean,
        thumbnailUri: Uri?,
        video720pUri: Uri?,
        video1080pUri: Uri?,
        existingThumbnailUrl: String = "",
        existingUrl720p: String = "",
        existingUrl1080p: String = "",
        onProgress: (UploadProgressState) -> Unit
    ): Result<String> {
        val db = firebase.firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured."))
        val storage = firebase.storage
            ?: return Result.failure(IllegalStateException("Firebase Cloud Storage is not configured."))
        val user = firebase.auth?.currentUser
            ?: return Result.failure(SecurityException("Owner authentication required."))

        return runCatching {
            val videoId = existingVideoId ?: "vid_${UUID.randomUUID().toString().replace("-", "").take(16)}"

            var finalThumbnailUrl = existingThumbnailUrl
            var finalUrl720p = existingUrl720p
            var finalUrl1080p = existingUrl1080p

            if (thumbnailUri != null) {
                onProgress(UploadProgressState(true, "Uploading thumbnail...", 0.1f))
                val thumbRef = storage.reference.child("thumbnails/$videoId/cover.jpg")
                thumbRef.putFile(thumbnailUri).addOnProgressListener { task ->
                    val frac = if (task.totalByteCount > 0) task.bytesTransferred.toFloat() / task.totalByteCount else 0f
                    onProgress(UploadProgressState(true, "Uploading thumbnail...", 0.05f + frac * 0.15f))
                }.await()
                finalThumbnailUrl = thumbRef.downloadUrl.await().toString()
            }

            if (video720pUri != null) {
                onProgress(UploadProgressState(true, "Uploading 720p HD MP4...", 0.25f))
                val ref720 = storage.reference.child("videos/$videoId/720p.mp4")
                ref720.putFile(video720pUri).addOnProgressListener { task ->
                    val frac = if (task.totalByteCount > 0) task.bytesTransferred.toFloat() / task.totalByteCount else 0f
                    onProgress(UploadProgressState(true, "Uploading 720p HD MP4...", 0.20f + frac * 0.35f))
                }.await()
                finalUrl720p = ref720.downloadUrl.await().toString()
            }

            if (video1080pUri != null) {
                onProgress(UploadProgressState(true, "Uploading 1080p Full HD MP4...", 0.60f))
                val ref1080 = storage.reference.child("videos/$videoId/1080p.mp4")
                ref1080.putFile(video1080pUri).addOnProgressListener { task ->
                    val frac = if (task.totalByteCount > 0) task.bytesTransferred.toFloat() / task.totalByteCount else 0f
                    onProgress(UploadProgressState(true, "Uploading 1080p Full HD MP4...", 0.55f + frac * 0.35f))
                }.await()
                finalUrl1080p = ref1080.downloadUrl.await().toString()
            }

            require(finalThumbnailUrl.startsWith("https://")) { "A valid thumbnail image is required." }
            require(finalUrl720p.startsWith("https://") || finalUrl1080p.startsWith("https://")) {
                "Upload at least one MP4 rendition (720p HD or 1080p Full HD)."
            }

            onProgress(UploadProgressState(true, "Publishing metadata to Cloud Firestore...", 0.94f))

            val cleanTitle = title.trim().take(140)
            val cleanDesc = description.trim().take(5000)
            val cleanTags = tags.map { it.trim() }.filter { it.isNotBlank() }.take(10)
            val keywords = (cleanTitle.lowercase().split(" ") + cleanTags.map { it.lowercase() })
                .filter { it.length >= 2 }
                .distinct()
                .take(30)

            val status = if (publishImmediately) VideoStatus.PUBLISHED else VideoStatus.DRAFT
            val now = Timestamp.now()

            val payload = hashMapOf<String, Any?>(
                "id" to videoId,
                "title" to cleanTitle,
                "description" to cleanDesc,
                "category" to category,
                "tags" to cleanTags,
                "searchKeywords" to keywords,
                "thumbnailUrl" to finalThumbnailUrl,
                "videoUrl720p" to finalUrl720p,
                "videoUrl1080p" to finalUrl1080p,
                "durationSec" to durationSec.coerceIn(1L, 43200L),
                "status" to status.firestoreValue,
                "ownerUid" to user.uid,
                "creatorName" to (user.displayName?.ifBlank { null } ?: "VideoStar Originals"),
                "updatedAt" to now
            )

            val docRef = db.collection("videos").document(videoId)
            if (existingVideoId == null) {
                payload["viewCount"] = 0L
                payload["likeCount"] = 0L
                payload["commentCount"] = 0L
                payload["createdAt"] = now
                payload["publishedAt"] = if (publishImmediately) now else null
                docRef.set(payload).await()
            } else {
                val existing = docRef.get().await()
                payload["viewCount"] = existing.getLong("viewCount") ?: 0L
                payload["likeCount"] = existing.getLong("likeCount") ?: 0L
                payload["commentCount"] = existing.getLong("commentCount") ?: 0L
                payload["createdAt"] = existing.getTimestamp("createdAt") ?: now
                payload["publishedAt"] = if (publishImmediately) (existing.getTimestamp("publishedAt") ?: now) else existing.getTimestamp("publishedAt")
                docRef.set(payload).await()
            }

            onProgress(UploadProgressState(false, "Completed", 1f, completedVideoId = videoId))
            videoId
        }
    }

    suspend fun updateVideoStatus(video: Video, newStatus: VideoStatus): Result<Unit> {
        val db = firebase.firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured."))
        return runCatching {
            val now = Timestamp.now()
            val updated = hashMapOf<String, Any?>(
                "id" to video.id,
                "title" to video.title,
                "description" to video.description,
                "category" to video.category,
                "tags" to video.tags,
                "thumbnailUrl" to video.thumbnailUrl,
                "videoUrl720p" to video.videoUrl720p,
                "videoUrl1080p" to video.videoUrl1080p,
                "durationSec" to video.durationSec,
                "status" to newStatus.firestoreValue,
                "viewCount" to video.viewCount,
                "likeCount" to video.likeCount,
                "commentCount" to video.commentCount,
                "ownerUid" to video.ownerUid,
                "creatorName" to video.creatorName,
                "createdAt" to Timestamp(video.createdAtMillis / 1000, 0),
                "updatedAt" to now,
                "publishedAt" to if (newStatus == VideoStatus.PUBLISHED) now else null
            )
            db.collection("videos").document(video.id).set(updated).await()
        }
    }

    suspend fun deleteVideo(videoId: String): Result<Unit> {
        val db = firebase.firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured."))
        val storage = firebase.storage

        return runCatching {
            // Delete Firestore document (strictly checked by isOwnerAdmin() rule)
            db.collection("videos").document(videoId).delete().await()

            // Best-effort cleanup of Cloud Storage objects (also owner-only in storage.rules)
            storage?.let { s ->
                runCatching { s.reference.child("videos/$videoId/720p.mp4").delete().await() }
                runCatching { s.reference.child("videos/$videoId/1080p.mp4").delete().await() }
                runCatching { s.reference.child("thumbnails/$videoId/cover.jpg").delete().await() }
            }
        }
    }

    private fun DocumentSnapshot.toVideoModel(): Video? {
        val docId = getString("id") ?: id
        val title = getString("title") ?: return null
        return Video(
            id = docId,
            title = title,
            description = getString("description").orEmpty(),
            category = getString("category") ?: "Featured",
            tags = (get("tags") as? List<*>)?.filterIsInstance<String>().orEmpty(),
            thumbnailUrl = getString("thumbnailUrl").orEmpty(),
            videoUrl720p = getString("videoUrl720p").orEmpty(),
            videoUrl1080p = getString("videoUrl1080p").orEmpty(),
            durationSec = getLong("durationSec") ?: 0L,
            status = VideoStatus.fromValue(getString("status")),
            viewCount = getLong("viewCount") ?: 0L,
            likeCount = getLong("likeCount") ?: 0L,
            commentCount = getLong("commentCount") ?: 0L,
            ownerUid = getString("ownerUid").orEmpty(),
            creatorName = getString("creatorName") ?: "VideoStar Originals",
            createdAtMillis = getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis(),
            updatedAtMillis = getTimestamp("updatedAt")?.toDate()?.time ?: System.currentTimeMillis(),
            publishedAtMillis = getTimestamp("publishedAt")?.toDate()?.time
        )
    }
}
