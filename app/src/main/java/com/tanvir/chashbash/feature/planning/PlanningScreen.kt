package com.tanvir.chashbash.feature.planning

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.DisclaimerStore
import com.tanvir.chashbash.domain.model.PriceRange
import com.tanvir.chashbash.domain.planning.DisclaimerPolicy
import com.tanvir.chashbash.ui.CalmLoading
import com.tanvir.chashbash.ui.DisclaimerDialog
import com.tanvir.chashbash.ui.FieldHorizon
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
    var analysing by rememberSaveable { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Living-scene header: the field horizon grows in once on entry
        // (sun rises, seedlings grow), then rests — no infinite motion.
        val growth = remember { Animatable(0.2f) }
        LaunchedEffect(Unit) {
            growth.animateTo(0.55f, tween(1400, easing = FastOutSlowInEasing))
        }
        FieldHorizon(
            growth = growth.value,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(24.dp))
                .height(110.dp),
        )
        // All four tabs share the width equally with short labels, so
        // nothing is cut off or hidden behind a horizontal scroll at
        // 393dp (P0 screenshot FAIL: crop tab was off-screen).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val tabs = listOf(
                R.string.planning_tab_cattle_short,
                R.string.planning_tab_goat_short,
                R.string.planning_tab_poultry_short,
                R.string.planning_tab_crop_short,
            )
            tabs.forEachIndexed { index, labelRes ->
                PlanningChip(
                    selected = tab == index,
                    onClick = { tab = index },
                    label = {
                        Text(
                            text = stringResource(labelRes),
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        when (tab) {
            0 -> CattlePlanningScreen(dataEpoch = dataEpoch)
            1 -> SmallLivestockPlanningScreen(isGoat = true)
            2 -> SmallLivestockPlanningScreen(isGoat = false)
            else -> CropPlanningScreen(onAnalysingChange = { analysing = it })
        }
    }
    if (analysing) {
        // True full-screen analysing state: covers the horizon header,
        // the four tabs and the form (Design v3 FAIL was horizon+tabs
        // still visible above a loading cover inside the crop tab).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ChashbashColors.Background)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {},
            contentAlignment = Alignment.Center,
        ) {
            CalmLoading()
        }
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
    modifier: Modifier = Modifier,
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
        modifier = modifier.heightIn(min = 48.dp),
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

/** App language for digit localisation, same source training uses. */
@Composable
internal fun planningLanguage(): String =
    LocalConfiguration.current.locales[0].language

/**
 * Bangla digits in Bangla, Latin digits in English. Duplicate of the
 * training helper (internal to feature.training) so planning results
 * never show Latin numerals in the Bangla UI. Only Latin digits map:
 * Char.isDigit() is also true for Bangla digits.
 */
internal fun localizePlanningDigits(text: String, language: String): String {
    if (language == "en") return text
    val bnDigits = "০১২৩৪৫৬৭৮৯"
    return text.map { ch -> if (ch in '0'..'9') bnDigits[ch - '0'] else ch }
        .joinToString("")
}


/**
 * Displays typed Latin digits as Bangla numerals in the Bangla UI
 * (৫০০০০০, not 500000) while the stored value stays Latin for parsing.
 * One-to-one character mapping, so offsets map identically.
 */
internal class BanglaDigitsVisualTransformation(
    private val language: String,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(
            AnnotatedString(localizePlanningDigits(text.text, language)),
            OffsetMapping.Identity,
        )
}

/** Normalises typed Bangla digits to Latin so parsing never breaks. */
internal fun normalizeTypedDigits(text: String): String {
    val bnDigits = "০১২৩৪৫৬৭৮৯"
    return text.map { ch ->
        val idx = bnDigits.indexOf(ch)
        if (idx >= 0) '0' + idx else ch
    }.joinToString("")
}

/** Grouped number with localised digits, e.g. ৫০০,০০০ in Bangla. */
internal fun formatPlanningNumber(value: Long, language: String): String =
    localizePlanningDigits(
        NumberFormat.getNumberInstance(Locale.US).format(value),
        language,
    )

internal fun formatPlanningNumber(value: Int, language: String): String =
    formatPlanningNumber(value.toLong(), language)

/** Money range with localised digits, e.g. ৳১৪১,০০০–৳২১০,০০০. */
internal fun formatPlanningMoneyRange(range: PriceRange, language: String): String =
    "৳${formatPlanningNumber(range.minBdt, language)}" +
        "–৳${formatPlanningNumber(range.maxBdt, language)}"

/** Plain count/size range with localised digits, e.g. ১–২. */
internal fun formatPlanningRange(first: Int, last: Int, language: String): String =
    "${formatPlanningNumber(first, language)}–${formatPlanningNumber(last, language)}"

/**
 * Budget slider synced two ways with the budget text field: dragging
 * writes the rounded amount into the field, typing moves the thumb
 * (clamped to the slider range; the typed value itself is kept as-is).
 * The amount readout and the field display use Bangla digits.
 */
@Composable
internal fun BudgetSlider(
    amountText: String,
    onAmountChange: (String) -> Unit,
    minBdt: Long,
    maxBdt: Long,
    stepBdt: Long,
    language: String,
) {
    val amount = amountText.toLongOrNull()?.coerceIn(minBdt, maxBdt) ?: minBdt
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.planning_budget_label),
                style = MaterialTheme.typography.titleSmall,
                color = ChashbashColors.TextSecondary,
            )
            Text(
                text = "৳${formatPlanningNumber(amount, language)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = ChashbashColors.Primary,
            )
        }
        Slider(
            value = amount.toFloat(),
            onValueChange = { raw ->
                val rounded = (raw.toDouble() / stepBdt).roundToLong() * stepBdt
                onAmountChange(rounded.coerceIn(minBdt, maxBdt).toString())
            },
            valueRange = minBdt.toFloat()..maxBdt.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = ChashbashColors.Primary,
                activeTrackColor = ChashbashColors.Secondary,
                inactiveTrackColor = ChashbashColors.SurfaceTonal,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "৳${formatPlanningNumber(minBdt, language)}",
                style = MaterialTheme.typography.bodySmall,
                color = ChashbashColors.TextSecondary,
            )
            Text(
                text = "৳${formatPlanningNumber(maxBdt, language)}",
                style = MaterialTheme.typography.bodySmall,
                color = ChashbashColors.TextSecondary,
            )
        }
    }
}

