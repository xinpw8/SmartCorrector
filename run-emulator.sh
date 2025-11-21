#!/bin/bash

# Smart Corrector - Emulator Launch Script

export ANDROID_HOME="$HOME/android-sdk"
export PATH="$PATH:$ANDROID_HOME/emulator"

AVD_NAME="SmartCorrector_Test"

echo "🚀 Starting Android Emulator: $AVD_NAME"

# Check if running in WSL
if grep -qi microsoft /proc/version; then
    echo "   ℹ️  Detected WSL (Windows Subsystem for Linux)"
    echo "   ⚠️  KVM not available in WSL - using software rendering"
    ACCEL_FLAGS="-no-accel"
# Check if KVM is accessible
elif [ -w /dev/kvm ]; then
    echo "   ✓ KVM acceleration enabled (fast)"
    ACCEL_FLAGS=""
else
    echo "   ⚠️  Running without KVM (slower - check KVM setup)"
    ACCEL_FLAGS="-no-accel"
fi

echo "   (This may take 1-2 minutes on first boot)"
echo ""

# Adjust memory for WSL
if grep -qi microsoft /proc/version; then
    MEMORY=1536  # Lower memory for WSL
else
    MEMORY=2048
fi

$ANDROID_HOME/emulator/emulator \
    -avd "$AVD_NAME" \
    -memory $MEMORY \
    -cores 2 \
    -gpu swiftshader_indirect \
    -dns-server 8.8.8.8 \
    -no-snapshot-save \
    -no-boot-anim \
    -no-audio \
    $ACCEL_FLAGS &

EMULATOR_PID=$!

echo "📱 Emulator starting in background (PID: $EMULATOR_PID)"
echo "   Waiting for device to boot..."

# Wait for device
export PATH="$PATH:$ANDROID_HOME/platform-tools"
adb wait-for-device

echo "✓ Emulator ready!"
echo ""
echo "To view logs: adb logcat | grep SmartCorrector"
echo "To install app: cd /home/daa/src/tries/2025-11-16-android-dev && ./install.sh"
echo "To stop emulator: adb emu kill"
echo ""
