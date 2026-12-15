package com.tanvir.chashbash.domain.help

/** Observable signs a farmer can report. This is triage, never diagnosis. */
enum class AnimalSign(val emergency: Boolean) {
    BREATHING_DIFFICULTY(true),
    BLOATED_BELLY(true),
    SUDDEN_COLLAPSE(true),
    PROLONGED_CALVING(true),
    NO_URINE(true),
    BLOODY_STOOL(false),
    NOT_EATING(false),
    FEVER_SUSPECTED(false),
    MILK_DROP(false),
    LIMPING(false),
}

enum class TriageUrgency { EMERGENCY, URGENT, MONITOR }

data class TriageResult(
    val urgency: TriageUrgency,
    val emergencySigns: List<AnimalSign>,
    val otherSigns: List<AnimalSign>,
)

/**
 * Rules: any emergency sign -> EMERGENCY (vet now). Two or more other
 * signs, or bloody stool / not eating alone -> URGENT (vet today).
 * Otherwise MONITOR with safe first steps. No diagnosis, no doses.
 */
object TriageAssessor {
    fun assess(signs: Set<AnimalSign>): TriageResult {
        val emergency = signs.filter { it.emergency }
        val other = signs.filter { !it.emergency }
        val urgency = when {
            emergency.isNotEmpty() -> TriageUrgency.EMERGENCY
            other.size >= 2 -> TriageUrgency.URGENT
            AnimalSign.BLOODY_STOOL in other || AnimalSign.NOT_EATING in other ->
                TriageUrgency.URGENT
            else -> TriageUrgency.MONITOR
        }
        return TriageResult(urgency, emergency, other)
    }
}
