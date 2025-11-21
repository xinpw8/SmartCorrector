# Project Structure - Smart Corrector

```
SmartCorrector/
├── README.md                          # Main documentation
├── QUICKSTART.md                      # 5-minute setup guide
├── TECHNICAL_DETAILS.md               # Architecture and implementation details
├── PROJECT_STRUCTURE.md               # This file
│
├── build.gradle                       # Root build configuration
├── settings.gradle                    # Project settings
├── gradle.properties                  # Gradle properties
├── .gitignore                        # Git ignore rules
│
├── build.sh                          # Build script (creates APK)
├── install.sh                        # Install script (installs to device)
│
└── app/
    ├── build.gradle                  # App module build configuration
    ├── proguard-rules.pro           # ProGuard rules for release builds
    │
    └── src/main/
        ├── AndroidManifest.xml       # App manifest with permissions and components
        │
        ├── java/com/smartcorrector/app/
        │   ├── MainActivity.kt               # Main UI activity
        │   ├── SmartCorrectorService.kt      # Core accessibility service
        │   ├── TextBuffer.kt                 # Text buffering logic
        │   ├── LLMClient.kt                  # API client (OpenAI/Anthropic)
        │   ├── CorrectionEngine.kt           # Correction application logic
        │   └── AppPreferences.kt             # Settings management
        │
        └── res/
            ├── layout/
            │   └── activity_main.xml         # Main activity layout
            │
            ├── values/
            │   ├── strings.xml               # String resources
            │   ├── colors.xml                # Color definitions
            │   └── themes.xml                # App themes
            │
            ├── xml/
            │   └── accessibility_service_config.xml  # Accessibility service config
            │
            └── mipmap-*/                     # App icons (multiple densities)
```

## File Descriptions

### Documentation

| File | Purpose |
|------|---------|
| **README.md** | Complete overview, setup instructions, features, troubleshooting |
| **QUICKSTART.md** | Fast 5-minute setup guide for first-time users |
| **TECHNICAL_DETAILS.md** | Deep dive into architecture, algorithms, and implementation |
| **PROJECT_STRUCTURE.md** | This file - project organization overview |

### Build Scripts

| File | Purpose |
|------|---------|
| **build.sh** | Automated build script to compile APK |
| **install.sh** | Automated install script to deploy to device |

### Configuration Files

| File | Purpose |
|------|---------|
| **build.gradle** (root) | Project-wide Gradle configuration |
| **settings.gradle** | Gradle project settings |
| **gradle.properties** | Gradle runtime properties |
| **app/build.gradle** | App module dependencies and configuration |
| **app/proguard-rules.pro** | Code obfuscation rules for release |

### Android Manifest

| File | Purpose |
|------|---------|
| **AndroidManifest.xml** | Declares app components, permissions, and metadata |

### Kotlin Source Files

| File | Lines | Purpose |
|------|-------|---------|
| **MainActivity.kt** | ~150 | Main UI, settings management, accessibility status |
| **SmartCorrectorService.kt** | ~90 | Accessibility service, event monitoring, coordination |
| **TextBuffer.kt** | ~80 | Word buffering, threshold detection, deletion handling |
| **LLMClient.kt** | ~170 | API integration for OpenAI and Anthropic |
| **CorrectionEngine.kt** | ~140 | Text replacement, cursor management, fallback methods |
| **AppPreferences.kt** | ~50 | SharedPreferences wrapper for settings |

**Total Kotlin Code**: ~680 lines

### XML Resource Files

| File | Purpose |
|------|---------|
| **layout/activity_main.xml** | Main screen UI with settings and controls |
| **values/strings.xml** | All user-facing text (i18n ready) |
| **values/colors.xml** | Color palette definitions |
| **values/themes.xml** | Material Design theme configuration |
| **xml/accessibility_service_config.xml** | Accessibility service capabilities and settings |

## Component Dependencies

```
MainActivity
    └── AppPreferences

SmartCorrectorService
    ├── AppPreferences
    ├── TextBuffer
    ├── LLMClient
    │   └── AppPreferences
    └── CorrectionEngine
        └── LLMClient
```

## Data Flow

```
User Types
    ↓
Android System (Accessibility Event)
    ↓
SmartCorrectorService.onAccessibilityEvent()
    ↓
TextBuffer.addText()
    ↓
[Word threshold reached?]
    ↓ Yes
CorrectionEngine.analyzeAndCorrect()
    ↓
LLMClient.analyzeText()
    ↓
[OpenAI or Anthropic API]
    ↓
CorrectionEngine.performCorrection()
    ↓
Android System (Text Replacement)
    ↓
User Sees Corrected Text
```

