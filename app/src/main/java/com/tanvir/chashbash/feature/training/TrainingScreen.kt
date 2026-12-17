package com.tanvir.chashbash.feature.training

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.TrainingProgressStore
import com.tanvir.chashbash.domain.ads.AdPlacement
import com.tanvir.chashbash.feature.ads.AdsManager
import com.tanvir.chashbash.feature.ads.findActivity

internal enum class LessonTrack { CATTLE, GOAT, POULTRY, CROP }

internal data class Lesson(
    val id: String,
    val track: LessonTrack,
    val titleRes: Int,
    val stepRes: List<Int>,
    /**
     * Research-based detailed info for this lesson (measurements, ranges,
     * source/confidence). Rule: every video topic's research findings also
     * live here as text, so the information is available without watching
     * the video. See docs/training-videos.md.
     */
    val detailRes: List<Int> = emptyList(),
    /**
     * Per-step slice of [detailRes] (step index -> detail strings), so
     * each step screen shows that step's research basis instead of the
     * whole list only at the check stage (Minor 4). Steps without an
     * entry show no research section.
     */
    val stepDetailRes: Map<Int, List<Int>> = emptyMap(),
    /** Source/date/confidence line shown under any research detail. */
    val detailSourceRes: Int? = null,
)

/**
 * Lesson paths: cattle, goat, poultry, crop. Spoon-fed structure
 * (Tanvir, 2026-12-15): small steps, one concept per step, simple
 * language with example/measurement, a small check/task at the end of
 * each lesson, progress tracked per step and per lesson, persisted
 * locally. Research findings also live in lesson detail text.
 */
