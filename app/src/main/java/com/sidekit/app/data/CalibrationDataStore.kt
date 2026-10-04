package com.sidekit.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.sidekitDataStore: DataStore<Preferences> by preferencesDataStore(name = "sidekit_preferences")

class CalibrationDataStore(private val context: Context) {

    companion object {
        val KEY_CALIBRATION_FACTOR = floatPreferencesKey("calibration_scale_factor")
        val KEY_CONTINUOUS_MODE = booleanPreferencesKey("continuous_scroll_mode")
        val KEY_HAPTICS_ENABLED = booleanPreferencesKey("tactile_haptics_enabled")
        val KEY_UNIT_PREFERENCE = stringPreferencesKey("measurement_unit_preference")
        val KEY_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val KEY_ORIENTATION = stringPreferencesKey("ruler_orientation")
        val KEY_INDENT_FROM_EDGE = booleanPreferencesKey("indent_from_edge")
        val KEY_KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")

        // Standard ISO/IEC 7810 ID-1 dimensions (Credit card / Driver's license)
        const val STANDARD_CARD_WIDTH_MM = 85.60f
        const val STANDARD_CARD_HEIGHT_MM = 53.98f
        const val STANDARD_CARD_CORNER_RADIUS_MM = 3.18f

        const val DEFAULT_CALIBRATION_FACTOR = 1.0f
        const val MIN_CALIBRATION_FACTOR = 0.700f
        const val MAX_CALIBRATION_FACTOR = 1.300f

        const val UNIT_BOTH = "BOTH"
        const val UNIT_METRIC = "METRIC"
        const val UNIT_IMPERIAL = "IMPERIAL"

        const val ORIENTATION_PORTRAIT = "PORTRAIT"
        const val ORIENTATION_LANDSCAPE = "LANDSCAPE"
        const val ORIENTATION_AUTO = "AUTO"

        const val THEME_SYSTEM = "SYSTEM"
        const val THEME_LIGHT = "LIGHT"
        const val THEME_DARK = "DARK"

        @Volatile
        private var INSTANCE: CalibrationDataStore? = null

        fun getInstance(context: Context): CalibrationDataStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CalibrationDataStore(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    val calibrationFactorFlow: Flow<Float> = context.sidekitDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_CALIBRATION_FACTOR] ?: DEFAULT_CALIBRATION_FACTOR
        }

    val continuousModeFlow: Flow<Boolean> = context.sidekitDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_CONTINUOUS_MODE] ?: false
        }

    val hapticsEnabledFlow: Flow<Boolean> = context.sidekitDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_HAPTICS_ENABLED] ?: true
        }

    val unitPreferenceFlow: Flow<String> = context.sidekitDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_UNIT_PREFERENCE] ?: UNIT_BOTH
        }

    val themeModeFlow: Flow<String> = context.sidekitDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_THEME_MODE] ?: THEME_SYSTEM
        }

    val orientationFlow: Flow<String> = context.sidekitDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_ORIENTATION] ?: ORIENTATION_PORTRAIT
        }

    val indentFromEdgeFlow: Flow<Boolean> = context.sidekitDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_INDENT_FROM_EDGE] ?: false
        }

    val keepScreenOnFlow: Flow<Boolean> = context.sidekitDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_KEEP_SCREEN_ON] ?: true
        }

    suspend fun setCalibrationFactor(factor: Float) {
        val clamped = factor.coerceIn(MIN_CALIBRATION_FACTOR, MAX_CALIBRATION_FACTOR)
        context.sidekitDataStore.edit { preferences ->
            preferences[KEY_CALIBRATION_FACTOR] = clamped
        }
    }

    suspend fun resetCalibrationFactor() {
        context.sidekitDataStore.edit { preferences ->
            preferences[KEY_CALIBRATION_FACTOR] = DEFAULT_CALIBRATION_FACTOR
        }
    }

    suspend fun setContinuousMode(enabled: Boolean) {
        context.sidekitDataStore.edit { preferences ->
            preferences[KEY_CONTINUOUS_MODE] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.sidekitDataStore.edit { preferences ->
            preferences[KEY_HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setUnitPreference(unit: String) {
        context.sidekitDataStore.edit { preferences ->
            preferences[KEY_UNIT_PREFERENCE] = unit
        }
    }

    suspend fun setThemeMode(mode: String) {
        context.sidekitDataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = mode
        }
    }

    suspend fun setOrientation(orientation: String) {
        context.sidekitDataStore.edit { preferences ->
            preferences[KEY_ORIENTATION] = orientation
        }
    }

    suspend fun setIndentFromEdge(enabled: Boolean) {
        context.sidekitDataStore.edit { preferences ->
            preferences[KEY_INDENT_FROM_EDGE] = enabled
        }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.sidekitDataStore.edit { preferences ->
            preferences[KEY_KEEP_SCREEN_ON] = enabled
        }
    }
}
