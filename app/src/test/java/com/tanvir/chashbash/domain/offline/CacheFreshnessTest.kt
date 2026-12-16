package com.tanvir.chashbash.domain.offline

import org.junit.Assert.assertEquals
import org.junit.Test

class CacheFreshnessTest {
    private val day = 24L * 60 * 60 * 1000
    private val now = 1_800_000_000_000L

    @Test
    fun `no cache is a miss`() {
        assertEquals(CacheState.MISS, CacheFreshness.assess(null, now))
    }

    @Test
    fun `recent cache is fresh`() {
        assertEquals(CacheState.FRESH, CacheFreshness.assess(now - 5 * day, now))
    }

    @Test
    fun `cache older than thirty days is stale`() {
        assertEquals(CacheState.STALE, CacheFreshness.assess(now - 31 * day, now))
    }
}
