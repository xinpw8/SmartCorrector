#!/bin/bash

# Smart Corrector - Android Emulator Setup Script for Linux
# This script automates the installation of Android SDK and creation of an emulator

set -e  # Exit on error

echo "╔════════════════════════════════════════════════════════════════╗"
echo "║        Smart Corrector - Android Emulator Setup               ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
SDK_DIR="$HOME/android-sdk"
AVD_NAME="SmartCorrector_Test"

# Check if running on Linux
if [[ "$OSTYPE" != "linux-gnu"* ]]; then
    echo -e "${RED}❌ This script is for Linux only${NC}"
    exit 1
fi

# Check available memory
TOTAL_MEM=$(free -m | awk '/^Mem:/{print $2}')
if [ "$TOTAL_MEM" -lt 6000 ]; then
    echo -e "${YELLOW}⚠️  Warning: You have less than 6GB RAM. Emulator may be slow.${NC}"
    echo "   Recommended: 8GB+ RAM"
    read -p "   Continue anyway? (y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
fi

# Check CPU virtualization
echo "🔍 Checking CPU virtualization support..."
if ! egrep -q '(vmx|svm)' /proc/cpuinfo; then
    echo -e "${RED}❌ CPU does not support virtualization (VT-x/AMD-V)${NC}"
    echo "   The emulator will be very slow without it."
    read -p "   Continue anyway? (y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
else
    echo -e "${GREEN}✓ CPU supports virtualization${NC}"
fi

# Check for KVM
echo "🔍 Checking KVM..."
if lsmod | grep -q kvm; then
    echo -e "${GREEN}✓ KVM is loaded${NC}"
else
    echo -e "${YELLOW}⚠️  KVM is not loaded. Installing...${NC}"

    # Detect distro and install KVM
    if [ -f /etc/debian_version ]; then
        sudo apt update
        sudo apt install -y qemu-kvm libvirt-daemon-system libvirt-clients bridge-utils cpu-checker
    elif [ -f /etc/fedora-release ]; then
        sudo dnf install -y @virtualization
    elif [ -f /etc/arch-release ]; then
        sudo pacman -S --noconfirm qemu libvirt
    else
        echo -e "${YELLOW}⚠️  Unknown distro. Please install KVM manually.${NC}"
    fi

    # Add user to kvm group
    sudo usermod -aG kvm $USER
    echo -e "${GREEN}✓ KVM installed. You'll need to log out and back in for group changes.${NC}"
fi

# Check if Android SDK already exists
if [ -d "$SDK_DIR" ]; then
    echo -e "${YELLOW}⚠️  Android SDK already exists at $SDK_DIR${NC}"
    read -p "   Use existing SDK? (y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        read -p "   Delete and reinstall? (y/n) " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            rm -rf "$SDK_DIR"
        else
            exit 1
        fi
    fi
fi

