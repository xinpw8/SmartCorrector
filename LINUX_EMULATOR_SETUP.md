# Android Emulator Setup for Linux

This guide will help you set up an Android emulator on Linux so you can develop and test Smart Corrector without a physical device.

## Prerequisites

- Linux system (tested on Ubuntu/Debian, but works on most distros)
- At least 8GB RAM (16GB recommended)
- 20GB free disk space
- CPU with virtualization support (Intel VT-x or AMD-V)

## Option 1: Android Studio (Recommended - Full IDE)

### Install Android Studio

#### Ubuntu/Debian:
```bash
# Download Android Studio
wget https://redirector.gvt1.com/edgedl/android/studio/ide-zips/2023.1.1.28/android-studio-2023.1.1.28-linux.tar.gz

# Extract
tar -xzf android-studio-*.tar.gz

# Move to /opt (optional)
sudo mv android-studio /opt/

# Run Android Studio
/opt/android-studio/bin/studio.sh
```

#### Arch Linux:
```bash
yay -S android-studio
```

#### Fedora:
```bash
sudo dnf install android-studio
```

### Initial Setup

1. **Launch Android Studio**
2. **Complete Setup Wizard**:
   - Choose "Standard" installation
   - Accept licenses
   - Download SDK components (this takes ~10-15 minutes)

3. **Configure SDK**:
   - Go to: Tools → SDK Manager
   - SDK Platforms tab: Install "Android 14.0 (API 34)"
   - SDK Tools tab: Ensure these are installed:
     - Android SDK Build-Tools 34
     - Android Emulator
     - Android SDK Platform-Tools
     - Intel x86 Emulator Accelerator (HAXM) or KVM

### Create Virtual Device

1. **Open AVD Manager**:
   - Tools → Device Manager
   - Or click the phone icon in toolbar

2. **Create Device**:
   - Click "+ Create Device"
   - Select device: **Pixel 6** (or any phone with API 30+)
   - Click "Next"

3. **Select System Image**:
   - Click "Download" next to **Android 14.0 (API 34)**
   - Or select **Android 10.0 (API 29)** for lower system requirements
   - Choose **x86_64** image (faster on Linux)
   - Click "Next"

4. **Configure AVD**:
   - Name: "Smart Corrector Test Device"
   - Graphics: "Hardware - GLES 2.0"
   - Click "Show Advanced Settings":
     - RAM: 4096 MB (or more if available)
     - Internal Storage: 4096 MB
     - SD Card: 512 MB
   - Click "Finish"

### Launch Emulator

```bash
# From Android Studio: Click the play button next to your AVD

# Or from command line:
~/Android/Sdk/emulator/emulator -avd "Smart_Corrector_Test_Device"
```

## Option 2: Command Line Only (Lightweight)

If you don't want the full Android Studio IDE:

### Install SDK Command Line Tools

```bash
# Create directory
mkdir -p ~/android-sdk
cd ~/android-sdk

# Download command line tools
wget https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip

# Extract
unzip commandlinetools-linux-*.zip
mkdir -p cmdline-tools/latest
mv cmdline-tools/* cmdline-tools/latest/ 2>/dev/null || true

# Set environment variables (add to ~/.bashrc)
export ANDROID_HOME=~/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/emulator

# Reload shell
source ~/.bashrc
```

### Install Required Components

```bash
# Accept licenses
sdkmanager --licenses

# Install required packages
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
sdkmanager "emulator" "system-images;android-34;google_apis;x86_64"

# Verify installation
sdkmanager --list_installed
```

### Create AVD (Command Line)

```bash
# Create AVD
avdmanager create avd \
  -n "SmartCorrector_Test" \
  -k "system-images;android-34;google_apis;x86_64" \
  -d "pixel_6"

# List AVDs to verify
avdmanager list avd
```

### Launch Emulator

```bash
# Start emulator
emulator -avd SmartCorrector_Test

# Or with specific settings
emulator -avd SmartCorrector_Test \
  -memory 4096 \
  -cores 4 \
  -gpu host
```

## Enable KVM Acceleration (Important for Performance)

KVM makes the emulator run much faster on Linux.

### Check KVM Support

```bash
# Check if CPU supports virtualization
egrep -c '(vmx|svm)' /proc/cpuinfo
# Should return a number > 0

# Check if KVM is loaded
lsmod | grep kvm
```

### Install KVM

