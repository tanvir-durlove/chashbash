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
import androidx.compose.material3.FilterChip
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
import com.tanvir.chashbash.domain.help.GoatSign
import com.tanvir.chashbash.domain.help.GoatTriageAssessor
import com.tanvir.chashbash.domain.help.PoultrySign
import com.tanvir.chashbash.domain.help.PoultryTriageAssessor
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
    var species by rememberSaveable { mutableStateOf(0) }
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                R.string.help_species_cattle,
                R.string.help_species_goat,
                R.string.help_species_poultry,
            ).forEachIndexed { index, labelRes ->
                FilterChip(
                    selected = species == index,
                    onClick = {
                        species = index
                        selected = emptySet()
                        urgency = null
                    },
                    label = { Text(stringResource(labelRes)) },
                )
            }
        }
        val signOptions: List<Pair<String, Int>> = when (species) {
            1 -> GoatSign.entries.map { it.name to it.labelRes() }
            2 -> PoultrySign.entries.map { it.name to it.labelRes() }
            else -> AnimalSign.entries.map { it.name to it.labelRes() }
        }
        signOptions.forEach { (signName, labelRes) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = signName in selected,
                    onCheckedChange = { checked ->
                        selected = if (checked) selected + signName else selected - signName
                        urgency = null
                    },
                )
                Text(text = stringResource(labelRes))
            }
        }
        if (selected.isEmpty()) {
            Text(
                text = stringResource(R.string.help_select_sign_first),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(
            enabled = selected.isNotEmpty(),
            onClick = {
                urgency = when (species) {
                    1 -> GoatTriageAssessor.assess(
                        selected.mapNotNull { name ->
                            GoatSign.entries.firstOrNull { it.name == name }
                        }.toSet(),
                    ).name
                    2 -> PoultryTriageAssessor.assess(
                        selected.mapNotNull { name ->
                            PoultrySign.entries.firstOrNull { it.name == name }
                        }.toSet(),
                    ).name
                    else -> TriageAssessor.assess(
                        selected.mapNotNull { name ->
                            AnimalSign.entries.firstOrNull { it.name == name }
                        }.toSet(),
                    ).urgency.name
                }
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
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(
                            when (level) {
                                TriageUrgency.EMERGENCY.name -> R.string.help_urgency_emergency
                                TriageUrgency.URGENT.name -> R.string.help_urgency_urgent
                                else -> R.string.help_urgency_monitor
                            },
                        ),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = stringResource(
                            when (species) {
                                1 -> R.string.help_isolation_goat
                                2 -> R.string.help_isolation_poultry
                                else -> R.string.help_isolation_cattle
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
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

private fun GoatSign.labelRes(): Int = when (this) {
    GoatSign.BREATHING_DIFFICULTY -> R.string.sign_breathing
    GoatSign.BLOATED_BELLY -> R.string.sign_bloated
    GoatSign.SUDDEN_COLLAPSE -> R.string.sign_collapse
    GoatSign.PROLONGED_KIDDING -> R.string.goat_sign_kidding
    GoatSign.NO_URINE -> R.string.sign_no_urine
    GoatSign.MOUTH_SORES_DROOLING -> R.string.goat_sign_mouth_sores
    GoatSign.DIARRHOEA -> R.string.goat_sign_diarrhoea
    GoatSign.BLOODY_STOOL -> R.string.sign_bloody_stool
    GoatSign.NOT_EATING -> R.string.sign_not_eating
    GoatSign.FEVER_SUSPECTED -> R.string.sign_fever
    GoatSign.LIMPING -> R.string.sign_limping
    GoatSign.SKIN_SORES -> R.string.goat_sign_skin_sores
}

private fun PoultrySign.labelRes(): Int = when (this) {
    PoultrySign.SUDDEN_MANY_DEATHS -> R.string.poultry_sign_sudden_deaths
    PoultrySign.BREATHING_DIFFICULTY_GASPING -> R.string.poultry_sign_gasping
    PoultrySign.NECK_TWISTING_PARALYSIS -> R.string.poultry_sign_neck_twist
    PoultrySign.BLOODY_DROPPINGS -> R.string.poultry_sign_bloody_droppings
    PoultrySign.GREEN_DROPPINGS -> R.string.poultry_sign_green_droppings
    PoultrySign.NOT_EATING_DRINKING -> R.string.poultry_sign_not_eating
    PoultrySign.EGG_DROP -> R.string.poultry_sign_egg_drop
    PoultrySign.SWOLLEN_EYES_FACE -> R.string.poultry_sign_swollen_face
    PoultrySign.RUFFLED_FEATHERS -> R.string.poultry_sign_ruffled
}
