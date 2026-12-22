package de.kruemelopment.org.drckmichspiel.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import de.kruemelopment.org.drckmichspiel.ui.theme.LocalNotebookColors

/**
 * Adaptive school-notebook graph-paper background.
 * Uses dp-based spacing so squares look identical in portrait, landscape, and on tablets.
 */
@Composable
fun NotebookBackground(
    modifier: Modifier = Modifier,
    showMarginLine: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalNotebookColors.current

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = colors.paperBackground)

            val gridStepPx = 24.dp.toPx()
            val strokePx = 1.dp.toPx()

            var x = gridStepPx
            while (x < size.width) {
                drawLine(
                    color = colors.gridLine,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = strokePx
                )
                x += gridStepPx
            }

            var y = gridStepPx
            while (y < size.height) {
                drawLine(
                    color = colors.gridLine,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokePx
                )
                y += gridStepPx
            }

            if (showMarginLine) {
                val marginX = 48.dp.toPx()
                drawLine(
                    color = colors.marginLine.copy(alpha = 0.7f),
                    start = Offset(marginX, 0f),
                    end = Offset(marginX, size.height),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
        }

        content()
    }
}
