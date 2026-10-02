package com.example.ai

import android.graphics.Bitmap

/**
 * Supported models across the 9 required capabilities:
 * 1. Music: lyria-3-clip-preview (up to 30s clips), lyria-3-pro-preview (full-length tracks)
 * 2. Image: gemini-3.1-flash-image-preview (create & edit)
 * 3. Live Voice: gemini-3.8-live (Live API real-time conversations)
 * 4. Image-to-Video: veo-3.1-fast-generate-preview
 * 5. Search Grounding: gemini-3.5-flash with googleSearch tool
 * 6. Maps Grounding: gemini-3.5-flash with googleMaps tool
 * 7. Multi-turn Chat: gemini-3.1-pro-preview, gemini-3.5-flash, gemini-3.1-flash-lite
 * 8. Text-to-Video: veo-3.1-fast-generate-preview
 * 9. Audio Transcription: gemini-3.5-transcribe
 */
object GeminiModelNames {
  const val MUSIC_CLIP = "lyria-3-clip-preview"
  const val MUSIC_PRO = "lyria-3-pro-preview"
  const val IMAGE_FLASH = "gemini-3.1-flash-image-preview"
  const val LIVE_VOICE = "gemini-3.8-live"
  const val VEO_VIDEO_FAST = "veo-3.1-fast-generate-preview"
  const val CHAT_FLASH = "gemini-3.5-flash"
  const val CHAT_PRO = "gemini-3.1-pro-preview"
  const val CHAT_LITE = "gemini-3.1-flash-lite"
  const val TRANSCRIBE = "gemini-3.5-transcribe"
}

enum class AiChatRole(val label: String, val model: String, val systemPrompt: String) {
  OLIVE_MASCOT(
    label = "Olive Companion 🫒",
    model = GeminiModelNames.CHAT_FLASH,
    systemPrompt = "You are Olive, the adorable 3D mascot living inside the OLIVE messenger app. You are warm, cheerful, playful, and supportive. Use cute emojis like 🫒, 🌿, ✨.",
  ),
  ANIME_SAGE(
    label = "Anime Expert ⛩️",
    model = GeminiModelNames.CHAT_PRO,
    systemPrompt = "You are an encyclopedic anime and manga historian and otaku sage. You know deep lore, power scaling, creator backstories, and anime recommendations.",
  ),
  CODE_GURU(
    label = "Code Guru 💻",
    model = GeminiModelNames.CHAT_PRO,
    systemPrompt = "You are an expert software engineer and technical architect. Provide clean, idiomatic code, clear explanations, and modern software design advice.",
  ),
  QUICK_HELPER(
    label = "Fast Summarizer ⚡",
    model = GeminiModelNames.CHAT_LITE,
    systemPrompt = "You are an ultra-fast, concise assistant. Give clear bulleted points and brief answers with zero fluff.",
  ),
}

data class GroundingSource(
  val title: String,
  val url: String,
  val snippet: String? = null,
)

data class MapsLocationPin(
  val name: String,
  val address: String? = null,
  val rating: Float? = null,
  val placeUrl: String? = null,
)

data class AiStudioChatMessage(
  val id: String = System.currentTimeMillis().toString() + "_" + (0..999).random(),
  val sender: String, // "user" or "model"
  val text: String,
  val timestamp: Long = System.currentTimeMillis(),
  val modelUsed: String? = null,
  val searchSources: List<GroundingSource> = emptyList(),
  val mapPins: List<MapsLocationPin> = emptyList(),
  val imageUrl: String? = null,
  val audioBase64: String? = null,
  val isAudio: Boolean = false,
)

data class GeneratedMusicTrack(
  val id: String = System.currentTimeMillis().toString(),
  val prompt: String,
  val model: String,
  val isShortClip: Boolean,
  val audioDataUri: String,
  val createdAt: Long = System.currentTimeMillis(),
  val durationSeconds: Int = if (isShortClip) 30 else 120,
)

data class GeneratedAiImage(
  val id: String = System.currentTimeMillis().toString(),
  val prompt: String,
  val base64Data: String,
  val bitmap: Bitmap? = null,
  val aspectRatio: String = "1:1",
  val createdAt: Long = System.currentTimeMillis(),
)

data class GeneratedVeoVideo(
  val id: String = System.currentTimeMillis().toString(),
  val prompt: String,
  val model: String = GeminiModelNames.VEO_VIDEO_FAST,
  val aspectRatio: String = "16:9",
  val videoUrlOrData: String,
  val isFromImage: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)
