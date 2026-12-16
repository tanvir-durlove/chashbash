package com.tanvir.chashbash.feature.disease

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.domain.help.AnimalSign
import com.tanvir.chashbash.domain.help.CropHelpAssessor
import com.tanvir.chashbash.domain.help.CropSymptom
import com.tanvir.chashbash.domain.help.CropUrgency
import com.tanvir.chashbash.domain.help.TriageAssessor
import com.tanvir.chashbash.domain.help.TriageUrgency

/**
 * Livestock help is triage only: pick observable signs, get an urgency
 * level and escalation advice. No diagnosis, no medicine doses.
 * No ads on this screen, ever.
 */
@Composable
fun HelpScreen(modifier: Modifier = Modifier) {
    var selected by rememberSaveable { mutableStateOf<Set<String>>(emptySet()) }
    var urgency by rememberSaveable { mutableStateOf<String?>(null) }
    var cropSelected by rememberSaveable { mutableStateOf<Set<String>>(emptySet()) }
    var cropUrgency by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.help_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.help_red_flags_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(text = stringResource(R.string.help_red_flags))
            }
        }
        Text(
            text = stringResource(R.string.help_triage_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.help_triage_note),
            style = MaterialTheme.typography.bodySmall,
        )
        AnimalSign.entries.forEach { sign ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = sign.name in selected,
                    onCheckedChange = { checked ->
                        selected = if (checked) selected + sign.name else selected - sign.name
                        urgency = null
                    },
                )
                Text(text = stringResource(sign.labelRes()))
            }
        }
        Button(
            onClick = {
                val signs = selected.mapNotNull { name ->
                    AnimalSign.entries.firstOrNull { it.name == name }
                }.toSet()
                urgency = TriageAssessor.assess(signs).urgency.name
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.help_assess))
        }
        urgency?.let { level ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = if (level == TriageUrgency.EMERGENCY.name) {
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    )
                } else {
                    CardDefaults.cardColors()
                },
            ) {
                Text(
                    text = stringResource(
                        when (level) {
                            TriageUrgency.EMERGENCY.name -> R.string.help_urgency_emergency
                            TriageUrgency.URGENT.name -> R.string.help_urgency_urgent
                            else -> R.string.help_urgency_monitor
                        },
                    ),
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.help_first_steps_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(text = stringResource(R.string.help_first_steps))
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.help_vet_checklist_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(text = stringResource(R.string.help_vet_checklist))
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.help_crop_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(text = stringResource(R.string.help_crop_note))
            }
        }
        Text(
            text = stringResource(R.string.help_crop_symptoms_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.help_crop_symptoms_note),
            style = MaterialTheme.typography.bodySmall,
        )
        CropSymptom.entries.forEach { symptom ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = symptom.name in cropSelected,
                    onCheckedChange = { checked ->
                        cropSelected = if (checked) {
                            cropSelected + symptom.name
                        } else {
                            cropSelected - symptom.name
                        }
                        cropUrgency = null
                    },
                )
                Text(text = stringResource(symptom.labelRes()))
            }
        }
        Button(
            onClick = {
                val symptoms = cropSelected.mapNotNull { name ->
                    CropSymptom.entries.firstOrNull { it.name == name }
                }.toSet()
                cropUrgency = CropHelpAssessor.assess(symptoms).urgency.name
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.help_crop_assess))
        }
        cropUrgency?.let { level ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(
                        if (level == CropUrgency.ACT_TODAY.name) {
                            R.string.help_crop_act_today
                        } else {
                            R.string.help_crop_monitor
                        },
                    ),
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
        Text(
            text = stringResource(R.string.help_disclaimer),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private fun AnimalSign.labelRes(): Int = when (this) {
    AnimalSign.BREATHING_DIFFICULTY -> R.string.sign_breathing
    AnimalSign.BLOATED_BELLY -> R.string.sign_bloated
    AnimalSign.SUDDEN_COLLAPSE -> R.string.sign_collapse
    AnimalSign.PROLONGED_CALVING -> R.string.sign_calving
    AnimalSign.NO_URINE -> R.string.sign_no_urine
    AnimalSign.BLOODY_STOOL -> R.string.sign_bloody_stool
    AnimalSign.NOT_EATING -> R.string.sign_not_eating
    AnimalSign.FEVER_SUSPECTED -> R.string.sign_fever
    AnimalSign.MILK_DROP -> R.string.sign_milk_drop
    AnimalSign.LIMPING -> R.string.sign_limping
}

private fun CropSymptom.labelRes(): Int = when (this) {
    CropSymptom.WILTING -> R.string.crop_symptom_wilting
    CropSymptom.STEM_ROT -> R.string.crop_symptom_stem_rot
    CropSymptom.LEAF_SPOTS -> R.string.crop_symptom_leaf_spots
    CropSymptom.YELLOWING -> R.string.crop_symptom_yellowing
    CropSymptom.HOLES_IN_LEAVES -> R.string.crop_symptom_holes
    CropSymptom.WHITE_POWDER -> R.string.crop_symptom_white_powder
    CropSymptom.INSECTS_VISIBLE -> R.string.crop_symptom_insects
    CropSymptom.STUNTED_GROWTH -> R.string.crop_symptom_stunted
}
