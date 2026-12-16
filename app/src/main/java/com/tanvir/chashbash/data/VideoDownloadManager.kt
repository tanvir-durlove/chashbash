package com.tanvir.chashbash.data

import android.content.Context
import com.google.firebase.storage.FirebaseStorage
import com.tanvir.chashbash.domain.training.LessonVideo
import com.tanvir.chashbash.domain.training.VideoDownloadProgress
import com.tanvir.chashbash.domain.training.VideoDownloadState
import java.io.File
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Downloads lesson videos from Firebase Storage into the app-private cache
 * (filesDir/videos) for offline playback. No video is bundled in the APK.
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
    ): VideoDownloadState = suspendCancellableCoroutine { continuation ->
        val target = cachedFile(video)
        val temp = File(videoDir, video.cacheFileName + ".part")
        onProgress(VideoDownloadState.Downloading(0f))
        val task = FirebaseStorage.getInstance().reference
            .child(video.storagePath)
            .getFile(temp)
        task.addOnProgressListener { snapshot ->
            onProgress(
                VideoDownloadState.Downloading(
                    VideoDownloadProgress.fraction(
                        snapshot.bytesTransferred,
                        snapshot.totalByteCount,
                    ),
                ),
            )
        }
        task.addOnSuccessListener {
            temp.renameTo(target)
            val done = VideoDownloadState.Downloaded
            onProgress(done)
            if (continuation.isActive) continuation.resume(done)
        }
        task.addOnFailureListener { error ->
            temp.delete()
            val failed = VideoDownloadState.Failed(error.message)
            onProgress(failed)
            if (continuation.isActive) continuation.resume(failed)
        }
        continuation.invokeOnCancellation {
            task.cancel()
            temp.delete()
        }
    }
}
