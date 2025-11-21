# Smart Corrector - AI-Powered Android Text Correction

> **Context-aware, system-wide text correction using LLM technology**

## 🚀 Quick Start

You're in the right directory! Everything is ready to go.

### Step 1: Choose Your Path

#### Option A: Have an Android Device
→ See **[QUICKSTART.md](QUICKSTART.md)**

#### Option B: Use Linux Emulator (No Device Needed)
→ See **[LINUX_EMULATOR_SETUP.md](LINUX_EMULATOR_SETUP.md)**

Or just run:
```bash
./setup-emulator.sh
```

#### Option C: Just Want to Understand the Project
→ See **[START_HERE.md](START_HERE.md)**

---

## 📂 Project Location

You are here:
```
/home/daa/src/tries/2025-11-16-android-dev/
```

Everything you need is in this directory:
- ✅ Full Android app source code
- ✅ Build scripts
- ✅ Emulator setup tools
- ✅ Comprehensive documentation

---

## ⚡ Super Quick Start (Linux)

```bash
# One command to set up emulator (first time only, 15-20 min)
./setup-emulator.sh

# Then reload shell and start developing
source ~/.bashrc
./run-emulator.sh     # Start emulator
./build.sh            # Build app
./install.sh          # Install to emulator
```

---

## 📚 Documentation Index

| File | Purpose | When to Read |
|------|---------|--------------|
| **[START_HERE.md](START_HERE.md)** | Navigation hub | First time visitor |
| **[QUICKSTART.md](QUICKSTART.md)** | 5-minute setup | Have Android device |
| **[LINUX_EMULATOR_SETUP.md](LINUX_EMULATOR_SETUP.md)** | Emulator setup | No physical device |
| **[LINUX_DEVELOPMENT.md](LINUX_DEVELOPMENT.md)** | Dev workflow | Daily development |
| **[README.md](README.md)** | Complete guide | Full details |
| **[TECHNICAL_DETAILS.md](TECHNICAL_DETAILS.md)** | Architecture | Understanding code |
| **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** | Overview & stats | Quick overview |
| **[CHECKLIST.md](CHECKLIST.md)** | Setup verification | After setup |

---

## 🎯 What This Is

Smart Corrector is an Android accessibility service that provides **intelligent text correction across all apps** using AI.

### The Problem It Solves
Traditional autocorrect only looks at individual words. If you type multiple errors like:
```
"I wnt too the stor becuase I neded milk"
```

Traditional autocorrect struggles. **Smart Corrector fixes it all:**
```
"I want to the store because I needed milk"
```

### How It Works
1. Monitors your typing using Android Accessibility API
2. Buffers 3 words at a time (configurable)
3. Sends to LLM (OpenAI or Anthropic) for correction
4. Automatically replaces text if errors detected
5. All in < 2 seconds, completely unobtrusive

---

## 🛠️ Technology Stack

- **Language**: Kotlin
- **Platform**: Android 7.0+ (API 24+)
- **APIs**: OpenAI GPT-4o-mini or Anthropic Claude 3.5 Haiku
- **Architecture**: Accessibility Service + Coroutines
- **Build**: Gradle
- **Total Code**: 708 lines of Kotlin

---

## 📋 Project Contents

```
.
├── START_HERE.md                    # Begin here!
├── README.md                        # Full documentation
├── QUICKSTART.md                    # Fast setup guide
├── LINUX_EMULATOR_SETUP.md          # Emulator instructions
├── LINUX_DEVELOPMENT.md             # Development workflow
├── TECHNICAL_DETAILS.md             # Architecture docs
├── PROJECT_SUMMARY.md               # Project overview
├── PROJECT_STRUCTURE.md             # File organization
├── CHECKLIST.md                     # Setup checklist
├── ASCII_DIAGRAM.txt                # Visual diagrams
│
├── setup-emulator.sh                # Automated emulator setup
├── run-emulator.sh                  # Launch emulator
├── build.sh                         # Build APK
├── install.sh                       # Install to device
│
├── build.gradle                     # Root config
├── settings.gradle                  # Gradle settings
├── gradle.properties                # Properties
│
└── app/
    ├── build.gradle                 # App dependencies
    ├── src/main/
    │   ├── AndroidManifest.xml
    │   ├── java/com/smartcorrector/app/
    │   │   ├── MainActivity.kt              # UI & settings
    │   │   ├── SmartCorrectorService.kt     # Core service
    │   │   ├── TextBuffer.kt                # Word buffering
    │   │   ├── LLMClient.kt                 # API client
    │   │   ├── CorrectionEngine.kt          # Text replacement
    │   │   └── AppPreferences.kt            # Settings
    │   └── res/                     # UI resources
    └── proguard-rules.pro
```

---

## 🎓 Learning Path

### Beginner (Just use it)
1. [LINUX_EMULATOR_SETUP.md](LINUX_EMULATOR_SETUP.md) - Set up emulator
2. [QUICKSTART.md](QUICKSTART.md) - Configure and run
3. [CHECKLIST.md](CHECKLIST.md) - Verify everything works

### Intermediate (Understand it)
1. [START_HERE.md](START_HERE.md) - Project overview
2. [README.md](README.md) - Complete documentation
3. [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Statistics
4. [ASCII_DIAGRAM.txt](ASCII_DIAGRAM.txt) - Visual overview

### Advanced (Modify it)
1. [TECHNICAL_DETAILS.md](TECHNICAL_DETAILS.md) - Architecture
2. [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) - Code organization
3. [LINUX_DEVELOPMENT.md](LINUX_DEVELOPMENT.md) - Dev workflow
4. Read the source code

---

## 💰 Cost

Using LLM APIs costs money, but it's minimal:

| Usage | Corrections/Day | Cost/Day |
|-------|-----------------|----------|
| Light | 20 | $0.001 |
| Medium | 100 | $0.02 |
| Heavy | 500 | $0.10 |

Both providers offer free credits to start!

---

## 🔐 Privacy

- ✅ No data logging or storage
- ✅ Text only sent to your chosen LLM provider
- ✅ API keys encrypted locally
- ✅ All communication over HTTPS
- ✅ Minimal permissions (Internet + Accessibility)

---

## ✅ Ready to Start?

Choose your path:

### No Android Device? (Linux Only)
```bash
./setup-emulator.sh    # Run this now!
```
Then see: [LINUX_EMULATOR_SETUP.md](LINUX_EMULATOR_SETUP.md)

### Have Android Device?
See: [QUICKSTART.md](QUICKSTART.md)

### Just Exploring?
See: [START_HERE.md](START_HERE.md)

---

**Happy coding!** 🎉

_All documentation, source code, and build tools are in this directory._
