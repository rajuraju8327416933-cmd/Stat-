package com.videostar.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videostar.app.data.model.UserProfile
import com.videostar.app.data.model.VideoQuality
import com.videostar.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserProfile = UserProfile(),
    val preferredQuality: VideoQuality = VideoQuality.FULL_HD_1080P,
    val isBusy: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.observeCurrentUser().collect { profile ->
                _uiState.update { it.copy(user = profile) }
            }
        }
    }

    fun signIn(email: String, password: String) {
        _uiState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
        viewModelScope.launch {
            authRepository.signInWithEmail(email, password)
                .onSuccess { profile ->
                    _uiState.update { it.copy(user = profile, isBusy = false, message = "Signed in as ${profile.displayName}.") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isBusy = false, errorMessage = err.localizedMessage ?: "Sign-in failed.") }
                }
        }
    }

    fun register(displayName: String, email: String, password: String) {
        _uiState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
        viewModelScope.launch {
            authRepository.registerViewer(displayName, email, password)
                .onSuccess { profile ->
                    _uiState.update { it.copy(user = profile, isBusy = false, message = "Account created.") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isBusy = false, errorMessage = err.localizedMessage ?: "Registration failed.") }
                }
        }
    }

    fun setPreferredQuality(quality: VideoQuality) {
        _uiState.update { it.copy(preferredQuality = quality) }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.update { it.copy(message = "Signed out.", errorMessage = null) }
    }
}
