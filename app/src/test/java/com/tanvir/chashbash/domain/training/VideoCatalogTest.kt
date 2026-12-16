package com.tanvir.chashbash.domain.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoCatalogTest {

    @Test
    fun `catalog is empty until a video batch is approved`() {
        assertTrue(VideoCatalog.videos.isEmpty())
        assertNull(VideoCatalog.forLesson("shed"))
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
        assertEquals("shed_v2.mp4", video.cacheFileName)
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
