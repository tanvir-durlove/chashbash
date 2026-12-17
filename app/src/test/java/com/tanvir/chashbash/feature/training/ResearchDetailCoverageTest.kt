package com.tanvir.chashbash.feature.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Coverage guard for the research-detail rule: every video topic's
 * research findings also live in the matching lesson text (with
 * source/date/confidence), so the information is available without
 * watching the video. All 24 lessons (6 per track) must carry detail
 * for every step; a new lesson or step without detail fails here.
 */
class ResearchDetailCoverageTest {

    @Test
    fun `all 24 lessons across four tracks`() {
        assertEquals(24, lessons.size)
        LessonTrack.entries.forEach { track ->
            assertEquals(
                "track $track",
                6,
                lessons.count { it.track == track },
            )
        }
    }

    @Test
    fun `every lesson has research detail and a source line`() {
        lessons.forEach { lesson ->
            assertTrue("${lesson.id} detailRes empty", lesson.detailRes.isNotEmpty())
            assertNotNull("${lesson.id} detailSourceRes missing", lesson.detailSourceRes)
            assertTrue(
                "${lesson.id} source line not in detailRes",
                lesson.detailSourceRes in lesson.detailRes,
            )
            assertEquals(
                "${lesson.id} duplicate detail entries",
                lesson.detailRes.size,
                lesson.detailRes.toSet().size,
            )
        }
    }

    @Test
    fun `every step of every lesson has research detail`() {
        lessons.forEach { lesson ->
            assertEquals(
                "${lesson.id} stepDetailRes must cover every step",
                lesson.stepRes.indices.toSet(),
                lesson.stepDetailRes.keys,
            )
            lesson.stepDetailRes.forEach { (stepIndex, detail) ->
                assertTrue(
                    "${lesson.id} step $stepIndex detail empty",
                    detail.isNotEmpty(),
                )
                assertTrue(
                    "${lesson.id} step $stepIndex detail not in lesson detailRes",
                    lesson.detailRes.containsAll(detail),
                )
            }
        }
    }
}
