package com.tanvir.chashbash.release

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Play Data Safety / declarations drafts assume the app itself requests
 * only coarse location + network. SDK-merged permissions (e.g. AD_ID
 * from the GMA SDK) are declared separately in Play Console; adding a
 * new app permission here must update those drafts in the same change.
 */
class PermissionsManifestTest {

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
    fun `app declares only coarse location and network permissions`() {
        val permissions = Regex("""<uses-permission\s+android:name="([^"]+)"""")
            .findAll(manifestText())
            .map { it.groupValues[1] }
            .toSet()
        assertEquals(
            setOf(
                "android.permission.ACCESS_COARSE_LOCATION",
                "android.permission.ACCESS_NETWORK_STATE",
                "android.permission.INTERNET",
            ),
            permissions,
        )
    }
}
