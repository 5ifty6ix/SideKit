package com.example

import com.sidekit.app.data.CalibrationDataStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for Sidekit calibration math and constants.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun isoStandardCardDimensions_areAccurate() {
    // ISO/IEC 7810 ID-1 standard: 85.60 mm x 53.98 mm
    assertEquals(85.60f, CalibrationDataStore.STANDARD_CARD_WIDTH_MM, 0.001f)
    assertEquals(53.98f, CalibrationDataStore.STANDARD_CARD_HEIGHT_MM, 0.001f)
    assertEquals(3.18f, CalibrationDataStore.STANDARD_CARD_CORNER_RADIUS_MM, 0.001f)
  }

  @Test
  fun calibrationFactor_defaultsToUnity() {
    assertEquals(1.0f, CalibrationDataStore.DEFAULT_CALIBRATION_FACTOR, 0.0001f)
    assertTrue(CalibrationDataStore.MIN_CALIBRATION_FACTOR < 1.0f)
    assertTrue(CalibrationDataStore.MAX_CALIBRATION_FACTOR > 1.0f)
  }

  @Test
  fun portraitCardDimensions_fitStandardMobileScreens() {
    val portraitWidthMm = CalibrationDataStore.STANDARD_CARD_HEIGHT_MM // 53.98 mm
    val portraitHeightMm = CalibrationDataStore.STANDARD_CARD_WIDTH_MM // 85.60 mm
    // Standard phone screen widths are 65-75 mm, so 53.98 mm fits with ample margin
    assertTrue("Portrait width must be less than 60mm to fit on all phones", portraitWidthMm < 60f)
    assertTrue("Portrait height is standard card length", portraitHeightMm > 80f)
  }

  @Test
  fun realRulerReferenceGauge_threeInchesMatchesMm() {
    val threeInchesInMm = 3.0f * 25.4f
    assertEquals(76.2f, threeInchesInMm, 0.001f)
  }

  @Test
  fun orientationConstants_areProperlyDefined() {
    assertEquals("PORTRAIT", CalibrationDataStore.ORIENTATION_PORTRAIT)
    assertEquals("LANDSCAPE", CalibrationDataStore.ORIENTATION_LANDSCAPE)
    assertEquals("AUTO", CalibrationDataStore.ORIENTATION_AUTO)
  }

  @Test
  fun flashlightEffects_containAllModes() {
    val modes = com.sidekit.app.ui.screens.flashlight.FlashlightEffect.values()
    assertTrue(modes.contains(com.sidekit.app.ui.screens.flashlight.FlashlightEffect.STEADY))
    assertTrue(modes.contains(com.sidekit.app.ui.screens.flashlight.FlashlightEffect.STROBE))
    assertTrue(modes.contains(com.sidekit.app.ui.screens.flashlight.FlashlightEffect.SOS))
    assertTrue(modes.contains(com.sidekit.app.ui.screens.flashlight.FlashlightEffect.POLICE))
  }

  @Test
  fun rulerMeasureModes_containAllModes() {
    val modes = com.sidekit.app.ui.screens.ruler.RulerMeasureMode.values()
    assertTrue(modes.contains(com.sidekit.app.ui.screens.ruler.RulerMeasureMode.POINT_TOUCH))
    assertTrue(modes.contains(com.sidekit.app.ui.screens.ruler.RulerMeasureMode.SINGLE_SIDE))
    assertTrue(modes.contains(com.sidekit.app.ui.screens.ruler.RulerMeasureMode.DUAL_CALIPER))
    assertTrue(modes.contains(com.sidekit.app.ui.screens.ruler.RulerMeasureMode.AREA_BOX))
  }
}
