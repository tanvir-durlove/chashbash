package com.tanvir.chashbash.domain.records

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmRecordsTest {
    private fun rec(id: String, type: RecordType, cat: RecordCategory, amount: Long) =
        FarmRecord(id, type, cat, amount, "note", 20_000L)

    @Test fun summaryTotalsAndBalance() {
        val summary = FarmRecords.summarize(listOf(
            rec("a", RecordType.EXPENSE, RecordCategory.FEED, 5_000),
            rec("b", RecordType.EXPENSE, RecordCategory.LABOUR, 2_000),
            rec("c", RecordType.INCOME, RecordCategory.SALES, 9_500),
        ))
        assertEquals(7_000L, summary.totalExpenseBdt)
        assertEquals(9_500L, summary.totalIncomeBdt)
        assertEquals(2_500L, summary.balanceBdt)
    }

    @Test fun emptySummaryIsZero() {
        assertEquals(0L, FarmRecords.summarize(emptyList()).balanceBdt)
    }

    @Test fun expenseByCategoryGroupsOnlyExpenses() {
        val grouped = FarmRecords.expenseByCategory(listOf(
            rec("a", RecordType.EXPENSE, RecordCategory.FEED, 1_000),
            rec("b", RecordType.EXPENSE, RecordCategory.FEED, 500),
            rec("c", RecordType.INCOME, RecordCategory.SALES, 3_000),
        ))
        assertEquals(mapOf(RecordCategory.FEED to 1_500L), grouped)
    }

    @Test fun amountValidationBounds() {
        assertFalse(FarmRecords.isValidAmount(0))
        assertFalse(FarmRecords.isValidAmount(-5))
        assertTrue(FarmRecords.isValidAmount(1))
        assertTrue(FarmRecords.isValidAmount(FarmRecords.MAX_AMOUNT_BDT))
        assertFalse(FarmRecords.isValidAmount(FarmRecords.MAX_AMOUNT_BDT + 1))
    }

    @Test fun encodeDecodeRoundTripSanitizesNote() {
        val original = FarmRecord("rec_1", RecordType.EXPENSE, RecordCategory.MEDICINE_VET, 750, "a\tb\nc", 20_100L)
        val decoded = FarmRecords.decode(FarmRecords.encode(original))
        assertEquals(original.copy(note = "a b c"), decoded)
    }

    @Test fun decodeRejectsMalformedLines() {
        assertNull(FarmRecords.decode("garbage"))
        assertNull(FarmRecords.decode("id\tWRONG\tFEED\t100\t20000\tnote"))
        assertNull(FarmRecords.decode("id\tEXPENSE\tFEED\t0\t20000\tnote"))
        assertNull(FarmRecords.decode("id\tEXPENSE\tFEED\tabc\t20000\tnote"))
    }
}
