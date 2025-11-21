# Smart Corrector on WSL (Windows Subsystem for Linux)

## Important: You're Running on WSL

WSL (Windows Subsystem for Linux) doesn't support KVM hardware acceleration, so the Android emulator will run slower than on native Linux. This is a limitation of WSL, not the project.

## Performance Expectations on WSL

### Without Hardware Acceleration:
- ⏱️ **Boot time**: 5-10 minutes (first boot)
- 🐌 **UI responsiveness**: Slow but functional
- ✅ **Usability**: Good enough for development/testing
- 💾 **Memory**: Uses ~1.5GB RAM

### What Works:
✅ Building the app
✅ Installing to emulator
✅ Testing all features
✅ Debugging with adb
✅ Full Android development

### What's Slow:
⏳ Emulator boot time
⏳ UI animations
⏳ App launches

## Quick Start on WSL

### 1. Start Emulator (be patient!)
```bash
cd /home/daa/src/tries/2025-11-16-android-dev
./run-emulator.sh

# This will take 5-10 minutes to boot
# You'll see lots of INFO/WARNING messages - this is normal
```

### 2. Wait for Boot (in another terminal)
```bash
# Check emulator status
export PATH="$PATH:$HOME/android-sdk/platform-tools"
adb devices

# When you see this, it's ready:
# emulator-5554    device
```

### 3. Build and Install
```bash
./build.sh
./install.sh
```

### 4. Configure App
See emulator window on your Windows desktop, or:
```bash
# Set API key via command line
adb shell "run-as com.smartcorrector.app sh -c 'cat > /data/data/com.smartcorrector.app/shared_prefs/smart_corrector_prefs.xml' << 'EOF'
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name=\"api_key\">YOUR_API_KEY_HERE</string>
    <string name=\"api_provider\">Anthropic</string>
    <int name=\"word_threshold\" value=\"3\" />
    <boolean name=\"enabled\" value=\"true\" />
</map>
EOF"

# Restart app
adb shell am force-stop com.smartcorrector.app
adb shell am start -n com.smartcorrector.app/.MainActivity
```

## Viewing the Emulator

The emulator window should appear on your **Windows desktop** (not in WSL terminal).

If you don't see it:
1. Check Windows taskbar
2. Try Alt+Tab to switch windows
3. Look for "Android Emulator" window

## Improving Performance on WSL

### Option 1: Use Android Emulator on Windows
For better performance, you can:
1. Install Android Studio on **Windows** (not WSL)
2. Build the APK in WSL: `./build.sh`
3. Install to Windows emulator: `adb install app/build/outputs/apk/debug/app-debug.apk`

This gives you:
- ✅ Fast emulator (hardware acceleration on Windows)
- ✅ Build tools in WSL (Linux environment)
- ✅ Best of both worlds

### Option 2: Use a Physical Device
1. Enable USB debugging on Android phone
2. Connect via USB
3. Enable USB passthrough in WSL (requires Windows 11)

### Option 3: Be Patient with WSL Emulator
The current setup works, it's just slower. Good for:
- Testing functionality
- Debugging
- Development
- Not time-critical work

## Common WSL Issues

### Emulator won't start
```bash
# Make sure you have enough RAM (at least 4GB free)
# Check WSL memory:
free -h

# If low on memory, close other applications
```

### Can't see emulator window
```bash
# The emulator GUI runs via WSLg (WSL graphics)
# Make sure you're running WSL2 with WSLg support

# Check WSL version:
wsl.exe -l -v

# Should show WSL2, not WSL1
```

### Very slow performance
This is expected on WSL without KVM. Options:
1. Be patient (it works, just slowly)
2. Use Windows Android Studio instead
3. Use a physical device

## WSL-Specific Commands

### Check WSL Version
```bash
# In Windows PowerShell:
wsl.exe -l -v

# Should show WSL2
```

### Allocate More Memory to WSL
Create/edit `.wslconfig` in Windows user folder:
```
# In Windows: C:\Users\YourName\.wslconfig
[wsl2]
memory=8GB
processors=4
```

Then restart WSL:
```powershell
# In Windows PowerShell:
wsl --shutdown
# Then reopen WSL
```

## Recommended Workflow on WSL

### Daily Development:

**Terminal 1: Emulator**
```bash
cd /home/daa/src/tries/2025-11-16-android-dev
./run-emulator.sh
# Wait 5-10 minutes for boot
# Leave this running
```

**Terminal 2: Development**
```bash
cd /home/daa/src/tries/2025-11-16-android-dev

# Make code changes
code app/src/main/java/com/smartcorrector/app/

# Build and install
./build.sh && ./install.sh

# View logs
adb logcat | grep SmartCorrector
```

## Performance Tips

### 1. Keep Emulator Running
Don't restart the emulator between builds - just reinstall:
```bash
./build.sh && ./install.sh
```

### 2. Use Faster Builds
```bash
# Build only what changed
./gradlew assembleDebug

# Skip checks for faster builds (dev only)
./gradlew assembleDebug --offline
```

### 3. Reduce Animations
```bash
# Speed up emulator UI
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
```

## Alternative: Docker Desktop with Android

If you have Docker Desktop on Windows:
```bash
# Use docker-android (not covered in detail here)
# Provides hardware-accelerated Android in Docker
# Requires Docker Desktop with WSL2 backend
```

## Debugging on WSL

### View Logs
```bash
# All logs
adb logcat

# Smart Corrector only
adb logcat | grep SmartCorrector

# Errors only
adb logcat *:E
```

### Check Emulator Status
```bash
adb devices
adb shell getprop sys.boot_completed  # Should return "1"
```

### Screenshots
```bash
adb shell screencap /sdcard/screenshot.png
adb pull /sdcard/screenshot.png ~/screenshot.png
```

## Current Session

You're currently:
1. ✅ On WSL2 (detected)
2. ✅ Emulator script updated for WSL
3. ⏳ Ready to start emulator

### Next Steps:
```bash
# 1. Start emulator (be patient!)
./run-emulator.sh

# 2. Wait for boot (5-10 min)
# Watch for "✓ Emulator ready!"

# 3. Build and install
./build.sh
./install.sh

# 4. Configure and test!
```

## Summary

**WSL works fine for Android development**, just with slower emulator performance. The project is fully functional - you can build, install, debug, and test everything. It's just not as fast as native Linux or Windows with hardware acceleration.

For the best experience:
- ✅ **Build in WSL** (fast)
- ✅ **Emulator on Windows** (fast) - if you want speed
- ✅ **Or just use WSL emulator** (slower but simpler)

---

**You're all set!** The emulator will work on WSL, just give it time to boot.
