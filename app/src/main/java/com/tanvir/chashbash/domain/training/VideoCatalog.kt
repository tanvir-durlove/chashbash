package com.tanvir.chashbash.domain.training

/**
 * Training videos are NOT bundled in the APK (Tanvir decision, 2026-12-15).
 * They live on Cloudflare R2 (Tanvir choice 2026-12-15, free egress; NOT Firebase Blaze); the user downloads a lesson video once and
 * watches it offline from the on-device cache. This keeps the APK small.
 *
 * No real videos are published yet: [VideoCatalog.videos] stays empty until
 * Tanvir approves a video batch. The UI shows a "coming soon" state then.
 */
data class LessonVideo(
    val lessonId: String,
    val titleBn: String,
    val titleEn: String,
    val sizeBytes: Long,
    val durationSeconds: Int,
    /** Public HTTPS URL on Cloudflare R2, e.g. "https://videos.example.com/videos/cattle/shed_v1.mp4". */
    val remoteUrl: String,
    val version: Int = 1,
) {
    init {
        require(sizeBytes > 0) { "sizeBytes must be positive" }
        require(durationSeconds > 0) { "durationSeconds must be positive" }
        require(remoteUrl.startsWith("https://")) { "remoteUrl must be an https URL" }
    }

    /** Stable cache file name; version bump forces a fresh download. */
    val cacheFileName: String
        get() = "${lessonId}_v$version.mp4"
}

object VideoCatalog {
    /** Empty until Tanvir approves publishing a video batch. */
    val videos: List<LessonVideo> = emptyList()

    fun forLesson(lessonId: String): LessonVideo? =
        videos.firstOrNull { it.lessonId == lessonId }
}

sealed interface VideoDownloadState {
    data object NotDownloaded : VideoDownloadState
    data class Downloading(val fraction: Float) : VideoDownloadState
    data object Downloaded : VideoDownloadState
    data class Failed(val message: String?) : VideoDownloadState
}

object VideoDownloadProgress {
    fun fraction(bytesTransferred: Long, totalBytes: Long): Float {
        if (totalBytes <= 0) return 0f
        return (bytesTransferred.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
    }
}

/**
 * Ad placement structure for the download/watch flow.
 * AdMob account/SDK come later; for now the UI renders a clearly marked
 * placeholder at [VIDEO_DOWNLOAD] / [VIDEO_WATCH] only.
 * Ads are NEVER allowed on triage/help screens.
 */
enum class AdPlacement { VIDEO_DOWNLOAD, VIDEO_WATCH, TRIAGE_HELP, LOGIN }

object AdPlacementPolicy {
    fun isAllowed(placement: AdPlacement): Boolean = when (placement) {
        AdPlacement.VIDEO_DOWNLOAD, AdPlacement.VIDEO_WATCH -> true
        AdPlacement.TRIAGE_HELP, AdPlacement.LOGIN -> false
    }
}
