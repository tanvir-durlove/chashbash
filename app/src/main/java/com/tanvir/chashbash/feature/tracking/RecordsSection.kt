package com.tanvir.chashbash.feature.tracking

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.FarmRecordStore
import com.tanvir.chashbash.domain.records.FarmRecords
import com.tanvir.chashbash.domain.records.RecordCategory
import com.tanvir.chashbash.domain.records.RecordType
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

private fun categoryLabelRes(category: RecordCategory): Int = when (category) {
    RecordCategory.FEED -> R.string.record_cat_feed
    RecordCategory.SEED_FERTILIZER -> R.string.record_cat_seed
    RecordCategory.MEDICINE_VET -> R.string.record_cat_medicine
    RecordCategory.LABOUR -> R.string.record_cat_labour
    RecordCategory.TRANSPORT -> R.string.record_cat_transport
    RecordCategory.EQUIPMENT -> R.string.record_cat_equipment
    RecordCategory.SALES -> R.string.record_cat_sales
    RecordCategory.OTHER -> R.string.record_cat_other
}

private fun taka(amount: Long): String =
    "৳" + NumberFormat.getNumberInstance(Locale.US).format(amount)

/** Expense/income notebook with running totals; stored only on this phone. */
@Composable
fun RecordsSection(modifier: Modifier = Modifier, dataEpoch: Int = 0) {
    val context = LocalContext.current
    val store = remember { FarmRecordStore(context) }
    var records by remember(dataEpoch) { mutableStateOf(store.load()) }
    var type by remember { mutableStateOf(RecordType.EXPENSE) }
    var category by remember { mutableStateOf(RecordCategory.FEED) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val amount = amountText.toLongOrNull()
    val summary = FarmRecords.summarize(records)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.records_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(text = stringResource(R.string.records_subtitle))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = stringResource(R.string.records_total_expense, taka(summary.totalExpenseBdt)))
                Text(text = stringResource(R.string.records_total_income, taka(summary.totalIncomeBdt)))
                Text(
                    text = stringResource(R.string.records_balance, taka(summary.balanceBdt)),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = type == RecordType.EXPENSE,
                onClick = { type = RecordType.EXPENSE },
                label = { Text(stringResource(R.string.record_type_expense)) },
            )
            FilterChip(
                selected = type == RecordType.INCOME,
                onClick = { type = RecordType.INCOME },
                label = { Text(stringResource(R.string.record_type_income)) },
            )
        }
        RecordCategory.entries.chunked(3).forEach { rowCategories ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowCategories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(stringResource(categoryLabelRes(cat))) },
                    )
                }
            }
        }
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(9) },
            label = { Text(stringResource(R.string.record_amount_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text(stringResource(R.string.record_note_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                if (amount != null && store.add(type, category, amount, note) != null) {
                    records = store.load()
                    amountText = ""
                    note = ""
                }
            },
            enabled = amount != null && FarmRecords.isValidAmount(amount),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.record_add))
        }
        if (records.isEmpty()) {
            Image(
                painter = painterResource(R.drawable.illustration_records_empty_ledger),
                contentDescription = stringResource(R.string.illustration_desc),
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
            Text(text = stringResource(R.string.records_empty))
        }
        records.forEach { record ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                if (record.type == RecordType.EXPENSE) {
                                    R.string.record_line_expense
                                } else {
                                    R.string.record_line_income
                                },
                                taka(record.amountBdt),
                                stringResource(categoryLabelRes(record.category)),
                            ),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        val date = LocalDate.ofEpochDay(record.epochDay).toString()
                        Text(text = if (record.note.isBlank()) date else "$date · ${record.note}")
                    }
                    TextButton(
                        onClick = {
                            store.remove(record.id)
                            records = store.load()
                        },
                    ) {
                        Text(text = stringResource(R.string.task_delete))
                    }
                }
            }
        }
    }
}
