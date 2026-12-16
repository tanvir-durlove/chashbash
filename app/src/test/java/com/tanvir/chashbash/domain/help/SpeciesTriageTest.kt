package com.tanvir.chashbash.domain.help

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeciesTriageTest {

    @Test
    fun `goat emergency sign is emergency`() {
        assertEquals(
            TriageUrgency.EMERGENCY,
            GoatTriageAssessor.assess(setOf(GoatSign.BLOATED_BELLY)),
        )
    }

    @Test
    fun `goat mouth sores alone is urgent`() {
        assertEquals(
            TriageUrgency.URGENT,
            GoatTriageAssessor.assess(setOf(GoatSign.MOUTH_SORES_DROOLING)),
        )
    }

    @Test
    fun `goat single mild sign monitors`() {
        assertEquals(
            TriageUrgency.MONITOR,
            GoatTriageAssessor.assess(setOf(GoatSign.LIMPING)),
        )
    }

    @Test
    fun `poultry sudden deaths is emergency`() {
        assertEquals(
            TriageUrgency.EMERGENCY,
            PoultryTriageAssessor.assess(setOf(PoultrySign.SUDDEN_MANY_DEATHS)),
        )
    }

    @Test
    fun `poultry two signs is urgent`() {
        assertEquals(
            TriageUrgency.URGENT,
            PoultryTriageAssessor.assess(
                setOf(PoultrySign.EGG_DROP, PoultrySign.RUFFLED_FEATHERS),
            ),
        )
    }

    @Test
    fun `poultry no signs monitors`() {
        assertEquals(
            TriageUrgency.MONITOR,
            PoultryTriageAssessor.assess(emptySet()),
        )
    }
}
