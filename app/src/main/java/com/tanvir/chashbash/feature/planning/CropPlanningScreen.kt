package com.tanvir.chashbash.feature.planning

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.feature.ads.PlanningResultInterstitial
import com.tanvir.chashbash.ui.CalmLoading
import com.tanvir.chashbash.ui.theme.ChashbashColors
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.tanvir.chashbash.data.LocationStore
import com.tanvir.chashbash.feature.location.districtDisplayName
import com.tanvir.chashbash.domain.planning.CropPlanInput
import com.tanvir.chashbash.domain.planning.CropRecommendation
import com.tanvir.chashbash.domain.planning.CropRecommender
import com.tanvir.chashbash.domain.planning.SoilType
import com.tanvir.chashbash.domain.planning.WaterAccess
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CropPlanningScreen(modifier: Modifier = Modifier) {
    var landText by rememberSaveable { mutableStateOf("") }
    var budgetText by rememberSaveable { mutableStateOf("") }
    var soil by rememberSaveable { mutableStateOf(SoilType.LOAM) }
    var water by rememberSaveable { mutableStateOf(WaterAccess.RENTED_IRRIGATION) }
    var marketNear by rememberSaveable { mutableStateOf(true) }
    var results by remember { mutableStateOf<List<CropRecommendation>>(emptyList()) }
    var showError by rememberSaveable { mutableStateOf(false) }
    var searched by rememberSaveable { mutableStateOf(false) }
    var analysing by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val language = planningLanguage()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.crop_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            OutlinedTextField(
                value = landText,
                onValueChange = { landText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(stringResource(R.string.crop_land_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = budgetText,
                onValueChange = { budgetText = it.filter { ch -> ch.isDigit() } },
                label = { Text(stringResource(R.string.crop_budget_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.crop_soil_label),
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SoilChip(SoilType.LOAM, R.string.soil_loam, soil) { soil = it }
                SoilChip(SoilType.SANDY_LOAM, R.string.soil_sandy_loam, soil) { soil = it }
                SoilChip(SoilType.CLAY_LOAM, R.string.soil_clay_loam, soil) { soil = it }
                SoilChip(SoilType.CLAY, R.string.soil_clay, soil) { soil = it }
            }
            Text(
                text = stringResource(R.string.crop_water_label),
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PlanningChip(
                    selected = water == WaterAccess.OWN_PUMP,
                    onClick = { water = WaterAccess.OWN_PUMP },
                    label = { Text(stringResource(R.string.water_own_pump)) },
                )
                PlanningChip(
                    selected = water == WaterAccess.RENTED_IRRIGATION,
                    onClick = { water = WaterAccess.RENTED_IRRIGATION },
                    label = { Text(stringResource(R.string.water_rented)) },
                )
                PlanningChip(
                    selected = water == WaterAccess.RAIN_ONLY,
                    onClick = { water = WaterAccess.RAIN_ONLY },
                    label = { Text(stringResource(R.string.water_rain)) },
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PlanningChip(
                    selected = marketNear,
                    onClick = { marketNear = true },
                    label = { Text(stringResource(R.string.crop_market_near)) },
                )
                PlanningChip(
                    selected = !marketNear,
                    onClick = { marketNear = false },
                    label = { Text(stringResource(R.string.crop_market_far)) },
                )
            }
            PlanningPrimaryButton(
                onClick = {
                    val land = landText.toDoubleOrNull()
                    if (land == null || land <= 0) {
                        showError = true
                        results = emptyList()
                    } else {
                        showError = false
                        analysing = true
                        scope.launch {
                            delay(900)
                            results = CropRecommender.recommend(
                            CropPlanInput(
                                landBigha = land,
                                budgetBdt = budgetText.toLongOrNull()?.takeIf { it > 0 },
                                soil = soil,
                                water = water,
                                month = Calendar.getInstance().get(Calendar.MONTH) + 1,
                                marketNear = marketNear,
                            ),
                            ).filter { !it.excluded }.take(5)
                            searched = true
                            analysing = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.crop_recommend),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            if (showError) {
                Text(
                    text = stringResource(R.string.planning_input_error),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (searched && !analysing && results.isEmpty() && !showError) {
                Image(
                    painter = painterResource(R.drawable.illustration_crop_empty_field_rows),
                    contentDescription = stringResource(R.string.illustration_desc),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(24.dp)),
                )
                Text(text = stringResource(R.string.crop_no_results))
            }
            PlanningResultInterstitial(results.takeIf { it.isNotEmpty() })
            results.forEach { rec ->
                PlanningCard {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = rec.crop.nameBn,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(
                                    R.string.crop_score,
                                    formatPlanningNumber(rec.score, language),
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.crop_duration,
                                formatPlanningNumber(rec.crop.durationDays.first, language),
                                formatPlanningNumber(rec.crop.durationDays.last, language),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (rec.totalCostBdt != null) {
                            Text(
                                text = stringResource(
                                    R.string.crop_cost,
                                    formatPlanningNumber(rec.totalCostBdt.minBdt, language),
                                    formatPlanningNumber(rec.totalCostBdt.maxBdt, language),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.crop_cost_unknown),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        val district = LocationStore(LocalContext.current).selected()
                        ProvenanceInfo(
                            provenance = rec.crop.provenance,
                            areaName = district?.let { districtDisplayName(it) },
                        )
                    }
                }
            }
            if (results.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.planning_confidence_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (analysing) {
            // Full-screen analysing state (P0 screenshot FAIL was a small
            // loading under the form): cream cover, sun-rise CalmLoading
            // centred with its calculating text, form input blocked.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ChashbashColors.Background)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {},
                contentAlignment = Alignment.Center,
            ) {
                CalmLoading()
            }
        }
    }
}

@Composable
private fun SoilChip(
    type: SoilType,
    labelRes: Int,
    selected: SoilType,
    onSelect: (SoilType) -> Unit,
) {
    PlanningChip(
        selected = selected == type,
        onClick = { onSelect(type) },
        label = { Text(stringResource(labelRes)) },
    )
}
