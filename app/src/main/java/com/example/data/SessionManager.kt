package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Secure Session Manager for authenticated user sessions.
 * Enforces persistent session storage and automatic expiration checks.
 */
class SessionManager(context: Context) {
  private val prefs: SharedPreferences =
    context.getSharedPreferences("olive_secure_auth_session", Context.MODE_PRIVATE)

  fun saveSession(token: String, userId: String, expiresAtMillis: Long) {
    prefs.edit()
      .putString(KEY_AUTH_TOKEN, token)
      .putString(KEY_USER_ID, userId)
      .putLong(KEY_EXPIRES_AT, expiresAtMillis)
      .apply()
  }

  fun getStoredToken(): String? = prefs.getString(KEY_AUTH_TOKEN, null)

  fun getStoredUserId(): String? = prefs.getString(KEY_USER_ID, null)

  fun getStoredExpiry(): Long = prefs.getLong(KEY_EXPIRES_AT, 0L)

  fun hasValidSession(): Boolean {
    val token = getStoredToken()
    val userId = getStoredUserId()
    val expiry = getStoredExpiry()
    if (token.isNullOrBlank() || userId.isNullOrBlank()) return false
    return System.currentTimeMillis() < expiry
  }

  fun clearSession() {
    prefs.edit().clear().apply()
  }

  companion object {
    private const val KEY_AUTH_TOKEN = "session_auth_token"
    private const val KEY_USER_ID = "session_user_id"
    private const val KEY_EXPIRES_AT = "session_expires_at"
  }
}
