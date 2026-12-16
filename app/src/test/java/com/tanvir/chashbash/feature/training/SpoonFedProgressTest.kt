package com.tanvir.chashbash.feature.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Spoon-fed lesson UI acceptance (Testing criteria): next-incomplete-step
 * selection, per-lesson dot progress, and check-stage coverage.
 */
class SpoonFedProgressTest {

    @Test
    fun `hero starts at the very first step`() {
        val next = nextLearning(lessons, emptySet(), emptySet())
        assertEquals(lessons.first().id, next?.lesson?.id)
        assertEquals(0, next?.stepIndex)
        assertFalse(next?.isCheck ?: true)
    }

    @Test
    fun `hero advances to the next incomplete step`() {
        val first = lessons.first()
        val done = setOf(stepId(first.id, 0), stepId(first.id, 1))
        val next = nextLearning(lessons, done, emptySet())
        assertEquals(first.id, next?.lesson?.id)
        assertEquals(2, next?.stepIndex)
    }

    @Test
    fun `hero points at the check once all steps are done`() {
        val first = lessons.first()
        val done = first.stepRes.indices.map { stepId(first.id, it) }.toSet()
        val next = nextLearning(lessons, done, emptySet())
        assertEquals(first.id, next?.lesson?.id)
        assertTrue(next?.isCheck ?: false)
    }

    @Test
    fun `hero moves to the next lesson after the check is done`() {
        val first = lessons.first()
        val done = first.stepRes.indices.map { stepId(first.id, it) }.toSet()
        val next = nextLearning(lessons, done, setOf(first.id))
        assertEquals(lessons[1].id, next?.lesson?.id)
        assertEquals(0, next?.stepIndex)
    }

    @Test
    fun `hero is null when everything is complete`() {
        val allSteps = lessons.flatMap { lesson ->
            lesson.stepRes.indices.map { stepId(lesson.id, it) }
        }.toSet()
        val allLessons = lessons.map { it.id }.toSet()
        assertNull(nextLearning(lessons, allSteps, allLessons))
    }

    @Test
    fun `dot progress matches per-step completion`() {
        val lesson = lessons.first { it.stepRes.size == 3 }
        assertEquals(
            listOf(true, true, false),
            lessonDotStates(lesson, setOf(stepId(lesson.id, 0), stepId(lesson.id, 1))),
        )
        assertEquals(
            listOf(false, false, false),
            lessonDotStates(lesson, emptySet()),
        )
    }

    @Test
    fun `lesson resumes at first incomplete step, completed at check`() {
        val lesson = lessons.first { it.stepRes.size == 3 }
        assertEquals(1, lessonResumeIndex(lesson, setOf(stepId(lesson.id, 0)), emptySet()))
        assertEquals(
            3,
            lessonResumeIndex(
                lesson,
                lesson.stepRes.indices.map { stepId(lesson.id, it) }.toSet(),
                emptySet(),
            ),
        )
        assertEquals(3, lessonResumeIndex(lesson, emptySet(), setOf(lesson.id)))
    }

    @Test
    fun `every lesson has a check task for the check stage`() {
        lessons.forEach { lesson ->
            assertTrue("missing check for ${lesson.id}", lessonChecks.containsKey(lesson.id))
        }
    }

    @Test
    fun `measurement highlight extracts ranges and percents`() {
        assertEquals("৩.৫–৪.৫ ফুট", measurementHighlight("মাটি থেকে ৩.৫–৪.৫ ফুট উঁচু মাচা বানান"))
        assertEquals("৭০%", measurementHighlight("খাবারই খরচের প্রায় ৭০%।"))
        assertEquals("14 days", measurementHighlight("Keep separate for 14 days."))
        assertNull(measurementHighlight("পরিষ্কার পানি দিন।"))
    }

    @Test
    fun `lesson after follows path order and ends at null`() {
        assertEquals(lessons[1].id, lessonAfter(lessons, lessons.first())?.id)
        assertNull(lessonAfter(lessons, lessons.last()))
    }
}
