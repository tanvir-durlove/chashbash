package com.tanvir.chashbash.data

import android.content.Context

/**
 * The user's own local price entries, kept on device so they survive
 * offline periods, app restarts and data refreshes. Never overwritten
 * by seed/research data.
 */
class ManualPriceDraftStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun cowPriceText(): String = prefs.getString(KEY_COW, "") ?: ""
    fun feedText(): String = prefs.getString(KEY_FEED, "") ?: ""

    fun save(cowPriceText: String, feedText: String) {
        prefs.edit()
            .putString(KEY_COW, cowPriceText)
            .putString(KEY_FEED, feedText)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "manual_price_draft"
        const val KEY_COW = "cow_price"
        const val KEY_FEED = "feed"
    }
}
