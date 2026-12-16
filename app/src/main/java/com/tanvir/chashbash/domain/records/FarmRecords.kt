package com.tanvir.chashbash.domain.records

enum class RecordType { EXPENSE, INCOME }

enum class RecordCategory { FEED, SEED_FERTILIZER, MEDICINE_VET, LABOUR, TRANSPORT, EQUIPMENT, SALES, OTHER }

/** One money entry the farmer records; amount in whole taka, date as epoch day. */
data class FarmRecord(
    val id: String,
    val type: RecordType,
    val category: RecordCategory,
    val amountBdt: Long,
    val note: String,
    val epochDay: Long,
)

data class RecordSummary(val totalExpenseBdt: Long, val totalIncomeBdt: Long) {
    val balanceBdt: Long get() = totalIncomeBdt - totalExpenseBdt
}

object FarmRecords {
    const val MAX_AMOUNT_BDT = 100_000_000L

    fun isValidAmount(amountBdt: Long): Boolean = amountBdt in 1..MAX_AMOUNT_BDT

    fun summarize(records: List<FarmRecord>): RecordSummary = RecordSummary(
        totalExpenseBdt = records.filter { it.type == RecordType.EXPENSE }.sumOf { it.amountBdt },
        totalIncomeBdt = records.filter { it.type == RecordType.INCOME }.sumOf { it.amountBdt },
    )

    fun expenseByCategory(records: List<FarmRecord>): Map<RecordCategory, Long> =
        records.filter { it.type == RecordType.EXPENSE }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amountBdt } }

    /** Tab-separated single line; note is sanitized so it can never break the format. */
    fun encode(record: FarmRecord): String = listOf(
        record.id, record.type.name, record.category.name,
        record.amountBdt.toString(), record.epochDay.toString(),
        record.note.replace('\t', ' ').replace('\n', ' ').trim(),
    ).joinToString("\t")

    fun decode(line: String): FarmRecord? {
        val parts = line.split("\t")
        if (parts.size < 6 || parts[0].isBlank()) return null
        val type = RecordType.entries.firstOrNull { it.name == parts[1] } ?: return null
        val category = RecordCategory.entries.firstOrNull { it.name == parts[2] } ?: return null
        val amount = parts[3].toLongOrNull() ?: return null
        val epochDay = parts[4].toLongOrNull() ?: return null
        if (!isValidAmount(amount)) return null
        return FarmRecord(parts[0], type, category, amount, parts[5], epochDay)
    }
}
