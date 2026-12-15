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

/** Calm task list derived from the saved plan; no punishment for misses. */
@Composable
fun TasksScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val hasPlan = remember { SavedPlanStore(context).load().isNotEmpty() }
    val tasks = listOf(
        R.string.task_visit_office,
        R.string.task_check_prices,
        R.string.task_prepare_shed,
        R.string.task_feed_source,
        R.string.task_buyer,
    )
    var done by remember { mutableStateOf(setOf<Int>()) }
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
        tasks.forEachIndexed { index, titleRes ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = index in done,
                        onCheckedChange = { checked ->
                            done = if (checked) done + index else done - index
                        },
                    )
                    Text(text = stringResource(titleRes))
                }
            }
        }
    }
}
