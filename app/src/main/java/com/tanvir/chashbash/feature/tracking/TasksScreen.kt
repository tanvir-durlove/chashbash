package com.tanvir.chashbash.feature.tracking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.CustomTaskStore
import com.tanvir.chashbash.data.SavedPlanStore
import com.tanvir.chashbash.data.TaskProgressStore

/** Calm task list derived from the saved plan; no punishment for misses. */
@Composable
fun TasksScreen(modifier: Modifier = Modifier, dataEpoch: Int = 0) {
    val context = LocalContext.current
    val language = LocalConfiguration.current.locales[0].language
    val hasPlan = remember(dataEpoch) { SavedPlanStore(context).load().isNotEmpty() }
    val tasks = listOf(
        "visit_office" to R.string.task_visit_office,
        "check_prices" to R.string.task_check_prices,
        "prepare_shed" to R.string.task_prepare_shed,
        "feed_source" to R.string.task_feed_source,
        "buyer" to R.string.task_buyer,
    )
    val store = remember { TaskProgressStore(context) }
    val customStore = remember { CustomTaskStore(context) }
    var done by remember(dataEpoch) { mutableStateOf(store.completedTaskIds()) }
    var customTasks by remember(dataEpoch) { mutableStateOf(customStore.load()) }
    var newTaskTitle by remember { mutableStateOf("") }
    val allTaskIds = tasks.map { it.first } + customTasks.map { it.id }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.tasks_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(
                if (hasPlan) R.string.tasks_subtitle else R.string.tasks_no_plan,
            ),
        )
        Text(
            // %d args stay Int; map digits on the formatted string.
            text = bnDigits(
                stringResource(
                    R.string.tasks_progress,
                    done.count { id -> id in allTaskIds },
                    allTaskIds.size,
                ),
                language,
            ),
            style = MaterialTheme.typography.titleSmall,
        )
        tasks.forEach { (taskId, titleRes) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = taskId in done,
                        onCheckedChange = { checked ->
                            store.setCompleted(taskId, checked)
                            done = store.completedTaskIds()
                        },
                    )
                    Text(text = stringResource(titleRes))
                }
            }
        }
        customTasks.forEach { task ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = task.id in done,
                        onCheckedChange = { checked ->
                            store.setCompleted(task.id, checked)
                            done = store.completedTaskIds()
                        },
                    )
                    Text(text = task.title, modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = {
                            customStore.remove(task.id)
                            store.setCompleted(task.id, false)
                            customTasks = customStore.load()
                            done = store.completedTaskIds()
                        },
                    ) {
                        Text(text = stringResource(R.string.task_delete))
                    }
                }
            }
        }
        OutlinedTextField(
            value = newTaskTitle,
            onValueChange = { newTaskTitle = it },
            label = { Text(stringResource(R.string.task_add_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                if (customStore.add(newTaskTitle) != null) {
                    customTasks = customStore.load()
                    newTaskTitle = ""
                }
            },
            enabled = newTaskTitle.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.task_add))
        }
        RecordsSection(dataEpoch = dataEpoch)
    }
}
