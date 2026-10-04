package com.sidekit.app.ui.screens.flashlight

import android.app.Activity
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

enum class FlashlightEffect {
    STEADY,
    STROBE,
    SOS,
    POLICE
}

data class LightColorPreset(
    val name: String,
    val color: Color,
    val description: String
)

@Composable
fun FlashlightScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val activity = context as? Activity

    // Preset color palette for flashlight
    val colorPresets = remember {
        listOf(
            LightColorPreset("Pure White", Color(0xFFFFFFFF), "Maximum illumination"),
            LightColorPreset("Warm Amber", Color(0xFFFFE082), "Gentle reading light"),
            LightColorPreset("Sunset Orange", Color(0xFFFF9800), "Cozy lantern glow"),
            LightColorPreset("Night Vision Red", Color(0xFFFF1744), "Preserves dark adaptation"),
            LightColorPreset("Tactical Green", Color(0xFF00E676), "Low-glare field signal"),
            LightColorPreset("Cyan Sky", Color(0xFF00E5FF), "Clean inspection beam"),
            LightColorPreset("Deep Blue", Color(0xFF2979FF), "Trace inspection"),
            LightColorPreset("Purple Glow", Color(0xFFD500F9), "Ambient soft blacklight"),
            LightColorPreset("Candle Soft", Color(0xFFFFF3E0), "Subtle night lamp")
        )
    }

    var selectedColor by remember { mutableStateOf(Color(0xFFFFFFFF)) }
    var brightness by remember { mutableFloatStateOf(1.0f) }
    var activeEffect by remember { mutableStateOf(FlashlightEffect.STEADY) }
    var strobeFrequencyHz by remember { mutableIntStateOf(4) } // 1 to 10 Hz

    // Custom hue slider (0..360)
    var customHue by remember { mutableFloatStateOf(0f) }
    var isCustomHueMode by remember { mutableStateOf(false) }

    // Controls visibility state: auto-fades for 100% immersive illumination
    var controlsVisible by remember { mutableStateOf(true) }

    // Haptic feedback trigger
    fun triggerTick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    // Keep screen always on while flashlight is open
    DisposableEffect(Unit) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Force maximum screen brightness while flashlight is active
    DisposableEffect(brightness) {
        val window = activity?.window
        val lp = window?.attributes
        lp?.screenBrightness = brightness.coerceIn(0.05f, 1.0f)
        window?.attributes = lp
        onDispose {
            val restoreLp = activity?.window?.attributes
            restoreLp?.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            activity?.window?.attributes = restoreLp
        }
    }

    // Auto-fade controls after 3.2 seconds
    LaunchedEffect(controlsVisible) {
        if (controlsVisible) {
            delay(3200)
            controlsVisible = false
        }
    }

    // Strobe / SOS / Police effect state
    var isLightOnInCycle by remember { mutableStateOf(true) }

    LaunchedEffect(activeEffect, strobeFrequencyHz) {
        when (activeEffect) {
            FlashlightEffect.STEADY -> {
                isLightOnInCycle = true
            }
            FlashlightEffect.STROBE -> {
                val cycleDelay = (1000L / (strobeFrequencyHz * 2)).coerceAtLeast(40L)
                while (true) {
                    isLightOnInCycle = !isLightOnInCycle
                    delay(cycleDelay)
                }
            }
            FlashlightEffect.SOS -> {
                // Morse code for SOS: ... --- ...
                val dot = 180L
                val dash = 540L
                val interElement = 180L
                val interLetter = 400L
                val interWord = 1400L

                while (true) {
                    // S: 3 dots
                    repeat(3) {
                        isLightOnInCycle = true
                        delay(dot)
                        isLightOnInCycle = false
                        delay(interElement)
                    }
                    delay(interLetter)

                    // O: 3 dashes
                    repeat(3) {
                        isLightOnInCycle = true
                        delay(dash)
                        isLightOnInCycle = false
                        delay(interElement)
                    }
                    delay(interLetter)

                    // S: 3 dots
                    repeat(3) {
                        isLightOnInCycle = true
                        delay(dot)
                        isLightOnInCycle = false
                        delay(interElement)
                    }
                    delay(interWord)
                }
            }
            FlashlightEffect.POLICE -> {
                while (true) {
                    repeat(3) {
                        selectedColor = Color(0xFFFF1744) // Red
                        isLightOnInCycle = true
                        delay(80L)
                        isLightOnInCycle = false
                        delay(60L)
                    }
                    delay(80L)
                    repeat(3) {
                        selectedColor = Color(0xFF2979FF) // Blue
                        isLightOnInCycle = true
                        delay(80L)
                        isLightOnInCycle = false
                        delay(60L)
                    }
                    delay(120L)
                }
            }
        }
    }

    // Back button handling
    BackHandler {
        onNavigateBack()
    }

    // Effective background color for full screen
    val effectiveColor = if (isLightOnInCycle) selectedColor else Color.Black

    // Screen content
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(effectiveColor)
            .pointerInput(Unit) {
                detectTapGestures {
                    controlsVisible = !controlsVisible
                    triggerTick()
                }
            }
    ) {
        // TOP APP BAR OVERLAY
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
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.65f),
                    contentColor = Color.White,
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("flashlight_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    contentColor = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = null,
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when (activeEffect) {
                                FlashlightEffect.STEADY -> "Torch Light"
                                FlashlightEffect.STROBE -> "Strobe (${strobeFrequencyHz} Hz)"
                                FlashlightEffect.SOS -> "SOS Flasher"
                                FlashlightEffect.POLICE -> "Beacon Flasher"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // BOTTOM CONTROLS PANEL OVERLAY
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it },
            exit = fadeOut(tween(350)) + slideOutVertically(tween(350)) { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.Black.copy(alpha = 0.78f),
                contentColor = Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Row 1: Effect Mode Switcher (Steady, Strobe, SOS, Police)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            FlashlightEffect.STEADY to "Torch",
                            FlashlightEffect.STROBE to "Strobe",
                            FlashlightEffect.SOS to "SOS",
                            FlashlightEffect.POLICE to "Police"
                        ).forEach { (effect, label) ->
                            val isSelected = activeEffect == effect
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        activeEffect = effect
                                        triggerTick()
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFF018F61) else Color.White.copy(alpha = 0.10f),
                                contentColor = Color.White
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp
                                    ),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    // Row 2: Color Preset Selector Swatches
                    Text(
                        text = "COLOR PALETTE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White.copy(alpha = 0.7f)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        colorPresets.forEach { preset ->
                            val isSelected = selectedColor == preset.color && !isCustomHueMode
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(preset.color)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) Color(0xFF018F61) else Color.White.copy(alpha = 0.4f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        selectedColor = preset.color
                                        isCustomHueMode = false
                                        triggerTick()
                                    }
                                    .testTag("color_preset_${preset.name.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    // Custom Color Hue Spectrum Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Custom Spectrum Hue",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color.hsv(customHue, 1f, 1f))
                                .border(1.dp, Color.White, CircleShape)
                        )
                    }

                    Slider(
                        value = customHue,
                        onValueChange = {
                            customHue = it
                            selectedColor = Color.hsv(it, 1f, 1f)
                            isCustomHueMode = true
                            triggerTick()
                        },
                        valueRange = 0f..360f,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.hsv(customHue, 1f, 1f),
                            activeTrackColor = Color.hsv(customHue, 1f, 1f),
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        )
                    )

                    // Row 3: Brightness Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Brightness7,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Brightness",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Text(
                            text = "${(brightness * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFD54F)
                        )
                    }

                    Slider(
                        value = brightness,
                        onValueChange = {
                            brightness = it
                            triggerTick()
                        },
                        valueRange = 0.1f..1.0f,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color(0xFF018F61),
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        )
                    )

                    // Strobe frequency slider if in strobe mode
                    if (activeEffect == FlashlightEffect.STROBE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Strobe Speed",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "$strobeFrequencyHz Hz",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFFD54F)
                            )
                        }
                        Slider(
                            value = strobeFrequencyHz.toFloat(),
                            onValueChange = {
                                strobeFrequencyHz = it.roundToInt()
                                triggerTick()
                            },
                            valueRange = 1f..12f,
                            steps = 10,
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color(0xFF018F61),
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            )
                        )
                    }

                    // Helper dismiss hint
                    Text(
                        text = "Tap screen to toggle controls & enter pure full illumination",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White.copy(alpha = 0.5f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
