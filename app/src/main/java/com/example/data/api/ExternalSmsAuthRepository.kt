package com.example.data.api

import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.example.model.User
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

fun UserProfileDto.toUser(): User {
  return User(
    id = userId,
    name = displayName,
    username = username,
    phone = phoneNumber ?: "",
    country = country ?: "United States",
    countryFlag = country?.let { c ->
      when {
        c.contains("Pakistan", ignoreCase = true) -> "🇵🇰"
        c.contains("United States", ignoreCase = true) -> "🇺🇸"
        c.contains("United Kingdom", ignoreCase = true) -> "🇬🇧"
        c.contains("Canada", ignoreCase = true) -> "🇨🇦"
        c.contains("Germany", ignoreCase = true) -> "🇩🇪"
        c.contains("Japan", ignoreCase = true) -> "🇯🇵"
        c.contains("India", ignoreCase = true) -> "🇮🇳"
        c.contains("Australia", ignoreCase = true) -> "🇦🇺"
        else -> "🌐"
      }
    } ?: "🌐",
    avatarUrl = if (!profileImage.isNullOrBlank()) profileImage else "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
    bio = bio ?: "",
    membership = membership,
    onlineStatus = onlineStatus,
    isOnline = onlineStatus.equals("ONLINE", ignoreCase = true),
    lastSeen = if (onlineStatus.equals("ONLINE", ignoreCase = true)) "Active now" else "Last seen recently",
    lastSeenTimestamp = lastSeen,
    createdAt = createdAt,
    updatedAt = updatedAt,
    relationshipStatus = relationshipStatus,
  )
}

sealed interface SendOtpResult {
  data class Success(val message: String, val cooldownSeconds: Int) : SendOtpResult
  data class ProviderNotConfigured(val message: String) : SendOtpResult
  data class RateLimited(val message: String, val cooldownRemaining: Int? = null) : SendOtpResult
  data class InvalidPhone(val message: String) : SendOtpResult
  data class NetworkError(val message: String) : SendOtpResult
  data class Failure(val message: String) : SendOtpResult
}

sealed interface VerifyOtpResultDto {
  data class Success(
    val sessionToken: String,
    val userId: String,
    val phoneNumber: String,
    val expiresAt: Long,
    val hasProfile: Boolean = false,
    val user: User? = null,
  ) : VerifyOtpResultDto
  data class InvalidCode(val message: String) : VerifyOtpResultDto
  data class Expired(val message: String) : VerifyOtpResultDto
  data class TooManyAttempts(val message: String) : VerifyOtpResultDto
  data class ProviderNotConfigured(val message: String) : VerifyOtpResultDto
  data class NetworkError(val message: String) : VerifyOtpResultDto
  data class Failure(val message: String) : VerifyOtpResultDto
}

/**
 * Authoritative Client for the Secure SMS OTP Backend.
 * All SMS requests route through the backend service; no SMS provider secrets
 * are embedded in the Android application.
 */
object ExternalSmsAuthRepository {

  private const val TAG = "ExternalSmsAuth"

  // Centralized API Base URL configuration - dynamically synced with BackendConfig
  private var currentBaseUrl: String = BackendConfig.getBaseUrl()

