package com.tanvir.chashbash.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

/**
 * Signature visual: layered haor/paddy horizon ("সেলাই করা মাঠ, ভোরের হাওর").
 * [growth] 0f..1f raises the sun and the seedling row, so progress in
 * the app literally grows the field.
 */
@Composable
fun FieldHorizon(
    growth: Float = 0.35f,
    modifier: Modifier = Modifier,
) {
    val cream = Color(0xFFFEFEE3)
    val medium = Color(0xFF4C956C)
    val deep = Color(0xFF2C6E49)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
    ) {
        val w = size.width
        val h = size.height
        drawRect(cream)
        // Sun rising with growth.
        val sunY = h * (0.62f - 0.34f * growth.coerceIn(0f, 1f))
        drawCircle(
            color = Color(0xFFF2C14E),
            radius = h * 0.13f,
            center = Offset(w * 0.72f, sunY),
        )
        // Far ridge.
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.58f)
                quadraticBezierTo(w * 0.3f, h * 0.42f, w * 0.62f, h * 0.56f)
                quadraticBezierTo(w * 0.85f, h * 0.64f, w, h * 0.54f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            color = medium.copy(alpha = 0.55f),
        )
        // Near field.
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.76f)
                quadraticBezierTo(w * 0.35f, h * 0.62f, w * 0.7f, h * 0.74f)
                quadraticBezierTo(w * 0.9f, h * 0.8f, w, h * 0.72f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            color = deep,
        )
        // Seedling row: stems grow with progress.
        val stemH = h * (0.05f + 0.13f * growth.coerceIn(0f, 1f))
        for (i in 0..8) {
            val x = w * (0.08f + i * 0.105f)
            val baseY = h * 0.9f
            drawLine(
                color = cream,
                start = Offset(x, baseY),
                end = Offset(x, baseY - stemH),
                strokeWidth = 4f,
            )
            drawLine(
                color = cream,
                start = Offset(x, baseY - stemH),
                end = Offset(x - w * 0.025f, baseY - stemH - h * 0.035f),
                strokeWidth = 4f,
            )
            drawLine(
                color = cream,
                start = Offset(x, baseY - stemH),
                end = Offset(x + w * 0.025f, baseY - stemH - h * 0.035f),
                strokeWidth = 4f,
            )
        }
    }
}
