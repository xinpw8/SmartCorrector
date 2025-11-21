package com.smartcorrector.app

import android.accessibilityservice.AccessibilityService
import android.content.ClipData
import android.content.ClipDescription
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Handles the logic for analyzing text and performing corrections.
 */
class CorrectionEngine(
    private val service: AccessibilityService,
    private val llmClient: LLMClient,
    private val scope: CoroutineScope
) {
    private val TAG = "CorrectionEngine"
    private var pendingCorrectionJob: Job? = null

    /**
     * Analyzes text and performs correction if needed.
     *
     * @param node The accessibility node containing the text
     * @param textToAnalyze The text to analyze for corrections
     */
    fun analyzeAndCorrect(node: AccessibilityNodeInfo, textToAnalyze: String) {
        // Cancel any pending correction to avoid race conditions
        pendingCorrectionJob?.cancel()

        pendingCorrectionJob = scope.launch {
            try {
                // Get correction from LLM
                val (needsCorrection, correctedText) = llmClient.analyzeText(textToAnalyze)

                if (needsCorrection && correctedText != textToAnalyze) {
                    Log.d(TAG, "Applying correction: '$textToAnalyze' -> '$correctedText'")
                    performCorrection(node, textToAnalyze, correctedText)
                } else {
                    Log.d(TAG, "No correction needed for: '$textToAnalyze'")
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                Log.d(TAG, "Correction job cancelled")
            } catch (e: Exception) {
                Log.e(TAG, "Error during correction", e)
            }
        }
    }

    /**
     * Performs the actual text replacement in the text field.
     * This finds the text to replace and substitutes it with corrected text.
     */
    private fun performCorrection(
        node: AccessibilityNodeInfo,
        originalText: String,
        correctedText: String
    ) {
        try {
            val workingNode = node.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: node
            if (!workingNode.refresh()) {
                Log.w(TAG, "Node refresh failed before correction; using cached text")
            }
            // Get current text from the field
            val currentText = workingNode.text?.toString() ?: ""

            // Find the position of the text to replace
            val lastOccurrenceIndex = currentText.lastIndexOf(originalText)

            if (lastOccurrenceIndex == -1) {
                Log.w(TAG, "Could not find text '$originalText' in current text '$currentText' - text may have changed")
                return
            }

            // Verify that the text hasn't changed significantly since analysis
            // Only apply correction if the original text is still at the end or near the end
            val textAfterOriginal = currentText.substring(lastOccurrenceIndex + originalText.length)
            if (textAfterOriginal.trim().length > 5) {
                Log.w(TAG, "Text has changed significantly since analysis (${textAfterOriginal.length} chars after), skipping correction")
                return
            }

            // Build the new text with correction applied
            val newText = currentText.substring(0, lastOccurrenceIndex) +
                         correctedText +
                         currentText.substring(lastOccurrenceIndex + originalText.length)

            Log.d(TAG, "Replacing '$originalText' with '$correctedText' in text '$currentText'")
            Log.d(TAG, "New text will be: '$newText'")

            val selectionStart = lastOccurrenceIndex
            val selectionEnd = lastOccurrenceIndex + originalText.length

            val applied = applyTextReplacement(
                node = workingNode,
                newText = newText,
                selectionStart = selectionStart,
                selectionEnd = selectionEnd,
                replacementText = correctedText
            )
            if (applied) {
                Log.d(TAG, "Successfully applied correction")

                // Move cursor to end of corrected text
                val newCursorPosition = lastOccurrenceIndex + correctedText.length
                setCursorPosition(workingNode, newCursorPosition)
            } else {
                Log.w(TAG, "Failed to apply correction after all fallbacks")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error performing correction", e)
        }
    }

    private fun applyTextReplacement(
        node: AccessibilityNodeInfo,
        newText: String,
        selectionStart: Int,
        selectionEnd: Int,
        replacementText: String
    ): Boolean {
        if (setTextDirectly(node, newText)) {
            return true
        }

        Log.w(TAG, "Direct text replacement failed, attempting targeted clipboard replace")
        if (replaceSpanViaClipboard(node, selectionStart, selectionEnd, replacementText, newText)) {
            return true
        }

        Log.w(TAG, "Targeted clipboard replacement failed, falling back to replace-all clipboard paste")
        return replaceAllViaClipboard(node, newText)
    }

    private fun setTextDirectly(node: AccessibilityNodeInfo, newText: String): Boolean {
        if (!node.isFocused) {
            node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
        }
        val arguments = Bundle().apply {
            putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                newText
            )
        }

        val success = node.performAction(
            AccessibilityNodeInfo.ACTION_SET_TEXT,
            arguments
        )

        if (!success) {
            Log.w(TAG, "ACTION_SET_TEXT returned false")
            return false
        }

        if (node.refresh()) {
            val updatedText = node.text?.toString()
            if (updatedText == newText) {
                return true
            }
            Log.w(TAG, "ACTION_SET_TEXT mismatch. Expected '$newText' but found '$updatedText'")
        }
        return false
    }

    /**
     * Sets cursor position in the text field.
     */
    private fun setCursorPosition(node: AccessibilityNodeInfo, position: Int) {
        try {
            val arguments = Bundle()
            arguments.putInt(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT,
                position
            )
            arguments.putInt(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT,
                position
            )

            node.performAction(
                AccessibilityNodeInfo.ACTION_SET_SELECTION,
                arguments
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error setting cursor position", e)
        }
    }

    private fun replaceSpanViaClipboard(
        node: AccessibilityNodeInfo,
        selectionStart: Int,
        selectionEnd: Int,
        replacementText: String,
        expectedFullText: String
    ): Boolean {
        return try {
            val clipboardManager = service.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                as android.content.ClipboardManager

            val previousClip = clipboardManager.primaryClip
            val clip = createClipboardClip(replacementText)
            clipboardManager.setPrimaryClip(clip)

        if (!node.isFocused) {
            node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
        }

        val selectionMade = setSelection(node, selectionStart, selectionEnd)

        if (!selectionMade) {
            Log.w(TAG, "Failed to select target span ($selectionStart-$selectionEnd) for clipboard replacement")
            if (previousClip != null) clipboardManager.setPrimaryClip(previousClip)
            return false
            }

            val pasted = node.performAction(AccessibilityNodeInfo.ACTION_PASTE)

            if (previousClip != null) {
                clipboardManager.setPrimaryClip(previousClip)
            }

            if (!pasted) {
                Log.e(TAG, "Failed to paste correction via clipboard (span replacement)")
                return false
            }

            val updated = if (node.refresh()) node.text?.toString() else null
            val success = updated == expectedFullText
            if (!success) {
                Log.w(TAG, "Clipboard span replacement mismatch. Expected '$expectedFullText' but found '$updated'")
            } else {
                Log.d(TAG, "Applied correction via clipboard span replacement")
            }
            success
        } catch (e: Exception) {
            Log.e(TAG, "Error in clipboard span replacement", e)
            false
        }
    }

    private fun replaceAllViaClipboard(node: AccessibilityNodeInfo, newText: String): Boolean {
        return try {
            val clipboardManager = service.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                as android.content.ClipboardManager

            val previousClip = clipboardManager.primaryClip
            val clip = createClipboardClip(newText)
            clipboardManager.setPrimaryClip(clip)

            if (!node.isFocused) {
                node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
            }

            val currentLength = node.text?.length ?: 0
            val selectionMade = selectEntireField(node, currentLength)

            if (!selectionMade) {
                Log.w(TAG, "Failed to select entire field for clipboard replacement; aborting paste to avoid duplicates")
                if (previousClip != null) {
                    clipboardManager.setPrimaryClip(previousClip)
                }
                return false
            }

            val pasted = node.performAction(AccessibilityNodeInfo.ACTION_PASTE)

            if (previousClip != null) {
                clipboardManager.setPrimaryClip(previousClip)
            }

            if (!pasted) {
                Log.e(TAG, "Failed to paste replacement via clipboard (replace-all)")
                return false
            }

            val updated = if (node.refresh()) node.text?.toString() else null
            val success = updated == newText
            if (!success) {
                Log.w(TAG, "Replace-all clipboard mismatch. Expected '$newText' but found '$updated'")
            } else {
                Log.d(TAG, "Applied correction via full clipboard replacement")
            }
            success
        } catch (e: Exception) {
            Log.e(TAG, "Error in clipboard replace-all", e)
            false
        }
    }

    private fun selectEntireField(node: AccessibilityNodeInfo, textLength: Int): Boolean {
        if (node.performAction(AccessibilityNodeInfo.ACTION_SELECT_ALL)) {
            return true
        }
        return setSelection(node, 0, textLength)
    }

    private fun setSelection(
        node: AccessibilityNodeInfo,
        selectionStart: Int,
        selectionEnd: Int
    ): Boolean {
        if (performSelection(node, selectionStart, selectionEnd)) {
            return true
        }

        if (node.performAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)) {
            node.refresh()
            if (performSelection(node, selectionStart, selectionEnd)) {
                return true
            }
        }

        return extendSelection(node, selectionStart, selectionEnd)
    }

    private fun performSelection(
        node: AccessibilityNodeInfo,
        selectionStart: Int,
        selectionEnd: Int
    ): Boolean {
        val selectionArgs = Bundle().apply {
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, selectionStart)
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, selectionEnd)
        }
        return node.performAction(
            AccessibilityNodeInfo.ACTION_SET_SELECTION,
            selectionArgs
        )
    }

    private fun extendSelection(
        node: AccessibilityNodeInfo,
        selectionStart: Int,
        selectionEnd: Int
    ): Boolean {
        // Move cursor to start first
        val cursorArgs = Bundle().apply {
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, selectionStart)
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, selectionStart)
        }
        node.performAction(AccessibilityNodeInfo.ACTION_SET_SELECTION, cursorArgs)

        val extendArgs = Bundle().apply {
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, selectionStart)
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, selectionEnd)
            putBoolean(
                AccessibilityNodeInfo.ACTION_ARGUMENT_EXTEND_SELECTION_BOOLEAN,
                true
            )
        }

        return node.performAction(
            AccessibilityNodeInfo.ACTION_SET_SELECTION,
            extendArgs
        )
    }

    // Mark clipboard text as sensitive to avoid Android's preview bubble showing user content.
    private fun createClipboardClip(text: CharSequence): ClipData {
        val clip = ClipData.newPlainText("correction", text)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val extras = clip.description.extras ?: PersistableBundle()
            extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            clip.description.setExtras(extras)
        }
        return clip
    }
}