internal val lessons = listOf(
    Lesson(
        "shed", LessonTrack.CATTLE, R.string.lesson_shed,
        listOf(
            R.string.lesson_shed_step1,
            R.string.lesson_shed_detail1,
            R.string.lesson_shed_step2,
            R.string.lesson_shed_detail4,
            R.string.lesson_shed_detail6,
            R.string.lesson_shed_step3,
        ),
        detailRes = listOf(
            R.string.lesson_shed_detail1,
            R.string.lesson_shed_detail2,
            R.string.lesson_shed_detail3,
            R.string.lesson_shed_detail4,
            R.string.lesson_shed_detail5,
            R.string.lesson_shed_detail6,
            R.string.lesson_shed_detail7,
            R.string.lesson_shed_detail8,
            R.string.lesson_shed_source,
        ),
        // Each step's own research basis (Minor 4); the check stage
        // still shows the full list above for review.
        stepDetailRes = mapOf(
            // Site choice: roof height/ventilation and raised floor.
            0 to listOf(R.string.lesson_shed_detail5),
            // Lying space: the common sizing mistakes to avoid.
            1 to listOf(R.string.lesson_shed_detail8),
            // Separate lying/feeding areas, non-slip floor: trough + drain slope.
            2 to listOf(R.string.lesson_shed_detail2, R.string.lesson_shed_detail3),
            // Passage/shed width: total covered area per cow.
            3 to listOf(R.string.lesson_shed_detail6),
            // Area per cow: netting the open sides, calf space.
            4 to listOf(R.string.lesson_shed_detail7),
            // Drain and water plan: drain width/slope and trough/water.
            5 to listOf(R.string.lesson_shed_detail3, R.string.lesson_shed_detail2),
        ),
        detailSourceRes = R.string.lesson_shed_source,
    ),
    Lesson(
        "buying", LessonTrack.CATTLE, R.string.lesson_buying,
        listOf(R.string.lesson_buying_step1, R.string.lesson_buying_step2, R.string.lesson_buying_step3),
        detailRes = listOf(
            R.string.lesson_cattle_buying_detail1,
            R.string.lesson_cattle_buying_detail2,
            R.string.lesson_cattle_buying_detail3,
            R.string.lesson_cattle_buying_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_cattle_buying_detail1),
            1 to listOf(R.string.lesson_cattle_buying_detail2),
            2 to listOf(R.string.lesson_cattle_buying_detail3),
        ),
        detailSourceRes = R.string.lesson_cattle_buying_source,
    ),
    Lesson(
        "feed", LessonTrack.CATTLE, R.string.lesson_feed,
        listOf(R.string.lesson_feed_step1, R.string.lesson_feed_step2, R.string.lesson_feed_step3),
        detailRes = listOf(
            R.string.lesson_cattle_feed_detail1,
            R.string.lesson_cattle_feed_detail2,
            R.string.lesson_cattle_feed_detail3,
            R.string.lesson_cattle_feed_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_cattle_feed_detail1),
            1 to listOf(R.string.lesson_cattle_feed_detail2),
            2 to listOf(R.string.lesson_cattle_feed_detail3),
        ),
        detailSourceRes = R.string.lesson_cattle_feed_source,
    ),
    Lesson(
        "health", LessonTrack.CATTLE, R.string.lesson_health,
        listOf(R.string.lesson_health_step1, R.string.lesson_health_step2, R.string.lesson_health_step3),
        detailRes = listOf(
            R.string.lesson_cattle_health_detail1,
            R.string.lesson_cattle_health_detail2,
            R.string.lesson_cattle_health_detail3,
            R.string.lesson_cattle_health_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_cattle_health_detail1),
            1 to listOf(R.string.lesson_cattle_health_detail2),
            2 to listOf(R.string.lesson_cattle_health_detail3),
        ),
        detailSourceRes = R.string.lesson_cattle_health_source,
    ),
    Lesson(
        "milk", LessonTrack.CATTLE, R.string.lesson_milk,
        listOf(R.string.lesson_milk_step1, R.string.lesson_milk_step2, R.string.lesson_milk_step3),
        detailRes = listOf(
            R.string.lesson_cattle_milk_detail1,
            R.string.lesson_cattle_milk_detail2,
            R.string.lesson_cattle_milk_detail3,
            R.string.lesson_cattle_milk_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_cattle_milk_detail1),
            1 to listOf(R.string.lesson_cattle_milk_detail2),
            2 to listOf(R.string.lesson_cattle_milk_detail3),
        ),
        detailSourceRes = R.string.lesson_cattle_milk_source,
    ),
    Lesson(
        "records", LessonTrack.CATTLE, R.string.lesson_records,
        listOf(R.string.lesson_records_step1, R.string.lesson_records_step2, R.string.lesson_records_step3),
        detailRes = listOf(
            R.string.lesson_cattle_records_detail1,
            R.string.lesson_cattle_records_detail2,
            R.string.lesson_cattle_records_detail3,
            R.string.lesson_cattle_records_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_cattle_records_detail1),
            1 to listOf(R.string.lesson_cattle_records_detail2),
            2 to listOf(R.string.lesson_cattle_records_detail3),
        ),
        detailSourceRes = R.string.lesson_cattle_records_source,
    ),
    Lesson(
        "goat_shed", LessonTrack.GOAT, R.string.lesson_goat_shed,
        listOf(R.string.lesson_goat_shed_step1, R.string.lesson_goat_shed_step2, R.string.lesson_goat_shed_step3),
        detailRes = listOf(
            R.string.lesson_goat_shed_detail1,
            R.string.lesson_goat_shed_detail2,
            R.string.lesson_goat_shed_detail3,
            R.string.lesson_goat_shed_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_goat_shed_detail1),
            1 to listOf(R.string.lesson_goat_shed_detail2),
            2 to listOf(R.string.lesson_goat_shed_detail3),
        ),
        detailSourceRes = R.string.lesson_goat_shed_source,
    ),
    Lesson(
        "goat_buying", LessonTrack.GOAT, R.string.lesson_goat_buying,
        listOf(R.string.lesson_goat_buying_step1, R.string.lesson_goat_buying_step2, R.string.lesson_goat_buying_step3),
        detailRes = listOf(
            R.string.lesson_goat_buying_detail1,
            R.string.lesson_goat_buying_detail2,
            R.string.lesson_goat_buying_detail3,
            R.string.lesson_goat_buying_detail4,
            R.string.lesson_goat_buying_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_goat_buying_detail1, R.string.lesson_goat_buying_detail2),
            1 to listOf(R.string.lesson_goat_buying_detail3),
            2 to listOf(R.string.lesson_goat_buying_detail4),
        ),
        detailSourceRes = R.string.lesson_goat_buying_source,
    ),
    Lesson(
        "goat_feed", LessonTrack.GOAT, R.string.lesson_goat_feed,
        listOf(R.string.lesson_goat_feed_step1, R.string.lesson_goat_feed_step2, R.string.lesson_goat_feed_step3),
        detailRes = listOf(
            R.string.lesson_goat_feed_detail1,
            R.string.lesson_goat_feed_detail2,
            R.string.lesson_goat_feed_detail3,
            R.string.lesson_goat_feed_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_goat_feed_detail1),
            1 to listOf(R.string.lesson_goat_feed_detail2),
            2 to listOf(R.string.lesson_goat_feed_detail3),
        ),
        detailSourceRes = R.string.lesson_goat_feed_source,
    ),
    Lesson(
        "goat_breeding", LessonTrack.GOAT, R.string.lesson_goat_breeding,
        listOf(R.string.lesson_goat_breeding_step1, R.string.lesson_goat_breeding_step2, R.string.lesson_goat_breeding_step3),
        detailRes = listOf(
            R.string.lesson_goat_breeding_detail1,
            R.string.lesson_goat_breeding_detail2,
            R.string.lesson_goat_breeding_detail3,
            R.string.lesson_goat_breeding_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_goat_breeding_detail1),
            1 to listOf(R.string.lesson_goat_breeding_detail2),
            2 to listOf(R.string.lesson_goat_breeding_detail3),
        ),
        detailSourceRes = R.string.lesson_goat_breeding_source,
    ),
    Lesson(
        "goat_health", LessonTrack.GOAT, R.string.lesson_goat_health,
        listOf(R.string.lesson_goat_health_step1, R.string.lesson_goat_health_step2, R.string.lesson_goat_health_step3),
        detailRes = listOf(
            R.string.lesson_goat_health_detail1,
            R.string.lesson_goat_health_detail2,
            R.string.lesson_goat_health_detail3,
            R.string.lesson_goat_health_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_goat_health_detail1),
            1 to listOf(R.string.lesson_goat_health_detail2),
            2 to listOf(R.string.lesson_goat_health_detail3),
        ),
        detailSourceRes = R.string.lesson_goat_health_source,
    ),
    Lesson(
        "goat_records", LessonTrack.GOAT, R.string.lesson_goat_records,
        listOf(R.string.lesson_goat_records_step1, R.string.lesson_goat_records_step2, R.string.lesson_goat_records_step3),
        detailRes = listOf(
            R.string.lesson_goat_records_detail1,
            R.string.lesson_goat_records_detail2,
            R.string.lesson_goat_records_detail3,
            R.string.lesson_goat_records_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_goat_records_detail1),
            1 to listOf(R.string.lesson_goat_records_detail2),
            2 to listOf(R.string.lesson_goat_records_detail3),
        ),
        detailSourceRes = R.string.lesson_goat_records_source,
    ),
    Lesson(
        "poultry_shed", LessonTrack.POULTRY, R.string.lesson_poultry_shed,
        listOf(R.string.lesson_poultry_shed_step1, R.string.lesson_poultry_shed_step2, R.string.lesson_poultry_shed_step3),
        detailRes = listOf(
            R.string.lesson_poultry_shed_detail1,
            R.string.lesson_poultry_shed_detail2,
            R.string.lesson_poultry_shed_detail3,
            R.string.lesson_poultry_shed_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_poultry_shed_detail1),
            1 to listOf(R.string.lesson_poultry_shed_detail2),
            2 to listOf(R.string.lesson_poultry_shed_detail3),
        ),
        detailSourceRes = R.string.lesson_poultry_shed_source,
    ),
    Lesson(
        "poultry_chick", LessonTrack.POULTRY, R.string.lesson_poultry_chick,
        listOf(R.string.lesson_poultry_chick_step1, R.string.lesson_poultry_chick_step2, R.string.lesson_poultry_chick_step3),
        detailRes = listOf(
            R.string.lesson_poultry_chick_detail1,
            R.string.lesson_poultry_chick_detail2,
            R.string.lesson_poultry_chick_detail3,
            R.string.lesson_poultry_chick_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_poultry_chick_detail1),
            1 to listOf(R.string.lesson_poultry_chick_detail2),
            2 to listOf(R.string.lesson_poultry_chick_detail3),
        ),
        detailSourceRes = R.string.lesson_poultry_chick_source,
    ),
    Lesson(
        "poultry_feed", LessonTrack.POULTRY, R.string.lesson_poultry_feed,
        listOf(R.string.lesson_poultry_feed_step1, R.string.lesson_poultry_feed_step2, R.string.lesson_poultry_feed_step3),
        detailRes = listOf(
            R.string.lesson_poultry_feed_detail1,
            R.string.lesson_poultry_feed_detail2,
            R.string.lesson_poultry_feed_detail3,
            R.string.lesson_poultry_feed_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_poultry_feed_detail1),
            1 to listOf(R.string.lesson_poultry_feed_detail2),
            2 to listOf(R.string.lesson_poultry_feed_detail3),
        ),
        detailSourceRes = R.string.lesson_poultry_feed_source,
    ),
    Lesson(
        "poultry_health", LessonTrack.POULTRY, R.string.lesson_poultry_health,
        listOf(R.string.lesson_poultry_health_step1, R.string.lesson_poultry_health_step2, R.string.lesson_poultry_health_step3),
        detailRes = listOf(
            R.string.lesson_poultry_health_detail1,
            R.string.lesson_poultry_health_detail2,
            R.string.lesson_poultry_health_detail3,
            R.string.lesson_poultry_health_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_poultry_health_detail1),
            1 to listOf(R.string.lesson_poultry_health_detail2),
            2 to listOf(R.string.lesson_poultry_health_detail3),
        ),
        detailSourceRes = R.string.lesson_poultry_health_source,
    ),
    Lesson(
        "poultry_egg", LessonTrack.POULTRY, R.string.lesson_poultry_egg,
        listOf(R.string.lesson_poultry_egg_step1, R.string.lesson_poultry_egg_step2, R.string.lesson_poultry_egg_step3),
        detailRes = listOf(
            R.string.lesson_poultry_egg_detail1,
            R.string.lesson_poultry_egg_detail2,
            R.string.lesson_poultry_egg_detail3,
            R.string.lesson_poultry_egg_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_poultry_egg_detail1),
            1 to listOf(R.string.lesson_poultry_egg_detail2),
            2 to listOf(R.string.lesson_poultry_egg_detail3),
        ),
        detailSourceRes = R.string.lesson_poultry_egg_source,
    ),
    Lesson(
        "poultry_records", LessonTrack.POULTRY, R.string.lesson_poultry_records,
        listOf(R.string.lesson_poultry_records_step1, R.string.lesson_poultry_records_step2, R.string.lesson_poultry_records_step3),
        detailRes = listOf(
            R.string.lesson_poultry_records_detail1,
            R.string.lesson_poultry_records_detail2,
            R.string.lesson_poultry_records_detail3,
            R.string.lesson_poultry_records_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_poultry_records_detail1),
            1 to listOf(R.string.lesson_poultry_records_detail2),
            2 to listOf(R.string.lesson_poultry_records_detail3),
        ),
        detailSourceRes = R.string.lesson_poultry_records_source,
    ),
    Lesson(
        "crop_land", LessonTrack.CROP, R.string.lesson_crop_land,
        listOf(R.string.lesson_crop_land_step1, R.string.lesson_crop_land_step2, R.string.lesson_crop_land_step3),
        detailRes = listOf(
            R.string.lesson_crop_land_detail1,
            R.string.lesson_crop_land_detail2,
            R.string.lesson_crop_land_detail3,
            R.string.lesson_crop_land_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_crop_land_detail1),
            1 to listOf(R.string.lesson_crop_land_detail2),
            2 to listOf(R.string.lesson_crop_land_detail3),
        ),
        detailSourceRes = R.string.lesson_crop_land_source,
    ),
    Lesson(
        "crop_seed", LessonTrack.CROP, R.string.lesson_crop_seed,
        listOf(R.string.lesson_crop_seed_step1, R.string.lesson_crop_seed_step2, R.string.lesson_crop_seed_step3),
        detailRes = listOf(
            R.string.lesson_crop_seed_detail1,
            R.string.lesson_crop_seed_detail2,
            R.string.lesson_crop_seed_detail3,
            R.string.lesson_crop_seed_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_crop_seed_detail1),
            1 to listOf(R.string.lesson_crop_seed_detail2),
            2 to listOf(R.string.lesson_crop_seed_detail3),
        ),
        detailSourceRes = R.string.lesson_crop_seed_source,
    ),
    Lesson(
        "crop_fertilizer", LessonTrack.CROP, R.string.lesson_crop_fertilizer,
        listOf(
            R.string.lesson_crop_fertilizer_step1,
            R.string.lesson_crop_fertilizer_step2,
            R.string.lesson_crop_fertilizer_step3,
        ),
        detailRes = listOf(
            R.string.lesson_crop_fertilizer_detail1,
            R.string.lesson_crop_fertilizer_detail2,
            R.string.lesson_crop_fertilizer_detail3,
            R.string.lesson_crop_fertilizer_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_crop_fertilizer_detail1),
            1 to listOf(R.string.lesson_crop_fertilizer_detail2),
            2 to listOf(R.string.lesson_crop_fertilizer_detail3),
        ),
        detailSourceRes = R.string.lesson_crop_fertilizer_source,
    ),
    Lesson(
        "crop_water", LessonTrack.CROP, R.string.lesson_crop_water,
        listOf(R.string.lesson_crop_water_step1, R.string.lesson_crop_water_step2, R.string.lesson_crop_water_step3),
        detailRes = listOf(
            R.string.lesson_crop_water_detail1,
            R.string.lesson_crop_water_detail2,
            R.string.lesson_crop_water_detail3,
            R.string.lesson_crop_water_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_crop_water_detail1),
            1 to listOf(R.string.lesson_crop_water_detail2),
            2 to listOf(R.string.lesson_crop_water_detail3),
        ),
        detailSourceRes = R.string.lesson_crop_water_source,
    ),
    Lesson(
        "crop_pest", LessonTrack.CROP, R.string.lesson_crop_pest,
        listOf(R.string.lesson_crop_pest_step1, R.string.lesson_crop_pest_step2, R.string.lesson_crop_pest_step3),
        detailRes = listOf(
            R.string.lesson_crop_pest_detail1,
            R.string.lesson_crop_pest_detail2,
            R.string.lesson_crop_pest_detail3,
            R.string.lesson_crop_pest_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_crop_pest_detail1),
            1 to listOf(R.string.lesson_crop_pest_detail2),
            2 to listOf(R.string.lesson_crop_pest_detail3),
        ),
        detailSourceRes = R.string.lesson_crop_pest_source,
    ),
    Lesson(
        "crop_harvest", LessonTrack.CROP, R.string.lesson_crop_harvest,
        listOf(
            R.string.lesson_crop_harvest_step1,
            R.string.lesson_crop_harvest_step2,
            R.string.lesson_crop_harvest_step3,
        ),
        detailRes = listOf(
            R.string.lesson_crop_harvest_detail1,
            R.string.lesson_crop_harvest_detail2,
            R.string.lesson_crop_harvest_detail3,
            R.string.lesson_crop_harvest_source,
        ),
        stepDetailRes = mapOf(
            0 to listOf(R.string.lesson_crop_harvest_detail1),
            1 to listOf(R.string.lesson_crop_harvest_detail2),
            2 to listOf(R.string.lesson_crop_harvest_detail3),
        ),
        detailSourceRes = R.string.lesson_crop_harvest_source,
    ),
)