# Download and install Android SDK command line tools
if [ ! -d "$SDK_DIR/cmdline-tools" ]; then
    echo ""
    echo "📥 Downloading Android SDK command line tools..."

    mkdir -p "$SDK_DIR"
    cd "$SDK_DIR"

    CMDTOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip"

    if command -v wget &> /dev/null; then
        wget -q --show-progress "$CMDTOOLS_URL" -O cmdtools.zip
    elif command -v curl &> /dev/null; then
        curl -L "$CMDTOOLS_URL" -o cmdtools.zip --progress-bar
    else
        echo -e "${RED}❌ Neither wget nor curl found. Please install one.${NC}"
        exit 1
    fi

    echo "📦 Extracting..."
    unzip -q cmdtools.zip
    rm cmdtools.zip

    mkdir -p cmdline-tools/latest
    mv cmdline-tools/* cmdline-tools/latest/ 2>/dev/null || true

    echo -e "${GREEN}✓ Android SDK command line tools installed${NC}"
fi

# Set environment variables
export ANDROID_HOME="$SDK_DIR"
export PATH="$PATH:$ANDROID_HOME/cmdline-tools/latest/bin"
export PATH="$PATH:$ANDROID_HOME/platform-tools"
export PATH="$PATH:$ANDROID_HOME/emulator"

# Add to bashrc if not already there
if ! grep -q "ANDROID_HOME.*android-sdk" ~/.bashrc; then
    echo ""
    echo "📝 Adding ANDROID_HOME to ~/.bashrc..."
    cat >> ~/.bashrc << EOL

# Android SDK
export ANDROID_HOME=$SDK_DIR
export PATH=\$PATH:\$ANDROID_HOME/cmdline-tools/latest/bin
export PATH=\$PATH:\$ANDROID_HOME/platform-tools
export PATH=\$PATH:\$ANDROID_HOME/emulator
EOL
    echo -e "${GREEN}✓ Environment variables added to ~/.bashrc${NC}"
fi

# Accept licenses
echo ""
echo "📄 Accepting Android SDK licenses..."
yes | sdkmanager --licenses > /dev/null 2>&1

# Install required SDK components
echo ""
echo "📦 Installing Android SDK components..."
echo "   This may take 5-10 minutes..."

sdkmanager --install \
    "platform-tools" \
    "platforms;android-34" \
    "build-tools;34.0.0" \
    "emulator" \
    "system-images;android-34;google_apis;x86_64" \
    > /dev/null 2>&1

echo -e "${GREEN}✓ SDK components installed${NC}"

# Create AVD
echo ""
echo "📱 Creating Android Virtual Device..."

# Check if AVD already exists
if avdmanager list avd | grep -q "$AVD_NAME"; then
    echo -e "${YELLOW}⚠️  AVD '$AVD_NAME' already exists${NC}"
    read -p "   Delete and recreate? (y/n) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        avdmanager delete avd -n "$AVD_NAME"
    else
        echo "   Using existing AVD"
    fi
fi

if ! avdmanager list avd | grep -q "$AVD_NAME"; then
    echo "no" | avdmanager create avd \
        -n "$AVD_NAME" \
        -k "system-images;android-34;google_apis;x86_64" \
        -d "pixel_6" \
        > /dev/null 2>&1

    # Configure AVD with more RAM
    AVD_CONFIG="$HOME/.android/avd/${AVD_NAME}.avd/config.ini"
    if [ -f "$AVD_CONFIG" ]; then
        sed -i 's/hw.ramSize=.*/hw.ramSize=4096/' "$AVD_CONFIG"
        sed -i 's/hw.cpu.ncore=.*/hw.cpu.ncore=4/' "$AVD_CONFIG"
    fi

    echo -e "${GREEN}✓ AVD created: $AVD_NAME${NC}"
fi

# List installed AVDs
echo ""
echo "📱 Available Android Virtual Devices:"
avdmanager list avd | grep "Name:" | sed 's/Name: /  - /'

# Create helper script
echo ""
echo "📝 Creating helper script: run-emulator.sh"

cat > /home/daa/src/tries/2025-11-16-android-dev/run-emulator.sh << 'EOL'
#!/bin/bash

# Smart Corrector - Emulator Launch Script

export ANDROID_HOME="$HOME/android-sdk"
export PATH="$PATH:$ANDROID_HOME/emulator"

AVD_NAME="SmartCorrector_Test"

echo "🚀 Starting Android Emulator: $AVD_NAME"
echo "   (This may take 1-2 minutes on first boot)"
echo ""

$ANDROID_HOME/emulator/emulator \
    -avd "$AVD_NAME" \
    -memory 4096 \
    -cores 4 \
    -gpu host \
    -dns-server 8.8.8.8 \
    -no-snapshot-save &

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
EOL

chmod +x /home/daa/src/tries/2025-11-16-android-dev/run-emulator.sh

echo -e "${GREEN}✓ Helper script created${NC}"

# Summary
echo ""
echo "╔════════════════════════════════════════════════════════════════╗"
echo "║                    Setup Complete! ✅                          ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""
echo "📋 Summary:"
echo "   • Android SDK installed at: $SDK_DIR"
echo "   • AVD created: $AVD_NAME"
echo "   • Environment variables added to ~/.bashrc"
echo ""
echo "🚀 Next Steps:"
echo ""
echo "   1. Reload your shell (or log out/in for KVM):"
echo "      source ~/.bashrc"
echo ""
echo "   2. Start the emulator:"
echo "      cd /home/daa/src/tries/2025-11-16-android-dev"
echo "      ./run-emulator.sh"
echo ""
echo "   3. Build and install Smart Corrector:"
echo "      ./build.sh"
echo "      ./install.sh"
echo ""
echo "   4. Test the app in the emulator!"
echo ""
echo "📖 For detailed instructions, see:"
echo "   LINUX_EMULATOR_SETUP.md"
echo ""

# Check if need to log out for KVM
if groups | grep -q kvm; then
    echo -e "${GREEN}✓ You're already in the kvm group${NC}"
else
    echo -e "${YELLOW}⚠️  IMPORTANT: Log out and back in for KVM group changes to take effect${NC}"
fi

echo ""
echo "Happy testing! 🎉"
