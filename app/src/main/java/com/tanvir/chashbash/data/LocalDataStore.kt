package com.tanvir.chashbash.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject

/**
 * Deletes every piece of user data stored on this phone: saved plans,
 * tasks, records, training progress, location, manual price draft and
 * onboarding state. Language preference is kept so the app stays readable
 * after deletion. Used by the in-app account/data deletion path
 * (Play account-deletion policy; see docs/privacy-policy-draft.md).
 */
object LocalDataStore {

    /**
     * Bumped after every wipe. Screens key their in-memory lists on this
     * epoch so wiped data disappears immediately, without an app restart
     * (acceptance T-6a).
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
    )

    /**
     * Local backup/export: all user data as one JSON string the user can
     * share/save anywhere. No account or server involved.
     */
    fun exportJson(context: Context): String {
        val root = JSONObject()
        root.put("app", "chashbash")
        root.put("exportedAtEpochMs", System.currentTimeMillis())
        val data = JSONObject()
        USER_DATA_PREFS.forEach { name ->
            val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
            val section = JSONObject()
            prefs.all.forEach { (key, value) -> section.put(key, value?.toString()) }
            data.put(name, section)
        }
        root.put("data", data)
        return root.toString(2)
    }

    fun deleteAllUserData(context: Context) {
        USER_DATA_PREFS.forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE)
                .edit().clear().apply()
        }
        _dataEpoch.value += 1
    }
}
