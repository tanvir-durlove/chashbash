package com.tanvir.chashbash.domain.planning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CropRecommenderTest {

    @Test
    fun `november loam with irrigation ranks potato and mustard high`() {
        val results = CropRecommender.recommend(
            CropPlanInput(
                landBigha = 2.0,
                budgetBdt = 100_000,
                soil = SoilType.LOAM,
                water = WaterAccess.OWN_PUMP,
                month = 11,
                marketNear = true,
            ),
        )
        val topIds = results.filter { !it.excluded }.take(3).map { it.crop.id }
        assertTrue(topIds.contains("potato") || topIds.contains("mustard"))
    }

    @Test
    fun `boro without irrigation is excluded`() {
        val results = CropRecommender.recommend(
            CropPlanInput(
                landBigha = 1.0,
                budgetBdt = null,
                soil = SoilType.LOAM,
                water = WaterAccess.RAIN_ONLY,
                month = 12,
                marketNear = false,
            ),
        )
        val boro = results.first { it.crop.id == "boro" }
        assertTrue(boro.excluded)
    }

    @Test
    fun `papaya on clay is excluded`() {
        val results = CropRecommender.recommend(
            CropPlanInput(
                landBigha = 1.0,
                budgetBdt = null,
                soil = SoilType.CLAY,
                water = WaterAccess.OWN_PUMP,
                month = 10,
                marketNear = true,
            ),
        )
        assertTrue(results.first { it.crop.id == "papaya" }.excluded)
    }

    @Test
    fun `cost scales with land`() {
        val results = CropRecommender.recommend(
            CropPlanInput(
                landBigha = 2.0,
                budgetBdt = null,
                soil = SoilType.LOAM,
                water = WaterAccess.OWN_PUMP,
                month = 12,
                marketNear = true,
            ),
        )
        val boro = results.first { it.crop.id == "boro" }
        assertEquals(40_000L, boro.totalCostBdt?.minBdt)
        assertEquals(54_000L, boro.totalCostBdt?.maxBdt)
    }
}
