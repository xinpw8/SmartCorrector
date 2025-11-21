# Technical Details - Smart Corrector

## Architecture Overview

Smart Corrector uses Android's Accessibility Service API to monitor and modify text across all applications. The architecture consists of several key components:

### Component Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     Android System                           │
│  ┌──────────────────────────────────────────────────────┐   │
│  │         Any App with Text Input                      │   │
│  │  (Messages, Email, Notes, Browser, etc.)            │   │
│  └────────────────────┬─────────────────────────────────┘   │
│                       │                                      │
│                       │ Accessibility Events                 │
│                       ▼                                      │
│  ┌──────────────────────────────────────────────────────┐   │
│  │       SmartCorrectorService                          │   │
│  │       (AccessibilityService)                         │   │
│  └─────┬────────────────────────────────────────────────┘   │
└────────┼──────────────────────────────────────────────────┘
         │
         ├─► TextBuffer
         │   - Accumulates typed words
         │   - Triggers analysis at threshold
         │
         ├─► CorrectionEngine
         │   - Orchestrates correction flow
         │   - Manages text replacement
         │   - Handles cursor positioning
         │
         └─► LLMClient
             - Communicates with OpenAI/Anthropic
             - Sends text for analysis
             - Receives corrected text
```

## Core Components

### 1. SmartCorrectorService

**File**: [SmartCorrectorService.kt](app/src/main/java/com/smartcorrector/app/SmartCorrectorService.kt)

**Responsibilities**:
- Listens for accessibility events across all apps
- Filters for text change events in editable fields
- Coordinates between TextBuffer, LLMClient, and CorrectionEngine
- Manages service lifecycle

**Key Methods**:
- `onAccessibilityEvent()`: Processes incoming accessibility events
- `handleTextChanged()`: Extracts newly typed text and adds to buffer
- `onServiceConnected()`: Initializes components when service starts

**Accessibility Events Monitored**:
- `TYPE_VIEW_TEXT_CHANGED`: Fired when text content changes
- `TYPE_VIEW_FOCUSED`: Fired when focus moves to new field (resets buffer)

### 2. TextBuffer

**File**: [TextBuffer.kt](app/src/main/java/com/smartcorrector/app/TextBuffer.kt)

**Responsibilities**:
- Accumulates typed text character by character
- Counts words to determine when threshold is reached
- Detects deletions (backspace) and resets appropriately
- Thread-safe operation using synchronized methods

**Algorithm**:
```kotlin
1. Receive new text character(s)
2. Check if deletion occurred (text shorter than before)
   - If yes: Reset buffer
3. Append to buffer
4. Count words by splitting on whitespace
5. If word count >= threshold:
   - Return true (trigger analysis)
6. Else:
   - Continue buffering
```

**Thread Safety**: All public methods are synchronized to prevent race conditions when events arrive rapidly.

### 3. LLMClient

**File**: [LLMClient.kt](app/src/main/java/com/smartcorrector/app/LLMClient.kt)

**Responsibilities**:
- Manages API communication with OpenAI and Anthropic
- Constructs appropriate prompts for correction
- Parses API responses
- Handles errors gracefully

**API Integration**:

#### OpenAI
- **Model**: GPT-4o-mini
- **Endpoint**: `https://api.openai.com/v1/chat/completions`
- **Auth**: Bearer token in header
- **Temperature**: 0.3 (more deterministic)
- **Max Tokens**: 100

#### Anthropic
- **Model**: Claude 3.5 Haiku
- **Endpoint**: `https://api.anthropic.com/v1/messages`
- **Auth**: x-api-key header
- **Max Tokens**: 100

**Prompt Strategy**:
```
System: You are a text correction assistant. Analyze the user's text and
respond with ONLY the corrected text if there are errors, or respond with
'OK' if the text is correct as-is. Do not add explanations.

User: Text to check: "[user input]"

If this text contains spelling or grammatical errors, provide the corrected
version. If the text is correct, respond with 'OK'.
```

**Response Parsing**:
- If LLM returns "OK": No correction needed
- Else: Use returned text as correction

### 4. CorrectionEngine

**File**: [CorrectionEngine.kt](app/src/main/java/com/smartcorrector/app/CorrectionEngine.kt)

**Responsibilities**:
- Coordinates asynchronous correction workflow
- Applies corrections to accessibility nodes
- Manages cursor positioning after correction
- Implements fallback correction methods

**Correction Flow**:
```
1. Receive text to analyze + accessibility node
2. Call LLMClient.analyzeText() asynchronously
3. If correction needed:
   a. Find position of original text in field
   b. Build new text with correction applied
   c. Try primary method: ACTION_SET_TEXT
   d. If primary fails: Try fallback clipboard method
   e. Update cursor position
```

**Text Replacement Methods**:

**Primary Method**: Direct API
```kotlin
// Set text directly via accessibility API
val args = Bundle()
args.putCharSequence(ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, newText)
node.performAction(ACTION_SET_TEXT, args)
```

**Fallback Method**: Clipboard
```kotlin
// Select text to replace
node.performAction(ACTION_SET_SELECTION, selectionArgs)
// Copy corrected text to clipboard
clipboardManager.setPrimaryClip(clip)
// Paste
node.performAction(ACTION_PASTE)
```

The fallback is necessary because some apps don't support `ACTION_SET_TEXT`.

### 5. AppPreferences

**File**: [AppPreferences.kt](app/src/main/java/com/smartcorrector/app/AppPreferences.kt)

**Responsibilities**:
- Manages app configuration using SharedPreferences
- Provides type-safe access to settings
- Validates input ranges

