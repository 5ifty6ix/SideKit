import React, { useState, useEffect } from 'react';
import { Screen, AppPreferences } from './types';
import { loadPreferences, savePreference } from './data/dataStore';
import { ToolsHubScreen } from './components/hub/ToolsHubScreen';
import { RulerScreen } from './components/ruler/RulerScreen';
import { CalibrationScreen } from './components/calibration/CalibrationScreen';
import { FlashlightScreen } from './components/flashlight/FlashlightScreen';
import { Snackbar } from './components/common/Snackbar';

export const App: React.FC = () => {
  const [currentScreen, setCurrentScreen] = useState<Screen>('hub');
  const [preferences, setPreferences] = useState<AppPreferences>(loadPreferences);
  const [snackbarMessage, setSnackbarMessage] = useState<string | null>(null);

  // Apply theme class to document
  useEffect(() => {
    const isDark =
      preferences.themeMode === 'DARK'
        ? true
        : preferences.themeMode === 'LIGHT'
        ? false
        : window.matchMedia('(prefers-color-scheme: dark)').matches;

    if (isDark) {
      document.documentElement.classList.remove('light');
    } else {
      document.documentElement.classList.add('light');
    }
  }, [preferences.themeMode]);

  const handleUpdatePreference = <K extends keyof AppPreferences>(
    key: K,
    value: AppPreferences[K]
  ) => {
    savePreference(key, value);
    setPreferences((prev) => ({ ...prev, [key]: value }));
  };

  const showSnackbar = (message: string) => {
    setSnackbarMessage(message);
  };

  return (
    <div className="w-full h-full min-h-screen bg-[var(--bg-base)] text-[var(--text-primary)]">
      {currentScreen === 'hub' && (
        <ToolsHubScreen
          preferences={preferences}
          onUpdatePreference={handleUpdatePreference}
          onNavigateToRuler={() => setCurrentScreen('ruler')}
          onNavigateToCalibration={() => setCurrentScreen('calibration')}
          onNavigateToFlashlight={() => setCurrentScreen('flashlight')}
          onShowSnackbar={showSnackbar}
        />
      )}

      {currentScreen === 'ruler' && (
        <RulerScreen
          preferences={preferences}
          onUpdatePreference={handleUpdatePreference}
          onNavigateBack={() => setCurrentScreen('hub')}
          onNavigateToCalibration={() => setCurrentScreen('calibration')}
          onShowSnackbar={showSnackbar}
        />
      )}

      {currentScreen === 'calibration' && (
        <CalibrationScreen
          preferences={preferences}
          onUpdatePreference={handleUpdatePreference}
          onNavigateBack={() => setCurrentScreen('hub')}
          onShowSnackbar={showSnackbar}
        />
      )}

      {currentScreen === 'flashlight' && (
        <FlashlightScreen
          onNavigateBack={() => setCurrentScreen('hub')}
          hapticsEnabled={preferences.hapticsEnabled}
        />
      )}

      {/* Global Toast / Snackbar */}
      <Snackbar
        message={snackbarMessage}
        onDismiss={() => setSnackbarMessage(null)}
      />
    </div>
  );
};

export default App;
