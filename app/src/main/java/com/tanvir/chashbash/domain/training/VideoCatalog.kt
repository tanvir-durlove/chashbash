package com.tanvir.chashbash.domain.training

/**
 * Training videos are NOT bundled in the APK (Tanvir decision, 2026-12-15).
 * Approved batch (2026-12-16): 76 step videos, 24 lessons, Bangla voice,
 * one small step per video. Files live on Cloudflare R2 (free egress; NOT
 * Firebase Blaze); the user downloads a step video once and watches offline.
 *
 * Upload pending: R2 account/bucket + payment method are Tanvir/main-chat
 * console steps. Until [VideoCatalog.PUBLIC_BASE_URL] is set to the real R2
 * public domain, [VideoCatalog.videos] is empty and the UI shows the
 * coming-soon state. Setting that one constant (after uploading the 76 files
 * under their r2Keys) enables every download; no other code change needed.
 */
data class LessonVideo(
    val lessonId: String,
    val stepIndex: Int = 0,
    val titleBn: String,
    val titleEn: String,
    val sizeBytes: Long,
    val durationSeconds: Int,
    /** Public HTTPS URL, e.g. "https://<r2-domain>/videos/cattle-shed/step-01.mp4". */
    val remoteUrl: String,
    val version: Int = 1,
) {
    init {
        require(stepIndex >= 0) { "stepIndex must not be negative" }
        require(sizeBytes > 0) { "sizeBytes must be positive" }
        require(durationSeconds > 0) { "durationSeconds must be positive" }
        require(remoteUrl.startsWith("https://")) { "remoteUrl must be an https URL" }
    }

    /** Stable cache file name; version bump forces a fresh download. */
    val cacheFileName: String
        get() = "${lessonId}_step${stepIndex + 1}_v$version.mp4"
}

/** One approved step video; [r2Key] is its object key in the R2 bucket. */
data class StepVideoSpec(
    val lessonId: String,
    val stepIndex: Int,
    val sizeBytes: Long,
    val durationSeconds: Int,
    val r2Key: String,
) {
    /**
     * Bundled poster thumbnail (640x360 WebP, ~11 KB) so the step screen
     * shows the video's drawing even before download / while coming soon.
     * Stored base64-encoded under assets because the GitHub connector can
     * only push UTF-8 text; decoded at runtime. Derived from [r2Key]:
     * "videos/cattle-shed/step-07.mp4" ->
     * "video-thumbnails/cattle-shed-step-07.webp.b64".
     * Regenerate with tools/encode_video_thumbnails.py.
     */
    val thumbnailAsset: String
        get() = "video-thumbnails/" +
            r2Key.removePrefix("videos/").replace('/', '-').removeSuffix(".mp4") +
            ".webp.b64"
}

object VideoCatalog {
    /**
     * R2 public domain, e.g. "https://videos.example.com" (no trailing slash).
     * Empty until the bucket exists and the 76 files are uploaded.
     */
    val PUBLIC_BASE_URL: String = ""

