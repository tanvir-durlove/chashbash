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
 * one is bundled. Until a diagram exists the section is hidden entirely
 * (Minor 3) instead of taking 220dp on every step screen; the catalog
 * structure stays ready for the first approved diagram batch.
 */
@Composable
fun LessonDiagramSection(lessonId: String, modifier: Modifier = Modifier) {
    val diagram = DiagramCatalog.forLesson(lessonId) ?: return
    val context = LocalContext.current
    val drawableRes = context.resources
        .getIdentifier(diagram.drawableName, "drawable", context.packageName)
        .takeIf { res -> res != 0 } ?: return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.diagram_section_title),
            style = MaterialTheme.typography.titleSmall,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFFEFEE3))
                .border(2.dp, Color(0xFF2C6E49), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = stringResource(R.string.diagram_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(220.dp).padding(8.dp),
            )
        }
    }
}
