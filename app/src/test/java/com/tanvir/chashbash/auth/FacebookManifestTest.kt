package com.tanvir.chashbash.auth

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Facebook SDK is login-only: automatic app events, metadata and
 * product-improvement logging must stay off so no install/launch or
 * advertising-ID/device data goes to Meta. Manual init + LoginManager
 * (AuthRepository) are unaffected by these flags.
 */
class FacebookManifestTest {

    private fun manifestText(): String {
        var dir: File? = File("").absoluteFile
        while (dir != null) {
            val candidate = File(dir, "src/main/AndroidManifest.xml")
            if (candidate.isFile) return candidate.readText()
            val appCandidate = File(dir, "app/src/main/AndroidManifest.xml")
            if (appCandidate.isFile) return appCandidate.readText()
            dir = dir.parentFile
        }
        error("Could not locate AndroidManifest.xml from ${File("").absolutePath}")
    }

    @Test
    fun `facebook auto logging disabled, login pieces intact`() {
        val manifest = manifestText()
        listOf(
            "com.facebook.sdk.AutoLogAppEventsEnabled",
            "com.facebook.sdk.AutoLogMetaDataEnabled",
            "com.facebook.sdk.AutoLogProductImprovementEnabled",
            "com.facebook.sdk.AutoInitEnabled",
        ).forEach { name ->
            val pattern = Regex(
                """android:name="${Regex.escape(name)}"\s+android:value="false"""",
            )
            assertTrue("$name must be false", pattern.containsMatchIn(manifest))
        }
        // Login flow pieces remain: app id/token meta-data + activities.
        assertTrue(manifest.contains("com.facebook.sdk.ApplicationId"))
        assertTrue(manifest.contains("com.facebook.sdk.ClientToken"))
        assertTrue(manifest.contains("com.facebook.FacebookActivity"))
        assertTrue(manifest.contains("com.facebook.CustomTabActivity"))
    }
}