  private fun ensureCurrentBaseUrl(): String {
    val configured = BackendConfig.getBaseUrl()
    if (configured != currentBaseUrl) {
      currentBaseUrl = configured
      apiService = createService(configured)
      Log.i("OLIVE_NETWORK", "[BASE_URL SYNC] Synchronized base URL to: $currentBaseUrl")
    }
    return currentBaseUrl
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(4, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .writeTimeout(10, TimeUnit.SECONDS)
    .addInterceptor { chain ->
      val request = chain.request()
      val url = request.url.toString()
      val method = request.method
      Log.i("OLIVE_NETWORK", "[API_BASE_URL] Active target: ${BackendConfig.getBaseUrl()} | Request: $method $url")
      try {
        val response = chain.proceed(request)
        Log.i("OLIVE_NETWORK", "[HTTP RESPONSE] $method $url -> HTTP ${response.code} ${response.message}")
        response
      } catch (e: UnknownHostException) {
        Log.e("OLIVE_NETWORK", "[DNS_ERROR] DNS address could not be found for host: ${request.url.host} ($url)")
        throw e
      } catch (e: ConnectException) {
        Log.e("OLIVE_NETWORK", "[BACKEND_UNAVAILABLE] Backend server unavailable or unreachable at $url: ${e.message}")
        throw e
      } catch (e: SocketTimeoutException) {
        Log.e("OLIVE_NETWORK", "[NETWORK_ERROR] Connection timed out for $url: ${e.message}")
        throw e
      } catch (e: Exception) {
        Log.e("OLIVE_NETWORK", "[NETWORK_ERROR] Network failure during $method $url: ${e.message}")
        throw e
      }
    }
    .build()

  private fun createService(baseUrl: String): BackendOtpApiService {
    return Retrofit.Builder()
      .baseUrl(baseUrl)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(BackendOtpApiService::class.java)
  }

  private var apiService: BackendOtpApiService = createService(currentBaseUrl)

  /**
   * Updates backend URL and recreates API service instance.
   */
  fun setBackendUrl(url: String) {
    BackendConfig.setBaseUrl(url)
    currentBaseUrl = BackendConfig.getBaseUrl()
    apiService = createService(currentBaseUrl)
    Log.i("OLIVE_NETWORK", "Backend URL updated to: $currentBaseUrl")
  }

  fun getBackendUrl(): String = BackendConfig.getBaseUrl()

  /**
   * Health check to verify communication with the backend service.
   * Queries GET /api/health
   */
  suspend fun checkHealth(customUrl: String? = null): Pair<Boolean, Throwable?> = withContext(Dispatchers.IO) {
    val baseUrl = if (!customUrl.isNullOrBlank()) {
      BackendConfig.normalizeUrl(customUrl)
    } else {
      ensureCurrentBaseUrl()
    }
    val endpoint = "${baseUrl}health"
    val service = if (!customUrl.isNullOrBlank()) createService(baseUrl) else apiService
    Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] Checking backend health at: $endpoint")
    try {
      val response = service.checkHealth()
      val statusCode = response.code()
      Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] GET $endpoint -> HTTP Status: $statusCode")
      if (response.isSuccessful && response.body() != null) {
        val health = response.body()!!
        Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] Health Check OK: service=${health.service}, status=${health.status}, providerConfigured=${health.providerConfigured}")
        val ok = health.success || health.status.equals("running", ignoreCase = true) || health.status.equals("ok", ignoreCase = true)
        Pair(ok, null)
      } else {
        val err = response.errorBody()?.string() ?: "Empty body"
        Log.w("OLIVE_NETWORK", "[DIAGNOSTIC] Health check failed with HTTP $statusCode: $err")
        Pair(false, RuntimeException("HTTP $statusCode: $err"))
      }
    } catch (e: ConnectException) {
      Log.w("OLIVE_NETWORK", "[HEALTH CHECK] Backend unreachable at $endpoint: ${e.message}")
      Pair(false, e)
    } catch (e: SocketTimeoutException) {
      Log.w("OLIVE_NETWORK", "[HEALTH CHECK] Health check timed out connecting to $endpoint: ${e.message}")
      Pair(false, e)
    } catch (e: UnknownHostException) {
      Log.w("OLIVE_NETWORK", "[HEALTH CHECK] Unknown host for $endpoint: ${e.message}")
      Pair(false, e)
    } catch (e: Exception) {
      Log.w("OLIVE_NETWORK", "[HEALTH CHECK] Health check error for $endpoint (${e.javaClass.simpleName}): ${e.message}")
      Pair(false, e)
    }
  }

  /**
   * Dispatches a real SMS OTP via the Secure Backend.
   * Phone number must be in E.164 format (+ followed by country calling code and number).
   * Verifies backend communication prior to sending.
   */
  suspend fun sendOtp(e164PhoneNumber: String): SendOtpResult = withContext(Dispatchers.IO) {
    val baseUrl = ensureCurrentBaseUrl()
    val endpoint = "${baseUrl}auth/send-otp"
    Log.i("OLIVE_NETWORK", "========================================")
    Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] SEND OTP REQUEST INITIATED")
    Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] Target Base URL: $baseUrl")
    Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] Target Endpoint: $endpoint")
    Log.i("OLIVE_NETWORK", "========================================")

    // 1. Health check: make sure app can communicate with backend before sending OTP
    val (isHealthy, healthException) = checkHealth()
    if (!isHealthy) {
      Log.w("OLIVE_NETWORK", "[DIAGNOSTIC] Health check failed before sending OTP to $baseUrl: ${healthException?.message}")
      val detailedMsg = when (healthException) {
        is ConnectException -> "SMS backend server is unreachable at $baseUrl. Please verify the server is running or configure the server URL."
        is SocketTimeoutException -> "SMS backend timed out connecting to $baseUrl."
        else -> "SMS backend connection failed (${healthException?.message ?: "unreachable"})."
      }
      return@withContext SendOtpResult.NetworkError(detailedMsg)
    }

    val request = SendOtpRequest(phoneNumber = e164PhoneNumber)

    try {
      Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] Sending POST $endpoint")
      val response = apiService.sendOtp(request)
      val statusCode = response.code()
      Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] POST $endpoint -> HTTP Status: $statusCode")
      if (response.isSuccessful) {
        val body = response.body()
        Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] OTP Send response: success=${body?.success}, cooldownSeconds=${body?.cooldownSeconds}")
        if (body != null && body.success) {
          return@withContext SendOtpResult.Success(
            message = body.message ?: "Verification code sent to your phone.",
            cooldownSeconds = body.cooldownSeconds ?: 60,
          )
        } else {
          val errorMsg = body?.error ?: "Unable to send verification SMS."
          Log.w("OLIVE_NETWORK", "[DIAGNOSTIC] Send OTP failure: $errorMsg")
          return@withContext SendOtpResult.Failure(errorMsg)
        }
      }

      // Handle HTTP error responses
      val errorBodyString = response.errorBody()?.string() ?: ""
      Log.w("OLIVE_NETWORK", "[DIAGNOSTIC] POST $endpoint HTTP $statusCode Error Body: $errorBodyString")
      val parsedJson = try { JSONObject(errorBodyString) } catch (e: Exception) { null }
      val errorCode = parsedJson?.optString("code") ?: ""
      val errorMsg = parsedJson?.optString("error") ?: "Unable to send verification SMS."
      val cooldown = parsedJson?.optInt("cooldownRemaining", 0)?.takeIf { it > 0 }

      return@withContext when {
        errorCode == "PROVIDER_NOT_CONFIGURED" || statusCode == 503 -> {
          SendOtpResult.ProviderNotConfigured(
            errorMsg.ifEmpty {
              "External SMS provider is not configured on the backend. Please set TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN, and TWILIO_VERIFY_SERVICE_SID."
            }
          )
        }
        statusCode == 429 -> {
          SendOtpResult.RateLimited(errorMsg, cooldown)
        }
        statusCode == 400 && (errorMsg.contains("format", ignoreCase = true) || errorMsg.contains("phone", ignoreCase = true)) -> {
          SendOtpResult.InvalidPhone(errorMsg)
        }
        else -> {
          SendOtpResult.Failure(errorMsg)
        }
      }
    } catch (e: ConnectException) {
      Log.w("OLIVE_NETWORK", "[CONNECTION UNAVAILABLE] POST $endpoint failed: ${e.message}")
      SendOtpResult.NetworkError("Cannot reach SMS backend at $baseUrl. Verify server is running.")
    } catch (e: SocketTimeoutException) {
      Log.w("OLIVE_NETWORK", "[TIMEOUT ERROR] POST $endpoint timed out: ${e.message}")
      SendOtpResult.NetworkError("SMS backend timed out connecting to $baseUrl")
    } catch (e: UnknownHostException) {
      Log.w("OLIVE_NETWORK", "[UNKNOWN HOST ERROR] Unknown host for $endpoint: ${e.message}")
      SendOtpResult.NetworkError("SMS backend host unknown: $baseUrl")
    } catch (e: Exception) {
      Log.w("OLIVE_NETWORK", "[NETWORK ERROR] POST $endpoint error: ${e.message}")
      SendOtpResult.NetworkError("SMS backend error: ${e.message}")
    }
  }

  /**
   * Verifies the 6-digit OTP code against the backend external SMS provider (Twilio Verify).
   * All verification decisions are authoritative and computed on the backend.
   */
  suspend fun verifyOtp(e164PhoneNumber: String, code: String): VerifyOtpResultDto = withContext(Dispatchers.IO) {
    val baseUrl = ensureCurrentBaseUrl()
    val endpoint = "${baseUrl}auth/verify-otp"
    Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] POST $endpoint (Verifying OTP)")
    val request = VerifyOtpRequest(phoneNumber = e164PhoneNumber, code = code)

    try {
      val response = apiService.verifyOtp(request)
      val statusCode = response.code()
      Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] POST $endpoint -> HTTP Status: $statusCode")
      if (response.isSuccessful) {
        val body = response.body()
        Log.i("OLIVE_NETWORK", "[DIAGNOSTIC] Verify Response: success=${body?.success}, verified=${body?.verified}")
        if (body != null && body.success && body.verified == true && body.sessionToken != null) {
          val userObj = body.user?.toUser()
          return@withContext VerifyOtpResultDto.Success(
            sessionToken = body.sessionToken,
            userId = body.userId ?: "u_${e164PhoneNumber.filter { it.isDigit() }}",
            phoneNumber = body.phoneNumber ?: e164PhoneNumber,
            expiresAt = body.expiresAt ?: (System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000),
            hasProfile = body.hasProfile == true,
            user = userObj,
          )
        } else {
          return@withContext VerifyOtpResultDto.InvalidCode("Invalid verification code. Please try again.")
        }
      }

      // Handle error responses
      val errorBodyString = response.errorBody()?.string() ?: ""
      Log.w("OLIVE_NETWORK", "[DIAGNOSTIC] POST $endpoint HTTP $statusCode Error Body: $errorBodyString")
      val parsedJson = try { JSONObject(errorBodyString) } catch (e: Exception) { null }
      val errorCode = parsedJson?.optString("code") ?: ""
      val errorMsg = parsedJson?.optString("error") ?: "Invalid verification code. Please try again."

      return@withContext when {
        errorCode == "PROVIDER_NOT_CONFIGURED" || statusCode == 503 -> {
          VerifyOtpResultDto.ProviderNotConfigured(
            errorMsg.ifEmpty {
              "External SMS provider is not configured on the backend. Please set TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN, and TWILIO_VERIFY_SERVICE_SID."
            }
          )
        }
        statusCode == 429 || errorMsg.contains("Too many", ignoreCase = true) -> {
          VerifyOtpResultDto.TooManyAttempts(errorMsg)
        }
        errorMsg.contains("expired", ignoreCase = true) -> {
          VerifyOtpResultDto.Expired(errorMsg)
        }
        else -> {
          VerifyOtpResultDto.InvalidCode("Invalid verification code. Please try again.")
        }
      }
    } catch (e: ConnectException) {
      Log.w("OLIVE_NETWORK", "[CONNECTION UNAVAILABLE] POST $endpoint failed: ${e.message}")
      VerifyOtpResultDto.NetworkError("Cannot reach SMS backend at $baseUrl. Verify server is running.")
    } catch (e: SocketTimeoutException) {
      Log.w("OLIVE_NETWORK", "[TIMEOUT ERROR] POST $endpoint timed out: ${e.message}")
      VerifyOtpResultDto.NetworkError("SMS backend timed out connecting to $baseUrl")
    } catch (e: UnknownHostException) {
      Log.w("OLIVE_NETWORK", "[UNKNOWN HOST ERROR] Unknown host for $endpoint: ${e.message}")
      VerifyOtpResultDto.NetworkError("SMS backend host unknown: $baseUrl")
    } catch (e: Exception) {
      Log.w("OLIVE_NETWORK", "[NETWORK ERROR] POST $endpoint error: ${e.message}")
      VerifyOtpResultDto.NetworkError("SMS backend error: ${e.message}")
    }
  }

  /**
   * Validates stored session token with the backend and returns profile if active.
   */
  suspend fun validateSessionDetailed(sessionToken: String): ValidateSessionResponse? = withContext(Dispatchers.IO) {
    try {
      val response = apiService.validateSession(ValidateSessionRequest(sessionToken))
      if (response.isSuccessful) response.body() else null
    } catch (e: Exception) {
      Log.w(TAG, "Failed to validate session with backend: ${e.message}")
      null
    }
  }

  suspend fun validateSession(sessionToken: String): Boolean {
    return validateSessionDetailed(sessionToken)?.valid == true
  }

  /**
   * Securely logs out and invalidates session token on backend.
   */
  suspend fun logout(sessionToken: String) = withContext(Dispatchers.IO) {
    try {
      apiService.logout(LogoutRequest(sessionToken))
    } catch (e: Exception) {
      Log.w(TAG, "Failed to send logout request to backend: ${e.message}")
    }
  }

  /**
   * Registers a real user permanently in the shared backend database (PRD Section 1).
   * Normalizes phone number, stores user record, and retrieves active session token.
   */
  suspend fun registerUserDirect(
    userId: String,
    name: String,
    phone: String,
    avatarUrl: String,
    username: String,
    country: String = "Pakistan",
    bio: String = "Hey there! I am using OLIVE.",
  ): Result<Pair<User, String>> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val normalized = com.example.data.RealBackendRepository.normalizePhone(phone)
      val req = RegisterUserRequest(
        userId = userId,
        name = name,
        displayName = name,
        phoneNumber = phone,
        phoneNumberNormalized = normalized,
        profilePicture = avatarUrl,
        avatarUrl = avatarUrl,
        username = username,
        country = country,
        bio = bio,
      )
      val response = apiService.registerUser(req)
      if (response.isSuccessful && response.body() != null && response.body()!!.success) {
        val body = response.body()!!
        val user = body.user?.toUser() ?: User(
          id = body.userId ?: userId,
          name = name,
          username = username,
          phone = normalized,
          avatarUrl = avatarUrl,
          isOnline = true,
          status = "Available to chat",
        )
        val token = body.sessionToken ?: "olive_session_${user.id}_${System.currentTimeMillis()}"
        Result.success(Pair(user, token))
      } else {
        val err = response.body()?.error ?: response.errorBody()?.string() ?: "Registration failed."
        Result.failure(Exception(err))
      }
    } catch (e: Exception) {
      Log.e(TAG, "Backend registerUserDirect error", e)
      Result.failure(e)
    }
  }

  // =========================================================================
  // --- USER PROFILE & USER DATABASE CLIENT METHODS (PRD PART 2) ---
  // =========================================================================

  /**
   * Checks if a username is available on the backend (PRD Section 6)
   */
  suspend fun checkUsername(username: String, currentUserId: String? = null): CheckUsernameResponse = withContext(Dispatchers.IO) {
    try {
      val response = apiService.checkUsername(username, currentUserId)
      if (response.isSuccessful && response.body() != null) {
        response.body()!!
      } else {
        CheckUsernameResponse(
          success = false,
          available = false,
          message = "Unable to verify username availability.",
        )
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error checking username: ${e.message}")
      CheckUsernameResponse(
        success = false,
        available = false,
        message = "Server connection error.",
      )
    }
  }

  /**
   * Retrieves authenticated user's profile from the backend (PRD Section 16)
   */
  suspend fun getMyProfile(sessionToken: String): User? = withContext(Dispatchers.IO) {
    try {
      val response = apiService.getMyProfile("Bearer $sessionToken")
      if (response.isSuccessful && response.body()?.user != null) {
        response.body()!!.user!!.toUser()
      } else {
        null
      }
    } catch (e: Exception) {
      Log.w(TAG, "Failed to fetch my profile: ${e.message}")
      null
    }
  }

  /**
   * Retrieves public profile for a specific user ID (PRD Section 4 & 8)
   */
  suspend fun getUserProfile(userId: String, sessionToken: String? = null): User? = withContext(Dispatchers.IO) {
    try {
      val authHeader = sessionToken?.let { "Bearer $it" }
      val response = apiService.getUserProfile(userId, authHeader)
      if (response.isSuccessful && response.body()?.user != null) {
        response.body()!!.user!!.toUser()
      } else {
        null
      }
    } catch (e: Exception) {
      Log.w(TAG, "Failed to fetch user profile for $userId: ${e.message}")
      null
    }
  }

  /**
   * First-time profile creation after OTP verification (PRD Section 2 & 3)
   */
  suspend fun saveProfile(
    sessionToken: String,
    username: String,
    displayName: String,
    bio: String,
    country: String,
    profileImage: String,
  ): Result<User> = withContext(Dispatchers.IO) {
    try {
      val request = SaveProfileRequest(
        username = username,
        displayName = displayName,
        bio = bio,
        country = country,
        profileImage = profileImage,
      )
      val response = apiService.saveProfile("Bearer $sessionToken", request)
      if (response.isSuccessful && response.body()?.user != null) {
        Result.success(response.body()!!.user!!.toUser())
      } else {
        val errorMsg = response.errorBody()?.string()?.let {
          try { JSONObject(it).optString("error") } catch (e: Exception) { null }
        } ?: response.body()?.error ?: "Failed to save profile."
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error saving profile", e)
      Result.failure(e)
    }
  }

  /**
   * Updates authenticated user's profile (PRD Section 5 & 15)
   */
  suspend fun updateProfile(
    sessionToken: String,
    username: String,
    displayName: String,
    bio: String,
    country: String,
    profileImage: String,
  ): Result<User> = withContext(Dispatchers.IO) {
    try {
      val request = SaveProfileRequest(
        username = username,
        displayName = displayName,
        bio = bio,
        country = country,
        profileImage = profileImage,
      )
      val response = apiService.updateProfile("Bearer $sessionToken", request)
      if (response.isSuccessful && response.body()?.user != null) {
        Result.success(response.body()!!.user!!.toUser())
      } else {
        val errorMsg = response.errorBody()?.string()?.let {
          try { JSONObject(it).optString("error") } catch (e: Exception) { null }
        } ?: response.body()?.error ?: "Failed to update profile."
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error updating profile", e)
      Result.failure(e)
    }
  }

  /**
   * Uploads avatar image Base64 to backend storage (PRD Section 7)
   */
  suspend fun uploadAvatar(
    sessionToken: String,
    imageBase64: String,
    contentType: String = "image/jpeg",
  ): Result<String> = withContext(Dispatchers.IO) {
    try {
      val request = UploadAvatarRequest(imageBase64 = imageBase64, contentType = contentType)
      val response = apiService.uploadAvatar("Bearer $sessionToken", request)
      val body = response.body()
      if (response.isSuccessful && body?.imageUrl != null) {
        Result.success(body.imageUrl)
      } else {
        val errorMsg = body?.error ?: "Failed to upload avatar."
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error uploading avatar", e)
      Result.failure(e)
    }
  }

  /**
   * Removes avatar picture (PRD Section 7)
   */
  suspend fun deleteAvatar(sessionToken: String): Result<Unit> = withContext(Dispatchers.IO) {
    try {
      val response = apiService.deleteAvatar("Bearer $sessionToken")
      if (response.isSuccessful) {
        Result.success(Unit)
      } else {
        Result.failure(Exception("Failed to remove avatar."))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Searches users on the backend (PRD Section 9 & 10)
   */
  suspend fun searchUsers(sessionToken: String, query: String): List<User> = withContext(Dispatchers.IO) {
    try {
      val response = apiService.searchUsers("Bearer $sessionToken", query)
      if (response.isSuccessful && response.body()?.results != null) {
        response.body()!!.results.map { it.toUser() }
      } else {
        emptyList()
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error searching users: ${e.message}")
      emptyList()
    }
  }

  /**
   * Sends heartbeat to backend presence monitor (PRD Section 11 & 12)
   */
  suspend fun sendHeartbeat(sessionToken: String) = withContext(Dispatchers.IO) {
    try {
      apiService.sendHeartbeat("Bearer $sessionToken")
    } catch (e: Exception) {
      // Background presence check - ignore network blip
    }
  }

  /**
   * Notifies backend user went offline (PRD Section 11 & 12)
   */
  suspend fun sendOffline(sessionToken: String) = withContext(Dispatchers.IO) {
    try {
      apiService.sendOffline("Bearer $sessionToken")
    } catch (e: Exception) {
      // Offline notice - ignore blip
    }
  }

  // =========================================================================
  // --- REAL FRIEND DISCOVERY & MANAGEMENT CLIENT METHODS ---
  // =========================================================================

  /**
   * Retrieves all registered OLIVE users from the backend
   */
  suspend fun getRegisteredUsers(sessionToken: String?): Result<List<User>> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val authHeader = sessionToken?.let { "Bearer $it" }
      val response = apiService.getRegisteredUsers(authHeader)
      if (response.isSuccessful && response.body()?.users != null) {
        val users = response.body()!!.users.map { it.toUser() }
        Result.success(users)
      } else {
        Result.success(emptyList())
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error fetching registered users from backend: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Searches a registered user by phone number on the backend
   */
  suspend fun searchUserByPhone(sessionToken: String?, phone: String): Result<User?> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val authHeader = sessionToken?.let { "Bearer $it" }
      val response = apiService.getUserByPhone(phone, authHeader)
      if (response.isSuccessful) {
        val user = response.body()?.user?.toUser()
        Result.success(user)
      } else if (response.code() == 404) {
        Result.success(null)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error searching user by phone on backend: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Matches contact phone numbers with registered users on the backend
   */
  suspend fun matchContacts(
    sessionToken: String?,
    phoneNumbers: List<String>,
  ): Result<Pair<List<User>, List<String>>> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val authHeader = sessionToken?.let { "Bearer $it" }
      val response = apiService.matchContacts(authHeader, MatchContactsRequest(phoneNumbers))
      if (response.isSuccessful && response.body() != null) {
        val body = response.body()!!
        val matched = body.matchedUsers.map { it.toUser() }
        val unregistered = body.unregisteredNumbers
        Result.success(Pair(matched, unregistered))
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error matching contacts on backend: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Retrieves friends for authenticated user from backend
   */
  suspend fun getFriends(sessionToken: String): Result<List<User>> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.getFriends("Bearer $sessionToken")
      if (response.isSuccessful && response.body()?.friends != null) {
        Result.success(response.body()!!.friends.map { it.toUser() })
      } else {
        Result.success(emptyList())
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error fetching friends from backend: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Retrieves friend requests (incoming and sent) from backend
   */
  suspend fun getFriendRequests(sessionToken: String): Result<Pair<List<User>, List<User>>> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.getFriendRequests("Bearer $sessionToken")
      if (response.isSuccessful && response.body() != null) {
        val incoming = response.body()!!.incoming.map { it.toUser() }
        val sent = response.body()!!.sent.map { it.toUser() }
        Result.success(Pair(incoming, sent))
      } else {
        Result.success(Pair(emptyList(), emptyList()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error fetching friend requests: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Sends friend request to target user via backend
   */
  suspend fun sendFriendRequest(sessionToken: String, targetUserId: String): Result<FriendActionResponse> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.sendFriendRequest("Bearer $sessionToken", FriendActionRequest(targetUserId = targetUserId))
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error sending friend request: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Cancels sent friend request
   */
  suspend fun cancelSentFriendRequest(sessionToken: String, targetUserId: String): Result<FriendActionResponse> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.cancelSentFriendRequest("Bearer $sessionToken", FriendActionRequest(targetUserId = targetUserId))
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error cancelling friend request: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Accepts incoming friend request
   */
  suspend fun acceptFriendRequest(sessionToken: String, requesterId: String): Result<FriendActionResponse> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.acceptFriendRequest("Bearer $sessionToken", FriendActionRequest(requesterId = requesterId))
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error accepting friend request: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Declines incoming friend request
   */
  suspend fun declineFriendRequest(sessionToken: String, requesterId: String): Result<FriendActionResponse> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.declineFriendRequest("Bearer $sessionToken", FriendActionRequest(requesterId = requesterId))
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error declining friend request: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Removes friend
   */
  suspend fun removeFriend(sessionToken: String, friendId: String): Result<FriendActionResponse> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.removeFriend("Bearer $sessionToken", friendId)
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error removing friend: ${e.message}")
      Result.failure(e)
    }
  }

  // --- Real Friend Request Link & Token System (PRD Section 1 - 23) ---

  /**
   * Creates a cryptographically secure friend request token and invite link on backend
   */
  suspend fun createFriendInvite(
    sessionToken: String,
    targetUserId: String? = null,
    targetPhoneNumber: String? = null,
    type: String = "SHARE",
  ): Result<CreateFriendInviteResponse> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.createFriendInvite(
        "Bearer $sessionToken",
        CreateFriendInviteRequest(
          targetUserId = targetUserId,
          targetPhoneNumber = targetPhoneNumber,
          type = type,
        ),
      )
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error creating friend invite: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Resolves invite token details and sender profile from backend
   */
  suspend fun getFriendInviteInfo(
    token: String,
    sessionToken: String? = null,
  ): Result<FriendInviteInfoResponse> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val authHeader = if (!sessionToken.isNullOrBlank()) "Bearer $sessionToken" else null
      val response = apiService.getFriendInviteInfo(token, authHeader)
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error resolving friend invite token: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Accepts friend request via invite token with real backend verification
   */
  suspend fun acceptFriendInvite(
    sessionToken: String,
    inviteToken: String,
  ): Result<FriendActionResponse> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.acceptFriendInvite(
        "Bearer $sessionToken",
        AcceptFriendInviteRequest(inviteToken = inviteToken),
      )
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error accepting friend invite token: ${e.message}")
      Result.failure(e)
    }
  }

  /**
   * Declines friend request via invite token
   */
  suspend fun declineFriendInvite(
    sessionToken: String,
    inviteToken: String,
  ): Result<FriendActionResponse> = withContext(Dispatchers.IO) {
    try {
      ensureCurrentBaseUrl()
      val response = apiService.declineFriendInvite(
        "Bearer $sessionToken",
        DeclineFriendInviteRequest(inviteToken = inviteToken),
      )
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        Result.failure(Exception(response.message()))
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error declining friend invite token: ${e.message}")
      Result.failure(e)
    }
  }
}