#### Ubuntu/Debian:
```bash
sudo apt update
sudo apt install qemu-kvm libvirt-daemon-system libvirt-clients bridge-utils

# Add yourself to kvm group
sudo usermod -aG kvm $USER

# Log out and back in for group changes to take effect
```

#### Arch Linux:
```bash
sudo pacman -S qemu libvirt

sudo usermod -aG kvm $USER
```

#### Fedora:
```bash
sudo dnf install @virtualization

sudo usermod -aG kvm $USER
```

### Verify KVM

```bash
# Check KVM device
ls -l /dev/kvm

# Should show:
# crw-rw---- 1 root kvm ... /dev/kvm

# Test with emulator
emulator -accel-check
# Should say: "KVM (Linux Virtualization API) is installed and usable"
```

## Building and Installing Smart Corrector

### Set ANDROID_HOME

```bash
# For Android Studio installation:
export ANDROID_HOME=~/Android/Sdk

# For command-line tools:
export ANDROID_HOME=~/android-sdk

# Add to ~/.bashrc to make permanent:
echo 'export ANDROID_HOME=~/Android/Sdk' >> ~/.bashrc
source ~/.bashrc
```

### Build the APK

```bash
cd /home/daa/src/tries/2025-11-16-android-dev

# Make sure build script is executable
chmod +x build.sh

# Build
./build.sh
```

### Start Emulator

```bash
# List available AVDs
emulator -list-avds

# Start your AVD
emulator -avd SmartCorrector_Test &

# Wait for emulator to boot (can take 1-2 minutes first time)
```

### Install APK

```bash
# Wait for device to be ready
adb wait-for-device

# Check device is connected
adb devices
# Should show: emulator-5554    device

# Install APK
adb install app/build/outputs/apk/debug/app-debug.apk

# Or use the install script
./install.sh
```

## Testing Smart Corrector on Emulator

### 1. Launch Smart Corrector

```bash
# Open app
adb shell am start -n com.smartcorrector.app/.MainActivity
```

### 2. Configure Settings

Since you can't easily type an API key on the emulator, you can:

**Option A: Use adb to set preferences**
```bash
# This will set the API key programmatically
adb shell "run-as com.smartcorrector.app sh -c 'cat > /data/data/com.smartcorrector.app/shared_prefs/smart_corrector_prefs.xml' << 'EOF'
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="api_key">YOUR_API_KEY_HERE</string>
    <string name="api_provider">Anthropic</string>
    <int name="word_threshold" value="3" />
    <boolean name="enabled" value="true" />
</map>
EOF"

# Restart app to reload preferences
adb shell am force-stop com.smartcorrector.app
adb shell am start -n com.smartcorrector.app/.MainActivity
```

**Option B: Type in emulator**
- Click on the API key field in the emulator
- Your computer keyboard will work
- Paste works with Ctrl+V

### 3. Enable Accessibility Service

```bash
# Open accessibility settings directly
adb shell am start -a android.settings.ACCESSIBILITY_SETTINGS

# Or from the app: tap "Enable Service" button
```

Enable "Smart Corrector" in the accessibility settings.

### 4. Test Typing

Open any app on the emulator:

```bash
# Open Messages (or use Notes app)
adb shell am start -a android.intent.action.MAIN -n com.google.android.apps.messaging/.ui.ConversationListActivity

# Or open a simple text editor
adb shell am start -a android.intent.action.EDIT -t text/plain
```

Type with intentional errors to test corrections!

## Useful Emulator Commands

### Start emulator with specific options:
```bash
# With more memory
emulator -avd SmartCorrector_Test -memory 4096

# With more CPU cores
emulator -avd SmartCorrector_Test -cores 4

# Wipe data (fresh start)
emulator -avd SmartCorrector_Test -wipe-data

# With DNS (if network issues)
emulator -avd SmartCorrector_Test -dns-server 8.8.8.8

# Cold boot (slower but more realistic)
emulator -avd SmartCorrector_Test -no-snapshot-load
```

### Control emulator:
```bash
# Take screenshot
adb shell screencap /sdcard/screenshot.png
adb pull /sdcard/screenshot.png

# Record video
adb shell screenrecord /sdcard/demo.mp4
# Stop with Ctrl+C
adb pull /sdcard/demo.mp4

# Send text to emulator
adb shell input text "Hello World"

# Simulate key press
adb shell input keyevent KEYCODE_ENTER

# Restart emulator
adb reboot
```

