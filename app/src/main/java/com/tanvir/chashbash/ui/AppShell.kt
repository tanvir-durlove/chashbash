package com.tanvir.chashbash.ui

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.LocalDataStore
import com.tanvir.chashbash.feature.disease.HelpScreen
import com.tanvir.chashbash.feature.home.HomeScreen
import com.tanvir.chashbash.feature.onboarding.OnboardingScreen
import com.tanvir.chashbash.feature.planning.PlanningScreen
import com.tanvir.chashbash.feature.tracking.TasksScreen
import com.tanvir.chashbash.feature.training.TrainingScreen
import com.tanvir.chashbash.ui.theme.ChashbashColors

enum class AppTab { HOME, PLANNING, TRAINING, TASKS, HELP }

private const val PREFS = "app_state"
private const val KEY_ONBOARDED = "onboarded"

/** Five-tab shell: হোম / পরিকল্পনা / শেখা / কাজ / সাহায্য. */
@Composable
fun AppShell(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val dataEpoch by LocalDataStore.dataEpoch.collectAsState()
    // Keyed on dataEpoch (T-6e): a data wipe clears app_state and bumps the
    // epoch, so onboarding state is re-read from the cleared prefs and the
    // onboarding flow shows again in the same session, tab reset to HOME —
    // no app restart needed, consistent with the other wiped screens.
    var onboarded by rememberSaveable(dataEpoch) {
        mutableStateOf(prefs.getBoolean(KEY_ONBOARDED, false))
    }
    var tab by rememberSaveable(dataEpoch) { mutableStateOf(AppTab.HOME) }
    // Starting-path routing (T-23a/T-24a): a Home/onboarding card names the
    // planning tab (0 cattle, 1 goat, 2 poultry, 3 crop). The request
    // counter re-keys PlanningScreen so every card tap lands on its tab
    // even if the user had manually switched tabs inside Planning; a plain
    // bottom-nav tap does not bump it and keeps the last chosen tab.
    var planningInitialTab by rememberSaveable(dataEpoch) { mutableStateOf(0) }
    var planningRequest by rememberSaveable(dataEpoch) { mutableStateOf(0) }
    fun openPlanning(planningTab: Int) {
        planningInitialTab = planningTab
        planningRequest++
        tab = AppTab.PLANNING
    }

    if (!onboarded) {
        OnboardingScreen(
            onDone = { planningTab ->
                prefs.edit().putBoolean(KEY_ONBOARDED, true).apply()
                onboarded = true
                openPlanning(planningTab)
            },
            modifier = modifier,
        )
        return
    }

    Scaffold(
        modifier = modifier,
        containerColor = ChashbashColors.Background,
        bottomBar = {
            // Cream bar, deep-green active, secondary inactive (P0 checklist);
            // icons are one consistent rounded-stroke set drawn on Canvas —
            // no emoji, no text glyphs.
            NavigationBar(
                containerColor = ChashbashColors.Background,
                tonalElevation = 0.dp,
            ) {
                val tabs = listOf(
                    AppTab.HOME to R.string.tab_home,
                    AppTab.PLANNING to R.string.tab_planning,
                    AppTab.TRAINING to R.string.tab_training,
                    AppTab.TASKS to R.string.tab_tasks,
                    AppTab.HELP to R.string.tab_help,
                )
                tabs.forEach { (appTab, labelRes) ->
                    val selected = tab == appTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { tab = appTab },
                        icon = {
                            NavIcon(
                                tab = appTab,
                                color = if (selected) {
                                    ChashbashColors.Primary
                                } else {
                                    ChashbashColors.TextSecondary
                                },
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ChashbashColors.Primary,
                            selectedTextColor = ChashbashColors.Primary,
                            indicatorColor = ChashbashColors.SurfaceTonal,
                            unselectedIconColor = ChashbashColors.TextSecondary,
                            unselectedTextColor = ChashbashColors.TextSecondary,
                        ),
                    )
                }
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
                AppTab.HOME -> HomeScreen(
                    onStartPlanning = ::openPlanning,
                    onOpenTraining = { tab = AppTab.TRAINING },
                    dataEpoch = dataEpoch,
                )
                AppTab.PLANNING -> key(planningRequest) {
                    PlanningScreen(
                        dataEpoch = dataEpoch,
                        initialTab = planningInitialTab,
                    )
                }
                AppTab.TRAINING -> TrainingScreen(dataEpoch = dataEpoch)
                AppTab.TASKS -> TasksScreen(dataEpoch = dataEpoch)
                AppTab.HELP -> HelpScreen()
            }
            }
        }
    }
}

