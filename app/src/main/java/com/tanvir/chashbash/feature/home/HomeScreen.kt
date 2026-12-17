package com.tanvir.chashbash.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import android.app.Activity
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.ui.platform.LocalConfiguration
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
import com.tanvir.chashbash.data.TrainingProgressStore
import com.tanvir.chashbash.feature.training.lessonChecks
import com.tanvir.chashbash.feature.training.lessonDotStates
import com.tanvir.chashbash.feature.training.lessons
import com.tanvir.chashbash.feature.training.nextLearning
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
import java.text.NumberFormat
import java.util.Locale
import com.tanvir.chashbash.ui.theme.ChashbashTheme

/** Bangla digits in Bangla, Latin digits otherwise. */
private fun bnDigits(text: String, language: String): String {
    if (language == "en") return text
    val digits = "০১২৩৪৫৬৭৮৯"
    // Only Latin digits map: Bangla digits pass through untouched
    // (Char.isDigit() is also true for them; indexing would crash).
    return text.map { ch -> if (ch in '0'..'9') digits[ch - '0'] else ch }.joinToString("")
}

// Design tokens (P0 checklist): card radius 24, CTA 52dp / radius 16 in
// deep green, screen padding 24, gap 12.
private val DeepGreen = Color(0xFF2C6E49)
private val MediumGreen = Color(0xFF4C956C)
private val Cream = Color(0xFFFEFEE3)
private val TonalGreen = Color(0xFFEFF6EC)
private val CardShape = RoundedCornerShape(24.dp)
private val HeroShape = RoundedCornerShape(28.dp)
private val CtaShape = RoundedCornerShape(16.dp)
private val ChipShape = RoundedCornerShape(12.dp)

/** One starting path; [planningTab] matches PlanningScreen's tab order. */
private enum class PathIcon { CATTLE, GOAT, POULTRY, CROP }

private data class StartingPath(
    val planningTab: Int,
    val icon: PathIcon,
    val titleRes: Int,
    val descRes: Int,
)

// Four equal starting paths (T-24a): cattle, goat, poultry and crop are
// all full MVP paths — no single cattle-only CTA, nothing "coming soon".
private val StartingPaths = listOf(
    StartingPath(0, PathIcon.CATTLE, R.string.onboarding_cattle, R.string.onboarding_cattle_desc),
    StartingPath(1, PathIcon.GOAT, R.string.onboarding_goat, R.string.onboarding_goat_desc),
    StartingPath(
        2, PathIcon.POULTRY, R.string.onboarding_poultry, R.string.onboarding_poultry_desc,
    ),
    StartingPath(3, PathIcon.CROP, R.string.onboarding_crop, R.string.onboarding_crop_desc),
)

