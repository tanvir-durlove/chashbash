package com.tanvir.chashbash.domain.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoCatalogTest {

    @Test
    fun `approved batch has 76 step videos across 24 lessons`() {
        assertEquals(76, VideoCatalog.specs.size)
        assertEquals(24, VideoCatalog.specs.map { it.lessonId }.toSet().size)
        assertEquals(7, VideoCatalog.specsForLesson("shed").size)
        assertTrue(VideoCatalog.specs.all { it.sizeBytes > 0 && it.durationSeconds > 0 })
        assertTrue(VideoCatalog.specs.all { it.r2Key.startsWith("videos/") && it.r2Key.endsWith(".mp4") })
        assertEquals(76, VideoCatalog.specs.map { it.r2Key }.toSet().size)
    }

    @Test
    fun `downloads stay off until R2 base url is configured`() {
        if (VideoCatalog.PUBLIC_BASE_URL.isEmpty()) {
            assertTrue(VideoCatalog.videos.isEmpty())
            assertTrue(VideoCatalog.forLesson("shed").isEmpty())
        } else {
            assertEquals(76, VideoCatalog.videos.size)
            assertTrue(VideoCatalog.videos.all { it.remoteUrl.startsWith("https://") })
        }
    }

    @Test
    fun `cache file name includes version`() {
        val video = LessonVideo(
            lessonId = "shed",
            titleBn = "ঘর তৈরি",
            titleEn = "Building the shed",
            sizeBytes = 12_000_000,
            durationSeconds = 240,
            remoteUrl = "https://videos.example.com/videos/cattle/shed_v1.mp4",
            version = 2,
        )
        assertEquals("shed_step1_v2.mp4", video.cacheFileName)
    }

    @Test
    fun `download progress fraction is clamped`() {
        assertEquals(0f, VideoDownloadProgress.fraction(0, 0), 0.001f)
        assertEquals(0.5f, VideoDownloadProgress.fraction(50, 100), 0.001f)
        assertEquals(1f, VideoDownloadProgress.fraction(150, 100), 0.001f)
    }

    @Test
    fun `ads allowed only in video download and watch flow`() {
        assertTrue(AdPlacementPolicy.isAllowed(AdPlacement.VIDEO_DOWNLOAD))
        assertTrue(AdPlacementPolicy.isAllowed(AdPlacement.VIDEO_WATCH))
        assertFalse(AdPlacementPolicy.isAllowed(AdPlacement.TRIAGE_HELP))
        assertFalse(AdPlacementPolicy.isAllowed(AdPlacement.LOGIN))
    }
}
