package com.tanvir.chashbash.domain.help

import org.junit.Assert.assertEquals
import org.junit.Test

class CropHelpAssessorTest {
    @Test fun wiltingMeansActToday() {
        val r = CropHelpAssessor.assess(setOf(CropSymptom.WILTING))
        assertEquals(CropUrgency.ACT_TODAY, r.urgency)
    }

    @Test fun stemRotMeansActToday() {
        val r = CropHelpAssessor.assess(setOf(CropSymptom.STEM_ROT))
        assertEquals(CropUrgency.ACT_TODAY, r.urgency)
    }

    @Test fun threeSymptomsMeanActToday() {
        val r = CropHelpAssessor.assess(
            setOf(CropSymptom.LEAF_SPOTS, CropSymptom.YELLOWING, CropSymptom.INSECTS_VISIBLE),
        )
        assertEquals(CropUrgency.ACT_TODAY, r.urgency)
    }

    @Test fun singleMildSymptomIsMonitor() {
        val r = CropHelpAssessor.assess(setOf(CropSymptom.LEAF_SPOTS))
        assertEquals(CropUrgency.MONITOR, r.urgency)
    }

    @Test fun noSymptomsIsMonitor() {
        assertEquals(CropUrgency.MONITOR, CropHelpAssessor.assess(emptySet()).urgency)
    }
}
