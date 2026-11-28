package com.videostar.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.videostar.app.core.theme.VideoStarBlack
import com.videostar.app.core.theme.VideoStarBorder
import com.videostar.app.core.theme.VideoStarRed
import com.videostar.app.core.theme.VideoStarSurface
import com.videostar.app.core.theme.VideoStarTextSecondary
import com.videostar.app.core.theme.VideoStarWhite
import com.videostar.app.data.model.VideoCategories
import com.videostar.app.data.model.VideoStatus
import com.videostar.app.ui.components.CategoryFilterRow
import com.videostar.app.ui.viewmodel.AdminViewModel

@Composable
fun UploadVideoScreen(
    editVideoId: String?,
    viewModel: AdminViewModel,
    onBack: () -> Unit,
    onUploadComplete: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Featured") }
    var tagsRaw by remember { mutableStateOf("") }
    var durationSecText by remember { mutableStateOf("180") }
    var publishImmediately by remember { mutableStateOf(true) }

    var thumbnailUri by remember { mutableStateOf<Uri?>(null) }
    var video720pUri by remember { mutableStateOf<Uri?>(null) }
    var video1080pUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(editVideoId) {
        if (!editVideoId.isNullOrBlank()) {
            viewModel.loadVideoForEdit(editVideoId)
        }
    }

    LaunchedEffect(state.editingVideo) {
        val editing = state.editingVideo
        if (editVideoId != null && editing != null && editing.id == editVideoId) {
            title = editing.title
            description = editing.description
            category = editing.category
            tagsRaw = editing.tags.joinToString(", ")
            durationSecText = editing.durationSec.toString()
            publishImmediately = editing.status == VideoStatus.PUBLISHED
        }
    }

    val pickThumbnail = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        thumbnailUri = uri
    }
    val pickVideo720p = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        video720pUri = uri
    }
    val pickVideo1080p = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        video1080pUri = uri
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = VideoStarWhite
                )
            }
            Text(
                text = if (editVideoId == null) "Upload Video" else "Edit Video",
                style = MaterialTheme.typography.titleLarge,
                color = VideoStarWhite
            )
        }
        HorizontalDivider(color = VideoStarBorder)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(140) },
                label = { Text("Video Title (max 140 chars)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = uploadFieldColors()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(5000) },
                label = { Text("Video Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6,
                colors = uploadFieldColors()
            )

            Text(text = "Category", style = MaterialTheme.typography.labelLarge, color = VideoStarWhite)
            CategoryFilterRow(
                categories = VideoCategories.uploadChoices,
                selectedCategory = category,
                onSelect = { category = it }
            )

            OutlinedTextField(
                value = tagsRaw,
                onValueChange = { tagsRaw = it },
                label = { Text("Search Tags (comma separated)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = uploadFieldColors()
            )

            OutlinedTextField(
                value = durationSecText,
                onValueChange = { durationSecText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Duration (seconds)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = uploadFieldColors()
            )

            // File Pickers for Thumbnail, 720p HD MP4, and 1080p Full HD MP4
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(VideoStarSurface)
                    .border(1.dp, VideoStarBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Media Assets (Firebase Cloud Storage)",
                    style = MaterialTheme.typography.titleMedium,
                    color = VideoStarWhite
                )

                OutlinedButton(
                    onClick = { pickThumbnail.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, tint = VideoStarWhite)
                    Text(
                        text = if (thumbnailUri != null) " Thumbnail Selected" else " Select 16:9 Thumbnail Image",
                        color = VideoStarWhite
                    )
                }

                OutlinedButton(
                    onClick = { pickVideo720p.launch("video/mp4") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.VideoFile, contentDescription = null, tint = VideoStarWhite)
                    Text(
                        text = if (video720pUri != null) " 720p HD MP4 Selected" else " Select 720p HD MP4 File",
                        color = VideoStarWhite
                    )
                }

                OutlinedButton(
                    onClick = { pickVideo1080p.launch("video/mp4") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.VideoFile, contentDescription = null, tint = VideoStarRed)
                    Text(
                        text = if (video1080pUri != null) " 1080p Full HD MP4 Selected" else " Select 1080p Full HD MP4 File",
                        color = VideoStarWhite
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(VideoStarSurface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Publish Immediately", style = MaterialTheme.typography.titleMedium, color = VideoStarWhite)
                    Text(
                        text = if (publishImmediately) "Visible to all VideoStar viewers" else "Saved privately as Owner Draft",
                        style = MaterialTheme.typography.labelSmall,
                        color = VideoStarTextSecondary
                    )
                }
                Switch(
                    checked = publishImmediately,
                    onCheckedChange = { publishImmediately = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = VideoStarWhite, checkedTrackColor = VideoStarRed)
                )
            }

            if (state.uploadProgress.isUploading) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = state.uploadProgress.stageLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = VideoStarWhite
                    )
                    LinearProgressIndicator(
                        progress = { state.uploadProgress.progressFraction },
                        modifier = Modifier.fillMaxWidth(),
                        color = VideoStarRed,
                        trackColor = VideoStarBorder
                    )
                }
            }

            state.errorMessage?.let { err ->
                Text(text = err, style = MaterialTheme.typography.bodyMedium, color = VideoStarRed)
            }

            Button(
                onClick = {
                    val durationSec = durationSecText.toLongOrNull()?.coerceAtLeast(1L) ?: 60L
                    viewModel.uploadOrUpdateVideo(
                        existingVideoId = editVideoId,
                        title = title,
                        description = description,
                        category = category,
                        tagsRaw = tagsRaw,
                        durationSec = durationSec,
                        publishImmediately = publishImmediately,
                        thumbnailUri = thumbnailUri,
                        video720pUri = video720pUri,
                        video1080pUri = video1080pUri,
                        onCompleted = onUploadComplete
                    )
                },
                enabled = !state.uploadProgress.isUploading && title.trim().length >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VideoStarRed, contentColor = VideoStarWhite)
            ) {
                Text(if (editVideoId == null) "Upload & Save Video" else "Save Changes")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun uploadFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = VideoStarSurface,
    unfocusedContainerColor = VideoStarSurface,
    focusedBorderColor = VideoStarRed,
    unfocusedBorderColor = VideoStarBorder,
    focusedTextColor = VideoStarWhite,
    unfocusedTextColor = VideoStarWhite,
    focusedLabelColor = VideoStarRed,
    unfocusedLabelColor = VideoStarTextSecondary
)
