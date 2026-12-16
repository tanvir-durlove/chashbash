package com.tanvir.chashbash.domain.planning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LivestockSpeciesTest {
    @Test
    fun onlyCattleEnabledInMvp() {
        assertEquals(listOf(LivestockSpecies.CATTLE), LivestockSpecies.enabled)
        assertFalse(LivestockSpecies.GOAT.enabledInMvp)
        assertFalse(LivestockSpecies.POULTRY.enabledInMvp)
    }
}
