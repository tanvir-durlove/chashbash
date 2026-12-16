package com.tanvir.chashbash.domain.planning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LivestockSpeciesTest {
    @Test
    fun cattleGoatPoultryEnabledInMvp() {
        assertEquals(
            listOf(
                LivestockSpecies.CATTLE,
                LivestockSpecies.GOAT,
                LivestockSpecies.POULTRY,
            ),
            LivestockSpecies.enabled,
        )
        assertTrue(LivestockSpecies.GOAT.enabledInMvp)
        assertTrue(LivestockSpecies.POULTRY.enabledInMvp)
    }
}
