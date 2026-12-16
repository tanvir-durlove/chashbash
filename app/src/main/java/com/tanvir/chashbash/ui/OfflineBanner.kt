package com.tanvir.chashbash.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.isOnline
import com.tanvir.chashbash.data.onlineFlow
import com.tanvir.chashbash.domain.offline.ConnectivityState

/**
 * Shown while offline: cached data stays usable, anything beyond the
 * cache needs internet. Live connectivity decides visibility (T-3d);
 * retry re-checks once, and its result is discarded on the next live
 * change so a stale "online" reading never hides the banner.
 * Manual entries and progress are never cleared by a refresh.
 */
@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val liveOnline by remember(context) { onlineFlow(context) }
        .collectAsState(initial = isOnline(context))
    var manualCheckOnline by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(liveOnline) { manualCheckOnline = null }
    if (!ConnectivityState.isOfflineBannerVisible(liveOnline, manualCheckOnline)) return
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.offline_banner),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { manualCheckOnline = isOnline(context) }) {
                Text(text = stringResource(R.string.offline_retry))
            }
        }
    }
}
