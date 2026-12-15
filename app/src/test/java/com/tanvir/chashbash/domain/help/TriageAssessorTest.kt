package com.tanvir.chashbash.domain.help

import org.junit.Assert.assertEquals
import org.junit.Test

class TriageAssessorTest {
    @Test fun emergencySignMeansEmergency() {
        val r = TriageAssessor.assess(setOf(AnimalSign.BREATHING_DIFFICULTY))
        assertEquals(TriageUrgency.EMERGENCY, r.urgency)
    }
    @Test fun bloodyStoolAloneIsUrgent() {
        val r = TriageAssessor.assess(setOf(AnimalSign.BLOODY_STOOL))
        assertEquals(TriageUrgency.URGENT, r.urgency)
    }
    @Test fun twoMildSignsAreUrgent() {
        val r = TriageAssessor.assess(setOf(AnimalSign.MILK_DROP, AnimalSign.LIMPING))
        assertEquals(TriageUrgency.URGENT, r.urgency)
    }
    @Test fun singleMildSignIsMonitor() {
        val r = TriageAssessor.assess(setOf(AnimalSign.MILK_DROP))
        assertEquals(TriageUrgency.MONITOR, r.urgency)
    }
    @Test fun noSignsIsMonitor() {
        assertEquals(TriageUrgency.MONITOR, TriageAssessor.assess(emptySet()).urgency)
    }
}
