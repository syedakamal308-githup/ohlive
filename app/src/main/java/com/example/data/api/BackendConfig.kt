package com.example.data.api

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.BuildConfig

/**
 * Authoritative Centralized API Base URL Configuration for OLIVE.
 *
 * Requirements:
 * - Android Studio Emulator development default: http://10.0.2.2:5001/api/
 * - Easily configurable for physical Android phone testing (e.g. host LAN IP or adb reverse)
 * - Production builds MUST use an HTTPS backend URL and NEVER allow 127.0.0.1, localhost, or 10.0.2.2.
 */
object BackendConfig {

  private const val TAG = "BackendConfig"
  private const val PREFS_NAME = "olive_backend_config"
  private const val KEY_CUSTOM_URL = "custom_backend_url"

  // Centralized API Base URL constant and getter pointing to the live cloud backend
  const val CLOUD_API_BASE_URL = "https://ais-dev-u5kt3b234ljcu7q23osp53-230157807518.asia-southeast1.run.app/api/"
  const val DEFAULT_API_BASE_URL = CLOUD_API_BASE_URL

  // Authoritative deep-link & web URL base for Friend Invites (PRD Section 2, 4, 22)
  // Centralized web domain; never uses broken olivechat.app
  const val DEFAULT_INVITE_WEB_DOMAIN = "https://ais-dev-u5kt3b234ljcu7q23osp53-230157807518.asia-southeast1.run.app"

  val FRIEND_INVITE_BASE_URL: String
    get() {
      val base = getBaseUrl()
      return if (base.startsWith("https://")) {
        base.removeSuffix("/api/").removeSuffix("/api").removeSuffix("/")
      } else {
        DEFAULT_INVITE_WEB_DOMAIN
      }
    }

  fun buildFriendInviteLink(token: String): String = "$FRIEND_INVITE_BASE_URL/friend-request/$token"
  fun buildFriendJoinLink(userIdOrCode: String): String = "$FRIEND_INVITE_BASE_URL/join?id=$userIdOrCode"
  fun buildFriendDeepLink(token: String): String = "olive://friend-request/$token"
  fun buildJoinDeepLink(userIdOrCode: String): String = "olive://join?id=$userIdOrCode"

  fun formatWhatsAppInviteMessage(userName: String, inviteCode: String, inviteUrl: String): String {
    return "Hey! Join me on Olive using my invite code: $inviteCode or click here to connect: $inviteUrl"
  }

  // Alias for centralized API_BASE_URL access across the project
  val API_BASE_URL: String
    get() = getBaseUrl()

  /**
   * For physical Android phone testing on the same Wi-Fi network:
   * Set this to your development machine's local IP address,
   * e.g., "http://192.168.1.50:5001/api/"
   * Alternatively, run `adb reverse tcp:5001 tcp:5001` or call `setBaseUrl(...)`.
   */
  @Volatile
  var PHYSICAL_DEVICE_HOST: String? = null

  @Volatile
  private var activeBaseUrl: String = resolveInitialBaseUrl()

  private var sharedPreferences: SharedPreferences? = null

  fun init(context: Context) {
    if (sharedPreferences == null) {
      val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      sharedPreferences = prefs
      val savedUrl = prefs.getString(KEY_CUSTOM_URL, null)
      if (!savedUrl.isNullOrBlank()) {
        val clean = normalizeUrl(savedUrl)
        activeBaseUrl = clean
        Log.i("OLIVE_NETWORK", "[API_BASE_URL] Restored persisted backend URL: $activeBaseUrl")
      }
    }
  }

  private fun resolveInitialBaseUrl(): String {
    // Prefer physical device host if specified
    PHYSICAL_DEVICE_HOST?.let { host ->
      if (host.isNotBlank()) return normalizeUrl(host)
    }
    return DEFAULT_API_BASE_URL
  }

  /**
   * Returns the single authoritative API base URL to be used by all network services.
   */
  fun getBaseUrl(): String = activeBaseUrl

  /**
   * Updates the API base URL at runtime.
   * If running in production (Release build), rejects localhost / 127.0.0.1 / 10.0.2.2 / non-HTTPS.
   */
  fun setBaseUrl(newUrl: String, context: Context? = null) {
    val clean = normalizeUrl(newUrl)
    if (!BuildConfig.DEBUG && isDisallowedProductionUrl(clean)) {
      Log.e(TAG, "Security rule enforced: Disallowed URL '$clean' rejected in production. Must use HTTPS external server.")
      return
    }
    activeBaseUrl = clean
    Log.i(TAG, "API base URL updated to: $activeBaseUrl")

    try {
      val prefs = sharedPreferences ?: context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      prefs?.edit()?.putString(KEY_CUSTOM_URL, clean)?.apply()
    } catch (e: Exception) {
      Log.w(TAG, "Could not persist backend URL: ${e.message}")
    }
  }

  /**
   * Resets URL back to default.
   */
  fun resetToDefault() {
    activeBaseUrl = resolveInitialBaseUrl()
    sharedPreferences?.edit()?.remove(KEY_CUSTOM_URL)?.apply()
  }

  /**
   * Validates if a URL contains forbidden local/emulator loopbacks for production.
   */
  fun isDisallowedProductionUrl(url: String): Boolean {
    val lower = url.lowercase()
    return lower.contains("127.0.0.1") ||
      lower.contains("localhost") ||
      lower.contains("10.0.2.2") ||
      !lower.startsWith("https://")
  }

  fun normalizeUrl(url: String): String {
    val trimmed = url.trim()
    return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
  }
}
