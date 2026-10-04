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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidekit.app.data.CalibrationDataStore
import com.sidekit.app.ui.theme.CaliperBottomMatte
import com.sidekit.app.ui.theme.CaliperGuideHighlight
import com.sidekit.app.ui.theme.CaliperTopMatte
import com.sidekit.app.ui.theme.PaletteDustyRose
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

@Composable
fun RulerCanvas(
    pixelsPerMm: Float,
    pixelsPerInch: Float,
    scrollOffsetPx: Float,
    caliper1Pos: Float, // Y if portrait, X if landscape
    caliper2Pos: Float, // Y if portrait, X if landscape
    isLandscape: Boolean,
    isSingleMode: Boolean,
    is2DMode: Boolean,
    boxWidthPx: Float,
    boxHeightPx: Float,
    indentFromEdgePx: Float,
    measurementUnit: String,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    // Scaled DP dimensions
    val metricTickShort = with(density) { 10.dp.toPx() }
    val metricTickMedium = with(density) { 18.dp.toPx() }
    val metricTickLong = with(density) { 28.dp.toPx() }

    val imperialTick16th = with(density) { 8.dp.toPx() }
    val imperialTick8th = with(density) { 14.dp.toPx() }
    val imperialTickQuarter = with(density) { 20.dp.toPx() }
    val imperialTickHalf = with(density) { 26.dp.toPx() }
    val imperialTickInch = with(density) { 32.dp.toPx() }

    val textOffset = with(density) { 4.dp.toPx() }

    // Colors
    val surfaceColor = MaterialTheme.colorScheme.background
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val subtleTickColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

    // Paints
    val metricTextPaint = remember(onSurfaceColor, density) {
        Paint().apply {
            color = onSurfaceColor.toArgb()
            textSize = with(density) { 11.sp.toPx() }
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    val imperialTextPaint = remember(onSurfaceColor, density) {
        Paint().apply {
            color = onSurfaceColor.toArgb()
            textSize = with(density) { 11.sp.toPx() }
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Background
        drawRect(color = surfaceColor)

        if (isLandscape) {
            // =================================================================
            // LANDSCAPE RULER DRAWING (Horizontal top & bottom scales)
            // =================================================================
            val startX = indentFromEdgePx + scrollOffsetPx

            // Active measurement zone fill
            if (is2DMode) {
                // 2D Box mode: fill rectangle and draw border
                val boxX = (width - boxWidthPx) / 2f
                val boxY = (height - boxHeightPx) / 2f
                drawRect(
                    color = primaryColor.copy(alpha = 0.18f),
                    topLeft = Offset(boxX, boxY),
                    size = Size(boxWidthPx, boxHeightPx)
                )
                drawRect(
                    color = primaryColor,
                    topLeft = Offset(boxX, boxY),
                    size = Size(boxWidthPx, boxHeightPx),
                    style = Stroke(width = with(density) { 2.dp.toPx() })
                )
            } else {
                // 1D Caliper Span: fill span between calipers
                val spanStart = if (isSingleMode) indentFromEdgePx else min(caliper1Pos, caliper2Pos)
                val spanEnd = if (isSingleMode) caliper2Pos else max(caliper1Pos, caliper2Pos)
                val spanWidth = max(0f, spanEnd - spanStart)

                drawRect(
                    color = primaryColor.copy(alpha = 0.20f),
                    topLeft = Offset(spanStart, 0f),
                    size = Size(spanWidth, height)
                )
            }

            // Gutter background strips
            val gutterH = with(density) { 46.dp.toPx() }
            drawRect(
                color = primaryColor.copy(alpha = 0.05f),
                topLeft = Offset(0f, 0f),
                size = Size(width, gutterH)
            )
            drawRect(
                color = primaryColor.copy(alpha = 0.05f),
                topLeft = Offset(0f, height - gutterH),
                size = Size(width, gutterH)
            )

            // Draw Case Indent Guide Line if enabled
            if (indentFromEdgePx > 0f) {
                drawLine(
                    color = PaletteDustyRose,
                    start = Offset(indentFromEdgePx, 0f),
                    end = Offset(indentFromEdgePx, height),
                    strokeWidth = 2f
                )
            }

            // TOP SCALE
            val topIsImperial = measurementUnit == CalibrationDataStore.UNIT_IMPERIAL
            if (topIsImperial && pixelsPerInch > 0f) {
                // Draw Imperial on top edge
                val sixteenthPx = pixelsPerInch / 16.0f
                val maxVisible16th = ceil((width - startX) / sixteenthPx).toInt() + 1
                for (i in 0..maxVisible16th) {
                    val x = startX + (i * sixteenthPx)
                    if (x < indentFromEdgePx || x > width + 20f) continue

                    val isInch = (i % 16 == 0)
                    val isHalf = (i % 8 == 0 && !isInch)
                    val isQuarter = (i % 4 == 0 && !isHalf && !isInch)
                    val isEighth = (i % 2 == 0 && !isQuarter && !isHalf && !isInch)

                    val tickLen = when {
                        isInch -> imperialTickInch
                        isHalf -> imperialTickHalf
                        isQuarter -> imperialTickQuarter
                        isEighth -> imperialTick8th
                        else -> imperialTick16th
                    }

                    val tickColor = if (isInch) primaryColor else subtleTickColor
                    drawLine(
                        color = tickColor,
                        start = Offset(x, 0f),
                        end = Offset(x, tickLen),
                        strokeWidth = if (isInch) 2.2f else 1.0f
                    )

                    if (isInch) {
                        drawContext.canvas.nativeCanvas.drawText(
                            "${i / 16}",
                            x,
                            tickLen + with(density) { 14.sp.toPx() },
                            imperialTextPaint
                        )
                    }
                }
            } else if (pixelsPerMm > 0f) {
                // Draw Metric (mm/cm) on top edge
                val maxVisibleMm = ceil((width - startX) / pixelsPerMm).toInt() + 1
                for (mm in 0..maxVisibleMm) {
                    val x = startX + (mm * pixelsPerMm)
                    if (x < indentFromEdgePx || x > width + 20f) continue

                    val isCm = (mm % 10 == 0)
                    val isHalfCm = (mm % 5 == 0 && !isCm)
                    val tickLen = when {
                        isCm -> metricTickLong
                        isHalfCm -> metricTickMedium
                        else -> metricTickShort
                    }

                    val tickColor = if (isCm) primaryColor else subtleTickColor
                    drawLine(
                        color = tickColor,
                        start = Offset(x, 0f),
                        end = Offset(x, tickLen),
                        strokeWidth = if (isCm) 2.2f else 1.0f
                    )

                    if (isCm) {
                        drawContext.canvas.nativeCanvas.drawText(
                            "${mm / 10}",
                            x,
                            tickLen + with(density) { 14.sp.toPx() },
                            metricTextPaint
                        )
                    }
                }
            }

            // BOTTOM SCALE
            val bottomIsImperial = measurementUnit != CalibrationDataStore.UNIT_METRIC
            if (bottomIsImperial && pixelsPerInch > 0f) {
                // Imperial on bottom edge
                val sixteenthPx = pixelsPerInch / 16.0f
                val maxVisible16th = ceil((width - startX) / sixteenthPx).toInt() + 1
                for (i in 0..maxVisible16th) {
                    val x = startX + (i * sixteenthPx)
                    if (x < indentFromEdgePx || x > width + 20f) continue

                    val isInch = (i % 16 == 0)
                    val isHalf = (i % 8 == 0 && !isInch)
                    val isQuarter = (i % 4 == 0 && !isHalf && !isInch)
                    val isEighth = (i % 2 == 0 && !isQuarter && !isHalf && !isInch)

                    val tickLen = when {
                        isInch -> imperialTickInch
                        isHalf -> imperialTickHalf
                        isQuarter -> imperialTickQuarter
                        isEighth -> imperialTick8th
                        else -> imperialTick16th
                    }

                    val tickColor = if (isInch) primaryColor else subtleTickColor
                    drawLine(
                        color = tickColor,
                        start = Offset(x, height),
                        end = Offset(x, height - tickLen),
                        strokeWidth = if (isInch) 2.2f else 1.0f
                    )

                    if (isInch) {
                        drawContext.canvas.nativeCanvas.drawText(
                            "${i / 16}",
                            x,
                            height - tickLen - with(density) { 6.sp.toPx() },
                            imperialTextPaint
                        )
                    }
                }
            } else if (pixelsPerMm > 0f) {
                // Metric on bottom edge
                val maxVisibleMm = ceil((width - startX) / pixelsPerMm).toInt() + 1
                for (mm in 0..maxVisibleMm) {
                    val x = startX + (mm * pixelsPerMm)
                    if (x < indentFromEdgePx || x > width + 20f) continue

                    val isCm = (mm % 10 == 0)
                    val isHalfCm = (mm % 5 == 0 && !isCm)
                    val tickLen = when {
                        isCm -> metricTickLong
                        isHalfCm -> metricTickMedium
                        else -> metricTickShort
                    }

                    val tickColor = if (isCm) primaryColor else subtleTickColor
                    drawLine(
                        color = tickColor,
                        start = Offset(x, height),
                        end = Offset(x, height - tickLen),
                        strokeWidth = if (isCm) 2.2f else 1.0f
                    )

                    if (isCm) {
                        drawContext.canvas.nativeCanvas.drawText(
                            "${mm / 10}",
                            x,
                            height - tickLen - with(density) { 6.sp.toPx() },
                            metricTextPaint
                        )
                    }
                }
            }
        } else {
            // =================================================================
            // PORTRAIT RULER DRAWING (Vertical left & right scales)
            // =================================================================
            val startY = indentFromEdgePx + scrollOffsetPx

            // Active measurement zone fill
            if (is2DMode) {
                val boxX = (width - boxWidthPx) / 2f
                val boxY = (height - boxHeightPx) / 2f
                drawRect(
                    color = primaryColor.copy(alpha = 0.18f),
                    topLeft = Offset(boxX, boxY),
                    size = Size(boxWidthPx, boxHeightPx)
                )
                drawRect(
                    color = primaryColor,
                    topLeft = Offset(boxX, boxY),
                    size = Size(boxWidthPx, boxHeightPx),
                    style = Stroke(width = with(density) { 2.dp.toPx() })
                )
            } else {
                val spanStart = if (isSingleMode) indentFromEdgePx else min(caliper1Pos, caliper2Pos)
                val spanEnd = if (isSingleMode) caliper2Pos else max(caliper1Pos, caliper2Pos)
                val spanHeight = max(0f, spanEnd - spanStart)

                drawRect(
                    color = primaryColor.copy(alpha = 0.20f),
                    topLeft = Offset(0f, spanStart),
                    size = Size(width, spanHeight)
                )
            }

            // Gutter background strips
            val gutterW = with(density) { 50.dp.toPx() }
            drawRect(
                color = primaryColor.copy(alpha = 0.05f),
                topLeft = Offset(0f, 0f),
                size = Size(gutterW, height)
            )
            drawRect(
                color = primaryColor.copy(alpha = 0.05f),
                topLeft = Offset(width - gutterW, 0f),
                size = Size(gutterW, height)
            )

            // Case indent guide line
            if (indentFromEdgePx > 0f) {
                drawLine(
                    color = PaletteDustyRose,
                    start = Offset(0f, indentFromEdgePx),
                    end = Offset(width, indentFromEdgePx),
                    strokeWidth = 2f
                )
            }

            // LEFT SCALE (Metric mm / cm)
            if (pixelsPerMm > 0f) {
                val maxVisibleMm = ceil((height - startY) / pixelsPerMm).toInt() + 1
                for (mm in 0..maxVisibleMm) {
                    val y = startY + (mm * pixelsPerMm)
                    if (y < indentFromEdgePx || y > height + 20f) continue

                    val isCm = (mm % 10 == 0)
                    val isHalfCm = (mm % 5 == 0 && !isCm)
                    val tickLen = when {
                        isCm -> metricTickLong
                        isHalfCm -> metricTickMedium
                        else -> metricTickShort
                    }

                    val tickColor = if (isCm) primaryColor else subtleTickColor
                    drawLine(
                        color = tickColor,
                        start = Offset(0f, y),
                        end = Offset(tickLen, y),
                        strokeWidth = if (isCm) 2.2f else 1.0f
                    )

                    if (isCm) {
                        metricTextPaint.textAlign = Paint.Align.LEFT
                        drawContext.canvas.nativeCanvas.drawText(
                            "${mm / 10}",
                            tickLen + with(density) { 6.dp.toPx() },
                            y + textOffset,
                            metricTextPaint
                        )
                    }
                }
            }

            // RIGHT SCALE (Imperial 1/16")
            if (pixelsPerInch > 0f) {
                val sixteenthPx = pixelsPerInch / 16.0f
                val maxVisible16th = ceil((height - startY) / sixteenthPx).toInt() + 1
                for (i in 0..maxVisible16th) {
                    val y = startY + (i * sixteenthPx)
                    if (y < indentFromEdgePx || y > height + 20f) continue

                    val isInch = (i % 16 == 0)
                    val isHalf = (i % 8 == 0 && !isInch)
                    val isQuarter = (i % 4 == 0 && !isHalf && !isInch)
                    val isEighth = (i % 2 == 0 && !isQuarter && !isHalf && !isInch)

                    val tickLen = when {
                        isInch -> imperialTickInch
                        isHalf -> imperialTickHalf
                        isQuarter -> imperialTickQuarter
                        isEighth -> imperialTick8th
                        else -> imperialTick16th
                    }

                    val tickColor = if (isInch) CaliperBottomMatte else subtleTickColor
                    drawLine(
                        color = tickColor,
                        start = Offset(width, y),
                        end = Offset(width - tickLen, y),
                        strokeWidth = if (isInch) 2.2f else 1.0f
                    )

                    if (isInch) {
                        imperialTextPaint.textAlign = Paint.Align.RIGHT
                        drawContext.canvas.nativeCanvas.drawText(
                            "${i / 16}\"",
                            width - tickLen - with(density) { 6.dp.toPx() },
                            y + textOffset,
                            imperialTextPaint
                        )
                    }
                }
            }
        }
    }
}
