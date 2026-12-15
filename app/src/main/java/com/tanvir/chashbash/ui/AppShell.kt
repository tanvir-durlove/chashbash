package com.tanvir.chashbash.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tanvir.chashbash.R
import com.tanvir.chashbash.feature.home.HomeScreen
import com.tanvir.chashbash.feature.planning.CattlePlanningScreen

enum class AppTab { HOME, PLANNING, TRAINING, TRACKING }

/**
 * App shell with bottom navigation. Planning/training/tracking are
 * placeholders until their feature slices land.
 */
@Composable
fun AppShell(modifier: Modifier = Modifier) {
    var tab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == AppTab.HOME,
                    onClick = { tab = AppTab.HOME },
                    icon = { Text("⌂") },
                    label = { Text(stringResource(R.string.tab_home)) },
                )
                NavigationBarItem(
                    selected = tab == AppTab.PLANNING,
                    onClick = { tab = AppTab.PLANNING },
                    icon = { Text("▦") },
                    label = { Text(stringResource(R.string.tab_planning)) },
                )
                NavigationBarItem(
                    selected = tab == AppTab.TRAINING,
                    onClick = { tab = AppTab.TRAINING },
                    icon = { Text("▶") },
                    label = { Text(stringResource(R.string.tab_training)) },
                )
                NavigationBarItem(
                    selected = tab == AppTab.TRACKING,
                    onClick = { tab = AppTab.TRACKING },
                    icon = { Text("✓") },
                    label = { Text(stringResource(R.string.tab_tracking)) },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (tab) {
                AppTab.HOME -> HomeScreen(onStartPlanning = { tab = AppTab.PLANNING })
                AppTab.PLANNING -> CattlePlanningScreen()
                AppTab.TRAINING -> PlaceholderScreen(R.string.training_coming_soon)
                AppTab.TRACKING -> PlaceholderScreen(R.string.tracking_coming_soon)
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(textRes: Int) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = stringResource(textRes))
    }
}
