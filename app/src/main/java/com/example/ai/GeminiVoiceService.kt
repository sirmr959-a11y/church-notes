package com.example.ai

import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class TranscriptionResult(
    val title: String,
    val transcription: String,
    val takeaways: List<String>,
    val detectedLanguage: String = "English",
    val scriptures: List<String> = emptyList(),
    val isSuccess: Boolean = true,
    val errorMessage: String? = null
)

class GeminiVoiceService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    companion object {
        private const val MODEL_NAME = "gemini-3.5-flash"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

        val SUPPORTED_TRANSLATION_LANGUAGES = listOf(
            "English",
            "Shona (ChiShona)",
            "Zulu (isiZulu)",
            "isiXhosa",
            "Afrikaans",
            "Swahili (Kiswahili)",
            "French (Français)",
            "Spanish (Español)",
            "Portuguese (Português)",
            "German (Deutsch)",
            "Italian (Italiano)",
            "Arabic (العربية)",
            "Hindi (हिन्दी)",
            "Chinese (Simplified)",
            "Yoruba",
            "Igbo",
            "Amharic",
            "Dutch (Nederlands)"
        )
    }

    suspend fun transcribeAndSummarize(audioFile: File): TranscriptionResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext TranscriptionResult(
                title = "Sermon Audio Recording",
                transcription = "Audio recorded securely offline. To enable multilingual AI transcription (detecting Shona, Zulu, Afrikaans, English, and 100+ languages) and sermon takeaways, configure GEMINI_API_KEY in the AI Studio Secrets panel.",
                takeaways = listOf(
                    "Sermon recorded and stored on-device in black leather vault",
                    "Playback preview is available offline",
                    "Add GEMINI_API_KEY to activate multilingual AI sermon takeaways and auto-translation"
                ),
                detectedLanguage = "English (Offline)",
                scriptures = listOf("Psalm 119:105", "Proverbs 3:5-6"),
                isSuccess = false,
                errorMessage = "Gemini API key is not configured. Add GEMINI_API_KEY in the Secrets panel."
            )
        }

        try {
            val audioBytes = audioFile.readBytes()
            val base64Audio = Base64.encodeToString(audioBytes, Base64.NO_WRAP)

            // Build request payload
            val root = JSONObject()
            val contents = JSONArray()
            val contentObj = JSONObject()
            val parts = JSONArray()

            // 1. Audio part
            val audioPart = JSONObject()
            val inlineData = JSONObject()
            inlineData.put("mimeType", "audio/mp4")
            inlineData.put("data", base64Audio)
            audioPart.put("inlineData", inlineData)
            parts.put(audioPart)

            // 2. Multilingual prompt
            val textPart = JSONObject()
            textPart.put(
                "text",
                """
                You are Church Notes AI, a dedicated sacred sermon transcriber, multilingual translator, and spiritual reflection assistant.
                
                Analyze the attached audio:
                1. AUTOMATICALLY DETECT the spoken language. It can be Shona, Afrikaans, isiXhosa, Zulu, English, French, Spanish, Swahili, Portuguese, or any of 100+ global languages and African dialects. Identify the detected language name clearly (e.g. "Shona", "Zulu", "isiXhosa", "Afrikaans", "English", "French", etc.).
                2. TRANSCRIBE the speech VERBATIM in its original spoken language with accurate spelling and punctuation. If no speech is detected, say "[No speech detected in audio]".
                3. EXTRACT a sacred title for the sermon/session.
                4. EXTRACT 3 to 6 high-impact bullet-point key takeaways / spiritual reflections in the original language.
                5. IDENTIFY any bible verses, scriptures, or spiritual passages referenced or implied (e.g. "John 3:16", "Romans 8:28").
                
                You MUST return ONLY a raw JSON object with this exact structure:
                {
                  "detectedLanguage": "Name of detected language (e.g., Shona, Zulu, Afrikaans, English, etc.)",
                  "title": "Title of the sermon or message",
                  "transcription": "Full verbatim transcription in the original language...",
                  "takeaways": [
                    "Key takeaway / spiritual point 1",
                    "Key takeaway / spiritual point 2",
                    "Key takeaway / spiritual point 3"
                  ],
                  "scriptures": [
                    "Book Chapter:Verse",
                    "Book Chapter:Verse"
                  ]
                }
                """.trimIndent()
            )
            parts.put(textPart)

            contentObj.put("parts", parts)
            contents.put(contentObj)
            root.put("contents", contents)

            // Generation config
            val generationConfig = JSONObject()
            generationConfig.put("responseMimeType", "application/json")
            generationConfig.put("temperature", 0.2)
            root.put("generationConfig", generationConfig)

            val requestBody = root.toString().toRequestBody("application/json".toMediaType())
            val url = "$BASE_URL/$MODEL_NAME:generateContent?key=$apiKey"

            val httpRequest = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(httpRequest).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                val errorMsg = try {
                    JSONObject(responseBody).optJSONObject("error")?.optString("message")
                } catch (_: Exception) {
                    null
                } ?: "HTTP ${response.code}: ${response.message}"

                return@withContext TranscriptionResult(
                    title = "Sermon Memo",
                    transcription = "Speech recorded offline. AI Transcription encountered: $errorMsg",
                    takeaways = listOf("Local recording is preserved", "Check network connection or API quota"),
                    detectedLanguage = "Unknown",
                    isSuccess = false,
                    errorMessage = errorMsg
                )
            }

            val responseJson = JSONObject(responseBody)
            val candidates = responseJson.optJSONArray("candidates")
            val candidateContent = candidates?.optJSONObject(0)?.optJSONObject("content")
            val textContent = candidateContent?.optJSONArray("parts")?.optJSONObject(0)?.optString("text") ?: ""

            if (textContent.isBlank()) {
                return@withContext TranscriptionResult(
                    title = "Sermon Note",
                    transcription = "No speech detected in audio.",
                    takeaways = listOf("Audio recorded successfully"),
                    detectedLanguage = "Unknown",
                    isSuccess = true
                )
            }

            val cleanJson = cleanJsonResponse(textContent)
            val parsed = JSONObject(cleanJson)

            val detectedLang = parsed.optString("detectedLanguage", "Auto-Detected")
            val title = parsed.optString("title", "Sunday Sermon Note")
            val transcription = parsed.optString("transcription", "No transcription available.")

            val takeawaysList = mutableListOf<String>()
            val takeawaysArr = parsed.optJSONArray("takeaways")
            if (takeawaysArr != null) {
                for (i in 0 until takeawaysArr.length()) {
                    val item = takeawaysArr.optString(i)
                    if (item.isNotBlank()) takeawaysList.add(item)
                }
            }
            if (takeawaysList.isEmpty()) {
                takeawaysList.add("No specific sermon takeaways identified.")
            }

            val scripturesList = mutableListOf<String>()
            val scripturesArr = parsed.optJSONArray("scriptures")
            if (scripturesArr != null) {
                for (i in 0 until scripturesArr.length()) {
                    val s = scripturesArr.optString(i)
                    if (s.isNotBlank()) scripturesList.add(s)
                }
            }

            TranscriptionResult(
                title = title,
                transcription = transcription,
                takeaways = takeawaysList,
                detectedLanguage = detectedLang,
                scriptures = scripturesList,
                isSuccess = true
            )
        } catch (e: Exception) {
            e.printStackTrace()
            TranscriptionResult(
                title = "Offline Recording",
                transcription = "Audio recording preserved on-device. AI Processing offline: ${e.localizedMessage ?: e.message}",
                takeaways = listOf("Recording stored in private vault", "Reconnect to network to sync with Gemini"),
                detectedLanguage = "Offline",
                isSuccess = false,
                errorMessage = e.message
            )
        }
    }

    suspend fun translateSummary(
        summaryPoints: List<String>,
        targetLanguage: String
    ): Result<List<String>> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Result.failure(Exception("Gemini API key is required for live translation."))
        }

        try {
            val textToTranslate = summaryPoints.joinToString("\n") { "• $it" }
            val prompt = """
            Translate the following sermon summary bullet points into $targetLanguage.
            Maintain the spiritual, reverent context and exact meaning.
            
            Return ONLY a raw JSON array of translated bullet point strings:
            ["Translated point 1", "Translated point 2", ...]
            
            Text to translate:
            $textToTranslate
            """.trimIndent()

            val root = JSONObject()
            val contents = JSONArray()
            val contentObj = JSONObject()
            val parts = JSONArray()
            val part = JSONObject()
            part.put("text", prompt)
            parts.put(part)
            contentObj.put("parts", parts)
            contents.put(contentObj)
            root.put("contents", contents)

            val generationConfig = JSONObject()
            generationConfig.put("responseMimeType", "application/json")
            root.put("generationConfig", generationConfig)

            val requestBody = root.toString().toRequestBody("application/json".toMediaType())
            val url = "$BASE_URL/$MODEL_NAME:generateContent?key=$apiKey"

            val httpRequest = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(httpRequest).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("Translation request failed: ${response.code}"))
            }

            val responseJson = JSONObject(responseBody)
            val candidates = responseJson.optJSONArray("candidates")
            val textContent = candidates?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text") ?: ""

            val cleanJson = cleanJsonResponse(textContent)
            val arr = JSONArray(cleanJson)
            val result = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val item = arr.optString(i)
                if (item.isNotBlank()) result.add(item)
            }
            Result.success(result)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private fun cleanJsonResponse(raw: String): String {
        var trimmed = raw.trim()
        if (trimmed.startsWith("```json")) {
            trimmed = trimmed.removePrefix("```json")
        } else if (trimmed.startsWith("```")) {
            trimmed = trimmed.removePrefix("```")
        }
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.removeSuffix("```")
        }
        return trimmed.trim()
    }
}
