export type Screen = 'hub' | 'ruler' | 'calibration' | 'flashlight';

export type RulerMeasureMode = 'POINT_TOUCH' | 'SINGLE_SIDE' | 'DUAL_CALIPER' | 'AREA_BOX';

export type MeasurementUnit = 'BOTH' | 'METRIC' | 'IMPERIAL';

export type OrientationMode = 'PORTRAIT' | 'LANDSCAPE' | 'AUTO';

export type ThemeMode = 'SYSTEM' | 'LIGHT' | 'DARK';

export type FlashlightEffect = 'STEADY' | 'STROBE' | 'SOS' | 'POLICE';

export interface SquareToolItem {
  id: string;
  name: string;
  iconName: 'Straighten' | 'Flashlight' | 'Gauge' | 'ArrowLeftRight' | 'Mic' | 'Compass';
  isReady: boolean;
  statusText: string;
}

export interface LightColorPreset {
  name: string;
  color: string;
  description: string;
}

export interface AppPreferences {
  calibrationFactor: number;
  continuousMode: boolean;
  hapticsEnabled: boolean;
  unitPreference: MeasurementUnit;
  themeMode: ThemeMode;
  orientation: OrientationMode;
  indentFromEdge: boolean;
  keepScreenOn: boolean;
}
