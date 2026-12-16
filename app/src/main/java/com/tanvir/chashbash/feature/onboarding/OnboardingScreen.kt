package com.tanvir.chashbash.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.ui.FieldHorizon

/** One question per screen; value before login. */
@Composable
fun OnboardingScreen(
    onDone: (startWithCattle: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by rememberSaveable { mutableStateOf(0) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.illustration_onboarding_dawn_field),
            contentDescription = stringResource(R.string.illustration_desc),
            modifier = Modifier.fillMaxWidth().height(180.dp),
        )
        FieldHorizon(growth = 0.2f + step * 0.3f)
        when (step) {
            0 -> {
                Image(
                    painter = painterResource(R.drawable.logo_mark),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(96.dp),
                )
                Text(
                    text = stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(text = stringResource(R.string.onboarding_subtitle))
                Button(
                    onClick = { step = 1 },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.onboarding_start))
                }
            }
            else -> {
                Text(
                    text = stringResource(R.string.onboarding_choose),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.onboarding_cattle),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(text = stringResource(R.string.onboarding_cattle_desc))
                        Button(
                            onClick = { onDone(true) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                        ) {
                            Text(text = stringResource(R.string.onboarding_choose_cattle))
                        }
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.onboarding_crop),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(text = stringResource(R.string.onboarding_crop_desc))
                        OutlinedButton(
                            onClick = { onDone(false) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                        ) {
                            Text(text = stringResource(R.string.onboarding_choose_crop))
                        }
                    }
                }
            }
        }
    }
}
