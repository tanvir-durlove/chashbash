package com.tanvir.chashbash.feature.planning

import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.tanvir.chashbash.domain.planning.Confidence
import com.tanvir.chashbash.domain.planning.DataArea
import com.tanvir.chashbash.domain.planning.DataProvenance
import com.tanvir.chashbash.domain.planning.DataSource
import com.tanvir.chashbash.ui.theme.ChashbashTheme
import java.time.LocalDate
import java.util.Locale
import org.junit.Rule
import org.junit.Test

/**
 * Provenance labelling (Testing ticket T-1a): research figures must say
 * they cover all Bangladesh, never the user's selected district; figures
 * from the user's own prices must be labelled as user-provided.
 */
class ProvenanceInfoTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun researchData_showsAllBangladesh_notSelectedDistrict() {
        composeRule.setContent {
            BanglaLocale {
                ChashbashTheme {
                ProvenanceInfo(
                    provenance = DataProvenance.RESEARCH_SEED,
                    areaName = "ঢাকা",
                )
                }
            }
        }
        composeRule.onNodeWithText("সারা বাংলাদেশ", substring = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("ঢাকা", substring = true)
            .assertDoesNotExist()
    }

    @Test
    fun manualPrice_showsUserProvidedLabel() {
        composeRule.setContent {
            BanglaLocale {
                ChashbashTheme {
                ProvenanceInfo(
                    provenance = DataProvenance(
                        source = DataSource.USER_PROVIDED,
                        dataDate = LocalDate.now(),
                        area = DataArea.USER_AREA,
                        confidence = Confidence.HIGH,
                    ),
                    areaName = "ঢাকা",
                )
                }
            }
        }
        composeRule.onNodeWithText("আপনার দেওয়া দাম", substring = true)
            .assertIsDisplayed()
    }
}

/** App default language is Bangla; pin it so assertions are locale-stable. */
@androidx.compose.runtime.Composable
private fun BanglaLocale(content: @androidx.compose.runtime.Composable () -> Unit) {
    val configuration = Configuration(LocalConfiguration.current).apply {
        setLocale(Locale.forLanguageTag("bn"))
    }
    val context = LocalContext.current.createConfigurationContext(configuration)
    CompositionLocalProvider(
        LocalConfiguration provides configuration,
        LocalContext provides context,
    ) {
        content()
    }
}
