package com.tanvir.chashbash.data

import android.content.Context

class DisclaimerStore(context: Context) {
    private val prefs = context.getSharedPreferences("disclaimer", Context.MODE_PRIVATE)

    fun acknowledged(): Boolean = prefs.getBoolean(KEY_ACKNOWLEDGED, false)

    fun acknowledge() {
        prefs.edit().putBoolean(KEY_ACKNOWLEDGED, true).apply()
    }

    private companion object {
        const val KEY_ACKNOWLEDGED = "estimates_disclaimer_acknowledged"
    }
}
