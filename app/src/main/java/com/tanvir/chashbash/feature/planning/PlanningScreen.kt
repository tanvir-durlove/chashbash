package com.tanvir.chashbash.feature.planning

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R

@Composable
fun PlanningScreen(modifier: Modifier = Modifier, dataEpoch: Int = 0) {
    var tab by rememberSaveable { mutableStateOf(0) }
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            val tabs = listOf(
                R.string.planning_tab_cattle,
                R.string.planning_tab_goat,
                R.string.planning_tab_poultry,
                R.string.planning_tab_crop,
            )
            tabs.forEachIndexed { index, labelRes ->
                FilterChip(
                    selected = tab == index,
                    onClick = { tab = index },
                    label = { Text(stringResource(labelRes)) },
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }
        when (tab) {
            0 -> CattlePlanningScreen(dataEpoch = dataEpoch)
            1 -> SmallLivestockPlanningScreen(isGoat = true)
            2 -> SmallLivestockPlanningScreen(isGoat = false)
            else -> CropPlanningScreen()
        }
    }
}
