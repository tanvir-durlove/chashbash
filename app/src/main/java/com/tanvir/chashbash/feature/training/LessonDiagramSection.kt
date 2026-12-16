package com.tanvir.chashbash.feature.training

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.domain.training.DiagramCatalog

/**
 * Per-lesson whiteboard diagram slot. Shows the lesson's diagram image
 * (whole subject on a board, measurement labels, colour highlights) when
 * one is bundled; until then a whiteboard-style placeholder keeps the slot
 * ready. Sits above the video download section: diagram now, Veo video
 * download later — both structures stay in place.
 */
@Composable
fun LessonDiagramSection(lessonId: String, modifier: Modifier = Modifier) {
    val diagram = DiagramCatalog.forLesson(lessonId)
    val context = LocalContext.current
    val drawableRes = diagram?.let {
        context.resources.getIdentifier(it.drawableName, "drawable", context.packageName)
            .takeIf { res -> res != 0 }
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.diagram_section_title),
            style = MaterialTheme.typography.titleSmall,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFFEFEE3))
                .border(2.dp, Color(0xFF2C6E49), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (drawableRes != null) {
                Image(
                    painter = painterResource(drawableRes),
                    contentDescription = stringResource(R.string.diagram_desc),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(220.dp).padding(8.dp),
                )
            } else {
                Text(
                    text = stringResource(R.string.diagram_coming_soon),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF2C6E49),
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}
