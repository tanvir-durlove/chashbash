package com.tanvir.chashbash.feature.training

import org.junit.Assert.assertEquals
import org.junit.Test

class VideoFormatTest {

    @Test
    fun `duration chip uses Bangla digits in Bangla`() {
        assertEquals("০:২৪", formatVideoDuration(24, "bn"))
        assertEquals("১:০৫", formatVideoDuration(65, "bn"))
        assertEquals("0:24", formatVideoDuration(24, "en"))
        assertEquals("1:05", formatVideoDuration(65, "en"))
    }

    @Test
    fun `size is one-decimal MB with localized digits`() {
        assertEquals("০.৬", formatVideoSizeMb(600 * 1024L, "bn"))
        assertEquals("0.6", formatVideoSizeMb(600 * 1024L, "en"))
    }
}
