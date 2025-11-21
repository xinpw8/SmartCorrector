package com.smartcorrector.app

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages application preferences for the Smart Corrector.
 */
class AppPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "smart_corrector_prefs",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val KEY_API_KEY = "api_key"
        private const val KEY_API_PROVIDER = "api_provider"
        private const val KEY_WORD_THRESHOLD = "word_threshold"
        private const val KEY_ENABLED = "enabled"

        private const val DEFAULT_API_PROVIDER = "Anthropic"
        private const val DEFAULT_WORD_THRESHOLD = 3
        private const val DEFAULT_ENABLED = true
    }

    var apiKey: String
        get() = prefs.getString(KEY_API_KEY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_API_KEY, value).apply()

    var apiProvider: String
        get() = prefs.getString(KEY_API_PROVIDER, DEFAULT_API_PROVIDER) ?: DEFAULT_API_PROVIDER
        set(value) = prefs.edit().putString(KEY_API_PROVIDER, value).apply()

    var wordThreshold: Int
        get() = prefs.getInt(KEY_WORD_THRESHOLD, DEFAULT_WORD_THRESHOLD)
        set(value) = prefs.edit().putInt(KEY_WORD_THRESHOLD, value.coerceIn(2, 10)).apply()

    var isEnabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, DEFAULT_ENABLED)
        set(value) = prefs.edit().putBoolean(KEY_ENABLED, value).apply()

    fun isConfigured(): Boolean {
        return apiKey.isNotBlank()
    }
}
