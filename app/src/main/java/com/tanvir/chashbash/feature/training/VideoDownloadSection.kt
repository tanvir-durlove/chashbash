package com.tanvir.chashbash.feature.training

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.VideoView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.VideoDownloadManager
import com.tanvir.chashbash.domain.ads.AdPlacement
import com.tanvir.chashbash.feature.ads.AdsManager
import com.tanvir.chashbash.feature.ads.findActivity
import com.tanvir.chashbash.domain.training.LessonVideo
import com.tanvir.chashbash.domain.training.StepVideoSpec
import com.tanvir.chashbash.domain.training.VideoCatalog
import com.tanvir.chashbash.domain.training.VideoDownloadState
import java.util.Locale
import kotlinx.coroutines.launch

private val VideoTonal = Color(0xFFEFF6EC)
private val VideoMediumGreen = Color(0xFF4C956C)
private val VideoDeepGreen = Color(0xFF2C6E49)
private val VideoWarmTonal = Color(0xFFFFF6E0)
private val VideoCream = Color(0xFFFEFEE3)

/**
 * Step video: hosted remotely (plain HTTPS URL), downloaded once, watched
 * offline. Videos are not bundled in the APK, but each step's poster
 * thumbnail is (WebP, base64 asset), so the drawing shows even before
 * download and in the coming-soon state.
 *
 * On a step screen only that step's video is shown ([stepIndex] set,
 * large 16:9 poster); the check stage passes null and shows the whole
 * lesson as a download list (T-16a) — including the cattle-shed recap.
 * Until the R2 base URL is configured no video is downloadable and the
 * poster carries a light overlay + coming-soon chip; the step can always
 * be finished from text.
 */
@Composable
fun VideoDownloadSection(
    lessonId: String,
    stepIndex: Int? = null,
    modifier: Modifier = Modifier,
) {
    val visibleSpecs = VideoCatalog.visibleSpecs(lessonId, stepIndex)
    if (VideoCatalog.specsForLesson(lessonId).isNotEmpty() && visibleSpecs.isEmpty()) return
    val downloadable = VideoCatalog.forLesson(lessonId).associateBy { it.stepIndex }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.video_section_title),
            style = MaterialTheme.typography.titleSmall,
        )
        if (visibleSpecs.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = VideoTonal),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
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
            if (stepIndex == null && downloadable.isEmpty()) {
                Text(
                    text = stringResource(R.string.video_coming_soon),
                    style = MaterialTheme.typography.bodyMedium,
                    color = VideoDeepGreen,
                )
            }
            visibleSpecs.forEach { spec ->
                VideoDownloadContent(
                    spec = spec,
                    video = downloadable[spec.stepIndex],
                    largePoster = stepIndex != null,
                )
            }
        }
    }
}

/** Bangla digits in Bangla, Latin digits otherwise. */
internal fun localizeDigits(text: String, language: String): String {
    if (language == "en") return text
    val bnDigits = "০১২৩৪৫৬৭৮৯"
    // Only Latin digits map: Char.isDigit() is also true for Bangla
    // digits, and indexing bnDigits with those crashes (lesson video
    // crash on Bangla-locale phones, T-26a).
    return text.map { ch -> if (ch in '0'..'9') bnDigits[ch - '0'] else ch }.joinToString("")
}

/** One-decimal MB (600 KB is "০.৬ MB", not "১ MB"), Bangla digits in Bangla. */
internal fun formatVideoSizeMb(sizeBytes: Long, language: String): String =
    localizeDigits(String.format(Locale.US, "%.1f", sizeBytes / (1024.0 * 1024.0)), language)

/** Duration chip text, e.g. "০:২৪" in Bangla, "0:24" in English. */
internal fun formatVideoDuration(durationSeconds: Int, language: String): String =
    // Locale.US: default-locale formatting already emits Bangla digits
    // on bn phones, which localizeDigits must not see twice.
    localizeDigits(
        String.format(Locale.US, "%d:%02d", durationSeconds / 60, durationSeconds % 60),
        language,
    )

