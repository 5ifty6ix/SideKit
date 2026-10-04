import { AppPreferences, MeasurementUnit, ThemeMode, OrientationMode } from '../types';

export const STANDARD_CARD_WIDTH_MM = 85.60;
export const STANDARD_CARD_HEIGHT_MM = 53.98;
export const STANDARD_CARD_CORNER_RADIUS_MM = 3.18;

export const DEFAULT_CALIBRATION_FACTOR = 1.0;
export const MIN_CALIBRATION_FACTOR = 0.700;
export const MAX_CALIBRATION_FACTOR = 1.300;

const STORAGE_KEYS = {
  CALIBRATION_FACTOR: 'sidekit_calibration_scale_factor',
  CONTINUOUS_MODE: 'sidekit_continuous_scroll_mode',
  HAPTICS_ENABLED: 'sidekit_tactile_haptics_enabled',
  UNIT_PREFERENCE: 'sidekit_measurement_unit_preference',
  THEME_MODE: 'sidekit_app_theme_mode',
  ORIENTATION: 'sidekit_ruler_orientation',
  INDENT_FROM_EDGE: 'sidekit_indent_from_edge',
  KEEP_SCREEN_ON: 'sidekit_keep_screen_on',
} as const;

export function loadPreferences(): AppPreferences {
  try {
    const rawFactor = localStorage.getItem(STORAGE_KEYS.CALIBRATION_FACTOR);
    const parsedFactor = rawFactor ? parseFloat(rawFactor) : DEFAULT_CALIBRATION_FACTOR;
    const clampedFactor = Math.min(Math.max(isNaN(parsedFactor) ? 1.0 : parsedFactor, MIN_CALIBRATION_FACTOR), MAX_CALIBRATION_FACTOR);

    return {
      calibrationFactor: clampedFactor,
      continuousMode: localStorage.getItem(STORAGE_KEYS.CONTINUOUS_MODE) === 'true',
      hapticsEnabled: localStorage.getItem(STORAGE_KEYS.HAPTICS_ENABLED) !== 'false',
      unitPreference: (localStorage.getItem(STORAGE_KEYS.UNIT_PREFERENCE) as MeasurementUnit) || 'BOTH',
      themeMode: (localStorage.getItem(STORAGE_KEYS.THEME_MODE) as ThemeMode) || 'SYSTEM',
      orientation: (localStorage.getItem(STORAGE_KEYS.ORIENTATION) as OrientationMode) || 'LANDSCAPE',
      indentFromEdge: localStorage.getItem(STORAGE_KEYS.INDENT_FROM_EDGE) === 'true',
      keepScreenOn: localStorage.getItem(STORAGE_KEYS.KEEP_SCREEN_ON) !== 'false',
    };
  } catch {
    return {
      calibrationFactor: DEFAULT_CALIBRATION_FACTOR,
      continuousMode: false,
      hapticsEnabled: true,
      unitPreference: 'BOTH',
      themeMode: 'SYSTEM',
      orientation: 'LANDSCAPE',
      indentFromEdge: false,
      keepScreenOn: true,
    };
  }
}

export function savePreference<K extends keyof AppPreferences>(key: K, value: AppPreferences[K]): void {
  try {
    switch (key) {
      case 'calibrationFactor':
        localStorage.setItem(STORAGE_KEYS.CALIBRATION_FACTOR, String(value));
        break;
      case 'continuousMode':
        localStorage.setItem(STORAGE_KEYS.CONTINUOUS_MODE, String(value));
        break;
      case 'hapticsEnabled':
        localStorage.setItem(STORAGE_KEYS.HAPTICS_ENABLED, String(value));
        break;
      case 'unitPreference':
        localStorage.setItem(STORAGE_KEYS.UNIT_PREFERENCE, String(value));
        break;
      case 'themeMode':
        localStorage.setItem(STORAGE_KEYS.THEME_MODE, String(value));
        break;
      case 'orientation':
        localStorage.setItem(STORAGE_KEYS.ORIENTATION, String(value));
        break;
      case 'indentFromEdge':
        localStorage.setItem(STORAGE_KEYS.INDENT_FROM_EDGE, String(value));
        break;
      case 'keepScreenOn':
        localStorage.setItem(STORAGE_KEYS.KEEP_SCREEN_ON, String(value));
        break;
    }
  } catch (err) {
    console.warn('Storage save failed:', err);
  }
}

// Tactile haptic feedback trigger
export function triggerHaptic(enabled = true): void {
  if (enabled && typeof navigator !== 'undefined' && 'vibrate' in navigator) {
    try {
      navigator.vibrate(12);
    } catch {
      // Haptics unavailable or disallowed
    }
  }
}

// Screen WakeLock helper
let activeWakeLock: any = null;

export async function requestScreenWakeLock(keepOn: boolean): Promise<void> {
  if (typeof navigator === 'undefined' || !('wakeLock' in navigator)) return;
  try {
    if (keepOn) {
      if (!activeWakeLock) {
        activeWakeLock = await (navigator as any).wakeLock.request('screen');
        activeWakeLock.addEventListener('release', () => {
          activeWakeLock = null;
        });
      }
    } else {
      if (activeWakeLock) {
        await activeWakeLock.release();
        activeWakeLock = null;
      }
    }
  } catch {
    // WakeLock ignored or rejected
  }
}
