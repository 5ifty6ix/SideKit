package com.sidekit.app.ui.screens.ruler

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidekit.app.ui.theme.CaliperBottomMatte
import com.sidekit.app.ui.theme.CaliperGuideHighlight
import com.sidekit.app.ui.theme.CaliperTopMatte
import kotlin.math.ceil
import kotlin.math.floor

@Composable
fun RulerCanvas(
    pixelsPerMm: Float,
    pixelsPerInch: Float,
    scrollOffsetPx: Float,
    topCaliperY: Float,
    bottomCaliperY: Float,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    // Scaled DP dimensions
    val metricTickShort = with(density) { 12.dp.toPx() }
    val metricTickMedium = with(density) { 20.dp.toPx() }
    val metricTickLong = with(density) { 32.dp.toPx() }

    val imperialTick16th = with(density) { 10.dp.toPx() }
    val imperialTick8th = with(density) { 16.dp.toPx() }
    val imperialTickQuarter = with(density) { 22.dp.toPx() }
    val imperialTickHalf = with(density) { 28.dp.toPx() }
    val imperialTickInch = with(density) { 36.dp.toPx() }

    val textOffsetY = with(density) { 4.dp.toPx() }

    // Colors
    val surfaceColor = MaterialTheme.colorScheme.background
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val subtleTickColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    // Native Paints for high performance text rendering
    val metricTextPaint = remember(onSurfaceColor, density) {
        Paint().apply {
            color = onSurfaceColor.toArgb()
            textSize = with(density) { 11.sp.toPx() }
            isAntiAlias = true
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    val imperialTextPaint = remember(onSurfaceColor, density) {
        Paint().apply {
            color = onSurfaceColor.toArgb()
            textSize = with(density) { 11.sp.toPx() }
            isAntiAlias = true
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    val unitHeaderPaint = remember(primaryColor, density) {
        Paint().apply {
            color = primaryColor.toArgb()
            textSize = with(density) { 12.sp.toPx() }
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Background
        drawRect(color = surfaceColor)

        // Subtle guide borders for metric (left) and imperial (right) gutters
        val metricGutterWidth = with(density) { 56.dp.toPx() }
        val imperialGutterWidth = with(density) { 56.dp.toPx() }

        // Subtle subtle background tint for measurement gutters
        drawRect(
            color = primaryColor.copy(alpha = 0.04f),
            topLeft = Offset(0f, 0f),
            size = androidx.compose.ui.geometry.Size(metricGutterWidth, height)
        )
        drawRect(
            color = CaliperBottomMatte.copy(alpha = 0.04f),
            topLeft = Offset(width - imperialGutterWidth, 0f),
            size = androidx.compose.ui.geometry.Size(imperialGutterWidth, height)
        )

        // Draw Caliper Active Measurement Zone Highlight
        val calTop = minOf(topCaliperY, bottomCaliperY)
        val calBottom = maxOf(topCaliperY, bottomCaliperY)
        drawRect(
            color = CaliperGuideHighlight,
            topLeft = Offset(0f, calTop),
            size = androidx.compose.ui.geometry.Size(width, calBottom - calTop)
        )

        // Draw Metric Ticks (Left Edge)
        if (pixelsPerMm > 0f) {
            val minVisibleMm = floor(-scrollOffsetPx / pixelsPerMm).toInt() - 2
            val maxVisibleMm = ceil((height - scrollOffsetPx) / pixelsPerMm).toInt() + 2

            val startMm = maxOf(0, minVisibleMm)
            val endMm = maxVisibleMm

            for (mm in startMm..endMm) {
                val y = scrollOffsetPx + (mm * pixelsPerMm)
                if (y < -20f || y > height + 20f) continue

                val isCentimeter = (mm % 10 == 0)
                val isHalfCentimeter = (mm % 5 == 0 && !isCentimeter)

                val tickLength = when {
                    isCentimeter -> metricTickLong
                    isHalfCentimeter -> metricTickMedium
                    else -> metricTickShort
                }

                val strokeWidth = when {
                    isCentimeter -> 2.5f
                    isHalfCentimeter -> 1.8f
                    else -> 1.0f
                }

                val tickColor = when {
                    isCentimeter -> primaryColor
                    isHalfCentimeter -> onSurfaceColor.copy(alpha = 0.8f)
                    else -> subtleTickColor
                }

                drawLine(
                    color = tickColor,
                    start = Offset(0f, y),
                    end = Offset(tickLength, y),
                    strokeWidth = strokeWidth
                )

                // Label Centimeters
                if (isCentimeter) {
                    val cmValue = mm / 10
                    drawContext.canvas.nativeCanvas.drawText(
                        "$cmValue",
                        tickLength + with(density) { 6.dp.toPx() },
                        y + textOffsetY,
                        metricTextPaint
                    )
                }
            }
        }

        // Draw Imperial Ticks (Right Edge) - 1/16th inch intervals
        if (pixelsPerInch > 0f) {
            val sixteenthPx = pixelsPerInch / 16.0f
            val minVisible16th = floor(-scrollOffsetPx / sixteenthPx).toInt() - 2
            val maxVisible16th = ceil((height - scrollOffsetPx) / sixteenthPx).toInt() + 2

            val start16th = maxOf(0, minVisible16th)
            val end16th = maxVisible16th

            for (i in start16th..end16th) {
                val y = scrollOffsetPx + (i * sixteenthPx)
                if (y < -20f || y > height + 20f) continue

                val isInch = (i % 16 == 0)
                val isHalfInch = (i % 8 == 0 && !isInch)
                val isQuarterInch = (i % 4 == 0 && !isHalfInch && !isInch)
                val isEighthInch = (i % 2 == 0 && !isQuarterInch && !isHalfInch && !isInch)

                val tickLength = when {
                    isInch -> imperialTickInch
                    isHalfInch -> imperialTickHalf
                    isQuarterInch -> imperialTickQuarter
                    isEighthInch -> imperialTick8th
                    else -> imperialTick16th
                }

                val strokeWidth = when {
                    isInch -> 2.5f
                    isHalfInch -> 2.0f
                    isQuarterInch -> 1.5f
                    isEighthInch -> 1.2f
                    else -> 1.0f
                }

                val tickColor = when {
                    isInch -> CaliperBottomMatte
                    isHalfInch -> onSurfaceColor.copy(alpha = 0.85f)
                    isQuarterInch -> onSurfaceColor.copy(alpha = 0.65f)
                    else -> subtleTickColor
                }

                drawLine(
                    color = tickColor,
                    start = Offset(width, y),
                    end = Offset(width - tickLength, y),
                    strokeWidth = strokeWidth
                )

                // Label Full Inches
                if (isInch) {
                    val inchVal = i / 16
                    drawContext.canvas.nativeCanvas.drawText(
                        "$inchVal\"",
                        width - tickLength - with(density) { 6.dp.toPx() },
                        y + textOffsetY,
                        imperialTextPaint
                    )
                }
            }
        }

        // Draw Unit Headers at the top of the gutters if origin is in view
        if (scrollOffsetPx >= 0 && scrollOffsetPx < height) {
            unitHeaderPaint.textAlign = Paint.Align.LEFT
            drawContext.canvas.nativeCanvas.drawText(
                "CM / MM",
                with(density) { 8.dp.toPx() },
                maxOf(with(density) { 20.dp.toPx() }, scrollOffsetPx - with(density) { 8.dp.toPx() }),
                unitHeaderPaint
            )

            unitHeaderPaint.textAlign = Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText(
                "INCH (1/16)",
                width - with(density) { 8.dp.toPx() },
                maxOf(with(density) { 20.dp.toPx() }, scrollOffsetPx - with(density) { 8.dp.toPx() }),
                unitHeaderPaint
            )
        }
    }
}
