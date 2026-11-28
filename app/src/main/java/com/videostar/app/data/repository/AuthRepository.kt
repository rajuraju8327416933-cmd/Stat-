package com.videostar.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.videostar.app.data.firebase.FirebaseServiceProvider
import com.videostar.app.data.model.UserProfile
import com.videostar.app.data.model.UserRole
import com.videostar.app.data.model.VideoQuality
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

/**
 * Manages Firebase Authentication and server-verified Owner Admin resolution.
 *
 * Security Principle:
 * Admin authorization is NEVER decided by hardcoded credentials or client-side flags alone.
 * [resolveOwnerAdminStatus] forces a fresh Firebase ID token check (`ownerAdmin == true` custom claim)
 * and falls back to verifying the read-only `/config/admin` document enforced by Firestore rules.
 * All privileged writes are independently re-validated on Firebase Firestore and Storage rules.
 */
class AuthRepository(private val firebase: FirebaseServiceProvider) {

    val isFirebaseConnected: Boolean
        get() = firebase.isConfigured

    fun observeCurrentUser(): Flow<UserProfile> {
        val auth = firebase.auth ?: return flowOf(UserProfile(role = UserRole.GUEST))

        return callbackFlow {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                val user = firebaseAuth.currentUser
                if (user == null) {
                    trySend(UserProfile(role = UserRole.GUEST))
                } else {
                    user.getIdToken(false).addOnSuccessListener { tokenResult ->
                        val hasOwnerClaim = tokenResult.claims["ownerAdmin"] == true
                        trySend(
                            UserProfile(
                                uid = user.uid,
                                displayName = user.displayName.orEmpty().ifBlank {
                                    user.email?.substringBefore("@") ?: "Viewer"
                                },
                                email = user.email.orEmpty(),
                                avatarUrl = user.photoUrl?.toString().orEmpty(),
                                role = if (hasOwnerClaim) UserRole.OWNER_ADMIN else UserRole.VIEWER
                            )
                        )
                    }.addOnFailureListener {
                        trySend(
                            UserProfile(
                                uid = user.uid,
                                displayName = user.displayName.orEmpty().ifBlank { "Viewer" },
                                email = user.email.orEmpty(),
                                role = UserRole.VIEWER
                            )
                        )
                    }
                }
            }
            auth.addAuthStateListener(listener)
            awaitClose { auth.removeAuthStateListener(listener) }
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> {
        val auth = firebase.auth
            ?: return Result.failure(IllegalStateException("Firebase is not configured. Add app/google-services.json first."))

        return runCatching {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: error("Authentication succeeded without a user session.")
            val isOwner = verifyOwnerAdminOnBackend()
            UserProfile(
                uid = user.uid,
                displayName = user.displayName.orEmpty().ifBlank { email.substringBefore("@") },
                email = user.email.orEmpty(),
                role = if (isOwner) UserRole.OWNER_ADMIN else UserRole.VIEWER
            )
        }
    }

    suspend fun registerViewer(displayName: String, email: String, password: String): Result<UserProfile> {
        val auth = firebase.auth
            ?: return Result.failure(IllegalStateException("Firebase is not configured. Add app/google-services.json first."))
        val db = firebase.firestore
            ?: return Result.failure(IllegalStateException("Cloud Firestore is not configured."))

        return runCatching {
            val cleanName = displayName.trim().take(80)
            val cleanEmail = email.trim()
            val result = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = result.user ?: error("Account creation failed.")

            user.updateProfile(
                UserProfileChangeRequest.Builder()
                    .setDisplayName(cleanName)
                    .build()
            ).await()

            db.collection("users").document(user.uid).set(
                mapOf(
                    "uid" to user.uid,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "preferredQuality" to "1080p",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            UserProfile(
                uid = user.uid,
                displayName = cleanName,
                email = cleanEmail,
                preferredQuality = VideoQuality.FULL_HD_1080P,
                role = UserRole.VIEWER
            )
        }
    }

    /**
     * Authenticates an Owner Admin session and verifies backend privileges before granting
     * access to the Admin Dashboard. Non-owner accounts are immediately signed out of admin flow.
     */
    suspend fun signInOwnerAdmin(email: String, password: String): Result<UserProfile> {
        val auth = firebase.auth
            ?: return Result.failure(
                IllegalStateException("Firebase is not configured. Add app/google-services.json and deploy firestore.rules before Owner Login.")
            )

        return runCatching {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: error("Sign-in failed.")

            // Force refresh token so newly provisioned custom claims take effect immediately
            val tokenResult = user.getIdToken(true).await()
            val hasCustomClaim = tokenResult.claims["ownerAdmin"] == true
            val isOwnerDocMatch = checkOwnerAdminDocument(user.uid)

            if (!hasCustomClaim && !isOwnerDocMatch) {
                throw SecurityException(
                    "Access denied by backend policy. This account does not have authorized Owner Admin privileges."
                )
            }

            UserProfile(
                uid = user.uid,
                displayName = user.displayName.orEmpty().ifBlank { "VideoStar Owner" },
                email = user.email.orEmpty(),
                role = UserRole.OWNER_ADMIN
            )
        }
    }

    suspend fun verifyOwnerAdminOnBackend(): Boolean {
        val user = firebase.auth?.currentUser ?: return false
        return try {
            val token = user.getIdToken(true).await()
            if (token.claims["ownerAdmin"] == true) return true
            checkOwnerAdminDocument(user.uid)
        } catch (_: Throwable) {
            false
        }
    }

    private suspend fun checkOwnerAdminDocument(uid: String): Boolean {
        val db = firebase.firestore ?: return false
        return try {
            val snapshot = db.collection("config").document("admin").get().await()
            snapshot.exists() && snapshot.getString("ownerUid") == uid
        } catch (_: Throwable) {
            // Firestore rules deny get() on /config/admin for any non-owner user
            false
        }
    }

    fun signOut() {
        firebase.auth?.signOut()
    }
}