@Composable
private fun VideoDownloadContent(
    spec: StepVideoSpec,
    video: LessonVideo?,
    largePoster: Boolean,
) {
    val context = LocalContext.current
    val manager = remember { VideoDownloadManager(context) }
    val scope = rememberCoroutineScope()
    var state by remember(spec.lessonId, spec.stepIndex, video?.remoteUrl) {
        mutableStateOf<VideoDownloadState>(
            if (video != null && manager.isDownloaded(video)) {
                VideoDownloadState.Downloaded
            } else {
                VideoDownloadState.NotDownloaded
            },
        )
    }
    var watching by remember(spec.lessonId, spec.stepIndex) { mutableStateOf(false) }
    // Playback failed (corrupt/truncated cache, decoder error): show the
    // failed card instead of crashing or the system error dialog. The
    // download state stays Downloaded so the user can retry or delete +
    // re-download.
    var playbackFailed by remember(spec.lessonId, spec.stepIndex) { mutableStateOf(false) }
    // True from the download tap (including while the pre-download
    // interstitial is up, when state is still NotDownloaded/Failed) until
    // the download finishes: disables the button against double-taps.
    var downloadInFlight by remember(spec.lessonId, spec.stepIndex) { mutableStateOf(false) }
    val language = LocalConfiguration.current.locales[0].language
    val title = if (language == "en") {
        "Step ${spec.stepIndex + 1} video"
    } else {
        "ধাপ ${localizeDigits((spec.stepIndex + 1).toString(), language)}-এর ভিডিও"
    }
    val downloaded = state is VideoDownloadState.Downloaded

    if (largePoster) {
        if (watching && video != null) {
            VideoPlayer(
                filePath = manager.cachedFile(video).absolutePath,
                onPlaybackFailed = {
                    watching = false
                    playbackFailed = true
                },
            )
        } else {
            VideoPoster(
                spec = spec,
                comingSoon = video == null,
                downloaded = downloaded,
                language = language,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                cornerRadius = 24,
                playButtonSize = 56,
                onPlayClick = if (downloaded) {
                    {
                        playbackFailed = false
                        watching = true
                    }
                } else {
                    null
                },
            )
        }
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        Text(
            text = stringResource(
                R.string.video_meta,
                formatVideoSizeMb(spec.sizeBytes, language),
                spec.durationSeconds,
            ),
            style = MaterialTheme.typography.bodySmall,
        )
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VideoPoster(
                spec = spec,
                comingSoon = video == null,
                downloaded = downloaded,
                language = language,
                modifier = Modifier.width(96.dp).height(54.dp),
                cornerRadius = 12,
                playButtonSize = 0,
                onPlayClick = null,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = stringResource(
                        R.string.video_meta,
                        formatVideoSizeMb(spec.sizeBytes, language),
                        spec.durationSeconds,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        if (watching && video != null) {
            VideoPlayer(
                filePath = manager.cachedFile(video).absolutePath,
                onPlaybackFailed = {
                    watching = false
                    playbackFailed = true
                },
            )
        }
    }

    if (playbackFailed) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = VideoWarmTonal),
        ) {
            Text(
                text = stringResource(R.string.video_playback_failed),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
    }

    if (video == null) {
        if (largePoster) {
            Text(
                text = stringResource(R.string.video_coming_soon),
                style = MaterialTheme.typography.bodyMedium,
                color = VideoDeepGreen,
            )
        }
        return
    }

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
                enabled = !downloadInFlight,
                onClick = {
                    // In-flight guard: state stays NotDownloaded/Failed
                    // while the interstitial is up, so without this a
                    // double-tap queues a second ad + download.
                    if (downloadInFlight) return@Button
                    downloadInFlight = true
                    // Interstitial before the download (policy + daily cap
                    // inside AdsManager); the download always proceeds
                    // afterwards, even if no ad was shown.
                    AdsManager.showInterstitial(
                        activity = context.findActivity(),
                        placement = AdPlacement.VIDEO_DOWNLOAD,
                    ) {
                        scope.launch {
                            try {
                                state = manager.download(video) { state = it }
                            } finally {
                                downloadInFlight = false
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text(stringResource(R.string.video_download))
            }
        }
        is VideoDownloadState.Paused -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = VideoWarmTonal),
            ) {
                Text(
                    text = stringResource(R.string.video_download_paused),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = {
                        if (!watching) playbackFailed = false
                        watching = !watching
                    },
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
                        playbackFailed = false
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
 * Shared offline player for both the step screen and the lesson list
 * (T-26a crash fix). The [VideoView] is created once per [filePath] in the
 * AndroidView factory — recomposition never recreates it or resets the
 * path (no update block), and [key] only swaps the view when the file
 * itself changes. Playback errors go to [onPlaybackFailed] (failed card,
 * no crash, no system "can't play" dialog: the listener returns true).
 * On release the player is stopped and its listeners cleared so a late
 * prepared/error callback cannot touch a detached view.
 */
@Composable
private fun VideoPlayer(
    filePath: String,
    onPlaybackFailed: () -> Unit,
) {
    key(filePath) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setOnErrorListener { _, _, _ ->
                        onPlaybackFailed()
                        true
                    }
                    setOnPreparedListener { player ->
                        // The view may have been detached (user navigated
                        // away / stopped) while preparing; starting then
                        // can throw. Never let it crash the lesson.
                        runCatching {
                            if (isAttachedToWindow) player.start()
                        }
                    }
                    runCatching { setVideoPath(filePath) }
                        .onFailure {
                            // Posted: factory runs during composition, and
                            // the callback writes Compose state.
                            post { onPlaybackFailed() }
                        }
                }
            },
            onRelease = { view ->
                view.setOnErrorListener(null)
                view.setOnPreparedListener(null)
                // stopPlayback() releases the underlying MediaPlayer
                // (VideoView has no release() of its own).
                runCatching { view.stopPlayback() }
            },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(24.dp)),
        )
    }
}

