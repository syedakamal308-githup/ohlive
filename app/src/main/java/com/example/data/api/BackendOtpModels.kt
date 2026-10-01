package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SendOtpRequest(
  @Json(name = "phoneNumber") val phoneNumber: String,
)

@JsonClass(generateAdapter = true)
data class SendOtpResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "status") val status: String? = null,
  @Json(name = "cooldownSeconds") val cooldownSeconds: Int? = null,
  @Json(name = "message") val message: String? = null,
  @Json(name = "code") val code: String? = null,
  @Json(name = "error") val error: String? = null,
  @Json(name = "cooldownRemaining") val cooldownRemaining: Int? = null,
)

@JsonClass(generateAdapter = true)
data class VerifyOtpRequest(
  @Json(name = "phoneNumber") val phoneNumber: String,
  @Json(name = "code") val code: String,
)

@JsonClass(generateAdapter = true)
data class VerifyOtpResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "verified") val verified: Boolean? = null,
  @Json(name = "status") val status: String? = null,
  @Json(name = "sessionToken") val sessionToken: String? = null,
  @Json(name = "userId") val userId: String? = null,
  @Json(name = "phoneNumber") val phoneNumber: String? = null,
  @Json(name = "expiresAt") val expiresAt: Long? = null,
  @Json(name = "hasProfile") val hasProfile: Boolean? = false,
  @Json(name = "user") val user: UserProfileDto? = null,
  @Json(name = "message") val message: String? = null,
  @Json(name = "error") val error: String? = null,
  @Json(name = "code") val code: String? = null,
)

@JsonClass(generateAdapter = true)
data class ValidateSessionRequest(
  @Json(name = "sessionToken") val sessionToken: String,
)

@JsonClass(generateAdapter = true)
data class ValidateSessionResponse(
  @Json(name = "valid") val valid: Boolean,
  @Json(name = "phoneNumber") val phoneNumber: String? = null,
  @Json(name = "userId") val userId: String? = null,
  @Json(name = "expiresAt") val expiresAt: Long? = null,
  @Json(name = "hasProfile") val hasProfile: Boolean? = false,
  @Json(name = "user") val user: UserProfileDto? = null,
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class UserProfileDto(
  @Json(name = "userId") val userId: String,
  @Json(name = "phoneNumber") val phoneNumber: String? = null,
  @Json(name = "username") val username: String,
  @Json(name = "displayName") val displayName: String,
  @Json(name = "profileImage") val profileImage: String? = null,
  @Json(name = "bio") val bio: String? = null,
  @Json(name = "country") val country: String? = null,
  @Json(name = "membership") val membership: String = "BASIC",
  @Json(name = "onlineStatus") val onlineStatus: String = "ONLINE",
  @Json(name = "lastSeen") val lastSeen: Long = 0L,
  @Json(name = "createdAt") val createdAt: Long = 0L,
  @Json(name = "updatedAt") val updatedAt: Long = 0L,
  @Json(name = "relationshipStatus") val relationshipStatus: String = "Add Friend",
  @Json(name = "friendCode") val friendCode: String? = null,
)

@JsonClass(generateAdapter = true)
data class UserByFriendCodeResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "user") val user: UserProfileDto? = null,
  @Json(name = "notFound") val notFound: Boolean? = false,
  @Json(name = "message") val message: String? = null,
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class RegenerateFriendCodeResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "friendCode") val friendCode: String? = null,
  @Json(name = "user") val user: UserProfileDto? = null,
  @Json(name = "message") val message: String? = null,
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class CheckUsernameResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "available") val available: Boolean,
  @Json(name = "message") val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class SaveProfileRequest(
  @Json(name = "username") val username: String,
  @Json(name = "displayName") val displayName: String,
  @Json(name = "bio") val bio: String = "",
  @Json(name = "country") val country: String = "",
  @Json(name = "profileImage") val profileImage: String = "",
)

@JsonClass(generateAdapter = true)
data class UserProfileResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "hasProfile") val hasProfile: Boolean = true,
  @Json(name = "user") val user: UserProfileDto? = null,
  @Json(name = "message") val message: String? = null,
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class UploadAvatarRequest(
  @Json(name = "imageBase64") val imageBase64: String,
  @Json(name = "contentType") val contentType: String = "image/jpeg",
)

@JsonClass(generateAdapter = true)
data class UploadAvatarResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "imageUrl") val imageUrl: String? = null,
  @Json(name = "relativePath") val relativePath: String? = null,
  @Json(name = "message") val message: String? = null,
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class SearchUsersResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "results") val results: List<UserProfileDto> = emptyList(),
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class LogoutRequest(
  @Json(name = "sessionToken") val sessionToken: String,
)

