import React, { useState, useEffect, useRef } from 'react';
import {
  ArrowLeft,
  Flashlight,
  Sun
} from 'lucide-react';
import { FlashlightEffect, LightColorPreset } from '../../types';
import { triggerHaptic, requestScreenWakeLock } from '../../data/dataStore';

interface FlashlightScreenProps {
  onNavigateBack: () => void;
  hapticsEnabled: boolean;
}

export const FlashlightScreen: React.FC<FlashlightScreenProps> = ({
  onNavigateBack,
  hapticsEnabled,
}) => {
  const colorPresets: LightColorPreset[] = [
    { name: 'Pure White', color: '#FFFFFF', description: 'Maximum illumination' },
    { name: 'Warm Amber', color: '#FFE082', description: 'Gentle reading light' },
    { name: 'Sunset Orange', color: '#FF9800', description: 'Cozy lantern glow' },
    { name: 'Night Vision Red', color: '#FF1744', description: 'Preserves dark adaptation' },
    { name: 'Tactical Green', color: '#00E676', description: 'Low-glare field signal' },
    { name: 'Cyan Sky', color: '#00E5FF', description: 'Clean inspection beam' },
    { name: 'Deep Blue', color: '#2979FF', description: 'Trace inspection' },
    { name: 'Purple Glow', color: '#D500F9', description: 'Ambient soft blacklight' },
    { name: 'Candle Soft', color: '#FFF3E0', description: 'Subtle night lamp' },
  ];

  const [selectedColor, setSelectedColor] = useState<string>('#FFFFFF');
  const [brightness, setBrightness] = useState<number>(1.0);
  const [activeEffect, setActiveEffect] = useState<FlashlightEffect>('STEADY');
  const [strobeFrequencyHz, setStrobeFrequencyHz] = useState<number>(4);
  const [customHue, setCustomHue] = useState<number>(0);
  const [isCustomHueMode, setIsCustomHueMode] = useState<boolean>(false);
  const [controlsVisible, setControlsVisible] = useState<boolean>(true);
  const [isLightOnCycle, setIsLightOnCycle] = useState<boolean>(true);
  const [policeColor, setPoliceColor] = useState<string>('#FF1744');

  // Keep screen always on
  useEffect(() => {
    requestScreenWakeLock(true);
    return () => {
      requestScreenWakeLock(false);
    };
  }, []);

  // Auto-fade controls after 3.2 seconds
  useEffect(() => {
    if (!controlsVisible) return;
    const timer = setTimeout(() => {
      setControlsVisible(false);
    }, 3200);
    return () => clearTimeout(timer);
  }, [controlsVisible]);

  // Lighting effect loop (Strobe, SOS, Police)
  const isMountedRef = useRef(true);
  useEffect(() => {
    isMountedRef.current = true;
    let timeoutId: any;

    if (activeEffect === 'STEADY') {
      setIsLightOnCycle(true);
    } else if (activeEffect === 'STROBE') {
      const intervalMs = Math.max(40, Math.floor(1000 / (strobeFrequencyHz * 2)));
      const toggle = () => {
        if (!isMountedRef.current) return;
        setIsLightOnCycle((prev) => !prev);
        timeoutId = setTimeout(toggle, intervalMs);
      };
      timeoutId = setTimeout(toggle, intervalMs);
    } else if (activeEffect === 'SOS') {
      // Morse Code SOS: 3 dots (180ms), 3 dashes (540ms), 3 dots (180ms)
      const dot = 180;
      const dash = 540;
      const inter = 180;
      const interLetter = 400;
      const interWord = 1400;

      const scheduleSequence = async () => {
        const sleep = (ms: number) => new Promise((res) => { timeoutId = setTimeout(res, ms); });

        while (isMountedRef.current) {
          // 3 Dots
          for (let i = 0; i < 3; i++) {
            if (!isMountedRef.current) return;
            setIsLightOnCycle(true);
            await sleep(dot);
            if (!isMountedRef.current) return;
            setIsLightOnCycle(false);
            await sleep(inter);
          }
          await sleep(interLetter);

          // 3 Dashes
          for (let i = 0; i < 3; i++) {
            if (!isMountedRef.current) return;
            setIsLightOnCycle(true);
            await sleep(dash);
            if (!isMountedRef.current) return;
            setIsLightOnCycle(false);
            await sleep(inter);
          }
          await sleep(interLetter);

          // 3 Dots
          for (let i = 0; i < 3; i++) {
            if (!isMountedRef.current) return;
            setIsLightOnCycle(true);
            await sleep(dot);
            if (!isMountedRef.current) return;
            setIsLightOnCycle(false);
            await sleep(inter);
          }
          await sleep(interWord);
        }
      };
      scheduleSequence();
    } else if (activeEffect === 'POLICE') {
      const schedulePolice = async () => {
        const sleep = (ms: number) => new Promise((res) => { timeoutId = setTimeout(res, ms); });

        while (isMountedRef.current) {
          // Red flashes
          setPoliceColor('#FF1744');
          for (let i = 0; i < 3; i++) {
            if (!isMountedRef.current) return;
            setIsLightOnCycle(true);
            await sleep(80);
            if (!isMountedRef.current) return;
            setIsLightOnCycle(false);
            await sleep(60);
          }
          await sleep(80);

          // Blue flashes
          setPoliceColor('#2979FF');
          for (let i = 0; i < 3; i++) {
            if (!isMountedRef.current) return;
            setIsLightOnCycle(true);
            await sleep(80);
            if (!isMountedRef.current) return;
            setIsLightOnCycle(false);
            await sleep(60);
          }
          await sleep(120);
        }
      };
      schedulePolice();
    }

    return () => {
      isMountedRef.current = false;
      if (timeoutId) clearTimeout(timeoutId);
    };
  }, [activeEffect, strobeFrequencyHz]);

  const handleHueChange = (hue: number) => {
    setCustomHue(hue);
    setIsCustomHueMode(true);
    setSelectedColor(`hsl(${hue}, 100%, 50%)`);
    triggerHaptic(hapticsEnabled);
  };

  const getActiveEffectLabel = () => {
    switch (activeEffect) {
      case 'STEADY':
        return 'Torch Light';
      case 'STROBE':
        return `Strobe (${strobeFrequencyHz} Hz)`;
      case 'SOS':
        return 'SOS Flasher';
      case 'POLICE':
        return 'Beacon Flasher';
    }
  };

  const effectiveBgColor = activeEffect === 'POLICE' ? policeColor : selectedColor;

  return (
    <div
      onClick={() => {
        setControlsVisible(!controlsVisible);
        triggerHaptic(hapticsEnabled);
      }}
      style={{
        backgroundColor: isLightOnCycle ? effectiveBgColor : '#000000',
        opacity: isLightOnCycle ? brightness : 1,
      }}
      className="relative w-full h-screen overflow-hidden select-none transition-colors duration-75 flex flex-col justify-between"
    >
      {/* Top Header Overlay */}
      <header
        className={`p-4 flex items-center justify-between z-40 transition-all duration-300 ${
          controlsVisible ? 'translate-y-0 opacity-100' : '-translate-y-12 opacity-0 pointer-events-none'
        }`}
      >
        <button
          data-testid="flashlight_back_button"
          onClick={(e) => {
            e.stopPropagation();
            onNavigateBack();
          }}
          className="p-3 rounded-full bg-black/65 text-white shadow-xl hover:bg-black/80 active:scale-95 transition-all"
        >
          <ArrowLeft className="w-5 h-5" />
        </button>

        <div className="bg-black/65 text-white border border-white/15 px-4 py-2 rounded-full shadow-xl flex items-center gap-2 backdrop-blur-md">
          <Flashlight className="w-4 h-4 text-[#FFD54F]" />
          <span className="text-xs font-bold tracking-wide">{getActiveEffectLabel()}</span>
        </div>
      </header>

      {/* Bottom Controls Overlay */}
      <footer
        onClick={(e) => e.stopPropagation()}
        className={`p-4 max-w-lg mx-auto w-full z-40 transition-all duration-300 ${
          controlsVisible ? 'translate-y-0 opacity-100' : 'translate-y-12 opacity-0 pointer-events-none'
        }`}
      >
        <div className="bg-black/80 border border-white/20 rounded-3xl p-5 shadow-2xl text-white backdrop-blur-lg space-y-4">
          {/* Row 1: Effect Mode Switcher */}
          <div className="grid grid-cols-4 gap-2">
            {[
              { id: 'STEADY' as FlashlightEffect, label: 'Torch' },
              { id: 'STROBE' as FlashlightEffect, label: 'Strobe' },
              { id: 'SOS' as FlashlightEffect, label: 'SOS' },
              { id: 'POLICE' as FlashlightEffect, label: 'Police' },
            ].map(({ id, label }) => {
              const isSelected = activeEffect === id;
              return (
                <button
                  key={id}
                  onClick={() => {
                    setActiveEffect(id);
                    triggerHaptic(hapticsEnabled);
                  }}
                  className={`py-2 rounded-xl text-xs font-semibold transition-all ${
                    isSelected
                      ? 'bg-[#018F61] text-white shadow-md'
                      : 'bg-white/10 text-white/80 hover:bg-white/20'
                  }`}
                >
                  {label}
                </button>
              );
            })}
          </div>

          {/* Row 2: Color Presets */}
          <div className="space-y-2">
            <div className="text-[10px] font-bold tracking-widest uppercase text-white/70">
              Color Palette
            </div>
            <div className="flex gap-2.5 overflow-x-auto pb-1 scrollbar-none">
              {colorPresets.map((preset) => {
                const isSelected = selectedColor === preset.color && !isCustomHueMode && activeEffect !== 'POLICE';
                return (
                  <button
                    key={preset.name}
                    data-testid={`color_preset_${preset.name.toLowerCase().replace(/\s+/g, '_')}`}
                    onClick={() => {
                      setSelectedColor(preset.color);
                      setIsCustomHueMode(false);
                      triggerHaptic(hapticsEnabled);
                    }}
                    style={{ backgroundColor: preset.color }}
                    className={`w-9 h-9 rounded-full shrink-0 transition-transform ${
                      isSelected
                        ? 'ring-3 ring-[#018F61] scale-110 shadow-lg'
                        : 'border border-white/30 hover:scale-105'
                    }`}
                    title={preset.name}
                  />
                );
              })}
            </div>
          </div>

          {/* Row 3: Custom Hue Spectrum */}
          <div className="space-y-1">
            <div className="flex items-center justify-between text-xs text-white/80">
              <span>Custom Spectrum Hue</span>
              <div
                style={{ backgroundColor: `hsl(${customHue}, 100%, 50%)` }}
                className="w-4 h-4 rounded-full border border-white"
              />
            </div>
            <input
              type="range"
              min="0"
              max="360"
              value={customHue}
              onChange={(e) => handleHueChange(parseFloat(e.target.value))}
              className="w-full h-2 rounded-lg appearance-none cursor-pointer"
              style={{
                background:
                  'linear-gradient(to right, #ff0000 0%, #ffff00 17%, #00ff00 33%, #00ffff 50%, #0000ff 67%, #ff00ff 83%, #ff0000 100%)',
              }}
            />
          </div>

          {/* Row 4: Brightness Slider */}
          <div className="space-y-1">
            <div className="flex items-center justify-between text-xs text-white/80">
              <div className="flex items-center gap-1.5">
                <Sun className="w-4 h-4" />
                <span>Brightness</span>
              </div>
              <span className="font-bold font-mono text-[#FFD54F]">
                {Math.round(brightness * 100)}%
              </span>
            </div>
            <input
              type="range"
              min="0.1"
              max="1.0"
              step="0.05"
              value={brightness}
              onChange={(e) => {
                setBrightness(parseFloat(e.target.value));
                triggerHaptic(hapticsEnabled);
              }}
              className="w-full accent-[#018F61] cursor-pointer"
            />
          </div>

          {/* Row 5: Strobe Speed Slider */}
          {activeEffect === 'STROBE' && (
            <div className="space-y-1">
              <div className="flex items-center justify-between text-xs text-white/80">
                <span>Strobe Speed</span>
                <span className="font-bold font-mono text-[#FFD54F]">{strobeFrequencyHz} Hz</span>
              </div>
              <input
                type="range"
                min="1"
                max="12"
                step="1"
                value={strobeFrequencyHz}
                onChange={(e) => {
                  setStrobeFrequencyHz(parseInt(e.target.value, 10));
                  triggerHaptic(hapticsEnabled);
                }}
                className="w-full accent-[#018F61] cursor-pointer"
              />
            </div>
          )}

          <div className="text-[10px] text-center text-white/50 pt-1">
            Tap screen to toggle controls & enter pure full illumination
          </div>
        </div>
      </footer>
    </div>
  );
};
