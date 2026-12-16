package com.tanvir.chashbash.data

import android.content.Context
import com.tanvir.chashbash.domain.training.LessonVideo
import com.tanvir.chashbash.domain.training.VideoDownloadProgress
import com.tanvir.chashbash.domain.training.VideoDownloadState
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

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

    fun cachedFile(video: LessonVideo): File = File(videoDir, video.cacheFileName)

    fun isDownloaded(video: LessonVideo): Boolean {
        val file = cachedFile(video)
        return file.exists() && file.length() > 0
    }

    fun delete(video: LessonVideo) {
        cachedFile(video).delete()
    }

    suspend fun download(
        video: LessonVideo,
        onProgress: (VideoDownloadState) -> Unit,
    ): VideoDownloadState = withContext(Dispatchers.IO) {
        val target = cachedFile(video)
        val temp = File(videoDir, video.cacheFileName + ".part")
        onProgress(VideoDownloadState.Downloading(0f))
        try {
            val connection = URL(video.remoteUrl).openConnection() as HttpURLConnection
            connection.connectTimeout = 30_000
            connection.readTimeout = 60_000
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
            if (transferred == 0L) throw IllegalStateException("Empty download")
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
}
