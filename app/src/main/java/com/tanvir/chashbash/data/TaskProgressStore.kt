package com.tanvir.chashbash.data

import android.content.Context

/** Local-only task checklist progress; works offline, no account needed. */
class TaskProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun completedTaskIds(): Set<String> =
        prefs.getStringSet(KEY_COMPLETED, emptySet())?.toSet() ?: emptySet()

    fun setCompleted(taskId: String, completed: Boolean) {
        val updated = completedTaskIds().toMutableSet()
        if (completed) updated.add(taskId) else updated.remove(taskId)
        prefs.edit().putStringSet(KEY_COMPLETED, updated).apply()
    }

    private companion object {
        const val PREFS_NAME = "task_progress"
        const val KEY_COMPLETED = "completed_task_ids"
    }
}
