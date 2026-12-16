package com.tanvir.chashbash.release

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Release-readiness invariants (docs/release-checklist.md):
 * - Play target API requirement: new apps/updates must target API 36+
 *   (since 31 Aug 2026); we target 37.
 * - Release is R8-minified, resource-shrunk, non-debuggable.
 * - Release signing comes only from environment variables; no keystore
 *   or password is committed, and unsigned release stays the default.
 * - AAB language splits stay off so the in-app Bangla/English switcher
 *   always has both languages on device.
 */
class ReleaseConfigTest {

    private fun buildFileText(): String {
        var dir: File? = File("").absoluteFile
        while (dir != null) {
            val candidate = File(dir, "build.gradle.kts")
            if (candidate.isFile && candidate.readText().contains("applicationId")) {
                return candidate.readText()
            }
            val appCandidate = File(dir, "app/build.gradle.kts")
            if (appCandidate.isFile) return appCandidate.readText()
            dir = dir.parentFile
        }
        error("Could not locate app/build.gradle.kts from ${File("").absolutePath}")
    }

    @Test
    fun `target sdk meets play requirement and version is set`() {
        val build = buildFileText()
        val target = Regex("""targetSdk\s*=\s*(\d+)""").find(build)
            ?.groupValues?.get(1)?.toInt()
        assertTrue("targetSdk must be >= 36 for Play", (target ?: 0) >= 36)
        assertTrue(Regex("""versionCode\s*=\s*[1-9]\d*""").containsMatchIn(build))
        assertTrue(Regex("""versionName\s*=\s*"\d+\.\d+\.\d+"""").containsMatchIn(build))
    }

    @Test
    fun `release build is minified shrunk and not debuggable`() {
        val build = buildFileText()
        assertTrue(build.contains("isMinifyEnabled = true"))
        assertTrue(build.contains("isShrinkResources = true"))
        assertTrue(build.contains("isDebuggable = false"))
        assertTrue(build.contains("proguard-android-optimize.txt"))
    }

    @Test
    fun `release signing is env only with no committed secret`() {
        val build = buildFileText()
        listOf(
            "CHASHBASH_RELEASE_KEYSTORE",
            "CHASHBASH_RELEASE_STORE_PASSWORD",
            "CHASHBASH_RELEASE_KEY_ALIAS",
            "CHASHBASH_RELEASE_KEY_PASSWORD",
        ).forEach { env ->
            assertTrue("$env must be read from environment", build.contains(env))
        }
        // The only literal passwords allowed are the standard Android
        // debug credentials; anything else would be a committed secret.
        val literals = Regex("""(?:storePassword|keyPassword)\s*=\s*"([^"]*)"""")
            .findAll(build).map { it.groupValues[1] }.toList()
        assertTrue(
            "unexpected literal signing password: $literals",
            literals.all { it == "android" },
        )
    }

    @Test
    fun `aab language split disabled for in-app language switcher`() {
        val build = buildFileText()
        assertTrue(
            Regex("""language\s*\{\s*enableSplit\s*=\s*false""")
                .containsMatchIn(build),
        )
    }
}
