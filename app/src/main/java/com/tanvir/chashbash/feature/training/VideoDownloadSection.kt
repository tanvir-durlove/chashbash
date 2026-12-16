package com.tanvir.chashbash.feature.training

import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.util.Locale
import androidx.compose.ui.viewinterop.AndroidView
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.VideoDownloadManager
import com.tanvir.chashbash.domain.training.AdPlacement
import com.tanvir.chashbash.domain.training.AdPlacementPolicy
import com.tanvir.chashbash.domain.training.LessonVideo
import com.tanvir.chashbash.domain.training.VideoCatalog
import com.tanvir.chashbash.domain.training.VideoDownloadState
import kotlinx.coroutines.launch

private val VideoTonal = Color(0xFFEFF6EC)
private val VideoMediumGreen = Color(0xFF4C956C)
private val VideoDeepGreen = Color(0xFF2C6E49)
private val VideoWarmTonal = Color(0xFFFFF6E0)

/**
 * Step video: hosted remotely (plain HTTPS URL), downloaded once, watched
 * offline. Nothing is bundled in the APK. On a step screen only that
 * step's video is shown ([stepIndex]); the check stage passes the step
 * count, which surfaces a recap video when the lesson has one (shed).
 * Until the R2 base URL is configured the catalog is empty and this
 * shows a calm coming-soon card; the step can be finished from text.
 */
@Composable
fun VideoDownloadSection(
    lessonId: String,
    stepIndex: Int? = null,
    modifier: Modifier = Modifier,
) {
    val allVideos = VideoCatalog.forLesson(lessonId)
    val videos = if (stepIndex == null) {
        allVideos
    } else {
        allVideos.filter { it.stepIndex == stepIndex }
    }
    if (allVideos.isNotEmpty() && videos.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.video_section_title),
            style = MaterialTheme.typography.titleSmall,
        )
        if (videos.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = VideoTonal),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.illustration_loading_sun_waves),
                        contentDescription = stringResource(R.string.illustration_desc),
                        modifier = Modifier.fillMaxWidth().height(72.dp),
                    )
                    Text(
                        text = stringResource(R.string.video_coming_soon),
                        style = MaterialTheme.typography.bodyMedium,
                        color = VideoDeepGreen,
                    )
                }
            }
        } else {
            videos.forEach { VideoDownloadContent(it) }
        }
    }
}

/** One-decimal MB (600 KB is "০.৬ MB", not "১ MB"), Bangla digits in Bangla. */
internal fun formatVideoSizeMb(sizeBytes: Long, language: String): String {
    val mb = String.format(Locale.US, "%.1f", sizeBytes / (1024.0 * 1024.0))
    if (language == "en") return mb
    val bnDigits = "০১২৩৪৫৬৭৮৯"
    return mb.map { ch -> if (ch.isDigit()) bnDigits[ch - '0'] else ch }.joinToString("")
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

    val language = LocalConfiguration.current.locales[0].language
    Text(
        text = if (language == "en") video.titleEn else video.titleBn,
        style = MaterialTheme.typography.titleSmall,
    )
    Text(
        text = stringResource(
            R.string.video_meta,
            formatVideoSizeMb(video.sizeBytes, language),
            video.durationSeconds,
        ),
        style = MaterialTheme.typography.bodySmall,
    )
    when (val current = state) {
        is VideoDownloadState.NotDownloaded, is VideoDownloadState.Failed -> {
            if (current is VideoDownloadState.Failed) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = VideoWarmTonal),
                ) {
                    Text(
                        text = stringResource(R.string.video_download_failed),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            Button(
                onClick = {
                    scope.launch {
                        state = manager.download(video) { state = it }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text(stringResource(R.string.video_download))
            }
            AdPlaceholder(AdPlacement.VIDEO_DOWNLOAD)
        }
        is VideoDownloadState.Downloading -> {
            LinearProgressIndicator(
                progress = { current.fraction },
                color = VideoMediumGreen,
                trackColor = VideoTonal,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(24.dp)),
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { watching = !watching },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(52.dp),
                ) {
                    Text(
                        stringResource(
                            if (watching) R.string.video_stop else R.string.video_watch_offline,
                        ),
                    )
                }
                TextButton(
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
