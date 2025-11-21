# Smart Corrector - Quick Reference

## Current Status

✅ **Emulator is starting** (takes 3-5 min without KVM acceleration)
⚠️ **KVM not accessible** - You need to log out and back in for KVM group membership

## Important: Enable KVM for Speed

The emulator is currently running **without hardware acceleration**, which is very slow.

### To Enable KVM (makes emulator 10x faster):

```bash
# Check current groups
groups

# You should see 'kvm' in the list
# If NOT, you need to log out and back in

# After logging back in, verify:
ls -l /dev/kvm
# Should show: crw-rw---- 1 root kvm

# Then restart emulator - it will be MUCH faster!
```

**RECOMMENDATION**: Log out and back in now, then restart emulator.

## Quick Commands

### Emulator Control
```bash
# Start emulator
./run-emulator.sh

# Check if emulator is running
adb devices

# Stop emulator
adb emu kill

# Or force kill
pkill -f emulator
```

### Build & Install
```bash
# Build APK
./build.sh

# Install to emulator
./install.sh

# Build + Install (one command)
./build.sh && ./install.sh
```

### Debugging
```bash
# View all logs
adb logcat

# View Smart Corrector logs only
adb logcat | grep SmartCorrector

# View errors
adb logcat *:E

# Clear logs
adb logcat -c
```

### App Control
```bash
# Open Smart Corrector
adb shell am start -n com.smartcorrector.app/.MainActivity

# Force stop app
adb shell am force-stop com.smartcorrector.app

# Uninstall app
adb uninstall com.smartcorrector.app

# Open accessibility settings
adb shell am start -a android.settings.ACCESSIBILITY_SETTINGS
```

### Set API Key Programmatically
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

# Restart app
adb shell am force-stop com.smartcorrector.app
adb shell am start -n com.smartcorrector.app/.MainActivity
```

## Testing

### Open a text app to test:
```bash
# Simple text editor
adb shell input text "I wnt too the stor"

# Or manually type in any app in the emulator
```

## Current Session

### What's Happening Now:
1. Emulator is booting (without KVM - slow, 3-5 minutes)
2. Once booted, you can install the app
3. Configure API key
4. Enable accessibility service
5. Test!

### Recommended Next Steps:
1. **Let emulator finish booting** (be patient, 3-5 min)
2. **Build the app**: `./build.sh`
3. **Install**: `./install.sh`
4. **Configure in emulator UI**
5. **For faster emulator**: Log out and back in (enables KVM)

## Troubleshooting

### Emulator stuck/slow
- **Running without KVM** - this is expected
- **Solution**: Log out and back in to enable KVM
- **Temporary**: Just be patient, it will boot eventually

### Can't see emulator window
- Emulator should show a phone interface
- If not visible, check display settings
- Try: `export DISPLAY=:0` before running emulator

### ADB not finding device
```bash
# Restart ADB
adb kill-server
adb start-server
adb devices
```

### Build fails
```bash
# Make sure ANDROID_HOME is set
echo $ANDROID_HOME

# Should show: /home/daa/android-sdk
# If not:
export ANDROID_HOME=~/android-sdk
```

## Performance Expectations

### Without KVM (current):
- Boot time: 3-5 minutes
- UI response: Sluggish
- Usable but slow

### With KVM (after login):
- Boot time: 30-60 seconds
- UI response: Smooth
- Near-native speed

## Next Step Summary

**Right Now:**
```bash
# Wait for emulator to boot (check with):
adb devices

# When you see "emulator-5554 device", it's ready!
```

**Then:**
```bash
./build.sh
./install.sh
# Configure in emulator
# Test!
```

**For Better Performance:**
```bash
# 1. Stop emulator
adb emu kill

# 2. Log out and back in (enables KVM)
logout

# 3. After login, start emulator again
cd /home/daa/src/tries/2025-11-16-android-dev
./run-emulator.sh
# Now it will be MUCH faster!
```

---

**Current Status**: Emulator booting... Please wait 3-5 minutes.

Check status: `adb devices`
When you see `emulator-5554  device`, you're ready!
