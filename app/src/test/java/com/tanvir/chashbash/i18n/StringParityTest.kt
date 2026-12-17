package com.tanvir.chashbash.i18n

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * CI guard (T-2a): Bangla default (values), values-bn and values-en must
 * carry the exact same translatable resources — not only `<string>` keys
 * but also `<plurals>` (same quantities) and `<string-array>` (same item
 * count) — with no duplicate keys in any folder and matching format
 * arguments (%1$s, %2$d, …) per resource, so a translation can never
 * crash or garble a formatted string. Attribute order does not matter.
 * Non-translatable config strings (translatable="false", e.g. Facebook
 * app id) live only in values and are excluded from parity.
 */
class StringParityTest {

    /** One parsed resource: identity plus its format-argument signature. */
    data class Entry(
        val type: String,
        val name: String,
        val translatable: Boolean,
        /** For string: its args. For plurals/array: per-item args joined. */
        val formatSignature: String,
        /** Plurals quantities in order; empty for other types. */
        val quantities: List<String>,
        /** Item count for plurals/string-array; 1 for string. */
        val itemCount: Int,
    ) {
        val key: String get() = "$type/$name"
    }

    companion object {
        // Longest alternative first and a lookahead instead of \b, so
        // <string-array> is never misread as <string> ("g-" is a boundary).
        private val entryPattern = Regex(
            """<(string-array|plurals|string)(?=[\s>])([^>]*?)(?:/>|>(.*?)</\1>)""",
            RegexOption.DOT_MATCHES_ALL,
        )
        private val itemPattern = Regex(
            """<item\b([^>]*?)(?:/>|>(.*?)</item>)""",
            RegexOption.DOT_MATCHES_ALL,
        )
        // %1$s, %2$d, %.1f, %s … but not literal %% and not a bare percent
        // in prose ("70% of cost"): no space flag, conversion must follow
        // the flags/width directly.
        private val formatPattern = Regex(
            """%(?:(\d+)\$)?[-#+0,(]*\d*(?:\.\d+)?([a-zA-Z])""",
        )

        private fun attribute(attrs: String, name: String): String? =
            Regex("""\b$name\s*=\s*"([^"]*)"""").find(attrs)?.groupValues?.get(1)

        /**
         * Format arguments of [text] as "position:conversion" pairs.
         * Non-positional args take their sequence position, so "%s %d"
         * and "%1$s %2$d" compare equal. Literal %% is ignored.
         */
        fun formatArgs(text: String): List<String> {
            var sequence = 0
            return formatPattern.findAll(text.replace("%%", ""))
                .map { match ->
                    sequence += 1
                    val position = match.groupValues[1].ifEmpty { sequence.toString() }
                    "$position:${match.groupValues[2]}"
                }
                .toList()
        }

        /** Parses every string/plurals/string-array entry in [xml]. */
        fun parseEntries(xml: String): List<Entry> =
            entryPattern.findAll(xml).mapNotNull { match ->
                val type = match.groupValues[1]
                val attrs = match.groupValues[2]
                val body = match.groupValues[3]
                val name = attribute(attrs, "name") ?: return@mapNotNull null
                val translatable = attribute(attrs, "translatable") != "false"
                // formatted="false" text is never run through Formatter.
                val formatted = attribute(attrs, "formatted") != "false"
                fun signature(text: String): String =
                    if (formatted) formatArgs(text).joinToString(",") else ""
                if (type == "string") {
                    Entry(type, name, translatable, signature(body), emptyList(), 1)
                } else {
                    val items = itemPattern.findAll(body).toList()
                    Entry(
                        type, name, translatable,
                        items.joinToString("|") { signature(it.groupValues[2]) },
                        items.mapNotNull { attribute(it.groupValues[1], "quantity") },
                        items.size,
                    )
                }
            }.toList()

        /** Keys appearing more than once (the old set-based test hid these). */
        fun duplicateKeys(entries: List<Entry>): Set<String> =
            entries.groupingBy { it.key }.eachCount()
                .filterValues { it > 1 }.keys
    }

    private fun resDir(): File {
        var dir: File? = File("").absoluteFile
        while (dir != null) {
            val candidate = File(dir, "src/main/res")
            if (candidate.isDirectory) return candidate
            val appCandidate = File(dir, "app/src/main/res")
            if (appCandidate.isDirectory) return appCandidate
            dir = dir.parentFile
        }
        error("Could not locate src/main/res from ${File("").absolutePath}")
    }

    private fun entries(folder: String): List<Entry> {
        val dir = File(resDir(), folder)
        assertTrue("Missing res folder: $folder", dir.isDirectory)
        return dir.listFiles { file -> file.extension == "xml" }
            .orEmpty()
            .flatMap { file -> parseEntries(file.readText()) }
            .filter { it.translatable }
    }

    @Test
    fun `values values-bn and values-en resources match`() {
        val folders = listOf("values", "values-bn", "values-en")
        val byFolder = folders.associateWith { entries(it) }

        // No duplicate keys anywhere (a duplicate silently shadows).
        byFolder.forEach { (folder, list) ->
            assertEquals(
                "Duplicate resource keys in $folder",
                emptySet<String>(),
                duplicateKeys(list),
            )
        }

        val base = byFolder.getValue("values").associateBy { it.key }
        assertTrue("No strings found in values", base.isNotEmpty())
        for (folder in listOf("values-bn", "values-en")) {
            val other = byFolder.getValue(folder).associateBy { it.key }
            assertEquals(
                "values vs $folder keys differ: " +
                    "only-in-values=${base.keys - other.keys}, " +
                    "only-in-$folder=${other.keys - base.keys}",
                base.keys,
                other.keys,
            )
            // Same format arguments, plurals quantities and item counts.
            base.forEach { (key, entry) ->
                val translated = other.getValue(key)
                assertEquals(
                    "Format arguments differ for $key in $folder",
                    entry.formatSignature,
                    translated.formatSignature,
                )
                assertEquals(
                    "Plurals quantities differ for $key in $folder",
                    entry.quantities,
                    translated.quantities,
                )
                assertEquals(
                    "Item count differs for $key in $folder",
                    entry.itemCount,
                    translated.itemCount,
                )
            }
        }
    }

    // --- Parser guards: the shapes the old regex missed (T-2a) ---

    @Test
    fun `parser reads plurals quantities and per-item format args`() {
        val entries = parseEntries(
            """
            <resources>
                <plurals name="cow_count">
                    <item quantity="one">%1${'$'}dটি গরু</item>
                    <item quantity="other">%1${'$'}dটি গরু</item>
                </plurals>
            </resources>
            """.trimIndent(),
        )
        assertEquals(1, entries.size)
        assertEquals("plurals/cow_count", entries[0].key)
        assertEquals(listOf("one", "other"), entries[0].quantities)
        assertEquals("1:d|1:d", entries[0].formatSignature)
        assertEquals(2, entries[0].itemCount)
    }

    @Test
    fun `parser reads string-array and attribute order does not matter`() {
        val entries = parseEntries(
            """
            <resources>
                <string-array name="seasons">
                    <item>বোরো</item>
                    <item>আমন %1${'$'}s</item>
                </string-array>
                <string translatable="false" name="config_id">123</string>
                <string name="greeting">হ্যালো %1${'$'}s, %2${'$'}dটি</string>
            </resources>
            """.trimIndent(),
        )
        assertEquals(3, entries.size)
        assertEquals(2, entries[0].itemCount)
        assertEquals("|1:s", entries[0].formatSignature)
        assertTrue(!entries[1].translatable)
        assertEquals("1:s,2:d", entries[2].formatSignature)
    }

    @Test
    fun `duplicate keys are detected`() {
        val entries = parseEntries(
            """
            <resources>
                <string name="a">এক</string>
                <string name="a">দুই</string>
                <string name="b">তিন</string>
            </resources>
            """.trimIndent(),
        )
        assertEquals(setOf("string/a"), duplicateKeys(entries))
    }

    @Test
    fun `no formatted string has multiple bare percents`() {
        // AAPT2/lint StringFormatInvalid (error): two bare % in one
        // formatted string reads as multiple non-positional
        // substitutions and fails the build (PR #55). Prose percents
        // must carry formatted="false".
        val barePercent = Regex("""%(?![0-9]+\$|%)""")
        for (folder in listOf("values", "values-bn", "values-en")) {
            val dir = File(resDir(), folder)
            dir.listFiles { file -> file.extension == "xml" }.orEmpty()
                .forEach { file ->
                    entryPattern.findAll(file.readText()).forEach { match ->
                        if (match.groupValues[1] != "string") return@forEach
                        val attrs = match.groupValues[2]
                        if (attribute(attrs, "formatted") == "false") return@forEach
                        val count = barePercent.findAll(match.groupValues[3]).count()
                        assertTrue(
                            "Multiple bare % in ${attribute(attrs, "name")} " +
                                "($folder) — add formatted=\"false\"",
                            count < 2,
                        )
                    }
                }
        }
    }

    @Test
    fun `format args ignore literal percent and normalize positions`() {
        assertEquals(listOf("1:d"), formatArgs("%1${'$'}d%%"))
        assertEquals(formatArgs("%s %d"), formatArgs("%1${'$'}s %2${'$'}d"))
        // A bare percent in prose is not a format argument.
        assertEquals(emptyList<String>(), formatArgs("feed is about 70% of cost"))
        assertEquals(emptyList<String>(), formatArgs("কোনো আর্গুমেন্ট নেই"))
    }
}