/** Small check/task at the end of every lesson (spoon-fed structure). */
internal val lessonChecks: Map<String, Int> = mapOf(
    "shed" to R.string.lesson_shed_check,
    "buying" to R.string.lesson_buying_check,
    "feed" to R.string.lesson_feed_check,
    "health" to R.string.lesson_health_check,
    "milk" to R.string.lesson_milk_check,
    "records" to R.string.lesson_records_check,
    "goat_shed" to R.string.lesson_goat_shed_check,
    "goat_buying" to R.string.lesson_goat_buying_check,
    "goat_feed" to R.string.lesson_goat_feed_check,
    "goat_breeding" to R.string.lesson_goat_breeding_check,
    "goat_health" to R.string.lesson_goat_health_check,
    "goat_records" to R.string.lesson_goat_records_check,
    "poultry_shed" to R.string.lesson_poultry_shed_check,
    "poultry_chick" to R.string.lesson_poultry_chick_check,
    "poultry_feed" to R.string.lesson_poultry_feed_check,
    "poultry_health" to R.string.lesson_poultry_health_check,
    "poultry_egg" to R.string.lesson_poultry_egg_check,
    "poultry_records" to R.string.lesson_poultry_records_check,
    "crop_land" to R.string.lesson_crop_land_check,
    "crop_seed" to R.string.lesson_crop_seed_check,
    "crop_fertilizer" to R.string.lesson_crop_fertilizer_check,
    "crop_water" to R.string.lesson_crop_water_check,
    "crop_pest" to R.string.lesson_crop_pest_check,
    "crop_harvest" to R.string.lesson_crop_harvest_check,
)

