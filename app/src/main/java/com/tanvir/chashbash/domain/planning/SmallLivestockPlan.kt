package com.tanvir.chashbash.domain.planning

import com.tanvir.chashbash.domain.model.PriceRange

/**
 * Goat and poultry planning, same rules as cattle: every figure is a
 * range with source, date and confidence. Seed values come from
 * Dec 2026 research (farmer guides, news, one 2024 study); no official
 * DLS price publication exists, so confidence stays LOW and the UI
 * must warn users to verify local prices. See
 * research-goat-poultry-prices-v0.1.md.
 */
enum class SmallLivestockKind {
    GOAT_BREEDING,
    POULTRY_BROILER,
    POULTRY_SONALI,
    POULTRY_LAYER,
}

data class SmallLivestockAssumptions(
    val kind: SmallLivestockKind,
    /** Price of one animal/bird to start (doe, or day-old chick). */
    val animalPriceBdt: PriceRange,
    val shedCostPerHeadBdt: PriceRange,
    val otherSetupPerHeadBdt: PriceRange,
    /**
     * Feed + routine cost for one production cycle per head.
     * Goat: 3 months. Broiler: 30-35 days. Sonali: 60-70 days.
     * Layer: rearing to laying age (~18 weeks).
     */
    val cycleFeedCostPerHeadBdt: PriceRange,
    /** Expected sale income per head per cycle (goat: per year). */
    val cycleIncomePerHeadBdt: PriceRange,
    val shedSqFtPerHead: IntRange,
    val source: String,
    val confidence: Confidence,
    val provenance: DataProvenance =
        DataProvenance.RESEARCH_SEED.copy(confidence = Confidence.LOW),
) {
    companion object {
        private const val SOURCE =
            "research-2026-12: farmer guides + news + Hathazari 2024 study"

        val GOAT = SmallLivestockAssumptions(
            kind = SmallLivestockKind.GOAT_BREEDING,
            animalPriceBdt = PriceRange(6_000, 12_000),
            shedCostPerHeadBdt = PriceRange(2_300, 3_500),
            otherSetupPerHeadBdt = PriceRange(300, 1_000),
            cycleFeedCostPerHeadBdt = PriceRange(1_800, 2_250),
            cycleIncomePerHeadBdt = PriceRange(15_000, 20_000),
            shedSqFtPerHead = 10..12,
            source = SOURCE,
            confidence = Confidence.LOW,
        )

        val BROILER = SmallLivestockAssumptions(
            kind = SmallLivestockKind.POULTRY_BROILER,
            animalPriceBdt = PriceRange(35, 75),
            shedCostPerHeadBdt = PriceRange(150, 250),
            otherSetupPerHeadBdt = PriceRange(20, 50),
            cycleFeedCostPerHeadBdt = PriceRange(220, 260),
            cycleIncomePerHeadBdt = PriceRange(260, 360),
            shedSqFtPerHead = 1..2,
            source = SOURCE,
            confidence = Confidence.LOW,
        )

        val SONALI = SmallLivestockAssumptions(
            kind = SmallLivestockKind.POULTRY_SONALI,
            animalPriceBdt = PriceRange(30, 45),
            shedCostPerHeadBdt = PriceRange(120, 250),
            otherSetupPerHeadBdt = PriceRange(20, 50),
            cycleFeedCostPerHeadBdt = PriceRange(140, 170),
            cycleIncomePerHeadBdt = PriceRange(230, 340),
            shedSqFtPerHead = 1..2,
            source = SOURCE,
            confidence = Confidence.LOW,
        )

        val LAYER = SmallLivestockAssumptions(
            kind = SmallLivestockKind.POULTRY_LAYER,
            animalPriceBdt = PriceRange(70, 115),
            shedCostPerHeadBdt = PriceRange(240, 360),
            otherSetupPerHeadBdt = PriceRange(50, 100),
            cycleFeedCostPerHeadBdt = PriceRange(400, 550),
            // One year of egg income per hen at farm-gate prices.
            cycleIncomePerHeadBdt = PriceRange(2_640, 3_300),
            shedSqFtPerHead = 2..3,
            source = SOURCE,
            confidence = Confidence.LOW,
        )

        fun forKind(kind: SmallLivestockKind): SmallLivestockAssumptions =
            when (kind) {
                SmallLivestockKind.GOAT_BREEDING -> GOAT
                SmallLivestockKind.POULTRY_BROILER -> BROILER
                SmallLivestockKind.POULTRY_SONALI -> SONALI
                SmallLivestockKind.POULTRY_LAYER -> LAYER
            }
    }
}

