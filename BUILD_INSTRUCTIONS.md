# Full-Screen Lock Overlay - Build Instructions

## Quick Build Guide

### Prerequisites
1. Install Android Studio (latest version)
2. Install JDK 11 or higher
3. Install Android SDK (API 34)

### Building the APK

#### Option 1: Using Android Studio (Recommended)
1. Open Android Studio
2. File → Open → Select `FullScreenLockOverlay` folder
3. Wait for Gradle sync to complete
4. Build → Build Bundle(s) / APK(s) → Build APK(s)
5. APK will be in: `app/build/outputs/apk/debug/app-debug.apk`

#### Option 2: Using Command Line (Gradle)
```bash
# Navigate to project directory
cd FullScreenLockOverlay

# Build debug APK
./gradlew assembleDebug

# Build release APK (unsigned)
./gradlew assembleRelease

# Install directly to connected device
./gradlew installDebug
```

### Running on Device

#### Via Android Studio
1. Connect Android device via USB (with USB debugging enabled)
   OR start an Android emulator
2. Click the green "Run" button (or press Shift+F10)
3. Select your device
4. App will install and launch automatically

#### Via ADB
```bash
# Install APK
adb install app/build/outputs/apk/debug/app-debug.apk

# Launch app
adb shell am start -n com.nexivo.fullscreenlockoverlay/.MainActivity
```

### Testing the Overlay

1. Open the app
2. Grant overlay permission when prompted
3. Tap "Activate Overlay"
4. Try to dismiss it (you can't!)
5. Use internal button or PIN (1234) to dismiss

### Troubleshooting

**Gradle sync fails:**
- Check internet connection
- File → Invalidate Caches / Restart

**App won't install:**
- Enable "Install from Unknown Sources"
- Check Android version (minimum API 23)

**Overlay doesn't appear:**
- Verify overlay permission is granted
- Check Settings → Apps → Special Access → Display over other apps

### Building for Production

```bash
# Generate signed release APK
# (Requires keystore - not included in this demo)
./gradlew assembleRelease

# Generate Android App Bundle (for Play Store)
./gradlew bundleRelease
```

---

**Note:** This project is configured for development/demo purposes.
For production release, you'll need to:
1. Create a signing keystore
2. Configure signing in build.gradle
3. Update version code/name
4. Add ProGuard rules for optimization
5. Test on multiple devices/Android versions
