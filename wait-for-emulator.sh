#!/bin/bash

# Wait for Android Emulator to Boot

export PATH="$PATH:$HOME/android-sdk/platform-tools"

echo "⏳ Waiting for emulator to boot..."
echo "   This can take 5-10 minutes on WSL (be patient!)"
echo ""

START_TIME=$(date +%s)

# Wait for device to appear
while ! adb devices | grep -q "emulator-5554"; do
    echo "   [$(date +%H:%M:%S)] Waiting for emulator to appear..."
    sleep 5
done

echo "   ✓ Emulator detected! Now waiting for boot to complete..."
echo ""

# Wait for boot to complete
while true; do
    BOOT_STATUS=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')

    if [ "$BOOT_STATUS" = "1" ]; then
        END_TIME=$(date +%s)
        ELAPSED=$((END_TIME - START_TIME))
        MINUTES=$((ELAPSED / 60))
        SECONDS=$((ELAPSED % 60))

        echo ""
        echo "╔════════════════════════════════════════════════╗"
        echo "║          ✅ Emulator Ready!                    ║"
        echo "╚════════════════════════════════════════════════╝"
        echo ""
        echo "Boot time: ${MINUTES}m ${SECONDS}s"
        echo ""
        echo "🎯 Next Steps:"
        echo ""
        echo "   1. Build the app:"
        echo "      ./build.sh"
        echo ""
        echo "   2. Install to emulator:"
        echo "      ./install.sh"
        echo ""
        echo "   3. Look for emulator window on Windows desktop"
        echo ""
        echo "   4. Configure Smart Corrector in the app"
        echo ""
        break
    fi

    CURRENT_TIME=$(date +%s)
    ELAPSED=$((CURRENT_TIME - START_TIME))
    MINUTES=$((ELAPSED / 60))
    SECONDS=$((ELAPSED % 60))

    echo "   [${MINUTES}m ${SECONDS}s] Still booting..."
    sleep 5
done
