# PremiumCamera

A premium Android camera app built with Kotlin, Jetpack Compose, and CameraX.

## Features

- **Photo**: Auto mode, tap to focus/expose, exposure slider, AE/AF lock, pinch zoom (0.5x–100x), flash, timer, burst, aspect ratios, grid, level, HDR, night mode, macro, panorama, RAW (DNG), motion photos
- **Portrait**: Background blur with adjustable strength, studio lighting effects
- **Video**: 720p to 4K at 24/30/60 fps, stabilization, HDR, pause/resume, photo while recording, slow motion, time-lapse
- **Pro mode**: ISO, shutter speed, white balance, manual focus, histogram, focus peaking, zebras
- **Filters**: 40+ real-time GPU filters using 3D LUTs
- **Editor**: Non-destructive crop, rotate, light, color, curves, sharpness, grain, vignette, filters, video trim
- **Extras**: Front camera mirroring, screen flash, QR scanner, volume-key shutter, haptics, gallery, location tagging

## Build

### Option 1: GitHub Actions (Recommended)

1. Push this code to a GitHub repository
2. Go to the **Actions** tab in your GitHub repo
3. Click **"Build PremiumCamera APK"** → **Run workflow**
4. When finished, download the APK from the **Artifacts** section

### Option 2: Local Build

Requirements:
- JDK 17
- Android SDK (API 34)
- Android device connected via USB

```bash
./gradlew assembleDebug
./gradlew installDebug
```

## Credits

App icon and UI illustrations by **Rifat Arefin Chowdhury**
