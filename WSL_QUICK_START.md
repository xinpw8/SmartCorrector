# WSL Quick Start - Smart Corrector

## You're on WSL! Here's What You Need to Know

✅ **Everything works on WSL**
⚠️ **Emulator will be slower** (no hardware acceleration)
⏱️ **Be patient** - boot takes 5-10 minutes

## 3-Step Quick Start

### Step 1: Start Emulator (5-10 min wait)
```bash
cd /home/daa/src/tries/2025-11-16-android-dev
./run-emulator.sh
```

**Output will show:**
```
ℹ️  Detected WSL (Windows Subsystem for Linux)
⚠️  KVM not available in WSL - using software rendering
📱 Emulator starting in background
```

**Don't panic!** Lots of INFO/WARNING messages are normal.

### Step 2: Wait for Boot
Open a **new terminal** and check:
```bash
export PATH="$PATH:$HOME/android-sdk/platform-tools"
watch -n 5 adb devices
```

When you see:
```
emulator-5554    device
```
It's ready! (Press Ctrl+C to exit watch)

### Step 3: Build & Install
```bash
cd /home/daa/src/tries/2025-11-16-android-dev
./build.sh
./install.sh
```

## Where's the Emulator Window?

Look for **"Android Emulator"** window on your **Windows desktop** (not in terminal).
- It should appear automatically via WSLg
- Check Windows taskbar
- Try Alt+Tab

## Configure the App

### Option A: In Emulator UI
1. Find the emulator window on Windows
2. Open "Smart Corrector" app
3. Enter your API key (Anthropic or OpenAI)
4. Tap "Enable Service"
5. Enable in Accessibility Settings

### Option B: Via Command Line
```bash
# Replace YOUR_KEY with your actual API key
adb shell "run-as com.smartcorrector.app sh -c 'cat > /data/data/com.smartcorrector.app/shared_prefs/smart_corrector_prefs.xml' << 'EOF'
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name=\"api_key\">YOUR_KEY_HERE</string>
    <string name=\"api_provider\">Anthropic</string>
    <int name=\"word_threshold\" value=\"3\" />
    <boolean name=\"enabled\" value=\"true\" />
</map>
EOF"

# Restart app
adb shell am force-stop com.smartcorrector.app
adb shell am start -n com.smartcorrector.app/.MainActivity

# Open accessibility settings
adb shell am start -a android.settings.ACCESSIBILITY_SETTINGS
```

## Test It!

```bash
# Open a text app in emulator
adb shell am start -a android.intent.action.EDIT -t text/plain

# Or type in any app in the emulator window
```

## Common Issues

### "Emulator is too slow"
**This is expected on WSL.** Options:
- ✅ Be patient (it works, just slow)
- ✅ Use physical Android device instead
- ✅ Install Android Studio on Windows for faster emulator

### "Can't see emulator window"
```bash
# Make sure you're on WSL2 with WSLg
wsl.exe -l -v

# Should show WSL2, not WSL1
```

### "Emulator stuck at boot"
```bash
# Check if it's actually running
adb devices

# If shows "offline", just wait longer (up to 10 min)
# If still stuck after 10 min, restart:
pkill -f emulator
./run-emulator.sh
```

## Performance Tips

### Speed up UI (disable animations)
```bash
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
```

### Keep emulator running
Don't restart between builds:
```bash
# Just rebuild and reinstall
./build.sh && ./install.sh
```

## Full Details

For complete WSL documentation, see:
- [WSL_SETUP.md](WSL_SETUP.md) - Comprehensive WSL guide
- [LINUX_DEVELOPMENT.md](LINUX_DEVELOPMENT.md) - Development workflow
- [QUICK_REFERENCE.md](QUICK_REFERENCE.md) - Command reference

---

## TL;DR

```bash
# 1. Start emulator (wait 5-10 min)
./run-emulator.sh

# 2. In new terminal, wait for device
export PATH="$PATH:$HOME/android-sdk/platform-tools"
adb wait-for-device

# 3. Build and install
./build.sh && ./install.sh

# 4. Configure in emulator window on Windows desktop

# 5. Test!
```

**It's slow but it works!** Welcome to Android development on WSL! 🎉