private val DeepGreen = Color(0xFF2C6E49)
private val MediumGreen = Color(0xFF4C956C)
private val Cream = Color(0xFFFEFEE3)
private val TonalGreen = Color(0xFFEFF6EC)
private val CheckTonal = Color(0xFFFFF6E0)
private val SecondaryText = Color(0xFF5A6B5E)
private val BorderTone = Color(0xFFDCE8DC)

/**
 * Spoon-fed lesson UI (design spec v0.1): one "আজকের ধাপ" hero with the
 * single next step, calm track paths below with per-lesson dot progress,
 * and a one-step-one-screen flow ending in a tonal check card. Progress
 * is persisted per step, so restart/offline/data-wipe behave: progress
 * survives restart, wipe returns the hero to the first step. Video
 * download structure is unchanged — it now sits on the step screen, and
 * every step can be finished from text alone.
 */
@Composable
fun TrainingScreen(modifier: Modifier = Modifier, dataEpoch: Int = 0) {
    val context = LocalContext.current
    val language = LocalConfiguration.current.locales[0].language
    val store = remember { TrainingProgressStore(context) }
    var completed by remember(dataEpoch) { mutableStateOf(store.completedLessonIds()) }
    var completedSteps by remember(dataEpoch) { mutableStateOf(store.completedStepIds()) }
    var activeLessonId by rememberSaveable(dataEpoch) { mutableStateOf<String?>(null) }
    var activeStepIndex by rememberSaveable(dataEpoch) { mutableIntStateOf(0) }
    var checkCelebrated by rememberSaveable(dataEpoch) { mutableStateOf(false) }

    fun openLesson(lesson: Lesson) {
        activeLessonId = lesson.id
        activeStepIndex = lessonResumeIndex(lesson, completedSteps, completed)
        checkCelebrated = false
    }

    val activeLesson = lessons.firstOrNull { it.id == activeLessonId }
    if (activeLesson != null) {
        BackHandler { activeLessonId = null }
        StepScreen(
            lesson = activeLesson,
            stepIndex = activeStepIndex,
            completedSteps = completedSteps,
            isLessonCompleted = isLessonDone(activeLesson, completed),
            checkCelebrated = checkCelebrated,
            nextLesson = lessonAfter(lessons, activeLesson),
            modifier = modifier,
            onBack = { activeLessonId = null },
            onStepUnderstood = {
                store.setStepCompleted(stepId(activeLesson.id, activeStepIndex), true)
                completedSteps = store.completedStepIds()
                activeStepIndex += 1
            },
            onCheckDone = {
                store.setCompleted(activeLesson.id, true)
                completed = store.completedLessonIds()
                checkCelebrated = true
                // Lesson-end interstitial, once per lesson per day
                // (policy + daily cap inside AdsManager). Never per step.
                AdsManager.showInterstitial(
                    activity = context.findActivity(),
                    placement = AdPlacement.LESSON_END,
                    lessonId = activeLesson.id,
                )
            },
            onOpenNextLesson = { next -> openLesson(next) },
        )
        return
    }

    val doneCount = completed.count { id -> lessons.any { it.id == id } }
    val next = nextLearning(lessons, completedSteps, completed)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.training_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.training_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = SecondaryText,
        )
        if (next != null) {
            TodayStepHero(
                next = next,
                completedSteps = completedSteps,
                onStart = { openLesson(next.lesson) },
            )
        } else {
            AllDoneHero()
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            // %d args stay Int; map digits on the formatted string.
            text = localizeDigits(
                stringResource(R.string.training_progress, doneCount, lessons.size),
                language,
            ),
            style = MaterialTheme.typography.titleSmall,
        )
        LinearProgressIndicator(
            progress = { if (lessons.isEmpty()) 0f else doneCount.toFloat() / lessons.size },
            color = MediumGreen,
            trackColor = BorderTone,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
        )
        Image(
            painter = painterResource(R.drawable.illustration_training_sprout_path),
            contentDescription = stringResource(R.string.illustration_desc),
            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(24.dp)),
        )
        lessons.forEachIndexed { index, lesson ->
            if (index == 0 || lessons[index - 1].track != lesson.track) {
                Text(
                    text = stringResource(trackTitleRes(lesson.track)),
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepGreen,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            LessonCard(
                lesson = lesson,
                numberInTrack = lessons.take(index + 1).count { it.track == lesson.track },
                dots = lessonDotStates(lesson, completedSteps),
                isDone = isLessonDone(lesson, completed),
                isCurrent = next?.lesson?.id == lesson.id,
                onClick = { openLesson(lesson) },
            )
        }
        Text(
            text = stringResource(R.string.training_note),
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

private fun trackTitleRes(track: LessonTrack): Int = when (track) {
    LessonTrack.CATTLE -> R.string.training_track_cattle
    LessonTrack.GOAT -> R.string.training_track_goat
    LessonTrack.POULTRY -> R.string.training_track_poultry
    LessonTrack.CROP -> R.string.training_track_crop
}

/** "আজকের ধাপ" hero: exactly one next step, one primary button. */
@Composable
private fun TodayStepHero(next: NextLearning, completedSteps: Set<String>, onStart: () -> Unit) {
    val language = LocalConfiguration.current.locales[0].language
    val lesson = next.lesson
    val stepText = if (next.isCheck) {
        lessonChecks[lesson.id]?.let { stringResource(it) }
    } else {
        stringResource(lesson.stepRes[next.stepIndex])
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = DeepGreen, contentColor = Cream),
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
                text = stringResource(lesson.titleRes),
                style = MaterialTheme.typography.displayMedium,
                maxLines = 2,
                color = Cream,
            )
            StitchDots(
                dots = lessonDotStates(lesson, completedSteps),
                currentIndex = if (next.isCheck) -1 else next.stepIndex,
                doneColor = Cream,
                currentColor = Cream,
                upcomingColor = Cream.copy(alpha = 0.3f),
                dotSize = 8,
                currentSize = 12,
                gap = 6,
            )
            if (!next.isCheck) {
                Text(
                    text = localizeDigits(
                        stringResource(
                            R.string.lesson_step_counter,
                            next.stepIndex + 1,
                            lesson.stepRes.size,
                        ),
                        language,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Cream.copy(alpha = 0.85f),
                )
            }
            stepText?.let { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Cream.copy(alpha = 0.85f),
                )
                measurementHighlight(text)?.let { measurement ->
                    Text(
                        text = localizeDigits(measurement, language),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Cream,
                    )
                }
            }
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Cream,
                    contentColor = DeepGreen,
                ),
            ) {
                Text(
                    text = stringResource(R.string.training_start),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun AllDoneHero() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = TonalGreen, contentColor = DeepGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SproutMark(grown = true)
            Text(
                text = stringResource(R.string.training_all_done_title),
                style = MaterialTheme.typography.displayMedium,
                color = DeepGreen,
            )
            Text(
                text = stringResource(R.string.training_all_done_body),
                style = MaterialTheme.typography.bodyLarge,
                color = DeepGreen,
            )
        }
    }
}

