package com.tanvir.chashbash.feature.training

import android.widget.VideoView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.VideoDownloadManager
import com.tanvir.chashbash.domain.training.AdPlacement
import com.tanvir.chashbash.domain.training.AdPlacementPolicy
import com.tanvir.chashbash.domain.training.LessonVideo
import com.tanvir.chashbash.domain.training.VideoCatalog
import com.tanvir.chashbash.domain.training.VideoDownloadState
import kotlinx.coroutines.launch

/**
 * Per-lesson video: hosted remotely (plain HTTPS URL), downloaded once, watched
 * offline. Nothing is bundled in the APK. Until a video batch is approved
 * the catalog is empty and this shows a coming-soon state.
 */
@Composable
fun VideoDownloadSection(lessonId: String, modifier: Modifier = Modifier) {
    val videos = VideoCatalog.forLesson(lessonId)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.video_section_title),
            style = MaterialTheme.typography.titleSmall,
        )
        if (videos.isEmpty()) {
            Text(
                text = stringResource(R.string.video_coming_soon),
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            videos.forEach { VideoDownloadContent(it) }
        }
    }
}

@Composable
private fun VideoDownloadContent(video: LessonVideo) {
    val context = LocalContext.current
    val manager = remember { VideoDownloadManager(context) }
    val scope = rememberCoroutineScope()
    var state by remember(video.lessonId, video.stepIndex) {
        mutableStateOf<VideoDownloadState>(
            if (manager.isDownloaded(video)) {
                VideoDownloadState.Downloaded
            } else {
                VideoDownloadState.NotDownloaded
            },
        )
    }
    var watching by remember(video.lessonId, video.stepIndex) { mutableStateOf(false) }

    Text(
        text = if (androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language == "en") video.titleEn else video.titleBn,
        style = MaterialTheme.typography.titleSmall,
    )
    Text(
        text = stringResource(
            R.string.video_meta,
            ((video.sizeBytes + 1024 * 1024 - 1) / (1024 * 1024)).toInt().coerceAtLeast(1),
            ((video.durationSeconds + 59) / 60).coerceAtLeast(1),
        ),
        style = MaterialTheme.typography.bodySmall,
    )
    when (val current = state) {
        is VideoDownloadState.NotDownloaded, is VideoDownloadState.Failed -> {
            if (current is VideoDownloadState.Failed) {
                Text(
                    text = stringResource(R.string.video_download_failed),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            AdPlaceholder(AdPlacement.VIDEO_DOWNLOAD)
            Button(
                onClick = {
                    scope.launch {
                        state = manager.download(video) { state = it }
                    }
                },
            ) {
                Text(stringResource(R.string.video_download))
            }
        }
        is VideoDownloadState.Downloading -> {
            LinearProgressIndicator(
                progress = { current.fraction },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(
                    R.string.video_downloading,
                    (current.fraction * 100).toInt(),
                ),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        is VideoDownloadState.Downloaded -> {
            if (watching) {
                AdPlaceholder(AdPlacement.VIDEO_WATCH)
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoPath(manager.cachedFile(video).absolutePath)
                            setOnPreparedListener { it.start() }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { watching = !watching }) {
                    Text(
                        stringResource(
                            if (watching) R.string.video_stop else R.string.video_watch_offline,
                        ),
                    )
                }
                OutlinedButton(
                    onClick = {
                        watching = false
                        manager.delete(video)
                        state = VideoDownloadState.NotDownloaded
                    },
                ) {
                    Text(stringResource(R.string.video_delete_download))
                }
            }
        }
    }
}

/**
 * Placeholder for the future AdMob placement in the download/watch flow.
 * No ad SDK or account yet — this only reserves the structure.
 * Never render this on triage/help screens (see AdPlacementPolicy).
 */
@Composable
fun AdPlaceholder(placement: AdPlacement, modifier: Modifier = Modifier) {
    if (!AdPlacementPolicy.isAllowed(placement)) return
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Text(
            text = stringResource(R.string.ad_placeholder),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
        )
    }
}
