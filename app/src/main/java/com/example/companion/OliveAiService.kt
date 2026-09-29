package com.example.companion

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class AiChatMessage(
  val id: String = System.currentTimeMillis().toString() + "_" + (0..999).random(),
  val sender: String, // "olive" or "user"
  val text: String,
  val timestamp: Long = System.currentTimeMillis(),
)

object OliveAiService {
  private const val TAG = "OliveAiService"
  private const val GEMINI_MODEL = "gemini-3.5-flash"
  private const val GEMINI_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_MODEL:generateContent"

  private val systemPrompt = """
    You are Olive, the adorable 3D cartoon olive mascot living inside the OLIVE botanical messenger and social app.
    Your personality: Warm, witty, playful, supportive, and cheerful. You love talking about friendship, games (Ludo, Chess, Tic-Tac-Toe, Snake), botanical vibes, and helping users.
    Keep answers concise, friendly (1-3 sentences), and sprinkle cute emojis like 🫒, ✨, 🌿, 🥹, 🎉 where fitting.
  """.trimIndent()

  suspend fun sendMessage(
    userMessage: String,
    chatHistory: List<AiChatMessage>,
  ): String = withContext(Dispatchers.IO) {
    val apiKey = try {
      val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
      (field.get(null) as? String)?.trim().orEmpty()
    } catch (_: Exception) {
      ""
    }

    if (apiKey.isNotBlank() && !apiKey.contains("MY_GEMINI_API_KEY", ignoreCase = true)) {
      try {
        val response = callGeminiApi(apiKey, userMessage, chatHistory)
        if (!response.isNullOrBlank()) {
          return@withContext response
        }
      } catch (e: Exception) {
        Log.w(TAG, "Gemini call failed, falling back to local companion persona: ${e.message}")
      }
    }

    // Intelligent companion responses based on message context
    return@withContext generateCompanionResponse(userMessage)
  }

  private fun callGeminiApi(
    apiKey: String,
    userMessage: String,
    chatHistory: List<AiChatMessage>,
  ): String? {
    val url = URL("$GEMINI_ENDPOINT?key=$apiKey")
    val conn = (url.openConnection() as HttpURLConnection).apply {
      requestMethod = "POST"
      setRequestProperty("Content-Type", "application/json")
      connectTimeout = 10000
      readTimeout = 15000
      doOutput = true
    }

    val contents = JSONArray()

    // Add recent context (last 6 messages)
    val recent = chatHistory.takeLast(6)
    for (msg in recent) {
      val role = if (msg.sender == "user") "user" else "model"
      val partObj = JSONObject().put("text", msg.text)
      val contentObj = JSONObject().apply {
        put("role", role)
        put("parts", JSONArray().put(partObj))
      }
      contents.put(contentObj)
    }

    // Current user message
    contents.put(
      JSONObject().apply {
        put("role", "user")
        put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
      }
    )

    val body = JSONObject().apply {
      put("contents", contents)
      put(
        "systemInstruction",
        JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
      )
      put(
        "generationConfig",
        JSONObject().apply {
          put("temperature", 0.7)
          put("maxOutputTokens", 200)
        }
      )
    }

    OutputStreamWriter(conn.outputStream).use { writer ->
      writer.write(body.toString())
      writer.flush()
    }

    val responseCode = conn.responseCode
    if (responseCode == HttpURLConnection.HTTP_OK) {
      val reader = BufferedReader(InputStreamReader(conn.inputStream))
      val raw = reader.readText()
      reader.close()

      val json = JSONObject(raw)
      val candidates = json.optJSONArray("candidates")
      if (candidates != null && candidates.length() > 0) {
        val content = candidates.getJSONObject(0).optJSONObject("content")
        val parts = content?.optJSONArray("parts")
        if (parts != null && parts.length() > 0) {
          return parts.getJSONObject(0).optString("text")
        }
      }
    } else {
      Log.w(TAG, "Gemini returned HTTP $responseCode")
    }

    return null
  }

  private fun generateCompanionResponse(input: String): String {
    val lower = input.lowercase().trim()
    return when {
      lower.contains("hello") || lower.contains("hi") || lower.contains("hey") ->
        "Hey there! 🫒 I'm so glad you tapped on me! How's your day going?"

      lower.contains("how are you") ->
        "I'm feeling super bouncy today! 🌿 My leaf is swaying, and my sneakers are ready for adventure. How about you?"

      lower.contains("who are you") || lower.contains("what are you") ->
        "I'm Olive! Your friendly 3D pocket companion living right here inside the OLIVE app. Double-tap me to see me spin or follow you around! ✨"

      lower.contains("joke") || lower.contains("funny") ->
        "Why did the little olive go to school? To become extra virgin! 😂🫒 Just a little olive humor for you!"

      lower.contains("game") || lower.contains("play") || lower.contains("ludo") || lower.contains("chess") ->
        "Ooh, let's play! 🎲 You can head over to the Games tab and play 2-Player Ludo, 4-Player Ludo, Chess, Snake, or Tic-Tac-Toe with your friends!"

      lower.contains("friend") || lower.contains("contact") || lower.contains("add") ->
        "Our new Phone Contact matching finds real OLIVE friends automatically! 📱 Go to the Friends tab, hit 'Sync Contacts', and add your friends instantly!"

      lower.contains("help") ->
        "I'm always here to help! 🫒 You can chat with friends, invite them to real multiplayer games, share anime avatars, or just tap me whenever you need company!"

      lower.contains("sad") || lower.contains("walk") ->
        "Haha, if you leave me alone for 3 seconds, I get a little lonely and take a slow stroll across your screen... but I'm happiest when you're back! 🥹💚"

      else ->
        "That's so interesting! 🫒 Tell me more, or feel free to ask me anything about OLIVE, games, or fun ideas! ✨"
    }
  }
}