**Settings Stored**:
- `apiKey`: LLM API key (encrypted by Android)
- `apiProvider`: "OpenAI" or "Anthropic"
- `wordThreshold`: 2-10 words
- `isEnabled`: Global enable/disable toggle

## Performance Considerations

### Latency

Total correction latency = Buffer time + API time + Replacement time

- **Buffer time**: 0-2 seconds (depends on typing speed and threshold)
- **API time**: 200-800ms (network dependent)
- **Replacement time**: <50ms

**Optimization Strategy**:
- Use fast models (GPT-4o-mini, Claude 3.5 Haiku)
- Keep prompts concise (< 100 tokens)
- Limit max_tokens to 100
- Use coroutines for non-blocking execution

### Resource Usage

- **Memory**: ~20MB for service + API client
- **CPU**: Minimal (event-driven)
- **Network**: ~500 bytes per correction request
- **Battery**: Low impact (no polling, event-driven)

### API Cost Optimization

- **Buffer multiple words**: Reduces API calls
- **Use lightweight models**: Lower cost per token
- **Fail gracefully**: Don't retry on errors (avoid duplicate charges)

Estimated cost for heavy typing (100 corrections/day):
- OpenAI: ~$0.02/day
- Anthropic: ~$0.05/day

## Security & Privacy

### API Key Storage

- Stored in SharedPreferences
- Android encrypts SharedPreferences on modern devices
- Not exposed to other apps
- Transmitted only over HTTPS

### Data Flow

```
User types → Buffer (local) → LLM API (HTTPS) → Response → Correction (local)
```

**What leaves the device**: Only the buffered text (3 words by default)
**What's stored**: Nothing (ephemeral buffer only)
**Who sees the text**: Only the chosen LLM provider

### Permissions

Required permissions:
- `INTERNET`: For API calls
- `BIND_ACCESSIBILITY_SERVICE`: Core functionality

No access to:
- Contacts
- Location
- Camera
- Microphone
- Storage

## Edge Cases & Error Handling

### 1. Rapid Deletion (Backspacing)
**Problem**: Buffer may contain deleted text
**Solution**: Detect when full text length decreases, reset buffer

### 2. API Timeout
**Problem**: Network slow or unavailable
**Solution**: 30-second timeout, fail gracefully without correction

### 3. API Rate Limiting
**Problem**: Too many requests
**Solution**: No automatic retry (user must retype)

### 4. Invalid API Key
**Problem**: Authentication failure
**Solution**: Log error, continue without correction

### 5. App Doesn't Support ACTION_SET_TEXT
**Problem**: Some apps block direct text setting
**Solution**: Fallback to clipboard-based correction

### 6. Focus Changes During Correction
**Problem**: User moves to different field while API call in flight
**Solution**: Verify node is still focused before applying correction

### 7. Multiple Rapid Corrections
**Problem**: Buffer reaches threshold multiple times quickly
**Solution**: Each correction is independent, processed asynchronously

## Testing Strategy

### Manual Testing Checklist

- [ ] Test in multiple apps (Messages, Email, Notes, Chrome)
- [ ] Test with intentional typos
- [ ] Test with multiple consecutive errors
- [ ] Test with correct text (should not modify)
- [ ] Test rapid typing
- [ ] Test slow typing
- [ ] Test backspace/deletion
- [ ] Test focus changes
- [ ] Test with no internet
- [ ] Test with invalid API key
- [ ] Test both OpenAI and Anthropic
- [ ] Test different word thresholds

### Debug Logging

Enable verbose logging:
```bash
adb logcat | grep SmartCorrector
```

Key log events:
- "Service connected" - Service started
- "Analyzing text: ..." - Buffer triggered analysis
- "OpenAI/Anthropic correction: ..." - Correction applied
- "No correction needed" - Text was correct
- "Error ..." - Something went wrong

## Future Improvements

### Performance
- [ ] Cache recent corrections (avoid duplicate API calls)
- [ ] Batch multiple corrections
- [ ] Use streaming APIs for faster response

### Functionality
- [ ] Support for multiple languages
- [ ] Learn from user's correction patterns
- [ ] Context-aware corrections (email vs. chat)
- [ ] Undo functionality
- [ ] Whitelist/blacklist apps

### UX
- [ ] Visual feedback when correction happens
- [ ] Allow user to accept/reject corrections
- [ ] Show confidence scores
- [ ] Quick settings tile for enable/disable

### Technical
- [ ] On-device model fallback (no internet required)
- [ ] E2E encryption for API calls
- [ ] Support for self-hosted LLM endpoints
- [ ] Accessibility service health monitoring

## Debugging Tips

### Service not receiving events
```bash
# Check if service is running
adb shell dumpsys accessibility

# Should show SmartCorrectorService in enabled list
```

### Network issues
```bash
# Test API connectivity
adb logcat | grep -E "(OkHttp|SmartCorrector)"
```

### Text replacement not working
```bash
# Check if app supports ACTION_SET_TEXT
# Look for "Failed to apply correction via ACTION_SET_TEXT" in logs
# Should automatically fallback to clipboard method
```

## Contributing

When contributing, please:

1. Maintain existing code style (Kotlin conventions)
2. Add log statements for debugging
3. Test on multiple Android versions (7.0+)
4. Test with different apps
5. Update documentation for new features
6. Consider API cost implications

## References

- [Android Accessibility Service](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService)
- [OpenAI API Documentation](https://platform.openai.com/docs/api-reference)
- [Anthropic API Documentation](https://docs.anthropic.com/claude/reference/)
- [Material Design Components](https://material.io/develop/android)
