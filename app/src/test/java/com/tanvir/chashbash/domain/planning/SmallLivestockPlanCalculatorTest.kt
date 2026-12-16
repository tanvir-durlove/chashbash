package com.tanvir.chashbash.domain.planning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmallLivestockPlanCalculatorTest {

    @Test
    fun `goat count mode scales costs`() {
        val result = SmallLivestockPlanCalculator.calculate(
            SmallLivestockPlanInput(SmallLivestockKind.GOAT_BREEDING, headCount = 10),
        )
        assertTrue(result.feasible)
        assertEquals(10..10, result.headCountRange)
        // setup/head 8,600-16,500
        assertEquals(86_000L, result.totalSetupCostBdt.minBdt)
        assertEquals(165_000L, result.totalSetupCostBdt.maxBdt)
        assertEquals(100..120, result.shedSqFt)
    }

    @Test
    fun `broiler budget mode reserves first cycle feed`() {
        val result = SmallLivestockPlanCalculator.calculate(
            SmallLivestockPlanInput(SmallLivestockKind.POULTRY_BROILER, budgetBdt = 500_000),
        )
        // start/head 425-635 -> 787..1176 birds
        assertEquals(787, result.headCountRange.first)
        assertEquals(1_176, result.headCountRange.last)
        assertTrue(result.feasible)
    }

    @Test
    fun `tiny budget is infeasible for goats`() {
        val result = SmallLivestockPlanCalculator.calculate(
            SmallLivestockPlanInput(SmallLivestockKind.GOAT_BREEDING, budgetBdt = 5_000),
        )
        assertFalse(result.feasible)
    }

    @Test
    fun `layer income is yearly egg range`() {
        val result = SmallLivestockPlanCalculator.calculate(
            SmallLivestockPlanInput(SmallLivestockKind.POULTRY_LAYER, headCount = 500),
        )
        assertEquals(1_320_000L, result.cycleIncomeBdt.minBdt)
        assertEquals(1_650_000L, result.cycleIncomeBdt.maxBdt)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `empty input rejected`() {
        SmallLivestockPlanInput(SmallLivestockKind.POULTRY_SONALI)
    }
}
