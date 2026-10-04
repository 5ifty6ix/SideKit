package com.sidekit.app.ui.screens.ruler

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.sidekit.app.ui.theme.PaletteDustyRose
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class RulerMeasureMode {
    POINT_TOUCH,
    SINGLE_SIDE,
    DUAL_CALIPER,
    AREA_BOX
}

@Composable
fun RulerScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCalibration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val dataStore = remember { CalibrationDataStore.getInstance(context) }
    val calibrationFactor by dataStore.calibrationFactorFlow.collectAsState(initial = 1.0f)
    val continuousModeSaved by dataStore.continuousModeFlow.collectAsState(initial = false)
    val hapticsEnabled by dataStore.hapticsEnabledFlow.collectAsState(initial = true)
    val savedOrientation by dataStore.orientationFlow.collectAsState(initial = CalibrationDataStore.ORIENTATION_LANDSCAPE)
    val indentFromEdgeSaved by dataStore.indentFromEdgeFlow.collectAsState(initial = false)
    val keepScreenOnSaved by dataStore.keepScreenOnFlow.collectAsState(initial = true)
    val savedUnitPreference by dataStore.unitPreferenceFlow.collectAsState(initial = CalibrationDataStore.UNIT_METRIC)

    var isLandscape by remember { mutableStateOf(true) }
    var indentFromEdge by remember { mutableStateOf(false) }
    var keepScreenOn by remember { mutableStateOf(true) }
    var activeUnit by remember { mutableStateOf("cm") } // "cm" or "inch"
    var measureMode by remember { mutableStateOf(RulerMeasureMode.DUAL_CALIPER) }

    var showSettingsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(savedOrientation) {
        isLandscape = (savedOrientation == CalibrationDataStore.ORIENTATION_LANDSCAPE)
    }
    LaunchedEffect(indentFromEdgeSaved) {
        indentFromEdge = indentFromEdgeSaved
    }
    LaunchedEffect(keepScreenOnSaved) {
        keepScreenOn = keepScreenOnSaved
    }
    LaunchedEffect(savedUnitPreference) {
        activeUnit = if (savedUnitPreference == CalibrationDataStore.UNIT_IMPERIAL) "inch" else "cm"
    }

    // Keep screen always ON effect
    DisposableEffect(keepScreenOn) {
        if (keepScreenOn) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Auto-fade controls: fades out chrome after 3.2s of inactivity
    var controlsVisible by remember { mutableStateOf(true) }
    LaunchedEffect(controlsVisible) {
        if (controlsVisible) {
            delay(3200)
            controlsVisible = false
        }
    }

    // Hardware Display Metrics
    val displayMetrics = remember(context) { context.resources.displayMetrics }
    val ydpi = remember(displayMetrics) {
        if (displayMetrics.ydpi > 50f) displayMetrics.ydpi else displayMetrics.densityDpi.toFloat()
    }

    // Calibrated pixel ratios
    val basePixelsPerMm = remember(ydpi) { ydpi / 25.4f }
    val pixelsPerMm = remember(basePixelsPerMm, calibrationFactor) {
        basePixelsPerMm * calibrationFactor
    }
    val pixelsPerInch = remember(ydpi, calibrationFactor) {
        ydpi * calibrationFactor
    }

    // Indent offset in pixels (4mm case bumper compensation)
    val indentPx = if (indentFromEdge) 4.0f * pixelsPerMm else 0f

    // Scroll offset for continuous scroll mode
    var scrollOffsetPx by remember { mutableFloatStateOf(0f) }

    // Caliper positions (X coordinates if Landscape, Y coordinates if Portrait)
    var caliper1Pos by remember { mutableFloatStateOf(160f) }
    var caliper2Pos by remember { mutableFloatStateOf(520f) }

    // 2D Box Dimensions (width and height in screen pixels)
    var boxWidthPx by remember { mutableFloatStateOf(320f) }
    var boxHeightPx by remember { mutableFloatStateOf(240f) }

    // Track previous mm crossings for haptic ticks
    var lastMmTick by remember { mutableIntStateOf(0) }

    fun triggerTick() {
        if (hapticsEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }
    }

    // Calculate physical measurements
    val effectiveSpanPx = when (measureMode) {
        RulerMeasureMode.SINGLE_SIDE -> abs(caliper2Pos - indentPx)
        RulerMeasureMode.DUAL_CALIPER -> abs(caliper2Pos - caliper1Pos)
        RulerMeasureMode.POINT_TOUCH -> abs(caliper2Pos - indentPx)
        RulerMeasureMode.AREA_BOX -> boxWidthPx
    }

    val distanceMm = if (pixelsPerMm > 0f) effectiveSpanPx / pixelsPerMm else 0f
    val distanceCm = distanceMm / 10.0f
    val distanceInches = if (pixelsPerInch > 0f) effectiveSpanPx / pixelsPerInch else 0f

    // For 2D Area Mode
    val boxHeightMm = if (pixelsPerMm > 0f) boxHeightPx / pixelsPerMm else 0f
    val boxHeightCm = boxHeightMm / 10.0f
    val boxHeightInches = if (pixelsPerInch > 0f) boxHeightPx / pixelsPerInch else 0f
    val areaCm2 = distanceCm * boxHeightCm
    val areaIn2 = distanceInches * boxHeightInches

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

        // Initialize default caliper positions based on orientation
        LaunchedEffect(screenWidthPx, screenHeightPx, isLandscape) {
            if (isLandscape) {
                caliper1Pos = screenWidthPx * 0.22f
                caliper2Pos = screenWidthPx * 0.72f
                boxWidthPx = screenWidthPx * 0.45f
                boxHeightPx = screenHeightPx * 0.50f
            } else {
                caliper1Pos = screenHeightPx * 0.25f
                caliper2Pos = screenHeightPx * 0.65f
                boxWidthPx = screenWidthPx * 0.65f
                boxHeightPx = screenHeightPx * 0.35f
            }
        }

        // Tap on screen to toggle controls / Touch to measure
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isLandscape, measureMode) {
                    detectTapGestures { tapOffset ->
                        controlsVisible = !controlsVisible
                        if (measureMode == RulerMeasureMode.POINT_TOUCH) {
                            val newPos = if (isLandscape) tapOffset.x else tapOffset.y
                            caliper2Pos = newPos
                            triggerTick()
                        }
                    }
                }
        ) {
            // RULER CANVAS
            RulerCanvas(
                pixelsPerMm = pixelsPerMm,
                pixelsPerInch = pixelsPerInch,
                scrollOffsetPx = scrollOffsetPx,
                caliper1Pos = caliper1Pos,
                caliper2Pos = caliper2Pos,
                isLandscape = isLandscape,
                isSingleMode = (measureMode == RulerMeasureMode.SINGLE_SIDE || measureMode == RulerMeasureMode.POINT_TOUCH),
                is2DMode = (measureMode == RulerMeasureMode.AREA_BOX),
                boxWidthPx = boxWidthPx,
                boxHeightPx = boxHeightPx,
                indentFromEdgePx = indentPx,
                measurementUnit = if (activeUnit == "inch") CalibrationDataStore.UNIT_IMPERIAL else CalibrationDataStore.UNIT_METRIC,
                modifier = Modifier.fillMaxSize()
            )
        }

        // =====================================================================
        // INTERACTIVE CALIPERS / HANDLES
        // =====================================================================
        if (measureMode == RulerMeasureMode.DUAL_CALIPER) {
            if (isLandscape) {
                // Left Caliper (Drags horizontally)
                LandscapeCaliperLine(
                    xPosition = caliper1Pos,
                    accentColor = CaliperTopMatte,
                    label = "Caliper 1",
                    screenHeightPx = screenHeightPx,
                    onDrag = { dx ->
                        caliper1Pos = (caliper1Pos + dx).coerceIn(indentPx, screenWidthPx - 20f)
                        val mmVal = (caliper1Pos / pixelsPerMm).roundToInt()
                        if (mmVal != lastMmTick) { lastMmTick = mmVal; triggerTick() }
                    }
                )

                // Right Caliper (Drags horizontally)
                LandscapeCaliperLine(
                    xPosition = caliper2Pos,
                    accentColor = CaliperBottomMatte,
                    label = "Caliper 2",
                    screenHeightPx = screenHeightPx,
                    onDrag = { dx ->
                        caliper2Pos = (caliper2Pos + dx).coerceIn(indentPx, screenWidthPx - 20f)
                        val mmVal = (caliper2Pos / pixelsPerMm).roundToInt()
                        if (mmVal != lastMmTick) { lastMmTick = mmVal; triggerTick() }
                    }
                )
            } else {
                // Top Caliper (Drags vertically)
                PortraitCaliperLine(
                    yPosition = caliper1Pos,
                    accentColor = CaliperTopMatte,
                    label = "Caliper 1",
                    screenWidthPx = screenWidthPx,
                    onDrag = { dy ->
                        caliper1Pos = (caliper1Pos + dy).coerceIn(indentPx, screenHeightPx - 20f)
                        val mmVal = (caliper1Pos / pixelsPerMm).roundToInt()
                        if (mmVal != lastMmTick) { lastMmTick = mmVal; triggerTick() }
                    }
                )

                // Bottom Caliper (Drags vertically)
                PortraitCaliperLine(
                    yPosition = caliper2Pos,
                    accentColor = CaliperBottomMatte,
                    label = "Caliper 2",
                    screenWidthPx = screenWidthPx,
                    onDrag = { dy ->
                        caliper2Pos = (caliper2Pos + dy).coerceIn(indentPx, screenHeightPx - 20f)
                        val mmVal = (caliper2Pos / pixelsPerMm).roundToInt()
                        if (mmVal != lastMmTick) { lastMmTick = mmVal; triggerTick() }
                    }
                )
            }
        } else if (measureMode == RulerMeasureMode.SINGLE_SIDE || measureMode == RulerMeasureMode.POINT_TOUCH) {
            // Single movable caliper
            if (isLandscape) {
                LandscapeCaliperLine(
                    xPosition = caliper2Pos,
                    accentColor = MaterialTheme.colorScheme.primary,
                    label = "Measure Edge",
                    screenHeightPx = screenHeightPx,
                    onDrag = { dx ->
                        caliper2Pos = (caliper2Pos + dx).coerceIn(indentPx, screenWidthPx - 20f)
                        val mmVal = (caliper2Pos / pixelsPerMm).roundToInt()
                        if (mmVal != lastMmTick) { lastMmTick = mmVal; triggerTick() }
                    }
                )
            } else {
                PortraitCaliperLine(
                    yPosition = caliper2Pos,
                    accentColor = MaterialTheme.colorScheme.primary,
                    label = "Measure Edge",
                    screenWidthPx = screenWidthPx,
                    onDrag = { dy ->
                        caliper2Pos = (caliper2Pos + dy).coerceIn(indentPx, screenHeightPx - 20f)
                        val mmVal = (caliper2Pos / pixelsPerMm).roundToInt()
                        if (mmVal != lastMmTick) { lastMmTick = mmVal; triggerTick() }
                    }
                )
            }
        } else if (measureMode == RulerMeasureMode.AREA_BOX) {
            // 2D Box Mode handles in center
            val boxLeft = (screenWidthPx - boxWidthPx) / 2f
            val boxTop = (screenHeightPx - boxHeightPx) / 2f

            Box(
                modifier = Modifier
                    .offset { IntOffset((boxLeft + boxWidthPx - 20).roundToInt(), (boxTop + boxHeightPx - 20).roundToInt()) }
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(2.dp, Color.White, CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            boxWidthPx = (boxWidthPx + dragAmount.x * 2f).coerceIn(60f, screenWidthPx - 40f)
                            boxHeightPx = (boxHeightPx + dragAmount.y * 2f).coerceIn(60f, screenHeightPx - 40f)
                            triggerTick()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Resize 2D Area",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // =====================================================================
        // FLOATING MEASUREMENT PILL READOUT
        // =====================================================================
        val readoutX = if (isLandscape) {
            ((caliper1Pos + caliper2Pos) / 2f).coerceIn(120f, screenWidthPx - 160f)
        } else {
            screenWidthPx / 2f
        }

        val readoutY = if (isLandscape) {
            screenHeightPx / 2f
        } else {
            ((caliper1Pos + caliper2Pos) / 2f).coerceIn(140f, screenHeightPx - 160f)
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset {
                    if (isLandscape) {
                        IntOffset((readoutX - screenWidthPx / 2f).roundToInt(), (screenHeightPx * 0.12f).roundToInt())
                    } else {
                        IntOffset(0, (readoutY - screenHeightPx / 2f).roundToInt())
                    }
                }
        ) {
            if (measureMode == RulerMeasureMode.AREA_BOX) {
                AreaMeasurementPill(
                    widthCm = distanceCm,
                    heightCm = boxHeightCm,
                    areaCm2 = areaCm2,
                    widthIn = distanceInches,
                    heightIn = boxHeightInches,
                    areaIn2 = areaIn2,
                    activeUnit = activeUnit,
                    onCopy = {
                        val clipText = if (activeUnit == "inch") {
                            String.format("%.2f × %.2f in (Area: %.2f sq in)", distanceInches, boxHeightInches, areaIn2)
                        } else {
                            String.format("%.2f × %.2f cm (Area: %.2f cm²)", distanceCm, boxHeightCm, areaCm2)
                        }
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Sidekit Measurement", clipText))
                        scope.launch { snackbarHostState.showSnackbar("Copied: $clipText") }
                        triggerTick()
                    }
                )
            } else {
                MeasurementPill(
                    distanceMm = distanceMm,
                    distanceCm = distanceCm,
                    distanceInches = distanceInches,
                    inchFraction = formatInchFraction(distanceInches),
                    activeUnit = activeUnit,
                    onCopy = {
                        val clipText = if (activeUnit == "inch") {
                            String.format("%.3f in (%s)", distanceInches, formatInchFraction(distanceInches))
                        } else {
                            String.format("%.2f cm (%.1f mm)", distanceCm, distanceMm)
                        }
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Sidekit Measurement", clipText))
                        scope.launch { snackbarHostState.showSnackbar("Copied: $clipText") }
                        triggerTick()
                    }
                )
            }
        }

        // =====================================================================
        // CENTER INTERACTIVE UNIT TOGGLE PILL [ inch | cm ] (Screenshot 1 Style)
        // =====================================================================
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(250)),
            exit = fadeOut(tween(350)),
            modifier = Modifier.align(if (isLandscape) Alignment.Center else Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .then(if (!isLandscape) Modifier.statusBarsPadding().padding(top = 56.dp) else Modifier)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Inch Button
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (activeUnit == "inch") MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    activeUnit = "inch"
                                    scope.launch { dataStore.setUnitPreference(CalibrationDataStore.UNIT_IMPERIAL) }
                                    triggerTick()
                                }
                                .testTag("ruler_unit_inch_toggle")
                        ) {
                            Text(
                                text = "inch",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (activeUnit == "inch") FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (activeUnit == "inch") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Cm Button
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (activeUnit == "cm") MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    activeUnit = "cm"
                                    scope.launch { dataStore.setUnitPreference(CalibrationDataStore.UNIT_METRIC) }
                                    triggerTick()
                                }
                                .testTag("ruler_unit_cm_toggle")
                        ) {
                            Text(
                                text = "cm",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (activeUnit == "cm") FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (activeUnit == "cm") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // =====================================================================
        // ACTION ICONS TOOLBAR (Screenshot 1 Style: Modes, Orientation, Settings)
        // =====================================================================
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { -it },
            exit = fadeOut(tween(350)) + slideOutVertically(tween(350)) { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button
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
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Action Icons Cluster (Modes + Orientation + Settings)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mode 1: Point / Touch to measure
                        IconButton(
                            onClick = {
                                measureMode = RulerMeasureMode.POINT_TOUCH
                                triggerTick()
                            },
                            modifier = Modifier.testTag("mode_point_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Adjust,
                                contentDescription = "Point Touch Mode",
                                tint = if (measureMode == RulerMeasureMode.POINT_TOUCH) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Mode 2: Single side caliper
                        IconButton(
                            onClick = {
                                measureMode = RulerMeasureMode.SINGLE_SIDE
                                triggerTick()
                            },
                            modifier = Modifier.testTag("mode_single_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerticalAlignBottom,
                                contentDescription = "Single Caliper Mode",
                                tint = if (measureMode == RulerMeasureMode.SINGLE_SIDE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Mode 3: Dual caliper
                        IconButton(
                            onClick = {
                                measureMode = RulerMeasureMode.DUAL_CALIPER
                                triggerTick()
                            },
                            modifier = Modifier.testTag("mode_dual_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ViewColumn,
                                contentDescription = "Dual Caliper Mode",
                                tint = if (measureMode == RulerMeasureMode.DUAL_CALIPER) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Mode 4: 2D Box / Area
                        IconButton(
                            onClick = {
                                measureMode = RulerMeasureMode.AREA_BOX
                                triggerTick()
                            },
                            modifier = Modifier.testTag("mode_box_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CropSquare,
                                contentDescription = "2D Area Box Mode",
                                tint = if (measureMode == RulerMeasureMode.AREA_BOX) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Orientation Switch (Landscape <-> Portrait)
                        IconButton(
                            onClick = {
                                val nextOrientation = !isLandscape
                                isLandscape = nextOrientation
                                scope.launch {
                                    dataStore.setOrientation(
                                        if (nextOrientation) CalibrationDataStore.ORIENTATION_LANDSCAPE else CalibrationDataStore.ORIENTATION_PORTRAIT
                                    )
                                }
                                triggerTick()
                            },
                            modifier = Modifier.testTag("orientation_toggle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ScreenRotation,
                                contentDescription = "Switch Orientation",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // 3-Dots Settings Menu (Screenshot 2)
                        IconButton(
                            onClick = {
                                showSettingsDialog = true
                                triggerTick()
                            },
                            modifier = Modifier.testTag("ruler_settings_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Ruler Settings",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // =====================================================================
        // BOTTOM HELPER DISMISS HINT
        // =====================================================================
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it },
            exit = fadeOut(tween(350)) + slideOutVertically(tween(350)) { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 10.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            ) {
                Text(
                    text = if (indentFromEdge) "Case Indent Active (+4mm) • Tap to hide controls" else "Tap screen to hide controls for full measuring space",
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

    // =========================================================================
    // RULER SETTINGS DIALOG (Directly matching Screenshot 2)
    // =========================================================================
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = {
                Text(
                    text = "Ruler Settings",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Display orientation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Display orientation",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = if (isLandscape) "Landscape" else "Portrait",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row {
                            TextButton(onClick = {
                                isLandscape = false
                                scope.launch { dataStore.setOrientation(CalibrationDataStore.ORIENTATION_PORTRAIT) }
                            }) {
                                Text("Portrait", color = if (!isLandscape) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = {
                                isLandscape = true
                                scope.launch { dataStore.setOrientation(CalibrationDataStore.ORIENTATION_LANDSCAPE) }
                            }) {
                                Text("Landscape", color = if (isLandscape) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // 2. Keep screen always ON
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Keep screen always ON",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = if (keepScreenOn) "Enabled" else "Disabled",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = keepScreenOn,
                            onCheckedChange = { isChecked ->
                                keepScreenOn = isChecked
                                scope.launch { dataStore.setKeepScreenOn(isChecked) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.surface,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // 3. Indent from the edge (case bumper compensation)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Indent from the edge",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = if (indentFromEdge) "On (+4mm bumper offset)" else "Off",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = indentFromEdge,
                            onCheckedChange = { isChecked ->
                                indentFromEdge = isChecked
                                scope.launch { dataStore.setIndentFromEdge(isChecked) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.surface,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // 4. Calibration Wizard Shortcut
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showSettingsDialog = false
                                onNavigateToCalibration()
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Hardware Calibration",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = if (calibrationFactor == 1.0f) "Auto-calibrated (1.000x)" else "Custom (${String.format("%.3fx", calibrationFactor)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Done", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }
}

/**
 * Landscape Vertical Caliper Line that drags horizontally along X.
 */
@Composable
private fun LandscapeCaliperLine(
    xPosition: Float,
    accentColor: Color,
    label: String,
    screenHeightPx: Float,
    onDrag: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .offset { IntOffset(xPosition.roundToInt() - 20, 0) }
            .width(40.dp)
            .fillMaxHeight()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x)
                }
            }
    ) {
        // High visibility vertical laser guideline
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .align(Alignment.Center)
                .width(2.5.dp)
                .background(accentColor)
        )

        // Top Tactile Handle Pill
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp),
            shape = RoundedCornerShape(12.dp),
            color = accentColor,
            shadowElevation = 6.dp
        ) {
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Drag $label",
                tint = Color.Black,
                modifier = Modifier.padding(6.dp).size(16.dp)
            )
        }

        // Bottom Tactile Handle Pill
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            shape = RoundedCornerShape(12.dp),
            color = accentColor,
            shadowElevation = 6.dp
        ) {
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Drag $label",
                tint = Color.Black,
                modifier = Modifier.padding(6.dp).size(16.dp)
            )
        }
    }
}

/**
 * Portrait Horizontal Caliper Line that drags vertically along Y.
 */
@Composable
private fun PortraitCaliperLine(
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
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Drag $label",
                tint = Color.Black,
                modifier = Modifier.padding(6.dp).size(16.dp)
            )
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
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Drag $label",
                tint = Color.Black,
                modifier = Modifier.padding(6.dp).size(16.dp)
            )
        }
    }
}

/**
 * Floating 1D Measurement Pill Readout with copy affordance.
 */
@Composable
private fun MeasurementPill(
    distanceMm: Float,
    distanceCm: Float,
    distanceInches: Float,
    inchFraction: String,
    activeUnit: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCopy)
            .testTag("measurement_readout_pill"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (activeUnit == "inch") {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = inchFraction,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = String.format("%.3f in", distanceInches),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format("%.2f cm", distanceCm),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = String.format("%.1f mm", distanceMm),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy measurement",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Floating 2D Area Measurement Pill Readout with copy affordance.
 */
@Composable
private fun AreaMeasurementPill(
    widthCm: Float,
    heightCm: Float,
    areaCm2: Float,
    widthIn: Float,
    heightIn: Float,
    areaIn2: Float,
    activeUnit: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCopy)
            .testTag("area_readout_pill"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (activeUnit == "inch") {
                    Text(
                        text = String.format("%.2f × %.2f in", widthIn, heightIn),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = String.format("Area: %.2f sq in", areaIn2),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = String.format("%.1f × %.1f cm", widthCm, heightCm),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = String.format("Area: %.2f cm²", areaCm2),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy area",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