## Key Directories

### Source Code
- **app/src/main/java/com/smartcorrector/app/** - All Kotlin source files

### Resources
- **app/src/main/res/layout/** - UI layouts
- **app/src/main/res/values/** - Strings, colors, themes
- **app/src/main/res/xml/** - Service configurations
- **app/src/main/res/mipmap-*/** - App icons for different screen densities

### Build Outputs
- **app/build/outputs/apk/debug/** - Debug APK location
- **app/build/outputs/apk/release/** - Release APK location (when built)

## Build System

The project uses Gradle with the Android Gradle Plugin:

- **Gradle Version**: 8.1.2 (configured in build.gradle)
- **Kotlin Version**: 1.9.20
- **Compile SDK**: 34 (Android 14)
- **Target SDK**: 34
- **Min SDK**: 24 (Android 7.0)

### Key Dependencies

```gradle
// Core Android
androidx.core:core-ktx:1.12.0
androidx.appcompat:appcompat:1.6.1
com.google.android.material:material:1.10.0

// Async
kotlinx-coroutines-android:1.7.3

// Networking
com.squareup.okhttp3:okhttp:4.12.0

// JSON
com.google.gson:gson:2.10.1

// Preferences
androidx.preference:preference-ktx:1.2.1
```

## Development Workflow

1. **Edit Code** - Modify .kt or .xml files
2. **Build** - Run `./build.sh` or `./gradlew assembleDebug`
3. **Install** - Run `./install.sh` or `adb install app/build/outputs/apk/debug/app-debug.apk`
4. **Test** - Use app on device
5. **Debug** - View logs with `adb logcat | grep SmartCorrector`

## Testing Locations

### Unit Tests (to be added)
- **app/src/test/java/** - JUnit tests for business logic

### Instrumented Tests (to be added)
- **app/src/androidTest/java/** - Android instrumented tests

## Release Process (Future)

1. Update version in app/build.gradle
2. Build release APK: `./gradlew assembleRelease`
3. Sign APK with release keystore
4. Test release build thoroughly
5. Upload to Play Store or distribute directly

## Icon Assets

App icons should be placed in:
- **mipmap-mdpi/** - 48x48 px
- **mipmap-hdpi/** - 72x72 px
- **mipmap-xhdpi/** - 96x96 px
- **mipmap-xxhdpi/** - 144x144 px
- **mipmap-xxxhdpi/** - 192x192 px

Currently using default Android launcher icons.

## Adding New Features

### Adding a new API provider:

1. Add to LLMClient.kt:
   - Add new method `analyzeWith[Provider]()`
   - Add request/response data classes
   - Update `analyzeText()` switch statement

2. Update UI in MainActivity.kt:
   - Add provider name to dropdown array

### Adding new settings:

1. Add to AppPreferences.kt:
   - Add property with getter/setter
   - Add SharedPreferences key constant

2. Update activity_main.xml:
   - Add UI control

3. Update MainActivity.kt:
   - Initialize control in `initViews()`
   - Load value in `loadSettings()`
   - Save value in `saveSettings()`

### Modifying correction behavior:

1. **Buffering Logic** → Edit TextBuffer.kt
2. **API Communication** → Edit LLMClient.kt
3. **Text Replacement** → Edit CorrectionEngine.kt
4. **Event Handling** → Edit SmartCorrectorService.kt

## Code Style

- **Language**: Kotlin
- **Style Guide**: Official Kotlin coding conventions
- **Indentation**: 4 spaces
- **Line Length**: 100 characters (soft limit)
- **Naming**: camelCase for variables/functions, PascalCase for classes

## Git Workflow (Recommended)

```bash
# Initialize git repo
cd SmartCorrector
git init
git add .
git commit -m "Initial commit: Smart Corrector prototype"

# Create feature branch
git checkout -b feature/new-feature

# Make changes, commit
git add .
git commit -m "Add new feature"

# Merge back
git checkout main
git merge feature/new-feature
```

## License

MIT License - See README.md for details.

---

For more detailed information:
- **User Guide**: See [README.md](README.md)
- **Quick Setup**: See [QUICKSTART.md](QUICKSTART.md)
- **Technical Deep Dive**: See [TECHNICAL_DETAILS.md](TECHNICAL_DETAILS.md)