data class SmallLivestockPlanInput(
    val kind: SmallLivestockKind,
    val budgetBdt: Long? = null,
    val headCount: Int? = null,
) {
    init {
        require(budgetBdt != null || headCount != null) {
            "Provide a budget, a head count, or both"
        }
        require(budgetBdt == null || budgetBdt > 0) { "budgetBdt must be positive" }
        require(headCount == null || headCount > 0) { "headCount must be positive" }
    }
}

data class SmallLivestockPlanResult(
    val feasible: Boolean,
    val headCountRange: IntRange,
    val totalSetupCostBdt: PriceRange,
    /** Feed/routine cost for the first cycle, kept aside up front. */
    val firstCycleFeedCostBdt: PriceRange,
    val cycleIncomeBdt: PriceRange,
    val shedSqFt: IntRange,
    val assumptions: SmallLivestockAssumptions,
)

object SmallLivestockPlanCalculator {

    fun calculate(
        input: SmallLivestockPlanInput,
        assumptions: SmallLivestockAssumptions =
            SmallLivestockAssumptions.forKind(input.kind),
    ): SmallLivestockPlanResult {
        require(assumptions.kind == input.kind) { "assumptions kind mismatch" }
        val setupPerHead = PriceRange(
            assumptions.animalPriceBdt.minBdt +
                assumptions.shedCostPerHeadBdt.minBdt +
                assumptions.otherSetupPerHeadBdt.minBdt,
            assumptions.animalPriceBdt.maxBdt +
                assumptions.shedCostPerHeadBdt.maxBdt +
                assumptions.otherSetupPerHeadBdt.maxBdt,
        )
        // Budget must also cover the first cycle's feed.
        val startPerHead = PriceRange(
            setupPerHead.minBdt + assumptions.cycleFeedCostPerHeadBdt.minBdt,
            setupPerHead.maxBdt + assumptions.cycleFeedCostPerHeadBdt.maxBdt,
        )

        val countRange: IntRange = when {
            input.headCount != null -> input.headCount..input.headCount
            else -> {
                val budget = requireNotNull(input.budgetBdt)
                val minCount = (budget / startPerHead.maxBdt).toInt()
                val maxCount = (budget / startPerHead.minBdt).toInt()
                minCount..maxCount
            }
        }

        val feasible = countRange.last >= 1 &&
            (input.budgetBdt == null ||
                input.headCount == null ||
                startPerHead.minBdt * input.headCount <= input.budgetBdt)

        val low = maxOf(countRange.first, 0)
        val high = maxOf(countRange.last, 0)
        return SmallLivestockPlanResult(
            feasible = feasible,
            headCountRange = countRange,
            totalSetupCostBdt = PriceRange(
                setupPerHead.minBdt * low,
                setupPerHead.maxBdt * high,
            ),
            firstCycleFeedCostBdt = PriceRange(
                assumptions.cycleFeedCostPerHeadBdt.minBdt * low,
                assumptions.cycleFeedCostPerHeadBdt.maxBdt * high,
            ),
            cycleIncomeBdt = PriceRange(
                assumptions.cycleIncomePerHeadBdt.minBdt * low,
                assumptions.cycleIncomePerHeadBdt.maxBdt * high,
            ),
            shedSqFt = assumptions.shedSqFtPerHead.first * low..
                assumptions.shedSqFtPerHead.last * high,
            assumptions = assumptions,
        )
    }
}
