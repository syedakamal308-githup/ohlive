package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.model.AccountState
import com.example.model.PrivacySettings
import com.example.model.RelationshipLevel
import com.example.model.User
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persistent Session Manager for OLIVE registered user sessions.
 * Stores persistent registration so the user is never asked to register repeatedly.
 * Remains permanently active until the user explicitly deletes their account or logs out.
 */
class SessionManager(context: Context) {
  private val prefs: SharedPreferences =
    context.getSharedPreferences("olive_secure_auth_session", Context.MODE_PRIVATE)

  fun saveSession(token: String, userId: String, expiresAtMillis: Long = Long.MAX_VALUE) {
    prefs.edit()
      .putString(KEY_AUTH_TOKEN, token)
      .putString(KEY_USER_ID, userId)
      .putLong(KEY_EXPIRES_AT, expiresAtMillis)
      .putBoolean(KEY_IS_REGISTERED, true)
      .apply()
    Log.i("OLIVE_AUTH", "SESSION_SAVED: userId=$userId, token=$token")
  }

  fun saveUser(user: User) {
    val token = getStoredToken() ?: "olive_session_${user.id}_${System.currentTimeMillis()}"
    val json = userToJson(user)
    prefs.edit()
      .putString(KEY_AUTH_TOKEN, token)
      .putString(KEY_USER_ID, user.id)
      .putString(KEY_PHONE_NUMBER, user.phone)
      .putString(KEY_DISPLAY_NAME, user.name)
      .putString(KEY_USERNAME, user.username)
      .putString(KEY_AVATAR_URL, user.avatarUrl)
      .putString(KEY_USER_JSON, json)
      .putBoolean(KEY_IS_REGISTERED, true)
      .putLong(KEY_EXPIRES_AT, Long.MAX_VALUE)
      .apply()

    saveRegisteredUserAccount(user)
    Log.i("OLIVE_AUTH", "SESSION_SAVED: userId=${user.id}, token=$token")
  }

  fun saveRegisteredUser(userId: String, phoneNumber: String, displayName: String) {
    val token = getStoredToken() ?: "olive_user_${userId}"
    prefs.edit()
      .putString(KEY_AUTH_TOKEN, token)
      .putString(KEY_USER_ID, userId)
      .putString(KEY_PHONE_NUMBER, phoneNumber)
      .putString(KEY_DISPLAY_NAME, displayName)
      .putLong(KEY_EXPIRES_AT, Long.MAX_VALUE)
      .putBoolean(KEY_IS_REGISTERED, true)
      .apply()
  }

  fun getStoredToken(): String? = prefs.getString(KEY_AUTH_TOKEN, null)

  fun getStoredUserId(): String? = prefs.getString(KEY_USER_ID, null)

  fun getStoredPhoneNumber(): String? = prefs.getString(KEY_PHONE_NUMBER, null)

  fun getStoredDisplayName(): String? = prefs.getString(KEY_DISPLAY_NAME, null)

  fun getStoredExpiry(): Long = prefs.getLong(KEY_EXPIRES_AT, Long.MAX_VALUE)

  fun getStoredUser(): User? {
    val jsonStr = prefs.getString(KEY_USER_JSON, null)
    if (!jsonStr.isNullOrBlank()) {
      val user = jsonToUser(jsonStr)
      if (user != null) {
        Log.i("OLIVE_AUTH", "SESSION_RESTORED: userId=${user.id}, name=${user.name}, phone=${user.phone}")
        return user
      }
    }

    val userId = getStoredUserId() ?: return null
    val phone = getStoredPhoneNumber() ?: ""
    val name = getStoredDisplayName() ?: "Olive User"
    val username = prefs.getString(KEY_USERNAME, "@user") ?: "@user"
    val avatarUrl = prefs.getString(KEY_AVATAR_URL, AnimeAvatarCatalog.avatars.first().avatarUrl)
      ?: AnimeAvatarCatalog.avatars.first().avatarUrl

    val user = User(
      id = userId,
      name = name,
      username = username,
      phone = phone,
      avatarUrl = avatarUrl,
      isOnline = true,
      status = "Available to chat",
      accountState = AccountState.ACTIVE,
    )
    Log.i("OLIVE_AUTH", "SESSION_RESTORED: userId=${user.id}, name=${user.name}, phone=${user.phone}")
    return user
  }

  fun isRegistered(): Boolean {
    val userId = getStoredUserId()
    return !userId.isNullOrBlank() && prefs.getBoolean(KEY_IS_REGISTERED, false)
  }

  fun hasValidSession(): Boolean {
    val userId = getStoredUserId()
    return !userId.isNullOrBlank()
  }

  fun clearSession() {
    prefs.edit()
      .remove(KEY_AUTH_TOKEN)
      .remove(KEY_USER_ID)
      .remove(KEY_USER_JSON)
      .remove(KEY_PHONE_NUMBER)
      .remove(KEY_DISPLAY_NAME)
      .remove(KEY_USERNAME)
      .remove(KEY_AVATAR_URL)
      .putBoolean(KEY_IS_REGISTERED, false)
      .apply()
  }

  fun deleteAccountData() {
    val userId = getStoredUserId()
    if (userId != null) {
      removeRegisteredUserAccount(userId)
    }
    prefs.edit().clear().apply()
  }

