package com.tanvir.chashbash.data

import android.content.Context
import com.tanvir.chashbash.domain.ads.AdFrequencyState
import java.time.LocalDate

/**
 * Persists the interstitial frequency-cap state (see AdFrequencyCap).
 * Local only; included in the data wipe/export prefs list so a wipe
 * resets the counters too.
 */
class AdFrequencyStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun state(): AdFrequencyState = AdFrequencyState(
        dayKey = prefs.getString(KEY_DAY, "") ?: "",
        interstitialsToday = prefs.getInt(KEY_COUNT, 0),
        lastInterstitialEpochMs = prefs.getLong(KEY_LAST_SHOWN_MS, 0L),
        lessonEndShownLessonIds =
            prefs.getStringSet(KEY_LESSON_END_IDS, emptySet())?.toSet() ?: emptySet(),
    )

    fun save(state: AdFrequencyState) {
        prefs.edit()
            .putString(KEY_DAY, state.dayKey)
            .putInt(KEY_COUNT, state.interstitialsToday)
            .putLong(KEY_LAST_SHOWN_MS, state.lastInterstitialEpochMs)
            .putStringSet(KEY_LESSON_END_IDS, state.lessonEndShownLessonIds)
            .apply()
    }

    companion object {
        const val PREFS_NAME = "ad_frequency"
        private const val KEY_DAY = "day_key"
        private const val KEY_COUNT = "interstitials_today"
        private const val KEY_LAST_SHOWN_MS = "last_interstitial_epoch_ms"
        private const val KEY_LESSON_END_IDS = "lesson_end_shown_lesson_ids"

        /** Local calendar day key, e.g. "2026-12-16". */
        fun todayKey(): String = LocalDate.now().toString()
    }
}
