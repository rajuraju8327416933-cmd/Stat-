package com.videostar.app.data.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.videostar.app.core.config.AppConfig

/**
 * Safely manages Firebase Auth, Firestore, and Cloud Storage instances.
 *
 * If `app/google-services.json` has not been configured yet, [isConfigured] remains false
 * instead of crashing at startup or fabricating fake cloud connectivity.
 */
class FirebaseServiceProvider(private val context: Context) {

    var isConfigured: Boolean = false
        private set

    var auth: FirebaseAuth? = null
        private set

    var firestore: FirebaseFirestore? = null
        private set

    var storage: FirebaseStorage? = null
        private set

    fun initializeIfConfigured() {
        val app = FirebaseApp.getApps(context).firstOrNull() ?: FirebaseApp.initializeApp(context)
        if (app == null) {
            isConfigured = false
            return
        }

        val firebaseAuth = FirebaseAuth.getInstance(app)
        val firebaseFirestore = FirebaseFirestore.getInstance(app)
        val firebaseStorage = FirebaseStorage.getInstance(app)

        if (AppConfig.useFirebaseEmulator) {
            val host = AppConfig.emulatorHost
            firebaseAuth.useEmulator(host, 9099)
            firebaseFirestore.useEmulator(host, 8080)
            firebaseStorage.useEmulator(host, 9199)
        }

        auth = firebaseAuth
        firestore = firebaseFirestore
        storage = firebaseStorage
        isConfigured = true
    }
}
