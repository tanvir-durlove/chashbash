package com.tanvir.chashbash.domain.help

/**
 * Goat and poultry triage. Same safety rules as cattle: observable
 * signs only, urgency + escalation advice, never diagnosis and never
 * medicine names or doses.
 */
enum class GoatSign(val emergency: Boolean) {
    BREATHING_DIFFICULTY(true),
    BLOATED_BELLY(true),
    SUDDEN_COLLAPSE(true),
    PROLONGED_KIDDING(true),
    NO_URINE(true),
    MOUTH_SORES_DROOLING(false),
    DIARRHOEA(false),
    BLOODY_STOOL(false),
    NOT_EATING(false),
    FEVER_SUSPECTED(false),
    LIMPING(false),
    SKIN_SORES(false),
}

object GoatTriageAssessor {
    fun assess(signs: Set<GoatSign>): TriageUrgency {
        val emergency = signs.filter { it.emergency }
        val other = signs.filter { !it.emergency }
        return when {
            emergency.isNotEmpty() -> TriageUrgency.EMERGENCY
            other.size >= 2 -> TriageUrgency.URGENT
            GoatSign.MOUTH_SORES_DROOLING in other ||
                GoatSign.BLOODY_STOOL in other ||
                GoatSign.NOT_EATING in other -> TriageUrgency.URGENT
            else -> TriageUrgency.MONITOR
        }
    }
}

enum class PoultrySign(val emergency: Boolean) {
    SUDDEN_MANY_DEATHS(true),
    BREATHING_DIFFICULTY_GASPING(true),
    NECK_TWISTING_PARALYSIS(true),
    BLOODY_DROPPINGS(false),
    GREEN_DROPPINGS(false),
    NOT_EATING_DRINKING(false),
    EGG_DROP(false),
    SWOLLEN_EYES_FACE(false),
    RUFFLED_FEATHERS(false),
}

object PoultryTriageAssessor {
    fun assess(signs: Set<PoultrySign>): TriageUrgency {
        val emergency = signs.filter { it.emergency }
        val other = signs.filter { !it.emergency }
        return when {
            emergency.isNotEmpty() -> TriageUrgency.EMERGENCY
            other.size >= 2 -> TriageUrgency.URGENT
            PoultrySign.BLOODY_DROPPINGS in other ||
                PoultrySign.NOT_EATING_DRINKING in other -> TriageUrgency.URGENT
            else -> TriageUrgency.MONITOR
        }
    }
}
