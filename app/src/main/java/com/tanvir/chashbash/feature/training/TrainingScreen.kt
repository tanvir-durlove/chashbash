package com.tanvir.chashbash.feature.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.TrainingProgressStore

private data class Lesson(
    val id: String,
    val titleRes: Int,
    val stepRes: List<Int>,
)

/** Cattle-first lesson path; crop lessons follow in a later slice. */
private val lessons = listOf(
    Lesson(
        "shed", R.string.lesson_shed,
        listOf(R.string.lesson_shed_step1, R.string.lesson_shed_step2, R.string.lesson_shed_step3),
    ),
    Lesson(
        "buying", R.string.lesson_buying,
        listOf(R.string.lesson_buying_step1, R.string.lesson_buying_step2, R.string.lesson_buying_step3),
    ),
    Lesson(
        "feed", R.string.lesson_feed,
        listOf(R.string.lesson_feed_step1, R.string.lesson_feed_step2, R.string.lesson_feed_step3),
    ),
    Lesson(
        "health", R.string.lesson_health,
        listOf(R.string.lesson_health_step1, R.string.lesson_health_step2, R.string.lesson_health_step3),
    ),
    Lesson(
        "milk", R.string.lesson_milk,
        listOf(R.string.lesson_milk_step1, R.string.lesson_milk_step2, R.string.lesson_milk_step3),
    ),
    Lesson(
        "records", R.string.lesson_records,
        listOf(R.string.lesson_records_step1, R.string.lesson_records_step2, R.string.lesson_records_step3),
    ),
)

@Composable
fun TrainingScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { TrainingProgressStore(context) }
    var completed by remember { mutableStateOf(store.completedLessonIds()) }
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
            val isDone = lesson.id in completed
            val isExpanded = expandedId == lesson.id
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "${index + 1}",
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
