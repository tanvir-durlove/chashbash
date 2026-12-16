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

private val measurementPattern = Regex(
    """[০-৯0-9][০-৯0-9.,]*(?:\s*[–—-]\s*[০-৯0-9][০-৯0-9.,]*)?\s*(?:বর্গফুট|ফুট|কেজি|সপ্তাহ|মাস|দিন|%|sq ft|feet|days|weeks|months|ft|kg)?""",
)

/**
 * First measurement/example number in a step text (e.g. "৩.৫–৪.৫ ফুট",
 * "৭০%"), shown large in the hero and as a dimension chip on the step
 * screen. Null when the step carries no number. Derived from the text
 * itself so no separate dimension data can drift from the lesson.
 */
internal fun measurementHighlight(text: String): String? =
    measurementPattern.find(text)?.value?.trim()?.takeIf { it.isNotEmpty() }
