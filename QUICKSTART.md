# Quick Start Guide - Smart Corrector

Get up and running with Smart Corrector in 5 minutes!

## Prerequisites

Before you begin, you need:

1. **Android Device** running Android 7.0 (API 24) or higher
2. **API Key** from one of these providers:
   - [OpenAI](https://platform.openai.com/api-keys) - Get API key (free tier available)
   - [Anthropic](https://console.anthropic.com/) - Get API key (free credits available)
3. **Android Studio** or **Android SDK** installed on your computer
4. **USB cable** to connect your device

## Step 1: Get an API Key

### For Anthropic (Recommended for this prototype):
1. Visit https://console.anthropic.com/
2. Sign up for a free account
3. Navigate to API Keys section
4. Click "Create Key"
5. Copy your API key (starts with `sk-ant-...`)

### For OpenAI:
1. Visit https://platform.openai.com/api-keys
2. Sign up or log in
3. Click "Create new secret key"
4. Copy your API key (starts with `sk-...`)

**Important**: Keep your API key secret! Don't share it or commit it to version control.

## Step 2: Build the App

```bash
cd /home/daa/src/tries/2025-11-16-android-dev

# If you have Android SDK set up:
./build.sh

# Or manually:
./gradlew assembleDebug
```

The APK will be created at: `app/build/outputs/apk/debug/app-debug.apk`

## Step 3: Install on Your Device

### Enable Developer Mode on Android:
1. Go to Settings → About Phone
2. Tap "Build Number" 7 times
3. Go back to Settings → System → Developer Options
4. Enable "USB Debugging"

### Connect and Install:
```bash
# Connect your device via USB
# Accept the "Allow USB debugging" prompt on your device

# Install the app
./install.sh

# Or manually:
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Step 4: Configure the App

1. Open "Smart Corrector" on your device
2. Select your API provider:
   - Tap the "API Provider" dropdown
   - Choose "Anthropic" or "OpenAI"
3. Enter your API key:
   - Tap the "API Key" field
   - Paste your API key
4. Adjust settings (optional):
   - Word Threshold: 3 is recommended for balanced performance
5. Tap "Save Settings"

## Step 5: Enable Accessibility Service

1. In the Smart Corrector app, tap "Enable Service"
2. You'll be taken to Accessibility settings
3. Find "Smart Corrector" in the list
4. Tap it
5. Toggle the switch to ON
6. Read the permissions warning and tap "Allow"
7. Return to the Smart Corrector app
8. The status should now show "Service Enabled" in green

## Step 6: Start Using!

1. Open any app with text input (Messages, Notes, Email, etc.)
2. Start typing with intentional errors
3. After 3 words, Smart Corrector will check and fix errors automatically

### Example Test:

Type this in any text field:
```
"I wnt too the stor"
```

After typing the third word ("the"), Smart Corrector will analyze and correct it to:
```
"I want to the store"
```

## Troubleshooting

### "Service Disabled" stays red
- Make sure you enabled the accessibility service
- Try toggling the accessibility service off and on again

### No corrections happening
- Check that "Enable Corrections" toggle is ON in the app
- Verify your API key is correct
- Check internet connection
- View logs: `adb logcat | grep SmartCorrector`

### App crashes
- Check that API key is valid
- Make sure you have internet connectivity
- Try reinstalling the app

### Corrections are slow
- Normal delay is 0.5-2 seconds
- Check your internet speed
- Try reducing word threshold to 2

## Understanding the Behavior

### When Does It Correct?

Smart Corrector analyzes text when you've typed the configured number of words (default: 3). It:

1. **Buffers** your typed words
2. **Sends** them to the LLM when threshold is reached
3. **Receives** corrected text (or "OK" if no errors)
4. **Replaces** the text automatically if corrections are needed

### What Gets Corrected?

- Spelling errors: "teh" → "the"
- Grammar errors: "I has a cat" → "I have a cat"
- Common typos: "wierd" → "weird"
- Context errors: "their happy" → "they're happy"

### What Doesn't Get Corrected?

- Text that's already correct
- Names and proper nouns (usually)
- Intentional slang or abbreviations (if they make sense in context)
- Single words (threshold is 2+)

## Cost Expectations

With default settings (3 word threshold):

- **Light use** (20 corrections/day): < $0.01/day
- **Medium use** (100 corrections/day): ~$0.02-0.05/day
- **Heavy use** (500 corrections/day): ~$0.10-0.25/day

Both OpenAI and Anthropic offer free credits when you sign up!

## Next Steps

Once you're comfortable with basic usage:

1. **Adjust word threshold**: Try different values (2-10) to find what works best for you
2. **Test in different apps**: Messages, Email, Chrome, Notes, etc.
3. **Experiment with both APIs**: See which works better for your use case
4. **Check the logs**: `adb logcat | grep SmartCorrector` to see what's happening
5. **Read the full documentation**: See [README.md](README.md) and [TECHNICAL_DETAILS.md](TECHNICAL_DETAILS.md)

## Tips for Best Results

- **Type naturally**: Don't pause waiting for corrections
- **Multiple errors**: It handles multiple errors in the same phrase
- **Context matters**: The more words in the buffer, the better the context
- **Works everywhere**: Try it in messaging, email, notes, browsers, etc.
- **Toggle off when not needed**: Use the switch to disable for sensitive inputs

## Common Questions

**Q: Does it work offline?**
A: No, it requires internet for API calls. Future versions may support on-device models.

**Q: Is my typing data stored?**
A: No, text is only sent to the LLM API and not stored by the app.

**Q: Can I use my own LLM endpoint?**
A: Not yet, but this is planned for future versions.

**Q: Will it work in password fields?**
A: No, it only monitors editable text fields, not password fields.

**Q: Can I see what it changed?**
A: Check the logs with `adb logcat | grep SmartCorrector` to see before/after.

**Q: How do I uninstall?**
A: Settings → Apps → Smart Corrector → Uninstall (or `adb uninstall com.smartcorrector.app`)

## Getting Help

If you encounter issues:

1. Check the [README.md](README.md) for detailed documentation
2. Review [TECHNICAL_DETAILS.md](TECHNICAL_DETAILS.md) for architecture info
3. View logs: `adb logcat | grep SmartCorrector`
4. Try reinstalling the app
5. Verify your API key is valid and has credits

## Enjoy!

You now have AI-powered text correction working across all your apps. Happy typing!
