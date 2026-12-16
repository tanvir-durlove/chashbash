package com.tanvir.chashbash.data

import android.content.Context
import com.tanvir.chashbash.domain.records.FarmRecord
import com.tanvir.chashbash.domain.records.FarmRecords
import com.tanvir.chashbash.domain.records.RecordCategory
import com.tanvir.chashbash.domain.records.RecordType
import java.time.LocalDate
import java.util.UUID

/** Local expense/income records; no account or network needed. */
class FarmRecordStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<FarmRecord> =
        (prefs.getStringSet(KEY_RECORDS, emptySet()) ?: emptySet())
            .mapNotNull { FarmRecords.decode(it) }
            .sortedWith(compareByDescending<FarmRecord> { it.epochDay }.thenBy { it.id })

    fun add(type: RecordType, category: RecordCategory, amountBdt: Long, note: String): FarmRecord? {
        if (!FarmRecords.isValidAmount(amountBdt)) return null
        val record = FarmRecord(
            id = "rec_${UUID.randomUUID()}",
            type = type,
            category = category,
            amountBdt = amountBdt,
            note = note.trim(),
            epochDay = LocalDate.now().toEpochDay(),
        )
        save(load() + record)
        return record
    }

    fun remove(recordId: String) {
        save(load().filterNot { it.id == recordId })
    }

    private fun save(records: List<FarmRecord>) {
        prefs.edit()
            .putStringSet(KEY_RECORDS, records.map { FarmRecords.encode(it) }.toSet())
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "farm_records"
        const val KEY_RECORDS = "records"
    }
}
