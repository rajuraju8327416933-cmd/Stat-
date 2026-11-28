package com.videostar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.videostar.app.core.theme.VideoStarBlack
import com.videostar.app.core.theme.VideoStarBorder
import com.videostar.app.core.theme.VideoStarRed
import com.videostar.app.core.theme.VideoStarSurface
import com.videostar.app.core.theme.VideoStarSurfaceElevated
import com.videostar.app.core.theme.VideoStarTextSecondary
import com.videostar.app.core.theme.VideoStarWhite
import com.videostar.app.data.model.UserRole
import com.videostar.app.data.model.VideoQuality
import com.videostar.app.ui.components.FirebaseSetupNoticeCard
import com.videostar.app.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    firebaseConfigured: Boolean,
    onOpenHistory: () -> Unit,
    onOpenAdminPortal: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isRegisterMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VideoStarBlack)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Profile",
            style = MaterialTheme.typography.headlineMedium,
            color = VideoStarWhite,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
        HorizontalDivider(color = VideoStarBorder)

        if (!firebaseConfigured) {
            FirebaseSetupNoticeCard()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.user.role == UserRole.GUEST) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(VideoStarSurface)
                        .border(1.dp, VideoStarBorder, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isRegisterMode) "Create Viewer Account" else "Sign in to VideoStar",
                        style = MaterialTheme.typography.titleLarge,
                        color = VideoStarWhite
                    )
                    Text(
                        text = "Save watch history, like videos, and join discussions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VideoStarTextSecondary
                    )

                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Display Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = profileTextFieldColors()
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = profileTextFieldColors()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = profileTextFieldColors()
                    )

                    state.errorMessage?.let { err ->
                        Text(text = err, style = MaterialTheme.typography.bodyMedium, color = VideoStarRed)
                    }
                    state.message?.let { msg ->
                        Text(text = msg, style = MaterialTheme.typography.bodyMedium, color = VideoStarWhite)
                    }

                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                viewModel.register(displayName, email, password)
                            } else {
                                viewModel.signIn(email, password)
                            }
                        },
                        enabled = !state.isBusy,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = VideoStarRed, contentColor = VideoStarWhite)
                    ) {
                        Text(if (isRegisterMode) "Create Account" else "Sign In")
                    }

                    OutlinedButton(
                        onClick = { isRegisterMode = !isRegisterMode },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isRegisterMode) "Already have an account? Sign In" else "New viewer? Create Account",
                            color = VideoStarWhite
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(VideoStarSurface)
                        .border(1.dp, VideoStarBorder, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(VideoStarRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.user.displayName.take(1).uppercase().ifBlank { "V" },
                            style = MaterialTheme.typography.titleLarge,
                            color = VideoStarWhite
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.user.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = VideoStarWhite
                        )
                        Text(
                            text = state.user.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VideoStarTextSecondary
                        )
                        Text(
                            text = if (state.user.role == UserRole.OWNER_ADMIN) "Authorized Owner Admin" else "Standard Viewer",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.user.role == UserRole.OWNER_ADMIN) VideoStarRed else VideoStarTextSecondary
                        )
                    }
                }

                OutlinedButton(
                    onClick = viewModel::signOut,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign Out", color = VideoStarWhite)
                }
            }

            // Playback Quality Preference
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(VideoStarSurface)
                    .border(1.dp, VideoStarBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Default Playback Resolution",
                    style = MaterialTheme.typography.titleMedium,
                    color = VideoStarWhite
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(VideoQuality.HD_720P, VideoQuality.FULL_HD_1080P).forEach { quality ->
                        val active = state.preferredQuality == quality
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) VideoStarRed else VideoStarSurfaceElevated)
                                .clickable { viewModel.setPreferredQuality(quality) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = quality.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = VideoStarWhite
                            )
                        }
                    }
                }
            }

            // Quick Links
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(VideoStarSurface)
                    .clickable(onClick = onOpenHistory)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.History, contentDescription = null, tint = VideoStarWhite)
                Text("Watch History", style = MaterialTheme.typography.titleMedium, color = VideoStarWhite)
            }

            // Owner Admin Portal Entry (Backend-enforced)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(VideoStarSurface)
                    .border(1.dp, VideoStarBorder, RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenAdminPortal)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = VideoStarRed)
                Column {
                    Text(
                        text = if (state.user.role == UserRole.OWNER_ADMIN) "Open Owner Admin Dashboard" else "Owner Admin Portal",
                        style = MaterialTheme.typography.titleMedium,
                        color = VideoStarWhite
                    )
                    Text(
                        text = "Authorized channel owner only · Enforced by Firebase rules",
                        style = MaterialTheme.typography.labelSmall,
                        color = VideoStarTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun profileTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = VideoStarBlack,
    unfocusedContainerColor = VideoStarBlack,
    focusedBorderColor = VideoStarRed,
    unfocusedBorderColor = VideoStarBorder,
    focusedTextColor = VideoStarWhite,
    unfocusedTextColor = VideoStarWhite,
    focusedLabelColor = VideoStarRed,
    unfocusedLabelColor = VideoStarTextSecondary
)