  fun saveRegisteredUserAccount(user: User) {
    try {
      val existingList = getAllRegisteredUsers().toMutableList()
      val index = existingList.indexOfFirst { it.id == user.id || it.phone == user.phone }
      if (index >= 0) {
        existingList[index] = user
      } else {
        existingList.add(user)
      }
      val array = JSONArray()
      for (u in existingList) {
        array.put(JSONObject(userToJson(u)))
      }
      prefs.edit().putString(KEY_ALL_REGISTERED_USERS, array.toString()).apply()
    } catch (e: Exception) {
      Log.e("OLIVE_AUTH", "Failed to save user into persistent registry", e)
    }
  }

  fun removeRegisteredUserAccount(userId: String) {
    try {
      val existingList = getAllRegisteredUsers().filter { it.id != userId }
      val array = JSONArray()
      for (u in existingList) {
        array.put(JSONObject(userToJson(u)))
      }
      prefs.edit().putString(KEY_ALL_REGISTERED_USERS, array.toString()).apply()
    } catch (e: Exception) {
      Log.e("OLIVE_AUTH", "Failed to remove user from persistent registry", e)
    }
  }

  fun getAllRegisteredUsers(): List<User> {
    val raw = prefs.getString(KEY_ALL_REGISTERED_USERS, null) ?: return emptyList()
    val users = mutableListOf<User>()
    try {
      val array = JSONArray(raw)
      for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        val u = jsonToUser(obj.toString())
        if (u != null) {
          users.add(u)
        }
      }
    } catch (e: Exception) {
      Log.e("OLIVE_AUTH", "Failed to parse registered users list", e)
    }
    return users
  }

  private fun userToJson(user: User): String {
    val obj = JSONObject()
    obj.put("id", user.id)
    obj.put("name", user.name)
    obj.put("username", user.username)
    obj.put("phone", user.phone)
    obj.put("countryFlag", user.countryFlag)
    obj.put("country", user.country)
    obj.put("avatarUrl", user.avatarUrl)
    obj.put("animeAvatarCategory", user.animeAvatarCategory)
    obj.put("profilePfpId", user.profilePfpId)
    obj.put("profilePfpName", user.profilePfpName)
    obj.put("profilePfpSeries", user.profilePfpSeries)
    obj.put("status", user.status)
    obj.put("isOnline", user.isOnline)
    obj.put("lastSeen", user.lastSeen)
    obj.put("bio", user.bio)
    obj.put("accountState", user.accountState.name)
    return obj.toString()
  }

  private fun jsonToUser(jsonStr: String): User? {
    return try {
      val obj = JSONObject(jsonStr)
      User(
        id = obj.optString("id", ""),
        name = obj.optString("name", "User"),
        username = obj.optString("username", "@user"),
        phone = obj.optString("phone", ""),
        countryFlag = obj.optString("countryFlag", "🌐"),
        country = obj.optString("country", "United States"),
        avatarUrl = obj.optString("avatarUrl", AnimeAvatarCatalog.avatars.first().avatarUrl),
        animeAvatarCategory = obj.optString("animeAvatarCategory", "Anime"),
        profilePfpId = obj.optString("profilePfpId", "naruto"),
        profilePfpName = obj.optString("profilePfpName", "Naruto Uzumaki"),
        profilePfpSeries = obj.optString("profilePfpSeries", "Naruto"),
        status = obj.optString("status", "Available to chat"),
        isOnline = obj.optBoolean("isOnline", true),
        lastSeen = obj.optString("lastSeen", "Active now"),
        bio = obj.optString("bio", "Hey there! I am using OLIVE."),
        accountState = try {
          AccountState.valueOf(obj.optString("accountState", "ACTIVE"))
        } catch (e: Exception) {
          AccountState.ACTIVE
        },
      )
    } catch (e: Exception) {
      Log.e("OLIVE_AUTH", "Failed to deserialize User JSON", e)
      null
    }
  }

  fun savePendingFriendInviteToken(token: String) {
    prefs.edit().putString(KEY_PENDING_FRIEND_INVITE_TOKEN, token.trim()).apply()
    Log.i("OLIVE_INVITE", "Persisted pending friend invite token: $token")
  }

  fun getPendingFriendInviteToken(): String? {
    val token = prefs.getString(KEY_PENDING_FRIEND_INVITE_TOKEN, null)?.trim()
    return if (!token.isNullOrBlank()) token else null
  }

  fun clearPendingFriendInviteToken() {
    prefs.edit().remove(KEY_PENDING_FRIEND_INVITE_TOKEN).apply()
    Log.i("OLIVE_INVITE", "Cleared pending friend invite token")
  }

  fun saveThemePreference(isDark: Boolean) {
    prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
    Log.i("OLIVE_THEME", "Saved theme preference: isDark=$isDark")
  }

  fun getThemePreference(default: Boolean = false): Boolean {
    return prefs.getBoolean(KEY_DARK_THEME, default)
  }

  companion object {
    private const val KEY_AUTH_TOKEN = "session_auth_token"
    private const val KEY_USER_ID = "session_user_id"
    private const val KEY_PHONE_NUMBER = "session_phone_number"
    private const val KEY_DISPLAY_NAME = "session_display_name"
    private const val KEY_USERNAME = "session_username"
    private const val KEY_AVATAR_URL = "session_avatar_url"
    private const val KEY_USER_JSON = "session_user_json"
    private const val KEY_EXPIRES_AT = "session_expires_at"
    private const val KEY_IS_REGISTERED = "session_is_registered"
    private const val KEY_ALL_REGISTERED_USERS = "session_all_registered_users"
    private const val KEY_PENDING_FRIEND_INVITE_TOKEN = "session_pending_friend_invite_token"
    private const val KEY_DARK_THEME = "session_dark_theme_pref"
  }
}
