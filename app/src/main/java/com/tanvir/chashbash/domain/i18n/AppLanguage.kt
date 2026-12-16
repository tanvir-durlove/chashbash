package com.tanvir.chashbash.domain.i18n

/**
 * In-app language choice. Bangla is the product default (Tanvir's decision);
 * English is an explicit user option, never inferred from the device locale.
 * [tag] matches the resource folders: values-bn / values-en.
 */
enum class AppLanguage(val tag: String) {
    BANGLA("bn"),
    ENGLISH("en"),
    ;

    companion object {
        val DEFAULT: AppLanguage = BANGLA

        /** Unknown or missing stored values fall back to the Bangla default. */
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: DEFAULT
    }
}
