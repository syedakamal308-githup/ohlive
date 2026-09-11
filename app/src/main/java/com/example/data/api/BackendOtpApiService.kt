package com.example.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface BackendOtpApiService {

  @GET("health")
  suspend fun checkHealth(): Response<HealthResponse>

  @POST("auth/send-otp")
  suspend fun sendOtp(@Body request: SendOtpRequest): Response<SendOtpResponse>

  @POST("auth/verify-otp")
  suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<VerifyOtpResponse>

  @POST("auth/otp/send")
  suspend fun sendOtpLegacy(@Body request: SendOtpRequest): Response<SendOtpResponse>

  @POST("auth/otp/verify")
  suspend fun verifyOtpLegacy(@Body request: VerifyOtpRequest): Response<VerifyOtpResponse>

  @POST("auth/session/validate")
  suspend fun validateSession(@Body request: ValidateSessionRequest): Response<ValidateSessionResponse>

  @POST("auth/logout")
  suspend fun logout(@Body request: LogoutRequest): Response<Unit>

  // --- Profile & User Database Endpoints (PRD Section 1 - 18) ---

  @GET("users/check-username")
  suspend fun checkUsername(
    @Query("username") username: String,
    @Query("userId") userId: String? = null,
  ): Response<CheckUsernameResponse>

  @GET("users/me")
  suspend fun getMyProfile(
    @Header("Authorization") authorization: String,
  ): Response<UserProfileResponse>

  @GET("users/profile/{userId}")
  suspend fun getUserProfile(
    @Path("userId") userId: String,
    @Header("Authorization") authorization: String? = null,
  ): Response<UserProfileResponse>

  @POST("users/profile")
  suspend fun saveProfile(
    @Header("Authorization") authorization: String,
    @Body request: SaveProfileRequest,
  ): Response<UserProfileResponse>

  @PUT("users/profile")
  suspend fun updateProfile(
    @Header("Authorization") authorization: String,
    @Body request: SaveProfileRequest,
  ): Response<UserProfileResponse>

  @POST("users/avatar")
  suspend fun uploadAvatar(
    @Header("Authorization") authorization: String,
    @Body request: UploadAvatarRequest,
  ): Response<UploadAvatarResponse>

  @DELETE("users/avatar")
  suspend fun deleteAvatar(
    @Header("Authorization") authorization: String,
  ): Response<UploadAvatarResponse>

  @GET("users/search")
  suspend fun searchUsers(
    @Header("Authorization") authorization: String,
    @Query("q") query: String,
  ): Response<SearchUsersResponse>

  @POST("users/presence/heartbeat")
  suspend fun sendHeartbeat(
    @Header("Authorization") authorization: String,
  ): Response<Unit>

  @POST("users/presence/offline")
  suspend fun sendOffline(
    @Header("Authorization") authorization: String,
  ): Response<Unit>
}
