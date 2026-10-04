package com.sidekit.app.ui.screens.calibration

import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidekit.app.data.CalibrationDataStore
import com.sidekit.app.ui.theme.PaletteDustyRose
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalibrationScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val density = LocalDensity.current

    val dataStore = remember { CalibrationDataStore.getInstance(context) }
    val savedFactor by dataStore.calibrationFactorFlow.collectAsState(initial = 1.0f)

    var currentFactor by remember { mutableFloatStateOf(1.0f) }

    LaunchedEffect(savedFactor) {
        currentFactor = savedFactor
    }

    // Selected calibration method: 0 = Credit Card (Portrait), 1 = Real Ruler (3-Inch)
    var selectedMethod by remember { mutableIntStateOf(0) }

    // Hardware display metrics from device sensors
    val displayMetrics = remember(context) { context.resources.displayMetrics }
    val ydpi = remember(displayMetrics) {
        if (displayMetrics.ydpi > 50f) displayMetrics.ydpi else displayMetrics.densityDpi.toFloat()
    }

    val hardwarePixelsPerMm = remember(ydpi) { ydpi / 25.4f }

    // =========================================================================
    // METHOD 1: ISO/IEC 7810 ID-1 CARD (STRICTLY LOCKED ASPECT RATIO)
    // Standard ID-1 Card: 85.60 mm high x 53.98 mm wide in Portrait.
    // Locked Aspect Ratio = 53.98 / 85.60 = 0.6306075f.
    // When currentFactor changes, both width and height scale proportionally!
    // =========================================================================
    val cardAspectRatio = 53.98f / 85.60f
    val baseCardHeightMm = CalibrationDataStore.STANDARD_CARD_WIDTH_MM // 85.60 mm
    val scaledCardHeightPx = baseCardHeightMm * hardwarePixelsPerMm * currentFactor
    val scaledCardWidthPx = scaledCardHeightPx * cardAspectRatio

    val scaledCardWidthDp = with(density) { scaledCardWidthPx.toDp() }
    val scaledCardHeightDp = with(density) { scaledCardHeightPx.toDp() }
    val scaledCornerRadiusDp = with(density) { (CalibrationDataStore.STANDARD_CARD_CORNER_RADIUS_MM * hardwarePixelsPerMm * currentFactor).toDp() }

    // =========================================================================
    // METHOD 2: REAL RULER (3.0 INCH / 76.2 MM REFERENCE GAUGE)
    // The gauge height directly expands and contracts with currentFactor.
    // When slider moves, the entire ruler physically grows bigger or smaller.
    // =========================================================================
    val rulerReferenceInches = 3.0f
    val rulerReferenceHeightPx = rulerReferenceInches * ydpi * currentFactor
    val rulerReferenceHeightDp = with(density) { rulerReferenceHeightPx.toDp() }

    fun triggerTick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    val percentageDiff = ((currentFactor - 1.0f) * 100f)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Screen Calibration",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("calibration_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            currentFactor = 1.0f
                            triggerTick()
                            scope.launch {
                                dataStore.resetCalibrationFactor()
                                snackbarHostState.showSnackbar("Reset to automatic device hardware metrics")
                            }
                        },
                        modifier = Modifier.testTag("calibration_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset to Auto",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Automatic Device Hardware Calibration Info Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (currentFactor == 1.0f) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhoneAndroid,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Auto Hardware Calibrated",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (currentFactor == 1.0f) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (currentFactor == 1.0f) "Active" else "Custom",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = if (currentFactor == 1.0f) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Device physical density: ${ydpi.roundToInt()} dpi (${String.format("%.2f", hardwarePixelsPerMm)} px/mm). Auto-calibration is active by default. Manual calibration below is optional if your screen glass distorts physical scale.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Method Selector: Portrait Card vs Real Ruler
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Option 1: Credit Card (Portrait)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedMethod = 0
                                triggerTick()
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedMethod == 0) MaterialTheme.colorScheme.surface else Color.Transparent,
                        shadowElevation = if (selectedMethod == 0) 2.dp else 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                tint = if (selectedMethod == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Card (Portrait)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selectedMethod == 0) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selectedMethod == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Option 2: Real Ruler (3-Inch)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedMethod = 1
                                triggerTick()
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedMethod == 1) MaterialTheme.colorScheme.surface else Color.Transparent,
                        shadowElevation = if (selectedMethod == 1) 2.dp else 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Straighten,
                                contentDescription = null,
                                tint = if (selectedMethod == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Real Ruler (3\")",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selectedMethod == 1) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selectedMethod == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // =================================================================
            // DYNAMIC CALIBRATION DISPLAY TARGET
            // =================================================================
            if (selectedMethod == 0) {
                // METHOD 1: CREDIT CARD IN PORTRAIT MODE (LOCKED ASPECT RATIO)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Place your card portrait flat on screen. Move slider: the whole outline scales with locked ratio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = String.format("Outline: %.1f × %.1f mm (Ratio 1:1.586)", 53.98f * currentFactor, 85.60f * currentFactor),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    // Card display area with generous height so it never clips when enlarged
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 400.dp)
                            .padding(vertical = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Portrait Card Outline (Fixed Ratio: width and height scale proportionally)
                        Box(
                            modifier = Modifier
                                .size(width = scaledCardWidthDp, height = scaledCardHeightDp)
                                .clip(RoundedCornerShape(scaledCornerRadiusDp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.09f))
                                .border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(scaledCornerRadiusDp)
                                )
                                .testTag("calibration_card_guide_portrait")
                        ) {
                            // Proportional EMV Chip
                            val chipWidthDp = with(density) { (12f * hardwarePixelsPerMm * currentFactor).toDp().coerceIn(18.dp, 28.dp) }
                            val chipHeightDp = with(density) { (10f * hardwarePixelsPerMm * currentFactor).toDp().coerceIn(14.dp, 24.dp) }
                            Box(
                                modifier = Modifier
                                    .padding(start = 12.dp, top = 16.dp)
                                    .size(width = chipWidthDp, height = chipHeightDp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .border(1.dp, PaletteDustyRose.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            )

                            // Contactless waves indicator at top-right
                            Text(
                                text = ")))",
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 16.dp, end = 14.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                )
                            )

                            // Locked ratio card details
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "ISO/IEC 7810 ID-1",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "53.98 × 85.60 mm",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "LOCKED RATIO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            } else {
                // METHOD 2: REAL RULER (RULER EXPANDS & SHRINKS WITH SLIDER)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Place real ruler against screen. Move slider: the on-screen ruler dynamically grows big or small.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = String.format("Scale Length: %.2f in / %.1f mm", 3.0f * currentFactor, 76.2f * currentFactor),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    // Flexible ruler display container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 420.dp)
                            .padding(vertical = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        DynamicRulerGauge(
                            gaugeHeightDp = rulerReferenceHeightDp,
                            primaryColor = MaterialTheme.colorScheme.primary,
                            onSurfaceColor = MaterialTheme.colorScheme.onSurface,
                            accentColor = PaletteDustyRose,
                            modifier = Modifier.testTag("calibration_real_ruler_gauge")
                        )
                    }
                }
            }

            // Live Readout Pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CALIBRATION FACTOR",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format("%.3fx", currentFactor),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (currentFactor == 1.0f) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "DEVIATION",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (percentageDiff >= 0f) String.format("+%.1f%%", percentageDiff) else String.format("%.1f%%", percentageDiff),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (abs(percentageDiff) < 0.1f) MaterialTheme.colorScheme.primary else PaletteDustyRose
                        )
                    }
                }
            }

            // Fine-Grained Precision Controls (Slider + Steppers)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Size Adjustment Slider",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (currentFactor > 1.0f) "Larger (+)" else if (currentFactor < 1.0f) "Smaller (-)" else "100% (Auto)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Slider(
                        value = currentFactor,
                        onValueChange = { newValue ->
                            currentFactor = newValue
                            triggerTick()
                        },
                        valueRange = CalibrationDataStore.MIN_CALIBRATION_FACTOR..CalibrationDataStore.MAX_CALIBRATION_FACTOR,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calibration_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )

                    // Micro-Stepper Buttons (+/- 0.002)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = {
                                currentFactor = (currentFactor - 0.002f).coerceAtLeast(CalibrationDataStore.MIN_CALIBRATION_FACTOR)
                                triggerTick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stepper_minus_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease size",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Smaller (-0.2%)")
                        }

                        FilledTonalButton(
                            onClick = {
                                currentFactor = (currentFactor + 0.002f).coerceAtMost(CalibrationDataStore.MAX_CALIBRATION_FACTOR)
                                triggerTick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stepper_plus_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase size",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bigger (+0.2%)")
                        }
                    }
                }
            }

            // Save Calibration Action Button
            Button(
                onClick = {
                    scope.launch {
                        dataStore.setCalibrationFactor(currentFactor)
                        triggerTick()
                        snackbarHostState.showSnackbar(
                            String.format("Calibration committed: %.3fx", currentFactor)
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("calibration_save_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Commit Calibration to Device",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Optional: Reset back to Device Default button
            if (currentFactor != 1.0f) {
                OutlinedButton(
                    onClick = {
                        currentFactor = 1.0f
                        scope.launch {
                            dataStore.resetCalibrationFactor()
                            triggerTick()
                            snackbarHostState.showSnackbar("Reverted to automatic hardware scaling")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Revert to Device Auto-Calibration")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Dynamic physical ruler gauge that physically expands or contracts as slider moves.
 * Displays 0 to 3.0 inches (76.2 mm) with crosshair alignment calipers.
 */
@Composable
private fun DynamicRulerGauge(
    gaugeHeightDp: androidx.compose.ui.unit.Dp,
    primaryColor: Color,
    onSurfaceColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    val textPaint = remember(onSurfaceColor, density) {
        Paint().apply {
            color = onSurfaceColor.toArgb()
            textSize = with(density) { 10.sp.toPx() }
            isAntiAlias = true
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    val primaryPaint = remember(primaryColor, density) {
        Paint().apply {
            color = primaryColor.toArgb()
            textSize = with(density) { 10.sp.toPx() }
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }

    Box(
        modifier = modifier
            .width(230.dp)
            .height(gaugeHeightDp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.5.dp, primaryColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .background(primaryColor.copy(alpha = 0.06f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // TOP ZERO CROSSBAR (0.0" / 0.0 mm)
            drawLine(
                color = primaryColor,
                start = Offset(0f, 0f),
                end = Offset(width, 0f),
                strokeWidth = 4f
            )

            // BOTTOM 3-INCH CROSSBAR (3.0" / 76.2 mm)
            drawLine(
                color = primaryColor,
                start = Offset(0f, height),
                end = Offset(width, height),
                strokeWidth = 4f
            )

            // Left Edge graduations (Metric mm: 0 to 76 mm)
            val totalMm = 76.2f
            val pxPerMm = if (totalMm > 0f) height / totalMm else 0f
            if (pxPerMm > 0f) {
                for (mm in 0..76) {
                    val y = mm * pxPerMm
                    val isCm = (mm % 10 == 0)
                    val isHalfCm = (mm % 5 == 0 && !isCm)
                    val tickLen = when {
                        isCm -> 26f
                        isHalfCm -> 18f
                        else -> 10f
                    }
                    val tickColor = if (isCm) primaryColor else onSurfaceColor.copy(alpha = 0.55f)

                    drawLine(
                        color = tickColor,
                        start = Offset(0f, y),
                        end = Offset(tickLen, y),
                        strokeWidth = if (isCm) 2.2f else 1.2f
                    )

                    if (isCm && mm > 0 && mm < 76) {
                        textPaint.textAlign = Paint.Align.LEFT
                        drawContext.canvas.nativeCanvas.drawText(
                            "${mm / 10} cm",
                            tickLen + 6f,
                            y + 4f,
                            textPaint
                        )
                    }
                }
            }

            // Right Edge graduations (Imperial: 0 to 3 inches in 1/16")
            val total16ths = 48 // 3 inches * 16
            val pxPer16th = if (total16ths > 0) height / total16ths.toFloat() else 0f
            if (pxPer16th > 0f) {
                for (i in 0..total16ths) {
                    val y = i * pxPer16th
                    val isInch = (i % 16 == 0)
                    val isHalf = (i % 8 == 0 && !isInch)
                    val isQuarter = (i % 4 == 0 && !isHalf && !isInch)
                    val tickLen = when {
                        isInch -> 30f
                        isHalf -> 22f
                        isQuarter -> 16f
                        else -> 10f
                    }
                    val tickColor = if (isInch) accentColor else onSurfaceColor.copy(alpha = 0.55f)

                    drawLine(
                        color = tickColor,
                        start = Offset(width, y),
                        end = Offset(width - tickLen, y),
                        strokeWidth = if (isInch) 2.2f else 1.2f
                    )

                    if (isInch && i > 0 && i < total16ths) {
                        textPaint.textAlign = Paint.Align.RIGHT
                        drawContext.canvas.nativeCanvas.drawText(
                            "${i / 16}\"",
                            width - tickLen - 6f,
                            y + 4f,
                            textPaint
                        )
                    }
                }
            }

            // Center Guide Line & Labels
            drawLine(
                color = primaryColor.copy(alpha = 0.25f),
                start = Offset(width / 2f, 0f),
                end = Offset(width / 2f, height),
                strokeWidth = 1f
            )

            drawContext.canvas.nativeCanvas.drawText(
                "▲ TOP: 0.0 IN / 0.0 MM ▲",
                width / 2f,
                20f,
                primaryPaint
            )

            drawContext.canvas.nativeCanvas.drawText(
                "▼ 3.0 INCH (76.2 MM) ▼",
                width / 2f,
                height - 10f,
                primaryPaint
            )
        }
    }
}
