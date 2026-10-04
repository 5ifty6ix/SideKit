package com.sidekit.app.ui.screens.ruler

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidekit.app.data.CalibrationDataStore
import com.sidekit.app.ui.theme.CaliperBottomMatte
import com.sidekit.app.ui.theme.CaliperTopMatte
import androidx.compose.ui.input.pointer.positionChanged
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun RulerScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCalibration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val dataStore = remember { CalibrationDataStore.getInstance(context) }
    val calibrationFactor by dataStore.calibrationFactorFlow.collectAsState(initial = 1.0f)
    val continuousModeSaved by dataStore.continuousModeFlow.collectAsState(initial = false)
    val hapticsEnabled by dataStore.hapticsEnabledFlow.collectAsState(initial = true)

    var isContinuousMode by remember { mutableStateOf(false) }
    LaunchedEffect(continuousModeSaved) {
        isContinuousMode = continuousModeSaved
    }

    // Auto-fade controls: fades out top and bottom navigation after opening
    var controlsVisible by remember { mutableStateOf(true) }
    LaunchedEffect(controlsVisible) {
        if (controlsVisible) {
            delay(2800)
            controlsVisible = false
        }
    }

    // Hardware Display Metrics
    val displayMetrics = remember(context) { context.resources.displayMetrics }
    val ydpi = remember(displayMetrics) {
        if (displayMetrics.ydpi > 50f) displayMetrics.ydpi else displayMetrics.densityDpi.toFloat()
    }

    // Calculate calibrated pixel ratios
    val basePixelsPerMm = remember(ydpi) { ydpi / 25.4f }
    val pixelsPerMm = remember(basePixelsPerMm, calibrationFactor) {
        basePixelsPerMm * calibrationFactor
    }
    val pixelsPerInch = remember(ydpi, calibrationFactor) {
        ydpi * calibrationFactor
    }

    // State for Continuous scroll offset
    var scrollOffsetPx by remember { mutableFloatStateOf(0f) }

    // Caliper Positions (in physical screen pixels)
    var topCaliperY by remember { mutableFloatStateOf(200f) }
    var bottomCaliperY by remember { mutableFloatStateOf(650f) }

    // Track previous mm crossings for haptic ticks
    var lastTopMmTick by remember { mutableIntStateOf(0) }
    var lastBottomMmTick by remember { mutableIntStateOf(0) }

    // Haptic feedback trigger function
    fun triggerTick() {
        if (hapticsEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }
    }

    // Calculate physical measurements between calipers
    val distancePx = abs(bottomCaliperY - topCaliperY)
    val distanceMm = if (pixelsPerMm > 0f) distancePx / pixelsPerMm else 0f
    val distanceInches = if (pixelsPerInch > 0f) distancePx / pixelsPerInch else 0f
    val distanceCm = distanceMm / 10.0f

    // Format fraction representation for inches
    fun formatInchFraction(inches: Float): String {
        val whole = inches.toInt()
        val remainder = inches - whole
        val sixteenths = (remainder * 16.0f).roundToInt()
        return when {
            sixteenths == 0 -> if (whole > 0) "$whole\"" else "0\""
            sixteenths == 16 -> "${whole + 1}\""
            sixteenths % 8 == 0 -> if (whole > 0) "$whole 1/2\"" else "1/2\""
            sixteenths % 4 == 0 -> {
                val quarters = sixteenths / 4
                if (whole > 0) "$whole $quarters/4\"" else "$quarters/4\""
            }
            sixteenths % 2 == 0 -> {
                val eighths = sixteenths / 2
                if (whole > 0) "$whole $eighths/8\"" else "$eighths/8\""
            }
            else -> if (whole > 0) "$whole $sixteenths/16\"" else "$sixteenths/16\""
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val screenHeightPx = constraints.maxHeight.toFloat()
        val screenWidthPx = constraints.maxWidth.toFloat()

        // Initialize caliper default spacing if unset
        LaunchedEffect(screenHeightPx) {
            if (screenHeightPx > 0) {
                topCaliperY = screenHeightPx * 0.28f
                bottomCaliperY = screenHeightPx * 0.68f
            }
        }

        // Ruler Background Canvas with dynamic tap-to-toggle and scroll gestures
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isContinuousMode) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var isDrag = false
                        var lastY = down.position.y
                        do {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (change.positionChanged()) {
                                val dragY = change.position.y - lastY
                                lastY = change.position.y
                                if (abs(dragY) > 2f) {
                                    isDrag = true
                                    if (isContinuousMode) {
                                        change.consume()
                                        scrollOffsetPx += dragY
                                        triggerTick()
                                    }
                                }
                            }
                        } while (event.changes.any { it.pressed })
                        if (!isDrag) {
                            controlsVisible = !controlsVisible
                        }
                    }
                }
        ) {
            RulerCanvas(
                pixelsPerMm = pixelsPerMm,
                pixelsPerInch = pixelsPerInch,
                scrollOffsetPx = scrollOffsetPx,
                topCaliperY = topCaliperY,
                bottomCaliperY = bottomCaliperY,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top Caliper Drag Line & Handle
        CaliperLine(
            yPosition = topCaliperY,
            accentColor = CaliperTopMatte,
            label = "TOP CALIPER",
            screenWidthPx = screenWidthPx,
            onDrag = { dragY ->
                val newY = (topCaliperY + dragY).coerceIn(40f, screenHeightPx - 40f)
                val currentMm = ((newY - scrollOffsetPx) / pixelsPerMm).roundToInt()
                if (currentMm != lastTopMmTick) {
                    lastTopMmTick = currentMm
                    triggerTick()
                }
                topCaliperY = newY
            }
        )

        // Bottom Caliper Drag Line & Handle
        CaliperLine(
            yPosition = bottomCaliperY,
            accentColor = CaliperBottomMatte,
            label = "BOTTOM CALIPER",
            screenWidthPx = screenWidthPx,
            onDrag = { dragY ->
                val newY = (bottomCaliperY + dragY).coerceIn(40f, screenHeightPx - 40f)
                val currentMm = ((newY - scrollOffsetPx) / pixelsPerMm).roundToInt()
                if (currentMm != lastBottomMmTick) {
                    lastBottomMmTick = currentMm
                    triggerTick()
                }
                bottomCaliperY = newY
            }
        )

        // Floating Precision Measurement Readout Pill
        val centerCaliperY = (topCaliperY + bottomCaliperY) / 2f
        val readoutY = centerCaliperY.coerceIn(120f, screenHeightPx - 140f)

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, readoutY.roundToInt() - 36) }
                .padding(horizontal = 24.dp)
        ) {
            MeasurementPill(
                distanceMm = distanceMm,
                distanceCm = distanceCm,
                distanceInches = distanceInches,
                inchFraction = formatInchFraction(distanceInches),
                onCopy = {
                    val clipText = String.format(
                        "%.2f mm (%.2f cm) | %.3f in (%s)",
                        distanceMm,
                        distanceCm,
                        distanceInches,
                        formatInchFraction(distanceInches)
                    )
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("Sidekit Measurement", clipText)
                    clipboard.setPrimaryClip(clip)
                    scope.launch {
                        snackbarHostState.showSnackbar("Copied: $clipText")
                    }
                    triggerTick()
                }
            )
        }

        // Top Controls Overlay Bar (Fades away for distraction-free measuring)
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { -it },
            exit = fadeOut(animationSpec = tween(400)) + slideOutVertically(animationSpec = tween(400)) { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("ruler_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Hub",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Continuous mode toggle
                        IconButton(
                            onClick = {
                                val newMode = !isContinuousMode
                                isContinuousMode = newMode
                                scope.launch { dataStore.setContinuousMode(newMode) }
                                triggerTick()
                            },
                            modifier = Modifier.testTag("continuous_mode_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = "Toggle Continuous Scroll",
                                tint = if (isContinuousMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Reset calipers & scroll offset
                        IconButton(
                            onClick = {
                                scrollOffsetPx = 0f
                                topCaliperY = screenHeightPx * 0.28f
                                bottomCaliperY = screenHeightPx * 0.68f
                                triggerTick()
                            },
                            modifier = Modifier.testTag("reset_calipers_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "Reset Calipers",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Calibration wizard button
                        IconButton(
                            onClick = onNavigateToCalibration,
                            modifier = Modifier.testTag("ruler_calibration_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Calibrate Screen",
                                tint = if (calibrationFactor != 1.0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Bottom Controls & Status (Fades away automatically)
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { it },
            exit = fadeOut(animationSpec = tween(400)) + slideOutVertically(animationSpec = tween(400)) { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shadowElevation = 3.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Text(
                    text = "Tap screen to toggle controls",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // Bottom Notification Banner / Snackbars
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            SnackbarHost(hostState = snackbarHostState)
        }
    }
}

@Composable
private fun CaliperLine(
    yPosition: Float,
    accentColor: Color,
    label: String,
    screenWidthPx: Float,
    onDrag: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(0, yPosition.roundToInt() - 20) }
            .height(40.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.y)
                }
            }
    ) {
        // High visibility horizontal laser guideline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .height(2.5.dp)
                .background(accentColor)
        )

        // Left Tactile Handle Pill
        Surface(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp),
            shape = RoundedCornerShape(12.dp),
            color = accentColor,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Drag $label",
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Right Tactile Handle Pill
        Surface(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            shape = RoundedCornerShape(12.dp),
            color = accentColor,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Drag $label",
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MeasurementPill(
    distanceMm: Float,
    distanceCm: Float,
    distanceInches: Float,
    inchFraction: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCopy)
            .testTag("measurement_readout_pill"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Metric Readout
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%.1f mm", distanceMm),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = String.format("%.2f cm", distanceCm),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .width(1.dp)
                    .height(30.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )

            // Imperial Readout
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%.2f in", distanceInches),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CaliperBottomMatte
                )
                Text(
                    text = inchFraction,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Tap to Copy",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
