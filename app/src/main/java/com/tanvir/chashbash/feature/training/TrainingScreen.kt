package com.tanvir.chashbash.feature.training

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.TrainingProgressStore

private enum class LessonTrack { CATTLE, GOAT, POULTRY, CROP }

private data class Lesson(
    val id: String,
    val track: LessonTrack,
    val titleRes: Int,
    val stepRes: List<Int>,
)

/** Lesson paths: cattle, goat, poultry, crop. Progress persists locally. */
private val lessons = listOf(
    Lesson(
        "shed", LessonTrack.CATTLE, R.string.lesson_shed,
        listOf(R.string.lesson_shed_step1, R.string.lesson_shed_step2, R.string.lesson_shed_step3),
    ),
    Lesson(
        "buying", LessonTrack.CATTLE, R.string.lesson_buying,
        listOf(R.string.lesson_buying_step1, R.string.lesson_buying_step2, R.string.lesson_buying_step3),
    ),
    Lesson(
        "feed", LessonTrack.CATTLE, R.string.lesson_feed,
        listOf(R.string.lesson_feed_step1, R.string.lesson_feed_step2, R.string.lesson_feed_step3),
    ),
    Lesson(
        "health", LessonTrack.CATTLE, R.string.lesson_health,
        listOf(R.string.lesson_health_step1, R.string.lesson_health_step2, R.string.lesson_health_step3),
    ),
    Lesson(
        "milk", LessonTrack.CATTLE, R.string.lesson_milk,
        listOf(R.string.lesson_milk_step1, R.string.lesson_milk_step2, R.string.lesson_milk_step3),
    ),
    Lesson(
        "records", LessonTrack.CATTLE, R.string.lesson_records,
        listOf(R.string.lesson_records_step1, R.string.lesson_records_step2, R.string.lesson_records_step3),
    ),
    Lesson(
        "goat_shed", LessonTrack.GOAT, R.string.lesson_goat_shed,
        listOf(R.string.lesson_goat_shed_step1, R.string.lesson_goat_shed_step2, R.string.lesson_goat_shed_step3),
    ),
    Lesson(
        "goat_buying", LessonTrack.GOAT, R.string.lesson_goat_buying,
        listOf(R.string.lesson_goat_buying_step1, R.string.lesson_goat_buying_step2, R.string.lesson_goat_buying_step3),
    ),
    Lesson(
        "goat_feed", LessonTrack.GOAT, R.string.lesson_goat_feed,
        listOf(R.string.lesson_goat_feed_step1, R.string.lesson_goat_feed_step2, R.string.lesson_goat_feed_step3),
    ),
    Lesson(
        "goat_breeding", LessonTrack.GOAT, R.string.lesson_goat_breeding,
        listOf(R.string.lesson_goat_breeding_step1, R.string.lesson_goat_breeding_step2, R.string.lesson_goat_breeding_step3),
    ),
    Lesson(
        "goat_health", LessonTrack.GOAT, R.string.lesson_goat_health,
        listOf(R.string.lesson_goat_health_step1, R.string.lesson_goat_health_step2, R.string.lesson_goat_health_step3),
    ),
    Lesson(
        "goat_records", LessonTrack.GOAT, R.string.lesson_goat_records,
        listOf(R.string.lesson_goat_records_step1, R.string.lesson_goat_records_step2, R.string.lesson_goat_records_step3),
    ),
    Lesson(
        "poultry_shed", LessonTrack.POULTRY, R.string.lesson_poultry_shed,
        listOf(R.string.lesson_poultry_shed_step1, R.string.lesson_poultry_shed_step2, R.string.lesson_poultry_shed_step3),
    ),
    Lesson(
        "poultry_chick", LessonTrack.POULTRY, R.string.lesson_poultry_chick,
        listOf(R.string.lesson_poultry_chick_step1, R.string.lesson_poultry_chick_step2, R.string.lesson_poultry_chick_step3),
    ),
    Lesson(
        "poultry_feed", LessonTrack.POULTRY, R.string.lesson_poultry_feed,
        listOf(R.string.lesson_poultry_feed_step1, R.string.lesson_poultry_feed_step2, R.string.lesson_poultry_feed_step3),
    ),
    Lesson(
        "poultry_health", LessonTrack.POULTRY, R.string.lesson_poultry_health,
        listOf(R.string.lesson_poultry_health_step1, R.string.lesson_poultry_health_step2, R.string.lesson_poultry_health_step3),
    ),
    Lesson(
        "poultry_egg", LessonTrack.POULTRY, R.string.lesson_poultry_egg,
        listOf(R.string.lesson_poultry_egg_step1, R.string.lesson_poultry_egg_step2, R.string.lesson_poultry_egg_step3),
    ),
    Lesson(
        "poultry_records", LessonTrack.POULTRY, R.string.lesson_poultry_records,
        listOf(R.string.lesson_poultry_records_step1, R.string.lesson_poultry_records_step2, R.string.lesson_poultry_records_step3),
    ),
    Lesson(
        "crop_land", LessonTrack.CROP, R.string.lesson_crop_land,
        listOf(R.string.lesson_crop_land_step1, R.string.lesson_crop_land_step2, R.string.lesson_crop_land_step3),
    ),
    Lesson(
        "crop_seed", LessonTrack.CROP, R.string.lesson_crop_seed,
        listOf(R.string.lesson_crop_seed_step1, R.string.lesson_crop_seed_step2, R.string.lesson_crop_seed_step3),
    ),
    Lesson(
        "crop_fertilizer", LessonTrack.CROP, R.string.lesson_crop_fertilizer,
        listOf(
            R.string.lesson_crop_fertilizer_step1,
            R.string.lesson_crop_fertilizer_step2,
            R.string.lesson_crop_fertilizer_step3,
        ),
    ),
    Lesson(
        "crop_water", LessonTrack.CROP, R.string.lesson_crop_water,
        listOf(R.string.lesson_crop_water_step1, R.string.lesson_crop_water_step2, R.string.lesson_crop_water_step3),
    ),
    Lesson(
        "crop_pest", LessonTrack.CROP, R.string.lesson_crop_pest,
        listOf(R.string.lesson_crop_pest_step1, R.string.lesson_crop_pest_step2, R.string.lesson_crop_pest_step3),
    ),
    Lesson(
        "crop_harvest", LessonTrack.CROP, R.string.lesson_crop_harvest,
        listOf(
            R.string.lesson_crop_harvest_step1,
            R.string.lesson_crop_harvest_step2,
            R.string.lesson_crop_harvest_step3,
        ),
    ),
)

