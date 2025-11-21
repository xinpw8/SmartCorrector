#!/bin/bash

# Smart Corrector Install Script

echo "================================="
echo "Smart Corrector Install Script"
echo "================================="
echo ""

APK_PATH="app/build/outputs/apk/debug/app-debug.apk"

# Check if APK exists
if [ ! -f "$APK_PATH" ]; then
    echo "❌ APK not found at $APK_PATH"
    echo ""
    echo "Please build the app first:"
    echo "  ./build.sh"
    exit 1
fi

# Check if device is connected
echo "🔍 Checking for connected devices..."
DEVICES=$(adb devices | grep -v "List" | grep "device$" | wc -l)

if [ $DEVICES -eq 0 ]; then
    echo "❌ No Android device found"
    echo ""
    echo "Please:"
    echo "  1. Connect your Android device via USB"
    echo "  2. Enable USB debugging in Developer Options"
    echo "  3. Authorize the computer on your device"
    exit 1
fi

echo "✓ Found $DEVICES device(s)"
echo ""

# Install APK
echo "📱 Installing Smart Corrector..."
adb install -r "$APK_PATH"

if [ $? -eq 0 ]; then
    echo ""
    echo "================================="
    echo "✅ Installation Successful!"
    echo "================================="
    echo ""
    echo "Next steps:"
    echo "  1. Open Smart Corrector on your device"
    echo "  2. Enter your API key (OpenAI or Anthropic)"
    echo "  3. Tap 'Enable Service' and enable accessibility"
    echo "  4. Start typing in any app!"
    echo ""
    echo "To view logs:"
    echo "  adb logcat | grep SmartCorrector"
    echo ""
else
    echo ""
    echo "❌ Installation failed"
    echo ""
    echo "Try uninstalling the old version first:"
    echo "  adb uninstall com.smartcorrector.app"
    exit 1
fi
