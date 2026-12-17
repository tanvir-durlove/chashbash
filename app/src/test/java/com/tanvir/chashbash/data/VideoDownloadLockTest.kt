package com.tanvir.chashbash.data

import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * T-26a: the per-video download in-flight guard. A double-tap (or the same
 * step on two screens) must never run two downloads of one video at once —
 * they would race the same `.part` file.
 */
class VideoDownloadLockTest {

    @Test
    fun `second download of same video waits for the first`() = runBlocking {
        val lock = PerVideoDownloadLock()
        val inFlight = AtomicInteger(0)
        val maxInFlight = AtomicInteger(0)
        val firstEntered = CompletableDeferred<Unit>()
        val releaseFirst = CompletableDeferred<Unit>()
        val secondEntered = CompletableDeferred<Unit>()

        suspend fun guarded(entered: CompletableDeferred<Unit>, hold: Boolean) {
            lock.withLock("shed_step1_v1.mp4") {
                val now = inFlight.incrementAndGet()
                maxInFlight.updateAndGet { maxOf(it, now) }
                entered.complete(Unit)
                if (hold) releaseFirst.await()
                inFlight.decrementAndGet()
            }
        }

        val first = async { guarded(firstEntered, hold = true) }
        withTimeout(5_000) { firstEntered.await() }
        assertTrue(lock.isLocked("shed_step1_v1.mp4"))

        val second = async { guarded(secondEntered, hold = false) }
        delay(150)
        assertFalse("second download entered while first was in flight", secondEntered.isCompleted)

        releaseFirst.complete(Unit)
        withTimeout(5_000) {
            first.await()
            second.await()
        }
        assertTrue(secondEntered.isCompleted)
        assertEquals(1, maxInFlight.get())
        assertFalse(lock.isLocked("shed_step1_v1.mp4"))
    }

    @Test
    fun `waiting caller re-checks cache instead of re-downloading`() = runBlocking {
        val lock = PerVideoDownloadLock()
        val cached = mutableSetOf<String>()
        var networkDownloads = 0
        val firstEntered = CompletableDeferred<Unit>()
        val releaseFirst = CompletableDeferred<Unit>()

        suspend fun download(key: String, hold: Boolean): String =
            lock.withLock(key) {
                // Same shape as VideoDownloadManager.downloadLocked: the
                // already-cached check runs inside the lock.
                if (key in cached) {
                    "Downloaded(cached)"
                } else {
                    networkDownloads++
                    if (hold) {
                        firstEntered.complete(Unit)
                        releaseFirst.await()
                    }
                    cached += key
                    "Downloaded"
                }
            }

        val first = async { download("shed_step1_v1.mp4", hold = true) }
        withTimeout(5_000) { firstEntered.await() }
        val second = async { download("shed_step1_v1.mp4", hold = false) }
        delay(150)
        releaseFirst.complete(Unit)

        assertEquals("Downloaded", withTimeout(5_000) { first.await() })
        assertEquals("Downloaded(cached)", withTimeout(5_000) { second.await() })
        assertEquals(1, networkDownloads)
    }

    @Test
    fun `different videos download in parallel`() = runBlocking {
        val lock = PerVideoDownloadLock()
        val firstEntered = CompletableDeferred<Unit>()
        val releaseFirst = CompletableDeferred<Unit>()
        val secondEntered = CompletableDeferred<Unit>()

        val first = async {
            lock.withLock("shed_step1_v1.mp4") {
                firstEntered.complete(Unit)
                releaseFirst.await()
            }
        }
        withTimeout(5_000) { firstEntered.await() }

        val second = async {
            lock.withLock("goat_shed_step1_v1.mp4") { secondEntered.complete(Unit) }
        }
        withTimeout(5_000) { secondEntered.await() }
        second.await()

        releaseFirst.complete(Unit)
        withTimeout(5_000) { first.await() }
    }

    @Test
    fun `lock is released when the download fails`() = runBlocking {
        val lock = PerVideoDownloadLock()
        try {
            lock.withLock("shed_step1_v1.mp4") { throw IllegalStateException("HTTP 500") }
            fail("expected the download failure to propagate")
        } catch (expected: IllegalStateException) {
            assertEquals("HTTP 500", expected.message)
        }
        assertFalse(lock.isLocked("shed_step1_v1.mp4"))
        // A retry after failure can acquire the lock again.
        val result = withTimeout(5_000) { lock.withLock("shed_step1_v1.mp4") { "ok" } }
        assertEquals("ok", result)
    }
}