@Composable
fun TrainingScreen(modifier: Modifier = Modifier, dataEpoch: Int = 0) {
    val context = LocalContext.current
    val store = remember { TrainingProgressStore(context) }
    var completed by remember(dataEpoch) { mutableStateOf(store.completedLessonIds()) }
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    val doneCount = completed.count { id -> lessons.any { it.id == id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.training_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Image(
            painter = painterResource(R.drawable.illustration_training_sprout_path),
            contentDescription = stringResource(R.string.illustration_desc),
            modifier = Modifier.fillMaxWidth().height(150.dp),
        )
        Text(text = stringResource(R.string.training_subtitle))
        Text(
            text = stringResource(R.string.training_progress, doneCount, lessons.size),
            style = MaterialTheme.typography.titleSmall,
        )
        LinearProgressIndicator(
            progress = { if (lessons.isEmpty()) 0f else doneCount.toFloat() / lessons.size },
            modifier = Modifier.fillMaxWidth(),
        )
        lessons.forEachIndexed { index, lesson ->
            if (index == 0 || lessons[index - 1].track != lesson.track) {
                Text(
                    text = stringResource(
                        when (lesson.track) {
                            LessonTrack.CATTLE -> R.string.training_track_cattle
                            LessonTrack.GOAT -> R.string.training_track_goat
                            LessonTrack.POULTRY -> R.string.training_track_poultry
                            LessonTrack.CROP -> R.string.training_track_crop
                        },
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            val isDone = lesson.id in completed
            val isExpanded = expandedId == lesson.id
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "${lessons.take(index + 1).count { it.track == lesson.track }}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Column {
                            Text(
                                text = stringResource(lesson.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (isDone) {
                                    stringResource(R.string.lesson_done)
                                } else {
                                    stringResource(R.string.lesson_steps, lesson.stepRes.size)
                                },
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    if (isExpanded) {
                        lesson.stepRes.forEachIndexed { stepIndex, stepRes ->
                            Text(
                                text = "${stepIndex + 1}. ${stringResource(stepRes)}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        VideoDownloadSection(lessonId = lesson.id)
                        FilterChip(
                            selected = isDone,
                            onClick = {
                                store.setCompleted(lesson.id, !isDone)
                                completed = store.completedLessonIds()
                            },
                            label = {
                                Text(
                                    stringResource(
                                        if (isDone) {
                                            R.string.lesson_mark_not_done
                                        } else {
                                            R.string.lesson_mark_done
                                        },
                                    ),
                                )
                            },
                        )
                    }
                    TextButton(
                        onClick = { expandedId = if (isExpanded) null else lesson.id },
                    ) {
                        Text(
                            text = stringResource(
                                if (isExpanded) R.string.lesson_collapse else R.string.lesson_expand,
                            ),
                        )
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.training_note),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
