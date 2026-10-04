# Sidekit

**Precision Offline Utility Toolkit for Android**

Sidekit is a lightweight, zero-permission, high-precision native Android utility app built with Kotlin, Jetpack Compose, and Material 3. Designed from the ground up for field engineers, makers, designers, and privacy purists.

---

## Non-Negotiable Core Principles

1. **100% Offline by Design:**
   - `android.permission.INTERNET` is intentionally omitted from `AndroidManifest.xml`.
   - Zero telemetry, zero analytics, zero external network calls, zero third-party tracking, and zero ads.
2. **Hardware Calibration Precision:**
   - Standard Android display metrics (`xdpi` / `ydpi`) often report panel nominal DPI with 1–4% manufacturing variance.
   - Sidekit features a credit-card calibration wizard based on the **ISO/IEC 7810 ID-1 standard** (85.60 mm × 53.98 mm) to achieve sub-millimeter physical measurement accuracy on any glass surface.
3. **Pure AMOLED & Material 3:**
   - True `#000000` AMOLED dark theme for zero-power display efficiency on OLED screens.
   - High-contrast precision lasers and caliper accents with tactile micro-tick haptic feedback (`HapticFeedbackConstants.CLOCK_TICK`).
4. **Mobile-First CI/CD:**
   - Automated GitHub Actions workflow (`.github/workflows/build-apk.yml`) that compiles and packages the APK directly on GitHub's cloud runners on every push or tagged release.

---

## Feature Breakdown

### 1. Dual-Scale Screen Ruler
- **Left Edge (Metric):** Sub-ticks for every 1 millimeter, medium tick for 5 mm, and prominent centimeter lines with clean numeric labels.
- **Right Edge (Imperial):** 1/16-inch fine graduation ticks, with distinct weights for 1/8", 1/4", 1/2", and full inch marks.
- **Continuous / Endless Roll Mode:** A dedicated scroll toggle enables dragging the ruler background indefinitely, enabling physical measurement of objects taller than your device's screen.

### 2. Interactive Dual Calipers
- Dual draggable horizontal laser calipers (Top Caliper in Cyan, Bottom Caliper in Amber) with tactile pill drag handles.
- **Floating Measurement Readout Pill:** Real-time distance between calipers computed simultaneously in:
  - Metric: Millimeters (e.g., `42.5 mm`) and Centimeters (`4.25 cm`).
  - Imperial: Decimal inches (e.g., `1.67 in`) and irreducible fractions (`1 11/16"`).
- **Tap-to-Copy:** Tapping the readout pill immediately copies the formatted measurement string to the Android system clipboard with instant haptic confirmation.
- **Haptic Ticks:** Tactile feedback fires precisely as calipers cross major physical graduations.

### 3. Credit Card Calibration Wizard
- Based on the internationally standardized physical dimensions of ID-1 cards (all credit cards, debit cards, ATM cards, driver's licenses, and government IDs):
  $$\text{Width} = 85.60\text{ mm}, \quad \text{Height} = 53.98\text{ mm}$$
- Place a physical card against your screen and adjust the fine slider or $\pm 0.2\%$ micro-stepper buttons until the on-screen outline matches the physical card.
- **Calibration Formula:**
  $$\text{Calibration Factor} = \frac{\text{Guide Width in Pixels}}{85.60\text{ mm} \times \text{Hardware Pixels per mm}}$$
- Persisted locally and safely using **Jetpack DataStore Preferences**.

### 4. Modular Tools Hub
- Expressive dashboard with dynamic search and quick filtering.
- Immediate launch card for the Screen Ruler.
- Roadmapped modular cards for upcoming offline tools:
  - Bubble Level & 360° Clinometer
  - Offline Unit & Dimension Converter
  - Acoustic Sound / Decibel Meter (dB SPL)
  - True North & Azimuth Magnetic Compass
  - Screen & Display Tester

---

## Tech Stack & Architecture

- **Language:** Kotlin 2.x
- **UI Toolkit:** Jetpack Compose with Material 3 Design System
- **Navigation:** Jetpack Navigation Compose with animated transitions
- **State & Storage:** Kotlin Coroutines, StateFlow, and Jetpack DataStore Preferences
- **Haptics:** Android `HapticFeedbackConstants` / View-level vibration integration
- **Build System:** Gradle Kotlin DSL (`build.gradle.kts`) with Version Catalog (`libs.versions.toml`)
- **Compatibility:** Min SDK 26 (Android 8.0 Oreo) / Target SDK 35 (Android 15)

---

## Getting the Compiled APK on an Android Device

### Method 1: Download from GitHub Actions (No Android Studio Required)
1. Navigate to the **Actions** tab of your GitHub repository.
2. Select the latest run of the **Build Sidekit Android APK** workflow.
3. Scroll down to the **Artifacts** section at the bottom of the page.
4. Download the `Sidekit-Debug-APK` zip file and extract `app-debug.apk`.
5. Transfer `app-debug.apk` to your Android phone (via USB, Quick Share, Telegram, Google Drive, or email).
6. Tap the APK file on your device and select **Install**. (If prompted, allow *Install from Unknown Sources* for your file manager or browser).

### Method 2: Create a Tagged Release
1. Push a git tag to your repository:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
2. The GitHub Actions pipeline will automatically build the release and attach `app-debug.apk` directly to the GitHub Releases page.

### Method 3: Local Build with Gradle
1. Clone the repository:
   ```bash
   git clone https://github.com/<your-username>/sidekit.git
   cd sidekit
   ```
2. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
3. Locate the output APK:
   ```bash
   app/build/outputs/apk/debug/app-debug.apk
   ```
4. Install directly to a connected Android device:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

---

## License

Sidekit is released under the **MIT License**. Free, open source, and offline forever.