    /** All 76 approved step videos (manifest video-catalog-v0.1, 2026-12-16). */
    val specs: List<StepVideoSpec> = listOf(
        StepVideoSpec("buying", 0, 762338L, 23, "videos/cattle-buying/step-01.mp4"),
        StepVideoSpec("buying", 1, 714519L, 24, "videos/cattle-buying/step-02.mp4"),
        StepVideoSpec("buying", 2, 790324L, 22, "videos/cattle-buying/step-03.mp4"),
        StepVideoSpec("crop_fertilizer", 0, 506438L, 23, "videos/crop-fertilizer/step-01.mp4"),
        StepVideoSpec("crop_fertilizer", 1, 556586L, 26, "videos/crop-fertilizer/step-02.mp4"),
        StepVideoSpec("crop_fertilizer", 2, 405349L, 20, "videos/crop-fertilizer/step-03.mp4"),
        StepVideoSpec("crop_harvest", 0, 493782L, 21, "videos/crop-harvest/step-01.mp4"),
        StepVideoSpec("crop_harvest", 1, 524136L, 24, "videos/crop-harvest/step-02.mp4"),
        StepVideoSpec("crop_harvest", 2, 396860L, 21, "videos/crop-harvest/step-03.mp4"),
        StepVideoSpec("crop_land", 0, 615025L, 26, "videos/crop-land/step-01.mp4"),
        StepVideoSpec("crop_land", 1, 643509L, 26, "videos/crop-land/step-02.mp4"),
        StepVideoSpec("crop_land", 2, 539149L, 25, "videos/crop-land/step-03.mp4"),
        StepVideoSpec("crop_pest", 0, 621088L, 22, "videos/crop-pest/step-01.mp4"),
        StepVideoSpec("crop_pest", 1, 608843L, 23, "videos/crop-pest/step-02.mp4"),
        StepVideoSpec("crop_pest", 2, 552282L, 25, "videos/crop-pest/step-03.mp4"),
        StepVideoSpec("crop_seed", 0, 471832L, 23, "videos/crop-seed/step-01.mp4"),
        StepVideoSpec("crop_seed", 1, 590000L, 25, "videos/crop-seed/step-02.mp4"),
        StepVideoSpec("crop_seed", 2, 561514L, 25, "videos/crop-seed/step-03.mp4"),
        StepVideoSpec("crop_water", 0, 532271L, 24, "videos/crop-water/step-01.mp4"),
        StepVideoSpec("crop_water", 1, 535383L, 21, "videos/crop-water/step-02.mp4"),
        StepVideoSpec("crop_water", 2, 497105L, 22, "videos/crop-water/step-03.mp4"),
        StepVideoSpec("feed", 0, 824140L, 26, "videos/cattle-feed/step-01.mp4"),
        StepVideoSpec("feed", 1, 690894L, 21, "videos/cattle-feed/step-02.mp4"),
        StepVideoSpec("feed", 2, 841886L, 22, "videos/cattle-feed/step-03.mp4"),
        StepVideoSpec("goat_breeding", 0, 553815L, 21, "videos/goat-breeding/step-01.mp4"),
        StepVideoSpec("goat_breeding", 1, 575495L, 21, "videos/goat-breeding/step-02.mp4"),
        StepVideoSpec("goat_breeding", 2, 654378L, 21, "videos/goat-breeding/step-03.mp4"),
        StepVideoSpec("goat_buying", 0, 647635L, 23, "videos/goat-buying/step-01.mp4"),
        StepVideoSpec("goat_buying", 1, 551325L, 21, "videos/goat-buying/step-02.mp4"),
        StepVideoSpec("goat_buying", 2, 597623L, 21, "videos/goat-buying/step-03.mp4"),
        StepVideoSpec("goat_feed", 0, 517531L, 21, "videos/goat-feed/step-01.mp4"),
        StepVideoSpec("goat_feed", 1, 536254L, 19, "videos/goat-feed/step-02.mp4"),
        StepVideoSpec("goat_feed", 2, 523157L, 20, "videos/goat-feed/step-03.mp4"),
        StepVideoSpec("goat_health", 0, 546031L, 18, "videos/goat-health/step-01.mp4"),
        StepVideoSpec("goat_health", 1, 583390L, 21, "videos/goat-health/step-02.mp4"),
        StepVideoSpec("goat_health", 2, 669021L, 22, "videos/goat-health/step-03.mp4"),
        StepVideoSpec("goat_records", 0, 526274L, 20, "videos/goat-records/step-01.mp4"),
        StepVideoSpec("goat_records", 1, 563851L, 21, "videos/goat-records/step-02.mp4"),
        StepVideoSpec("goat_records", 2, 532881L, 20, "videos/goat-records/step-03.mp4"),
        StepVideoSpec("goat_shed", 0, 626370L, 24, "videos/goat-shed/step-01.mp4"),
        StepVideoSpec("goat_shed", 1, 594276L, 21, "videos/goat-shed/step-02.mp4"),
        StepVideoSpec("goat_shed", 2, 599179L, 21, "videos/goat-shed/step-03.mp4"),
        StepVideoSpec("health", 0, 766115L, 23, "videos/cattle-health/step-01.mp4"),
        StepVideoSpec("health", 1, 775849L, 24, "videos/cattle-health/step-02.mp4"),
        StepVideoSpec("health", 2, 762088L, 24, "videos/cattle-health/step-03.mp4"),
        StepVideoSpec("milk", 0, 728200L, 23, "videos/cattle-milk/step-01.mp4"),
        StepVideoSpec("milk", 1, 716986L, 23, "videos/cattle-milk/step-02.mp4"),
        StepVideoSpec("milk", 2, 672593L, 22, "videos/cattle-milk/step-03.mp4"),
        StepVideoSpec("poultry_chick", 0, 672366L, 23, "videos/poultry-chick/step-01.mp4"),
        StepVideoSpec("poultry_chick", 1, 622050L, 21, "videos/poultry-chick/step-02.mp4"),
        StepVideoSpec("poultry_chick", 2, 636149L, 21, "videos/poultry-chick/step-03.mp4"),
        StepVideoSpec("poultry_egg", 0, 654502L, 24, "videos/poultry-egg/step-01.mp4"),
        StepVideoSpec("poultry_egg", 1, 576649L, 20, "videos/poultry-egg/step-02.mp4"),
        StepVideoSpec("poultry_egg", 2, 526690L, 21, "videos/poultry-egg/step-03.mp4"),
        StepVideoSpec("poultry_feed", 0, 810991L, 27, "videos/poultry-feed/step-01.mp4"),
        StepVideoSpec("poultry_feed", 1, 797137L, 25, "videos/poultry-feed/step-02.mp4"),
        StepVideoSpec("poultry_feed", 2, 726794L, 24, "videos/poultry-feed/step-03.mp4"),
        StepVideoSpec("poultry_health", 0, 669585L, 22, "videos/poultry-health/step-01.mp4"),
        StepVideoSpec("poultry_health", 1, 639004L, 21, "videos/poultry-health/step-02.mp4"),
        StepVideoSpec("poultry_health", 2, 657762L, 22, "videos/poultry-health/step-03.mp4"),
        StepVideoSpec("poultry_records", 0, 571978L, 21, "videos/poultry-records/step-01.mp4"),
        StepVideoSpec("poultry_records", 1, 623949L, 21, "videos/poultry-records/step-02.mp4"),
        StepVideoSpec("poultry_records", 2, 696908L, 23, "videos/poultry-records/step-03.mp4"),
        StepVideoSpec("poultry_shed", 0, 756308L, 26, "videos/poultry-shed/step-01.mp4"),
        StepVideoSpec("poultry_shed", 1, 866246L, 25, "videos/poultry-shed/step-02.mp4"),
        StepVideoSpec("poultry_shed", 2, 682187L, 26, "videos/poultry-shed/step-03.mp4"),
        StepVideoSpec("records", 0, 542538L, 20, "videos/cattle-records/step-01.mp4"),
        StepVideoSpec("records", 1, 525890L, 21, "videos/cattle-records/step-02.mp4"),
        StepVideoSpec("records", 2, 660179L, 23, "videos/cattle-records/step-03.mp4"),
        StepVideoSpec("shed", 0, 840698L, 26, "videos/cattle-shed/step-01.mp4"),
        StepVideoSpec("shed", 1, 639868L, 22, "videos/cattle-shed/step-02.mp4"),
        StepVideoSpec("shed", 2, 651732L, 23, "videos/cattle-shed/step-03.mp4"),
        StepVideoSpec("shed", 3, 681109L, 20, "videos/cattle-shed/step-04.mp4"),
        StepVideoSpec("shed", 4, 684687L, 22, "videos/cattle-shed/step-05.mp4"),
        StepVideoSpec("shed", 5, 731380L, 22, "videos/cattle-shed/step-06.mp4"),
        StepVideoSpec("shed", 6, 826351L, 27, "videos/cattle-shed/step-07.mp4"),
    )

