package com.tanvir.chashbash.domain.planning

import com.tanvir.chashbash.domain.model.PriceRange

enum class CattlePurpose { DAIRY, FATTENING, BOTH }

enum class Confidence { LOW, MEDIUM, HIGH }

/**
 * Planning assumptions. Every value is a range with a source and
 * confidence; the UI must show these next to any figure derived from
 * them. Users may override prices with their own local values, which
 * must then be labelled as user-provided.
 */
data class CattleAssumptions(
    val cowPriceBdt: PriceRange,
    val shedCostPerCowBdt: PriceRange,
    val otherSetupPerCowBdt: PriceRange,
    val monthlyFeedPerCowBdt: PriceRange,
    val monthlyMilkIncomePerCowBdt: PriceRange,
    val shedSqFtPerCow: IntRange,
    val landSqFtPerCow: IntRange,
    val source: String,
    val confidence: Confidence,
    val provenance: DataProvenance = DataProvenance.RESEARCH_SEED,
) {
    companion object {
        /**
         * Seed values from Dec 2026 research (market guides, haat
         * listings, Milk Vita collection prices). No official DLS price
         * publication exists, so confidence stays MEDIUM and the UI
         * must still warn users to verify local prices.
         */
        val PRELIMINARY = CattleAssumptions(
            cowPriceBdt = PriceRange(120_000, 180_000),
            shedCostPerCowBdt = PriceRange(11_000, 45_000),
            otherSetupPerCowBdt = PriceRange(10_000, 30_000),
            monthlyFeedPerCowBdt = PriceRange(9_300, 11_940),
            monthlyMilkIncomePerCowBdt = PriceRange(12_000, 22_000),
            shedSqFtPerCow = 60..90,
            landSqFtPerCow = 150..300,
            source = "research-2026-12: market guides + Milk Vita collection price",
            confidence = Confidence.MEDIUM,
        )
    }
}

data class CattlePlanInput(
    val budgetBdt: Long? = null,
    val cattleCount: Int? = null,
    val purpose: CattlePurpose = CattlePurpose.DAIRY,
) {
    init {
        require(budgetBdt != null || cattleCount != null) {
            "Provide a budget, a cattle count, or both"
        }
        require(budgetBdt == null || budgetBdt > 0) { "budgetBdt must be positive" }
        require(cattleCount == null || cattleCount > 0) { "cattleCount must be positive" }
    }
}

data class CattlePlanResult(
    val feasible: Boolean,
    val cattleCountRange: IntRange,
    val totalSetupCostBdt: PriceRange,
    val monthlyFeedCostBdt: PriceRange,
    /** Three months of feed, kept aside before starting. */
    val workingCapitalBdt: PriceRange,
    val monthlyMilkIncomeBdt: PriceRange?,
    val shedSqFt: IntRange,
    val landSqFt: IntRange,
    val assumptions: CattleAssumptions,
)

private operator fun PriceRange.plus(other: PriceRange): PriceRange =
    PriceRange(minBdt + other.minBdt, maxBdt + other.maxBdt)

private operator fun PriceRange.times(factor: Int): PriceRange =
    PriceRange(minBdt * factor, maxBdt * factor)

private fun IntRange.times(factor: Int): IntRange =
    (first * factor)..(last * factor)

object CattlePlanCalculator {

    fun calculate(
        input: CattlePlanInput,
        assumptions: CattleAssumptions = CattleAssumptions.PRELIMINARY,
    ): CattlePlanResult {
        val setupPerCow = assumptions.cowPriceBdt +
            assumptions.shedCostPerCowBdt +
            assumptions.otherSetupPerCowBdt
        // Budget must also cover the first three months of feed.
        val startPerCow = setupPerCow + (assumptions.monthlyFeedPerCowBdt * 3)

        val countRange: IntRange = when {
            input.cattleCount != null -> input.cattleCount..input.cattleCount
            else -> {
                val budget = requireNotNull(input.budgetBdt)
                val minCount = (budget / startPerCow.maxBdt).toInt()
                val maxCount = (budget / startPerCow.minBdt).toInt()
                minCount..maxCount
            }
        }

        val feasible = countRange.last >= 1 &&
            (input.budgetBdt == null ||
                input.cattleCount == null ||
                startPerCow.minBdt * input.cattleCount <= input.budgetBdt)

        val low = maxOf(countRange.first, 0)
        val high = maxOf(countRange.last, 0)
        return CattlePlanResult(
            feasible = feasible,
            cattleCountRange = countRange,
            totalSetupCostBdt = PriceRange(
                setupPerCow.minBdt * low,
                setupPerCow.maxBdt * high,
            ),
            monthlyFeedCostBdt = PriceRange(
                assumptions.monthlyFeedPerCowBdt.minBdt * low,
                assumptions.monthlyFeedPerCowBdt.maxBdt * high,
            ),
            workingCapitalBdt = PriceRange(
                assumptions.monthlyFeedPerCowBdt.minBdt * 3 * low,
                assumptions.monthlyFeedPerCowBdt.maxBdt * 3 * high,
            ),
            monthlyMilkIncomeBdt = if (input.purpose == CattlePurpose.FATTENING) {
                null
            } else {
                PriceRange(
                    assumptions.monthlyMilkIncomePerCowBdt.minBdt * low,
                    assumptions.monthlyMilkIncomePerCowBdt.maxBdt * high,
                )
            },
            shedSqFt = assumptions.shedSqFtPerCow.times(low).let {
                it.first..(assumptions.shedSqFtPerCow.last * high)
            },
            landSqFt = assumptions.landSqFtPerCow.first * low..
                assumptions.landSqFtPerCow.last * high,
            assumptions = assumptions,
        )
    }
}
