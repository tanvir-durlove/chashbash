package com.tanvir.chashbash.ui

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.LocalDataStore
import com.tanvir.chashbash.feature.disease.HelpScreen
import com.tanvir.chashbash.feature.home.HomeScreen
import com.tanvir.chashbash.feature.onboarding.OnboardingScreen
import com.tanvir.chashbash.feature.planning.PlanningScreen
import com.tanvir.chashbash.feature.tracking.TasksScreen
import com.tanvir.chashbash.feature.training.TrainingScreen

enum class AppTab { HOME, PLANNING, TRAINING, TASKS, HELP }

private const val PREFS = "app_state"
private const val KEY_ONBOARDED = "onboarded"

/** Five-tab shell: হোম / পরিকল্পনা / শেখা / কাজ / সাহায্য. */
@Composable
fun AppShell(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var onboarded by rememberSaveable { mutableStateOf(prefs.getBoolean(KEY_ONBOARDED, false)) }
    var tab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    val dataEpoch by LocalDataStore.dataEpoch.collectAsState()

    if (!onboarded) {
        OnboardingScreen(
            onDone = { startWithCattle ->
                prefs.edit().putBoolean(KEY_ONBOARDED, true).apply()
                onboarded = true
                tab = if (startWithCattle) AppTab.PLANNING else AppTab.HOME
            },
            modifier = modifier,
        )
        return
    }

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
                    selected = tab == AppTab.TASKS,
                    onClick = { tab = AppTab.TASKS },
                    icon = { Text("✓") },
                    label = { Text(stringResource(R.string.tab_tasks)) },
                )
                NavigationBarItem(
                    selected = tab == AppTab.HELP,
                    onClick = { tab = AppTab.HELP },
                    icon = { Text("+") },
                    label = { Text(stringResource(R.string.tab_help)) },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OfflineBanner()
            Box(modifier = Modifier.fillMaxSize()) {
            when (tab) {
                AppTab.HOME -> HomeScreen(onStartPlanning = { tab = AppTab.PLANNING }, dataEpoch = dataEpoch)
                AppTab.PLANNING -> PlanningScreen(dataEpoch = dataEpoch)
                AppTab.TRAINING -> TrainingScreen(dataEpoch = dataEpoch)
                AppTab.TASKS -> TasksScreen(dataEpoch = dataEpoch)
                AppTab.HELP -> HelpScreen()
            }
            }
        }
    }
}
