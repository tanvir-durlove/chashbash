package com.tanvir.chashbash.screenshot

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.DisclaimerStore
import com.tanvir.chashbash.feature.auth.LoginScreen
import com.tanvir.chashbash.feature.disease.HelpScreen
import com.tanvir.chashbash.feature.home.HomeScreen
import com.tanvir.chashbash.feature.onboarding.OnboardingScreen
import com.tanvir.chashbash.feature.planning.PlanningScreen
import com.tanvir.chashbash.feature.tracking.TasksScreen
import com.tanvir.chashbash.feature.training.TrainingScreen
import com.tanvir.chashbash.feature.training.VideoDownloadSection
import com.tanvir.chashbash.ui.AppShell
import com.tanvir.chashbash.ui.theme.ChashbashTheme
import org.junit.Assume
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Roborazzi screenshot spike (docs/screenshot-tests.md).
 *
 * Every capture is the same fixed device: 393x852dp, xxhdpi, Bangla
 * (bn-rBD, the app default), portrait, light theme forced both by the
 * notnight qualifier and ChashbashTheme() — the app
 * must never render dark (Tanvir, 2026-12-16).
 *
 * SDK is pinned to 35 because Robolectric needs JDK 21 to simulate
 * SDK 36+ and CI runs JDK 17. Bump together with the CI JDK.
 *
 * These tests only do work in a Roborazzi record/compare/verify run
 * (recordRoborazziDebug etc.). In a plain testDebugUnitTest they skip
 * themselves, so CI stays green before the first goldens are recorded
 * and committed under src/test/screenshots.
 *
 * Screens read only fresh-install state here: empty SharedPreferences
 * (no district, no saved plans, no lesson progress), signed-out auth,
 * and Robolectric's offline connectivity. That is the fixed data.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "bn-rBD-w393dp-h852dp-port-notnight-xxhdpi",
)
class ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun requireRoborazziMode() {
        val active = listOf(
            "roborazzi.test.record",
            "roborazzi.test.compare",
            "roborazzi.test.verify",
        ).any { System.getProperty(it) == "true" }
        Assume.assumeTrue(
            "Screenshot tests run only via record/compare/verifyRoborazziDebug",
            active,
        )
    }

    private fun setScreen(content: @Composable () -> Unit) {
        composeRule.setContent {
            ChashbashTheme() {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    content()
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun string(resId: Int): String =
        ApplicationProvider.getApplicationContext<Context>().getString(resId)

    private fun context(): Context =
        ApplicationProvider.getApplicationContext()

    /** Planning captures show the form/result, not the first-run disclaimer. */
    private fun acknowledgeDisclaimer() {
        DisclaimerStore(context()).acknowledge()
    }

    // Highest-risk capture: Home composes the AdMob banner (test IDs are
    // configured, so HomeBannerAd builds a real AdView) and reads
    // Firebase auth state. Both are defensive in app code, but if the
    // first CI record run fails here, drop this one test and keep the
    // rest — see docs/screenshot-tests.md.
    @Test
    fun home_light() {
        setScreen { HomeScreen() }
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun onboarding_welcome_light() {
        setScreen { OnboardingScreen(onDone = {}) }
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun onboarding_choose_light() {
        setScreen { OnboardingScreen(onDone = {}) }
        composeRule.onNodeWithText(string(R.string.onboarding_start))
            .performClick()
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun login_light() {
        setScreen { LoginScreen() }
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun training_home_light() {
        setScreen { TrainingScreen() }
        composeRule.onRoot().captureRoboImage()
    }

    // StepScreen is private; reach the first lesson step the way a user
    // does, through the "আজকের ধাপ" hero start button (first match).
    @Test
    fun lesson_step_light() {
        setScreen { TrainingScreen() }
        composeRule.onAllNodesWithText(string(R.string.training_start))
            .onFirst()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage()
    }

    // Scorecard proof: the phone is in dark mode (night qualifier) and
    // the app must still render the forced light theme (T-26c).
    @Test
    @Config(
        sdk = [35],
        qualifiers = "bn-rBD-w393dp-h852dp-port-night-xxhdpi",
    )
    fun home_dark_mode_forced_light() {
        setScreen { HomeScreen() }
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun planning_light() {
        acknowledgeDisclaimer()
        setScreen { PlanningScreen() }
        composeRule.onRoot().captureRoboImage()
    }

    // Crop analysing state: pause the test clock before the tap so the
    // 900ms CalmLoading window is captured, not the finished result.
    @Test
    fun planning_analysing_light() {
        acknowledgeDisclaimer()
        setScreen { PlanningScreen(initialTab = 3) }
        composeRule.onAllNodes(hasSetTextAction()).onFirst()
            .performTextInput("2")
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText(string(R.string.crop_recommend))
            .performClick()
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun planning_result_light() {
        acknowledgeDisclaimer()
        setScreen { PlanningScreen() }
        composeRule.onAllNodes(hasSetTextAction()).onFirst()
            .performTextInput("500000")
        composeRule.onNodeWithText(string(R.string.planning_calculate))
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(string(R.string.result_cattle_count))
            .performScrollTo()
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage()
    }

    // খাতা (ledger) lives at the bottom of the কাজ tab; scroll its
    // empty state into view.
    @Test
    fun ledger_light() {
        setScreen { TasksScreen() }
        composeRule.onNodeWithText(string(R.string.records_empty))
            .performScrollTo()
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun help_light() {
        setScreen { HelpScreen() }
        composeRule.onRoot().captureRoboImage()
    }

    // Step-video poster/download state (shed step 1), as on a lesson
    // step screen but isolated so the poster is fully visible.
    @Test
    fun video_light() {
        setScreen {
            Column(modifier = Modifier.padding(24.dp)) {
                VideoDownloadSection(lessonId = "shed", stepIndex = 0)
            }
        }
        composeRule.onRoot().captureRoboImage()
    }

    // Whole shell, onboarded, fresh-install data, Robolectric offline:
    // offline banner + empty-plans Home + bottom nav in one capture.
    @Test
    fun empty_offline_home_light() {
        context().getSharedPreferences("app_state", Context.MODE_PRIVATE)
            .edit().putBoolean("onboarded", true).commit()
        setScreen { AppShell() }
        composeRule.onRoot().captureRoboImage()
    }

    // There is no splash composable: Android 12+ splash is the cream
    // window background + logo_mark (res/values-v31/themes.xml). This
    // mirrors that pair so a logo/background change shows as a diff.
    @Test
    fun splash_logo_light() {
        setScreen {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFEFEE3)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.logo_mark),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier.size(160.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF2C6E49),
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }

    // Adaptive-icon foreground over ic_launcher_background (#FEFEE3),
    // unmasked: launcher masks vary by OEM, the artwork must not.
    @Test
    fun launcher_icon_light() {
        setScreen {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFEFEE3)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(320.dp),
                )
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
