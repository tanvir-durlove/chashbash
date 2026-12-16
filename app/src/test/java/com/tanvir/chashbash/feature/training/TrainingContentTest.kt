package com.tanvir.chashbash.feature.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingContentTest {

    @Test
    fun `lesson ids are unique`() {
        assertEquals(lessons.size, lessons.map { it.id }.toSet().size)
    }

    @Test
    fun `every lesson has small steps and a check task`() {
        lessons.forEach { lesson ->
            assertTrue(lesson.stepRes.isNotEmpty())
            assertTrue(lessonChecks.containsKey(lesson.id))
        }
    }

    @Test
    fun `cattle shed lesson carries research detail text`() {
        // Rule: video research findings also live in lesson text, so the
        // information is available without watching the video.
        val shed = lessons.first { it.id == "shed" }
        assertTrue(shed.detailRes.size >= 8)
    }
}
