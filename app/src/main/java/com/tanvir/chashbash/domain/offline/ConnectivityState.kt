package com.tanvir.chashbash.domain.offline

/**
 * Decides whether the offline banner shows (Testing ticket T-3d).
 *
 * The live connectivity flow is the source of truth: once it reports
 * offline, the banner must show even if the app was opened online.
 * A manual retry result only counts until the next live change, so a
 * stale "online" reading can never suppress the banner.
 */
object ConnectivityState {
    fun isOfflineBannerVisible(liveOnline: Boolean, manualCheckOnline: Boolean?): Boolean =
        !liveOnline && manualCheckOnline != true
}
