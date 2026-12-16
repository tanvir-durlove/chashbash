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
 */
data class LessonDiagram(
    val lessonId: String,
    val drawableName: String,
) {
    init {
        require(lessonId.isNotBlank()) { "lessonId must not be blank" }
        require(drawableName.isNotBlank()) { "drawableName must not be blank" }
    }
}

object DiagramCatalog {
    /** Empty until the first whiteboard diagram batch is approved. */
    val diagrams: List<LessonDiagram> = emptyList()

    fun forLesson(lessonId: String): LessonDiagram? =
        diagrams.firstOrNull { it.lessonId == lessonId }
}