@Composable
private fun LessonCard(
    lesson: Lesson,
    numberInTrack: Int,
    dots: List<Boolean>,
    isDone: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val language = LocalConfiguration.current.locales[0].language
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) TonalGreen else Color.White,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            if (isCurrent && !isDone) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(88.dp)
                        .background(DeepGreen),
                )
            }
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = localizeDigits(numberInTrack.toString(), language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MediumGreen,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(lesson.titleRes),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isDone) SecondaryText else Color.Unspecified,
                        )
                        Text(
                            text = if (isDone) {
                                stringResource(R.string.lesson_done)
                            } else {
                                localizeDigits(
                                    stringResource(R.string.lesson_steps, lesson.stepRes.size),
                                    language,
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                        )
                    }
                    if (isDone) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(DeepGreen),
                            contentAlignment = Alignment.Center,
                        ) {
                            // Drawn check, same rounded stroke as the nav icons.
                            Canvas(modifier = Modifier.size(14.dp)) {
                                drawPath(
                                    path = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(size.width * 0.18f, size.height * 0.54f)
                                        lineTo(size.width * 0.42f, size.height * 0.78f)
                                        lineTo(size.width * 0.84f, size.height * 0.26f)
                                    },
                                    color = Cream,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = 2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = androidx.compose.ui.graphics.StrokeJoin.Round,
                                    ),
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.lesson_expand),
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepGreen,
                        )
                    }
                }
                StitchDots(
                    dots = dots,
                    currentIndex = dots.indexOfFirst { !it },
                    doneColor = MediumGreen,
                    currentColor = DeepGreen,
                    upcomingColor = BorderTone,
                    dotSize = 8,
                    currentSize = 8,
                    gap = 6,
                )
            }
        }
    }
}

