package com.videostar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.videostar.app.ads.VideoStarAdMobBanner
import com.videostar.app.core.theme.VideoStarBlack
import com.videostar.app.core.theme.VideoStarBorder
import com.videostar.app.core.theme.VideoStarRed
import com.videostar.app.core.theme.VideoStarTextSecondary
import com.videostar.app.core.theme.VideoStarWhite
import com.videostar.app.data.model.VideoCategories
import com.videostar.app.ui.components.CategoryFilterRow
import com.videostar.app.ui.components.FirebaseSetupNoticeCard
import com.videostar.app.ui.components.VideoFeedCard
import com.videostar.app.ui.components.VideoStarWordmark
import com.videostar.app.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    firebaseConfigured: Boolean,
    onSearchClick: () -> Unit,
    onVideoClick: (String) -> Unit,
    onProfileClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VideoStarBlack)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            VideoStarWordmark()
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSearchClick) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search videos",
                        tint = VideoStarWhite
                    )
                }
                IconButton(onClick = onProfileClick) {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = "User profile",
                        tint = VideoStarWhite
                    )
                }
            }
        }

        HorizontalDivider(color = VideoStarBorder, thickness = 1.dp)

        CategoryFilterRow(
            categories = VideoCategories.all,
            selectedCategory = state.selectedCategory,
            onSelect = viewModel::selectCategory
        )

        if (!firebaseConfigured) {
            FirebaseSetupNoticeCard()
        }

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

            state.videos.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No published videos yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = VideoStarWhite
                        )
                        Text(
                            text = "Published 720p and 1080p videos uploaded by the VideoStar owner will appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VideoStarTextSecondary
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(state.videos, key = { it.id }) { video ->
                        VideoFeedCard(
                            video = video,
                            onClick = { onVideoClick(video.id) }
                        )
                    }
                    item(key = "home_admob_banner") {
                        VideoStarAdMobBanner(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
