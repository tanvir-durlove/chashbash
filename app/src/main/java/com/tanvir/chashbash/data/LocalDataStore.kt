package com.tanvir.chashbash.data

import android.content.Context

/**
 * Deletes every piece of user data stored on this phone: saved plans,
 * tasks, records, training progress, location, manual price draft and
 * onboarding state. Language preference is kept so the app stays readable
 * after deletion. Used by the in-app account/data deletion path
 * (Play account-deletion policy; see docs/privacy-policy-draft.md).
 */
object LocalDataStore {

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

    fun deleteAllUserData(context: Context) {
        USER_DATA_PREFS.forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE)
                .edit().clear().apply()
        }
    }
}
