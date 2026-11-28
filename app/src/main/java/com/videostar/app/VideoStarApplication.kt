package com.videostar.app

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.videostar.app.core.config.AppConfig
import com.videostar.app.data.firebase.FirebaseServiceProvider
import com.videostar.app.data.repository.AuthRepository
import com.videostar.app.data.repository.VideoRepository

class VideoStarApplication : Application() {

    lateinit var firebaseProvider: FirebaseServiceProvider
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var videoRepository: VideoRepository
        private set

    override fun onCreate() {
        super.onCreate()

        firebaseProvider = FirebaseServiceProvider(applicationContext)
        firebaseProvider.initializeIfConfigured()

        authRepository = AuthRepository(firebaseProvider)
        videoRepository = VideoRepository(firebaseProvider)

        // Initialize Google AdMob SDK with test device configuration during development
        if (AppConfig.isAdMobTestMode) {
            val requestConfig = RequestConfiguration.Builder()
                .setTestDeviceIds(listOf(com.google.android.gms.ads.AdRequest.DEVICE_ID_EMULATOR))
                .build()
            MobileAds.setRequestConfiguration(requestConfig)
        }
        MobileAds.initialize(this)
    }
}
