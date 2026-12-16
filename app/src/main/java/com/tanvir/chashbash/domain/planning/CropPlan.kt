package com.tanvir.chashbash.domain.planning

import com.tanvir.chashbash.domain.model.PriceRange

enum class SoilType { LOAM, SANDY_LOAM, CLAY_LOAM, CLAY }
enum class WaterAccess { OWN_PUMP, RENTED_IRRIGATION, RAIN_ONLY }
enum class WaterNeed { LOW, MEDIUM, HIGH }

data class Crop(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    /** Sowing/transplant months, 1 = January. */
    val sowingMonths: Set<Int>,
    val preferredSoils: Set<SoilType>,
    val tolerableSoils: Set<SoilType>,
    val waterNeed: WaterNeed,
    /** Cost per bigha; null = not yet verified, must be shown as such. */
    val costPerBighaBdt: PriceRange?,
    val durationDays: IntRange,
    val perishable: Boolean,
    val confidence: Confidence,
) {
    val provenance: DataProvenance =
        DataProvenance.RESEARCH_SEED.copy(confidence = confidence)
}

object CropCatalog {
    // Seed data from Dec 2026 research; expert verification pending.
    val crops: List<Crop> = listOf(
        Crop(
            "boro", "বোরো ধান", "Boro rice", setOf(12, 1),
            setOf(SoilType.LOAM, SoilType.CLAY_LOAM), setOf(SoilType.CLAY),
            WaterNeed.HIGH, PriceRange(20_000, 27_000), 140..160,
            perishable = false, confidence = Confidence.MEDIUM,
        ),
        Crop(
            "aman", "আমন ধান", "Aman rice", setOf(7, 8),
            setOf(SoilType.LOAM, SoilType.CLAY_LOAM, SoilType.CLAY), setOf(SoilType.SANDY_LOAM),
            WaterNeed.MEDIUM, PriceRange(15_000, 20_000), 110..140,
            perishable = false, confidence = Confidence.MEDIUM,
        ),
        Crop(
            "potato", "আলু", "Potato", setOf(10, 11),
            setOf(SoilType.SANDY_LOAM, SoilType.LOAM), setOf(SoilType.CLAY_LOAM),
            WaterNeed.MEDIUM, PriceRange(27_000, 35_000), 80..90,
            perishable = true, confidence = Confidence.LOW,
        ),
        Crop(
            "onion", "পেঁয়াজ", "Onion", setOf(10, 11, 12),
            setOf(SoilType.LOAM, SoilType.SANDY_LOAM), setOf(SoilType.CLAY_LOAM),
            WaterNeed.MEDIUM, null, 110..140,
            perishable = false, confidence = Confidence.LOW,
        ),
        Crop(
            "tomato", "টমেটো", "Tomato", setOf(11, 12),
            setOf(SoilType.LOAM), setOf(SoilType.SANDY_LOAM, SoilType.CLAY_LOAM),
            WaterNeed.MEDIUM, PriceRange(20_000, 25_000), 80..90,
            perishable = true, confidence = Confidence.LOW,
        ),
        Crop(
            "maize", "ভুট্টা", "Maize", setOf(10, 11, 2, 3),
            setOf(SoilType.SANDY_LOAM, SoilType.LOAM), setOf(SoilType.CLAY_LOAM),
            WaterNeed.MEDIUM, null, 95..152,
            perishable = false, confidence = Confidence.MEDIUM,
        ),
        Crop(
            "wheat", "গম", "Wheat", setOf(11, 12),
            setOf(SoilType.LOAM), setOf(SoilType.SANDY_LOAM, SoilType.CLAY_LOAM),
            WaterNeed.LOW, null, 100..120,
            perishable = false, confidence = Confidence.MEDIUM,
        ),
        Crop(
            "mustard", "সরিষা", "Mustard", setOf(10, 11),
            setOf(SoilType.LOAM, SoilType.SANDY_LOAM), setOf(SoilType.CLAY_LOAM),
            WaterNeed.LOW, null, 75..111,
            perishable = false, confidence = Confidence.MEDIUM,
        ),
        Crop(
            "lentil", "মসুর", "Lentil", setOf(10, 11),
            setOf(SoilType.LOAM), setOf(SoilType.SANDY_LOAM),
            WaterNeed.LOW, null, 85..119,
            perishable = false, confidence = Confidence.MEDIUM,
        ),
        Crop(
            "jute", "পাট", "Jute", setOf(3, 4, 5),
            setOf(SoilType.SANDY_LOAM, SoilType.CLAY_LOAM), setOf(SoilType.LOAM),
            WaterNeed.MEDIUM, null, 95..135,
            perishable = false, confidence = Confidence.MEDIUM,
        ),
        Crop(
            "papaya", "পেঁপে", "Papaya", setOf(9, 10, 12, 1),
            setOf(SoilType.LOAM, SoilType.SANDY_LOAM), emptySet(),
            WaterNeed.MEDIUM, null, 150..365,
            perishable = true, confidence = Confidence.MEDIUM,
        ),
        Crop(
            "winter_veg", "শীতের সবজি", "Winter vegetables", setOf(10, 11),
            setOf(SoilType.LOAM), setOf(SoilType.SANDY_LOAM, SoilType.CLAY_LOAM),
            WaterNeed.MEDIUM, null, 60..90,
            perishable = true, confidence = Confidence.LOW,
        ),
    )
}

