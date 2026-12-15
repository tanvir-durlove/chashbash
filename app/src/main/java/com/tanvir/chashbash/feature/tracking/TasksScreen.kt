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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.SavedPlanStore
import com.tanvir.chashbash.data.TaskProgressStore

/** Calm task list derived from the saved plan; no punishment for misses. */
@Composable
fun TasksScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val hasPlan = remember { SavedPlanStore(context).load().isNotEmpty() }
    val tasks = listOf(
        "visit_office" to R.string.task_visit_office,
        "check_prices" to R.string.task_check_prices,
        "prepare_shed" to R.string.task_prepare_shed,
        "feed_source" to R.string.task_feed_source,
        "buyer" to R.string.task_buyer,
    )
    val store = remember { TaskProgressStore(context) }
    var done by remember { mutableStateOf(store.completedTaskIds()) }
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
            text = stringResource(
                R.string.tasks_progress,
                done.count { id -> tasks.any { it.first == id } },
                tasks.size,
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
    }
}