/**
 * Bundled poster thumbnail with play button, duration chip, coming-soon
 * overlay/chip, and a green tick once downloaded (spec v0.2).
 */
@Composable
private fun VideoPoster(
    spec: StepVideoSpec,
    comingSoon: Boolean,
    downloaded: Boolean,
    language: String,
    modifier: Modifier = Modifier,
    cornerRadius: Int,
    playButtonSize: Int,
    onPlayClick: (() -> Unit)?,
) {
    val context = LocalContext.current
    val bitmap = remember(spec.thumbnailAsset) {
        runCatching {
            val encoded = context.assets.open(spec.thumbnailAsset).bufferedReader().readText()
            val bytes = Base64.decode(encoded, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius.dp))
            .background(VideoTonal)
            .then(
                if (onPlayClick != null) {
                    Modifier.clickable { onPlayClick() }
                } else {
                    Modifier
                },
            ),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = stringResource(R.string.video_thumbnail_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (comingSoon) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.35f)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VideoDeepGreen)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.video_coming_soon_chip),
                    color = VideoCream,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        if (playButtonSize > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(playButtonSize.dp)
                    .clip(CircleShape)
                    .background(VideoDeepGreen.copy(alpha = if (comingSoon) 0.75f else 1f)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.30f, size.height * 0.18f)
                        lineTo(size.width * 0.82f, size.height * 0.50f)
                        lineTo(size.width * 0.30f, size.height * 0.82f)
                        close()
                    }
                    drawPath(path, color = VideoCream)
                }
            }
        }
        if (downloaded) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(VideoMediumGreen),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 7.dp, vertical = 2.dp),
        ) {
            Text(
                text = formatVideoDuration(spec.durationSeconds, language),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
