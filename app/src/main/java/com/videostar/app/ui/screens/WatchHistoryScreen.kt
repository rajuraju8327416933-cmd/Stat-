package com.videostar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.videostar.app.core.theme.VideoStarBlack
import com.videostar.app.core.theme.VideoStarBorder
import com.videostar.app.core.theme.VideoStarRed
import com.videostar.app.core.theme.VideoStarSurface
import com.videostar.app.core.theme.VideoStarTextMuted
import com.videostar.app.core.theme.VideoStarTextSecondary
import com.videostar.app.core.theme.VideoStarWhite
import com.videostar.app.data.model.UserProfile
import com.videostar.app.data.model.UserRole
import com.videostar.app.ui.viewmodel.HistoryViewModel

@Composable
fun WatchHistoryScreen(
    viewModel: HistoryViewModel,
    currentUser: UserProfile,
    onVideoClick: (String) -> Unit,
    onSignInClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VideoStarBlack)
    ) {
        Text(
            text = "Watch History",
            style = MaterialTheme.typography.headlineMedium,
            color = VideoStarWhite,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
        HorizontalDivider(color = VideoStarBorder)

        if (currentUser.role == UserRole.GUEST) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Sign in to sync your watch history",
                        style = MaterialTheme.typography.titleMedium,
                        color = VideoStarWhite
                    )
                    Text(
                        text = "Your playback progress is stored privately under your account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VideoStarTextSecondary
                    )
                    Button(
                        onClick = onSignInClick,
                        colors = ButtonDefaults.buttonColors(containerColor = VideoStarRed, contentColor = VideoStarWhite)
                    ) {
                        Text("Go to Profile")
                    }
                }
            }
        } else if (state.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Videos you watch will appear here.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = VideoStarTextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(state.items, key = { it.videoId }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onVideoClick(item.videoId) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(VideoStarSurface)
                        ) {
                            AsyncImage(
                                model = item.thumbnailUrl,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            LinearProgressIndicator(
                                progress = { item.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .align(Alignment.BottomCenter),
                                color = VideoStarRed,
                                trackColor = VideoStarBorder
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = VideoStarWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${item.creatorName} · ${item.category}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = VideoStarTextSecondary,
                                maxLines = 1
                            )
                        }

                        IconButton(onClick = { viewModel.removeItem(item.videoId) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove from history",
                                tint = VideoStarTextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
