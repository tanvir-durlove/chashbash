package com.tanvir.chashbash.feature.planning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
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
    val format = NumberFormat.getNumberInstance(Locale.US)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(
                if (isGoat) R.string.goat_title else R.string.poultry_title,
            ),
            style = MaterialTheme.typography.headlineMedium,
        )
        if (!isGoat) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = kind == SmallLivestockKind.POULTRY_BROILER,
                    onClick = { kind = SmallLivestockKind.POULTRY_BROILER; result = null },
                    label = { Text(stringResource(R.string.poultry_broiler)) },
                )
                FilterChip(
                    selected = kind == SmallLivestockKind.POULTRY_SONALI,
                    onClick = { kind = SmallLivestockKind.POULTRY_SONALI; result = null },
                    label = { Text(stringResource(R.string.poultry_sonali)) },
                )
                FilterChip(
                    selected = kind == SmallLivestockKind.POULTRY_LAYER,
                    onClick = { kind = SmallLivestockKind.POULTRY_LAYER; result = null },
                    label = { Text(stringResource(R.string.poultry_layer)) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == SmallPlanMode.BUDGET,
                onClick = { mode = SmallPlanMode.BUDGET },
                label = { Text(stringResource(R.string.planning_mode_budget)) },
            )
            FilterChip(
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
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                val amount = amountText.toLongOrNull()
                if (amount == null || amount <= 0) {
                    showError = true
                    result = null
                } else {
                    showError = false
                    result = SmallLivestockPlanCalculator.calculate(
                        if (mode == SmallPlanMode.BUDGET) {
                            SmallLivestockPlanInput(kind, budgetBdt = amount)
                        } else {
                            SmallLivestockPlanInput(kind, headCount = amount.toInt())
                        },
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.planning_calculate))
        }
        if (showError) {
            Text(
                text = stringResource(R.string.planning_input_error),
                color = MaterialTheme.colorScheme.error,
            )
        }
        result?.let { plan ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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
                        text = stringResource(
                            R.string.small_setup_cost,
                            format.format(plan.totalSetupCostBdt.minBdt),
                            format.format(plan.totalSetupCostBdt.maxBdt),
                        ),
                    )
                    Text(
                        text = stringResource(
                            R.string.small_cycle_feed,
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
                    ProvenanceInfo(provenance = plan.assumptions.provenance)
                    Text(
                        text = stringResource(R.string.planning_confidence_warning),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
