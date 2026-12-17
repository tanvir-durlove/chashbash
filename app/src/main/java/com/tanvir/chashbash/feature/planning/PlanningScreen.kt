package com.tanvir.chashbash.feature.planning

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.DisclaimerStore
import com.tanvir.chashbash.domain.planning.DisclaimerPolicy
import com.tanvir.chashbash.ui.DisclaimerDialog
import com.tanvir.chashbash.ui.theme.ChashbashColors
import com.tanvir.chashbash.ui.theme.ChashbashRadius

/**
 * Planning tabs: 0 cattle, 1 goat, 2 poultry, 3 crop. [initialTab] is the
 * tab a Home/onboarding starting-path card asked for; AppShell re-keys this
 * screen per request so tapping a card always lands on that tab, while a
 * plain bottom-nav visit keeps the tab the user last chose here.
 */
@Composable
fun PlanningScreen(
    modifier: Modifier = Modifier,
    dataEpoch: Int = 0,
    initialTab: Int = 0,
) {
    var tab by rememberSaveable(initialTab) {
        mutableStateOf(initialTab.coerceIn(0, 3))
    }
    val context = LocalContext.current
    val disclaimerStore = remember { DisclaimerStore(context) }
    var showDisclaimer by remember {
        mutableStateOf(DisclaimerPolicy.shouldShowOnPlanning(disclaimerStore.acknowledged()))
    }
    if (showDisclaimer) {
        DisclaimerDialog(
            onDismiss = {
                disclaimerStore.acknowledge()
                showDisclaimer = false
            },
        )
    }
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val tabs = listOf(
                R.string.planning_tab_cattle,
                R.string.planning_tab_goat,
                R.string.planning_tab_poultry,
                R.string.planning_tab_crop,
            )
            tabs.forEachIndexed { index, labelRes ->
                PlanningChip(
                    selected = tab == index,
                    onClick = { tab = index },
                    label = { Text(stringResource(labelRes)) },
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

/**
 * Planning design tokens (P0 checklist), shared by every planning screen:
 * chip radius 12, CTA 52dp / radius 16 deep green with cream text,
 * card radius 24 tonal/white with no border and no shadow.
 */
@Composable
internal fun PlanningChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        shape = ChashbashRadius.ChipShape,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = ChashbashColors.Surface,
            labelColor = ChashbashColors.TextSecondary,
            selectedContainerColor = ChashbashColors.SurfaceTonal,
            selectedLabelColor = ChashbashColors.Primary,
        ),
        modifier = Modifier.heightIn(min = 48.dp),
    )
}

@Composable
internal fun PlanningPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        shape = ChashbashRadius.ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ChashbashColors.Primary,
            contentColor = ChashbashColors.Background,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        content = content,
    )
}

@Composable
internal fun PlanningCard(
    modifier: Modifier = Modifier,
    containerColor: Color = ChashbashColors.Surface,
    content: @Composable () -> Unit,
) {
    Card(
        shape = ChashbashRadius.CardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth(),
        content = { content() },
    )
}
