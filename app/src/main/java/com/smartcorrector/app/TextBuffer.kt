package com.smartcorrector.app

import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Manages a buffer of typed text to determine when to analyze for corrections.
 * Triggers analysis when a sentence ends (., !, ?) or when Enter is pressed.
 */
class TextBuffer(private val wordThreshold: Int = 3) {

    private var lastFullText = ""
    private var lastAnalyzedEndPos = 0
    private var sentenceEndDetected = false

    // Characters that indicate end of sentence
    private val sentenceEnders = setOf('.', '!', '?')

    /**
     * Adds new text to the buffer and determines if analysis should occur.
     *
     * @param addedText The newly typed text
     * @param fullText The complete current text in the field
     * @return true if the buffer is ready for analysis
     */
    @Synchronized
    fun addText(addedText: String, fullText: String): Boolean {
        // Detect if text was deleted (user backspaced)
        if (fullText.length < lastFullText.length) {
            // Text was deleted - reset
            reset()
            lastFullText = fullText
            android.util.Log.d("TextBuffer", "Text deleted, reset")
            return false
        }

        lastFullText = fullText

        // Check if the added text contains a sentence-ending character
        val endsWithPunctuation = addedText.lastOrNull() in sentenceEnders

        // If we just added sentence-ending punctuation, mark it
        if (endsWithPunctuation) {
            sentenceEndDetected = true
            android.util.Log.d("TextBuffer", "Sentence end detected: '${addedText.lastOrNull()}'")
        }

        android.util.Log.d("TextBuffer", "sentenceEnd: $sentenceEndDetected, addedText: '$addedText'")

        // Trigger analysis if space was typed after sentence-ending punctuation
        if (sentenceEndDetected && addedText.contains(' ')) {
            android.util.Log.d("TextBuffer", "TRIGGER: Space after sentence end")
            return true
        }

        return false
    }

    /**
     * Extracts the last complete sentence from the full text for analysis.
     * Returns the sentence that just ended (up to the punctuation mark).
     */
    @Synchronized
    fun getBufferForAnalysis(): String {
        // Find the last sentence-ending punctuation
        var lastPunctuationIndex = -1
        for (i in lastFullText.length - 1 downTo lastAnalyzedEndPos) {
            if (lastFullText.getOrNull(i) in sentenceEnders) {
                lastPunctuationIndex = i
                break
            }
        }

        if (lastPunctuationIndex == -1) {
            // No punctuation found, return everything since last analysis
            val text = lastFullText.substring(lastAnalyzedEndPos).trim()
            sentenceEndDetected = false
            android.util.Log.d("TextBuffer", "No punctuation found, returning: '$text'")
            return text
        }

        // Extract from last analyzed position to the punctuation (inclusive)
        val sentence = lastFullText.substring(lastAnalyzedEndPos, lastPunctuationIndex + 1).trim()

        // Update the last analyzed position
        lastAnalyzedEndPos = lastPunctuationIndex + 1
        sentenceEndDetected = false

        android.util.Log.d("TextBuffer", "Extracted sentence: '$sentence'")
        return sentence
    }

    /**
     * Resets the buffer to empty state.
     */
    @Synchronized
    fun reset() {
        lastAnalyzedEndPos = 0
        sentenceEndDetected = false
    }

    /**
     * Peeks at current unanalyzed text.
     */
    @Synchronized
    fun peek(): String {
        return lastFullText.substring(lastAnalyzedEndPos)
    }

    /**
     * Checks if a newline/Enter was pressed in the added text.
     * Should trigger analysis if there's buffered content.
     */
    @Synchronized
    fun checkForNewline(addedText: String): Boolean {
        return addedText.contains('\n')
    }
}
