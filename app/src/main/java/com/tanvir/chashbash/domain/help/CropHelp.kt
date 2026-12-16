package com.tanvir.chashbash.domain.help

/** Observable crop symptoms a farmer can report. Guidance only, never diagnosis. */
enum class CropSymptom(val fastSpreading: Boolean) {
    WILTING(true),
    STEM_ROT(true),
    LEAF_SPOTS(false),
    YELLOWING(false),
    HOLES_IN_LEAVES(false),
    WHITE_POWDER(false),
    INSECTS_VISIBLE(false),
    STUNTED_GROWTH(false),
}

enum class CropUrgency { ACT_TODAY, MONITOR }

data class CropHelpResult(
    val urgency: CropUrgency,
    val fastSpreadingSymptoms: List<CropSymptom>,
    val otherSymptoms: List<CropSymptom>,
)

/**
 * Rules: wilting or stem rot, or three or more symptoms together, means
 * act today (isolate affected plants, photo, upazila agriculture office).
 * Otherwise monitor closely. No disease name, no pesticide dose.
 */
object CropHelpAssessor {
    fun assess(symptoms: Set<CropSymptom>): CropHelpResult {
        val fast = symptoms.filter { it.fastSpreading }
        val other = symptoms.filter { !it.fastSpreading }
        val urgency = if (fast.isNotEmpty() || symptoms.size >= 3) {
            CropUrgency.ACT_TODAY
        } else {
            CropUrgency.MONITOR
        }
        return CropHelpResult(urgency, fast, other)
    }
}
