package com.tanvir.chashbash.feature.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.LocationSource
import com.tanvir.chashbash.data.LocationStore
import com.tanvir.chashbash.domain.location.District
import com.tanvir.chashbash.domain.location.Districts
import java.util.Locale

fun districtDisplayName(district: District): String =
    if (Locale.getDefault().language == "en") district.nameEn else district.nameBn

private fun districtDivisionName(district: District): String =
    if (Locale.getDefault().language == "en") district.divisionEn else district.divisionBn

/**
 * District picker: auto-detect (coarse location only, nearest district town)
 * or manual search over all 64 districts. Selection is stored locally.
 */
@Composable
fun LocationScreen(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val store = remember { LocationStore(context) }
    var selected by remember { mutableStateOf(store.selected()) }
    var query by remember { mutableStateOf("") }
    var statusRes by remember { mutableStateOf<Int?>(null) }
    var detecting by remember { mutableStateOf(false) }

    fun applyDetected(location: Location?) {
        detecting = false
        val district = location?.let { Districts.nearest(it.latitude, it.longitude) }
        if (district == null) {
            statusRes = R.string.location_detect_failed
        } else {
            store.save(district, LocationSource.AUTO)
            selected = district
            statusRes = R.string.location_detected_note
        }
    }

    fun detect() {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            statusRes = R.string.location_detect_failed
            return
        }
        detecting = true
        statusRes = null
        try {
            val lastKnown = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
                .firstNotNullOfOrNull { provider ->
                    runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
                }
            if (lastKnown != null) {
                applyDetected(lastKnown)
                return
            }
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    manager.removeUpdates(this)
                    applyDetected(location)
                }
            }
            manager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, listener)
        } catch (e: SecurityException) {
            detecting = false
            statusRes = R.string.location_permission_denied
        } catch (e: IllegalArgumentException) {
            detecting = false
            statusRes = R.string.location_detect_failed
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) detect() else statusRes = R.string.location_permission_denied
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            text = stringResource(R.string.location_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.location_note),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        selected?.let { district ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                Text(
                    text = stringResource(
                        R.string.location_current,
                        districtDisplayName(district),
                        districtDivisionName(district),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        Button(
            onClick = {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    detect()
                } else {
                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            },
            enabled = !detecting,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Text(
                text = stringResource(
                    if (detecting) R.string.location_detecting else R.string.location_auto_detect,
                ),
            )
        }
        statusRes?.let { res ->
            Text(
                text = stringResource(res),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.location_search_hint)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 12.dp),
        ) {
            items(Districts.search(query), key = { it.id }) { district ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable {
                            store.save(district, LocationSource.MANUAL)
                            selected = district
                            statusRes = null
                        },
                ) {
                    Text(
                        text = stringResource(
                            R.string.location_district_row,
                            districtDisplayName(district),
                            districtDivisionName(district),
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
        OutlinedButton(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text(text = stringResource(R.string.location_done))
        }
    }
}
