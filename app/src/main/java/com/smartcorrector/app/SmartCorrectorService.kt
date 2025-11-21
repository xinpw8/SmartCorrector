package com.smartcorrector.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

class SmartCorrectorService : AccessibilityService() {

    private val TAG = "SmartCorrectorService"
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val sentenceEnders = setOf('.', '!', '?')
    private val pollingPackages = setOf("com.google.android.apps.docs.editors.docs")

    private lateinit var textBuffer: TextBuffer
    private lateinit var llmClient: LLMClient
    private lateinit var correctionEngine: CorrectionEngine
    private lateinit var preferences: AppPreferences

    private var lastPeriodDetected = false
    private var currentFocusedNode: AccessibilityNodeInfo? = null
    private var lastAnalyzedSentence: String? = null
    private var lastAnalysisTime = 0L
    private val analysisCooldownMs = 1500L

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Service connected")

        // Start as foreground service to prevent being killed
        startForegroundService()

        preferences = AppPreferences(this)
        textBuffer = TextBuffer(preferences.wordThreshold)
        llmClient = LLMClient(preferences)
        correctionEngine = CorrectionEngine(this, llmClient, serviceScope)

        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED or
                        AccessibilityEvent.TYPE_VIEW_FOCUSED or
                        AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                   AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or
                   AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
            notificationTimeout = 100
        }
        serviceInfo = info
        Log.d(TAG, "Service info configured - listening for events")
    }

    private fun startForegroundService() {
        val channelId = "smartcorrector_service"
        val channelName = "Smart Corrector Service"

        // Create notification channel for Android O+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps Smart Corrector running"
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        // Create notification
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Smart Corrector Active")
            .setContentText("Text correction is running")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        // Start foreground
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    1,
                    notification,
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(1, notification)
            }
            Log.d(TAG, "Started as foreground service")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start foreground service: ${e.message}")
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val eventTypeName = when(event.eventType) {
            AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> "TEXT_CHANGED"
            AccessibilityEvent.TYPE_VIEW_FOCUSED -> "FOCUSED"
            AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED -> "TEXT_SELECTION_CHANGED"
            else -> "OTHER(${event.eventType})"
        }
        Log.d(TAG, "Event: $eventTypeName from ${event.packageName}, enabled: ${preferences.isEnabled}, eventType: ${event.eventType}")

        if (!preferences.isEnabled) {
            Log.d(TAG, "Service disabled in preferences, ignoring event")
            return
        }

        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> {
                Log.d(TAG, "Handling text changed event")
                handleTextChanged(event)
            }
            AccessibilityEvent.TYPE_VIEW_FOCUSED -> {
                Log.d(TAG, "Handling focus event")
                // Reset buffer when focus changes to new field
                if (event.source?.isEditable == true) {
                    Log.d(TAG, "Editable field focused, resetting buffer")
                    textBuffer.reset()
                    currentFocusedNode = event.source
                    lastPeriodDetected = false
                    lastAnalyzedSentence = null

                    // Try to monitor this field periodically for text changes
                    startMonitoringField(event.source, event.packageName?.toString())
                }
            }
            AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED -> {
                Log.d(TAG, "Text selection changed (not handling)")
            }
        }
    }

    private fun handleTextChanged(event: AccessibilityEvent) {
        val source = event.source
        if (source == null) {
            Log.d(TAG, "Event source is null")
            return
        }

        Log.d(TAG, "Source editable: ${source.isEditable}, class: ${source.className}")

        if (!source.isEditable) {
            Log.d(TAG, "Source not editable, ignoring")
            return
        }

        val currentText = source.text?.toString() ?: ""
        Log.d(TAG, "Current text: '$currentText', addedCount: ${event.addedCount}")

        // Extract the newly added text
        if (event.addedCount > 0 && event.text.isNotEmpty()) {
            val addedText = event.text[0].toString()
                .substring(event.fromIndex, event.fromIndex + event.addedCount)

            Log.d(TAG, "Added text: '$addedText'")

            // Check if Enter/newline was pressed
            val enterPressed = textBuffer.checkForNewline(addedText)

            // Add to buffer and check if we should analyze
            var shouldAnalyze = textBuffer.addText(addedText, currentText)

            // Also trigger if Enter was pressed and we have buffered content
            if (enterPressed && textBuffer.peek().trim().isNotEmpty()) {
                shouldAnalyze = true
                Log.d(TAG, "Enter pressed, triggering analysis")
            }

            Log.d(TAG, "Should analyze: $shouldAnalyze")

            if (shouldAnalyze) {
                val textToAnalyze = textBuffer.getBufferForAnalysis()
                if (shouldAnalyzeSentence(textToAnalyze)) {
                    Log.d(TAG, "Analyzing text: '$textToAnalyze'")

                    // Perform correction asynchronously
                    serviceScope.launch {
                        correctionEngine.analyzeAndCorrect(source, textToAnalyze)
                    }
                } else {
                    Log.d(TAG, "Skipping duplicate analysis for '$textToAnalyze'")
                }
            }
        }
    }

    private var monitoringJob: Job? = null

    private fun findLastSentence(text: String): String {
        // Find the last sentence-ending punctuation
        var lastPunctuationIndex = -1
        for (i in text.length - 1 downTo 0) {
            if (text.getOrNull(i) in sentenceEnders) {
                lastPunctuationIndex = i
                break
            }
        }

        if (lastPunctuationIndex == -1) {
            // No punctuation found, don't analyze incomplete text
            return ""
        }

        // Find the second-to-last punctuation to get just the last sentence
        var previousPunctuationIndex = -1
        for (i in lastPunctuationIndex - 1 downTo 0) {
            if (text.getOrNull(i) in sentenceEnders) {
                previousPunctuationIndex = i
                break
            }
        }

        // Extract just the last sentence
        val startIndex = if (previousPunctuationIndex == -1) 0 else previousPunctuationIndex + 1
        return text.substring(startIndex, lastPunctuationIndex + 1).trim()
    }

    private fun startMonitoringField(node: AccessibilityNodeInfo?, packageName: String?) {
        if (node == null) return
        if (packageName !in pollingPackages) {
            Log.d(TAG, "Skipping polling for package: $packageName")
            return
        }

        // Cancel previous monitoring
        monitoringJob?.cancel()

        var lastText = node.text?.toString() ?: ""
        Log.d(TAG, "Started monitoring field with text: '$lastText'")

        // Poll the text field periodically to detect changes
        monitoringJob = serviceScope.launch {
            while (isActive) {
                try {
                    // Refresh the node to get current state
                    if (!node.refresh()) {
                        Log.d(TAG, "Node refresh failed, stopping monitoring")
                        break
                    }
                    val currentText = node.text?.toString() ?: ""

                    if (currentText != lastText) {
                        Log.d(TAG, "Polling detected change. lastLen=${lastText.length}, newLen=${currentText.length}")
                        // Calculate what was added/removed
                        if (currentText.length > lastText.length) {
                            val spaceTyped = currentText.endsWith(" ")
                            val newlineTyped = currentText.endsWith("\n")
                            val lastNonSpaceChar = currentText.trimEnd().lastOrNull()
                            val shouldAnalyze = (spaceTyped || newlineTyped) &&
                                lastNonSpaceChar != null &&
                                lastNonSpaceChar in sentenceEnders

                            if (shouldAnalyze) {
                                Log.d(TAG, "Sentence boundary detected via polling for package $packageName")
                                // Find the last complete sentence
                                val textToAnalyze = findLastSentence(currentText)
                                if (textToAnalyze.isNotBlank() && shouldAnalyzeSentence(textToAnalyze)) {
                                    Log.d(TAG, "Analyzing sentence via polling: '$textToAnalyze'")
                                    correctionEngine.analyzeAndCorrect(node, textToAnalyze)
                                } else if (textToAnalyze.isNotBlank()) {
                                    Log.d(TAG, "Skipping duplicate analysis for '$textToAnalyze'")
                                }
                            } else {
                                Log.d(TAG, "Polling change ignored. spaceTyped=$spaceTyped newlineTyped=$newlineTyped lastChar=$lastNonSpaceChar")
                            }
                        } else if (currentText.length < lastText.length) {
                            Log.d(TAG, "Text deleted (polling)")
                        }

                        lastText = currentText
                    }

                    // Poll every 100ms
                    delay(100)
                } catch (e: Exception) {
                    Log.e(TAG, "Error in monitoring: ${e.message}")
                    break
                }
            }
            Log.d(TAG, "Stopped monitoring field")
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        // Key events don't work reliably in Google Docs, so we're using polling instead
        return false
    }

    override fun onInterrupt() {
        Log.d(TAG, "Service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        monitoringJob?.cancel()
        serviceScope.cancel()
        stopForeground(true)
        Log.d(TAG, "Service destroyed")
    }

    private fun shouldAnalyzeSentence(text: String): Boolean {
        if (text.isBlank()) return false
        val now = android.os.SystemClock.uptimeMillis()
        if (lastAnalyzedSentence == text && (now - lastAnalysisTime) < analysisCooldownMs) {
            return false
        }
        lastAnalyzedSentence = text
        lastAnalysisTime = now
        return true
    }
}
