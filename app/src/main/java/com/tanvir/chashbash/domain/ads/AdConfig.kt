package com.tanvir.chashbash.domain.ads

/**
 * AdMob IDs — the single place to swap when the real account exists.
 *
 * Tanvir's decision (2026-12-16): the real AdMob account comes later,
 * under a different email. Until then the app uses Google's official
 * test app/ad-unit IDs, which always serve test ads and can never earn
 * revenue or cause invalid traffic.
 *
 * To go live later: create the AdMob app + banner/interstitial units,
 * fill in the REAL_* constants below, and flip [USE_TEST_ADS] to false.
 * Nothing else in the codebase hard-codes an ad ID.
 */
object AdConfig {

    /** Keep true until the real AdMob account and units exist. */
    const val USE_TEST_ADS = true

    // Google's sample/test IDs (developers.google.com/admob/android/test-ads).
    private const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    private const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    private const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    // Real IDs go here when the AdMob account is created (later, other email).
    private const val REAL_APP_ID = ""
    private const val REAL_BANNER_UNIT_ID = ""
    private const val REAL_INTERSTITIAL_UNIT_ID = ""

    val appId: String get() = if (USE_TEST_ADS) TEST_APP_ID else REAL_APP_ID
    val bannerUnitId: String
        get() = if (USE_TEST_ADS) TEST_BANNER_UNIT_ID else REAL_BANNER_UNIT_ID
    val interstitialUnitId: String
        get() = if (USE_TEST_ADS) TEST_INTERSTITIAL_UNIT_ID else REAL_INTERSTITIAL_UNIT_ID

    /** Ads stay off entirely if real IDs were selected but not filled in. */
    val isConfigured: Boolean
        get() = appId.isNotBlank() && bannerUnitId.isNotBlank() &&
            interstitialUnitId.isNotBlank()
}
