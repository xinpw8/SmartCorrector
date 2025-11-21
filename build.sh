#!/bin/bash

# Smart Corrector Build Script

echo "================================="
echo "Smart Corrector Build Script"
echo "================================="
echo ""

# Check if ANDROID_HOME is set
if [ -z "$ANDROID_HOME" ]; then
    echo "❌ ERROR: ANDROID_HOME is not set"
    echo "Please set ANDROID_HOME to your Android SDK location"
    echo "Example: export ANDROID_HOME=~/Android/Sdk"
    exit 1
fi

echo "✓ ANDROID_HOME: $ANDROID_HOME"
echo ""

# Check for gradlew
if [ ! -f "./gradlew" ]; then
    echo "⚙️  Gradle wrapper not found, creating..."
    gradle wrapper
fi

# Make gradlew executable
chmod +x ./gradlew

echo "🔨 Building Smart Corrector..."
echo ""

# Build the debug APK
./gradlew assembleDebug

if [ $? -eq 0 ]; then
    echo ""
    echo "================================="
    echo "✅ Build Successful!"
    echo "================================="
    echo ""
    echo "APK Location:"
    echo "  app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    echo "To install on device:"
    echo "  adb install app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    echo "Or use the install script:"
    echo "  ./install.sh"
    echo ""
else
    echo ""
    echo "================================="
    echo "❌ Build Failed"
    echo "================================="
    echo ""
    echo "Check the error messages above for details"
    exit 1
fi
