package com.tanvir.chashbash.data

import android.content.Context
import android.content.res.Configuration
import com.tanvir.chashbash.domain.i18n.AppLanguage
import java.util.Locale

/** Local-only language preference; works offline, no account needed. */
class LanguageStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun selected(): AppLanguage = AppLanguage.fromTag(prefs.getString(KEY_TAG, null))

    fun save(language: AppLanguage) {
        prefs.edit().putString(KEY_TAG, language.tag).apply()
    }

    companion object {
        private const val PREFS_NAME = "language"
        private const val KEY_TAG = "language_tag"

        /** Wraps [base] so string resources resolve in the chosen language. */
        fun wrap(base: Context): Context {
            val language = LanguageStore(base).selected()
            val locale = Locale.forLanguageTag(language.tag)
            Locale.setDefault(locale)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            return base.createConfigurationContext(config)
        }
    }
}
