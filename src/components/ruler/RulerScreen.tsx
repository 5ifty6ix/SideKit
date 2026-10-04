import React, { useState, useEffect, useRef } from 'react';
import {
  ArrowLeft,
  Crosshair,
  AlignVerticalJustifyStart,
  Columns2,
  Square,
  RotateCw,
  MoreVertical,
  Copy,
  GripHorizontal,
  GripVertical,
  Sliders,
  X
} from 'lucide-react';
import { AppPreferences, RulerMeasureMode } from '../../types';
import { RulerCanvas } from './RulerCanvas';
import { triggerHaptic, requestScreenWakeLock } from '../../data/dataStore';

interface RulerScreenProps {
  preferences: AppPreferences;
  onUpdatePreference: <K extends keyof AppPreferences>(key: K, value: AppPreferences[K]) => void;
  onNavigateBack: () => void;
  onNavigateToCalibration: () => void;
  onShowSnackbar: (message: string) => void;
}

export const RulerScreen: React.FC<RulerScreenProps> = ({
  preferences,
  onUpdatePreference,
  onNavigateBack,
  onNavigateToCalibration,
  onShowSnackbar,
}) => {
  const [isLandscape, setIsLandscape] = useState(preferences.orientation === 'LANDSCAPE');
  const [indentFromEdge, setIndentFromEdge] = useState(preferences.indentFromEdge);
  const [keepScreenOn, setKeepScreenOn] = useState(preferences.keepScreenOn);
  const [activeUnit, setActiveUnit] = useState<'cm' | 'inch'>(
    preferences.unitPreference === 'IMPERIAL' ? 'inch' : 'cm'
  );
  const [measureMode, setMeasureMode] = useState<RulerMeasureMode>('DUAL_CALIPER');
  const [controlsVisible, setControlsVisible] = useState(true);
  const [showSettingsDialog, setShowSettingsDialog] = useState(false);

  const containerRef = useRef<HTMLDivElement | null>(null);
  const [containerDimensions, setContainerDimensions] = useState({ width: 800, height: 500 });

  // Caliper positions
  const [caliper1Pos, setCaliper1Pos] = useState(160);
  const [caliper2Pos, setCaliper2Pos] = useState(520);

  // 2D Box Dimensions
  const [boxWidthPx, setBoxWidthPx] = useState(320);
  const [boxHeightPx, setBoxHeightPx] = useState(240);

  // Track previous mm crossings for haptic ticks
  const lastMmTickRef = useRef(0);

  // Keep screen on wake lock
  useEffect(() => {
    requestScreenWakeLock(keepScreenOn);
    return () => {
      requestScreenWakeLock(false);
    };
  }, [keepScreenOn]);

  // Sync orientation with saved preference
  useEffect(() => {
    setIsLandscape(preferences.orientation === 'LANDSCAPE');
  }, [preferences.orientation]);

  // Sync indent with saved preference
  useEffect(() => {
    setIndentFromEdge(preferences.indentFromEdge);
  }, [preferences.indentFromEdge]);

  // Auto-fade controls after 3.2 seconds
  useEffect(() => {
    if (!controlsVisible) return;
    const timer = setTimeout(() => {
      setControlsVisible(false);
    }, 3200);
    return () => clearTimeout(timer);
  }, [controlsVisible]);

  // Measure container dimensions
  useEffect(() => {
    const updateSize = () => {
      if (containerRef.current) {
        const { clientWidth, clientHeight } = containerRef.current;
        setContainerDimensions({ width: clientWidth, height: clientHeight });
      }
    };
    updateSize();
    window.addEventListener('resize', updateSize);
    return () => window.removeEventListener('resize', updateSize);
  }, []);

  // Initialize caliper positions when dimensions or orientation change
  useEffect(() => {
    const { width, height } = containerDimensions;
    if (isLandscape) {
      setCaliper1Pos(width * 0.22);
      setCaliper2Pos(width * 0.72);
      setBoxWidthPx(Math.min(width * 0.45, 360));
      setBoxHeightPx(Math.min(height * 0.5, 260));
    } else {
      setCaliper1Pos(height * 0.25);
      setCaliper2Pos(height * 0.65);
      setBoxWidthPx(Math.min(width * 0.65, 320));
      setBoxHeightPx(Math.min(height * 0.35, 240));
    }
  }, [containerDimensions.width, containerDimensions.height, isLandscape]);

  // Standard CSS pixels per inch = 96, mm = 96 / 25.4 ≈ 3.7795
  // Hardware calibration factor scales this baseline
  const basePixelsPerInch = 96.0;
  const basePixelsPerMm = basePixelsPerInch / 25.4;

  const pixelsPerMm = basePixelsPerMm * preferences.calibrationFactor;
  const pixelsPerInch = basePixelsPerInch * preferences.calibrationFactor;

  // Indent offset in pixels (4mm case bumper compensation)
  const indentPx = indentFromEdge ? 4.0 * pixelsPerMm : 0;

  // Active measurement zone span
  const effectiveSpanPx =
    measureMode === 'SINGLE_SIDE' || measureMode === 'POINT_TOUCH'
      ? Math.abs(caliper2Pos - indentPx)
      : measureMode === 'DUAL_CALIPER'
      ? Math.abs(caliper2Pos - caliper1Pos)
      : boxWidthPx;

  const distanceMm = pixelsPerMm > 0 ? effectiveSpanPx / pixelsPerMm : 0;
  const distanceCm = distanceMm / 10.0;
  const distanceInches = pixelsPerInch > 0 ? effectiveSpanPx / pixelsPerInch : 0;

  // 2D Area calculations
  const boxHeightMm = pixelsPerMm > 0 ? boxHeightPx / pixelsPerMm : 0;
  const boxHeightCm = boxHeightMm / 10.0;
  const boxHeightInches = pixelsPerInch > 0 ? boxHeightPx / pixelsPerInch : 0;
  const areaCm2 = distanceCm * boxHeightCm;
  const areaIn2 = distanceInches * boxHeightInches;

  // Format fractions for inches (1/16, 1/8, 1/4, 1/2)
  const formatInchFraction = (inches: number): string => {
    const whole = Math.floor(inches);
    const remainder = inches - whole;
    const sixteenths = Math.round(remainder * 16);
    if (sixteenths === 0) return whole > 0 ? `${whole}"` : '0"';
    if (sixteenths === 16) return `${whole + 1}"`;
    if (sixteenths % 8 === 0) return whole > 0 ? `${whole} 1/2"` : '1/2"';
    if (sixteenths % 4 === 0) {
      const quarters = sixteenths / 4;
      return whole > 0 ? `${whole} ${quarters}/4"` : `${quarters}/4"`;
    }
    if (sixteenths % 2 === 0) {
      const eighths = sixteenths / 2;
      return whole > 0 ? `${whole} ${eighths}/8"` : `${eighths}/8"`;
    }
    return whole > 0 ? `${whole} ${sixteenths}/16"` : `${sixteenths}/16"`;
  };

  const handleDragCaliper = (
    caliperNumber: 1 | 2,
    delta: number,
    limit: number
  ) => {
    if (caliperNumber === 1) {
      setCaliper1Pos((prev) => {
        const next = Math.max(indentPx, Math.min(limit - 20, prev + delta));
        const mm = Math.round(next / pixelsPerMm);
        if (mm !== lastMmTickRef.current) {
          lastMmTickRef.current = mm;
          triggerHaptic(preferences.hapticsEnabled);
        }
        return next;
      });
    } else {
      setCaliper2Pos((prev) => {
        const next = Math.max(indentPx, Math.min(limit - 20, prev + delta));
        const mm = Math.round(next / pixelsPerMm);
        if (mm !== lastMmTickRef.current) {
          lastMmTickRef.current = mm;
          triggerHaptic(preferences.hapticsEnabled);
        }
        return next;
      });
    }
  };

  const handleCopyMeasurement = () => {
    triggerHaptic(preferences.hapticsEnabled);
    let clipText = '';
    if (measureMode === 'AREA_BOX') {
      clipText =
        activeUnit === 'inch'
          ? `${distanceInches.toFixed(2)} × ${boxHeightInches.toFixed(2)} in (Area: ${areaIn2.toFixed(2)} sq in)`
          : `${distanceCm.toFixed(2)} × ${boxHeightCm.toFixed(2)} cm (Area: ${areaCm2.toFixed(2)} cm²)`;
    } else {
      clipText =
        activeUnit === 'inch'
          ? `${distanceInches.toFixed(3)} in (${formatInchFraction(distanceInches)})`
          : `${distanceCm.toFixed(2)} cm (${distanceMm.toFixed(1)} mm)`;
    }
    navigator.clipboard?.writeText?.(clipText);
    onShowSnackbar(`Copied: ${clipText}`);
  };

  // Pointer drag helper
  const startDrag = (
    onMove: (dx: number, dy: number) => void
  ) => (e: React.PointerEvent) => {
    e.preventDefault();
    e.stopPropagation();
    const target = e.currentTarget;
    target.setPointerCapture(e.pointerId);

    let lastX = e.clientX;
    let lastY = e.clientY;

    const handlePointerMove = (moveEvent: PointerEvent) => {
      const dx = moveEvent.clientX - lastX;
      const dy = moveEvent.clientY - lastY;
      lastX = moveEvent.clientX;
      lastY = moveEvent.clientY;
      onMove(dx, dy);
    };

    const handlePointerUp = () => {
      target.removeEventListener('pointermove', handlePointerMove as any);
      target.removeEventListener('pointerup', handlePointerUp);
      target.removeEventListener('pointercancel', handlePointerUp);
    };

    target.addEventListener('pointermove', handlePointerMove as any);
    target.addEventListener('pointerup', handlePointerUp);
    target.addEventListener('pointercancel', handlePointerUp);
  };

  // Tap on background to toggle controls or point-touch measure
  const handleBackgroundTap = (e: React.MouseEvent<HTMLDivElement>) => {
    // Only toggle if clicked directly on background
    if (e.target === containerRef.current || (e.target as HTMLElement).tagName === 'CANVAS') {
      setControlsVisible((prev) => !prev);
      if (measureMode === 'POINT_TOUCH' && containerRef.current) {
        const rect = containerRef.current.getBoundingClientRect();
        const touchPos = isLandscape ? e.clientX - rect.left : e.clientY - rect.top;
        setCaliper2Pos(touchPos);
        triggerHaptic(preferences.hapticsEnabled);
      }
    }
  };

  return (
    <div
      ref={containerRef}
      onClick={handleBackgroundTap}
      className="relative w-full h-screen overflow-hidden bg-[#1a1815] text-[#f4f4f1] select-none touch-none"
    >
      {/* Canvas Ruler */}
      <RulerCanvas
        pixelsPerMm={pixelsPerMm}
        pixelsPerInch={pixelsPerInch}
        scrollOffsetPx={0}
        caliper1Pos={caliper1Pos}
        caliper2Pos={caliper2Pos}
        isLandscape={isLandscape}
        isSingleMode={measureMode === 'SINGLE_SIDE' || measureMode === 'POINT_TOUCH'}
        is2DMode={measureMode === 'AREA_BOX'}
        boxWidthPx={boxWidthPx}
        boxHeightPx={boxHeightPx}
        indentFromEdgePx={indentPx}
        measurementUnit={activeUnit === 'inch' ? 'IMPERIAL' : 'METRIC'}
      />

      {/* =================================================================== */}
      {/* INTERACTIVE CALIPERS / HANDLES */}
      {/* =================================================================== */}
      {measureMode === 'DUAL_CALIPER' && (
        <>
          {/* Caliper 1 */}
          <div
            style={{
              transform: isLandscape
                ? `translateX(${caliper1Pos - 20}px)`
                : `translateY(${caliper1Pos - 20}px)`,
              width: isLandscape ? '40px' : '100%',
              height: isLandscape ? '100%' : '40px',
            }}
            className="absolute top-0 left-0 flex items-center justify-center cursor-grab active:cursor-grabbing z-20"
            onPointerDown={startDrag((dx, dy) => {
              handleDragCaliper(1, isLandscape ? dx : dy, isLandscape ? containerDimensions.width : containerDimensions.height);
            })}
          >
            {/* Laser guideline */}
            <div
              className={`absolute bg-[#3fb68d] shadow-sm pointer-events-none ${
                isLandscape ? 'w-[2.5px] h-full left-1/2 -translate-x-1/2' : 'h-[2.5px] w-full top-1/2 -translate-y-1/2'
              }`}
            />
            {/* Tactile drag handles */}
            {isLandscape ? (
              <>
                <div className="absolute top-12 left-1/2 -translate-x-1/2 bg-[#3fb68d] text-black p-1.5 rounded-xl shadow-lg">
                  <GripVertical className="w-4 h-4" />
                </div>
                <div className="absolute bottom-12 left-1/2 -translate-x-1/2 bg-[#3fb68d] text-black p-1.5 rounded-xl shadow-lg">
                  <GripVertical className="w-4 h-4" />
                </div>
              </>
            ) : (
              <>
                <div className="absolute left-4 top-1/2 -translate-y-1/2 bg-[#3fb68d] text-black p-1.5 rounded-xl shadow-lg">
                  <GripHorizontal className="w-4 h-4" />
                </div>
                <div className="absolute right-4 top-1/2 -translate-y-1/2 bg-[#3fb68d] text-black p-1.5 rounded-xl shadow-lg">
                  <GripHorizontal className="w-4 h-4" />
                </div>
              </>
            )}
          </div>

          {/* Caliper 2 */}
          <div
            style={{
              transform: isLandscape
                ? `translateX(${caliper2Pos - 20}px)`
                : `translateY(${caliper2Pos - 20}px)`,
              width: isLandscape ? '40px' : '100%',
              height: isLandscape ? '100%' : '40px',
            }}
            className="absolute top-0 left-0 flex items-center justify-center cursor-grab active:cursor-grabbing z-20"
            onPointerDown={startDrag((dx, dy) => {
              handleDragCaliper(2, isLandscape ? dx : dy, isLandscape ? containerDimensions.width : containerDimensions.height);
            })}
          >
            <div
              className={`absolute bg-[#c59292] shadow-sm pointer-events-none ${
                isLandscape ? 'w-[2.5px] h-full left-1/2 -translate-x-1/2' : 'h-[2.5px] w-full top-1/2 -translate-y-1/2'
              }`}
            />
            {isLandscape ? (
              <>
                <div className="absolute top-12 left-1/2 -translate-x-1/2 bg-[#c59292] text-black p-1.5 rounded-xl shadow-lg">
                  <GripVertical className="w-4 h-4" />
                </div>
                <div className="absolute bottom-12 left-1/2 -translate-x-1/2 bg-[#c59292] text-black p-1.5 rounded-xl shadow-lg">
                  <GripVertical className="w-4 h-4" />
                </div>
              </>
            ) : (
              <>
                <div className="absolute left-4 top-1/2 -translate-y-1/2 bg-[#c59292] text-black p-1.5 rounded-xl shadow-lg">
                  <GripHorizontal className="w-4 h-4" />
                </div>
                <div className="absolute right-4 top-1/2 -translate-y-1/2 bg-[#c59292] text-black p-1.5 rounded-xl shadow-lg">
                  <GripHorizontal className="w-4 h-4" />
                </div>
              </>
            )}
          </div>
        </>
      )}

      {(measureMode === 'SINGLE_SIDE' || measureMode === 'POINT_TOUCH') && (
        <div
          style={{
            transform: isLandscape
              ? `translateX(${caliper2Pos - 20}px)`
              : `translateY(${caliper2Pos - 20}px)`,
            width: isLandscape ? '40px' : '100%',
            height: isLandscape ? '100%' : '40px',
          }}
          className="absolute top-0 left-0 flex items-center justify-center cursor-grab active:cursor-grabbing z-20"
          onPointerDown={startDrag((dx, dy) => {
            handleDragCaliper(2, isLandscape ? dx : dy, isLandscape ? containerDimensions.width : containerDimensions.height);
          })}
        >
          <div
            className={`absolute bg-[#3fb68d] shadow-sm pointer-events-none ${
              isLandscape ? 'w-[2.5px] h-full left-1/2 -translate-x-1/2' : 'h-[2.5px] w-full top-1/2 -translate-y-1/2'
            }`}
          />
          {isLandscape ? (
            <div className="absolute top-12 left-1/2 -translate-x-1/2 bg-[#3fb68d] text-black p-1.5 rounded-xl shadow-lg">
              <GripVertical className="w-4 h-4" />
            </div>
          ) : (
            <div className="absolute left-4 top-1/2 -translate-y-1/2 bg-[#3fb68d] text-black p-1.5 rounded-xl shadow-lg">
              <GripHorizontal className="w-4 h-4" />
            </div>
          )}
        </div>
      )}

      {measureMode === 'AREA_BOX' && (
        <div
          style={{
            left: `${(containerDimensions.width - boxWidthPx) / 2 + boxWidthPx - 20}px`,
            top: `${(containerDimensions.height - boxHeightPx) / 2 + boxHeightPx - 20}px`,
          }}
          className="absolute w-10 h-10 rounded-full bg-[#3fb68d] border-2 border-white flex items-center justify-center shadow-2xl cursor-nwse-resize z-20 text-black active:scale-105"
          onPointerDown={startDrag((dx, dy) => {
            setBoxWidthPx((prev) =>
              Math.max(60, Math.min(containerDimensions.width - 40, prev + dx * 2))
            );
            setBoxHeightPx((prev) =>
              Math.max(60, Math.min(containerDimensions.height - 40, prev + dy * 2))
            );
            triggerHaptic(preferences.hapticsEnabled);
          })}
        >
          <GripVertical className="w-5 h-5 text-black" />
        </div>
      )}

      {/* =================================================================== */}
      {/* FLOATING MEASUREMENT PILL READOUT */}
      {/* =================================================================== */}
      <div
        data-testid="measurement_readout_pill"
        onClick={handleCopyMeasurement}
        className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 z-30 cursor-pointer group hover:scale-105 active:scale-95 transition-transform"
      >
        <div className="bg-[#22201c]/95 border-2 border-[#3fb68d]/60 rounded-3xl px-5 py-2.5 shadow-2xl backdrop-blur-md flex items-center gap-3">
          {measureMode === 'AREA_BOX' ? (
            <div className="flex flex-col items-center">
              <span className="text-sm font-bold font-mono text-[#3fb68d]">
                {activeUnit === 'inch'
                  ? `${distanceInches.toFixed(2)} × ${boxHeightInches.toFixed(2)} in`
                  : `${distanceCm.toFixed(1)} × ${boxHeightCm.toFixed(1)} cm`}
              </span>
              <span className="text-xs font-mono text-[#c59292]">
                {activeUnit === 'inch'
                  ? `Area: ${areaIn2.toFixed(2)} sq in`
                  : `Area: ${areaCm2.toFixed(2)} cm²`}
              </span>
            </div>
          ) : (
            <div className="flex flex-col items-center">
              <span className="text-base font-bold font-mono text-[#3fb68d]">
                {activeUnit === 'inch'
                  ? formatInchFraction(distanceInches)
                  : `${distanceCm.toFixed(2)} cm`}
              </span>
              <span className="text-xs font-mono text-[#c59292]">
                {activeUnit === 'inch'
                  ? `${distanceInches.toFixed(3)} in`
                  : `${distanceMm.toFixed(1)} mm`}
              </span>
            </div>
          )}

          <div className="p-1 rounded-full text-[var(--text-secondary)] group-hover:text-[var(--text-primary)] transition-colors">
            <Copy className="w-4 h-4 opacity-75" />
          </div>
        </div>
      </div>

      {/* =================================================================== */}
      {/* CENTER UNIT TOGGLE PILL [ inch | cm ] */}
      {/* =================================================================== */}
      <div
        className={`absolute left-1/2 -translate-x-1/2 z-30 transition-opacity duration-300 ${
          isLandscape ? 'top-16' : 'top-20'
        } ${controlsVisible ? 'opacity-100' : 'opacity-0 pointer-events-none'}`}
      >
        <div className="bg-[#22201c]/90 border border-[#383530] rounded-full p-1 shadow-lg flex items-center backdrop-blur-md">
          <button
            data-testid="ruler_unit_inch_toggle"
            onClick={(e) => {
              e.stopPropagation();
              setActiveUnit('inch');
              onUpdatePreference('unitPreference', 'IMPERIAL');
              triggerHaptic(preferences.hapticsEnabled);
            }}
            className={`px-4 py-1 rounded-full text-xs font-semibold transition-all ${
              activeUnit === 'inch'
                ? 'bg-[#3fb68d] text-black shadow-md'
                : 'text-[#f4f4f1] hover:text-white'
            }`}
          >
            inch
          </button>
          <button
            data-testid="ruler_unit_cm_toggle"
            onClick={(e) => {
              e.stopPropagation();
              setActiveUnit('cm');
              onUpdatePreference('unitPreference', 'METRIC');
              triggerHaptic(preferences.hapticsEnabled);
            }}
            className={`px-4 py-1 rounded-full text-xs font-semibold transition-all ${
              activeUnit === 'cm'
                ? 'bg-[#3fb68d] text-black shadow-md'
                : 'text-[#f4f4f1] hover:text-white'
            }`}
          >
            cm
          </button>
        </div>
      </div>

      {/* =================================================================== */}
      {/* TOP ACTION TOOLBAR */}
      {/* =================================================================== */}
      <div
        className={`absolute top-0 left-0 right-0 p-3 flex items-center justify-between z-40 transition-all duration-300 ${
          controlsVisible ? 'translate-y-0 opacity-100' : '-translate-y-12 opacity-0 pointer-events-none'
        }`}
      >
        {/* Back Button */}
        <button
          data-testid="ruler_back_button"
          onClick={(e) => {
            e.stopPropagation();
            onNavigateBack();
          }}
          className="p-2.5 rounded-full bg-[#22201c]/90 border border-[#383530] shadow-md hover:bg-[#2b2824] active:scale-95 transition-all"
        >
          <ArrowLeft className="w-5 h-5 text-white" />
        </button>

        {/* Toolbar Clusters: Modes + Rotate + Settings */}
        <div className="flex items-center gap-1 bg-[#22201c]/90 border border-[#383530] rounded-full p-1 shadow-lg backdrop-blur-md">
          {/* Mode 1: Point Touch */}
          <button
            data-testid="mode_point_button"
            onClick={(e) => {
              e.stopPropagation();
              setMeasureMode('POINT_TOUCH');
              triggerHaptic(preferences.hapticsEnabled);
            }}
            title="Point Touch Mode"
            className={`p-2 rounded-full transition-colors ${
              measureMode === 'POINT_TOUCH'
                ? 'bg-[#3fb68d] text-black'
                : 'text-[#c59292] hover:text-white'
            }`}
          >
            <Crosshair className="w-4 h-4" />
          </button>

          {/* Mode 2: Single Side */}
          <button
            data-testid="mode_single_button"
            onClick={(e) => {
              e.stopPropagation();
              setMeasureMode('SINGLE_SIDE');
              triggerHaptic(preferences.hapticsEnabled);
            }}
            title="Single Caliper Mode"
            className={`p-2 rounded-full transition-colors ${
              measureMode === 'SINGLE_SIDE'
                ? 'bg-[#3fb68d] text-black'
                : 'text-[#c59292] hover:text-white'
            }`}
          >
            <AlignVerticalJustifyStart className="w-4 h-4" />
          </button>

          {/* Mode 3: Dual Caliper */}
          <button
            data-testid="mode_dual_button"
            onClick={(e) => {
              e.stopPropagation();
              setMeasureMode('DUAL_CALIPER');
              triggerHaptic(preferences.hapticsEnabled);
            }}
            title="Dual Caliper Mode"
            className={`p-2 rounded-full transition-colors ${
              measureMode === 'DUAL_CALIPER'
                ? 'bg-[#3fb68d] text-black'
                : 'text-[#c59292] hover:text-white'
            }`}
          >
            <Columns2 className="w-4 h-4" />
          </button>

          {/* Mode 4: 2D Box */}
          <button
            data-testid="mode_box_button"
            onClick={(e) => {
              e.stopPropagation();
              setMeasureMode('AREA_BOX');
              triggerHaptic(preferences.hapticsEnabled);
            }}
            title="2D Area Box Mode"
            className={`p-2 rounded-full transition-colors ${
              measureMode === 'AREA_BOX'
                ? 'bg-[#3fb68d] text-black'
                : 'text-[#c59292] hover:text-white'
            }`}
          >
            <Square className="w-4 h-4" />
          </button>

          <div className="w-[1px] h-4 bg-[#383530] mx-0.5" />

          {/* Orientation switch */}
          <button
            data-testid="orientation_toggle_button"
            onClick={(e) => {
              e.stopPropagation();
              const next = !isLandscape;
              setIsLandscape(next);
              onUpdatePreference('orientation', next ? 'LANDSCAPE' : 'PORTRAIT');
              triggerHaptic(preferences.hapticsEnabled);
            }}
            title="Switch Orientation"
            className="p-2 rounded-full text-[#c59292] hover:text-white transition-colors"
          >
            <RotateCw className="w-4 h-4" />
          </button>

          {/* Settings Menu Button */}
          <button
            data-testid="ruler_settings_menu_button"
            onClick={(e) => {
              e.stopPropagation();
              setShowSettingsDialog(true);
              triggerHaptic(preferences.hapticsEnabled);
            }}
            title="Ruler Settings"
            className="p-2 rounded-full text-[#c59292] hover:text-white transition-colors"
          >
            <MoreVertical className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* =================================================================== */}
      {/* BOTTOM HINT */}
      {/* =================================================================== */}
      <div
        className={`absolute bottom-4 left-1/2 -translate-x-1/2 z-30 transition-all duration-300 ${
          controlsVisible ? 'translate-y-0 opacity-100' : 'translate-y-8 opacity-0 pointer-events-none'
        }`}
      >
        <div className="bg-[#22201c]/80 border border-[#383530]/50 rounded-full px-4 py-1.5 shadow-md backdrop-blur-md">
          <span className="text-xs text-[#c59292]">
            {indentFromEdge
              ? 'Case Indent Active (+4mm) • Tap to hide controls'
              : 'Tap screen to hide controls for full measuring space'}
          </span>
        </div>
      </div>

      {/* =================================================================== */}
      {/* RULER SETTINGS DIALOG */}
      {/* =================================================================== */}
      {showSettingsDialog && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs">
          <div className="bg-[#22201c] border border-[#383530] rounded-2xl p-6 max-w-sm w-full shadow-2xl space-y-4 animate-in fade-in zoom-in-95 duration-150">
            <div className="flex items-center justify-between">
              <h3 className="text-lg font-bold text-[#f4f4f1]">Ruler Settings</h3>
              <button
                onClick={() => setShowSettingsDialog(false)}
                className="p-1 rounded-lg text-[#c59292] hover:text-[#f4f4f1]"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="space-y-4 divide-y divide-[#383530]/40">
              {/* 1. Orientation */}
              <div className="pt-2 flex items-center justify-between">
                <div>
                  <div className="text-sm font-medium">Display orientation</div>
                  <div className="text-xs text-[#3fb68d] mt-0.5">
                    {isLandscape ? 'Landscape' : 'Portrait'}
                  </div>
                </div>
                <div className="flex gap-1 bg-[#1a1815] p-1 rounded-xl border border-[#383530]">
                  <button
                    onClick={() => {
                      setIsLandscape(false);
                      onUpdatePreference('orientation', 'PORTRAIT');
                    }}
                    className={`px-3 py-1 rounded-lg text-xs font-semibold transition-all ${
                      !isLandscape ? 'bg-[#3fb68d] text-black' : 'text-[#c59292]'
                    }`}
                  >
                    Portrait
                  </button>
                  <button
                    onClick={() => {
                      setIsLandscape(true);
                      onUpdatePreference('orientation', 'LANDSCAPE');
                    }}
                    className={`px-3 py-1 rounded-lg text-xs font-semibold transition-all ${
                      isLandscape ? 'bg-[#3fb68d] text-black' : 'text-[#c59292]'
                    }`}
                  >
                    Landscape
                  </button>
                </div>
              </div>

              {/* 2. Keep screen always ON */}
              <div className="pt-4 flex items-center justify-between">
                <div>
                  <div className="text-sm font-medium">Keep screen always ON</div>
                  <div className="text-xs text-[#c59292] mt-0.5">
                    {keepScreenOn ? 'Enabled' : 'Disabled'}
                  </div>
                </div>
                <button
                  onClick={() => {
                    const next = !keepScreenOn;
                    setKeepScreenOn(next);
                    onUpdatePreference('keepScreenOn', next);
                  }}
                  className={`w-11 h-6 flex items-center rounded-full p-1 transition-colors ${
                    keepScreenOn ? 'bg-[#3fb68d]' : 'bg-[#383530]'
                  }`}
                >
                  <div
                    className={`bg-white w-4 h-4 rounded-full shadow-md transform transition-transform ${
                      keepScreenOn ? 'translate-x-5' : 'translate-x-0'
                    }`}
                  />
                </button>
              </div>

              {/* 3. Indent from the edge */}
              <div className="pt-4 flex items-center justify-between">
                <div>
                  <div className="text-sm font-medium">Indent from the edge</div>
                  <div className="text-xs text-[#c59292] mt-0.5">
                    {indentFromEdge ? 'On (+4mm bumper offset)' : 'Off'}
                  </div>
                </div>
                <button
                  onClick={() => {
                    const next = !indentFromEdge;
                    setIndentFromEdge(next);
                    onUpdatePreference('indentFromEdge', next);
                  }}
                  className={`w-11 h-6 flex items-center rounded-full p-1 transition-colors ${
                    indentFromEdge ? 'bg-[#3fb68d]' : 'bg-[#383530]'
                  }`}
                >
                  <div
                    className={`bg-white w-4 h-4 rounded-full shadow-md transform transition-transform ${
                      indentFromEdge ? 'translate-x-5' : 'translate-x-0'
                    }`}
                  />
                </button>
              </div>

              {/* 4. Hardware Calibration Shortcut */}
              <div
                onClick={() => {
                  setShowSettingsDialog(false);
                  onNavigateToCalibration();
                }}
                className="pt-4 flex items-center justify-between cursor-pointer hover:opacity-90 group"
              >
                <div>
                  <div className="text-sm font-medium">Hardware Calibration</div>
                  <div className="text-xs text-[#3fb68d] mt-0.5">
                    {preferences.calibrationFactor === 1.0
                      ? 'Auto-calibrated (1.000x)'
                      : `Custom (${preferences.calibrationFactor.toFixed(3)}x)`}
                  </div>
                </div>
                <Sliders className="w-5 h-5 text-[#3fb68d] group-hover:scale-110 transition-transform" />
              </div>
            </div>

            <div className="flex justify-end pt-3">
              <button
                onClick={() => setShowSettingsDialog(false)}
                className="px-5 py-2 bg-[#3fb68d] text-black font-semibold rounded-xl text-sm hover:opacity-90 active:scale-95 transition-all"
              >
                Done
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
