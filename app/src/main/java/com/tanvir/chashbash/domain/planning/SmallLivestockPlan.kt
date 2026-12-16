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
     * Layer: first year total (rearing + 12 months laying feed),
     * same annual basis as layer egg income.
     */
    val cycleFeedCostPerHeadBdt: PriceRange,
    /** Expected sale income per head per cycle (goat: per year). */
    val cycleIncomePerHeadBdt: PriceRange,
    val shedSqFtPerHead: IntRange,
    /** Fixed extra setup regardless of head count (goat: 1 buck + its shed). */
    val fixedSetupBdt: PriceRange = PriceRange(0, 0),
    val fixedShedSqFt: Int = 0,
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
            // T-7a: 1 buck ৳10,000-22,000 + buck shed ~৳2,300-3,500.
            fixedSetupBdt = PriceRange(12_300, 25_500),
            fixedShedSqFt = 15,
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
            // T-7b: annual basis to match annual egg income:
            // rearing ৳400-550 + 12 months laying feed ৳180-230/month.
            cycleFeedCostPerHeadBdt = PriceRange(2_560, 3_310),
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
    /** T-7d: user's own local prices (own plan only). */
    val ownAnimalPriceBdt: Long? = null,
    val ownCycleFeedBdt: Long? = null,
) {
    init {
        require(budgetBdt != null || headCount != null) {
            "Provide a budget, a head count, or both"
        }
        require(budgetBdt == null || budgetBdt > 0) { "budgetBdt must be positive" }
        require(headCount == null || headCount > 0) { "headCount must be positive" }
        require(ownAnimalPriceBdt == null || ownAnimalPriceBdt > 0) { "own price positive" }
        require(ownCycleFeedBdt == null || ownCycleFeedBdt > 0) { "own feed positive" }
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
    val usedOwnPrices: Boolean = false,
    val assumptions: SmallLivestockAssumptions,
)

object SmallLivestockPlanCalculator {

    fun calculate(
        input: SmallLivestockPlanInput,
        assumptions: SmallLivestockAssumptions =
            SmallLivestockAssumptions.forKind(input.kind),
    ): SmallLivestockPlanResult {
        require(assumptions.kind == input.kind) { "assumptions kind mismatch" }
        val effective = assumptions.copy(
            animalPriceBdt = input.ownAnimalPriceBdt?.let { PriceRange(it, it) }
                ?: assumptions.animalPriceBdt,
            cycleFeedCostPerHeadBdt = input.ownCycleFeedBdt?.let { PriceRange(it, it) }
                ?: assumptions.cycleFeedCostPerHeadBdt,
        )
        val setupPerHead = PriceRange(
            effective.animalPriceBdt.minBdt +
                effective.shedCostPerHeadBdt.minBdt +
                effective.otherSetupPerHeadBdt.minBdt,
            effective.animalPriceBdt.maxBdt +
                effective.shedCostPerHeadBdt.maxBdt +
                effective.otherSetupPerHeadBdt.maxBdt,
        )
        // Budget must also cover the first cycle's feed.
        val startPerHead = PriceRange(
            setupPerHead.minBdt + effective.cycleFeedCostPerHeadBdt.minBdt,
            setupPerHead.maxBdt + effective.cycleFeedCostPerHeadBdt.maxBdt,
        )

        val countRange: IntRange = when {
            input.headCount != null -> input.headCount..input.headCount
            else -> {
                val budget = requireNotNull(input.budgetBdt)
                val minCount = ((budget - effective.fixedSetupBdt.maxBdt)
                    .coerceAtLeast(0) / startPerHead.maxBdt).toInt()
                val maxCount = ((budget - effective.fixedSetupBdt.minBdt)
                    .coerceAtLeast(0) / startPerHead.minBdt).toInt()
                minCount..maxCount
            }
        }

        val feasible = countRange.last >= 1 &&
            (input.budgetBdt == null ||
                input.headCount == null ||
                startPerHead.minBdt * input.headCount +
                effective.fixedSetupBdt.minBdt <= input.budgetBdt)

        val low = maxOf(countRange.first, 0)
        val high = maxOf(countRange.last, 0)
        return SmallLivestockPlanResult(
            feasible = feasible,
            headCountRange = countRange,
            totalSetupCostBdt = PriceRange(
                setupPerHead.minBdt * low + effective.fixedSetupBdt.minBdt,
                setupPerHead.maxBdt * high + effective.fixedSetupBdt.maxBdt,
            ),
            firstCycleFeedCostBdt = PriceRange(
                effective.cycleFeedCostPerHeadBdt.minBdt * low,
                effective.cycleFeedCostPerHeadBdt.maxBdt * high,
            ),
            cycleIncomeBdt = PriceRange(
                effective.cycleIncomePerHeadBdt.minBdt * low,
                effective.cycleIncomePerHeadBdt.maxBdt * high,
            ),
            shedSqFt = (effective.shedSqFtPerHead.first * low +
                effective.fixedShedSqFt)..
                (effective.shedSqFtPerHead.last * high + effective.fixedShedSqFt),
            usedOwnPrices = input.ownAnimalPriceBdt != null ||
                input.ownCycleFeedBdt != null,
            assumptions = effective,
        )
    }
}
