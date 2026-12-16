package com.tanvir.chashbash.domain.ads

/**
 * Where an ad may appear (Tanvir's placement decision, 2026-12-16).
 *
 * Allowed interstitials: before a video download, once at the end of a
 * lesson, and after a planning result. Allowed banner: bottom of Home.
 *
 * NEVER: triage/disease screens, urgent warnings, login, location
 * permission, beside planning figures, or on every lesson step. Those
 * placements exist in the enum only so the policy (and its tests) can
 * name and refuse them explicitly.
 */
enum class AdPlacement {
    VIDEO_DOWNLOAD,
    LESSON_END,
    HOME_BANNER,
    PLANNING_RESULT,

    // Refused placements — do not wire ads to these.
    VIDEO_WATCH,
    LESSON_STEP,
    PLANNING_FIGURES,
    TRIAGE_HELP,
    URGENT_WARNING,
    LOGIN,
    LOCATION_PERMISSION,
}

object AdPlacementPolicy {
    fun isAllowed(placement: AdPlacement): Boolean = when (placement) {
        AdPlacement.VIDEO_DOWNLOAD,
        AdPlacement.LESSON_END,
        AdPlacement.HOME_BANNER,
        AdPlacement.PLANNING_RESULT,
        -> true

        AdPlacement.VIDEO_WATCH,
        AdPlacement.LESSON_STEP,
        AdPlacement.PLANNING_FIGURES,
        AdPlacement.TRIAGE_HELP,
        AdPlacement.URGENT_WARNING,
        AdPlacement.LOGIN,
        AdPlacement.LOCATION_PERMISSION,
        -> false
    }

    /** Banner is Home-only; every other allowed placement is interstitial. */
    fun isInterstitial(placement: AdPlacement): Boolean =
        isAllowed(placement) && placement != AdPlacement.HOME_BANNER
}

/**
 * Persisted frequency-cap state for interstitials. [dayKey] is the local
 * calendar day ("2026-12-16") the counters belong to; a new day resets
 * the daily count and the per-lesson set.
 */
data class AdFrequencyState(
    val dayKey: String = "",
    val interstitialsToday: Int = 0,
    val lastInterstitialEpochMs: Long = 0L,
    val lessonEndShownLessonIds: Set<String> = emptySet(),
)

/**
 * Frequency cap (Tanvir: daily limit): at most [MAX_INTERSTITIALS_PER_DAY]
 * interstitials per day across all placements, at least
 * [MIN_INTERSTITIAL_INTERVAL_MS] between two interstitials, and the
 * lesson-end interstitial at most once per lesson per day. The Home
 * banner is not capped here (AdMob console refresh settings govern it).
 */
object AdFrequencyCap {
    const val MAX_INTERSTITIALS_PER_DAY = 5
    const val MIN_INTERSTITIAL_INTERVAL_MS = 3 * 60 * 1000L

    fun canShowInterstitial(
        placement: AdPlacement,
        state: AdFrequencyState,
        nowEpochMs: Long,
        todayKey: String,
        lessonId: String? = null,
    ): Boolean {
        if (!AdPlacementPolicy.isInterstitial(placement)) return false
        val today = state.forDay(todayKey)
        if (today.interstitialsToday >= MAX_INTERSTITIALS_PER_DAY) return false
        if (today.lastInterstitialEpochMs > 0 &&
            nowEpochMs - today.lastInterstitialEpochMs < MIN_INTERSTITIAL_INTERVAL_MS
        ) {
            return false
        }
        if (placement == AdPlacement.LESSON_END &&
            lessonId != null &&
            lessonId in today.lessonEndShownLessonIds
        ) {
            return false
        }
        return true
    }

    /** New state after an interstitial was actually shown. */
    fun recordShown(
        placement: AdPlacement,
        state: AdFrequencyState,
        nowEpochMs: Long,
        todayKey: String,
        lessonId: String? = null,
    ): AdFrequencyState {
        val today = state.forDay(todayKey)
        return today.copy(
            interstitialsToday = today.interstitialsToday + 1,
            lastInterstitialEpochMs = nowEpochMs,
            lessonEndShownLessonIds = if (placement == AdPlacement.LESSON_END && lessonId != null) {
                today.lessonEndShownLessonIds + lessonId
            } else {
                today.lessonEndShownLessonIds
            },
        )
    }

    private fun AdFrequencyState.forDay(todayKey: String): AdFrequencyState =
        if (dayKey == todayKey) this else AdFrequencyState(dayKey = todayKey)
}