/** Stitch progress: filled dots done, current dot larger, rest hollow. */
@Composable
private fun StitchDots(
    dots: List<Boolean>,
    currentIndex: Int,
    doneColor: Color = DeepGreen,
    currentColor: Color = DeepGreen,
    upcomingColor: Color = BorderTone,
    dotSize: Int = 10,
    currentSize: Int = 14,
    gap: Int = 8,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(gap.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        dots.forEachIndexed { index, done ->
            val isCurrent = index == currentIndex
            Box(
                modifier = Modifier
                    .size(if (isCurrent) currentSize.dp else dotSize.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            done -> doneColor
                            isCurrent -> currentColor
                            else -> upcomingColor
                        },
                    ),
            )
        }
    }
}

/**
 * One step, one screen. Every stage shows its own research detail
 * (Minor 4); the check stage (stepIndex == step count) shows the tonal
 * check card, the full research detail, diagram and video sections.
 * "পরে করব"/back leave without completing; progress already saved stays.
 */
@Composable
private fun StepScreen(
    lesson: Lesson,
    stepIndex: Int,
    completedSteps: Set<String>,
    isLessonCompleted: Boolean,
    checkCelebrated: Boolean,
    nextLesson: Lesson?,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onStepUnderstood: () -> Unit,
    onCheckDone: () -> Unit,
    onOpenNextLesson: (Lesson) -> Unit,
) {
    val context = LocalContext.current
    val language = LocalConfiguration.current.locales[0].language
    val reducedMotion = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    Crossfade(
        targetState = lesson.id to stepIndex,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else 350,
            easing = FastOutSlowInEasing,
        ),
        label = "stepTransition",
    ) { target ->
    // Content must be specific to the target state for a correct crossfade.
    val currentStepIndex = target.second
    val isCheckStage = currentStepIndex >= lesson.stepRes.size
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round,
                    )
                    drawPath(
                        path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width * 0.82f, size.height * 0.50f)
                            lineTo(size.width * 0.18f, size.height * 0.50f)
                            moveTo(size.width * 0.42f, size.height * 0.24f)
                            lineTo(size.width * 0.18f, size.height * 0.50f)
                            lineTo(size.width * 0.42f, size.height * 0.76f)
                        },
                        color = DeepGreen,
                        style = stroke,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.lesson_back),
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepGreen,
                )
            }
            StitchDots(
                dots = lessonDotStates(lesson, completedSteps),
                currentIndex = if (isCheckStage) -1 else currentStepIndex,
            )
            if (!isCheckStage) {
                Text(
                    text = localizeDigits(
                        stringResource(
                            R.string.lesson_step_counter,
                            currentStepIndex + 1,
                            lesson.stepRes.size,
                        ),
                        language,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                )
            }
        }
        Text(
            text = stringResource(trackTitleRes(lesson.track)),
            style = MaterialTheme.typography.labelLarge,
            color = DeepGreen,
        )
        Text(
            text = stringResource(lesson.titleRes),
            style = MaterialTheme.typography.headlineLarge,
            color = DeepGreen,
        )
        if (!isCheckStage) {
            val stepText = stringResource(lesson.stepRes[currentStepIndex])
            Text(
                text = stepText,
                style = MaterialTheme.typography.bodyLarge,
            )
            measurementHighlight(stepText)?.let { measurement ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(TonalGreen)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = localizeDigits(measurement, language),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepGreen,
                    )
                }
            }
            ResearchDetailSection(lesson = lesson, stepIndex = currentStepIndex)
            LessonDiagramSection(lessonId = lesson.id)
            VideoDownloadSection(lessonId = lesson.id, stepIndex = currentStepIndex)
            Button(
                onClick = onStepUnderstood,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepGreen,
                    contentColor = Cream,
                ),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text(
                    text = stringResource(R.string.lesson_understood_next),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            TextButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                        text = stringResource(R.string.lesson_do_later),
                        style = MaterialTheme.typography.labelLarge,
                        color = SecondaryText,
                    )
            }
        } else {
            CheckCard(
                lesson = lesson,
                isLessonCompleted = isLessonCompleted,
                checkCelebrated = checkCelebrated,
                nextLesson = nextLesson,
                onCheckDone = onCheckDone,
                onOpenNextLesson = onOpenNextLesson,
                onBack = onBack,
            )
            ResearchDetailSection(lesson = lesson, stepIndex = currentStepIndex)
            LessonDiagramSection(lessonId = lesson.id)
            VideoDownloadSection(lessonId = lesson.id, stepIndex = null) // T-16a: check stage lists every step video
        }
    }
    }
}

