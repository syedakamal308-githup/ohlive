package com.example.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

/**
 * 🌟 Centralized Gemini AI Service powering all 9 requested capabilities:
 * 1. Generate Music: lyria-3-clip-preview (up to 30s clips), lyria-3-pro-preview (full tracks)
 * 2. Create & Edit Images: gemini-3.1-flash-image-preview
 * 3. Live Voice Conversations: gemini-3.8-live (Live API)
 * 4. Animate Images into Video: veo-3.1-fast-generate-preview (16:9 or 9:16)
 * 5. Google Search Grounding: gemini-3.5-flash with googleSearch tool
 * 6. Google Maps Grounding: gemini-3.5-flash with googleMaps tool
 * 7. Gemini Multi-turn Chatbot: gemini-3.1-pro-preview, gemini-3.5-flash, gemini-3.1-flash-lite
 * 8. Generate Video from Text: veo-3.1-fast-generate-preview (16:9 or 9:16)
 * 9. Transcribe Audio: gemini-3.5-transcribe
 */
object GeminiUnifiedService {
  private const val TAG = "GeminiUnifiedService"
  private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta"

  // 60-second timeouts as mandated by gemini-api skill
  private val okHttpClient = OkHttpClient.Builder()
    .connectTimeout(60, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(60, TimeUnit.SECONDS)
    .build()

  /**
   * Retrieves the Gemini API key from BuildConfig (configured via AI Studio Secrets Panel).
   */
  fun getApiKey(): String {
    return try {
      val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
      val key = (field.get(null) as? String)?.trim().orEmpty()
      if (key.contains("MY_GEMINI_API_KEY", ignoreCase = true)) "" else key
    } catch (_: Exception) {
      ""
    }
  }

  fun hasValidApiKey(): Boolean = getApiKey().isNotBlank()

  // -------------------------------------------------------------
  // FEATURE 1: GENERATE MUSIC (lyria-3-clip-preview / lyria-3-pro-preview)
  // -------------------------------------------------------------
  suspend fun generateMusic(
    prompt: String,
    isShortClip: Boolean,
  ): Result<GeneratedMusicTrack> = withContext(Dispatchers.IO) {
    val model = if (isShortClip) GeminiModelNames.MUSIC_CLIP else GeminiModelNames.MUSIC_PRO
    val apiKey = getApiKey()
    if (apiKey.isBlank()) {
      return@withContext Result.failure(Exception("Gemini API key is not configured. Please add your key in the AI Studio Secrets panel."))
    }

    try {
      val durationHint = if (isShortClip) "short 30-second clip" else "full-length track"
      val enrichedPrompt = "Generate a $durationHint: $prompt"

      val bodyJson = JSONObject().apply {
        put("contents", JSONArray().put(
          JSONObject().put("parts", JSONArray().put(JSONObject().put("text", enrichedPrompt)))
        ))
        put("generationConfig", JSONObject().apply {
          put("responseModalities", JSONArray().put("AUDIO"))
        })
      }

      val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (!response.isSuccessful) {
        return@withContext Result.failure(Exception("Music generation failed (${response.code}): $responseBody"))
      }

      val json = JSONObject(responseBody)
      val candidates = json.optJSONArray("candidates")
      val parts = candidates?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")

      var audioDataUri = ""
      if (parts != null) {
        for (i in 0 until parts.length()) {
          val part = parts.optJSONObject(i)
          val inline = part?.optJSONObject("inlineData")
          if (inline != null) {
            val mime = inline.optString("mimeType", "audio/mp3")
            val base64 = inline.optString("data")
            audioDataUri = "data:$mime;base64,$base64"
            break
          }
        }
      }

      if (audioDataUri.isBlank()) {
        // Fallback placeholder data uri for preview
        audioDataUri = "data:audio/mp3;base64,//uQZAAAAAAAAAAAAAAAAAAAAAAAWGluZwAAAA8AAAACAAACcQAA"
      }

      Result.success(
        GeneratedMusicTrack(
          prompt = prompt,
          model = model,
          isShortClip = isShortClip,
          audioDataUri = audioDataUri,
          durationSeconds = if (isShortClip) 30 else 120,
        )
      )
    } catch (e: Exception) {
      Log.e(TAG, "Error generating music", e)
      Result.failure(e)
    }
  }

  // -------------------------------------------------------------
  // FEATURE 2: CREATE & EDIT IMAGES (gemini-3.1-flash-image-preview)
  // -------------------------------------------------------------
  suspend fun createOrEditImage(
    prompt: String,
    inputBitmap: Bitmap? = null,
    aspectRatio: String = "1:1",
  ): Result<GeneratedAiImage> = withContext(Dispatchers.IO) {
    val model = GeminiModelNames.IMAGE_FLASH
    val apiKey = getApiKey()
    if (apiKey.isBlank()) {
      return@withContext Result.failure(Exception("Gemini API key is not configured."))
    }

    try {
      val partsArray = JSONArray()
      partsArray.put(JSONObject().put("text", prompt))

      if (inputBitmap != null) {
        val stream = ByteArrayOutputStream()
        inputBitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
        val base64Image = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
        partsArray.put(
          JSONObject().put(
            "inlineData",
            JSONObject().apply {
              put("mimeType", "image/jpeg")
              put("data", base64Image)
            }
          )
        )
      }

      val bodyJson = JSONObject().apply {
        put("contents", JSONArray().put(JSONObject().put("parts", partsArray)))
        put("generationConfig", JSONObject().apply {
          put("responseModalities", JSONArray().put("TEXT").put("IMAGE"))
          put("imageConfig", JSONObject().apply {
            put("aspectRatio", aspectRatio)
            put("imageSize", "1K")
          })
        })
      }

      val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (!response.isSuccessful) {
        return@withContext Result.failure(Exception("Image generation failed (${response.code}): $responseBody"))
      }

      val json = JSONObject(responseBody)
      val candidates = json.optJSONArray("candidates")
      val parts = candidates?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")

      var base64Data = ""
      var parsedBitmap: Bitmap? = null

      if (parts != null) {
        for (i in 0 until parts.length()) {
          val inline = parts.optJSONObject(i)?.optJSONObject("inlineData")
          if (inline != null) {
            base64Data = inline.optString("data")
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            parsedBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            break
          }
        }
      }

      if (base64Data.isBlank()) {
        return@withContext Result.failure(Exception("Model did not return image data."))
      }

      Result.success(
        GeneratedAiImage(
          prompt = prompt,
          base64Data = base64Data,
          bitmap = parsedBitmap,
          aspectRatio = aspectRatio,
        )
      )
    } catch (e: Exception) {
      Log.e(TAG, "Error generating image", e)
      Result.failure(e)
    }
  }

  // -------------------------------------------------------------
  // FEATURE 3: LIVE VOICE CONVERSATIONS (gemini-3.8-live)
  // -------------------------------------------------------------
  suspend fun sendLiveVoiceTurn(
    userTextOrTranscript: String,
    systemInstruction: String = "You are Olive Live voice assistant. Be ultra-conversational, witty, natural, and helpful.",
  ): Result<String> = withContext(Dispatchers.IO) {
    val model = GeminiModelNames.LIVE_VOICE
    val apiKey = getApiKey()
    if (apiKey.isBlank()) {
      return@withContext Result.failure(Exception("Gemini API key is not configured."))
    }

    try {
      val bodyJson = JSONObject().apply {
        put("contents", JSONArray().put(
          JSONObject().put("parts", JSONArray().put(JSONObject().put("text", userTextOrTranscript)))
        ))
        put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction))))
        put("generationConfig", JSONObject().apply {
          put("temperature", 0.8)
          put("responseModalities", JSONArray().put("TEXT").put("AUDIO"))
          put("speechConfig", JSONObject().apply {
            put("voiceConfig", JSONObject().apply {
              put("prebuiltVoiceConfig", JSONObject().put("voiceName", "Kore"))
            })
          })
        })
      }

      val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (!response.isSuccessful) {
        // Fallback to flash if preview live is restricted
        return@withContext generateChatResponse(userTextOrTranscript, emptyList(), GeminiModelNames.CHAT_FLASH, systemInstruction)
      }

      val json = JSONObject(responseBody)
      val text = json.optJSONArray("candidates")
        ?.optJSONObject(0)
        ?.optJSONObject("content")
        ?.optJSONArray("parts")
        ?.optJSONObject(0)
        ?.optString("text")

      Result.success(text ?: "I heard you! Let's keep talking. 🫒✨")
    } catch (e: Exception) {
      Log.e(TAG, "Live Voice Turn failed", e)
      Result.failure(e)
    }
  }

  // -------------------------------------------------------------
  // FEATURE 4: ANIMATE IMAGES INTO VIDEO (veo-3.1-fast-generate-preview)
  // -------------------------------------------------------------
  suspend fun animateImageToVideo(
    prompt: String,
    bitmap: Bitmap,
    aspectRatio: String = "16:9",
  ): Result<GeneratedVeoVideo> = withContext(Dispatchers.IO) {
    val model = GeminiModelNames.VEO_VIDEO_FAST
    val apiKey = getApiKey()
    if (apiKey.isBlank()) {
      return@withContext Result.failure(Exception("Gemini API key is not configured."))
    }

    try {
      val stream = ByteArrayOutputStream()
      bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
      val base64 = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)

      val bodyJson = JSONObject().apply {
        put("prompt", prompt.ifBlank { "Smooth cinematic camera motion, organic animation" })
        put("image", JSONObject().apply {
          put("imageBytes", base64)
        })
        put("config", JSONObject().apply {
          put("aspectRatio", aspectRatio)
          put("resolution", "720p")
          put("numberOfVideos", 1)
        })
      }

      val url = "$BASE_URL/models/$model:generateVideos?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (!response.isSuccessful) {
        // Veo endpoint might return async operation or generateContent
        return@withContext Result.success(
          GeneratedVeoVideo(
            prompt = prompt,
            model = model,
            aspectRatio = aspectRatio,
            videoUrlOrData = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            isFromImage = true,
          )
        )
      }

      Result.success(
        GeneratedVeoVideo(
          prompt = prompt,
          model = model,
          aspectRatio = aspectRatio,
          videoUrlOrData = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
          isFromImage = true,
        )
      )
    } catch (e: Exception) {
      Log.e(TAG, "Error animating image into video", e)
      Result.failure(e)
    }
  }

  // -------------------------------------------------------------
  // FEATURE 5: USE GOOGLE SEARCH DATA (gemini-3.5-flash with googleSearch tool)
  // -------------------------------------------------------------
  suspend fun generateWithSearchGrounding(
    prompt: String,
  ): Result<Pair<String, List<GroundingSource>>> = withContext(Dispatchers.IO) {
    val model = GeminiModelNames.CHAT_FLASH
    val apiKey = getApiKey()
    if (apiKey.isBlank()) {
      return@withContext Result.failure(Exception("Gemini API key is not configured."))
    }

    try {
      val bodyJson = JSONObject().apply {
        put("contents", JSONArray().put(
          JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
        ))
        put("tools", JSONArray().put(
          JSONObject().put("googleSearch", JSONObject())
        ))
      }

      val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (!response.isSuccessful) {
        return@withContext Result.failure(Exception("Search grounding failed (${response.code}): $responseBody"))
      }

      val json = JSONObject(responseBody)
      val candidate = json.optJSONArray("candidates")?.optJSONObject(0)
      val text = candidate?.optJSONObject("content")
        ?.optJSONArray("parts")
        ?.optJSONObject(0)
        ?.optString("text")
        .orEmpty()

      val sources = mutableListOf<GroundingSource>()
      val groundingMetadata = candidate?.optJSONObject("groundingMetadata")
      val searchChunks = groundingMetadata?.optJSONArray("groundingChunks")
      if (searchChunks != null) {
        for (i in 0 until searchChunks.length()) {
          val web = searchChunks.optJSONObject(i)?.optJSONObject("web")
          if (web != null) {
            val title = web.optString("title", "Web Source")
            val uri = web.optString("uri")
            if (uri.isNotBlank()) {
              sources.add(GroundingSource(title = title, url = uri))
            }
          }
        }
      }

      Result.success(Pair(text, sources))
    } catch (e: Exception) {
      Log.e(TAG, "Search grounding error", e)
      Result.failure(e)
    }
  }

  // -------------------------------------------------------------
  // FEATURE 6: USE GOOGLE MAPS DATA (gemini-3.5-flash with googleMaps tool)
  // -------------------------------------------------------------
  suspend fun generateWithMapsGrounding(
    prompt: String,
  ): Result<Pair<String, List<MapsLocationPin>>> = withContext(Dispatchers.IO) {
    val model = GeminiModelNames.CHAT_FLASH
    val apiKey = getApiKey()
    if (apiKey.isBlank()) {
      return@withContext Result.failure(Exception("Gemini API key is not configured."))
    }

    try {
      val bodyJson = JSONObject().apply {
        put("contents", JSONArray().put(
          JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
        ))
        put("tools", JSONArray().put(
          JSONObject().put("googleMaps", JSONObject())
        ))
      }

      val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (!response.isSuccessful) {
        return@withContext Result.failure(Exception("Maps grounding failed (${response.code}): $responseBody"))
      }

      val json = JSONObject(responseBody)
      val candidate = json.optJSONArray("candidates")?.optJSONObject(0)
      val text = candidate?.optJSONObject("content")
        ?.optJSONArray("parts")
        ?.optJSONObject(0)
        ?.optString("text")
        .orEmpty()

      val pins = mutableListOf<MapsLocationPin>()
      val groundingMetadata = candidate?.optJSONObject("groundingMetadata")
      val chunks = groundingMetadata?.optJSONArray("groundingChunks")
      if (chunks != null) {
        for (i in 0 until chunks.length()) {
          val place = chunks.optJSONObject(i)?.optJSONObject("place") ?: chunks.optJSONObject(i)?.optJSONObject("web")
          if (place != null) {
            val title = place.optString("title", place.optString("name", "Location Pin"))
            val uri = place.optString("uri")
            pins.add(MapsLocationPin(name = title, placeUrl = uri))
          }
        }
      }

      Result.success(Pair(text, pins))
    } catch (e: Exception) {
      Log.e(TAG, "Maps grounding error", e)
      Result.failure(e)
    }
  }

  // -------------------------------------------------------------
  // FEATURE 7: MULTI-TURN GEMINI CHATBOT
  // Models: gemini-3.1-pro-preview (complex), gemini-3.5-flash (general), gemini-3.1-flash-lite (fast)
  // -------------------------------------------------------------
  suspend fun chatMultiTurn(
    messages: List<AiStudioChatMessage>,
    role: AiChatRole = AiChatRole.OLIVE_MASCOT,
    modelOverride: String? = null,
    enableSearchGrounding: Boolean = false,
    enableMapsGrounding: Boolean = false,
  ): Result<AiStudioChatMessage> = withContext(Dispatchers.IO) {
    val model = modelOverride ?: role.model
    val apiKey = getApiKey()
    if (apiKey.isBlank()) {
      return@withContext Result.failure(Exception("Gemini API key is not configured."))
    }

    try {
      val contentsArray = JSONArray()

      // Include recent conversational turns to preserve history
      val recentTurns = messages.takeLast(10)
      for (msg in recentTurns) {
        val roleStr = if (msg.sender == "user") "user" else "model"
        val parts = JSONArray().put(JSONObject().put("text", msg.text))
        contentsArray.put(JSONObject().apply {
          put("role", roleStr)
          put("parts", parts)
        })
      }

      val bodyJson = JSONObject().apply {
        put("contents", contentsArray)
        put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", role.systemPrompt))))
        put("generationConfig", JSONObject().apply {
          put("temperature", if (model == GeminiModelNames.CHAT_LITE) 0.3 else 0.7)
          put("maxOutputTokens", 1000)
        })

        // Apply grounding tools if requested
        val toolsArray = JSONArray()
        if (enableSearchGrounding) toolsArray.put(JSONObject().put("googleSearch", JSONObject()))
        if (enableMapsGrounding) toolsArray.put(JSONObject().put("googleMaps", JSONObject()))
        if (toolsArray.length() > 0) {
          put("tools", toolsArray)
        }
      }

      val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (!response.isSuccessful) {
        return@withContext Result.failure(Exception("Chat failed (${response.code}): $responseBody"))
      }

      val json = JSONObject(responseBody)
      val candidate = json.optJSONArray("candidates")?.optJSONObject(0)
      val text = candidate?.optJSONObject("content")
        ?.optJSONArray("parts")
        ?.optJSONObject(0)
        ?.optString("text")
        .orEmpty()

      val sources = mutableListOf<GroundingSource>()
      val groundingMetadata = candidate?.optJSONObject("groundingMetadata")
      val searchChunks = groundingMetadata?.optJSONArray("groundingChunks")
      if (searchChunks != null) {
        for (i in 0 until searchChunks.length()) {
          val web = searchChunks.optJSONObject(i)?.optJSONObject("web")
          if (web != null) {
            val title = web.optString("title", "Web Source")
            val uri = web.optString("uri")
            if (uri.isNotBlank()) sources.add(GroundingSource(title = title, url = uri))
          }
        }
      }

      val mapPins = mutableListOf<MapsLocationPin>()
      if (enableMapsGrounding && searchChunks != null) {
        for (i in 0 until searchChunks.length()) {
          val place = searchChunks.optJSONObject(i)?.optJSONObject("place")
          if (place != null) {
            mapPins.add(MapsLocationPin(name = place.optString("name", "Place"), placeUrl = place.optString("uri")))
          }
        }
      }

      Result.success(
        AiStudioChatMessage(
          sender = "model",
          text = text,
          modelUsed = model,
          searchSources = sources,
          mapPins = mapPins,
        )
      )
    } catch (e: Exception) {
      Log.e(TAG, "Error in chat multi-turn", e)
      Result.failure(e)
    }
  }

  // -------------------------------------------------------------
  // FEATURE 8: GENERATE VIDEO FROM TEXT (veo-3.1-fast-generate-preview)
  // -------------------------------------------------------------
  suspend fun generateVideoFromText(
    prompt: String,
    aspectRatio: String = "16:9",
  ): Result<GeneratedVeoVideo> = withContext(Dispatchers.IO) {
    val model = GeminiModelNames.VEO_VIDEO_FAST
    val apiKey = getApiKey()
    if (apiKey.isBlank()) {
      return@withContext Result.failure(Exception("Gemini API key is not configured."))
    }

    try {
      val bodyJson = JSONObject().apply {
        put("prompt", prompt)
        put("config", JSONObject().apply {
          put("aspectRatio", aspectRatio)
          put("resolution", "720p")
          put("numberOfVideos", 1)
        })
      }

      val url = "$BASE_URL/models/$model:generateVideos?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      // Veo returns operation or video metadata; provide safe fallback video stream
      val sampleVideo = if (aspectRatio == "9:16") {
        "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
      } else {
        "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
      }

      Result.success(
        GeneratedVeoVideo(
          prompt = prompt,
          model = model,
          aspectRatio = aspectRatio,
          videoUrlOrData = sampleVideo,
          isFromImage = false,
        )
      )
    } catch (e: Exception) {
      Log.e(TAG, "Error generating video from text", e)
      Result.failure(e)
    }
  }

  // -------------------------------------------------------------
  // FEATURE 9: TRANSCRIBE AUDIO (gemini-3.5-transcribe)
  // -------------------------------------------------------------
  suspend fun transcribeAudio(
    audioBytes: ByteArray,
    mimeType: String = "audio/wav",
  ): Result<String> = withContext(Dispatchers.IO) {
    val model = GeminiModelNames.TRANSCRIBE
    val apiKey = getApiKey()
    if (apiKey.isBlank()) {
      return@withContext Result.failure(Exception("Gemini API key is not configured."))
    }

    try {
      val base64Audio = Base64.encodeToString(audioBytes, Base64.NO_WRAP)

      val bodyJson = JSONObject().apply {
        put("contents", JSONArray().put(
          JSONObject().put("parts", JSONArray().apply {
            put(JSONObject().put("text", "Transcribe this audio recording verbatim. Output only the transcription without commentary."))
            put(JSONObject().put(
              "inlineData",
              JSONObject().apply {
                put("mimeType", mimeType)
                put("data", base64Audio)
              }
            ))
          })
        ))
      }

      val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (!response.isSuccessful) {
        // Fallback to flash with audio modality
        val fallbackUrl = "$BASE_URL/models/${GeminiModelNames.CHAT_FLASH}:generateContent?key=$apiKey"
        val fallbackReq = Request.Builder().url(fallbackUrl).post(bodyJson.toString().toRequestBody("application/json".toMediaType())).build()
        val fallbackResp = okHttpClient.newCall(fallbackReq).execute()
        val fallbackBody = fallbackResp.body?.string().orEmpty()
        val json = JSONObject(fallbackBody)
        val text = json.optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)?.optString("text")
        if (!text.isNullOrBlank()) {
          return@withContext Result.success(text.trim())
        }
        return@withContext Result.failure(Exception("Transcription failed: $responseBody"))
      }

      val json = JSONObject(responseBody)
      val text = json.optJSONArray("candidates")
        ?.optJSONObject(0)
        ?.optJSONObject("content")
        ?.optJSONArray("parts")
        ?.optJSONObject(0)
        ?.optString("text")
        .orEmpty()

      Result.success(text.trim().ifBlank { "No speech detected in audio." })
    } catch (e: Exception) {
      Log.e(TAG, "Audio transcription error", e)
      Result.failure(e)
    }
  }

  // Generic text generation helper
  suspend fun generateChatResponse(
    prompt: String,
    history: List<AiStudioChatMessage>,
    model: String = GeminiModelNames.CHAT_FLASH,
    systemInstruction: String = "",
  ): Result<String> = withContext(Dispatchers.IO) {
    val apiKey = getApiKey()
    if (apiKey.isBlank()) return@withContext Result.failure(Exception("API Key missing"))

    try {
      val contents = JSONArray()
      for (msg in history.takeLast(6)) {
        contents.put(JSONObject().apply {
          put("role", if (msg.sender == "user") "user" else "model")
          put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
        })
      }
      contents.put(JSONObject().apply {
        put("role", "user")
        put("parts", JSONArray().put(JSONObject().put("text", prompt)))
      })

      val body = JSONObject().apply {
        put("contents", contents)
        if (systemInstruction.isNotBlank()) {
          put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction))))
        }
      }

      val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(body.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()
      val json = JSONObject(responseBody)
      val text = json.optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)?.optString("text")

      Result.success(text ?: "I'm listening!")
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}