@JsonClass(generateAdapter = true)
data class RegisteredUsersResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "users") val users: List<UserProfileDto> = emptyList(),
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class UserByPhoneResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "user") val user: UserProfileDto? = null,
  @Json(name = "notFound") val notFound: Boolean? = false,
  @Json(name = "message") val message: String? = null,
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class MatchContactsRequest(
  @Json(name = "phoneNumbers") val phoneNumbers: List<String>,
)

@JsonClass(generateAdapter = true)
data class MatchContactsResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "matchedUsers") val matchedUsers: List<UserProfileDto> = emptyList(),
  @Json(name = "unregisteredNumbers") val unregisteredNumbers: List<String> = emptyList(),
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class FriendActionRequest(
  @Json(name = "targetUserId") val targetUserId: String? = null,
  @Json(name = "requesterId") val requesterId: String? = null,
)

@JsonClass(generateAdapter = true)
data class FriendActionResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "status") val status: String? = null,
  @Json(name = "message") val message: String? = null,
  @Json(name = "error") val error: String? = null,
  @Json(name = "alreadyFriends") val alreadyFriends: Boolean? = null,
  @Json(name = "sender") val sender: UserProfileDto? = null,
)

@JsonClass(generateAdapter = true)
data class CreateFriendInviteRequest(
  @Json(name = "targetUserId") val targetUserId: String? = null,
  @Json(name = "targetPhoneNumber") val targetPhoneNumber: String? = null,
  @Json(name = "type") val type: String = "SHARE",
)

@JsonClass(generateAdapter = true)
data class CreateFriendInviteResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "inviteId") val inviteId: String? = null,
  @Json(name = "inviteToken") val inviteToken: String? = null,
  @Json(name = "inviteUrl") val inviteUrl: String? = null,
  @Json(name = "deepLinkUrl") val deepLinkUrl: String? = null,
  @Json(name = "shareMessage") val shareMessage: String? = null,
  @Json(name = "sender") val sender: UserProfileDto? = null,
  @Json(name = "expiresAt") val expiresAt: Long? = null,
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class FriendInviteInfoResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "inviteToken") val inviteToken: String? = null,
  @Json(name = "status") val status: String? = null,
  @Json(name = "isExpired") val isExpired: Boolean = false,
  @Json(name = "isAlreadyFriends") val isAlreadyFriends: Boolean = false,
  @Json(name = "isOwner") val isOwner: Boolean = false,
  @Json(name = "relationshipStatus") val relationshipStatus: String? = null,
  @Json(name = "sender") val sender: UserProfileDto? = null,
  @Json(name = "createdAt") val createdAt: Long? = null,
  @Json(name = "expiresAt") val expiresAt: Long? = null,
  @Json(name = "notFound") val notFound: Boolean? = null,
  @Json(name = "message") val message: String? = null,
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class AcceptFriendInviteRequest(
  @Json(name = "inviteToken") val inviteToken: String,
)

@JsonClass(generateAdapter = true)
data class DeclineFriendInviteRequest(
  @Json(name = "inviteToken") val inviteToken: String,
)

@JsonClass(generateAdapter = true)
data class FriendsListResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "friends") val friends: List<UserProfileDto> = emptyList(),
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class FriendRequestsResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "incoming") val incoming: List<UserProfileDto> = emptyList(),
  @Json(name = "sent") val sent: List<UserProfileDto> = emptyList(),
  @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class HealthResponse(
  @Json(name = "success") val success: Boolean = true,
  @Json(name = "service") val service: String = "OLIVE SMS Authentication",
  @Json(name = "status") val status: String = "running",
  @Json(name = "smsProvider") val smsProvider: String? = null,
  @Json(name = "providerConfigured") val providerConfigured: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class RegisterUserRequest(
  @Json(name = "userId") val userId: String? = null,
  @Json(name = "name") val name: String,
  @Json(name = "displayName") val displayName: String,
  @Json(name = "phoneNumber") val phoneNumber: String,
  @Json(name = "phoneNumberNormalized") val phoneNumberNormalized: String? = null,
  @Json(name = "profilePicture") val profilePicture: String? = null,
  @Json(name = "avatarUrl") val avatarUrl: String? = null,
  @Json(name = "username") val username: String? = null,
  @Json(name = "bio") val bio: String? = null,
  @Json(name = "country") val country: String? = null,
)

@JsonClass(generateAdapter = true)
data class RegisterUserResponse(
  @Json(name = "success") val success: Boolean,
  @Json(name = "sessionToken") val sessionToken: String? = null,
  @Json(name = "userId") val userId: String? = null,
  @Json(name = "user") val user: UserProfileDto? = null,
  @Json(name = "message") val message: String? = null,
  @Json(name = "error") val error: String? = null,
)
