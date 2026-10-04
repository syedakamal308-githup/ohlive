package com.example.data.api

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * 🌿 Centralized API Client & Network Interceptor for OLIVE (PRD Architecture)
 *
 * Guarantees:
 * 1. Live Cloud Backend: Never falls back to unreachable localhost / 10.0.2.2 on remote client devices.
 * 2. Safe Network Calling Wrapper: Gracefully wraps remote connections, handles DNS/timeouts,
 *    and produces clean, friendly error messages.
 * 3. Dynamic WhatsApp & Deep-Link Invite Generation: Formats standardized join links
 *    and universal intent fallbacks.
 */
object ApiClient {

  private const val TAG = "OliveApiClient"

  // Live Cloud Backend URL on Cloud Run
  val LIVE_BACKEND_URL: String
    get() = BackendConfig.CLOUD_API_BASE_URL

  val INVITE_DOMAIN: String
    get() = BackendConfig.DEFAULT_INVITE_WEB_DOMAIN

  // Moshi JSON serialization
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  // Production-grade OkHttpClient with resilient timeouts for cellular connections
  val okHttpClient: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .writeTimeout(20, TimeUnit.SECONDS)
    .retryOnConnectionFailure(true)
    .addInterceptor { chain ->
      val request = chain.request()
      val url = request.url.toString()
      val method = request.method
      Log.d(TAG, "[$method] -> $url")
      try {
        val response = chain.proceed(request)
        Log.d(TAG, "[$method] <- HTTP ${response.code} from $url")
        response
      } catch (e: UnknownHostException) {
        Log.e(TAG, "DNS resolution failed for host: ${request.url.host}")
        throw IOException("No internet connection or cannot resolve Olive cloud server.", e)
      } catch (e: ConnectException) {
        Log.e(TAG, "Connection refused or server unreachable: $url")
        throw IOException("Cannot connect to Olive cloud backend. Please check your connection.", e)
      } catch (e: SocketTimeoutException) {
        Log.e(TAG, "Socket timeout communicating with: $url")
        throw IOException("Connection to Olive cloud server timed out. Please try again.", e)
      } catch (e: Exception) {
        Log.e(TAG, "Network error during $method $url: ${e.message}")
        throw e
      }
    }
    .build()

  // Lazily initialized Retrofit service
  val service: BackendOtpApiService by lazy {
    Retrofit.Builder()
      .baseUrl(LIVE_BACKEND_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(BackendOtpApiService::class.java)
  }

  /**
   * Safe network execution wrapper with clean error mapping
   */
  suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): ApiResult<T> {
    return withContext(Dispatchers.IO) {
      try {
        val response = apiCall()
        if (response.isSuccessful) {
          val body = response.body()
          if (body != null) {
            ApiResult.Success(body)
          } else {
            ApiResult.Error(code = response.code(), message = "Empty response from server")
          }
        } else {
          val errorBody = response.errorBody()?.string()
          val errorMsg = try {
            val json = org.json.JSONObject(errorBody ?: "{}")
            json.optString("error", json.optString("message", "Request failed with HTTP ${response.code()}"))
          } catch (e: Exception) {
            "Request failed (HTTP ${response.code()})"
          }
          ApiResult.Error(code = response.code(), message = errorMsg)
        }
      } catch (e: UnknownHostException) {
        ApiResult.NetworkError("No internet connection. Please verify your Wi-Fi or mobile data.")
      } catch (e: SocketTimeoutException) {
        ApiResult.NetworkError("Connection timed out. The server might be waking up, please try again.")
      } catch (e: ConnectException) {
        ApiResult.NetworkError("Unable to reach Olive server. Please check your network connection.")
      } catch (e: IOException) {
        ApiResult.NetworkError(e.message ?: "Network error occurred. Please try again.")
      } catch (e: Exception) {
        ApiResult.Error(code = -1, message = e.message ?: "Unexpected error during network request")
      }
    }
  }

  /**
   * WhatsApp & Social Share helper with clean message formatting and universal deep link fallback
   */
  object WhatsAppInviteHelper {

    /**
     * Formats standardized invite text per PRD:
     * "Hey! Join me on Olive using my invite code: [USER_ID] or click here to connect: [URL]"
     */
    fun formatInviteMessage(
      userName: String,
      inviteCode: String,
      customInviteUrl: String? = null,
    ): String {
      val link = customInviteUrl ?: BackendConfig.buildFriendJoinLink(inviteCode)
      return "Hey! Join me on Olive using my invite code: $inviteCode or click here to connect: $link"
    }

    /**
     * Creates an Intent targeting WhatsApp with universal share sheet fallback
     */
    fun createWhatsAppIntent(message: String): Intent {
      return Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        setPackage("com.whatsapp")
        putExtra(Intent.EXTRA_TEXT, message)
      }
    }

    /**
     * Creates a standard system share sheet intent
     */
    fun createUniversalShareIntent(message: String, title: String = "Invite to Olive"): Intent {
      val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
      }
      return Intent.createChooser(sendIntent, title)
    }

    /**
     * Safely launches WhatsApp if installed, or falls back to system chooser
     */
    fun shareToWhatsApp(
      context: Context,
      userName: String,
      inviteCode: String,
      customInviteUrl: String? = null,
    ) {
      val message = formatInviteMessage(userName, inviteCode, customInviteUrl)
      val whatsAppIntent = createWhatsAppIntent(message)
      try {
        context.startActivity(whatsAppIntent)
      } catch (e: Exception) {
        // Fallback to universal Android share sheet
        try {
          val chooser = createUniversalShareIntent(message, "Connect on Olive via")
          context.startActivity(chooser)
        } catch (e2: Exception) {
          Toast.makeText(context, "No sharing app found on this device", Toast.LENGTH_SHORT).show()
        }
      }
    }
  }
}

/**
 * Clean result hierarchy for remote connections
 */
sealed interface ApiResult<out T> {
  data class Success<out T>(val data: T) : ApiResult<T>
  data class Error(val code: Int, val message: String) : ApiResult<Nothing>
  data class NetworkError(val message: String) : ApiResult<Nothing>
}
