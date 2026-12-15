package com.tanvir.chashbash.data

import android.content.Context
import com.tanvir.chashbash.domain.location.District
import com.tanvir.chashbash.domain.location.Districts

enum class LocationSource { MANUAL, AUTO }

/** Local-only selected district; works offline, no account needed. */
class LocationStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun selected(): District? = Districts.byId(prefs.getString(KEY_DISTRICT_ID, null))

    fun source(): LocationSource? =
        prefs.getString(KEY_SOURCE, null)?.let { runCatching { LocationSource.valueOf(it) }.getOrNull() }

    fun save(district: District, source: LocationSource) {
        prefs.edit()
            .putString(KEY_DISTRICT_ID, district.id)
            .putString(KEY_SOURCE, source.name)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "location"
        const val KEY_DISTRICT_ID = "district_id"
        const val KEY_SOURCE = "source"
    }
}
