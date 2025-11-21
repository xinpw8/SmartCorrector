# Android Studio on Windows - Fast Emulator Setup

This guide shows how to use Android Studio on **Windows** (not WSL) for a much faster emulator experience.

## Why This Is Better

- ✅ **10-20x faster** than WSL emulator
- ✅ Uses Windows Hypervisor Platform (WHPX) for hardware acceleration
- ✅ Smooth UI, quick boot times
- ✅ Full Android Studio IDE features

## Installation Steps

### 1. Download Android Studio

Download from: https://developer.android.com/studio

- Click "Download Android Studio"
- Run the installer
- Accept defaults (includes Android SDK and emulator)

### 2. Enable Windows Hypervisor

**Windows 11/10 Pro:**
1. Open "Turn Windows features on or off"
2. Enable:
   - ✅ Hyper-V
   - ✅ Windows Hypervisor Platform
3. Restart Windows

**Windows Home Edition:**
- WHPX may not be available
- Use a physical device instead

### 3. Create Virtual Device in Android Studio

1. Open Android Studio
2. Click "More Actions" → "Virtual Device Manager"
3. Click "Create Device"
4. Select: Pixel 6 (or any phone)
5. Download system image: **Android 14 (API 34)** - x86_64
6. Click "Next" → "Finish"

### 4. Transfer Your APK to Windows

From WSL, copy the APK to Windows:

```bash
# In WSL terminal
cp app/build/outputs/apk/debug/app-debug.apk /mnt/c/Users/YourUsername/Downloads/
```

Or access it directly from Windows:
```
\\wsl$\Ubuntu\home\daa\src\tries\2025-11-16-android-dev\app\build\outputs\apk\debug\app-debug.apk
```

### 5. Install APK Using Android Studio

**Option A: Drag and Drop**
1. Start the emulator in Android Studio
2. Drag `app-debug.apk` onto the emulator window
3. App installs automatically

**Option B: ADB from Windows**
1. Start emulator in Android Studio
2. Open Command Prompt (Windows):
```cmd
cd C:\Users\YourUsername\AppData\Local\Android\Sdk\platform-tools
adb devices
adb install C:\Users\YourUsername\Downloads\app-debug.apk
```

## Using ADB from Windows

If you want to use `adb` from Windows to access the emulator:

```cmd
# Add to PATH or use full path:
C:\Users\YourUsername\AppData\Local\Android\Sdk\platform-tools\adb.exe devices

# Install APK
adb install path\to\app-debug.apk

# View logs
adb logcat | findstr SmartCorrector

# Open app
adb shell am start -n com.smartcorrector.app/.MainActivity
```

## Building from Windows

You can also build the project directly in Windows:

### Option 1: Keep Building in WSL
- Build in WSL: `./gradlew assembleDebug`
- Copy APK to Windows
- Install on Windows emulator

### Option 2: Clone Project to Windows
```cmd
# In Windows, clone/copy your project
cd C:\Projects
# Copy from \\wsl$\Ubuntu\home\daa\src\tries\2025-11-16-android-dev

# Open in Android Studio
# Build → Generate Signed Bundle / APK
```

## Performance Comparison

| Environment | Boot Time | UI Responsiveness | CPU Usage |
|-------------|-----------|-------------------|-----------|
| **WSL Emulator** | 5-15 min | Extremely slow | 100% |
| **Windows + WHPX** | 30-60 sec | Smooth | 20-30% |
| **Physical Device** | Instant | Native | N/A |

## Recommended Workflow

**Best for you:**

1. **Develop/Build in WSL** (use Linux tools, terminal, etc.)
   ```bash
   cd /home/daa/src/tries/2025-11-16-android-dev
   ./gradlew assembleDebug
   ```

2. **Copy APK to Windows**
   ```bash
   cp app/build/outputs/apk/debug/app-debug.apk /mnt/c/Users/YourUsername/Downloads/
   ```

3. **Test in Windows Android Studio Emulator** (fast!)
   - Start emulator
   - Drag APK onto emulator
   - Test the app

## Alternative: Physical Android Device

**Even better - no emulator needed:**

1. Enable USB debugging on your phone (Settings → Developer Options)
2. Connect via USB
3. In WSL:
   ```bash
   adb devices  # Should see your phone
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

**No rooting required!** USB debugging is a standard feature.

## Quick Reference

### Access WSL files from Windows:
```
\\wsl$\Ubuntu\home\daa\src\tries\2025-11-16-android-dev
```

### Copy APK to Windows:
```bash
# From WSL
cp app/build/outputs/apk/debug/app-debug.apk /mnt/c/Users/YourUsername/Downloads/
```

### Install on Windows emulator:
```cmd
# From Windows Command Prompt
adb install C:\Users\YourUsername\Downloads\app-debug.apk
```

## Summary

You have three options (ranked by speed):

1. **Physical Android phone** - Fastest, instant, no emulator needed
2. **Windows Android Studio** - Fast, hardware accelerated
3. **WSL Emulator** - Very slow, not recommended

The app is already built! You just need a better way to test it.
