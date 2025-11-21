# Smart Corrector Setup Checklist

Use this checklist to ensure you've completed all steps correctly.

## Pre-Installation

### 1. Get an API Key
- [ ] Created account with OpenAI OR Anthropic
- [ ] Generated API key
- [ ] Copied API key to safe location
- [ ] Verified key starts with `sk-` (OpenAI) or `sk-ant-` (Anthropic)

### 2. Prepare Development Environment
- [ ] Android SDK installed (or Android Studio)
- [ ] `ANDROID_HOME` environment variable set
- [ ] ADB (Android Debug Bridge) accessible in PATH
- [ ] Gradle installed (or will use wrapper)

### 3. Prepare Android Device
- [ ] Device running Android 7.0 or higher
- [ ] USB debugging enabled in Developer Options
- [ ] Device connected via USB
- [ ] Device authorized for debugging (`adb devices` shows device)

## Build Process

### 4. Build the APK
- [ ] Navigated to SmartCorrector directory
- [ ] Made build script executable: `chmod +x build.sh`
- [ ] Ran build script: `./build.sh`
- [ ] Build completed successfully (green checkmark)
- [ ] APK exists at `app/build/outputs/apk/debug/app-debug.apk`

### 5. Install on Device
- [ ] Device connected and authorized
- [ ] Made install script executable: `chmod +x install.sh`
- [ ] Ran install script: `./install.sh`
- [ ] Installation completed successfully
- [ ] App appears in device app drawer

## Configuration

### 6. Initial App Setup
- [ ] Opened "Smart Corrector" app on device
- [ ] App loaded without crashing
- [ ] Status shows "Service Disabled" in red (expected)

### 7. Configure API Settings
- [ ] Tapped "API Provider" dropdown
- [ ] Selected provider (Anthropic or OpenAI)
- [ ] Tapped "API Key" field
- [ ] Pasted API key
- [ ] Adjusted "Word Count Threshold" if desired (3 is recommended)
- [ ] Tapped "Save Settings" button
- [ ] Saw "Settings saved" confirmation toast

### 8. Enable Accessibility Service
- [ ] Tapped "Enable Service" button
- [ ] Navigated to Accessibility settings (automatically)
- [ ] Found "Smart Corrector" in the list
- [ ] Tapped on "Smart Corrector"
- [ ] Read and understood permissions warning
- [ ] Toggled service ON
- [ ] Accepted permissions prompt
- [ ] Returned to Smart Corrector app
- [ ] Status now shows "Service Enabled" in green
- [ ] "Enable Service" button is disabled/grayed out

### 9. Final Configuration
- [ ] "Enable Corrections" toggle is ON (blue)
- [ ] All settings look correct

## Testing

### 10. Basic Functionality Test
- [ ] Opened a text app (Messages, Notes, Email, etc.)
- [ ] Started new message/note
- [ ] Typed: "I wnt too the"
- [ ] Waited 1-2 seconds after typing "the"
- [ ] Text automatically corrected to "I want to the"
- [ ] Cursor positioned correctly after correction

### 11. Advanced Tests
- [ ] Tested multiple consecutive errors
- [ ] Tested correct text (should not change)
- [ ] Tested backspace/deletion (buffer should reset)
- [ ] Tested switching between text fields
- [ ] Tested in multiple different apps

### 12. Troubleshooting (if needed)
- [ ] Checked internet connection is active
- [ ] Verified API key is correct
- [ ] Confirmed "Enable Corrections" toggle is ON
- [ ] Tried toggling accessibility service off and on
- [ ] Viewed logs: `adb logcat | grep SmartCorrector`
- [ ] Checked for error messages in logs

## Verification

### 13. Complete System Check
- [ ] Service enabled and running
- [ ] Corrections working in multiple apps
- [ ] No crashes or force closes
- [ ] Latency is acceptable (< 2 seconds)
- [ ] Cursor positioning is correct
- [ ] Can toggle corrections on/off successfully

### 14. Documentation Review
- [ ] Read README.md for full feature overview
- [ ] Reviewed QUICKSTART.md for tips
- [ ] Bookmarked TECHNICAL_DETAILS.md for reference
- [ ] Understand cost implications (API usage)

## Optional

### 15. Advanced Configuration
- [ ] Experimented with word threshold (2-10)
- [ ] Tried both API providers (OpenAI and Anthropic)
- [ ] Identified preferred settings
- [ ] Tested in favorite apps

### 16. Debugging Setup
- [ ] Set up log monitoring: `adb logcat | grep SmartCorrector`
- [ ] Familiar with log output format
- [ ] Can identify correction events in logs

## Completion

✅ **Setup Complete!**

If all items are checked, Smart Corrector is fully operational.

## Common Issues

### Issue: Build fails
**Solution**:
- Check ANDROID_HOME is set correctly
- Ensure Android SDK is installed
- Try running `./gradlew clean` then rebuild

### Issue: Install fails
**Solution**:
- Uninstall previous version: `adb uninstall com.smartcorrector.app`
- Check device is authorized: `adb devices`
- Try manual install: `adb install -r app/build/outputs/apk/debug/app-debug.apk`

### Issue: Service won't enable
**Solution**:
- Check Android version is 7.0+
- Try restarting device
- Reinstall app
- Check for conflicts with other accessibility services

### Issue: No corrections appearing
**Solution**:
- Verify API key is correct
- Check internet connection
- Ensure "Enable Corrections" toggle is ON
- Look for errors in logs
- Try increasing word threshold to 2

### Issue: Corrections are slow
**Solution**:
- Check internet speed
- Try reducing word threshold
- Consider switching API providers
- Verify API is not rate limiting

### Issue: Wrong corrections
**Solution**:
- This is an LLM limitation
- Try different API provider
- Context may be insufficient (try higher word threshold)
- Some errors may be ambiguous

## Getting Help

If you've completed this checklist and still have issues:

1. **Check logs**: `adb logcat | grep SmartCorrector`
2. **Review docs**: See TECHNICAL_DETAILS.md
3. **Verify settings**: Double-check API key and provider
4. **Test API key**: Try using it directly via curl/API playground
5. **Reinstall**: Uninstall and reinstall app

## Next Steps

Once everything is working:

- [ ] Use daily for 1 week to evaluate usefulness
- [ ] Note any apps where it doesn't work well
- [ ] Monitor API costs in provider dashboard
- [ ] Share feedback or suggestions
- [ ] Consider contributing improvements

## Success Metrics

You should be seeing:
- ✅ Corrections in real-time (<2 seconds)
- ✅ Working in all text apps
- ✅ Multiple errors corrected
- ✅ Correct text left unchanged
- ✅ No crashes or errors
- ✅ Minimal API costs

---

**Congratulations!** You've successfully set up Smart Corrector.

Enjoy intelligent, context-aware autocorrection across all your apps! 🎉