    private val bnDigits = listOf("০", "১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯")
    private fun bnNumber(n: Int): String = n.toString().map { bnDigits[it - '0'] }.joinToString("")

    /** Downloadable videos; empty until [PUBLIC_BASE_URL] is configured. */
    val videos: List<LessonVideo> =
        if (PUBLIC_BASE_URL.startsWith("https://")) {
            specs.map { spec ->
                LessonVideo(
                    lessonId = spec.lessonId,
                    stepIndex = spec.stepIndex,
                    titleBn = "ধাপ ${bnNumber(spec.stepIndex + 1)}-এর ভিডিও",
                    titleEn = "Step ${spec.stepIndex + 1} video",
                    sizeBytes = spec.sizeBytes,
                    durationSeconds = spec.durationSeconds,
                    remoteUrl = "$PUBLIC_BASE_URL/${spec.r2Key}",
                )
            }
        } else {
            emptyList()
        }

    /** Step videos for a lesson, in step order; empty while upload is pending. */
    fun forLesson(lessonId: String): List<LessonVideo> =
        videos.filter { it.lessonId == lessonId }.sortedBy { it.stepIndex }

    fun specsForLesson(lessonId: String): List<StepVideoSpec> =
        specs.filter { it.lessonId == lessonId }.sortedBy { it.stepIndex }

    /**
     * Which step videos a screen shows (T-16a): a step screen passes its
     * [stepIndex] and sees only that step's video; the check stage passes
     * null and sees the whole lesson list, so every step (including the
     * cattle-shed recap, step 7) can be reviewed/downloaded there instead
     * of filtering to an empty list past the last step.
     */
    fun visibleSpecs(lessonId: String, stepIndex: Int?): List<StepVideoSpec> {
        val lessonSpecs = specsForLesson(lessonId)
        return if (stepIndex == null) {
            lessonSpecs
        } else {
            lessonSpecs.filter { it.stepIndex == stepIndex }
        }
    }
}

sealed interface VideoDownloadState {
    data object NotDownloaded : VideoDownloadState
    data class Downloading(val fraction: Float) : VideoDownloadState
    data object Downloaded : VideoDownloadState

    /** New downloads paused by the R2 kill-switch; cached videos still play. */
    data object Paused : VideoDownloadState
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
