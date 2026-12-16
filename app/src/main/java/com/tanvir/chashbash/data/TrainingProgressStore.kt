package com.tanvir.chashbash.data

import android.content.Context

/**
 * Local-only training progress (SharedPreferences). Works offline and
 * without an account; Firebase sync will layer on top later.
 */
class TrainingProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun completedLessonIds(): Set<String> =
        prefs.getStringSet(KEY_COMPLETED, emptySet())?.toSet() ?: emptySet()

    fun setCompleted(lessonId: String, completed: Boolean) {
        val updated = completedLessonIds().toMutableSet()
        if (completed) updated.add(lessonId) else updated.remove(lessonId)
        prefs.edit().putStringSet(KEY_COMPLETED, updated).apply()
    }

    /** Per-step progress: ids are "<lessonId>#<stepIndex>". */
    fun completedStepIds(): Set<String> =
        prefs.getStringSet(KEY_COMPLETED_STEPS, emptySet())?.toSet() ?: emptySet()

    fun setStepCompleted(stepId: String, completed: Boolean) {
        val updated = completedStepIds().toMutableSet()
        if (completed) updated.add(stepId) else updated.remove(stepId)
        prefs.edit().putStringSet(KEY_COMPLETED_STEPS, updated).apply()
    }

    private companion object {
        const val PREFS_NAME = "training_progress"
        const val KEY_COMPLETED = "completed_lesson_ids"
        const val KEY_COMPLETED_STEPS = "completed_step_ids"
    }
}