@Composable
fun HomeScreen(
    onStartPlanning: (planningTab: Int) -> Unit = {},
    onOpenTraining: () -> Unit = {},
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
            // Hero margin 20dp (checklist); 24dp top/bottom breathing room.
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        HomeHero(onOpenTraining = onOpenTraining, dataEpoch = dataEpoch)
        val homeContext = LocalContext.current
        // T-26b: login/account is visible at the top of Home — one tap on
        // "Login করুন" opens LoginScreen; no hunting through the page.
        // Login stays optional: the plan saves on this device either way.
        var authRefresh by remember { mutableStateOf(0) }
        val authState = remember(showLogin, dataEpoch, authRefresh) {
            AuthRepository(homeContext).currentState()
        }
        Card(
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AccountAvatar(
                        initial = (authState as? AuthState.SignedIn)
                            ?.user?.label?.trim()?.firstOrNull()?.uppercase(),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (authState) {
                                is AuthState.SignedIn -> stringResource(
                                    R.string.auth_signed_in_as,
                                    authState.user.label,
                                )
                                AuthState.SignedOut ->
                                    stringResource(R.string.auth_login_card)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(R.string.home_login_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                when (authState) {
                    AuthState.SignedOut -> Button(
                        onClick = { showLogin = true },
                        shape = CtaShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepGreen,
                            contentColor = Cream,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.home_login_cta),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    is AuthState.SignedIn -> Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Button(
                            onClick = { showLogin = true },
                            shape = CtaShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepGreen,
                                contentColor = Cream,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.auth_login_card),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                AuthRepository(homeContext).signOut()
                                authRefresh++
                            },
                            shape = CtaShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                        ) {
                            Text(text = stringResource(R.string.auth_sign_out))
                        }
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.home_start_paths_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 24.dp, bottom = 12.dp),
        )
        StartingPaths.chunked(2).forEach { rowPaths ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                rowPaths.forEach { path ->
                    Card(
                        onClick = { onStartPlanning(path.planningTab) },
                        shape = CardShape,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 148.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = TonalGreen,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    StartingPathIcon(path.icon)
                                }
                            }
                            Text(
                                text = stringResource(path.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = stringResource(path.descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        val district = remember(showLocationPicker, dataEpoch) { LocationStore(homeContext).selected() }
        Card(
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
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
                modifier = Modifier.padding(24.dp),
            )
        }
        val languageStore = remember { LanguageStore(homeContext) }
        val currentLanguage = remember { languageStore.selected() }
        Card(
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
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
                        FilterChip(
                            selected = language == currentLanguage,
                            onClick = {
                                if (language != currentLanguage) {
                                    languageStore.save(language)
                                    (homeContext as? Activity)?.recreate()
                                }
                            },
                            label = { Text(label) },
                            shape = ChipShape,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = TonalGreen,
                                selectedLabelColor = DeepGreen,
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        }
        if (showDisclaimer) {
            DisclaimerDialog(onDismiss = { showDisclaimer = false })
        }
        Card(
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .clickable { showDisclaimer = true },
        ) {
            Text(
                text = stringResource(R.string.disclaimer_view_again),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(24.dp),
            )
        }
        Card(
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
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
        Text(
            text = stringResource(R.string.home_my_plans),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 24.dp, bottom = 12.dp),
        )
        val context = LocalContext.current
        var refreshCount by remember { mutableStateOf(0) }
        val savedPlans = remember(refreshCount, dataEpoch) { SavedPlanStore(context).load() }
        val online = remember(refreshCount) { isOnline(context) }
        if (savedPlans.isEmpty()) {
            Card(
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.illustration_empty_plan_seed_plot),
                        contentDescription = stringResource(R.string.illustration_desc),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(CardShape),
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
                        Button(
                            onClick = { refreshCount++ },
                            shape = CtaShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepGreen,
                                contentColor = Cream,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.offline_retry),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        } else {
            val language = LocalConfiguration.current.locales[0].language
            val format = NumberFormat.getNumberInstance(Locale.US)
            savedPlans.forEach { plan ->
                Card(
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                ) {
                    Text(
                        // %d counts + Locale.US costs; map digits for bn.
                        text = bnDigits(
                            stringResource(
                                R.string.home_plan_summary,
                                plan.cattleCountMin,
                                plan.cattleCountMax,
                                format.format(plan.setupCostMinBdt),
                                format.format(plan.setupCostMaxBdt),
                            ),
                            language,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp),
                    )
                    Text(
                        text = stringResource(
                            R.string.home_plan_saved_on,
                            bnDigits(
                                SimpleDateFormat("yyyy-MM-dd", Locale.US)
                                    .format(Date(plan.savedAtEpochMs)),
                                language,
                            ),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp),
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
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp),
                        )
                    }
                    if (plan.usedOwnPrices) {
                        Text(
                            text = stringResource(R.string.planning_own_prices_used),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                        )
                    }
                }
            }
        }
        // Only banner placement: bottom of Home (never login/location/triage).
        Spacer(modifier = Modifier.height(12.dp))
        HomeBannerAd(modifier = Modifier.padding(top = 12.dp))
    }
}


/**
 * Home hero (P0 checklist anatomy): deep green, radius 28, padding 24 —
 * eyebrow (আজকের ধাপ, 13sp cream 70%), serif headline 26/34 cream,
 * sub 16/24 cream 85%, stitch-dot progress of the next lesson, field
 * horizon (sun + wave lines), cream CTA 52dp / radius 16 / deep text.
 * Progress is the real next learning step, never a decorative fake.
 */
@Composable
private fun HomeHero(onOpenTraining: () -> Unit, dataEpoch: Int) {
    val context = LocalContext.current
    val store = remember { TrainingProgressStore(context) }
    val completedLessons = remember(dataEpoch) { store.completedLessonIds() }
    val completedSteps = remember(dataEpoch) { store.completedStepIds() }
    val next = remember(dataEpoch) { nextLearning(lessons, completedSteps, completedLessons) }
    Card(
        shape = HeroShape,
        colors = CardDefaults.cardColors(containerColor = DeepGreen, contentColor = Cream),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.training_today_step),
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.2.sp,
                color = Cream.copy(alpha = 0.7f),
            )
            Text(
                text = if (next != null) {
                    stringResource(next.lesson.titleRes)
                } else {
                    stringResource(R.string.training_all_done_title)
                },
                style = MaterialTheme.typography.displayMedium,
                color = Cream,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val subRes = when {
                next == null -> R.string.training_all_done_body
                next.isCheck -> lessonChecks[next.lesson.id] ?: R.string.home_tagline
                else -> next.lesson.stepRes[next.stepIndex]
            }
            Text(
                text = stringResource(subRes),
                style = MaterialTheme.typography.bodyMedium,
                color = Cream.copy(alpha = 0.85f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            // Stitch dots: done = cream, current = larger cream,
            // upcoming = cream 30% (nakshi-kantha stitch on deep green).
            val dots = if (next != null) {
                lessonDotStates(next.lesson, completedSteps)
            } else {
                lessons.lastOrNull()?.let { lessonDotStates(it, completedSteps) }
                    ?: emptyList()
            }
            if (dots.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dots.forEachIndexed { index, done ->
                        val isCurrent = next != null && !next.isCheck && index == next.stepIndex
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 12.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        done || isCurrent -> Cream
                                        else -> Cream.copy(alpha = 0.3f)
                                    },
                                ),
                        )
                    }
                }
            }
            FieldHorizonStrip()
            Button(
                onClick = onOpenTraining,
                shape = CtaShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Cream,
                    contentColor = DeepGreen,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = stringResource(R.string.training_start),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

/** Field horizon inside the hero: sun over two wave lines (logo geometry). */
@Composable
private fun FieldHorizonStrip() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        val w = size.width
        val h = size.height
        // Sun, medium green, right of centre like the brand mark.
        drawCircle(
            color = MediumGreen,
            radius = h * 0.22f,
            center = Offset(w * 0.72f, h * 0.34f),
        )
        // Two field wave lines, cream, round caps.
        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.68f)
                quadraticBezierTo(w * 0.25f, h * 0.50f, w * 0.50f, h * 0.68f)
                quadraticBezierTo(w * 0.75f, h * 0.86f, w, h * 0.68f)
            },
            color = Cream,
            style = stroke,
        )
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.92f)
                quadraticBezierTo(w * 0.25f, h * 0.74f, w * 0.50f, h * 0.92f)
                quadraticBezierTo(w * 0.75f, h * 1.10f, w, h * 0.92f)
            },
            color = Cream.copy(alpha = 0.55f),
            style = stroke,
        )
    }
}

