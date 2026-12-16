package com.tanvir.chashbash.domain.training

/**
 * Whiteboard diagram image for a lesson (Tanvir decision, 2026-12-15):
 * until Tanvir makes the Veo videos, each lesson shows a still whiteboard
 * diagram in the sample style — whole subject drawn on a board with
 * measurement labels, parts highlighted in colour. The video download
 * mechanism (see [VideoCatalog]) stays ready alongside it.
 *
 * [drawableName] is the bundled drawable resource name, e.g.
 * "diagram_cattle_shed". Diagrams are small stills, so bundling them in
 * the APK is fine; only videos are downloaded.
 *
 * The name is resolved by string lookup (getIdentifier), which the
 * release resource shrinker cannot see, so every diagram drawable must
 * carry the "diagram_" prefix covered by the tools:keep rule in
 * res/raw/keep.xml (T-14a) or R8 shrinking may strip it from the
 * release APK.
 */
data class LessonDiagram(
    val lessonId: String,
    val drawableName: String,
) {
    init {
        require(lessonId.isNotBlank()) { "lessonId must not be blank" }
        require(drawableName.isNotBlank()) { "drawableName must not be blank" }
        require(drawableName.startsWith(DRAWABLE_PREFIX)) {
            "drawableName must start with \"$DRAWABLE_PREFIX\" so the " +
                "res/raw/keep.xml shrinker rule covers it (T-14a)"
        }
    }

    companion object {
        /** Prefix covered by the tools:keep rule in res/raw/keep.xml. */
        const val DRAWABLE_PREFIX = "diagram_"
    }
}

object DiagramCatalog {
    /** Empty until the first whiteboard diagram batch is approved. */
    val diagrams: List<LessonDiagram> = emptyList()

    fun forLesson(lessonId: String): LessonDiagram? =
        diagrams.firstOrNull { it.lessonId == lessonId }
}
