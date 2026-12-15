package com.tanvir.chashbash.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PriceRangeTest {

    @Test
    fun midpoint_isBetweenMinAndMax() {
        val range = PriceRange(minBdt = 400_000, maxBdt = 600_000)
        assertEquals(500_000L, range.midpointBdt)
    }

    @Test
    fun invalidRange_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            PriceRange(minBdt = 600_000, maxBdt = 400_000)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PriceRange(minBdt = -1, maxBdt = 100)
        }
    }
}
