package com.tanvir.chashbash.domain.training

import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class DiagramCatalogTest {

    @Test
    fun `no diagram yet returns null so placeholder shows`() {
        assertNull(DiagramCatalog.forLesson("shed"))
    }

    @Test
    fun `blank drawable name rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            LessonDiagram(lessonId = "shed", drawableName = "")
        }
    }
}
