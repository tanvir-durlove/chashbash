package com.tanvir.chashbash.feature.training

/**
 * Pure spoon-fed progress logic (Tanvir, 2026-12-15): one small step at a
 * time, "গুলিয়ে খাওয়ানোর মতো". Kept free of Compose/Android so the
 * next-step selection and dot progress are unit-tested in CI.
 *
 * A lesson is a sequence of steps followed by one check task. The check
 * stage is represented as step index == step count. A lesson counts as
 * completed once its check is done (stored in completedLessonIds);
 * per-step completion is stored as "<lessonId>#<stepIndex>".
 */
internal fun stepId(lessonId: String, stepIndex: Int): String = "$lessonId#$stepIndex"

/** Index of the first unfinished step, or null when every step is done. */
internal fun firstIncompleteStepIndex(lesson: Lesson, completedSteps: Set<String>): Int? =
    lesson.stepRes.indices.firstOrNull { stepId(lesson.id, it) !in completedSteps }

/** Per-step dot progress for a lesson card: true = filled dot. */
internal fun lessonDotStates(lesson: Lesson, completedSteps: Set<String>): List<Boolean> =
    lesson.stepRes.indices.map { stepId(lesson.id, it) in completedSteps }

internal fun isLessonDone(lesson: Lesson, completedLessons: Set<String>): Boolean =
    lesson.id in completedLessons

/**
 * Where the learner should continue inside one lesson: the first
 * unfinished step, or the check stage (index == step count) when all
 * steps are done. Completed lessons reopen at the check stage so the
 * check task and research detail stay reviewable.
 */
internal fun lessonResumeIndex(
    lesson: Lesson,
    completedSteps: Set<String>,
    completedLessons: Set<String>,
): Int {
    if (isLessonDone(lesson, completedLessons)) return lesson.stepRes.size
    return firstIncompleteStepIndex(lesson, completedSteps) ?: lesson.stepRes.size
}

/** The single next thing to learn, shown in the "আজকের ধাপ" hero. */
internal data class NextLearning(val lesson: Lesson, val stepIndex: Int) {
    /** True when the next thing is the lesson's closing check task. */
    val isCheck: Boolean get() = stepIndex >= lesson.stepRes.size
}

/**
 * Overall next incomplete step across all tracks, in path order. This is
 * the one consistent hero behaviour regardless of which track the user
 * is browsing. Null when every lesson (steps + check) is complete.
 */
internal fun nextLearning(
    allLessons: List<Lesson>,
    completedSteps: Set<String>,
    completedLessons: Set<String>,
): NextLearning? {
    for (lesson in allLessons) {
        if (isLessonDone(lesson, completedLessons)) continue
        val step = firstIncompleteStepIndex(lesson, completedSteps)
        return NextLearning(lesson, step ?: lesson.stepRes.size)
    }
    return null
}

/** The lesson after [lesson] in path order, or null at the end. */
internal fun lessonAfter(allLessons: List<Lesson>, lesson: Lesson): Lesson? {
    val index = allLessons.indexOfFirst { it.id == lesson.id }
    return if (index in 0 until allLessons.lastIndex) allLessons[index + 1] else null
}

/**
 * Research detail to show on one stage of a lesson (Minor 4): each step
 * screen carries that step's own research basis ([Lesson.stepDetailRes])
 * instead of everything being piled onto the check stage; the check
 * stage (stepIndex == step count) shows the lesson's full detail list
 * for review. The source/date/confidence line is appended whenever
 * detail is shown, so a measurement never appears without its basis.
 * Lessons/steps without research detail return empty — the UI then
 * shows no section at all, never an empty placeholder.
 */
internal fun researchDetailForStage(lesson: Lesson, stepIndex: Int): List<Int> {
    val detail = if (stepIndex >= lesson.stepRes.size) {
        lesson.detailRes
    } else {
        lesson.stepDetailRes[stepIndex].orEmpty()
    }
    if (detail.isEmpty()) return emptyList()
    val source = lesson.detailSourceRes ?: return detail
    return if (source in detail) detail else detail + source
}

private val measurementUnit =
    """(?:বর্গফুট|ফুট|ইঞ্চি|কেজি|গ্রাম|লিটার|সপ্তাহ|মাস|দিন|ঘণ্টা|%|sq ft|feet|foot|inches|inch|days|weeks|months|hours|ft|kg|cm|mm)"""

private val measurementPattern = Regex(
    """[০-৯0-9][০-৯0-9.,]*(?:\s*$measurementUnit)?(?:\s*[–—-]\s*[০-৯0-9][০-৯0-9.,]*)?\s*$measurementUnit(?![A-Za-z])""",
)

/**
 * The step's actual measurement (e.g. "৩.৫–৪.৫ ফুট", "৭০%"), shown large
 * in the hero and as a dimension chip on the step screen. A unit is
 * required (Minor 5): a bare first number — a step/count number or a
 * year like "২০২৬" — is not a measurement, and a step without one
 * returns null so the hero shows no number rather than a wrong one.
 * Derived from the text itself so no separate dimension data can drift
 * from the lesson.
 */
internal fun measurementHighlight(text: String): String? =
    measurementPattern.find(text)?.value?.trim()?.takeIf { it.isNotEmpty() }
