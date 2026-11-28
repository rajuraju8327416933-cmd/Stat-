package com.videostar.app.ads

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.videostar.app.core.config.AppConfig
import com.videostar.app.core.theme.VideoStarBorder
import com.videostar.app.core.theme.VideoStarSurface
import com.videostar.app.core.theme.VideoStarTextMuted

/**
 * Google AdMob integration configured with official Google Test Ad Unit IDs initially.
 *
 * Replace `ADMOB_BANNER_UNIT_ID`, `ADMOB_INTERSTITIAL_UNIT_ID`, and the Manifest App ID
 * with production AdMob IDs only before Google Play Store release.
 */
object AdMobManager {

    private var cachedInterstitial: InterstitialAd? = null

    fun preloadInterstitial(context: Context) {
        val request = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            AppConfig.adMobInterstitialUnitId,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    cachedInterstitial = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    cachedInterstitial = null
                }
            }
        )
    }

    fun showInterstitialIfReady(activity: Activity, onDismissed: () -> Unit = {}) {
        val ad = cachedInterstitial
        if (ad != null) {
            ad.show(activity)
            cachedInterstitial = null
            preloadInterstitial(activity.applicationContext)
        }
        onDismissed()
    }
}

@Composable
fun VideoStarAdMobBanner(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(VideoStarSurface, RoundedCornerShape(8.dp))
            .border(1.dp, VideoStarBorder, RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (AppConfig.isAdMobTestMode) {
            Text(
                text = "Google AdMob Test Ad · Development Mode",
                style = MaterialTheme.typography.labelSmall,
                color = VideoStarTextMuted
            )
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = AppConfig.adMobBannerUnitId
                    loadAd(AdRequest.Builder().build())
                }
            }
        )
    }
}
