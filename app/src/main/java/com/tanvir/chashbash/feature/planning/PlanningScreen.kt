package com.tanvir.chashbash.feature.planning

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
    var cattle by rememberSaveable { mutableStateOf(true) }
    Column(modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
            FilterChip(
                selected = cattle,
                onClick = { cattle = true },
                label = { Text(stringResource(R.string.planning_tab_cattle)) },
                modifier = Modifier.padding(end = 8.dp),
            )
            FilterChip(
                selected = !cattle,
                onClick = { cattle = false },
                label = { Text(stringResource(R.string.planning_tab_crop)) },
            )
        }
        if (cattle) CattlePlanningScreen(dataEpoch = dataEpoch) else CropPlanningScreen()
    }
}
