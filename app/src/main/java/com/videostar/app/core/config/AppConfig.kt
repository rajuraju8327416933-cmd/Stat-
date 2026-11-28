package com.videostar.app.core.config

import android.content.Context
import com.google.firebase.FirebaseApp
import com.videostar.app.BuildConfig

/**
 * Explicit runtime configuration & connection diagnostics for VideoStar.
 *
 * IMPORTANT: Never pretends Firebase or AdMob production credentials are connected
 * when `app/google-services.json` is absent or AdMob is running in test mode.
 */
object AppConfig {
    const val PACKAGE_NAME = "com.videostar.app"
    const val BRAND_NAME = "VideoStar"

    val useFirebaseEmulator: Boolean = BuildConfig.USE_FIREBASE_EMULATOR
    val emulatorHost: String = BuildConfig.EMULATOR_HOST

    // Official Google AdMob Test Ad Unit IDs (safe for development builds)
    val adMobBannerUnitId: String = BuildConfig.ADMOB_BANNER_UNIT_ID
    val adMobInterstitialUnitId: String = BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID
    val isAdMobTestMode: Boolean = BuildConfig.ADMOB_USING_TEST_IDS

    const val MAX_VIDEO_UPLOAD_BYTES: Long = 500L * 1024L * 1024L // 500 MB
    const val MAX_THUMBNAIL_UPLOAD_BYTES: Long = 10L * 1024L * 1024L // 10 MB

    fun isFirebaseConfigured(context: Context): Boolean {
        return try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }
}
