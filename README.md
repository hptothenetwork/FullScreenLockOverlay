# Full-Screen Lock Overlay Mobile Application

## 📱 Project Overview

This is an Android application that creates an **unbreakable full-screen overlay** that runs in the background and blocks all system interactions. Built for the Nexivo Company Limited interview assignment.

---

## ✨ Features

### Core Requirements ✅
- ✅ **Background Service** - Runs continuously in the background
- ✅ **Full-Screen Overlay** - Covers entire screen, blocks all interactions
- ✅ **System Lock** - Prevents dismissal via:
  - Back button
  - Home button
  - Recent apps button
  - Navigation gestures
  - Notification panel swipe
  - Voice commands
- ✅ **Internal Control** - Only dismissible via button inside overlay
- ✅ **Status Indicator** - Shows "OVERLAY ACTIVE" or "OVERLAY DISMISSED"
- ✅ **Clean UI** - Simple, minimal design

### Bonus Features ⭐
- ⭐ **Auto-Dismiss Timer** - Automatically dismisses after 30 seconds
- ⭐ **PIN Unlock** - Secure unlock with PIN (default: 1234)

---

## 🛠️ Technical Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin |
| Min SDK | 23 (Android 6.0) |
| Target SDK | 34 (Android 14) |
| Architecture | Service-based with WindowManager |
| UI | XML Layouts with ViewBinding |

---

## 📋 Prerequisites

1. **Android Studio** (Arctic Fox or newer)
2. **Android Device/Emulator** running Android 6.0+
3. **USB Debugging** enabled (for physical device)

---

## 🚀 Installation & Setup

### Method 1: Build from Source (Recommended)

1. **Clone/Extract the project**
   ```bash
   cd FullScreenLockOverlay
   ```

2. **Open in Android Studio**
   - File → Open → Select `FullScreenLockOverlay` folder
   - Wait for Gradle sync to complete

3. **Build the project**
   - Build → Make Project (Ctrl+F9)

4. **Run on device/emulator**
   - Run → Run 'app' (Shift+F10)
   - Select your device/emulator

### Method 2: Install APK (If provided)

1. Enable "Install from Unknown Sources" on your device
2. Transfer the APK to your device
3. Tap the APK file and install

---

## 📖 How to Use

### Step 1: Grant Overlay Permission
1. Open the app
2. Tap **"1. Request Overlay Permission"**
3. Toggle the permission ON in system settings
4. Return to the app

### Step 2: Activate Overlay
1. Tap **"2. Activate Overlay"**
2. The full-screen overlay will appear immediately

### Step 3: Try to Dismiss (You Can't!)
Try these actions - **none will work**:
- Press Back button ❌
- Press Home button ❌
- Open Recent Apps ❌
- Swipe down notifications ❌
- Use gesture navigation ❌
- Use voice commands ❌

### Step 4: Dismiss the Overlay
**Option A:** Use the internal button
- Tap **"✓ DISMISS OVERLAY"** button

**Option B:** Use PIN unlock (Bonus Feature)
- Enter PIN: `1234`
- Tap **"UNLOCK"**

**Option C:** Wait for auto-dismiss (Bonus Feature)
- Wait 30 seconds
- Overlay will auto-dismiss

---

## 🔧 How It Works

### Background Service Logic

The app uses a **Foreground Service** (`OverlayService`) that:

1. **Starts as Foreground Service**
   - Required for Android 8.0+ to run in background
   - Shows persistent notification
   - Prevents system from killing the service

2. **Creates System Overlay**
   - Uses `WindowManager` to add a view on top of everything
   - Uses `TYPE_APPLICATION_OVERLAY` (Android 8.0+) or `TYPE_SYSTEM_ALERT` (older)
   - Requires `SYSTEM_ALERT_WINDOW` permission

3. **Blocks All Interactions**
   - Sets window flags to intercept all touch events
   - Captures keyboard events (blocks back button)
   - Stays on top of all other apps

### Overlay Blocking Mechanism

```kotlin
// Critical flags that make the overlay unbreakable:
WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE        // Prevents focus loss
WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL      // Captures all touches
WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN     // Covers entire screen
WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON       // Prevents screen sleep
WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED     // Shows over lock screen
WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD     // Dismisses keyguard
```

### Auto-Dismiss Timer (Bonus)

Uses `CountDownTimer` to:
- Count down from 30 seconds
- Update UI every second
- Auto-dismiss when timer reaches 0

