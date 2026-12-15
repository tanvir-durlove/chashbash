package com.tanvir.chashbash.data

import android.content.Context
import java.util.UUID

data class CustomTask(val id: String, val title: String)

/** User-added tasks, stored locally; completion lives in [TaskProgressStore]. */
class CustomTaskStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<CustomTask> =
        (prefs.getStringSet(KEY_TASKS, emptySet()) ?: emptySet())
            .mapNotNull { entry ->
                val sep = entry.indexOf('\t')
                if (sep <= 0) null else CustomTask(entry.substring(0, sep), entry.substring(sep + 1))
            }
            .sortedBy { it.title }

    fun add(title: String): CustomTask? {
        val clean = title.replace('\t', ' ').trim()
        if (clean.isEmpty()) return null
        val task = CustomTask("custom_${UUID.randomUUID()}", clean)
        save(load() + task)
        return task
    }

    fun remove(taskId: String) {
        save(load().filterNot { it.id == taskId })
    }

    private fun save(tasks: List<CustomTask>) {
        prefs.edit()
            .putStringSet(KEY_TASKS, tasks.map { "${it.id}\t${it.title}" }.toSet())
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "custom_tasks"
        const val KEY_TASKS = "tasks"
    }
}
