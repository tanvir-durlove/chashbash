package com.tanvir.chashbash.feature.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.AdFrequencyStore
import com.tanvir.chashbash.domain.ads.AdConfig
import com.tanvir.chashbash.domain.ads.AdFrequencyCap
import com.tanvir.chashbash.domain.ads.AdPlacement
import com.tanvir.chashbash.domain.ads.AdPlacementPolicy
import java.util.concurrent.atomic.AtomicBoolean

/**
 * AdMob (GMA Next-Gen SDK) wiring. Test IDs only for now — see AdConfig.
 *
 * Placements (Tanvir, 2026-12-16): interstitial before video download,
 * once at lesson end, after a planning result; banner at the bottom of
 * Home. Never on triage/disease, urgent warnings, login, location
 * permission, beside planning figures, or every lesson step — enforced
 * by AdPlacementPolicy + AdFrequencyCap before anything is shown.
 *
 * An ad must never block the user's action: if the placement is refused,
 * capped, not loaded yet, or fails, [onFinished] runs immediately and
 * the action (download, lesson completion, …) proceeds.
 */
object AdsManager {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var initialized = false
    private var loading = false
    private var readyAd: InterstitialAd? = null

    /** SDK init must run on a background thread (Next-Gen requirement). */
    fun initialize(context: Context) {
        if (initialized || !AdConfig.isConfigured) return
        initialized = true
        val appContext = context.applicationContext
        Thread {
            runCatching {
                MobileAds.initialize(
                    appContext,
                    InitializationConfig.Builder(AdConfig.appId).build(),
                ) {
                    preloadInterstitial()
                }
            }
        }.start()
    }

    /** Keep one interstitial loaded so a placement can show without delay. */
    fun preloadInterstitial() {
        if (!AdConfig.isConfigured || loading || readyAd != null) return
        loading = true
        runCatching {
            InterstitialAd.load(
                AdRequest.Builder(AdConfig.interstitialUnitId).build(),
                object : AdLoadCallback<InterstitialAd> {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        // Callbacks arrive on a background thread.
                        mainHandler.post {
                            loading = false
                            readyAd = ad
                        }
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        mainHandler.post { loading = false }
                    }
                },
            )
        }.onFailure { loading = false }
    }

    /**
     * Show an interstitial for [placement] if policy + frequency cap
     * allow and an ad is ready; otherwise finish immediately.
     * [onFinished] is called exactly once, on the main thread.
     */
    fun showInterstitial(
        activity: Activity?,
        placement: AdPlacement,
        lessonId: String? = null,
        onFinished: () -> Unit = {},
    ) {
        val finished = AtomicBoolean(false)
        fun finish() {
            if (finished.compareAndSet(false, true)) {
                mainHandler.post { onFinished() }
            }
        }
        if (activity == null || !AdConfig.isConfigured ||
            !AdPlacementPolicy.isInterstitial(placement)
        ) {
            finish()
            return
        }
        val store = AdFrequencyStore(activity)
        val now = System.currentTimeMillis()
        val today = AdFrequencyStore.todayKey()
        if (!AdFrequencyCap.canShowInterstitial(
                placement = placement,
                state = store.state(),
                nowEpochMs = now,
                todayKey = today,
                lessonId = lessonId,
            )
        ) {
            preloadInterstitial()
            finish()
            return
        }
        val ad = readyAd
        if (ad == null) {
            // Not loaded yet: never make the user wait for an ad.
            preloadInterstitial()
            finish()
            return
        }
        readyAd = null
        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                preloadInterstitial()
                finish()
            }

            override fun onAdFailedToShowFullScreenContent(
                fullScreenContentError: FullScreenContentError,
            ) {
                preloadInterstitial()
                finish()
            }
        }
        // Record at show time so the cap holds even if a callback is lost.
        store.save(
            AdFrequencyCap.recordShown(
                placement = placement,
                state = store.state(),
                nowEpochMs = now,
                todayKey = today,
                lessonId = lessonId,
            ),
        )
        runCatching { ad.show(activity) }.onFailure {
            preloadInterstitial()
            finish()
        }
    }
}

/** Find the hosting Activity from a Compose context, if any. */
fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

/**
 * Home-bottom anchored adaptive banner. The only banner placement;
 * labelled as an ad and destroyed with the composition.
 */
@Composable
fun HomeBannerAd(modifier: Modifier = Modifier) {
    if (!AdConfig.isConfigured) return
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() } ?: return
    val widthDp = LocalConfiguration.current.screenWidthDp - 48
    val adView = remember(activity) { AdView(activity) }
    LaunchedEffect(adView, widthDp) {
        AdsManager.preloadInterstitial()
        val adSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(activity, widthDp)
        val request = BannerAdRequest.Builder(AdConfig.bannerUnitId, adSize).build()
        runCatching {
            adView.loadAd(
                request,
                object : AdLoadCallback<BannerAd> {
                    override fun onAdLoaded(ad: BannerAd) = Unit
                    override fun onAdFailedToLoad(loadAdError: LoadAdError) = Unit
                },
            )
        }
    }
    DisposableEffect(adView) {
        onDispose { runCatching { adView.destroy() } }
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.ad_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AndroidView(factory = { adView }, modifier = Modifier.fillMaxWidth())
    }
}

/**
 * Planning-result interstitial: fires once when a fresh result appears
 * ([resultKey] changes to a non-null value), subject to policy + cap.
 * Dismissing it returns to the result figures; no ad ever sits beside
 * the numbers themselves.
 */
@Composable
fun PlanningResultInterstitial(resultKey: Any?) {
    val context = LocalContext.current
    LaunchedEffect(resultKey) {
        if (resultKey != null) {
            AdsManager.showInterstitial(
                activity = context.findActivity(),
                placement = AdPlacement.PLANNING_RESULT,
            )
        }
    }
}
