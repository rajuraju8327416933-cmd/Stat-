package com.videostar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.videostar.app.core.theme.VideoStarBlack
import com.videostar.app.core.theme.VideoStarBorder
import com.videostar.app.core.theme.VideoStarRed
import com.videostar.app.core.theme.VideoStarSuccess
import com.videostar.app.core.theme.VideoStarSurface
import com.videostar.app.core.theme.VideoStarTextSecondary
import com.videostar.app.core.theme.VideoStarWhite
import com.videostar.app.data.model.Video
import com.videostar.app.data.model.VideoStatus
import com.videostar.app.ui.viewmodel.AdminViewModel

@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel,
    onBack: () -> Unit,
    onUploadNewClick: () -> Unit,
    onEditVideoClick: (String) -> Unit,
    onPreviewVideoClick: (String) -> Unit,
    onSignedOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<Video?>(null) }

    LaunchedEffect(Unit) {
        viewModel.verifyCurrentSession()
    }

    pendingDelete?.let { video ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = VideoStarSurface,
            title = { Text("Delete Video?", color = VideoStarWhite) },
            text = {
                Text(
                    text = "Permanently remove \"${video.title}\" and its MP4 streams from Cloud Firestore and Cloud Storage?",
                    color = VideoStarTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteVideo(video)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = VideoStarRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel", color = VideoStarWhite)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VideoStarBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = VideoStarWhite
                    )
                }
                Text(
                    text = "Owner Studio",
                    style = MaterialTheme.typography.titleLarge,
                    color = VideoStarWhite
                )
            }
            IconButton(
                onClick = {
                    viewModel.signOutAdmin()
                    onSignedOut()
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Logout,
                    contentDescription = "Sign out admin",
                    tint = VideoStarTextSecondary
                )
            }
        }
        HorizontalDivider(color = VideoStarBorder)

        if (!state.isOwnerVerified) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Owner Admin verification required. Sign in through the Owner Admin Portal.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = VideoStarTextSecondary
                )
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "stats") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox("Published", state.stats.publishedVideos.toString(), Modifier.weight(1f))
                    StatBox("Drafts", state.stats.draftVideos.toString(), Modifier.weight(1f))
                    StatBox("Views", state.stats.totalViews.toString(), Modifier.weight(1f))
                }
            }

            item(key = "upload_cta") {
                Button(
                    onClick = onUploadNewClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VideoStarRed, contentColor = VideoStarWhite)
                ) {
                    Icon(Icons.Outlined.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload New Video (720p / 1080p MP4)")
                }
            }

            state.feedbackMessage?.let { message ->
                item(key = "feedback") {
                    Text(text = message, style = MaterialTheme.typography.bodyMedium, color = VideoStarSuccess)
                }
            }

            state.errorMessage?.let { error ->
                item(key = "error") {
                    Text(text = error, style = MaterialTheme.typography.bodyMedium, color = VideoStarRed)
                }
            }

            item(key = "catalog_header") {
                Text(
                    text = "Channel Catalog (${state.videos.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = VideoStarWhite
                )
            }

            items(state.videos, key = { it.id }) { video ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(VideoStarSurface)
                        .border(1.dp, VideoStarBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = video.thumbnailUrl,
                            contentDescription = video.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(116.dp)
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(VideoStarBlack)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = VideoStarWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${video.status.firestoreValue} · ${video.category} · ${video.formattedViews()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (video.status == VideoStatus.PUBLISHED) VideoStarSuccess else VideoStarTextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { onPreviewVideoClick(video.id) }) {
                            Text("Watch", color = VideoStarWhite)
                        }
                        IconButton(onClick = { viewModel.togglePublishStatus(video) }) {
                            Icon(
                                imageVector = if (video.status == VideoStatus.PUBLISHED) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = "Toggle publish status",
                                tint = VideoStarWhite
                            )
                        }
                        IconButton(onClick = { onEditVideoClick(video.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit video",
                                tint = VideoStarWhite
                            )
                        }
                        IconButton(onClick = { pendingDelete = video }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete video",
                                tint = VideoStarRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(VideoStarSurface)
            .border(1.dp, VideoStarBorder, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = VideoStarTextSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = VideoStarWhite)
    }
}
