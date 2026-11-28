package com.videostar.app.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.videostar.app.core.theme.VideoStarBlack
import com.videostar.app.core.theme.VideoStarBorder
import com.videostar.app.core.theme.VideoStarRed
import com.videostar.app.core.theme.VideoStarSurface
import com.videostar.app.core.theme.VideoStarTextSecondary
import com.videostar.app.core.theme.VideoStarWhite
import com.videostar.app.ui.components.FirebaseSetupNoticeCard
import com.videostar.app.ui.viewmodel.AdminViewModel

@Composable
fun AdminLoginScreen(
    viewModel: AdminViewModel,
    firebaseConfigured: Boolean,
    onBack: () -> Unit,
    onAdminAuthenticated: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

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
                text = "Owner Admin Login",
                style = MaterialTheme.typography.titleLarge,
                color = VideoStarWhite
            )
        }
        HorizontalDivider(color = VideoStarBorder)

        if (!firebaseConfigured) {
            FirebaseSetupNoticeCard()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(VideoStarSurface)
                    .border(1.dp, VideoStarBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = VideoStarRed)
                Text(
                    text = "Only the single authorized VideoStar Owner account can upload, edit, publish, or delete videos. Access is verified using Firebase Custom Claims and enforced by Cloud Firestore & Storage security rules.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VideoStarTextSecondary
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Owner Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = VideoStarSurface,
                    unfocusedContainerColor = VideoStarSurface,
                    focusedBorderColor = VideoStarRed,
                    unfocusedBorderColor = VideoStarBorder,
                    focusedTextColor = VideoStarWhite,
                    unfocusedTextColor = VideoStarWhite
                )
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Owner Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = VideoStarSurface,
                    unfocusedContainerColor = VideoStarSurface,
                    focusedBorderColor = VideoStarRed,
                    unfocusedBorderColor = VideoStarBorder,
                    focusedTextColor = VideoStarWhite,
                    unfocusedTextColor = VideoStarWhite
                )
            )

            state.errorMessage?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VideoStarRed
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    viewModel.signInAsOwner(email, password, onSuccess = onAdminAuthenticated)
                },
                enabled = !state.isAuthenticating && email.isNotBlank() && password.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VideoStarRed, contentColor = VideoStarWhite)
            ) {
                if (state.isAuthenticating) {
                    CircularProgressIndicator(color = VideoStarWhite, strokeWidth = 2.dp)
                } else {
                    Text("Verify Owner & Sign In")
                }
            }
        }
    }
}
