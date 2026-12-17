package com.tanvir.chashbash.feature.planning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.feature.ads.PlanningResultInterstitial
import com.tanvir.chashbash.data.SavedPlanStore
import com.tanvir.chashbash.domain.planning.SmallLivestockKind
import com.tanvir.chashbash.domain.planning.SmallLivestockPlanCalculator
import com.tanvir.chashbash.domain.planning.SmallLivestockPlanInput
import com.tanvir.chashbash.domain.planning.SmallLivestockPlanResult
import java.text.NumberFormat
import java.util.Locale

private enum class SmallPlanMode { BUDGET, COUNT }

/**
 * Goat and poultry planning. Figures are researched ranges with LOW
 * confidence; the warning under the result must always be shown.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmallLivestockPlanningScreen(
    isGoat: Boolean,
    modifier: Modifier = Modifier,
) {
    var kind by rememberSaveable {
        mutableStateOf(
            if (isGoat) {
                SmallLivestockKind.GOAT_BREEDING
            } else {
                SmallLivestockKind.POULTRY_BROILER
            },
        )
    }
    var mode by rememberSaveable { mutableStateOf(SmallPlanMode.BUDGET) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var result by remember { mutableStateOf<SmallLivestockPlanResult?>(null) }
    var showError by rememberSaveable { mutableStateOf(false) }
    var ownPriceText by rememberSaveable { mutableStateOf("") }
    var ownFeedText by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val format = NumberFormat.getNumberInstance(Locale.US)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(
                if (isGoat) R.string.goat_title else R.string.poultry_title,
            ),
            style = MaterialTheme.typography.headlineMedium,
        )
        if (!isGoat) {
            FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
                PlanningChip(
                    selected = kind == SmallLivestockKind.POULTRY_BROILER,
                    onClick = { kind = SmallLivestockKind.POULTRY_BROILER; result = null },
                    label = { Text(stringResource(R.string.poultry_broiler)) },
                )
                PlanningChip(
                    selected = kind == SmallLivestockKind.POULTRY_SONALI,
                    onClick = { kind = SmallLivestockKind.POULTRY_SONALI; result = null },
                    label = { Text(stringResource(R.string.poultry_sonali)) },
                )
                PlanningChip(
                    selected = kind == SmallLivestockKind.POULTRY_LAYER,
                    onClick = { kind = SmallLivestockKind.POULTRY_LAYER; result = null },
                    label = { Text(stringResource(R.string.poultry_layer)) },
                )
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlanningChip(
                selected = mode == SmallPlanMode.BUDGET,
                onClick = { mode = SmallPlanMode.BUDGET },
                label = { Text(stringResource(R.string.planning_mode_budget)) },
            )
            PlanningChip(
                selected = mode == SmallPlanMode.COUNT,
                onClick = { mode = SmallPlanMode.COUNT },
                label = {
                    Text(
                        stringResource(
                            if (isGoat) {
                                R.string.goat_mode_count
                            } else {
                                R.string.poultry_mode_count
                            },
                        ),
                    )
                },
            )
        }
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
            label = {
                Text(
                    stringResource(
                        if (mode == SmallPlanMode.BUDGET) {
                            R.string.planning_budget_label
                        } else if (isGoat) {
                            R.string.goat_count_label
                        } else {
                            R.string.poultry_count_label
                        },
                    ),
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = ownPriceText,
            onValueChange = { ownPriceText = it.filter { ch -> ch.isDigit() } },
            label = { Text(stringResource(R.string.small_own_animal_price)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = ownFeedText,
            onValueChange = { ownFeedText = it.filter { ch -> ch.isDigit() } },
            label = { Text(stringResource(R.string.small_own_feed)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        PlanningPrimaryButton(
            onClick = {
                saved = false
                val amount = amountText.toLongOrNull()
                if (amount == null || amount <= 0) {
                    showError = true
                    result = null
                } else {
                    showError = false
                    result = SmallLivestockPlanCalculator.calculate(
                        if (mode == SmallPlanMode.BUDGET) {
                            SmallLivestockPlanInput(
                                kind,
                                budgetBdt = amount,
                                ownAnimalPriceBdt = ownPriceText.toLongOrNull()?.takeIf { it > 0 },
                                ownCycleFeedBdt = ownFeedText.toLongOrNull()?.takeIf { it > 0 },
                            )
                        } else {
                            SmallLivestockPlanInput(
                                kind,
                                headCount = amount.toInt(),
                                ownAnimalPriceBdt = ownPriceText.toLongOrNull()?.takeIf { it > 0 },
                                ownCycleFeedBdt = ownFeedText.toLongOrNull()?.takeIf { it > 0 },
                            )
                        },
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
            PlanningCard {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!plan.feasible) {
                        Text(
                            text = stringResource(R.string.planning_not_feasible),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Text(
                        text = stringResource(
                            if (isGoat) R.string.goat_result_count else R.string.poultry_result_count,
                            plan.headCountRange.first,
                            plan.headCountRange.last,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        style = MaterialTheme.typography.bodyMedium,
                        text = stringResource(
                            R.string.small_setup_cost,
                            format.format(plan.totalSetupCostBdt.minBdt),
                            format.format(plan.totalSetupCostBdt.maxBdt),
                        ),
                    )
                    Text(
                        text = stringResource(
                            if (kind == SmallLivestockKind.POULTRY_LAYER) {
                                R.string.layer_feed_annual
                            } else {
                                R.string.small_cycle_feed
                            },
                            format.format(plan.firstCycleFeedCostBdt.minBdt),
                            format.format(plan.firstCycleFeedCostBdt.maxBdt),
                        ),
                    )
                    Text(
                        text = stringResource(
                            when (kind) {
                                SmallLivestockKind.GOAT_BREEDING -> R.string.goat_income
                                SmallLivestockKind.POULTRY_LAYER -> R.string.layer_income
                                else -> R.string.poultry_income
                            },
                            format.format(plan.cycleIncomeBdt.minBdt),
                            format.format(plan.cycleIncomeBdt.maxBdt),
                        ),
                    )
                    Text(
                        text = stringResource(
                            R.string.small_shed_area,
                            plan.shedSqFt.first,
                            plan.shedSqFt.last,
                        ),
                    )
                    if (kind == SmallLivestockKind.GOAT_BREEDING) {
                        Text(
                            text = stringResource(R.string.small_buck_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = stringResource(
                            when (kind) {
                                SmallLivestockKind.GOAT_BREEDING ->
                                    R.string.small_assumptions_goat
                                SmallLivestockKind.POULTRY_BROILER ->
                                    R.string.small_assumptions_broiler
                                SmallLivestockKind.POULTRY_SONALI ->
                                    R.string.small_assumptions_sonali
                                SmallLivestockKind.POULTRY_LAYER ->
                                    R.string.small_assumptions_layer
                            },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (plan.usedOwnPrices) {
                        Text(
                            text = stringResource(R.string.planning_own_prices_used),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    PlanningPrimaryButton(
                        onClick = {
                            SavedPlanStore(context).saveSmall(plan, kind)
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
                        Text(
                            text = stringResource(R.string.planning_saved),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ProvenanceInfo(provenance = plan.assumptions.provenance)
                    Text(
                        text = stringResource(R.string.planning_confidence_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
