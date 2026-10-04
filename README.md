# Sidekit

**Precision Offline Utility Toolkit for Web & Mobile**

Sidekit is a lightweight, zero-permission, high-precision utility web application rewritten in React, TypeScript, and Tailwind CSS from the original Android application. Designed from the ground up for field engineers, makers, designers, and privacy purists.

---

## Non-Negotiable Core Principles

1. **100% Offline by Design:**
   - Zero telemetry, zero analytics, zero external network calls, zero third-party tracking, and zero ads.
2. **Hardware Calibration Precision:**
   - Standard display metrics often report nominal DPI with variance across different glass and screens.
   - Sidekit features a credit-card calibration wizard based on the **ISO/IEC 7810 ID-1 standard** (85.60 mm × 53.98 mm) as well as a 3-inch physical gauge to achieve sub-millimeter physical measurement accuracy on any display.
3. **Warm Charcoal & Material Theme:**
   - Warm charcoal `#1a1815` matte dark theme and off-white `#f4f4f1` light theme with emerald `#018f61` and jade `#3fb68d` precision laser accents.
   - High-contrast precision lasers and caliper accents with tactile micro-tick haptic feedback (`navigator.vibrate`).
4. **Fast, Lightweight Web App:**
   - Built on Vite with React 19 and Tailwind CSS.
   - Supports mobile touch gestures, pointer events, screen wake lock, and clipboard copy.

---

## Feature Breakdown

### 1. Dual-Scale Screen Ruler
- **Metric Scale:** Sub-ticks for every 1 millimeter, medium tick for 5 mm, and prominent centimeter lines with clean numeric labels.
- **Imperial Scale:** 1/16-inch fine graduation ticks, with distinct weights for 1/8", 1/4", 1/2", and full inch marks.
- **Orientation:** Supports both Landscape (horizontal scale) and Portrait (vertical scale) orientations.
- **Case Indent Compensation:** Optional +4 mm case bumper offset guide line.

### 2. Interactive Measurement Modes
- **Point Touch Mode:** Tap anywhere on screen to snap caliper to that coordinate.
- **Single Caliper Mode:** Measures edge-to-point.
- **Dual Caliper Mode:** Two independent draggable laser calipers (Jade and Dusty Rose) with tactile drag handles.
- **2D Area Box Mode:** Resizable 2D rectangular box showing both dimensions and calculated surface area (cm² or sq in).
- **Floating Measurement Readout Pill:** Real-time distance between calipers computed simultaneously in metric (cm / mm) and imperial (decimal / fraction), with instant tap-to-copy to clipboard.
- **Tactile Haptic Ticks:** Tactile feedback fires precisely as calipers cross major physical graduations.

### 3. Hardware Calibration Wizard
- **Card Calibration (Portrait):** Based on the internationally standardized physical dimensions of ID-1 cards (credit cards, driver's licenses, IDs): 85.60 mm × 53.98 mm with strictly locked aspect ratio.
- **Real Ruler (3-Inch Gauge):** Dynamic ruler gauge that physically expands or contracts as the slider is moved.
- **Fine Adjustment:** Slider and ±0.2% micro-stepper buttons.
- **Persistence:** Calibration factor and user preferences safely stored in `localStorage`.

### 4. Screen Light / Flashlight
- Full-screen pure illumination with auto-fading controls.
- 4 Lighting Modes: Torch (steady), Strobe (1–12 Hz), SOS (international Morse code timing), and Police (alternating emergency beacon).
- 9 curated color presets (Pure White, Warm Amber, Sunset Orange, Night Vision Red, Tactical Green, Cyan Sky, Deep Blue, Purple Glow, Candle Soft).
- Custom 0–360° spectrum hue slider and brightness dimmer.

### 5. Modular Tools Hub
- Instrument grid with direct launches for Ruler and Screen Light.
- Preferences menu for Screen Calibration, Appearance Theme, Measurement Units, and Haptic Feedback.

---

## Tech Stack & Architecture

- **Runtime:** Node.js 22
- **Framework:** React 19, TypeScript
- **Styling:** Tailwind CSS
- **Icons:** Lucide React
- **Build Tool:** Vite

---

## Development & Build

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build
```

---

## License

Sidekit is released under the **MIT License**. Free, open source, and offline forever.
