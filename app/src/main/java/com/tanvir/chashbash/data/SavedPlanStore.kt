package com.tanvir.chashbash.data

import android.content.Context
import com.tanvir.chashbash.domain.planning.CattlePlanResult
import com.tanvir.chashbash.domain.planning.CattlePurpose
import com.tanvir.chashbash.domain.planning.SmallLivestockKind
import com.tanvir.chashbash.domain.planning.SmallLivestockPlanResult
import org.json.JSONArray
import org.json.JSONObject

/** A cattle plan the user saved on this device (no login needed). */
data class SavedPlan(
    val savedAtEpochMs: Long,
    val purpose: CattlePurpose,
    val cattleCountMin: Int,
    val cattleCountMax: Int,
    val setupCostMinBdt: Long,
    val setupCostMaxBdt: Long,
    val usedOwnPrices: Boolean = false,
    /** "CATTLE" or a SmallLivestockKind name (T-7d). */
    val planKind: String = "CATTLE",
)

/**
 * Local-only plan storage (SharedPreferences + JSON). Firebase sync
 * will layer on top later; plans must keep working offline and
 * without an account.
 */
class SavedPlanStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSmall(result: SmallLivestockPlanResult, kind: SmallLivestockKind) {
        add(
            SavedPlan(
                savedAtEpochMs = System.currentTimeMillis(),
                purpose = CattlePurpose.BOTH,
                cattleCountMin = result.headCountRange.first,
                cattleCountMax = result.headCountRange.last,
                setupCostMinBdt = result.totalSetupCostBdt.minBdt,
                setupCostMaxBdt = result.totalSetupCostBdt.maxBdt,
                usedOwnPrices = result.usedOwnPrices,
                planKind = kind.name,
            ),
        )
    }

    fun save(result: CattlePlanResult, purpose: CattlePurpose, usedOwnPrices: Boolean = false) {
        add(
            SavedPlan(
                savedAtEpochMs = System.currentTimeMillis(),
                purpose = purpose,
                cattleCountMin = result.cattleCountRange.first,
                cattleCountMax = result.cattleCountRange.last,
                setupCostMinBdt = result.totalSetupCostBdt.minBdt,
                setupCostMaxBdt = result.totalSetupCostBdt.maxBdt,
                usedOwnPrices = usedOwnPrices,
            ),
        )
    }

    private fun add(plan: SavedPlan) {
        val plans = load().toMutableList()
        plans.add(0, plan)
        val array = JSONArray()
        plans.forEach { plan ->
            array.put(
                JSONObject()
                    .put("savedAt", plan.savedAtEpochMs)
                    .put("purpose", plan.purpose.name)
                    .put("countMin", plan.cattleCountMin)
                    .put("countMax", plan.cattleCountMax)
                    .put("setupMin", plan.setupCostMinBdt)
                    .put("setupMax", plan.setupCostMaxBdt)
                    .put("usedOwnPrices", plan.usedOwnPrices)
                    .put("planKind", plan.planKind),
            )
        }
        prefs.edit().putString(KEY_PLANS, array.toString()).apply()
    }

    fun load(): List<SavedPlan> {
        val raw = prefs.getString(KEY_PLANS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { index ->
                val obj = array.getJSONObject(index)
                SavedPlan(
                    savedAtEpochMs = obj.getLong("savedAt"),
                    purpose = CattlePurpose.valueOf(obj.getString("purpose")),
                    cattleCountMin = obj.getInt("countMin"),
                    cattleCountMax = obj.getInt("countMax"),
                    setupCostMinBdt = obj.getLong("setupMin"),
                    setupCostMaxBdt = obj.getLong("setupMax"),
                    usedOwnPrices = obj.optBoolean("usedOwnPrices", false),
                    planKind = obj.optString("planKind", "CATTLE"),
                )
            }
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val PREFS_NAME = "saved_plans"
        const val KEY_PLANS = "plans_json"
    }
}
