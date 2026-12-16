package com.tanvir.chashbash.domain.planning

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class DataSource { RESEARCH, USER_PROVIDED }
enum class DataArea { ALL_BANGLADESH, USER_AREA }

/**
 * Where a planning figure comes from. Every result screen must show
 * source, data date, area and confidence next to its figures; figures
 * older than [STALE_AFTER_DAYS] must carry a stale warning, and LOW
 * confidence must never be presented as certain.
 */
data class DataProvenance(
    val source: DataSource,
    val dataDate: LocalDate,
    val area: DataArea,
    val confidence: Confidence,
) {
    /**
     * District name to display, or null for the generic area label.
     * Research data covers all Bangladesh: the user's selected district
     * must never be shown as the data area (Testing ticket T-1a).
     */
    fun displayAreaName(selectedDistrictName: String?): String? =
        selectedDistrictName?.takeIf { area == DataArea.USER_AREA && it.isNotBlank() }

    fun isStale(today: LocalDate, staleAfterDays: Long = STALE_AFTER_DAYS): Boolean =
        ChronoUnit.DAYS.between(dataDate, today) > staleAfterDays

    companion object {
        const val STALE_AFTER_DAYS = 180L

        /** Dec 2026 research seed data (see research notes in repo docs). */
        val RESEARCH_SEED = DataProvenance(
            source = DataSource.RESEARCH,
            dataDate = LocalDate.of(2026, 12, 15),
            area = DataArea.ALL_BANGLADESH,
            confidence = Confidence.MEDIUM,
        )
    }
}
