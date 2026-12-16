package com.tanvir.chashbash.domain.backup

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Local backup codec (T-13a). Export writes every preference value with
 * its type, because SharedPreferences values are typed (Boolean,
 * Set<String>, ...) and restoring them as plain strings would crash the
 * typed getters. Decoding validates the whole file before anything is
 * applied, so a wrong or damaged file leaves existing data untouched.
 *
 * Backups written by older versions flattened every value to a string;
 * those still decode, with the known typed keys coerced back (best
 * effort for string sets, whose legacy form was "[a, b]").
 */
object DataBackup {

    const val APP_ID = "chashbash"
    const val FORMAT_VERSION = 2

    /** Typed value kinds stored in a backup file. */
    private const val TYPE_STRING = "string"
    private const val TYPE_BOOLEAN = "boolean"
    private const val TYPE_INT = "int"
    private const val TYPE_LONG = "long"
    private const val TYPE_FLOAT = "float"
    private const val TYPE_STRING_SET = "stringSet"

    /**
     * Keys whose legacy (untyped) string form must be coerced back to the
     * type the app reads, keyed by prefs-file name then preference key.
     */
    private val LEGACY_TYPED_KEYS: Map<String, Map<String, String>> = mapOf(
        "app_state" to mapOf("onboarded" to TYPE_BOOLEAN),
        "disclaimer" to mapOf("estimates_disclaimer_acknowledged" to TYPE_BOOLEAN),
        "custom_tasks" to mapOf("tasks" to TYPE_STRING_SET),
        "farm_records" to mapOf("records" to TYPE_STRING_SET),
        "task_progress" to mapOf("completed_task_ids" to TYPE_STRING_SET),
        "training_progress" to mapOf(
            "completed_lesson_ids" to TYPE_STRING_SET,
            "completed_step_ids" to TYPE_STRING_SET,
        ),
        "video_usage" to mapOf(
            "downloads_enabled" to TYPE_BOOLEAN,
            "control_fetched_at_ms" to TYPE_LONG,
        ),
    )

    fun encode(
        sections: Map<String, Map<String, Any?>>,
        exportedAtEpochMs: Long,
    ): String {
        val data = JSONObject()
        sections.forEach { (sectionName, values) ->
            val section = JSONObject()
            values.forEach { (key, value) ->
                if (value != null) section.put(key, encodeValue(value))
            }
            data.put(sectionName, section)
        }
        return JSONObject()
            .put("app", APP_ID)
            .put("formatVersion", FORMAT_VERSION)
            .put("exportedAtEpochMs", exportedAtEpochMs)
            .put("data", data)
            .toString(2)
    }

    private fun encodeValue(value: Any): JSONObject = when (value) {
        is String -> typed(TYPE_STRING, value)
        is Boolean -> typed(TYPE_BOOLEAN, value)
        is Int -> typed(TYPE_INT, value)
        is Long -> typed(TYPE_LONG, value)
        is Float -> typed(TYPE_FLOAT, value.toDouble())
        is Set<*> -> typed(
            TYPE_STRING_SET,
            JSONArray(value.map { it.toString() }.sorted()),
        )
        else -> typed(TYPE_STRING, value.toString())
    }

    private fun typed(type: String, value: Any): JSONObject =
        JSONObject().put("type", type).put("value", value)

    /**
     * Parses and fully validates a backup file. Only sections in
     * [allowedSections] are returned (unknown sections are ignored for
     * forward compatibility); at least one known section must be present.
     *
     * @throws IllegalArgumentException if the file is not a valid
     * Chashbash backup. Nothing is applied by this call.
     */
    fun decode(
        json: String,
        allowedSections: Set<String>,
    ): Map<String, Map<String, Any>> {
        val root = try {
            JSONObject(json)
        } catch (e: JSONException) {
            throw IllegalArgumentException("Not a JSON backup file", e)
        }
        if (root.optString("app") != APP_ID) {
            throw IllegalArgumentException("Not a Chashbash backup file")
        }
        val data = root.optJSONObject("data")
            ?: throw IllegalArgumentException("Backup file has no data section")

        val result = linkedMapOf<String, Map<String, Any>>()
        val sectionNames = data.keys()
        while (sectionNames.hasNext()) {
            val sectionName = sectionNames.next()
            if (sectionName !in allowedSections) continue
            val section = data.optJSONObject(sectionName)
                ?: throw IllegalArgumentException("Backup section '$sectionName' is damaged")
            val values = linkedMapOf<String, Any>()
            val keys = section.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                values[key] = decodeValue(sectionName, key, section.get(key))
            }
            result[sectionName] = values
        }
        if (result.isEmpty()) {
            throw IllegalArgumentException("Backup file contains no known data")
        }
        return result
    }

    private fun decodeValue(sectionName: String, key: String, raw: Any): Any {
        if (raw is JSONObject) {
            val type = raw.optString("type")
            if (!raw.has("value")) {
                throw IllegalArgumentException("Backup entry '$sectionName/$key' is damaged")
            }
            val value = raw.get("value")
            return when (type) {
                TYPE_STRING -> value as? String
                    ?: throw damaged(sectionName, key)
                TYPE_BOOLEAN -> value as? Boolean
                    ?: throw damaged(sectionName, key)
                TYPE_INT -> (value as? Number)?.toInt()
                    ?: throw damaged(sectionName, key)
                TYPE_LONG -> (value as? Number)?.toLong()
                    ?: throw damaged(sectionName, key)
                TYPE_FLOAT -> (value as? Number)?.toFloat()
                    ?: throw damaged(sectionName, key)
                TYPE_STRING_SET -> {
                    val array = value as? JSONArray
                        ?: throw damaged(sectionName, key)
                    (0 until array.length()).map { index ->
                        array.opt(index) as? String
                            ?: throw damaged(sectionName, key)
                    }.toSet()
                }
                else -> throw damaged(sectionName, key)
            }
        }
        // Legacy untyped value (older exports flattened everything).
        return when (raw) {
            is String -> coerceLegacy(sectionName, key, raw)
            is Boolean, is Number -> raw
            else -> throw damaged(sectionName, key)
        }
    }

    private fun coerceLegacy(sectionName: String, key: String, raw: String): Any =
        when (LEGACY_TYPED_KEYS[sectionName]?.get(key)) {
            TYPE_BOOLEAN -> raw.toBooleanStrictOrNull()
                ?: throw damaged(sectionName, key)
            TYPE_LONG -> raw.toLongOrNull()
                ?: throw damaged(sectionName, key)
            TYPE_STRING_SET -> parseLegacyStringSet(raw)
            else -> raw
        }

    /** Legacy sets were stored as "[a, b]" (Kotlin Set toString). */
    private fun parseLegacyStringSet(raw: String): Set<String> {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) {
            return if (trimmed.isEmpty()) emptySet() else setOf(trimmed)
        }
        val inner = trimmed.substring(1, trimmed.length - 1)
        if (inner.isBlank()) return emptySet()
        return inner.split(", ").toSet()
    }

    private fun damaged(sectionName: String, key: String): IllegalArgumentException =
        IllegalArgumentException("Backup entry '$sectionName/$key' is damaged")
}
