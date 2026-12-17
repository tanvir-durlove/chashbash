package com.tanvir.chashbash.data

import android.content.Context
import com.tanvir.chashbash.domain.training.LessonVideo
import com.tanvir.chashbash.domain.training.VideoCatalog
import com.tanvir.chashbash.domain.training.VideoDownloadProgress
import com.tanvir.chashbash.domain.training.VideoDownloadState
import com.tanvir.chashbash.domain.training.VideoUsagePolicy
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

/**
 * Per-video download lock (T-26a). Two downloads of the same video must
 * never write the same `.part` file at once (double-tap, or the same step
 * shown on two screens): the second caller waits for the first, then
 * re-checks the cache inside the lock and returns without any network
 * request if the first one finished. Different videos still download in
 * parallel. Extracted as its own class so the in-flight guard is unit
 * testable without Android.
 */
internal class PerVideoDownloadLock {
    private val locks = ConcurrentHashMap<String, Mutex>()

    suspend fun <T> withLock(key: String, block: suspend () -> T): T =
        locks.computeIfAbsent(key) { Mutex() }.withLock { block() }

    internal fun isLocked(key: String): Boolean = locks[key]?.isLocked == true
}

/**
 * Downloads lesson videos over plain HTTPS into the app-private cache
 * (filesDir/videos) for offline playback. No video is bundled in the APK.
 *
 * Hosting is deliberately just a public HTTPS URL per catalog entry
 * (Tanvir, 2026-12-15: easiest path first). A Google Drive direct-download
 * link works today with zero new accounts; the same code works unchanged
 * with a Cloudflare R2 public bucket URL later. See docs/training-videos.md.
 */
class VideoDownloadManager(context: Context) {

    private val videoDir: File = File(context.filesDir, "videos").apply { mkdirs() }
    private val prefs = context.getSharedPreferences("video_usage", Context.MODE_PRIVATE)

    fun cachedFile(video: LessonVideo): File = File(videoDir, video.cacheFileName)

    /**
     * Exact-size cache check: a complete cached file is never re-downloaded
     * (R2 free-tier guardrail, see VideoUsagePolicy), and a truncated file
     * is not mistaken for a finished download.
     */
    fun isDownloaded(video: LessonVideo): Boolean {
        val file = cachedFile(video)
        return file.exists() && file.length() == video.sizeBytes
    }

    /**
     * Kill-switch: `videos/_control.json` with downloadsEnabled=false pauses
     * new downloads near the R2 free limit. Fetched at most once per day
     * per device and cached; any error/missing file leaves downloads on.
     */
    private fun downloadsPaused(): Boolean {
        val now = System.currentTimeMillis()
        val fetchedAt = prefs.getLong(KEY_CONTROL_FETCHED_AT, 0L)
        if (VideoUsagePolicy.killSwitchCacheFresh(fetchedAt, now)) {
            return !prefs.getBoolean(KEY_DOWNLOADS_ENABLED, true)
        }
        val base = VideoCatalog.PUBLIC_BASE_URL
        if (!base.startsWith("https://")) return false
        val body = runCatching {
            val connection =
                URL("$base/${VideoUsagePolicy.CONTROL_KEY}").openConnection()
                    as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("User-Agent", USER_AGENT)
            if (connection.responseCode !in 200..299) {
                null
            } else {
                connection.inputStream.bufferedReader().use { it.readText() }
            }
        }.getOrNull()
        val enabled = VideoUsagePolicy.downloadsEnabled(body)
        prefs.edit()
            .putBoolean(KEY_DOWNLOADS_ENABLED, enabled)
            .putLong(KEY_CONTROL_FETCHED_AT, now)
            .apply()
        return !enabled
    }

    fun delete(video: LessonVideo) {
        cachedFile(video).delete()
    }

    /**
     * Serialized per video by [downloadLocks]: a concurrent second call for
     * the same video waits (without occupying an IO thread) instead of
     * racing the same `.part` file, then hits the already-cached check
     * below. The lock registry is shared across manager instances because
     * each composable remembers its own manager.
     */
    suspend fun download(
        video: LessonVideo,
        onProgress: (VideoDownloadState) -> Unit,
    ): VideoDownloadState = downloadLocks.withLock(video.cacheFileName) {
        downloadLocked(video, onProgress)
    }

    private suspend fun downloadLocked(
        video: LessonVideo,
        onProgress: (VideoDownloadState) -> Unit,
    ): VideoDownloadState = withContext(Dispatchers.IO) {
        // Already cached: zero network requests, never re-download.
        if (isDownloaded(video)) {
            return@withContext VideoDownloadState.Downloaded.also(onProgress)
        }
        if (downloadsPaused()) {
            return@withContext VideoDownloadState.Paused.also(onProgress)
        }
        val target = cachedFile(video)
        val temp = File(videoDir, video.cacheFileName + ".part")
        onProgress(VideoDownloadState.Downloading(0f))
        try {
            val connection = URL(video.remoteUrl).openConnection() as HttpURLConnection
            connection.connectTimeout = 30_000
            connection.readTimeout = 60_000
            // R2 public domain rejects requests with no User-Agent (403).
            connection.setRequestProperty("User-Agent", USER_AGENT)
            connection.instanceFollowRedirects = true
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            val total = connection.contentLengthLong.takeIf { it > 0 } ?: video.sizeBytes
            var transferred = 0L
            connection.inputStream.use { input ->
                temp.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        transferred += read
                        onProgress(
                            VideoDownloadState.Downloading(
                                VideoDownloadProgress.fraction(transferred, total),
                            ),
                        )
                    }
                }
            }
            if (transferred != video.sizeBytes) {
                throw IllegalStateException(
                    "Incomplete download: $transferred of ${video.sizeBytes} bytes",
                )
            }
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
            VideoDownloadState.Downloaded.also(onProgress)
        } catch (error: Exception) {
            temp.delete()
            if (error is CancellationException) throw error
            VideoDownloadState.Failed(error.message).also(onProgress)
        }
    }

    private companion object {
        /** Shared across instances; bounded by the catalog size (76 videos). */
        val downloadLocks = PerVideoDownloadLock()
        const val USER_AGENT = "Chashbash/0.2.0 (Android)"
        const val KEY_DOWNLOADS_ENABLED = "downloads_enabled"
        const val KEY_CONTROL_FETCHED_AT = "control_fetched_at_ms"
    }
}
