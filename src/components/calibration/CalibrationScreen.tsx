import React, { useState } from 'react';
import {
  ArrowLeft,
  RotateCcw,
  Smartphone,
  CreditCard,
  Ruler,
  Minus,
  Plus,
  Check
} from 'lucide-react';
import { AppPreferences } from '../../types';
import {
  STANDARD_CARD_WIDTH_MM,
  STANDARD_CARD_HEIGHT_MM,
  STANDARD_CARD_CORNER_RADIUS_MM,
  MIN_CALIBRATION_FACTOR,
  MAX_CALIBRATION_FACTOR,
  triggerHaptic
} from '../../data/dataStore';

interface CalibrationScreenProps {
  preferences: AppPreferences;
  onUpdatePreference: <K extends keyof AppPreferences>(key: K, value: AppPreferences[K]) => void;
  onNavigateBack: () => void;
  onShowSnackbar: (message: string) => void;
}

export const CalibrationScreen: React.FC<CalibrationScreenProps> = ({
  preferences,
  onUpdatePreference,
  onNavigateBack,
  onShowSnackbar,
}) => {
  const [currentFactor, setCurrentFactor] = useState<number>(preferences.calibrationFactor);
  const [selectedMethod, setSelectedMethod] = useState<0 | 1>(0); // 0 = Credit Card, 1 = Real Ruler

  // Standard CSS pixels per inch = 96, px per mm = 96 / 25.4 ≈ 3.7795
  const basePixelsPerInch = 96.0;
  const hardwarePixelsPerMm = basePixelsPerInch / 25.4;

  // Percentage deviation from 1.000x
  const percentageDiff = (currentFactor - 1.0) * 100.0;

  // Method 1: ISO/IEC 7810 ID-1 Card Dimensions (Portrait)
  // Height = 85.60 mm, Width = 53.98 mm
  const cardAspectRatio = 53.98 / 85.60;
  const scaledCardHeightPx = STANDARD_CARD_WIDTH_MM * hardwarePixelsPerMm * currentFactor;
  const scaledCardWidthPx = scaledCardHeightPx * cardAspectRatio;
  const scaledCornerRadiusPx = STANDARD_CARD_CORNER_RADIUS_MM * hardwarePixelsPerMm * currentFactor;

  // Method 2: Real Ruler Reference (3.0 Inches / 76.2 mm)
  const rulerReferenceInches = 3.0;
  const rulerReferenceHeightPx = rulerReferenceInches * basePixelsPerInch * currentFactor;

  const handleSliderChange = (newVal: number) => {
    setCurrentFactor(newVal);
    triggerHaptic(preferences.hapticsEnabled);
  };

  const handleStep = (delta: number) => {
    setCurrentFactor((prev) => {
      const next = Math.min(Math.max(parseFloat((prev + delta).toFixed(4)), MIN_CALIBRATION_FACTOR), MAX_CALIBRATION_FACTOR);
      triggerHaptic(preferences.hapticsEnabled);
      return next;
    });
  };

  const handleReset = () => {
    setCurrentFactor(1.0);
    onUpdatePreference('calibrationFactor', 1.0);
    triggerHaptic(preferences.hapticsEnabled);
    onShowSnackbar('Reset to automatic device hardware metrics');
  };

  const handleCommit = () => {
    onUpdatePreference('calibrationFactor', currentFactor);
    triggerHaptic(preferences.hapticsEnabled);
    onShowSnackbar(`Calibration committed: ${currentFactor.toFixed(3)}x`);
  };

  return (
    <div className="min-h-screen w-full bg-[var(--bg-base)] text-[var(--text-primary)] flex flex-col select-none">
      {/* Top App Bar */}
      <header className="h-16 px-4 flex items-center justify-between border-b border-[var(--border-color)]/30 shrink-0">
        <button
          data-testid="calibration_back_button"
          onClick={onNavigateBack}
          className="p-2 rounded-full hover:bg-[var(--bg-surface)] text-[var(--text-primary)]"
          aria-label="Back"
        >
          <ArrowLeft className="w-5 h-5" />
        </button>

        <h1 className="text-lg font-bold tracking-wide">Screen Calibration</h1>

        <button
          data-testid="calibration_reset_button"
          onClick={handleReset}
          title="Reset to Auto"
          className="p-2 rounded-full hover:bg-[var(--bg-surface)] text-[var(--text-secondary)]"
          aria-label="Reset"
        >
          <RotateCcw className="w-5 h-5" />
        </button>
      </header>

      {/* Scrollable Content */}
      <main className="flex-1 max-w-xl mx-auto w-full px-5 py-4 space-y-4 pb-12 overflow-y-auto">
        {/* Auto Hardware Calibrated Card */}
        <div className="bg-[var(--bg-surface)] border border-[var(--border-color)] rounded-2xl p-4 shadow-sm">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="w-9 h-9 rounded-full bg-[var(--accent-pine)] flex items-center justify-center text-[var(--accent-primary)]">
                <Smartphone className="w-5 h-5" />
              </div>
              <span className="font-bold text-sm">Auto Hardware Calibrated</span>
            </div>
            <span
              className={`text-xs px-2.5 py-0.5 rounded-md font-bold uppercase tracking-wider ${
                currentFactor === 1.0
                  ? 'bg-[var(--accent-pine)] text-[var(--accent-pale-mint)]'
                  : 'bg-[var(--bg-elevated)] text-[var(--text-secondary)]'
              }`}
            >
              {currentFactor === 1.0 ? 'Active' : 'Custom'}
            </span>
          </div>
          <p className="text-xs text-[var(--text-secondary)] leading-relaxed mt-2.5">
            Device physical density: 96 dpi ({hardwarePixelsPerMm.toFixed(2)} px/mm baseline). Auto-calibration is active by default. Manual calibration below is optional if your screen glass or browser zoom distorts physical scale.
          </p>
        </div>

        {/* Method Selector Tabs */}
        <div className="bg-[var(--bg-surface)] p-1 rounded-xl border border-[var(--border-color)] grid grid-cols-2 gap-1">
          <button
            onClick={() => {
              setSelectedMethod(0);
              triggerHaptic(preferences.hapticsEnabled);
            }}
            className={`py-2 px-3 rounded-lg text-xs font-semibold flex items-center justify-center gap-2 transition-all ${
              selectedMethod === 0
                ? 'bg-[var(--bg-elevated)] text-[var(--accent-primary)] shadow-sm'
                : 'text-[var(--text-secondary)] hover:text-[var(--text-primary)]'
            }`}
          >
            <CreditCard className="w-4 h-4" />
            <span>Card (Portrait)</span>
          </button>

          <button
            onClick={() => {
              setSelectedMethod(1);
              triggerHaptic(preferences.hapticsEnabled);
            }}
            className={`py-2 px-3 rounded-lg text-xs font-semibold flex items-center justify-center gap-2 transition-all ${
              selectedMethod === 1
                ? 'bg-[var(--bg-elevated)] text-[var(--accent-primary)] shadow-sm'
                : 'text-[var(--text-secondary)] hover:text-[var(--text-primary)]'
            }`}
          >
            <Ruler className="w-4 h-4" />
            <span>Real Ruler (3")</span>
          </button>
        </div>

        {/* Calibration Target Visualizer */}
        {selectedMethod === 0 ? (
          <div className="space-y-2">
            <p className="text-xs text-center text-[var(--text-secondary)] px-4">
              Place your card portrait flat on screen. Move slider: the whole outline scales with locked ratio.
            </p>
            <div className="flex justify-center">
              <span className="text-[11px] font-mono font-semibold text-[var(--accent-primary)] bg-[var(--accent-pine)]/40 px-3 py-1 rounded-lg border border-[var(--accent-primary)]/20">
                Outline: {(STANDARD_CARD_HEIGHT_MM * currentFactor).toFixed(1)} × {(STANDARD_CARD_WIDTH_MM * currentFactor).toFixed(1)} mm (Ratio 1:1.586)
              </span>
            </div>

            {/* Scaled Card Area */}
            <div className="min-h-[400px] w-full rounded-2xl bg-[var(--bg-surface)]/40 border border-[var(--border-color)]/50 flex items-center justify-center p-4 overflow-hidden">
              <div
                data-testid="calibration_card_guide_portrait"
                style={{
                  width: `${scaledCardWidthPx}px`,
                  height: `${scaledCardHeightPx}px`,
                  borderRadius: `${scaledCornerRadiusPx}px`,
                }}
                className="relative bg-[var(--accent-primary)]/10 border-2 border-[var(--accent-primary)] shadow-2xl flex flex-col items-center justify-center transition-all duration-75"
              >
                {/* Chip outline */}
                <div
                  style={{
                    width: `${Math.max(22, 12 * hardwarePixelsPerMm * currentFactor)}px`,
                    height: `${Math.max(18, 10 * hardwarePixelsPerMm * currentFactor)}px`,
                  }}
                  className="absolute top-4 left-3 rounded border border-[#c59292]/80 bg-[#c59292]/10"
                />

                {/* Contactless waves */}
                <span className="absolute top-4 right-3 text-xs font-bold text-[var(--accent-primary)]/70">
                  )))
                </span>

                {/* Card labels */}
                <div className="text-center font-mono space-y-1">
                  <div className="text-xs font-bold text-[var(--accent-primary)]">
                    ISO/IEC 7810 ID-1
                  </div>
                  <div className="text-[10px] text-[var(--text-secondary)]">
                    53.98 × 85.60 mm
                  </div>
                  <div className="text-[9px] tracking-widest text-[var(--accent-primary)] font-bold">
                    LOCKED RATIO
                  </div>
                </div>
              </div>
            </div>
          </div>
        ) : (
          <div className="space-y-2">
            <p className="text-xs text-center text-[var(--text-secondary)] px-4">
              Place real ruler against screen. Move slider: the on-screen ruler dynamically grows big or small.
            </p>
            <div className="flex justify-center">
              <span className="text-[11px] font-mono font-semibold text-[var(--accent-primary)] bg-[var(--accent-pine)]/40 px-3 py-1 rounded-lg border border-[var(--accent-primary)]/20">
                Scale Length: {(3.0 * currentFactor).toFixed(2)} in / {(76.2 * currentFactor).toFixed(1)} mm
              </span>
            </div>

            {/* Dynamic Ruler Gauge */}
            <div className="min-h-[420px] w-full rounded-2xl bg-[var(--bg-surface)]/40 border border-[var(--border-color)]/50 flex items-center justify-center p-4">
              <div
                data-testid="calibration_real_ruler_gauge"
                style={{
                  height: `${rulerReferenceHeightPx}px`,
                  width: '230px',
                }}
                className="relative rounded-lg border-2 border-[var(--accent-primary)]/60 bg-[var(--accent-primary)]/5 overflow-hidden transition-all duration-75 flex flex-col justify-between"
              >
                {/* Top zero crossbar */}
                <div className="w-full border-t-4 border-[var(--accent-primary)] relative">
                  <span className="absolute left-1/2 -translate-x-1/2 top-1 text-[9px] font-bold text-[var(--accent-primary)] whitespace-nowrap">
                    ▲ TOP: 0.0 IN / 0.0 MM ▲
                  </span>
                </div>

                {/* Left metric graduations (0 to 76 mm) */}
                <div className="absolute left-0 top-0 bottom-0 w-16 pointer-events-none flex flex-col justify-between py-1">
                  {[0, 10, 20, 30, 40, 50, 60, 70, 76].map((mm) => (
                    <div key={mm} className="flex items-center gap-1.5 pl-0.5">
                      <div className="h-[2px] w-5 bg-[var(--accent-primary)]" />
                      <span className="text-[9px] font-mono text-[var(--text-primary)] font-semibold">
                        {mm / 10} cm
                      </span>
                    </div>
                  ))}
                </div>

                {/* Right imperial graduations (0 to 3 inches) */}
                <div className="absolute right-0 top-0 bottom-0 w-16 pointer-events-none flex flex-col justify-between py-1 items-end">
                  {[0, 0.5, 1.0, 1.5, 2.0, 2.5, 3.0].map((inch) => (
                    <div key={inch} className="flex items-center gap-1.5 pr-0.5">
                      <span className="text-[9px] font-mono text-[#c59292] font-semibold">
                        {inch}"
                      </span>
                      <div className="h-[2px] w-5 bg-[#c59292]" />
                    </div>
                  ))}
                </div>

                {/* Center alignment guide */}
                <div className="absolute left-1/2 top-0 bottom-0 w-[1px] bg-[var(--accent-primary)]/20 -translate-x-1/2" />

                {/* Bottom 3-inch crossbar */}
                <div className="w-full border-b-4 border-[var(--accent-primary)] relative">
                  <span className="absolute left-1/2 -translate-x-1/2 bottom-1 text-[9px] font-bold text-[var(--accent-primary)] whitespace-nowrap">
                    ▼ 3.0 INCH (76.2 MM) ▼
                  </span>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Live Factor & Deviation Readout Pill */}
        <div className="bg-[var(--bg-surface)] border border-[var(--border-color)] rounded-2xl px-5 py-3 flex items-center justify-between shadow-sm">
          <div>
            <div className="text-[10px] text-[var(--text-secondary)] uppercase tracking-wider font-semibold">
              Calibration Factor
            </div>
            <div
              className={`text-2xl font-mono font-bold ${
                currentFactor === 1.0 ? 'text-[var(--text-primary)]' : 'text-[var(--accent-primary)]'
              }`}
            >
              {currentFactor.toFixed(3)}x
            </div>
          </div>

          <div className="text-right">
            <div className="text-[10px] text-[var(--text-secondary)] uppercase tracking-wider font-semibold">
              Deviation
            </div>
            <div
              className={`text-lg font-mono font-bold ${
                Math.abs(percentageDiff) < 0.1 ? 'text-[var(--accent-primary)]' : 'text-[#c59292]'
              }`}
            >
              {percentageDiff >= 0 ? `+${percentageDiff.toFixed(1)}%` : `${percentageDiff.toFixed(1)}%`}
            </div>
          </div>
        </div>

        {/* Precision Controls Card (Slider + Micro-steppers) */}
        <div className="bg-[var(--bg-surface)] border border-[var(--border-color)] rounded-2xl p-5 space-y-4 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-sm font-semibold">Size Adjustment Slider</span>
            <span className="text-xs text-[var(--accent-primary)] font-semibold">
              {currentFactor > 1.0 ? 'Larger (+)' : currentFactor < 1.0 ? 'Smaller (-)' : '100% (Auto)'}
            </span>
          </div>

          <input
            data-testid="calibration_slider"
            type="range"
            min={MIN_CALIBRATION_FACTOR}
            max={MAX_CALIBRATION_FACTOR}
            step="0.001"
            value={currentFactor}
            onChange={(e) => handleSliderChange(parseFloat(e.target.value))}
            className="w-full accent-[var(--accent-primary)] cursor-pointer"
          />

          {/* Stepper Buttons */}
          <div className="grid grid-cols-2 gap-3 pt-1">
            <button
              data-testid="stepper_minus_button"
              onClick={() => handleStep(-0.002)}
              className="py-2.5 px-3 rounded-xl bg-[var(--bg-elevated)] hover:bg-[var(--bg-surface)] active:scale-95 border border-[var(--border-color)] flex items-center justify-center gap-2 text-xs font-semibold transition-all"
            >
              <Minus className="w-4 h-4" />
              <span>Smaller (-0.2%)</span>
            </button>

            <button
              data-testid="stepper_plus_button"
              onClick={() => handleStep(0.002)}
              className="py-2.5 px-3 rounded-xl bg-[var(--bg-elevated)] hover:bg-[var(--bg-surface)] active:scale-95 border border-[var(--border-color)] flex items-center justify-center gap-2 text-xs font-semibold transition-all"
            >
              <Plus className="w-4 h-4" />
              <span>Bigger (+0.2%)</span>
            </button>
          </div>
        </div>

        {/* Action Buttons */}
        <button
          data-testid="calibration_save_button"
          onClick={handleCommit}
          className="w-full py-3.5 rounded-xl bg-[var(--accent-primary)] text-black font-bold text-sm flex items-center justify-center gap-2 shadow-lg hover:opacity-90 active:scale-98 transition-all"
        >
          <Check className="w-5 h-5" />
          <span>Commit Calibration to Device</span>
        </button>

        {currentFactor !== 1.0 && (
          <button
            onClick={handleReset}
            className="w-full py-3 rounded-xl border border-[var(--border-color)] text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-elevated)] text-xs font-semibold flex items-center justify-center gap-2 transition-all"
          >
            <RotateCcw className="w-4 h-4" />
            <span>Revert to Device Auto-Calibration</span>
          </button>
        )}
      </main>
    </div>
  );
};
