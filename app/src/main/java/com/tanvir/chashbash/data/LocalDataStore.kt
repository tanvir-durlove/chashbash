package com.tanvir.chashbash.data

import android.content.Context
import android.content.SharedPreferences
import com.tanvir.chashbash.domain.backup.DataBackup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Deletes every piece of user data stored on this phone: saved plans,
 * tasks, records, training progress, location, manual price draft and
 * onboarding state. Language preference is kept so the app stays readable
 * after deletion. Used by the in-app account/data deletion path
 * (Play account-deletion policy; see docs/privacy-policy-draft.md).
 *
 * Also owns the local backup export/import (T-13a): the same prefs files
 * are exported to one JSON string and can be restored from it.
 */
object LocalDataStore {

    /**
     * Bumped after every wipe or import. Screens key their in-memory lists
     * on this epoch so changed data appears/disappears immediately,
     * without an app restart (acceptance T-6a).
     */
    private val _dataEpoch = MutableStateFlow(0)
    val dataEpoch: StateFlow<Int> = _dataEpoch

    private val USER_DATA_PREFS = listOf(
        "saved_plans",
        "custom_tasks",
        "farm_records",
        "task_progress",
        "training_progress",
        "location",
        "manual_price_draft",
        "app_state",
        "disclaimer",
        // Video download usage/control state (T-17a): a wipe must reset
        // the kill-switch cache too, not just the user content.
        "video_usage",
        // Ad frequency-cap counters: a wipe resets them too.
        "ad_frequency",
    )

    /** Local backup/export: all user data as one typed JSON string. */
    fun exportJson(context: Context): String {
        val sections = USER_DATA_PREFS.associateWith { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).all
        }
        return DataBackup.encode(sections, System.currentTimeMillis())
    }

    /**
     * Parses and validates a backup file without changing anything.
     *
     * @throws IllegalArgumentException if [json] is not a valid backup;
     * existing data is untouched in that case.
     */
    fun decodeImport(json: String): Map<String, Map<String, Any>> =
        DataBackup.decode(json, USER_DATA_PREFS.toSet())

    /**
     * Restores a previously [decodeImport]-validated backup. Only the
     * sections present in the backup are overwritten; sections absent
     * from the file keep their current values. Callers must confirm with
     * the user before overwriting.
     *
     * @return true when every section was written.
     */
    fun applyImport(
        context: Context,
        sections: Map<String, Map<String, Any>>,
    ): Boolean {
        var allWritten = true
        sections.forEach { (name, values) ->
            if (name !in USER_DATA_PREFS) return@forEach
            val editor = context
                .getSharedPreferences(name, Context.MODE_PRIVATE)
                .edit()
                .clear()
            values.forEach { (key, value) -> editor.putTyped(key, value) }
            if (!editor.commit()) allWritten = false
        }
        if (allWritten) _dataEpoch.value += 1
        return allWritten
    }

    private fun SharedPreferences.Editor.putTyped(
        key: String,
        value: Any,
    ): SharedPreferences.Editor = when (value) {
        is String -> putString(key, value)
        is Boolean -> putBoolean(key, value)
        is Int -> putInt(key, value)
        is Long -> putLong(key, value)
        is Float -> putFloat(key, value)
        is Set<*> -> putStringSet(key, value.map { it.toString() }.toSet())
        else -> putString(key, value.toString())
    }

    fun deleteAllUserData(context: Context) {
        USER_DATA_PREFS.forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE)
                .edit().clear().apply()
        }
        _dataEpoch.value += 1
    }
}
