package com.tanvir.chashbash.i18n

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * CI guard: Bangla default (values), values-bn and values-en must carry the
 * exact same translatable string keys. Non-translatable config strings
 * (translatable="false", e.g. Facebook app id) live only in values.
 */
class StringParityTest {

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

    private fun translatableKeys(folder: String): Set<String> {
        val dir = File(resDir(), folder)
        assertTrue("Missing res folder: $folder", dir.isDirectory)
        val pattern = Regex("""<string\s+name="([^"]+)"([^>]*)>""")
        return dir.listFiles { file -> file.extension == "xml" }
            .orEmpty()
            .flatMap { file ->
                pattern.findAll(file.readText())
                    .filter { !it.groupValues[2].contains("translatable=\"false\"") }
                    .map { it.groupValues[1] }
                    .toList()
            }
            .toSet()
    }

    @Test
    fun `values values-bn and values-en string keys match`() {
        val values = translatableKeys("values")
        val bn = translatableKeys("values-bn")
        val en = translatableKeys("values-en")
        assertTrue("No strings found in values", values.isNotEmpty())
        assertEquals(
            "values vs values-bn differ: only-in-values=${values - bn}, " +
                "only-in-values-bn=${bn - values}",
            values,
            bn,
        )
        assertEquals(
            "values vs values-en differ: only-in-values=${values - en}, " +
                "only-in-values-en=${en - values}",
            values,
            en,
        )
    }
}
