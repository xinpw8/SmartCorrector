# Developing Smart Corrector on Linux (Without Physical Device)

This guide is specifically for developers working entirely on Linux without access to a physical Android device.

## TL;DR - Get Started in 3 Commands

```bash
cd /home/daa/src/tries/2025-11-16-android-dev
./setup-emulator.sh    # One-time setup (15-20 min)
./run-emulator.sh      # Start emulator
# Then in another terminal:
./build.sh && ./install.sh
```

## Complete Workflow

### 1. Initial Setup (One Time Only)

```bash
# Install Android emulator and SDK
cd /home/daa/src/tries/2025-11-16-android-dev
./setup-emulator.sh
```

This script will:
- Install Android SDK command-line tools
- Set up KVM for acceleration (if available)
- Create an Android Virtual Device (AVD)
- Add environment variables to your `~/.bashrc`
- Create helper scripts

**Time required**: 15-20 minutes (mostly downloading)

After running, **reload your shell**:
```bash
source ~/.bashrc
```

### 2. Daily Development Workflow

#### Start Emulator
```bash
cd /home/daa/src/tries/2025-11-16-android-dev
./run-emulator.sh
```

Wait for emulator to boot (1-2 minutes first time, faster after that).

#### Build and Install App
In a **new terminal**:
```bash
cd /home/daa/src/tries/2025-11-16-android-dev

# Build APK
./build.sh

# Install to emulator
./install.sh
```

#### Configure the App

First time only - set API key using adb:
```bash
# Replace YOUR_API_KEY with your actual key
adb shell "run-as com.smartcorrector.app sh -c 'cat > /data/data/com.smartcorrector.app/shared_prefs/smart_corrector_prefs.xml' << 'EOF'
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name=\"api_key\">YOUR_API_KEY_HERE</string>
    <string name=\"api_provider\">Anthropic</string>
    <int name=\"word_threshold\" value=\"3\" />
    <boolean name=\"enabled\" value=\"true\" />
</map>
EOF"

# Restart app to load settings
adb shell am force-stop com.smartcorrector.app
adb shell am start -n com.smartcorrector.app/.MainActivity
```

Or just type it in the emulator (your keyboard works!).

#### Enable Accessibility Service

```bash
# Open accessibility settings
adb shell am start -a android.settings.ACCESSIBILITY_SETTINGS
```

In the emulator, enable "Smart Corrector".

#### Test the App

Open a text app in the emulator:
```bash
# Option 1: Notes app
adb shell am start -a android.intent.action.EDIT -t text/plain

# Option 2: Open keyboard test
adb shell input text "I wnt too the stor"
```

#### View Logs
```bash
# In another terminal
adb logcat | grep SmartCorrector
```

### 3. Making Changes

Edit code → Build → Install → Test:

```bash
# Edit Kotlin files in your favorite editor
code app/src/main/java/com/smartcorrector/app/

# Quick rebuild and install
./build.sh && ./install.sh

# Restart app to see changes
adb shell am force-stop com.smartcorrector.app
adb shell am start -n com.smartcorrector.app/.MainActivity
```

## Useful Commands

### Emulator Control

```bash
# Start emulator
./run-emulator.sh

# Stop emulator
adb emu kill

# Restart emulator
adb reboot

# Wipe emulator data (fresh start)
~/android-sdk/emulator/emulator -avd SmartCorrector_Test -wipe-data
```

### App Management

```bash
# Install APK
./install.sh

# Uninstall app
adb uninstall com.smartcorrector.app

# Reinstall (clean)
adb uninstall com.smartcorrector.app && ./install.sh

# Open app
adb shell am start -n com.smartcorrector.app/.MainActivity

# Force stop app
adb shell am force-stop com.smartcorrector.app
```

### Debugging

```bash
# View all logs
adb logcat

# View Smart Corrector logs only
adb logcat | grep SmartCorrector

# View errors only
adb logcat | grep -E "(SmartCorrector|ERROR)"

# Save logs to file
adb logcat | grep SmartCorrector > debug.log

# Clear logs
adb logcat -c
```

### Testing Text Input

```bash
# Send text to emulator
adb shell input text "Hello World"

# Send key events
adb shell input keyevent KEYCODE_ENTER

# Open accessibility settings
adb shell am start -a android.settings.ACCESSIBILITY_SETTINGS

# Check if service is running
adb shell dumpsys accessibility | grep -A 20 SmartCorrector
```

### Screenshots & Recording

```bash
# Take screenshot
adb shell screencap /sdcard/screenshot.png
adb pull /sdcard/screenshot.png

# Record video (stop with Ctrl+C)
adb shell screenrecord /sdcard/demo.mp4
adb pull /sdcard/demo.mp4
```

## Project Structure for Development

```
SmartCorrector/
├── app/src/main/java/com/smartcorrector/app/
│   ├── MainActivity.kt              # Edit UI and settings
│   ├── SmartCorrectorService.kt     # Edit core service logic
│   ├── TextBuffer.kt                # Edit buffering logic
│   ├── LLMClient.kt                 # Edit API integration
│   ├── CorrectionEngine.kt          # Edit correction logic
│   └── AppPreferences.kt            # Edit settings
│
├── app/src/main/res/
│   ├── layout/activity_main.xml     # Edit UI layout
│   ├── values/strings.xml           # Edit text strings
│   └── xml/accessibility_service_config.xml
│
├── build.sh                # Run to build APK
├── install.sh              # Run to install APK
├── run-emulator.sh         # Run to start emulator
└── setup-emulator.sh       # Run once to set up
```

