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
        assertEquals("১৮–১৯ সপ্তাহ", measurementHighlight("১৮–১৯ সপ্তাহ থেকে ডিম শুরু হয়"))
        assertEquals("৫–৫.৫ ফুট", measurementHighlight("লম্বায় ৫–৫.৫ ফুট, চওড়ায় ৩.৫–৪ ফুট"))
        assertNull(measurementHighlight("পরিষ্কার পানি দিন।"))
    }

    @Test
    fun `measurement highlight ignores bare numbers that are not measurements`() {
        // Minor 5: the hero must not headline a count, a step number or
        // a year just because it is the first number in the text.
        assertNull(measurementHighlight("৫ গরুর শেডের জায়গা মেপে দেখুন।"))
        assertNull(measurementHighlight("ধাপ ২: পরিষ্কার পানি দিন।"))
        assertNull(measurementHighlight("উৎস যাচাই ২০২৬-১২-১৫; আস্থা মাঝারি।"))
        assertNull(measurementHighlight("Step 3 of 6: keep the floor dry."))
        // A real measurement later in the text still wins over an
        // earlier bare number.
        assertEquals(
            "১১–১৪ ফুট",
            measurementHighlight("৫ গরুর শেড প্রায় ১৮–২০ × ১১–১৪ ফুট।"),
        )
        assertEquals(
            "১৪ দিন",
            measurementHighlight("২টি নতুন ছাগল ১৪ দিন আলাদা রাখুন।"),
        )
    }

    @Test
    fun `research detail follows the step, full list at check stage`() {
        // Minor 4: each shed step carries its own research basis with
        // the source line; the check stage shows the full detail list.
        val shed = lessons.first { it.id == "shed" }
        shed.stepRes.indices.forEach { stepIndex ->
            val detail = researchDetailForStage(shed, stepIndex)
            assertTrue("step $stepIndex has no research detail", detail.isNotEmpty())
            assertEquals(shed.detailSourceRes, detail.last())
            assertEquals(detail.size, detail.toSet().size)
            assertTrue(shed.detailRes.containsAll(detail))
        }
        assertEquals(shed.detailRes, researchDetailForStage(shed, shed.stepRes.size))
        // Per-step slices stay small (one step, one screen).
        shed.stepRes.indices.forEach { stepIndex ->
            assertTrue(researchDetailForStage(shed, stepIndex).size <= 3)
        }
    }

    @Test
    fun `lessons without research detail show no section`() {
        lessons.filter { it.detailRes.isEmpty() }.forEach { lesson ->
            lesson.stepRes.indices.forEach { stepIndex ->
                assertTrue(researchDetailForStage(lesson, stepIndex).isEmpty())
            }
            assertTrue(researchDetailForStage(lesson, lesson.stepRes.size).isEmpty())
        }
        // Step-detail mapping never points outside the lesson.
        lessons.forEach { lesson ->
            lesson.stepDetailRes.keys.forEach { stepIndex ->
                assertTrue(stepIndex in lesson.stepRes.indices)
            }
        }
    }

    @Test
    fun `lesson after follows path order and ends at null`() {
        assertEquals(lessons[1].id, lessonAfter(lessons, lessons.first())?.id)
        assertNull(lessonAfter(lessons, lessons.last()))
    }
}
