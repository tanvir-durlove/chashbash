package com.tanvir.chashbash.feature.planning

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class BanglaDigitsInputTest {

    @Test
    fun typedLatinDigitsDisplayAsBangla() {
        val transformed = BanglaDigitsVisualTransformation("bn")
            .filter(AnnotatedString("500000"))
        assertEquals("৫০০০০০", transformed.text.text)
        // One-to-one mapping: cursor offsets are unchanged.
        assertEquals(3, transformed.offsetMapping.originalToTransformed(3))
        assertEquals(3, transformed.offsetMapping.transformedToOriginal(3))
    }

    @Test
    fun englishKeepsLatinDigits() {
        val transformed = BanglaDigitsVisualTransformation("en")
            .filter(AnnotatedString("500000"))
        assertEquals("500000", transformed.text.text)
    }

    @Test
    fun typedBanglaDigitsNormaliseForParsing() {
        assertEquals("500000", normalizeTypedDigits("৫০০০০০"))
        assertEquals("2.5", normalizeTypedDigits("২.৫"))
    }
}
