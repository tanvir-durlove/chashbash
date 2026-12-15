package com.tanvir.chashbash.domain.planning

import com.tanvir.chashbash.domain.model.PriceRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CattlePlanCalculatorTest {

    private val assumptions = CattleAssumptions(
        cowPriceBdt = PriceRange(100_000, 100_000),
        shedCostPerCowBdt = PriceRange(50_000, 50_000),
        otherSetupPerCowBdt = PriceRange(0, 0),
        monthlyFeedPerCowBdt = PriceRange(10_000, 10_000),
        monthlyMilkIncomePerCowBdt = PriceRange(20_000, 20_000),
        shedSqFtPerCow = 60..60,
        landSqFtPerCow = 200..200,
        source = "test",
        confidence = Confidence.HIGH,
    )

    @Test
    fun `count-based plan scales costs linearly`() {
        val result = CattlePlanCalculator.calculate(
            CattlePlanInput(cattleCount = 5),
            assumptions,
        )
        assertTrue(result.feasible)
        assertEquals(5..5, result.cattleCountRange)
        assertEquals(750_000L, result.totalSetupCostBdt.minBdt)
        assertEquals(50_000L, result.monthlyFeedCostBdt.minBdt)
        assertEquals(150_000L, result.workingCapitalBdt.minBdt)
        assertEquals(100_000L, result.monthlyMilkIncomeBdt?.minBdt)
        assertEquals(300..300, result.shedSqFt)
        assertEquals(1000..1000, result.landSqFt)
    }

    @Test
    fun `budget-based plan reserves three months of feed`() {
        // Per cow start cost: 150k setup + 30k feed reserve = 180k.
        val result = CattlePlanCalculator.calculate(
            CattlePlanInput(budgetBdt = 540_000),
            assumptions,
        )
        assertTrue(result.feasible)
        assertEquals(3..3, result.cattleCountRange)
    }

    @Test
    fun `too-small budget is not feasible`() {
        val result = CattlePlanCalculator.calculate(
            CattlePlanInput(budgetBdt = 50_000),
            assumptions,
        )
        assertFalse(result.feasible)
    }

    @Test
    fun `fattening plan has no milk income`() {
        val result = CattlePlanCalculator.calculate(
            CattlePlanInput(cattleCount = 2, purpose = CattlePurpose.FATTENING),
            assumptions,
        )
        assertNull(result.monthlyMilkIncomeBdt)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `empty input is rejected`() {
        CattlePlanInput()
    }
}
