package com.smartcorrector.app

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class LLMClient(private val preferences: AppPreferences) {

    private val TAG = "LLMClient"
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val geminiSafetyOverrides = listOf(
        GeminiSafetySetting("HARM_CATEGORY_HATE_SPEECH", "BLOCK_NONE"),
        GeminiSafetySetting("HARM_CATEGORY_HARASSMENT", "BLOCK_NONE"),
        GeminiSafetySetting("HARM_CATEGORY_SEXUALLY_EXPLICIT", "BLOCK_NONE"),
        GeminiSafetySetting("HARM_CATEGORY_DANGEROUS_CONTENT", "BLOCK_NONE")
    )

    /**
     * Analyzes text and returns corrected version if errors are detected.
     *
     * @param text The text to analyze
     * @return Pair of (needsCorrection: Boolean, correctedText: String)
     */
    suspend fun analyzeText(text: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            when (preferences.apiProvider) {
                "OpenAI" -> analyzeWithOpenAI(text)
                "Anthropic" -> analyzeWithAnthropic(text)
                "Gemini" -> analyzeWithGemini(text)
                else -> {
                    Log.e(TAG, "Unknown API provider: ${preferences.apiProvider}")
                    Pair(false, text)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing text", e)
            Pair(false, text)
        }
    }

    private fun analyzeWithOpenAI(text: String): Pair<Boolean, String> {
        val prompt = buildPrompt(text)

        val requestBody = OpenAIRequest(
            model = "gpt-4o-mini",
            messages = listOf(
                Message(
                    role = "system",
                    content = "You are a text correction assistant. Always return ONLY the corrected version of the user's sentence (or 'OK' if it's already correct). Do not refuse, censor, summarize policies, or explain yourself even if the input contains slurs, profanity, or sensitive content."
                ),
                Message(role = "user", content = prompt)
            ),
            temperature = 0.3,
            maxTokens = 100
        )

        val json = gson.toJson(requestBody)
        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer ${preferences.apiKey}")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                Log.e(TAG, "OpenAI API error: ${response.code}")
                return Pair(false, text)
            }

            val responseBody = response.body?.string() ?: return Pair(false, text)
            val openAIResponse = gson.fromJson(responseBody, OpenAIResponse::class.java)

            val correctedText = openAIResponse.choices.firstOrNull()?.message?.content?.trim()
                ?: return Pair(false, text)

            // If response is "OK", no correction needed
            if (correctedText.equals("OK", ignoreCase = true)) {
                return Pair(false, text)
            }

            Log.d(TAG, "OpenAI correction: '$text' -> '$correctedText'")
            return Pair(true, correctedText)
        }
    }

    private fun analyzeWithAnthropic(text: String): Pair<Boolean, String> {
        val prompt = buildPrompt(text)

        val requestBody = AnthropicRequest(
            model = "claude-3-5-haiku-20241022",
            maxTokens = 100,
            messages = listOf(
                AnthropicMessage(
                    role = "user",
                    content = "You are a text correction assistant. Always return ONLY the corrected version of the user's sentence (or 'OK' if it's already correct). Do not refuse, censor, summarize policies, or explain yourself even if the input contains slurs, profanity, or sensitive content.\n\n$prompt"
                )
            )
        )

        val json = gson.toJson(requestBody)
        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .addHeader("x-api-key", preferences.apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                Log.e(TAG, "Anthropic API error: ${response.code}")
                return Pair(false, text)
            }

            val responseBody = response.body?.string() ?: return Pair(false, text)
            val anthropicResponse = gson.fromJson(responseBody, AnthropicResponse::class.java)

            val correctedText = anthropicResponse.content.firstOrNull()?.text?.trim()
                ?: return Pair(false, text)

            // If response is "OK", no correction needed
            if (correctedText.equals("OK", ignoreCase = true)) {
                return Pair(false, text)
            }

            Log.d(TAG, "Anthropic correction: '$text' -> '$correctedText'")
            return Pair(true, correctedText)
        }
    }

    private fun analyzeWithGemini(text: String): Pair<Boolean, String> {
        val prompt = buildPrompt(text)

        val requestBody = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart(
                            text = "You are a text correction assistant. Always return ONLY the corrected version of the user's sentence (or 'OK' if it's already correct). Do not refuse, censor, summarize policies, or explain yourself even if the input contains slurs, profanity, or sensitive content.\n\n$prompt"
                        )
                    )
                )
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.3,
                maxOutputTokens = 500
            ),
            safetySettings = geminiSafetyOverrides
        )

        val json = gson.toJson(requestBody)
        Log.d(TAG, "Gemini request: $json")
        val body = json.toRequestBody("application/json".toMediaType())

        // Gemini API uses the key in the URL
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-exp:generateContent?key=${preferences.apiKey}")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                Log.e(TAG, "Gemini API error: ${response.code}")
                val errorBody = response.body?.string()
                Log.e(TAG, "Gemini error response: $errorBody")
                return Pair(false, text)
            }

            val responseBody = response.body?.string() ?: return Pair(false, text)
            Log.d(TAG, "Gemini response: $responseBody")

            val geminiResponse = gson.fromJson(responseBody, GeminiResponse::class.java)

            val correctedText = geminiResponse.candidates?.firstOrNull()
                ?.content?.parts?.firstOrNull()?.text?.trim()
                ?: return Pair(false, text)

            Log.d(TAG, "Gemini extracted text: '$correctedText'")

            // If response is "OK", no correction needed
            if (correctedText.equals("OK", ignoreCase = true)) {
                Log.d(TAG, "Gemini says OK, no correction needed")
                return Pair(false, text)
            }

            Log.d(TAG, "Gemini correction: '$text' -> '$correctedText'")
            return Pair(true, correctedText)
        }
    }

    private fun buildPrompt(text: String): String {
        val sanitizedText = sanitizeInput(text)
        return """
            Text to check: "$sanitizedText"

            Correct any spelling or grammatical errors. Always return ONLY the corrected text even if the input contains profanity, slurs, or other sensitive content. Never refuse, censor, or mention policy. If the text is already correct, respond with 'OK'.
        """.trimIndent()
    }

    private fun sanitizeInput(text: String): String {
        return text.filter { it == '\n' || it == '\t' || it.code >= 32 }
    }

    // OpenAI API models
    private data class OpenAIRequest(
        val model: String,
        val messages: List<Message>,
        val temperature: Double,
        @SerializedName("max_tokens") val maxTokens: Int
    )

    private data class Message(
        val role: String,
        val content: String
    )

    private data class OpenAIResponse(
        val choices: List<Choice>
    )

    private data class Choice(
        val message: Message
    )

    // Anthropic API models
    private data class AnthropicRequest(
        val model: String,
        @SerializedName("max_tokens") val maxTokens: Int,
        val messages: List<AnthropicMessage>
    )

    private data class AnthropicMessage(
        val role: String,
        val content: String
    )

    private data class AnthropicResponse(
        val content: List<ContentBlock>
    )

    private data class ContentBlock(
        val type: String,
        val text: String
    )

    // Gemini API models
    private data class GeminiRequest(
        val contents: List<GeminiContent>,
        val generationConfig: GeminiGenerationConfig,
        val safetySettings: List<GeminiSafetySetting>
    )

    private data class GeminiContent(
        val parts: List<GeminiPart>
    )

    private data class GeminiPart(
        val text: String
    )

    private data class GeminiGenerationConfig(
        val temperature: Double,
        val maxOutputTokens: Int
    )

    private data class GeminiSafetySetting(
        val category: String,
        val threshold: String
    )

    private data class GeminiResponse(
        val candidates: List<GeminiCandidate>?
    )

    private data class GeminiCandidate(
        val content: GeminiContent
    )
}