/**
 * Result range ribbon: a min–max gradient bar with low / midway / high
 * scenario markers and amounts under it, so the spread of the estimate
 * is visible at a glance instead of only as two numbers.
 */
@Composable
internal fun RangeRibbon(range: PriceRange, language: String) {
    val midBdt = (range.minBdt + range.maxBdt) / 2
    val scenarios = listOf(
        R.string.planning_scenario_low to range.minBdt,
        R.string.planning_scenario_mid to midBdt,
        R.string.planning_scenario_high to range.maxBdt,
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                ChashbashColors.Secondary.copy(alpha = 0.45f),
                                ChashbashColors.Primary,
                            ),
                        ),
                    ),
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                scenarios.forEachIndexed { index, _ ->
                    Box(
                        modifier = Modifier
                            .size(if (index == 1) 18.dp else 14.dp)
                            .clip(CircleShape)
                            .background(ChashbashColors.Primary)
                            .border(2.dp, ChashbashColors.Surface, CircleShape),
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            scenarios.forEachIndexed { index, (labelRes, amountBdt) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = when (index) {
                        0 -> Alignment.Start
                        1 -> Alignment.CenterHorizontally
                        else -> Alignment.End
                    },
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = ChashbashColors.TextSecondary,
                    )
                    Text(
                        text = "৳${formatPlanningNumber(amountBdt, language)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ChashbashColors.Primary,
                    )
                }
            }
        }
    }
}
