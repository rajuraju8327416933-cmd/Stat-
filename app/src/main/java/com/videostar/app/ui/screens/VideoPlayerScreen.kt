package com.videostar.app.ui.screens

import android.content.Intent
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.videostar.app.ads.VideoStarAdMobBanner
import com.videostar.app.core.theme.VideoStarBlack
import com.videostar.app.core.theme.VideoStarBorder
import com.videostar.app.core.theme.VideoStarRed
import com.videostar.app.core.theme.VideoStarSurface
import com.videostar.app.core.theme.VideoStarSurfaceElevated
import com.videostar.app.core.theme.VideoStarTextMuted
import com.videostar.app.core.theme.VideoStarTextSecondary
import com.videostar.app.core.theme.VideoStarWhite
import com.videostar.app.data.model.UserProfile
import com.videostar.app.data.model.VideoQuality
import com.videostar.app.ui.components.CompactVideoRow
import com.videostar.app.ui.viewmodel.VideoPlayerViewModel

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    videoId: String,
    viewModel: VideoPlayerViewModel,
    currentUser: UserProfile,
    onBack: () -> Unit,
    onToggleFullscreen: (Boolean) -> Unit,
    onOpenVideo: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showQualityMenu by remember { mutableStateOf(false) }

    LaunchedEffect(videoId) {
        viewModel.loadVideo(videoId)
    }

    // Native Android Media3 ExoPlayer instance
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    // Load or hot-swap MP4 rendition (720p HD / 1080p Full HD) while preserving playback timestamp
    val activeStreamUrl = state.video?.streamUrlFor(state.selectedQuality).orEmpty()
    LaunchedEffect(activeStreamUrl) {
        if (activeStreamUrl.isNotBlank()) {
            val previousPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            val wasPlaying = exoPlayer.playWhenReady
            val mediaItem = MediaItem.Builder()
                .setUri(activeStreamUrl)
                .setMimeType(MimeTypes.VIDEO_MP4)
                .build()
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            if (previousPositionMs > 0L) {
                exoPlayer.seekTo(previousPositionMs)
            }
            exoPlayer.playWhenReady = wasPlaying
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val watchedSec = (exoPlayer.currentPosition / 1000L).coerceAtLeast(0L)
            viewModel.saveWatchProgress(watchedSec)
            onToggleFullscreen(false)
            exoPlayer.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VideoStarBlack)
    ) {
        // Video Viewport (expands to fill screen in fullscreen mode)
        Box(
            modifier = if (state.isFullscreen) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            }.background(VideoStarBlack)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                        setShowNextButton(false)
                        setShowPreviousButton(false)
                    }
                },
                update = { playerView ->
                    playerView.player = exoPlayer
                }
            )

            // Top overlay bar: Back + Quality Selector + Fullscreen Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = VideoStarWhite
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(VideoStarBlack.copy(alpha = 0.72f))
                                .clickable { showQualityMenu = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.HighQuality,
                                contentDescription = "Select video quality",
                                tint = VideoStarRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (state.selectedQuality == VideoQuality.FULL_HD_1080P) "1080p" else "720p",
                                style = MaterialTheme.typography.labelSmall,
                                color = VideoStarWhite
                            )
                        }

                        DropdownMenu(
                            expanded = showQualityMenu,
                            onDismissRequest = { showQualityMenu = false },
                            containerColor = VideoStarSurfaceElevated
                        ) {
                            val qualities = state.video?.availableQualities().orEmpty()
                                .ifEmpty { listOf(VideoQuality.HD_720P, VideoQuality.FULL_HD_1080P) }
                            qualities.forEach { quality ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = quality.label,
                                            color = if (quality == state.selectedQuality) VideoStarRed else VideoStarWhite
                                        )
                                    },
                                    onClick = {
                                        viewModel.selectQuality(quality)
                                        showQualityMenu = false
                                    }
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            val next = !state.isFullscreen
                            viewModel.setFullscreen(next)
                            onToggleFullscreen(next)
                        }
                    ) {
                        Icon(
                            imageVector = if (state.isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = "Toggle fullscreen",
                            tint = VideoStarWhite
                        )
                    }
                }
            }
        }

        if (!state.isFullscreen) {
            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = VideoStarRed)
                    }
                }

                state.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = VideoStarTextSecondary
                        )
                    }
                }

                state.video != null -> {
                    val video = state.video!!
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item(key = "metadata") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = video.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = VideoStarWhite
                                )
                                Text(
                                    text = "${video.creatorName} · ${video.category} · ${video.formattedViews()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VideoStarTextSecondary
                                )

                                // Action Row: Like, Share, Quality Indicator
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (state.isLiked) VideoStarRed else VideoStarSurfaceElevated)
                                            .clickable { viewModel.toggleLike() }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (state.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                            contentDescription = "Like video",
                                            tint = VideoStarWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "${video.likeCount}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = VideoStarWhite
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(VideoStarSurfaceElevated)
                                            .clickable {
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_SUBJECT, video.title)
                                                    putExtra(
                                                        Intent.EXTRA_TEXT,
                                                        "Watch \"${video.title}\" on VideoStar (${video.category})"
                                                    )
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = "Share video",
                                            tint = VideoStarWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Share",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = VideoStarWhite
                                        )
                                    }
                                }

                                state.statusMessage?.let { msg ->
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = VideoStarRed
                                    )
                                }

                                // Video Description Box
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(VideoStarSurface)
                                        .border(1.dp, VideoStarBorder, RoundedCornerShape(10.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Description",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VideoStarWhite
                                    )
                                    Text(
                                        text = video.description.ifBlank { "No description provided." },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = VideoStarTextSecondary
                                    )
                                }

                                VideoStarAdMobBanner()
                            }
                            HorizontalDivider(color = VideoStarBorder)
                        }

                        // Comments Section
                        item(key = "comments_header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Comments (${state.comments.size})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = VideoStarWhite
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = state.commentDraft,
                                        onValueChange = viewModel::onCommentDraftChanged,
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        placeholder = {
                                            Text(
                                                text = if (currentUser.uid.isBlank()) "Sign in to comment..." else "Add a public comment...",
                                                color = VideoStarTextMuted
                                            )
                                        },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = VideoStarSurface,
                                            unfocusedContainerColor = VideoStarSurface,
                                            focusedBorderColor = VideoStarRed,
                                            unfocusedBorderColor = VideoStarBorder,
                                            focusedTextColor = VideoStarWhite,
                                            unfocusedTextColor = VideoStarWhite
                                        )
                                    )
                                    IconButton(
                                        onClick = viewModel::postComment,
                                        enabled = state.commentDraft.isNotBlank()
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Post comment",
                                            tint = if (state.commentDraft.isNotBlank()) VideoStarRed else VideoStarTextMuted
                                        )
                                    }
                                }
                            }
                        }

                        items(state.comments, key = { it.id }) { comment ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = comment.authorName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VideoStarWhite
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = comment.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VideoStarTextSecondary
                                )
                            }
                        }

                        if (state.relatedVideos.isNotEmpty()) {
                            item(key = "related_header") {
                                HorizontalDivider(color = VideoStarBorder, modifier = Modifier.padding(vertical = 12.dp))
                                Text(
                                    text = "Up Next",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = VideoStarWhite,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                            items(state.relatedVideos, key = { "rel_${it.id}" }) { related ->
                                CompactVideoRow(
                                    video = related,
                                    onClick = { onOpenVideo(related.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
