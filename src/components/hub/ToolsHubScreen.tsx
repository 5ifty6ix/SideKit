import React, { useState } from 'react';
import {
  Menu,
  Sliders,
  Palette,
  Ruler,
  Vibrate,
  Info,
  Flashlight,
  Gauge,
  ArrowLeftRight,
  Mic,
  Compass,
  CheckCircle2,
  Circle,
  X
} from 'lucide-react';
import { AppPreferences, SquareToolItem, ThemeMode, MeasurementUnit } from '../../types';
import { triggerHaptic } from '../../data/dataStore';

interface ToolsHubScreenProps {
  preferences: AppPreferences;
  onUpdatePreference: <K extends keyof AppPreferences>(key: K, value: AppPreferences[K]) => void;
  onNavigateToRuler: () => void;
  onNavigateToCalibration: () => void;
  onNavigateToFlashlight: () => void;
  onShowSnackbar: (message: string) => void;
}

export const ToolsHubScreen: React.FC<ToolsHubScreenProps> = ({
  preferences,
  onUpdatePreference,
  onNavigateToRuler,
  onNavigateToCalibration,
  onNavigateToFlashlight,
  onShowSnackbar,
}) => {
  const [menuExpanded, setMenuExpanded] = useState(false);
  const [showAboutDialog, setShowAboutDialog] = useState(false);
  const [showThemeDialog, setShowThemeDialog] = useState(false);

  const toolsList: SquareToolItem[] = [
    {
      id: 'ruler',
      name: 'Ruler',
      iconName: 'Straighten',
      isReady: true,
      statusText: 'Ready',
    },
    {
      id: 'flashlight',
      name: 'Screen Light',
      iconName: 'Flashlight',
      isReady: true,
      statusText: 'Ready',
    },
    {
      id: 'level',
      name: 'Level',
      iconName: 'Gauge',
      isReady: false,
      statusText: 'Soon',
    },
    {
      id: 'converter',
      name: 'Converter',
      iconName: 'ArrowLeftRight',
      isReady: false,
      statusText: 'Soon',
    },
    {
      id: 'sound',
      name: 'Sound Meter',
      iconName: 'Mic',
      isReady: false,
      statusText: 'Soon',
    },
    {
      id: 'compass',
      name: 'Compass',
      iconName: 'Compass',
      isReady: false,
      statusText: 'Soon',
    },
  ];

  const handleToolClick = (tool: SquareToolItem) => {
    triggerHaptic(preferences.hapticsEnabled);
    if (tool.id === 'ruler') {
      onNavigateToRuler();
    } else if (tool.id === 'flashlight') {
      onNavigateToFlashlight();
    } else {
      onShowSnackbar(`${tool.name} is coming in the next update`);
    }
  };

  const cycleUnits = () => {
    triggerHaptic(preferences.hapticsEnabled);
    const next: MeasurementUnit =
      preferences.unitPreference === 'BOTH'
        ? 'METRIC'
        : preferences.unitPreference === 'METRIC'
        ? 'IMPERIAL'
        : 'BOTH';
    onUpdatePreference('unitPreference', next);
  };

  const getUnitDescription = () => {
    switch (preferences.unitPreference) {
      case 'METRIC':
        return 'Metric (mm / cm)';
      case 'IMPERIAL':
        return 'Imperial (inches)';
      default:
        return 'Dual (Metric & Imperial)';
    }
  };

  const getThemeDescription = () => {
    switch (preferences.themeMode) {
      case 'LIGHT':
        return 'Light (Off-White)';
      case 'DARK':
        return 'Dark (Warm Charcoal)';
      default:
        return 'System Default';
    }
  };

  return (
    <div className="relative min-h-screen w-full flex flex-col bg-[var(--bg-base)] text-[var(--text-primary)] transition-colors select-none">
      {/* Top App Bar */}
      <header className="h-16 px-5 flex items-center justify-between border-b border-[var(--border-color)]/30 shrink-0">
        <h1 className="text-2xl font-bold tracking-tight text-[var(--text-primary)]">
          Sidekit
        </h1>

        <div className="relative">
          <button
            data-testid="hub_menu_button"
            onClick={() => {
              triggerHaptic(preferences.hapticsEnabled);
              setMenuExpanded(!menuExpanded);
            }}
            className="p-2.5 rounded-full hover:bg-[var(--bg-surface)] active:scale-95 transition-transform text-[var(--text-primary)]"
            aria-label="Menu"
          >
            <Menu className="w-6 h-6" />
          </button>

          {/* 3-Line Dropdown Menu */}
          {menuExpanded && (
            <>
              <div
                className="fixed inset-0 z-40 bg-black/30 backdrop-blur-xs"
                onClick={() => setMenuExpanded(false)}
              />
              <div className="absolute right-0 top-12 z-50 w-72 bg-[var(--bg-surface)] border border-[var(--border-color)] rounded-2xl shadow-2xl py-2 overflow-hidden animate-in fade-in zoom-in-95 duration-150">
                {/* 1. Screen Calibration */}
                <button
                  data-testid="menu_calibration_item"
                  onClick={() => {
                    setMenuExpanded(false);
                    triggerHaptic(preferences.hapticsEnabled);
                    onNavigateToCalibration();
                  }}
                  className="w-full px-4 py-3 text-left hover:bg-[var(--bg-elevated)] flex items-start gap-3 transition-colors"
                >
                  <Sliders className="w-5 h-5 text-[var(--accent-primary)] mt-0.5 shrink-0" />
                  <div className="flex flex-col">
                    <span className="text-sm font-medium">Screen Calibration</span>
                    <span className="text-xs text-[var(--accent-primary)] font-semibold mt-0.5">
                      {preferences.calibrationFactor === 1.0
                        ? 'Factory (1.000x)'
                        : `Calibrated (${preferences.calibrationFactor.toFixed(3)}x)`}
                    </span>
                  </div>
                </button>

                <div className="h-[1px] bg-[var(--border-color)]/40 my-1 mx-3" />

                {/* 2. Appearance Theme */}
                <button
                  data-testid="menu_theme_item"
                  onClick={() => {
                    setMenuExpanded(false);
                    setShowThemeDialog(true);
                    triggerHaptic(preferences.hapticsEnabled);
                  }}
                  className="w-full px-4 py-3 text-left hover:bg-[var(--bg-elevated)] flex items-start gap-3 transition-colors"
                >
                  <Palette className="w-5 h-5 text-[var(--text-secondary)] mt-0.5 shrink-0" />
                  <div className="flex flex-col">
                    <span className="text-sm font-medium">Appearance Theme</span>
                    <span className="text-xs text-[var(--accent-primary)] font-medium mt-0.5">
                      {getThemeDescription()}
                    </span>
                  </div>
                </button>

                <div className="h-[1px] bg-[var(--border-color)]/40 my-1 mx-3" />

                {/* 3. Unit System Preference */}
                <button
                  data-testid="menu_unit_item"
                  onClick={cycleUnits}
                  className="w-full px-4 py-3 text-left hover:bg-[var(--bg-elevated)] flex items-start gap-3 transition-colors"
                >
                  <Ruler className="w-5 h-5 text-[var(--text-secondary)] mt-0.5 shrink-0" />
                  <div className="flex flex-col">
                    <span className="text-sm font-medium">Measurement Units</span>
                    <span className="text-xs text-[var(--accent-primary)] font-medium mt-0.5">
                      {getUnitDescription()}
                    </span>
                  </div>
                </button>

                <div className="h-[1px] bg-[var(--border-color)]/40 my-1 mx-3" />

                {/* 4. Haptic Feedback Toggle */}
                <div className="px-4 py-3 flex items-center justify-between hover:bg-[var(--bg-elevated)] transition-colors">
                  <div className="flex items-center gap-3">
                    <Vibrate className="w-5 h-5 text-[var(--text-secondary)] shrink-0" />
                    <span className="text-sm font-medium">Haptic Ticks</span>
                  </div>
                  <button
                    onClick={() => {
                      const next = !preferences.hapticsEnabled;
                      onUpdatePreference('hapticsEnabled', next);
                      triggerHaptic(next);
                    }}
                    className={`w-11 h-6 flex items-center rounded-full p-1 transition-colors ${
                      preferences.hapticsEnabled ? 'bg-[var(--accent-primary)]' : 'bg-[var(--border-color)]'
                    }`}
                  >
                    <div
                      className={`bg-white w-4 h-4 rounded-full shadow-md transform transition-transform ${
                        preferences.hapticsEnabled ? 'translate-x-5' : 'translate-x-0'
                      }`}
                    />
                  </button>
                </div>

                <div className="h-[1px] bg-[var(--border-color)]/40 my-1 mx-3" />

                {/* 5. About Sidekit */}
                <button
                  data-testid="menu_about_item"
                  onClick={() => {
                    setMenuExpanded(false);
                    setShowAboutDialog(true);
                    triggerHaptic(preferences.hapticsEnabled);
                  }}
                  className="w-full px-4 py-3 text-left hover:bg-[var(--bg-elevated)] flex items-center gap-3 transition-colors"
                >
                  <Info className="w-5 h-5 text-[var(--text-secondary)] shrink-0" />
                  <span className="text-sm font-medium">About Sidekit</span>
                </button>
              </div>
            </>
          )}
        </div>
      </header>

      {/* Main Content Area */}
      <main className="flex-1 max-w-2xl mx-auto w-full px-5 py-4 flex flex-col">
        <div className="text-[var(--accent-primary)] text-xs font-bold tracking-widest uppercase mb-4 px-1">
          Instruments
        </div>

        {/* 2-Column Square Grid */}
        <div className="grid grid-cols-2 gap-4 pb-8">
          {toolsList.map((tool) => (
            <div
              key={tool.id}
              data-testid={`tool_card_${tool.id}`}
              onClick={() => handleToolClick(tool)}
              className={`relative aspect-square rounded-2xl p-4 flex flex-col items-center justify-center transition-all cursor-pointer border ${
                tool.isReady
                  ? 'bg-[var(--bg-surface)] border-[var(--accent-primary)]/35 shadow-md hover:border-[var(--accent-primary)] hover:scale-[1.02] active:scale-98'
                  : 'bg-[var(--bg-surface)]/60 border-[var(--border-color)]/40 opacity-75 hover:opacity-90'
              }`}
            >
              {/* Badge top-right */}
              <div className="absolute top-3 right-3">
                <span
                  className={`text-[9px] font-bold px-2 py-0.5 rounded-md uppercase tracking-wider ${
                    tool.isReady
                      ? 'bg-[var(--accent-pine)] text-[var(--accent-pale-mint)] border border-[var(--accent-primary)]/20'
                      : 'bg-[var(--bg-elevated)] text-[var(--text-secondary)]'
                  }`}
                >
                  {tool.statusText}
                </span>
              </div>

              {/* Icon Circle */}
              <div
                className={`w-14 h-14 rounded-full flex items-center justify-center mb-3 transition-transform ${
                  tool.isReady
                    ? 'bg-[var(--accent-pine)] text-[var(--accent-primary)] ring-2 ring-[var(--accent-primary)]/20'
                    : 'bg-[var(--bg-elevated)] text-[var(--text-secondary)]'
                }`}
              >
                {tool.iconName === 'Straighten' && <Ruler className="w-7 h-7" />}
                {tool.iconName === 'Flashlight' && <Flashlight className="w-7 h-7" />}
                {tool.iconName === 'Gauge' && <Gauge className="w-7 h-7" />}
                {tool.iconName === 'ArrowLeftRight' && <ArrowLeftRight className="w-7 h-7" />}
                {tool.iconName === 'Mic' && <Mic className="w-7 h-7" />}
                {tool.iconName === 'Compass' && <Compass className="w-7 h-7" />}
              </div>

              {/* Title */}
              <span
                className={`text-sm font-semibold tracking-wide text-center truncate max-w-[90%] ${
                  tool.isReady ? 'text-[var(--text-primary)]' : 'text-[var(--text-secondary)]'
                }`}
              >
                {tool.name}
              </span>
            </div>
          ))}
        </div>
      </main>

      {/* About Sidekit Dialog */}
      {showAboutDialog && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs">
          <div className="bg-[var(--bg-surface)] border border-[var(--border-color)] rounded-2xl p-6 max-w-sm w-full shadow-2xl space-y-4 animate-in fade-in zoom-in-95 duration-150">
            <div className="flex items-center justify-between">
              <h3 className="text-lg font-bold text-[var(--text-primary)]">Sidekit</h3>
              <button
                onClick={() => setShowAboutDialog(false)}
                className="p-1 rounded-lg text-[var(--text-secondary)] hover:text-[var(--text-primary)]"
              >
                <X className="w-5 h-5" />
              </button>
            </div>
            <div>
              <p className="text-sm font-semibold text-[var(--accent-primary)] mb-2">
                100% Offline Precision Utility Toolkit
              </p>
              <p className="text-xs leading-relaxed text-[var(--text-secondary)]">
                Zero internet permissions. Zero analytics. Zero ads.
                <br /><br />
                Designed for field engineers, makers, and craftsmen who value physical accuracy and complete digital privacy.
              </p>
            </div>
            <div className="flex justify-end pt-2">
              <button
                onClick={() => setShowAboutDialog(false)}
                className="px-4 py-2 bg-[var(--accent-primary)] text-black font-semibold rounded-xl text-sm hover:opacity-90 active:scale-95 transition-all"
              >
                OK
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Appearance Theme Dialog */}
      {showThemeDialog && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs">
          <div className="bg-[var(--bg-surface)] border border-[var(--border-color)] rounded-2xl p-6 max-w-sm w-full shadow-2xl space-y-4 animate-in fade-in zoom-in-95 duration-150">
            <div className="flex items-center justify-between">
              <h3 className="text-lg font-bold text-[var(--text-primary)]">Appearance Theme</h3>
              <button
                onClick={() => setShowThemeDialog(false)}
                className="p-1 rounded-lg text-[var(--text-secondary)] hover:text-[var(--text-primary)]"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="space-y-2">
              {[
                {
                  mode: 'SYSTEM' as ThemeMode,
                  title: 'System Default',
                  desc: 'Follows operating system appearance',
                },
                {
                  mode: 'LIGHT' as ThemeMode,
                  title: 'Light (Off-White)',
                  desc: 'Crisp #f4f4f1 & emerald green tones',
                },
                {
                  mode: 'DARK' as ThemeMode,
                  title: 'Dark (Warm Charcoal)',
                  desc: 'Matte #1a1815 & jade mint tones',
                },
              ].map(({ mode, title, desc }) => {
                const isSelected = preferences.themeMode === mode;
                return (
                  <div
                    key={mode}
                    onClick={() => {
                      triggerHaptic(preferences.hapticsEnabled);
                      onUpdatePreference('themeMode', mode);
                      setShowThemeDialog(false);
                    }}
                    className={`flex items-start gap-3 p-3 rounded-xl cursor-pointer transition-colors border ${
                      isSelected
                        ? 'bg-[var(--bg-elevated)] border-[var(--accent-primary)]/40'
                        : 'hover:bg-[var(--bg-elevated)]/50 border-transparent'
                    }`}
                  >
                    {isSelected ? (
                      <CheckCircle2 className="w-5 h-5 text-[var(--accent-primary)] shrink-0 mt-0.5" />
                    ) : (
                      <Circle className="w-5 h-5 text-[var(--text-secondary)] shrink-0 mt-0.5" />
                    )}
                    <div>
                      <div
                        className={`text-sm font-semibold ${
                          isSelected ? 'text-[var(--accent-primary)]' : 'text-[var(--text-primary)]'
                        }`}
                      >
                        {title}
                      </div>
                      <div className="text-xs text-[var(--text-secondary)] mt-0.5">
                        {desc}
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>

            <div className="flex justify-end pt-2">
              <button
                onClick={() => setShowThemeDialog(false)}
                className="px-4 py-2 border border-[var(--border-color)] text-[var(--text-primary)] font-medium rounded-xl text-sm hover:bg-[var(--bg-elevated)] transition-colors"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
