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

  @POST("auth/register")
  suspend fun registerUser(@Body request: RegisterUserRequest): Response<RegisterUserResponse>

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

  // --- Real Friend Discovery & Friend Requests API ---

  @GET("users/registered")
  suspend fun getRegisteredUsers(
    @Header("Authorization") authorization: String? = null,
  ): Response<RegisteredUsersResponse>

  @GET("users/by-phone")
  suspend fun getUserByPhone(
    @Query("phone") phone: String,
    @Header("Authorization") authorization: String? = null,
  ): Response<UserByPhoneResponse>

  @POST("users/match-contacts")
  suspend fun matchContacts(
    @Header("Authorization") authorization: String? = null,
    @Body request: MatchContactsRequest,
  ): Response<MatchContactsResponse>

  @GET("friends")
  suspend fun getFriends(
    @Header("Authorization") authorization: String,
  ): Response<FriendsListResponse>

  @GET("friends/requests")
  suspend fun getFriendRequests(
    @Header("Authorization") authorization: String,
  ): Response<FriendRequestsResponse>

  @POST("friends/request")
  suspend fun sendFriendRequest(
    @Header("Authorization") authorization: String,
    @Body request: FriendActionRequest,
  ): Response<FriendActionResponse>

  @POST("friends/cancel-request")
  suspend fun cancelSentFriendRequest(
    @Header("Authorization") authorization: String,
    @Body request: FriendActionRequest,
  ): Response<FriendActionResponse>

  @POST("friends/accept")
  suspend fun acceptFriendRequest(
    @Header("Authorization") authorization: String,
    @Body request: FriendActionRequest,
  ): Response<FriendActionResponse>

  @POST("friends/decline")
  suspend fun declineFriendRequest(
    @Header("Authorization") authorization: String,
    @Body request: FriendActionRequest,
  ): Response<FriendActionResponse>

  @DELETE("friends/{friendId}")
  suspend fun removeFriend(
    @Header("Authorization") authorization: String,
    @Path("friendId") friendId: String,
  ): Response<FriendActionResponse>

  // --- Real Friend Request Link & Token Endpoints (PRD Section 1 - 23) ---

  @POST("friends/create-invite")
  suspend fun createFriendInvite(
    @Header("Authorization") authorization: String,
    @Body request: CreateFriendInviteRequest,
  ): Response<CreateFriendInviteResponse>

  @GET("friends/invite-token/{token}")
  suspend fun getFriendInviteInfo(
    @Path("token") token: String,
    @Header("Authorization") authorization: String? = null,
  ): Response<FriendInviteInfoResponse>

  @POST("friends/accept-invite")
  suspend fun acceptFriendInvite(
    @Header("Authorization") authorization: String,
    @Body request: AcceptFriendInviteRequest,
  ): Response<FriendActionResponse>

  @POST("friends/decline-invite")
  suspend fun declineFriendInvite(
    @Header("Authorization") authorization: String,
    @Body request: DeclineFriendInviteRequest,
  ): Response<FriendActionResponse>
}