/**
 * Bottom-nav icon set: every tab drawn with the same 2dp rounded stroke
 * on a 24dp canvas, so the five icons read as one family at any size.
 */
@Composable
private fun NavIcon(tab: AppTab, color: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
            color = color,
            start = Offset(w * x1, h * y1),
            end = Offset(w * x2, h * y2),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        when (tab) {
            AppTab.HOME -> {
                // Roof, walls and door.
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.14f, h * 0.46f)
                        lineTo(w * 0.50f, h * 0.16f)
                        lineTo(w * 0.86f, h * 0.46f)
                    },
                    color = color,
                    style = stroke,
                )
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.24f, h * 0.40f)
                        lineTo(w * 0.24f, h * 0.84f)
                        lineTo(w * 0.76f, h * 0.84f)
                        lineTo(w * 0.76f, h * 0.40f)
                    },
                    color = color,
                    style = stroke,
                )
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.42f, h * 0.84f)
                        lineTo(w * 0.42f, h * 0.62f)
                        quadraticBezierTo(w * 0.50f, h * 0.54f, w * 0.58f, h * 0.62f)
                        lineTo(w * 0.58f, h * 0.84f)
                    },
                    color = color,
                    style = stroke,
                )
            }
            AppTab.PLANNING -> {
                // Clipboard with plan lines.
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.28f, h * 0.14f)
                        lineTo(w * 0.72f, h * 0.14f)
                        quadraticBezierTo(w * 0.82f, h * 0.14f, w * 0.82f, h * 0.24f)
                        lineTo(w * 0.82f, h * 0.80f)
                        quadraticBezierTo(w * 0.82f, h * 0.90f, w * 0.72f, h * 0.90f)
                        lineTo(w * 0.28f, h * 0.90f)
                        quadraticBezierTo(w * 0.18f, h * 0.90f, w * 0.18f, h * 0.80f)
                        lineTo(w * 0.18f, h * 0.24f)
                        quadraticBezierTo(w * 0.18f, h * 0.14f, w * 0.28f, h * 0.14f)
                        close()
                    },
                    color = color,
                    style = stroke,
                )
                line(0.34f, 0.38f, 0.66f, 0.38f)
                line(0.34f, 0.56f, 0.66f, 0.56f)
                line(0.34f, 0.74f, 0.52f, 0.74f)
            }
            AppTab.TRAINING -> {
                // Open book: two pages and a spine.
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.50f, h * 0.28f)
                        quadraticBezierTo(w * 0.34f, h * 0.16f, w * 0.14f, h * 0.20f)
                        lineTo(w * 0.14f, h * 0.80f)
                        quadraticBezierTo(w * 0.34f, h * 0.76f, w * 0.50f, h * 0.88f)
                        quadraticBezierTo(w * 0.66f, h * 0.76f, w * 0.86f, h * 0.80f)
                        lineTo(w * 0.86f, h * 0.20f)
                        quadraticBezierTo(w * 0.66f, h * 0.16f, w * 0.50f, h * 0.28f)
                        close()
                    },
                    color = color,
                    style = stroke,
                )
                line(0.50f, 0.28f, 0.50f, 0.88f)
            }
            AppTab.TASKS -> {
                // Check inside a circle.
                drawCircle(
                    color = color,
                    radius = w * 0.38f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = stroke,
                )
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.34f, h * 0.52f)
                        lineTo(w * 0.46f, h * 0.64f)
                        lineTo(w * 0.68f, h * 0.38f)
                    },
                    color = color,
                    style = stroke,
                )
            }
            AppTab.HELP -> {
                // Care cross inside a circle.
                drawCircle(
                    color = color,
                    radius = w * 0.38f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = stroke,
                )
                line(0.50f, 0.34f, 0.50f, 0.66f)
                line(0.34f, 0.50f, 0.66f, 0.50f)
            }
        }
    }
}
