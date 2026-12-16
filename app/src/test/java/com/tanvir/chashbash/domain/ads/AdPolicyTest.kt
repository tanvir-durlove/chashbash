package com.tanvir.chashbash.domain.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPolicyTest {

    @Test
    fun `only the four decided placements are allowed`() {
        assertTrue(AdPlacementPolicy.isAllowed(AdPlacement.VIDEO_DOWNLOAD))
        assertTrue(AdPlacementPolicy.isAllowed(AdPlacement.LESSON_END))
        assertTrue(AdPlacementPolicy.isAllowed(AdPlacement.HOME_BANNER))
        assertTrue(AdPlacementPolicy.isAllowed(AdPlacement.PLANNING_RESULT))
    }

    @Test
    fun `ads never on triage urgent login location figures or every step`() {
        assertFalse(AdPlacementPolicy.isAllowed(AdPlacement.TRIAGE_HELP))
        assertFalse(AdPlacementPolicy.isAllowed(AdPlacement.URGENT_WARNING))
        assertFalse(AdPlacementPolicy.isAllowed(AdPlacement.LOGIN))
        assertFalse(AdPlacementPolicy.isAllowed(AdPlacement.LOCATION_PERMISSION))
        assertFalse(AdPlacementPolicy.isAllowed(AdPlacement.PLANNING_FIGURES))
        assertFalse(AdPlacementPolicy.isAllowed(AdPlacement.LESSON_STEP))
        assertFalse(AdPlacementPolicy.isAllowed(AdPlacement.VIDEO_WATCH))
    }

    @Test
    fun `home banner is not an interstitial`() {
        assertFalse(AdPlacementPolicy.isInterstitial(AdPlacement.HOME_BANNER))
        assertTrue(AdPlacementPolicy.isInterstitial(AdPlacement.VIDEO_DOWNLOAD))
        assertTrue(AdPlacementPolicy.isInterstitial(AdPlacement.LESSON_END))
        assertTrue(AdPlacementPolicy.isInterstitial(AdPlacement.PLANNING_RESULT))
    }

    @Test
    fun `test ad ids are configured until real account exists`() {
        assertTrue(AdConfig.USE_TEST_ADS)
        assertTrue(AdConfig.isConfigured)
        assertTrue(AdConfig.appId.startsWith("ca-app-pub-3940256099942544~"))
        assertTrue(AdConfig.bannerUnitId.startsWith("ca-app-pub-3940256099942544/"))
        assertTrue(AdConfig.interstitialUnitId.startsWith("ca-app-pub-3940256099942544/"))
    }

    private val today = "2026-12-16"
    private val now = 1_000_000_000L

    @Test
    fun `daily cap blocks after max interstitials`() {
        var state = AdFrequencyState(dayKey = today)
        repeat(AdFrequencyCap.MAX_INTERSTITIALS_PER_DAY) { i ->
            val at = now + i * AdFrequencyCap.MIN_INTERSTITIAL_INTERVAL_MS
            assertTrue(
                AdFrequencyCap.canShowInterstitial(
                    AdPlacement.VIDEO_DOWNLOAD, state, at, today,
                ),
            )
            state = AdFrequencyCap.recordShown(AdPlacement.VIDEO_DOWNLOAD, state, at, today)
        }
        val later = now +
            AdFrequencyCap.MAX_INTERSTITIALS_PER_DAY * AdFrequencyCap.MIN_INTERSTITIAL_INTERVAL_MS
        assertFalse(
            AdFrequencyCap.canShowInterstitial(AdPlacement.PLANNING_RESULT, state, later, today),
        )
        // Next day resets the cap.
        assertTrue(
            AdFrequencyCap.canShowInterstitial(
                AdPlacement.PLANNING_RESULT, state, later, "2026-12-17",
            ),
        )
    }

    @Test
    fun `minimum interval between interstitials`() {
        val state = AdFrequencyCap.recordShown(
            AdPlacement.VIDEO_DOWNLOAD,
            AdFrequencyState(dayKey = today),
            now,
            today,
        )
        assertFalse(
            AdFrequencyCap.canShowInterstitial(
                AdPlacement.PLANNING_RESULT, state, now + 60_000, today,
            ),
        )
        assertTrue(
            AdFrequencyCap.canShowInterstitial(
                AdPlacement.PLANNING_RESULT,
                state,
                now + AdFrequencyCap.MIN_INTERSTITIAL_INTERVAL_MS,
                today,
            ),
        )
    }

    @Test
    fun `lesson end at most once per lesson per day`() {
        val state = AdFrequencyCap.recordShown(
            AdPlacement.LESSON_END,
            AdFrequencyState(dayKey = today),
            now,
            today,
            lessonId = "shed",
        )
        val later = now + AdFrequencyCap.MIN_INTERSTITIAL_INTERVAL_MS
        assertFalse(
            AdFrequencyCap.canShowInterstitial(
                AdPlacement.LESSON_END, state, later, today, lessonId = "shed",
            ),
        )
        assertTrue(
            AdFrequencyCap.canShowInterstitial(
                AdPlacement.LESSON_END, state, later, today, lessonId = "feed",
            ),
        )
        assertEquals(setOf("shed"), state.lessonEndShownLessonIds)
    }

    @Test
    fun `refused placements never pass the cap check`() {
        val state = AdFrequencyState(dayKey = today)
        assertFalse(
            AdFrequencyCap.canShowInterstitial(AdPlacement.TRIAGE_HELP, state, now, today),
        )
        assertFalse(
            AdFrequencyCap.canShowInterstitial(AdPlacement.HOME_BANNER, state, now, today),
        )
    }
}
