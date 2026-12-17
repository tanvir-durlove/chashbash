package com.tanvir.chashbash.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.feature.auth.LoginScreen

// Design tokens (P0 checklist): card radius 24, CTA 52dp / radius 16 in
// deep green, screen padding 24, gap 12.
private val DeepGreen = Color(0xFF2C6E49)
private val Cream = Color(0xFFFEFEE3)
private val CardShape = RoundedCornerShape(24.dp)
private val CtaShape = RoundedCornerShape(16.dp)

/** One starting path; [planningTab] matches PlanningScreen's tab order. */
private data class StartingPath(
    val planningTab: Int,
    val iconRes: Int,
    val titleRes: Int,
    val descRes: Int,
)

// Brand line icons (cream on deep green), never emoji glyphs.
private val StartingPaths = listOf(
    StartingPath(0, R.drawable.icon_path_cattle, R.string.onboarding_cattle, R.string.onboarding_cattle_desc),
    StartingPath(1, R.drawable.icon_path_goat, R.string.onboarding_goat, R.string.onboarding_goat_desc),
    StartingPath(2, R.drawable.icon_path_poultry, R.string.onboarding_poultry, R.string.onboarding_poultry_desc),
    StartingPath(3, R.drawable.icon_path_crop, R.string.onboarding_crop, R.string.onboarding_crop_desc),
)

/**
 * One question per screen; value before login. [onDone] receives the
 * planning tab of the chosen starting path (0 cattle, 1 goat, 2 poultry,
 * 3 crop) so the card tap lands on the right planning tab (T-23a).
 * Login is a secondary entry only — never a gate (T-26b): the plan saves
 * on this device and login can happen later from Home.
 */
@Composable
fun OnboardingScreen(
    onDone: (planningTab: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by rememberSaveable { mutableStateOf(0) }
    var showLogin by rememberSaveable { mutableStateOf(false) }
    if (showLogin) {
        LoginScreen(onBack = { showLogin = false }, modifier = modifier)
        return
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (step) {
            0 -> {
                Image(
                    painter = painterResource(R.drawable.illustration_onboarding_dawn_field),
                    contentDescription = stringResource(R.string.illustration_desc),
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                )
                Image(
                    painter = painterResource(R.drawable.logo_mark),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(80.dp),
                )
                Text(
                    text = stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(text = stringResource(R.string.onboarding_subtitle))
                Text(
                    text = stringResource(R.string.onboarding_login_assurance),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = { step = 1 },
                    shape = CtaShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepGreen,
                        contentColor = Cream,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(text = stringResource(R.string.onboarding_start))
                }
                // Secondary login entry: visible, but never in the way.
                OutlinedButton(
                    onClick = { showLogin = true },
                    shape = CtaShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(text = stringResource(R.string.onboarding_login_entry))
                }
            }
            else -> {
                Text(
                    text = stringResource(R.string.onboarding_choose),
                    style = MaterialTheme.typography.headlineSmall,
                )
                // Four equal starting paths — cattle, goat, poultry and
                // crop are all full MVP paths; none is "coming soon".
                StartingPaths.forEach { path ->
                    Card(
                        onClick = { onDone(path.planningTab) },
                        shape = CardShape,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = DeepGreen,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Image(
                                    painter = painterResource(path.iconRes),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(28.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(path.titleRes),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = stringResource(path.descRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            Text(
                                text = "›",
                                style = MaterialTheme.typography.headlineSmall,
                                color = DeepGreen,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.onboarding_login_assurance),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = { showLogin = true },
                    shape = CtaShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(text = stringResource(R.string.onboarding_login_entry))
                }
            }
        }
    }
}
