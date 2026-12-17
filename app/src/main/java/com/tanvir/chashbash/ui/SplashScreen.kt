package com.tanvir.chashbash.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.ui.theme.ChashbashColors
import com.tanvir.chashbash.ui.theme.ChashbashMotion
import com.tanvir.chashbash.ui.theme.rememberReducedMotion
import kotlinx.coroutines.delay

// Sequence budget (checklist P0): alpana line draws over the first
// 600ms, logo sun rises and waves draw within ~1200ms, wordmark fades
// in after, whole splash <= 1800ms, then a soft fade to the app.
// 1400ms sequence + 350ms fade to the app stays within 1800ms.
private const val SplashMillis = 1400
private const val ReducedMotionHoldMillis = 700L

/**
 * Deep-green splash: alpana one-line cream drawing, logo (sun + field
 * lines, all cream on deep green), serif wordmark, then [tagline].
 *
 * TAGLINE GAP: the checklist tagline has no dedicated string resource
 * yet (only home_tagline / onboarding_subtitle, with different copy),
 * and strings.xml is out of scope here, so [tagline] defaults to null
 * and is simply not shown until that string exists. Pass
 * stringResource(...) once it does; nothing else needs to change.
 *
 * Reduced motion: static logo + wordmark, no drawing animation.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    tagline: String? = null,
) {
    val reducedMotion = rememberReducedMotion()
    // Saved so a rotation mid-splash resumes instead of restarting.
    var savedProgress by rememberSaveable { mutableFloatStateOf(0f) }
    val progress = remember { Animatable(savedProgress) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
            savedProgress = 1f
            delay(ReducedMotionHoldMillis)
        } else if (progress.value < 1f) {
            val remaining = ((1f - progress.value) * SplashMillis).toInt()
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(remaining, easing = ChashbashMotion.Easing),
            ) {
                savedProgress = value
            }
        }
        onFinished()
    }

    val p = progress.value
    val appName = stringResource(R.string.app_name)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ChashbashColors.Primary)
            .semantics { contentDescription = appName },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            Canvas(modifier = Modifier.size(200.dp)) {
                val cream = ChashbashColors.Background
                // Alpana one-line ring, drawn over the first 600ms.
                val alpanaFraction = (p * SplashMillis / 600f).coerceIn(0f, 1f)
                if (alpanaFraction > 0f) {
                    val ring = Path().apply {
                        addArc(
                            oval = Rect(
                                offset = Offset(size.width * 0.04f, size.height * 0.04f),
                                size = Size(size.width * 0.92f, size.height * 0.92f),
                            ),
                            startAngleDegrees = -90f,
                            sweepAngleDegrees = 360f,
                        )
                    }
                    val measure = PathMeasure()
                    measure.setPath(ring, false)
                    val segment = Path()
                    measure.getSegment(0f, measure.length * alpanaFraction, segment, true)
                    drawPath(
                        path = segment,
                        color = cream.copy(alpha = 0.35f),
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                // Logo on its 100 grid, centred inside the ring:
                // sun centre (50,36) r14, waves y=66 / y=82, stroke 6.
                val grid = size.width * 0.72f / 100f
                val originX = (size.width - 100f * grid) / 2f
                val originY = (size.height - 100f * grid) / 2f
                fun x(v: Float) = originX + v * grid
                fun y(v: Float) = originY + v * grid

                // Sun rises +18dp -> 0 over the first ~900ms.
                val sunFraction = (p * SplashMillis / 900f).coerceIn(0f, 1f)
                val sunRisePx = (1f - sunFraction) * 18.dp.toPx()
                drawCircle(
                    color = cream,
                    radius = 14f * grid,
                    center = Offset(x(50f), y(36f) + sunRisePx),
                )

                // Waves draw left to right, second slightly delayed,
                // both complete by ~1200ms.
                val waveFractions = listOf(
                    66f to ((p * SplashMillis - 300f) / 900f).coerceIn(0f, 1f),
                    82f to ((p * SplashMillis - 450f) / 750f).coerceIn(0f, 1f),
                )
                waveFractions.forEach { (waveY, fraction) ->
                    if (fraction <= 0f) return@forEach
                    val path = Path().apply {
                        moveTo(x(14f), y(waveY))
                        quadraticBezierTo(x(32f), y(waveY - 10f), x(50f), y(waveY))
                        quadraticBezierTo(x(68f), y(waveY + 10f), x(86f), y(waveY))
                    }
                    val measure = PathMeasure()
                    measure.setPath(path, false)
                    val segment = Path()
                    measure.getSegment(0f, measure.length * fraction, segment, true)
                    drawPath(
                        path = segment,
                        color = cream,
                        style = Stroke(width = 6f * grid, cap = StrokeCap.Round),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Wordmark fades in once the logo is mostly drawn (~850ms+).
            val wordmarkAlpha = ((p * SplashMillis - 850f) / 350f).coerceIn(0f, 1f)
            Text(
                text = appName,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 36.sp,
                    lineHeight = 44.sp,
                ),
                color = ChashbashColors.Background,
                modifier = Modifier.alpha(wordmarkAlpha),
            )

            if (tagline != null) {
                val taglineAlpha = ((p * SplashMillis - 1000f) / 350f).coerceIn(0f, 1f)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ChashbashColors.Background.copy(alpha = 0.85f),
                    modifier = Modifier.alpha(taglineAlpha),
                )
            }
        }
    }
}
