package com.tanvir.chashbash.domain.training

import java.io.File
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagramCatalogTest {

    @Test
    fun `no diagram yet returns null so section hides`() {
        assertNull(DiagramCatalog.forLesson("shed"))
    }

    @Test
    fun `blank drawable name rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            LessonDiagram(lessonId = "shed", drawableName = "")
        }
    }

    // T-14a: diagram drawables are resolved by name (getIdentifier), so
    // the release resource shrinker must be told to keep them. The name
    // prefix and the res/raw/keep.xml rule have to stay in agreement.
    @Test
    fun `drawable name without diagram prefix rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            LessonDiagram(lessonId = "shed", drawableName = "cattle_shed")
        }
    }

    @Test
    fun `every catalog diagram carries the kept prefix`() {
        DiagramCatalog.diagrams.forEach { diagram ->
            assertTrue(
                "${diagram.drawableName} lacks ${LessonDiagram.DRAWABLE_PREFIX}",
                diagram.drawableName.startsWith(LessonDiagram.DRAWABLE_PREFIX),
            )
        }
    }

    @Test
    fun `keep xml covers diagram drawables and web client id`() {
        var dir: File? = File("").absoluteFile
        var keep: File? = null
        while (dir != null && keep == null) {
            val candidate = File(dir, "src/main/res/raw/keep.xml")
            val appCandidate = File(dir, "app/src/main/res/raw/keep.xml")
            keep = when {
                candidate.isFile -> candidate
                appCandidate.isFile -> appCandidate
                else -> null
            }
            dir = dir.parentFile
        }
        val text = requireNotNull(keep) { "res/raw/keep.xml not found" }.readText()
        assertTrue(
            "keep.xml must keep @drawable/${LessonDiagram.DRAWABLE_PREFIX}*",
            text.contains("@drawable/${LessonDiagram.DRAWABLE_PREFIX}*"),
        )
        assertTrue(
            "keep.xml must keep the getIdentifier-resolved web client id",
            text.contains("@string/default_web_client_id"),
        )
    }
}
