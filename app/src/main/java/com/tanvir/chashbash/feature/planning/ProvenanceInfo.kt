package com.tanvir.chashbash.feature.planning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.domain.planning.Confidence
import com.tanvir.chashbash.domain.planning.DataArea
import com.tanvir.chashbash.domain.planning.DataProvenance
import com.tanvir.chashbash.domain.planning.DataSource
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Source, date, area, confidence (+ stale / low-confidence warnings). */
@Composable
fun ProvenanceInfo(provenance: DataProvenance, areaName: String? = null) {
    val source = stringResource(
        when (provenance.source) {
            DataSource.RESEARCH -> R.string.provenance_source_research
            DataSource.USER_PROVIDED -> R.string.provenance_source_user
        },
    )
    val area = when {
        provenance.displayAreaName(areaName) != null ->
            provenance.displayAreaName(areaName)!!
        provenance.area == DataArea.USER_AREA ->
            stringResource(R.string.provenance_area_user)
        else -> stringResource(R.string.provenance_area_all_bd)
    }
    val confidence = stringResource(
        when (provenance.confidence) {
            Confidence.HIGH -> R.string.confidence_high
            Confidence.MEDIUM -> R.string.confidence_medium
            Confidence.LOW -> R.string.confidence_low
        },
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(
                R.string.provenance_line,
                source,
                localizePlanningDigits(
                    provenance.dataDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                    planningLanguage(),
                ),
                area,
                confidence,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (provenance.source == DataSource.RESEARCH) {
            Text(
                text = stringResource(R.string.provenance_institution),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (provenance.confidence == Confidence.LOW) {
            Text(
                text = stringResource(R.string.provenance_low_warning),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (provenance.isStale(LocalDate.now())) {
            Text(
                text = stringResource(R.string.provenance_stale_warning),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
