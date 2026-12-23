package de.kruemelopment.org.drckmichspiel.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.kruemelopment.org.drckmichspiel.model.SymbolType

/**
 * Crisp, theme-aware vector drawings for the 4 classic "Drück mich" symbols:
 * Circle, Rectangle, Square, and Smiley.
 */
@Composable
fun SymbolGraphic(
    symbol: SymbolType,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val strokeWidth = (this.size.minDimension * 0.1f).coerceAtLeast(3.dp.toPx())
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

        when (symbol) {
            SymbolType.CIRCLE -> {
                val radius = (this.size.minDimension / 2f) - strokeWidth
                drawCircle(
                    color = tint,
                    radius = radius,
                    center = center,
                    style = stroke
                )
            }

            SymbolType.RECTANGLE -> {
                val rectW = this.size.width - strokeWidth * 2
                val rectH = (this.size.height - strokeWidth * 2) * 0.62f
                val top = (this.size.height - rectH) / 2f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(strokeWidth, top),
                    size = Size(rectW, rectH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = stroke
                )
            }

            SymbolType.SQUARE -> {
                val side = this.size.minDimension - strokeWidth * 2.4f
                val left = (this.size.width - side) / 2f
                val top = (this.size.height - side) / 2f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(left, top),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = stroke
                )
            }

            SymbolType.SMILEY -> {
                val radius = (this.size.minDimension / 2f) - strokeWidth
                drawCircle(
                    color = tint,
                    radius = radius,
                    center = center,
                    style = stroke
                )
                // Eyes
                val eyeRadius = radius * 0.13f
                val eyeOffsetX = radius * 0.34f
                val eyeY = center.y - radius * 0.22f
                drawCircle(
                    color = tint,
                    radius = eyeRadius,
                    center = Offset(center.x - eyeOffsetX, eyeY)
                )
                drawCircle(
                    color = tint,
                    radius = eyeRadius,
                    center = Offset(center.x + eyeOffsetX, eyeY)
                )
                // Smile arc
                val arcSize = radius * 1.1f
                drawArc(
                    color = tint,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(center.x - arcSize / 2f, center.y - arcSize / 2.2f),
                    size = Size(arcSize, arcSize),
                    style = stroke
                )
            }
        }
    }
}
