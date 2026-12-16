package com.tanvir.chashbash.domain.planning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DisclaimerPolicyTest {
    @Test
    fun `shows before first planning result until acknowledged`() {
        assertTrue(DisclaimerPolicy.shouldShowOnPlanning(acknowledged = false))
    }

    @Test
    fun `does not show again after acknowledgement`() {
        assertFalse(DisclaimerPolicy.shouldShowOnPlanning(acknowledged = true))
    }
}