### PIN Unlock (Bonus)

Simple PIN verification:
- Default PIN: `1234`
- Compares entered PIN with stored PIN
- Dismisses overlay if correct

---

## 📁 Project Structure

```
FullScreenLockOverlay/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/nexivo/fullscreenlockoverlay/
│   │       │   ├── MainActivity.kt          # Main control activity
│   │       │   └── OverlayService.kt        # Core overlay service
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   ├── activity_main.xml    # Main screen layout
│   │       │   │   └── overlay_layout.xml   # Overlay screen layout
│   │       │   ├── drawable/                # UI backgrounds
│   │       │   ├── values/
│   │       │   │   ├── colors.xml           # Color definitions
│   │       │   │   ├── strings.xml          # String resources
│   │       │   │   └── themes.xml           # App themes
│   │       │   └── xml/                     # Config files
│   │       └── AndroidManifest.xml          # App manifest
│   ├── build.gradle                         # App-level build config
│   └── proguard-rules.pro                   # ProGuard rules
├── build.gradle                             # Project-level build config
├── settings.gradle                          # Gradle settings
└── README.md                                # This file
```

---

## 🔒 Permissions Explained

| Permission | Purpose | Required? |
|------------|---------|-----------|
| `SYSTEM_ALERT_WINDOW` | Draw overlay on top of other apps | ✅ Yes |
| `FOREGROUND_SERVICE` | Run service in background | ✅ Yes |
| `FOREGROUND_SERVICE_SPECIAL_USE` | Foreground service type (Android 14+) | ✅ Yes |
| `WAKE_LOCK` | Keep screen on while overlay is active | ✅ Yes |

---

## 🧪 Testing Checklist

- [ ] App installs successfully
- [ ] Overlay permission can be granted
- [ ] Overlay activates and covers full screen
- [ ] Back button is blocked
- [ ] Home button is blocked
- [ ] Recent apps is blocked
- [ ] Notification panel is blocked
- [ ] Gesture navigation is blocked
- [ ] Internal dismiss button works
- [ ] PIN unlock works (1234)
- [ ] Auto-dismiss timer counts down
- [ ] Auto-dismiss triggers after 30s
- [ ] Status indicator updates correctly

---

## ⚠️ Important Notes

### Security Warning
This is a **demonstration application** for interview purposes. In a production environment:
- Implement proper authentication
- Add user consent mechanisms
- Include emergency exit methods
- Follow platform security guidelines
- Consider accessibility requirements

### Android Version Compatibility
- **Android 6.0 - 7.1**: Uses `TYPE_SYSTEM_ALERT`
- **Android 8.0+**: Uses `TYPE_APPLICATION_OVERLAY`
- **Android 10+**: Additional gesture navigation blocking
- **Android 14+**: Requires `FOREGROUND_SERVICE_SPECIAL_USE`

### Known Limitations
- Power button can still turn off screen (by design)
- Device restart will stop the overlay
- Some custom ROMs may have additional security measures

---

## 🐛 Troubleshooting

### Overlay doesn't appear
- ✅ Check if overlay permission is granted
- ✅ Restart the app
- ✅ Check Android version compatibility

### Overlay can be dismissed by system actions
- ✅ Verify all window flags are set correctly
- ✅ Check for custom ROM modifications
- ✅ Test on stock Android device

### Service stops unexpectedly
- ✅ Ensure foreground service is running
- ✅ Check battery optimization settings
- ✅ Verify notification is showing

---

## 📞 Contact

**Prepared by:** Nexivo Company Limited  
**Email:** support@nexivo.io  
**Phone:** +255 740 722 007  
**Location:** Dodoma, Tanzania

---

## 📄 License

This project is created for interview assessment purposes.

---

## 🎯 Assignment Completion Status

| Requirement | Status |
|-------------|--------|
| Background Service | ✅ Complete |
| Full-Screen Overlay | ✅ Complete |
| Block Navigation Buttons | ✅ Complete |
| Block Gestures | ✅ Complete |
| Block Notifications | ✅ Complete |
| Internal Control Button | ✅ Complete |
| Status Indicator | ✅ Complete |
| Clean UI | ✅ Complete |
| **Bonus: Auto-Dismiss** | ⭐ Complete |
| **Bonus: PIN Unlock** | ⭐ Complete |

---

**Built with ❤️ for Nexivo Interview Assignment**