## Debugging

### View Logs

```bash
# View all Smart Corrector logs
adb logcat | grep SmartCorrector

# View only errors
adb logcat | grep -E "(SmartCorrector|ERROR)"

# Save logs to file
adb logcat | grep SmartCorrector > corrector_logs.txt

# Clear logs
adb logcat -c
```

### Check if Service is Running

```bash
# Check accessibility services
adb shell dumpsys accessibility | grep -A 20 SmartCorrector

# Check if app is running
adb shell ps | grep smartcorrector
```

### Reinstall App

```bash
# Uninstall
adb uninstall com.smartcorrector.app

# Rebuild and install
./build.sh && ./install.sh
```

## Performance Tips

### 1. Enable Hardware Acceleration
```bash
# Check that KVM is active
emulator -accel-check

# Use GPU hardware rendering
emulator -avd SmartCorrector_Test -gpu host
```

### 2. Allocate Enough Resources
```bash
# Edit AVD config
nano ~/.android/avd/SmartCorrector_Test.avd/config.ini

# Recommended settings:
# hw.ramSize=4096
# hw.cpu.ncore=4
# disk.dataPartition.size=6G
```

### 3. Disable Animations (Faster UI)
```bash
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
```

## Troubleshooting

### Emulator won't start
```bash
# Check KVM permissions
ls -l /dev/kvm

# If permission denied, add yourself to kvm group
sudo usermod -aG kvm $USER
# Then log out and back in

# Try without KVM (slower)
emulator -avd SmartCorrector_Test -no-accel
```

### "ANDROID_HOME not set"
```bash
# Set it
export ANDROID_HOME=~/Android/Sdk  # or ~/android-sdk

# Make permanent
echo 'export ANDROID_HOME=~/Android/Sdk' >> ~/.bashrc
source ~/.bashrc
```

### ADB not finding device
```bash
# Kill and restart adb server
adb kill-server
adb start-server

# Wait for device
adb wait-for-device

# List devices
adb devices
```

### Emulator is slow
```bash
# Make sure KVM is enabled
emulator -accel-check

# Use x86_64 image (not ARM)
# Increase RAM and cores
emulator -avd SmartCorrector_Test -memory 4096 -cores 4 -gpu host
```

### Network not working in emulator
```bash
# Restart with DNS
emulator -avd SmartCorrector_Test -dns-server 8.8.8.8

# Or set DNS in emulator settings:
adb shell settings put global default_dns_server 8.8.8.8
```

## Alternative: Use Genymotion (Faster, but requires registration)

Genymotion is a commercial Android emulator that's faster than the stock emulator.

```bash
# Download from https://www.genymotion.com/
# Free for personal use

# Install
chmod +x genymotion-*-linux_x64.bin
./genymotion-*-linux_x64.bin

# Launch
~/genymotion/genymotion
```

## Emulator Keyboard Shortcuts

- **Ctrl+M**: Main menu
- **Ctrl+H**: Home button
- **Ctrl+B**: Back button
- **Ctrl+P**: Power button
- **Ctrl+K**: Toggle keyboard
- **Ctrl+F11**: Rotate left
- **Ctrl+F12**: Rotate right

## Quick Reference Script

Save this as `run-emulator.sh`:

```bash
#!/bin/bash

# Set ANDROID_HOME
export ANDROID_HOME=~/Android/Sdk

# Start emulator
echo "Starting emulator..."
$ANDROID_HOME/emulator/emulator \
  -avd SmartCorrector_Test \
  -memory 4096 \
  -cores 4 \
  -gpu host \
  -dns-server 8.8.8.8 &

# Wait for device
echo "Waiting for device..."
adb wait-for-device

# Show logs
echo "Emulator ready! Showing logs..."
adb logcat | grep SmartCorrector
```

Make it executable:
```bash
chmod +x run-emulator.sh
./run-emulator.sh
```

## Next Steps

1. **Install Android Studio** or **SDK Command Line Tools**
2. **Enable KVM** for acceleration
3. **Create an AVD** (virtual device)
4. **Build Smart Corrector**: `./build.sh`
5. **Start emulator**: `emulator -avd SmartCorrector_Test`
6. **Install app**: `./install.sh`
7. **Test!**

For detailed app usage, see [QUICKSTART.md](QUICKSTART.md).

---

**You're now ready to develop and test Smart Corrector entirely on Linux!**
