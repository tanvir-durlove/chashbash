package com.tanvir.chashbash.ui

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R

private val SunGreen = Color(0xFF4C956C)
private val WaveGreen = Color(0xFF2C6E49)

/**
 * Sun-and-waves loading state per design spec: sun rises, two wave lines
 * draw left to right over a 2400ms cycle. Reduced motion (animator
 * duration scale 0) shows the static complete mark. Never used on the
 * triage/help screen.
 */
@Composable
fun CalmLoading(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val reducedMotion = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    val transition = rememberInfiniteTransition(label = "calmLoading")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "progress",
    )
    val p = if (reducedMotion) 1f else progress
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(160.dp, 120.dp)) {
            val sunFraction = (p / 0.6f).coerceIn(0f, 1f)
            val sunY = size.height * 0.42f + (1f - sunFraction) * 18.dp.toPx()
            drawCircle(
                color = SunGreen,
                radius = size.height * 0.16f,
                center = Offset(size.width / 2f, sunY),
            )
            val wave1 = (p / 0.7f).coerceIn(0f, 1f)
            val wave2 = ((p - 0.15f) / 0.7f).coerceIn(0f, 1f)
            listOf(0.74f to wave1, 0.88f to wave2).forEach { (yFraction, fraction) ->
                val y = size.height * yFraction
                val path = Path().apply {
                    moveTo(size.width * 0.15f, y)
                    quadraticBezierTo(
                        size.width * 0.325f, y - size.height * 0.09f,
                        size.width * 0.5f, y,
                    )
                    quadraticBezierTo(
                        size.width * 0.675f, y + size.height * 0.09f,
                        size.width * 0.85f, y,
                    )
                }
                val measure = PathMeasure()
                measure.setPath(path, false)
                val segment = Path()
                measure.getSegment(0f, measure.length * fraction, segment, true)
                drawPath(
                    path = segment,
                    color = WaveGreen,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = stringResource(R.string.loading_calculating),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
