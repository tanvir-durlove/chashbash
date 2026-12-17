package com.tanvir.chashbash.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import android.app.Activity
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Image
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.LanguageStore
import com.tanvir.chashbash.data.LocationStore
import com.tanvir.chashbash.domain.about.AppLinks
import com.tanvir.chashbash.domain.i18n.AppLanguage
import com.tanvir.chashbash.data.SavedPlanStore
import com.tanvir.chashbash.data.isOnline
import com.tanvir.chashbash.domain.offline.CacheFreshness
import com.tanvir.chashbash.domain.offline.CacheState
import java.text.SimpleDateFormat
import java.util.Date
import com.tanvir.chashbash.data.AuthRepository
import com.tanvir.chashbash.domain.auth.AuthState
import com.tanvir.chashbash.feature.auth.LoginScreen
import com.tanvir.chashbash.feature.ads.HomeBannerAd
import com.tanvir.chashbash.feature.location.LocationScreen
import com.tanvir.chashbash.feature.location.districtDisplayName
import com.tanvir.chashbash.ui.DisclaimerDialog
import com.tanvir.chashbash.ui.FieldHorizon
import java.text.NumberFormat
import java.util.Locale
import com.tanvir.chashbash.ui.theme.ChashbashTheme

@Composable
fun HomeScreen(
    onStartPlanning: () -> Unit = {},
    modifier: Modifier = Modifier,
    dataEpoch: Int = 0,
) {
    var showLocationPicker by remember { mutableStateOf(false) }
    var showLogin by remember { mutableStateOf(false) }
    var showDisclaimer by remember { mutableStateOf(false) }
    if (showLogin) {
        LoginScreen(onBack = { showLogin = false }, modifier = modifier)
        return
    }
    if (showLocationPicker) {
        LocationScreen(onDone = { showLocationPicker = false }, modifier = modifier)
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        FieldHorizon()
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text = stringResource(R.string.home_tagline),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 12.dp),
        )
        val homeContext = LocalContext.current
        val district = remember(showLocationPicker, dataEpoch) { LocationStore(homeContext).selected() }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
                .clickable { showLocationPicker = true },
        ) {
            Text(
                text = if (district == null) {
                    stringResource(R.string.home_location_unset)
                } else {
                    stringResource(R.string.home_location_label, districtDisplayName(district)) +
                        " · " + stringResource(R.string.home_location_change)
                },
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
        val authState = remember(showLogin, dataEpoch) { AuthRepository(homeContext).currentState() }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .clickable { showLogin = true },
        ) {
            Text(
                text = when (authState) {
                    is AuthState.SignedIn ->
                        stringResource(R.string.auth_signed_in_as, authState.user.label)
                    AuthState.SignedOut -> stringResource(R.string.auth_login_card)
                },
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
        val languageStore = remember { LanguageStore(homeContext) }
        val currentLanguage = remember { languageStore.selected() }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.home_language_label),
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppLanguage.entries.forEach { language ->
                        val label = stringResource(
                            when (language) {
                                AppLanguage.BANGLA -> R.string.language_bangla
                                AppLanguage.ENGLISH -> R.string.language_english
                            },
                        )
                        if (language == currentLanguage) {
                            Button(onClick = {}, enabled = false) { Text(label) }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    languageStore.save(language)
                                    (homeContext as? Activity)?.recreate()
                                },
                            ) { Text(label) }
                        }
                    }
                }
            }
        }
        if (showDisclaimer) {
            DisclaimerDialog(onDismiss = { showDisclaimer = false })
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .clickable { showDisclaimer = true },
        ) {
            Text(
                text = stringResource(R.string.disclaimer_view_again),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.about_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                // T-18a: a phone may have no browser/mail app; never crash,
                // show the address so the user can open it themselves.
                var linkFailedFor by remember { mutableStateOf<String?>(null) }
                fun openExternal(action: String, uri: String, display: String) {
                    try {
                        homeContext.startActivity(Intent(action, Uri.parse(uri)))
                        linkFailedFor = null
                    } catch (e: ActivityNotFoundException) {
                        linkFailedFor = display
                    }
                }
                TextButton(onClick = {
                    openExternal(
                        Intent.ACTION_VIEW,
                        AppLinks.PRIVACY_POLICY_URL,
                        AppLinks.PRIVACY_POLICY_URL,
                    )
                }) {
                    Text(text = stringResource(R.string.about_privacy_policy))
                }
                TextButton(onClick = {
                    openExternal(
                        Intent.ACTION_VIEW,
                        AppLinks.DELETE_ACCOUNT_URL,
                        AppLinks.DELETE_ACCOUNT_URL,
                    )
                }) {
                    Text(text = stringResource(R.string.about_delete_account))
                }
                TextButton(onClick = {
                    openExternal(
                        Intent.ACTION_SENDTO,
                        AppLinks.CONTACT_MAILTO,
                        AppLinks.CONTACT_EMAIL,
                    )
                }) {
                    Text(text = stringResource(R.string.about_contact))
                }
                linkFailedFor?.let { address ->
                    Text(
                        text = stringResource(R.string.about_link_failed, address),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        Button(
            onClick = onStartPlanning,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
        ) {
            Text(text = stringResource(R.string.home_start_cattle_plan))
        }
        Text(
            text = stringResource(R.string.home_my_plans),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 32.dp, bottom = 12.dp),
        )
        val context = LocalContext.current
        var refreshCount by remember { mutableStateOf(0) }
        val savedPlans = remember(refreshCount, dataEpoch) { SavedPlanStore(context).load() }
        val online = remember(refreshCount) { isOnline(context) }
        if (savedPlans.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Image(
                        painter = painterResource(R.drawable.illustration_empty_plan_seed_plot),
                        contentDescription = stringResource(R.string.illustration_desc),
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                    )
                    Text(
                        text = stringResource(
                            if (online) {
                                R.string.home_no_plans
                            } else {
                                R.string.offline_cache_miss
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (!online) {
                        Button(onClick = { refreshCount++ }) {
                            Text(text = stringResource(R.string.offline_retry))
                        }
                    }
                }
            }
        } else {
            val format = NumberFormat.getNumberInstance(Locale.US)
            savedPlans.forEach { plan ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    Text(
                        text = stringResource(
                            R.string.home_plan_summary,
                            plan.cattleCountMin,
                            plan.cattleCountMax,
                            format.format(plan.setupCostMinBdt),
                            format.format(plan.setupCostMaxBdt),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                    )
                    Text(
                        text = stringResource(
                            R.string.home_plan_saved_on,
                            SimpleDateFormat("yyyy-MM-dd", Locale.US)
                                .format(Date(plan.savedAtEpochMs)),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp),
                    )
                    if (CacheFreshness.assess(
                            plan.savedAtEpochMs,
                            System.currentTimeMillis(),
                        ) == CacheState.STALE
                    ) {
                        Text(
                            text = stringResource(R.string.offline_cache_stale),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp),
                        )
                    }
                    if (plan.usedOwnPrices) {
                        Text(
                            text = stringResource(R.string.planning_own_prices_used),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        )
                    }
                }
            }
        }
        // Only banner placement: bottom of Home (never login/location/triage).
        Spacer(modifier = Modifier.height(16.dp))
        HomeBannerAd(modifier = Modifier.padding(top = 16.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    ChashbashTheme {
        HomeScreen()
    }
}
