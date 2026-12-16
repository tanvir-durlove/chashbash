package com.tanvir.chashbash.domain.offline

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectivityStateTest {
    @Test
    fun `banner hidden while live connectivity is online`() {
        assertFalse(ConnectivityState.isOfflineBannerVisible(liveOnline = true, manualCheckOnline = null))
        assertFalse(ConnectivityState.isOfflineBannerVisible(liveOnline = true, manualCheckOnline = false))
    }

    @Test
    fun `banner shows when live connectivity drops after opening online`() {
        // T-3d regression: opened online, then went offline.
        assertTrue(ConnectivityState.isOfflineBannerVisible(liveOnline = false, manualCheckOnline = null))
    }

    @Test
    fun `manual retry finding connection hides banner until next live change`() {
        assertFalse(ConnectivityState.isOfflineBannerVisible(liveOnline = false, manualCheckOnline = true))
    }

    @Test
    fun `manual retry still offline keeps banner`() {
        assertTrue(ConnectivityState.isOfflineBannerVisible(liveOnline = false, manualCheckOnline = false))
    }
}
