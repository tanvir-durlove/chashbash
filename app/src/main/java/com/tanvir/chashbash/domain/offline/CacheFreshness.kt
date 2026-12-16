package com.tanvir.chashbash.domain.offline

enum class CacheState { FRESH, STALE, MISS }

/**
 * Offline cache policy: cached plans/data stay visible offline with
 * their date; older than [STALE_AFTER_DAYS] they must carry a stale
 * warning; with no cache at all the UI must say internet is required
 * (with a retry path) instead of showing a blank screen.
 */
object CacheFreshness {
    const val STALE_AFTER_DAYS = 30L
    private const val DAY_MS = 24L * 60 * 60 * 1000

    fun assess(savedAtEpochMs: Long?, nowEpochMs: Long): CacheState = when {
        savedAtEpochMs == null -> CacheState.MISS
        nowEpochMs - savedAtEpochMs > STALE_AFTER_DAYS * DAY_MS -> CacheState.STALE
        else -> CacheState.FRESH
    }
}
