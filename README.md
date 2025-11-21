# Smart Corrector - AI-Powered Text Correction for Android

An intelligent Android accessibility service that automatically corrects text across all apps using LLM technology. Unlike traditional autocorrect, Smart Corrector analyzes multiple words together to understand context and make better corrections.

## Features

- **System-wide correction**: Works in any app with text input
- **Context-aware**: Analyzes multiple words together using AI
- **Unobtrusive**: Corrections happen automatically without interrupting your flow
- **Flexible**: Supports both OpenAI and Anthropic APIs
- **Configurable**: Adjust word threshold to balance accuracy and speed

## How It Works

1. **Monitoring**: Uses Android Accessibility Service to monitor text input across all apps
2. **Buffering**: Collects words as you type (default: 3 words)
3. **Analysis**: Sends buffered text to an LLM for correction
4. **Correction**: Automatically replaces text if errors are detected

## Setup Instructions

### Prerequisites

- Android device running Android 7.0 (API 24) or higher
- API key from either:
  - OpenAI (https://platform.openai.com/api-keys)
  - Anthropic (https://console.anthropic.com/)

### Installation

1. **Build the APK**:
   ```bash
   cd SmartCorrector
   ./gradlew assembleDebug
   ```

2. **Install on your device**:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

3. **Configure the app**:
   - Open Smart Corrector app
   - Select your API provider (OpenAI or Anthropic)
   - Enter your API key
   - Adjust word threshold if desired (2-10 words)
   - Tap "Save Settings"

4. **Enable Accessibility Service**:
   - Tap "Enable Service" button
   - Find "Smart Corrector" in the accessibility settings
   - Toggle it on
   - Grant permissions when prompted

5. **Start typing**:
   - Open any app (Messages, Email, Notes, etc.)
   - Start typing - corrections will happen automatically!

## Configuration

### API Providers

- **Anthropic** (Default): Uses Claude 3.5 Haiku for fast, accurate corrections
- **OpenAI**: Uses GPT-4o-mini for corrections

### Word Threshold

Controls how many words to collect before checking for corrections:
- **Lower (2-3)**: More frequent checks, may interrupt flow more
- **Higher (5-10)**: Less frequent checks, better context understanding

### Enable/Disable

Use the toggle switch in the app to temporarily disable corrections without turning off the accessibility service.

## How Corrections Work

The app uses a sophisticated correction engine:

1. **Text Buffer**: Accumulates words as you type
2. **Trigger**: When threshold is reached, text is sent to LLM
3. **Smart Analysis**: LLM checks if text makes sense and suggests corrections
4. **Seamless Replacement**: Original text is replaced with corrected version
5. **Cursor Management**: Cursor is positioned correctly after correction

### Correction Methods

The app tries two methods for applying corrections:

1. **Direct API** (Primary): Uses Android's `ACTION_SET_TEXT`
2. **Clipboard** (Fallback): Uses selection + paste for apps that don't support direct text setting

## Privacy & Security

- **Local Processing**: All text monitoring happens on-device
- **API Calls Only**: Text is only sent to your chosen LLM provider
- **No Storage**: Typed text is not stored or logged by the app
- **API Key Security**: Stored locally in app preferences

## Limitations

- Requires internet connection for LLM API calls
- Small delay between typing and correction (typically < 1 second)
- API costs apply (both providers offer generous free tiers)
- Some apps may not support automatic text replacement

## Troubleshooting

### Service not working
- Ensure accessibility service is enabled in Settings
- Check that "Enable Corrections" toggle is on
- Verify API key is entered correctly

### Corrections not appearing
- Try increasing word threshold to 2-3 for more frequent checks
- Check internet connection
- View logs: `adb logcat | grep SmartCorrector`

### App crashes
- Check API key is valid
- Ensure you have internet connectivity
- Review logs for specific errors

## Development

Built with:
- Kotlin
- Android Accessibility Service API
- OkHttp for HTTP requests
- Gson for JSON parsing
- Material Design Components

### Project Structure

```
app/src/main/java/com/smartcorrector/app/
├── MainActivity.kt           # UI and settings
├── SmartCorrectorService.kt  # Accessibility service
├── TextBuffer.kt             # Word buffering logic
├── LLMClient.kt             # API client for OpenAI/Anthropic
├── CorrectionEngine.kt      # Correction application logic
└── AppPreferences.kt        # Settings management
```

## API Costs

Both providers offer free tiers suitable for testing:

- **OpenAI GPT-4o-mini**: ~$0.000150 per 1K input tokens
- **Anthropic Claude 3.5 Haiku**: ~$0.001 per 1K input tokens

Typical correction (3 words) uses ~50 tokens, so costs are minimal for normal use.

## Future Enhancements

- [ ] Offline mode with on-device models
- [ ] Learning from user corrections
- [ ] Custom dictionary/vocabulary
- [ ] Per-app settings
- [ ] Correction history
- [ ] Multiple language support
- [ ] Gesture-based undo

## License

MIT License - feel free to modify and use for your own projects!

## Credits

Created as a prototype for intelligent, unobtrusive text correction on Android devices.