data class CropPlanInput(
    val landBigha: Double,
    val budgetBdt: Long?,
    val soil: SoilType,
    val water: WaterAccess,
    val month: Int,
    val marketNear: Boolean,
) {
    init {
        require(landBigha > 0) { "landBigha must be positive" }
        require(month in 1..12) { "month must be 1..12" }
    }
}

data class CropRecommendation(
    val crop: Crop,
    val score: Int,
    val seasonScore: Int,
    val soilScore: Int,
    val waterScore: Int,
    val budgetScore: Int,
    val marketScore: Int,
    val excluded: Boolean,
    val totalCostBdt: PriceRange?,
)

object CropRecommender {

    fun recommend(input: CropPlanInput): List<CropRecommendation> =
        CropCatalog.crops.map { crop -> score(crop, input) }
            .sortedWith(
                compareBy<CropRecommendation> { it.excluded }
                    .thenByDescending { it.score },
            )

    private fun score(crop: Crop, input: CropPlanInput): CropRecommendation {
        val season = when {
            input.month in crop.sowingMonths -> 100
            crop.sowingMonths.any { monthDistance(input.month, it) == 1 } -> 70
            else -> 0
        }
        val soil = when (input.soil) {
            in crop.preferredSoils -> 100
            in crop.tolerableSoils -> 60
            else -> 0
        }
        val water = when (crop.waterNeed) {
            WaterNeed.LOW -> 100
            WaterNeed.MEDIUM -> when (input.water) {
                WaterAccess.OWN_PUMP -> 100
                WaterAccess.RENTED_IRRIGATION -> 80
                WaterAccess.RAIN_ONLY -> 40
            }
            WaterNeed.HIGH -> when (input.water) {
                WaterAccess.OWN_PUMP -> 100
                WaterAccess.RENTED_IRRIGATION -> 60
                WaterAccess.RAIN_ONLY -> 0
            }
        }
        val totalCost = crop.costPerBighaBdt?.let {
            PriceRange(
                (it.minBdt * input.landBigha).toLong(),
                (it.maxBdt * input.landBigha).toLong(),
            )
        }
        val budget = when {
            totalCost == null || input.budgetBdt == null -> 50
            totalCost.maxBdt <= input.budgetBdt -> 100
            totalCost.minBdt <= input.budgetBdt -> 60
            else -> 10
        }
        val market = if (crop.perishable) {
            if (input.marketNear) 100 else 30
        } else {
            85
        }
        val excluded = season == 0 || soil == 0 || water == 0
        val total = (
            season * 0.30 + soil * 0.25 + water * 0.20 +
                budget * 0.15 + market * 0.10
            ).toInt()
        return CropRecommendation(
            crop = crop,
            score = total,
            seasonScore = season,
            soilScore = soil,
            waterScore = water,
            budgetScore = budget,
            marketScore = market,
            excluded = excluded,
            totalCostBdt = totalCost,
        )
    }

    private fun monthDistance(a: Int, b: Int): Int {
        val diff = kotlin.math.abs(a - b)
        return minOf(diff, 12 - diff)
    }
}