/**
 * Research basis for the current stage (Minor 4): the step's own detail
 * on a step screen, the full list at the check stage, always ending
 * with the source/date/confidence line. Renders nothing when the stage
 * has no detail — no empty placeholder. One compact block inside the
 * scrolling step screen, so large fonts scroll and buttons stay
 * reachable below it.
 */
@Composable
private fun ResearchDetailSection(lesson: Lesson, stepIndex: Int) {
    val detail = researchDetailForStage(lesson, stepIndex)
    if (detail.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.lesson_detail_title),
            style = MaterialTheme.typography.titleMedium,
            color = DeepGreen,
        )
        detail.forEach { detailRes ->
            if (detailRes == lesson.detailSourceRes) {
                Text(
                    text = stringResource(detailRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                )
            } else {
                Text(
                    text = "• ${stringResource(detailRes)}",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun CheckCard(
    lesson: Lesson,
    isLessonCompleted: Boolean,
    checkCelebrated: Boolean,
    nextLesson: Lesson?,
    onCheckDone: () -> Unit,
    onOpenNextLesson: (Lesson) -> Unit,
    onBack: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CheckTonal),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.lesson_check_title),
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.2.sp,
                color = DeepGreen,
            )
            lessonChecks[lesson.id]?.let { checkRes ->
                Text(
                    text = stringResource(checkRes),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            if (isLessonCompleted) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SproutMark(grown = true, animate = checkCelebrated)
                    Text(
                        text = stringResource(R.string.lesson_done),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepGreen,
                    )
                }
                if (nextLesson != null) {
                    Button(
                        onClick = { onOpenNextLesson(nextLesson) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepGreen,
                            contentColor = Cream,
                        ),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.lesson_next_lesson,
                                stringResource(nextLesson.titleRes),
                            ),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.training_all_done_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepGreen,
                    )
                }
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(text = stringResource(R.string.lesson_back_to_list))
                }
            } else {
                Button(
                    onClick = onCheckDone,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text(
                        text = stringResource(R.string.lesson_step_done),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = stringResource(R.string.lesson_do_later),
                        style = MaterialTheme.typography.labelLarge,
                        color = SecondaryText,
                    )
                }
            }
        }
    }
}