/**
 * Starting-path icons: one consistent 2dp rounded-stroke family drawn on
 * Canvas (cattle / goat / poultry / crop) — no emoji.
 */
@Composable
private fun StartingPathIcon(icon: PathIcon) {
    Canvas(modifier = Modifier.size(28.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun path(block: Path.() -> Unit) =
            drawPath(path = Path().apply(block), color = DeepGreen, style = stroke)
        fun dot(x: Float, y: Float) = drawCircle(
            color = DeepGreen,
            radius = 1.6.dp.toPx(),
            center = Offset(w * x, h * y),
        )
        when (icon) {
            PathIcon.CATTLE -> {
                // Horns and ears.
                path {
                    moveTo(w * 0.30f, h * 0.30f)
                    quadraticBezierTo(w * 0.16f, h * 0.18f, w * 0.10f, h * 0.30f)
                    moveTo(w * 0.70f, h * 0.30f)
                    quadraticBezierTo(w * 0.84f, h * 0.18f, w * 0.90f, h * 0.30f)
                }
                // Head and muzzle.
                path {
                    moveTo(w * 0.30f, h * 0.26f)
                    lineTo(w * 0.70f, h * 0.26f)
                    lineTo(w * 0.66f, h * 0.62f)
                    quadraticBezierTo(w * 0.66f, h * 0.84f, w * 0.50f, h * 0.84f)
                    quadraticBezierTo(w * 0.34f, h * 0.84f, w * 0.34f, h * 0.62f)
                    close()
                }
                dot(0.43f, 0.46f)
                dot(0.57f, 0.46f)
                dot(0.44f, 0.72f)
                dot(0.56f, 0.72f)
            }
            PathIcon.GOAT -> {
                // Swept horns.
                path {
                    moveTo(w * 0.38f, h * 0.28f)
                    quadraticBezierTo(w * 0.22f, h * 0.10f, w * 0.12f, h * 0.16f)
                    moveTo(w * 0.62f, h * 0.28f)
                    quadraticBezierTo(w * 0.78f, h * 0.10f, w * 0.88f, h * 0.16f)
                }
                // Narrow head and beard.
                path {
                    moveTo(w * 0.36f, h * 0.26f)
                    lineTo(w * 0.64f, h * 0.26f)
                    lineTo(w * 0.58f, h * 0.66f)
                    lineTo(w * 0.50f, h * 0.92f)
                    lineTo(w * 0.42f, h * 0.66f)
                    close()
                }
                dot(0.44f, 0.44f)
                dot(0.56f, 0.44f)
            }
            PathIcon.POULTRY -> {
                // Body, tail, comb and beak.
                path {
                    moveTo(w * 0.22f, h * 0.78f)
                    quadraticBezierTo(w * 0.14f, h * 0.52f, w * 0.34f, h * 0.42f)
                    quadraticBezierTo(w * 0.30f, h * 0.24f, w * 0.48f, h * 0.22f)
                    quadraticBezierTo(w * 0.66f, h * 0.20f, w * 0.68f, h * 0.38f)
                    quadraticBezierTo(w * 0.86f, h * 0.52f, w * 0.80f, h * 0.78f)
                    close()
                }
                path {
                    moveTo(w * 0.68f, h * 0.34f)
                    lineTo(w * 0.86f, h * 0.42f)
                    lineTo(w * 0.68f, h * 0.48f)
                }
                path {
                    moveTo(w * 0.40f, h * 0.22f)
                    quadraticBezierTo(w * 0.42f, h * 0.08f, w * 0.52f, h * 0.14f)
                    quadraticBezierTo(w * 0.60f, h * 0.06f, w * 0.64f, h * 0.18f)
                }
                dot(0.56f, 0.36f)
            }
            PathIcon.CROP -> {
                // Stem with two leaves and a grain head.
                path {
                    moveTo(w * 0.50f, h * 0.92f)
                    lineTo(w * 0.50f, h * 0.34f)
                }
                path {
                    moveTo(w * 0.50f, h * 0.66f)
                    quadraticBezierTo(w * 0.24f, h * 0.64f, w * 0.16f, h * 0.42f)
                    quadraticBezierTo(w * 0.40f, h * 0.44f, w * 0.50f, h * 0.66f)
                    moveTo(w * 0.50f, h * 0.56f)
                    quadraticBezierTo(w * 0.76f, h * 0.54f, w * 0.84f, h * 0.32f)
                    quadraticBezierTo(w * 0.60f, h * 0.34f, w * 0.50f, h * 0.56f)
                }
                path {
                    moveTo(w * 0.50f, h * 0.34f)
                    quadraticBezierTo(w * 0.36f, h * 0.24f, w * 0.38f, h * 0.10f)
                    quadraticBezierTo(w * 0.50f, h * 0.16f, w * 0.50f, h * 0.34f)
                    quadraticBezierTo(w * 0.50f, h * 0.16f, w * 0.62f, h * 0.10f)
                    quadraticBezierTo(w * 0.64f, h * 0.24f, w * 0.50f, h * 0.34f)
                }
            }
        }
    }
}

/** Account avatar: the signed-in initial, or a drawn person glyph. */
@Composable
private fun AccountAvatar(initial: String?) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(DeepGreen),
        contentAlignment = Alignment.Center,
    ) {
        if (initial != null) {
            Text(
                text = initial,
                color = Cream,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        } else {
            Canvas(modifier = Modifier.size(48.dp)) {
                // Head and shoulders, clipped by the circle above.
                drawCircle(
                    color = Cream,
                    radius = size.minDimension * 0.16f,
                    center = Offset(size.width / 2f, size.height * 0.38f),
                )
                drawCircle(
                    color = Cream,
                    radius = size.minDimension * 0.30f,
                    center = Offset(size.width / 2f, size.height * 1.02f),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    ChashbashTheme {
        HomeScreen()
    }
}
