# VitroX

**VitroX** is an Android & Android TV video player inspired by **mpvEx**, built with **Jetpack Compose**, **Media3 ExoPlayer**, and a customizable **Liquid Glass** interface.

## Highlights

- **Liquid Glass Theme**: Animated refractive aurora backdrop, frosted Fresnel-rimmed panels, and real-time customizable Frost Depth (`Crystal Clear`, `Liquid Frost`, `Obsidian Glass`) and Aurora Accent Palettes (`Glacial Cyan`, `Prismatic Violet`, `Emerald Aurora`, `Warm Prism`).
- **mpvEx-Style Playback Controls**:
  - Touch swipe gestures (left for brightness, right for volume, horizontal for scrubbing)
  - Double-tap edges to seek (`5s` / `10s` / `15s` / `30s`)
  - Hold anywhere for instant **2.0× speed boost**
  - **A-B segment looping**, playback speed (`0.25×`–`4.0×`), aspect ratio & zoom modes (`Fit`, `Fill / Crop`, `Stretch`, `Zoom 1.25×`)
  - Embedded audio/subtitle track switching + external `.srt` / `.vtt` subtitle loading
  - Night Dimmer & Cinema Warmth optics overlays, Sleep Timer, Loop Modes, Picture-in-Picture (PiP), and **Stats for Nerds** telemetry overlay
- **Android TV Ready**:
  - Leanback launcher icon & widescreen TV banner
  - Automatic 10-foot Navigation Rail, horizontal carousels, overscan-safe margins, luminous focus halos, and full D-pad / media remote playback controls
  - Manual **10-Foot TV Mode** toggle in Settings to preview the TV layout on any device
- **Zero-Permission Local Media & Network Streams**:
  - Open local videos via Android Photo Picker / SAF or import folders via Document Tree
  - Play MP4, MKV, HLS (`.m3u8`), and MPEG-DASH (`.mpd`) streams with automatic Room-backed watch history and resume positions

---

## Download APK Directly from GitHub

This repository includes an automated GitHub Actions workflow (`.github/workflows/build-apk.yml`) that builds the Android APK automatically on every push.

1. Push this project to your GitHub repository.
2. Wait ~2–3 minutes for the **Build VitroX APK** workflow in the **Actions** tab to finish.
3. Download **`VitroX-debug.apk`** directly from either:
   - The **Releases** page on the right side of your GitHub repository (recommended — direct `.apk` download on phone or Android TV browser), or
   - The **Actions → Build VitroX APK → Artifacts** section.
4. Install the APK on your Android phone, tablet, or Android TV (enable *Install unknown apps* if prompted).

---

## Building Locally in Android Studio

### Requirements
- **Android Studio** (Meerkat / Narwhal or newer)
- **JDK 21**
- **Android SDK 36**

### Steps
1. Clone the repository:
   ```bash
   git clone <your-repo-url>
   cd VitroX
   ```
2. Ensure `debug.keystore` exists in the project root before building:
   ```bash
   # If debug.keystore.base64 is present:
   base64 -d debug.keystore.base64 > debug.keystore

   # Otherwise generate a standard Android debug keystore:
   keytool -genkey -v -keystore debug.keystore -storepass android \
     -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
     -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
   ```
3. Build the debug APK from the command line or open the folder in Android Studio:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   The compiled APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.
