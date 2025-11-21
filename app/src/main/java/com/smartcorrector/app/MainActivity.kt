package com.smartcorrector.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import android.widget.TextView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var preferences: AppPreferences

    private lateinit var statusText: TextView
    private lateinit var enableServiceButton: MaterialButton
    private lateinit var enabledSwitch: SwitchMaterial
    private lateinit var apiProviderDropdown: AutoCompleteTextView
    private lateinit var apiKeyInput: TextInputEditText
    private lateinit var wordThresholdSlider: Slider
    private lateinit var thresholdValueText: TextView
    private lateinit var saveButton: MaterialButton
    private lateinit var testLlmButton: MaterialButton
    private lateinit var testResultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        preferences = AppPreferences(this)

        initViews()
        setupListeners()
        loadSettings()
    }

    override fun onResume() {
        super.onResume()
        updateServiceStatus()
    }

    private fun initViews() {
        statusText = findViewById(R.id.statusText)
        enableServiceButton = findViewById(R.id.enableServiceButton)
        enabledSwitch = findViewById(R.id.enabledSwitch)
        apiProviderDropdown = findViewById(R.id.apiProviderDropdown)
        apiKeyInput = findViewById(R.id.apiKeyInput)
        wordThresholdSlider = findViewById(R.id.wordThresholdSlider)
        thresholdValueText = findViewById(R.id.thresholdValueText)
        saveButton = findViewById(R.id.saveButton)
        testLlmButton = findViewById(R.id.testLlmButton)
        testResultText = findViewById(R.id.testResultText)

        // Setup API provider dropdown
        val providers = arrayOf("Anthropic", "OpenAI", "Gemini")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, providers)
        apiProviderDropdown.setAdapter(adapter)
    }

    private fun setupListeners() {
        enableServiceButton.setOnClickListener {
            openAccessibilitySettings()
        }

        enabledSwitch.setOnCheckedChangeListener { _, isChecked ->
            preferences.isEnabled = isChecked
        }

        wordThresholdSlider.addOnChangeListener { _, value, _ ->
            thresholdValueText.text = value.toInt().toString()
        }

        saveButton.setOnClickListener {
            saveSettings()
        }

        testLlmButton.setOnClickListener {
            testLlmBackend()
        }
    }

    private fun loadSettings() {
        apiProviderDropdown.setText(preferences.apiProvider, false)
        apiKeyInput.setText(preferences.apiKey)
        wordThresholdSlider.value = preferences.wordThreshold.toFloat()
        thresholdValueText.text = preferences.wordThreshold.toString()
        enabledSwitch.isChecked = preferences.isEnabled
    }

    private fun saveSettings() {
        val apiProvider = apiProviderDropdown.text.toString()
        val apiKey = apiKeyInput.text.toString()
        val wordThreshold = wordThresholdSlider.value.toInt()

        if (apiKey.isBlank()) {
            Toast.makeText(this, "Please enter an API key", Toast.LENGTH_SHORT).show()
            return
        }

        preferences.apiProvider = apiProvider
        preferences.apiKey = apiKey
        preferences.wordThreshold = wordThreshold

        Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show()
    }

    private fun updateServiceStatus() {
        val isServiceEnabled = isAccessibilityServiceEnabled()

        if (isServiceEnabled) {
            statusText.text = getString(R.string.service_enabled)
            statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            enableServiceButton.text = "Service Enabled"
            enableServiceButton.isEnabled = false
        } else {
            statusText.text = getString(R.string.service_disabled)
            statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            enableServiceButton.text = getString(R.string.enable_service)
            enableServiceButton.isEnabled = true
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val accessibilityManager = getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )

        Log.d("MainActivity", "Enabled services: $enabledServices")
        Log.d("MainActivity", "Package name: $packageName")

        if (enabledServices.isNullOrEmpty()) {
            Log.d("MainActivity", "No enabled services")
            return false
        }

        val serviceName = "$packageName/${SmartCorrectorService::class.java.name}"
        val isEnabled = enabledServices.contains(serviceName)

        Log.d("MainActivity", "Looking for: $serviceName")
        Log.d("MainActivity", "Service enabled: $isEnabled")

        return isEnabled
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }

    private fun testLlmBackend() {
        val apiKey = apiKeyInput.text.toString()
        if (apiKey.isBlank()) {
            testResultText.text = "❌ Error: Please enter an API key first"
            testResultText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            testResultText.visibility = View.VISIBLE
            return
        }

        testLlmButton.isEnabled = false
        testLlmButton.text = "Testing..."
        testResultText.text = "Testing LLM backend..."
        testResultText.setTextColor(ContextCompat.getColor(this, android.R.color.black))
        testResultText.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val llmClient = LLMClient(preferences)
                val testInput = "nwo tesring llm backerd"

                Log.d("MainActivity", "Testing with input: $testInput")
                val (needsCorrection, correctedText) = llmClient.analyzeText(testInput)

                Log.d("MainActivity", "Needs correction: $needsCorrection")
                Log.d("MainActivity", "Corrected text: $correctedText")

                if (needsCorrection) {
                    testResultText.text = "✅ Success!\n\nInput: \"$testInput\"\nOutput: \"$correctedText\"\n\nLLM backend is working correctly!"
                    testResultText.setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.holo_green_dark))
                } else {
                    testResultText.text = "⚠️ Warning: LLM returned no correction\n\nInput: \"$testInput\"\nOutput: \"$correctedText\"\n\nThe LLM may not be working as expected."
                    testResultText.setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.holo_orange_dark))
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Test failed", e)
                testResultText.text = "❌ Error: ${e.message}\n\nCheck your API key and provider selection."
                testResultText.setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.holo_red_dark))
            } finally {
                testLlmButton.isEnabled = true
                testLlmButton.text = "Test LLM Backend"
            }
        }
    }
}