/**
 * Sprout-grow micro-animation for a finished check. Reduced motion
 * (animator duration scale 0) shows the static grown sprout; completion
 * is also stated in text, so it never depends on the animation.
 */
@Composable
private fun SproutMark(grown: Boolean, animate: Boolean = false) {
    val context = LocalContext.current
    val reducedMotion = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    var started by remember { mutableStateOf(!animate || reducedMotion) }
    LaunchedEffect(Unit) { started = true }
    val growth by animateFloatAsState(
        targetValue = if (grown && started) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 600, easing = FastOutSlowInEasing),
        label = "sproutGrowth",
    )
    Canvas(modifier = Modifier.size(72.dp)) {
        val groundY = size.height * 0.88f
        drawLine(
            color = MediumGreen,
            start = Offset(size.width * 0.2f, groundY),
            end = Offset(size.width * 0.8f, groundY),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        val stemTop = groundY - size.height * 0.45f * growth
        drawLine(
            color = DeepGreen,
            start = Offset(size.width / 2f, groundY),
            end = Offset(size.width / 2f, stemTop),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        if (growth > 0.4f) {
            val leaf = (growth - 0.4f) / 0.6f
            drawCircle(
                color = MediumGreen,
                radius = size.width * 0.16f * leaf,
                center = Offset(size.width * 0.36f, stemTop + size.height * 0.06f),
            )
            drawCircle(
                color = DeepGreen,
                radius = size.width * 0.16f * leaf,
                center = Offset(size.width * 0.64f, stemTop + size.height * 0.06f),
            )
        }
    }
}
