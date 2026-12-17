package com.tanvir.chashbash.feature.training

import java.util.Locale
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

    // Regression (T-26a lesson video crash): on a Bangla-locale phone
    // default-locale formatting emits Bangla digits; localizeDigits
    // indexed its table with them and threw StringIndexOutOfBounds.
    @Test
    fun `duration does not crash under Bangla default locale`() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("bn-BD"))
            assertEquals("০:২৪", formatVideoDuration(24, "bn"))
            assertEquals("০:২৪", localizeDigits("০:২৪", "bn"))
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun `size is one-decimal MB with localized digits`() {
        assertEquals("০.৬", formatVideoSizeMb(600 * 1024L, "bn"))
        assertEquals("0.6", formatVideoSizeMb(600 * 1024L, "en"))
    }
}
