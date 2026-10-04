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
}