## IDE Setup

### Option 1: Android Studio (Recommended)

```bash
# Download and install Android Studio
# https://developer.android.com/studio

# Open project
android-studio /home/daa/src/tries/2025-11-16-android-dev
```

Android Studio provides:
- Code completion
- Debugging
- Built-in emulator manager
- Layout editor
- APK analyzer

### Option 2: VS Code

```bash
# Install VS Code
# Install extensions:
code --install-extension vscjava.vscode-java-pack
code --install-extension mathiasfrohlich.Kotlin

# Open project
code /home/daa/src/tries/2025-11-16-android-dev
```

Use terminal for building:
```bash
./build.sh
```

### Option 3: Command Line + Any Editor

```bash
# Use your favorite editor
vim app/src/main/java/com/smartcorrector/app/MainActivity.kt
# or
nano app/src/main/java/com/smartcorrector/app/MainActivity.kt

# Build from command line
./build.sh
```

## Development Tips

### Fast Iteration

1. **Keep emulator running** - Don't restart between builds
2. **Use force-stop + restart** instead of reinstalling:
   ```bash
   ./build.sh && ./install.sh && \
   adb shell am force-stop com.smartcorrector.app && \
   adb shell am start -n com.smartcorrector.app/.MainActivity
   ```

3. **Watch logs in separate terminal**:
   ```bash
   adb logcat | grep SmartCorrector
   ```

### Testing Different Scenarios

```bash
# Test with different word thresholds
adb shell am broadcast -a android.intent.action.BOOT_COMPLETED

# Test network failures (turn off emulator network)
adb shell svc wifi disable
adb shell svc wifi enable

# Test with different API providers
# Edit preferences and restart app
```

### Debugging Accessibility Service

```bash
# Check if service is enabled
adb shell settings get secure enabled_accessibility_services

# List all accessibility services
adb shell dumpsys accessibility

# Force restart accessibility
adb shell settings put secure accessibility_enabled 0
adb shell settings put secure accessibility_enabled 1
```

## Performance Optimization

### Make Emulator Faster

```bash
# Use these flags when starting emulator
~/android-sdk/emulator/emulator \
  -avd SmartCorrector_Test \
  -memory 4096 \
  -cores 4 \
  -gpu host \
  -no-snapshot-save

# Disable animations in emulator
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
```

### Clean Builds

```bash
# Clean project
./gradlew clean

# Clean and rebuild
./gradlew clean assembleDebug
```

## Troubleshooting

### Emulator won't start
```bash
# Check KVM
ls -l /dev/kvm
# Should show: crw-rw---- 1 root kvm

# If permission denied:
sudo usermod -aG kvm $USER
# Then log out and back in

# Try without acceleration (slow but works)
~/android-sdk/emulator/emulator -avd SmartCorrector_Test -no-accel
```

### ADB not finding emulator
```bash
# Restart ADB
adb kill-server
adb start-server
adb devices
```

### Build fails
```bash
# Check ANDROID_HOME
echo $ANDROID_HOME
# Should be: /home/daa/android-sdk or ~/Android/Sdk

# If not set:
export ANDROID_HOME=~/android-sdk
source ~/.bashrc

# Clean and rebuild
./gradlew clean assembleDebug
```

### App crashes
```bash
# View crash logs
adb logcat | grep -E "(AndroidRuntime|FATAL)"

# Check for null API key
adb logcat | grep SmartCorrector | grep -i error
```

## Common Development Tasks

### Add a New Feature

1. Edit Kotlin files
2. Build: `./build.sh`
3. Install: `./install.sh`
4. Test in emulator
5. Check logs: `adb logcat | grep SmartCorrector`

### Modify UI

1. Edit `app/src/main/res/layout/activity_main.xml`
2. Edit `app/src/main/res/values/strings.xml`
3. Rebuild and install
4. See changes immediately

### Debug API Calls

```bash
# Watch network logs
adb logcat | grep -E "(SmartCorrector|OkHttp)"

# Add more logging to LLMClient.kt:
Log.d(TAG, "API Request: $requestBody")
Log.d(TAG, "API Response: $responseBody")
```

### Test Different Android Versions

Create additional AVDs:
```bash
# Android 10 (API 29)
avdmanager create avd -n "Test_API29" -k "system-images;android-29;google_apis;x86_64" -d "pixel_6"

# Android 12 (API 31)
avdmanager create avd -n "Test_API31" -k "system-images;android-31;google_apis;x86_64" -d "pixel_6"

# Start specific AVD
~/android-sdk/emulator/emulator -avd Test_API29
```

## Next Steps

1. **Set up emulator**: `./setup-emulator.sh`
2. **Start developing**: Edit code, build, test
3. **Read code**: Understand the architecture
4. **Add features**: Extend functionality
5. **Optimize**: Improve performance

## Resources

- **Detailed Setup**: [LINUX_EMULATOR_SETUP.md](LINUX_EMULATOR_SETUP.md)
- **Architecture**: [TECHNICAL_DETAILS.md](TECHNICAL_DETAILS.md)
- **User Guide**: [README.md](README.md)
- **Android Docs**: https://developer.android.com/studio/run/emulator-commandline

---

**You're all set to develop Smart Corrector on Linux without a physical device!**
