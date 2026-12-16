package com.tanvir.chashbash.domain.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoUsagePolicyTest {

    @Test
    fun `catalog storage is a tiny fraction of R2 free tier`() {
        val total = VideoUsagePolicy.totalCatalogBytes(VideoCatalog.specs)
        // Approved batch ~46.2 MB vs 10 GB free.
        assertTrue(total in 40_000_000L..55_000_000L)
        assertTrue(VideoUsagePolicy.storageFraction(VideoCatalog.specs) < 0.01)
        assertFalse(
            VideoUsagePolicy.shouldAct(
                VideoUsagePolicy.storageFraction(VideoCatalog.specs),
            ),
        )
    }

    @Test
    fun `class B ops stay free well past 100k full-batch users`() {
        assertEquals(7_600_000L, VideoUsagePolicy.monthlyOps(100_000, 76))
        assertTrue(VideoUsagePolicy.opsFraction(100_000, 76) < 1.0)
        assertTrue(VideoUsagePolicy.shouldAct(VideoUsagePolicy.opsFraction(120_000, 76)))
    }

    @Test
    fun `kill switch only pauses on explicit false`() {
        assertTrue(VideoUsagePolicy.downloadsEnabled(null))
        assertTrue(VideoUsagePolicy.downloadsEnabled(""))
        assertTrue(VideoUsagePolicy.downloadsEnabled("not json"))
        assertTrue(VideoUsagePolicy.downloadsEnabled("""{"downloadsEnabled": true}"""))
        assertFalse(VideoUsagePolicy.downloadsEnabled("""{"downloadsEnabled":false}"""))
        assertFalse(
            VideoUsagePolicy.downloadsEnabled("""{ "downloadsEnabled" : false }"""),
        )
    }

    @Test
    fun `kill switch cache is reused for a day`() {
        val now = 1_000_000_000L
        assertFalse(VideoUsagePolicy.killSwitchCacheFresh(0L, now))
        assertTrue(VideoUsagePolicy.killSwitchCacheFresh(now - 1_000, now))
        assertFalse(
            VideoUsagePolicy.killSwitchCacheFresh(
                now - VideoUsagePolicy.KILL_SWITCH_TTL_MS,
                now,
            ),
        )
    }
}
