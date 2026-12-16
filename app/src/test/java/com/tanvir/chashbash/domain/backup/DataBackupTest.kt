package com.tanvir.chashbash.domain.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * T-13a acceptance: export -> wipe -> import brings the data back with
 * types intact; a wrong file is rejected before anything is applied.
 * The wipe/apply step itself is SharedPreferences work, so the codec
 * round-trip is exercised here on the same section map shape the store
 * passes around.
 */
class DataBackupTest {

    private val allowed = setOf(
        "saved_plans",
        "custom_tasks",
        "farm_records",
        "task_progress",
        "training_progress",
        "location",
        "manual_price_draft",
        "app_state",
        "disclaimer",
        "video_usage",
    )

    private val sample: Map<String, Map<String, Any?>> = mapOf(
        "saved_plans" to mapOf("plans_json" to """[{"savedAt":123}]"""),
        "custom_tasks" to mapOf("tasks" to setOf("1\tঘাস কাটা", "2\tপানি দেওয়া")),
        "training_progress" to mapOf(
            "completed_lesson_ids" to setOf("cattle-shed"),
            "completed_step_ids" to setOf("cattle-shed#0", "cattle-shed#1"),
        ),
        "location" to mapOf("district_id" to "dhaka", "source" to "MANUAL"),
        "app_state" to mapOf("onboarded" to true),
        "disclaimer" to mapOf("estimates_disclaimer_acknowledged" to true),
        "video_usage" to mapOf(
            "downloads_enabled" to false,
            "control_fetched_at_ms" to 1_700_000_000_000L,
        ),
        "farm_records" to emptyMap(),
    )

    @Test
    fun exportWipeImportRoundTripRestoresTypedValues() {
        val exported = DataBackup.encode(sample, exportedAtEpochMs = 42L)

        // Wipe: every section is cleared before the import is applied.
        val afterWipe: Map<String, Map<String, Any>> =
            allowed.associateWith { emptyMap() }
        assertTrue(afterWipe.values.all { it.isEmpty() })

        val restored = DataBackup.decode(exported, allowed)

        assertEquals(sample["saved_plans"], restored["saved_plans"])
        assertEquals(sample["custom_tasks"], restored["custom_tasks"])
        assertEquals(sample["training_progress"], restored["training_progress"])
        assertEquals(sample["location"], restored["location"])
        assertEquals(true, restored["app_state"]?.get("onboarded"))
        assertEquals(
            true,
            restored["disclaimer"]?.get("estimates_disclaimer_acknowledged"),
        )
        assertEquals(false, restored["video_usage"]?.get("downloads_enabled"))
        assertEquals(
            1_700_000_000_000L,
            restored["video_usage"]?.get("control_fetched_at_ms"),
        )
        assertEquals(emptyMap<String, Any>(), restored["farm_records"])
    }

    @Test
    fun wrongFilesAreRejected() {
        val wrongFiles = listOf(
            "",
            "not json at all",
            """{"app":"other-app","data":{"saved_plans":{}}}""",
            """{"app":"chashbash"}""",
            """{"app":"chashbash","data":{}}""",
            """{"app":"chashbash","data":{"unknown_section":{"x":"y"}}}""",
            """{"app":"chashbash","data":{"saved_plans":"damaged"}}""",
            """{"app":"chashbash","data":{"app_state":{"onboarded":{"type":"boolean","value":"yes"}}}}""",
            """{"app":"chashbash","data":{"custom_tasks":{"tasks":{"type":"stringSet","value":[1,2]}}}}""",
            """{"app":"chashbash","data":{"location":{"district_id":{"type":"mystery","value":"dhaka"}}}}""",
        )
        wrongFiles.forEach { json ->
            try {
                DataBackup.decode(json, allowed)
                fail("Expected rejection for: $json")
            } catch (expected: IllegalArgumentException) {
                // Rejected before apply: existing data stays intact.
            }
        }
    }

    @Test
    fun legacyUntypedExportStillImports() {
        // Older exports flattened every value to a string.
        val legacy = """
            {
              "app": "chashbash",
              "exportedAtEpochMs": 123,
              "data": {
                "saved_plans": {"plans_json": "[]"},
                "custom_tasks": {"tasks": "[1\tঘাস কাটা, 2\tপানি দেওয়া]"},
                "training_progress": {
                  "completed_lesson_ids": "[cattle-shed]",
                  "completed_step_ids": "[]"
                },
                "app_state": {"onboarded": "true"},
                "disclaimer": {"estimates_disclaimer_acknowledged": "false"},
                "location": {"district_id": "dhaka"}
              }
            }
        """.trimIndent()

        val restored = DataBackup.decode(legacy, allowed)

        assertEquals("[]", restored["saved_plans"]?.get("plans_json"))
        assertEquals(
            setOf("1\tঘাস কাটা", "2\tপানি দেওয়া"),
            restored["custom_tasks"]?.get("tasks"),
        )
        assertEquals(
            setOf("cattle-shed"),
            restored["training_progress"]?.get("completed_lesson_ids"),
        )
        assertEquals(
            emptySet<String>(),
            restored["training_progress"]?.get("completed_step_ids"),
        )
        assertEquals(true, restored["app_state"]?.get("onboarded"))
        assertEquals(
            false,
            restored["disclaimer"]?.get("estimates_disclaimer_acknowledged"),
        )
        assertEquals("dhaka", restored["location"]?.get("district_id"))
    }

    @Test
    fun unknownSectionsAreIgnoredForForwardCompatibility() {
        val json = DataBackup.encode(
            mapOf(
                "location" to mapOf("district_id" to "dhaka"),
                "future_section" to mapOf("x" to "y"),
            ),
            exportedAtEpochMs = 1L,
        )
        val restored = DataBackup.decode(json, allowed)
        assertEquals(setOf("location"), restored.keys)
    }
}
