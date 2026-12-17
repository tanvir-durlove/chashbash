package com.tanvir.chashbash.feature.planning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.feature.ads.PlanningResultInterstitial
import com.tanvir.chashbash.data.LocationStore
import com.tanvir.chashbash.data.ManualPriceDraftStore
import com.tanvir.chashbash.data.SavedPlanStore
import com.tanvir.chashbash.feature.location.districtDisplayName
import com.tanvir.chashbash.domain.model.PriceRange
import com.tanvir.chashbash.domain.planning.CattleAssumptions
import com.tanvir.chashbash.domain.planning.CattlePlanCalculator
import com.tanvir.chashbash.domain.planning.CattlePlanInput
import com.tanvir.chashbash.domain.planning.CattlePlanResult
import com.tanvir.chashbash.domain.planning.CattlePurpose
import com.tanvir.chashbash.domain.planning.DataArea
import com.tanvir.chashbash.domain.planning.DataSource
import java.time.LocalDate

private enum class PlanMode { BUDGET, COUNT }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CattlePlanningScreen(modifier: Modifier = Modifier, dataEpoch: Int = 0) {
    var mode by rememberSaveable { mutableStateOf(PlanMode.BUDGET) }
    var amountText by rememberSaveable { mutableStateOf("500000") }
    val language = planningLanguage()
    var purpose by rememberSaveable { mutableStateOf(CattlePurpose.DAIRY) }
    var result by remember { mutableStateOf<CattlePlanResult?>(null) }
    val draftContext = LocalContext.current
    val draftStore = remember { ManualPriceDraftStore(draftContext) }
    var ownCowPriceText by rememberSaveable(dataEpoch) {
        mutableStateOf(draftStore.cowPriceText())
    }
    var ownFeedText by rememberSaveable(dataEpoch) { mutableStateOf(draftStore.feedText()) }
    var usedOwnPrices by rememberSaveable(dataEpoch) { mutableStateOf(false) }
    var showError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.planning_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlanningChip(
                selected = mode == PlanMode.BUDGET,
                onClick = {
                    if (mode != PlanMode.BUDGET) amountText = "500000"
                    mode = PlanMode.BUDGET
                },
                label = { Text(stringResource(R.string.planning_mode_budget)) },
            )
            PlanningChip(
                selected = mode == PlanMode.COUNT,
                onClick = {
                    if (mode != PlanMode.COUNT) amountText = "5"
                    mode = PlanMode.COUNT
                },
                label = { Text(stringResource(R.string.planning_mode_count)) },
            )
        }
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = normalizeTypedDigits(it).filter { ch -> ch in '0'..'9' } },
            visualTransformation = BanglaDigitsVisualTransformation(language),
            label = {
                Text(
                    stringResource(
                        if (mode == PlanMode.BUDGET) {
                            R.string.planning_budget_label
                        } else {
                            R.string.planning_count_label
                        },
                    ),
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        if (mode == PlanMode.BUDGET) {
            BudgetSlider(
                amountText = amountText,
                onAmountChange = { amountText = it },
                minBdt = 50_000L,
                maxBdt = 2_000_000L,
                stepBdt = 10_000L,
                language = language,
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlanningChip(
                selected = purpose == CattlePurpose.DAIRY,
                onClick = { purpose = CattlePurpose.DAIRY },
                label = { Text(stringResource(R.string.purpose_dairy)) },
            )
            PlanningChip(
                selected = purpose == CattlePurpose.FATTENING,
                onClick = { purpose = CattlePurpose.FATTENING },
                label = { Text(stringResource(R.string.purpose_fattening)) },
            )
            PlanningChip(
                selected = purpose == CattlePurpose.BOTH,
                onClick = { purpose = CattlePurpose.BOTH },
                label = { Text(stringResource(R.string.purpose_both)) },
            )
        }
        Text(
            text = stringResource(R.string.planning_own_prices),
            style = MaterialTheme.typography.titleSmall,
        )
        OutlinedTextField(
            value = ownCowPriceText,
            onValueChange = {
                ownCowPriceText = normalizeTypedDigits(it).filter { ch -> ch in '0'..'9' }
                draftStore.save(ownCowPriceText, ownFeedText)
            },
            label = { Text(stringResource(R.string.planning_own_cow_price)) },
            visualTransformation = BanglaDigitsVisualTransformation(language),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = ownFeedText,
            onValueChange = {
                ownFeedText = normalizeTypedDigits(it).filter { ch -> ch in '0'..'9' }
                draftStore.save(ownCowPriceText, ownFeedText)
            },
            label = { Text(stringResource(R.string.planning_own_feed)) },
            visualTransformation = BanglaDigitsVisualTransformation(language),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        PlanningPrimaryButton(
            onClick = {
                val amount = amountText.toLongOrNull()
                if (amount == null || amount <= 0) {
                    showError = true
                    result = null
                } else {
                    showError = false
                    val base = CattleAssumptions.PRELIMINARY
                    val ownCow = ownCowPriceText.toLongOrNull()?.takeIf { it > 0 }
                    val ownFeed = ownFeedText.toLongOrNull()?.takeIf { it > 0 }
                    usedOwnPrices = ownCow != null || ownFeed != null
                    val assumptions = base.copy(
                        cowPriceBdt = ownCow?.let { PriceRange(it, it) } ?: base.cowPriceBdt,
                        monthlyFeedPerCowBdt = ownFeed?.let { PriceRange(it, it) }
                            ?: base.monthlyFeedPerCowBdt,
                        source = if (usedOwnPrices) "user-provided" else base.source,
                        provenance = if (usedOwnPrices) {
                            base.provenance.copy(
                                source = DataSource.USER_PROVIDED,
                                dataDate = LocalDate.now(),
                                area = DataArea.USER_AREA,
                            )
                        } else {
                            base.provenance
                        },
                    )
                    result = CattlePlanCalculator.calculate(
                        if (mode == PlanMode.BUDGET) {
                            CattlePlanInput(budgetBdt = amount, purpose = purpose)
                        } else {
                            CattlePlanInput(cattleCount = amount.toInt(), purpose = purpose)
                        },
                        assumptions,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.planning_calculate),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        if (showError) {
            Text(
                text = stringResource(R.string.planning_input_error),
                color = MaterialTheme.colorScheme.error,
            )
        }
        PlanningResultInterstitial(result)
        result?.let { plan ->
            PlanResultCard(plan, language)
            if (usedOwnPrices) {
                Text(
                    text = stringResource(R.string.planning_own_prices_used),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val context = LocalContext.current
            var saved by remember { mutableStateOf(false) }
            PlanningPrimaryButton(
                onClick = {
                    SavedPlanStore(context).save(plan, purpose, usedOwnPrices)
                    saved = true
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                text = stringResource(R.string.planning_save),
                style = MaterialTheme.typography.labelLarge,
            )
            }
            if (saved) {
                Text(text = stringResource(R.string.planning_saved))
            }
        }
    }
}

@Composable
private fun PlanResultCard(result: CattlePlanResult, language: String) {
    PlanningCard {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!result.feasible) {
                Text(
                    text = stringResource(R.string.planning_not_feasible),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            ResultRow(
                stringResource(R.string.result_cattle_count),
                formatPlanningRange(
                    result.cattleCountRange.first,
                    result.cattleCountRange.last,
                    language,
                ),
            )
            ResultRow(
                stringResource(R.string.result_setup_cost),
                formatPlanningMoneyRange(result.totalSetupCostBdt, language),
            )
            // Range ribbon + low/midway/high scenarios for setup cost.
            RangeRibbon(result.totalSetupCostBdt, language)
            ResultRow(
                stringResource(R.string.result_monthly_feed),
                formatPlanningMoneyRange(result.monthlyFeedCostBdt, language),
            )
            ResultRow(
                stringResource(R.string.result_working_capital),
                formatPlanningMoneyRange(result.workingCapitalBdt, language),
            )
            result.monthlyMilkIncomeBdt?.let {
                ResultRow(
                    stringResource(R.string.result_milk_income),
                    formatPlanningMoneyRange(it, language),
                )
            }
            ResultRow(
                stringResource(R.string.result_shed_size),
                formatPlanningRange(result.shedSqFt.first, result.shedSqFt.last, language) +
                    " " + stringResource(R.string.unit_sqft),
            )
            ResultRow(
                stringResource(R.string.result_land_size),
                formatPlanningRange(result.landSqFt.first, result.landSqFt.last, language) +
                    " " + stringResource(R.string.unit_sqft),
            )
            Text(
                text = stringResource(R.string.planning_confidence_warning),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val district = LocationStore(LocalContext.current).selected()
            ProvenanceInfo(
                provenance = result.assumptions.provenance,
                areaName = district?.let { districtDisplayName(it) },
            )
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

