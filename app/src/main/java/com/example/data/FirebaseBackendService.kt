package com.example.data

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.model.AccountState
import com.example.model.AuthSession
import com.example.model.User
import com.example.model.UserRelationships
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Production Firebase Authentication & Firestore Service for Olive Messenger.
 * Enforces:
 * - Real Phone Authentication via Firebase PhoneAuthProvider
 * - Real SMS OTP dispatch via cellular carrier
 * - Genuine credential verification via FirebaseAuth
 * - Real Firestore User profile persistence at /users/{uid}
 * - Zero local/fake OTP generation
 */
object FirebaseBackendService {
  private const val TAG = "FirebaseBackend"

  fun initialize(context: Context) {
    try {
      if (FirebaseApp.getApps(context).isEmpty()) {
        FirebaseApp.initializeApp(context)
        Log.i(TAG, "FirebaseApp initialized successfully")
      }
    } catch (e: Exception) {
      Log.e(TAG, "Failed to initialize FirebaseApp", e)
    }
  }

  fun getAuth(): FirebaseAuth? {
    return try {
      FirebaseAuth.getInstance()
    } catch (e: Exception) {
      Log.e(TAG, "FirebaseAuth.getInstance() failed", e)
      null
    }
  }

  fun getFirestore(): FirebaseFirestore? {
    return try {
      FirebaseFirestore.getInstance()
    } catch (e: Exception) {
      Log.e(TAG, "FirebaseFirestore.getInstance() failed", e)
      null
    }
  }

  fun getCurrentUser(): FirebaseUser? {
    return getAuth()?.currentUser
  }

  /**
   * Normalize and format phone number to strict E.164 standard.
   */
  fun formatE164(dialCode: String, nationalNumber: String): String {
    val cleanDial = dialCode.replace(Regex("[^0-9+]"), "").let { if (!it.startsWith("+")) "+$it" else it }
    var cleanNumber = nationalNumber.replace(Regex("[^0-9]"), "")
    if (cleanNumber.startsWith("0")) {
      cleanNumber = cleanNumber.substring(1)
    }
    return "$cleanDial$cleanNumber"
  }

  interface PhoneOtpCallbacks {
    fun onCodeSent(codeVerificationId: String, token: PhoneAuthProvider.ForceResendingToken)
    fun onVerificationCompleted(credential: PhoneAuthCredential)
    fun onVerificationFailed(exception: Exception, userFriendlyMessage: String)
    fun onCodeAutoRetrievalTimeOut(codeVerificationId: String) {}
  }

  /**
   * Request Real SMS OTP through Firebase PhoneAuthProvider.
   * Never generates local or fake OTPs.
   */
  fun sendPhoneOtp(
    activity: Activity,
    e164PhoneNumber: String,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    callbacks: PhoneOtpCallbacks,
  ) {
    val auth = getAuth()
    if (auth == null) {
      callbacks.onVerificationFailed(
        IllegalStateException("Firebase Auth not initialized"),
        "Firebase Authentication service is unavailable. Please check your network and configuration.",
      )
      return
    }

    try {
      val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
        .setPhoneNumber(e164PhoneNumber)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
          override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken,
          ) {
            Log.i(TAG, "SMS OTP sent by Firebase to $e164PhoneNumber, verificationId: $verificationId")
            callbacks.onCodeSent(verificationId, token)
          }

          override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            Log.i(TAG, "Instant verification completed by Firebase for $e164PhoneNumber")
            callbacks.onVerificationCompleted(credential)
          }

          override fun onVerificationFailed(e: FirebaseException) {
            Log.e(TAG, "Firebase Phone verification failed for $e164PhoneNumber", e)
            val friendlyMsg = mapFirebasePhoneAuthError(e)
            callbacks.onVerificationFailed(e, friendlyMsg)
          }

          override fun onCodeAutoRetrievalTimeOut(verificationId: String) {
            Log.i(TAG, "Firebase SMS auto-retrieval timed out for $e164PhoneNumber, verificationId: $verificationId")
            callbacks.onCodeAutoRetrievalTimeOut(verificationId)
          }
        })

      if (resendToken != null) {
        optionsBuilder.setForceResendingToken(resendToken)
      }

      PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    } catch (e: Exception) {
      Log.e(TAG, "Exception initiating phone verification", e)
      callbacks.onVerificationFailed(e, "Could not send SMS verification code: ${e.localizedMessage ?: "Unknown error"}")
    }
  }

  /**
   * Verifies the user-entered 6-digit SMS OTP against Firebase Authentication.
   */
  suspend fun verifyOtpAndSignIn(
    verificationId: String,
    smsCode: String,
  ): Result<FirebaseUser> = withContext(Dispatchers.IO) {
    try {
      val credential = PhoneAuthProvider.getCredential(verificationId, smsCode)
      signInWithCredential(credential)
    } catch (e: Exception) {
      Log.e(TAG, "Error creating phone credential", e)
      Result.failure(e)
    }
  }

  /**
   * Signs in to Firebase with PhoneAuthCredential.
   */
  suspend fun signInWithCredential(credential: PhoneAuthCredential): Result<FirebaseUser> =
    withContext(Dispatchers.IO) {
      val auth = getAuth() ?: return@withContext Result.failure(
        IllegalStateException("Firebase Auth is unavailable")
      )
      try {
        val authResult = auth.signInWithCredential(credential).awaitTask()
        val user = authResult.user
        if (user != null) {
          Log.i(TAG, "Firebase Auth sign-in successful. UID: ${user.uid}")
          Result.success(user)
        } else {
          Result.failure(IllegalStateException("Authentication succeeded but returned empty user."))
        }
      } catch (e: FirebaseAuthInvalidCredentialsException) {
        Log.e(TAG, "Invalid SMS verification code", e)
        Result.failure(IllegalArgumentException("Incorrect SMS verification code. Please check and try again."))
      } catch (e: Exception) {
        Log.e(TAG, "Firebase signInWithCredential failed", e)
        Result.failure(e)
      }
    }

  /**
   * Checks whether a phone number is registered in Firestore /users.
   */
  suspend fun isPhoneRegistered(e164Phone: String): Boolean = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext false
    try {
      val snapshot = firestore.collection("users")
        .whereEqualTo("phone", e164Phone)
        .limit(1)
        .get()
        .awaitTask()
      !snapshot.isEmpty
    } catch (e: Exception) {
      Log.e(TAG, "Error checking phone registration for $e164Phone", e)
      false
    }
  }

  /**
   * Checks whether a username is already claimed in Firestore.
   */
  suspend fun isUsernameTaken(username: String, currentUid: String? = null): Boolean =
    withContext(Dispatchers.IO) {
      val firestore = getFirestore() ?: return@withContext false
      try {
        val snapshot = firestore.collection("users")
          .whereEqualTo("username", username.trim())
          .limit(2)
          .get()
          .awaitTask()
        if (snapshot.isEmpty) return@withContext false
        for (doc in snapshot.documents) {
          if (doc.id != currentUid) {
            return@withContext true
          }
        }
        false
      } catch (e: Exception) {
        Log.e(TAG, "Error checking username $username", e)
        false
      }
    }

  /**
   * Retrieves real user profile document from Firestore /users/{uid}.
   */
  suspend fun getUserProfile(uid: String): User? = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext null
    try {
      val snapshot = firestore.collection("users").document(uid).get().awaitTask()
      if (snapshot.exists()) {
        val data = snapshot.data
        if (data != null) {
          return@withContext firestoreDocToUser(data, uid)
        }
      }
      null
    } catch (e: Exception) {
      Log.e(TAG, "Error fetching user profile for $uid", e)
      null
    }
  }

  /**
   * Securely query registered Olive users matching a list of normalized E.164 phone numbers.
   * NEVER downloads the complete Olive user database to the device.
   * Chunks queries into batches of at most 30 to comply with Firestore's whereIn constraint.
   */
  suspend fun findUsersByPhoneNumbers(phoneNumbers: List<String>): Result<List<User>> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(
      IllegalStateException("Firestore service is unavailable")
    )
    if (phoneNumbers.isEmpty()) {
      return@withContext Result.success(emptyList())
    }

    try {
      val matchedUsers = mutableListOf<User>()
      val uniquePhones = phoneNumbers.distinct()

      // Chunk in groups of at most 30
      val chunks = uniquePhones.chunked(30)
      for (chunk in chunks) {
        val querySnapshot = firestore.collection("users")
          .whereIn("phone", chunk)
          .get()
          .awaitTask()

        for (doc in querySnapshot.documents) {
          val data = doc.data
          if (data != null && doc.id.isNotBlank()) {
            matchedUsers.add(firestoreDocToUser(data, doc.id))
          }
        }
      }

      Log.i(TAG, "Queried ${uniquePhones.size} contacts against Firestore, matched ${matchedUsers.size} Olive users")
      Result.success(matchedUsers)
    } catch (e: Exception) {
      Log.e(TAG, "Error matching phone numbers in Firestore", e)
      Result.failure(e)
    }
  }

  /**
   * Fetch active relationships for the given user from Firestore.
   */
  suspend fun getRelationshipsForUser(currentUserId: String): Result<UserRelationships> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(
      IllegalStateException("Firestore is unavailable")
    )

    try {
      val friends = mutableSetOf<String>()
      val blocked = mutableSetOf<String>()
      val sentRequests = mutableSetOf<String>()
      val receivedRequests = mutableSetOf<String>()

      val levels = mutableMapOf<String, com.example.model.RelationshipLevel>()

      // 1. Friendships where user is a participant
      val friendshipsSnapshot = firestore.collection("friendships")
        .whereArrayContains("users", currentUserId)
        .get()
        .awaitTask()

      for (doc in friendshipsSnapshot.documents) {
        val users = (doc.get("users") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
        val status = doc.getString("status") ?: ""
        val otherUid = users.firstOrNull { it != currentUserId } ?: continue

        when (status) {
          "ACCEPTED" -> {
            friends.add(otherUid)
            val levelStr = doc.getString("relationshipLevel") ?: "FRIEND"
            val level = try {
              com.example.model.RelationshipLevel.valueOf(levelStr)
            } catch (e: Exception) {
              com.example.model.RelationshipLevel.FRIEND
            }
            levels[otherUid] = level
          }
          "BLOCKED" -> blocked.add(otherUid)
        }
      }

      // 2. Sent pending requests
      val sentSnapshot = firestore.collection("friend_requests")
        .whereEqualTo("senderId", currentUserId)
        .whereEqualTo("status", "PENDING")
        .get()
        .awaitTask()

      for (doc in sentSnapshot.documents) {
        val receiverId = doc.getString("receiverId")
        if (!receiverId.isNullOrBlank() && !friends.contains(receiverId)) {
          sentRequests.add(receiverId)
        }
      }

      // 3. Received pending requests
      val receivedSnapshot = firestore.collection("friend_requests")
        .whereEqualTo("receiverId", currentUserId)
        .whereEqualTo("status", "PENDING")
        .get()
        .awaitTask()

      for (doc in receivedSnapshot.documents) {
        val senderId = doc.getString("senderId")
        if (!senderId.isNullOrBlank() && !friends.contains(senderId)) {
          receivedRequests.add(senderId)
        }
      }

      Result.success(
        UserRelationships(
          friendUids = friends,
          sentRequestUids = sentRequests,
          receivedRequestUids = receivedRequests,
          blockedUids = blocked,
          levels = levels,
        )
      )
    } catch (e: Exception) {
      Log.e(TAG, "Error fetching user relationships for $currentUserId", e)
      Result.failure(e)
    }
  }

  /**
   * Sends a friend request to target user in Firestore.
   */
  suspend fun sendFriendRequest(senderId: String, receiverId: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))
    if (senderId == receiverId) {
      return@withContext Result.failure(IllegalArgumentException("Cannot send friend request to yourself"))
    }

    try {
      val requestId = "${senderId}_${receiverId}"
      val now = System.currentTimeMillis()
      val data = mapOf(
        "id" to requestId,
        "senderId" to senderId,
        "receiverId" to receiverId,
        "status" to "PENDING",
        "createdAt" to now,
        "updatedAt" to now,
      )
      firestore.collection("friend_requests").document(requestId).set(data, SetOptions.merge()).awaitTask()
      Log.i(TAG, "Friend request sent from $senderId to $receiverId")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error sending friend request", e)
      Result.failure(e)
    }
  }

  /**
   * Accepts a friend request: updates friend_requests and creates friendship in Firestore.
   */
  suspend fun acceptFriendRequest(currentUserId: String, requesterId: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))

    try {
      val requestId = "${requesterId}_${currentUserId}"
      val friendshipDocId = if (currentUserId < requesterId) "${currentUserId}_${requesterId}" else "${requesterId}_${currentUserId}"
      val now = System.currentTimeMillis()

      // 1. Update friend request
      firestore.collection("friend_requests").document(requestId).set(
        mapOf("status" to "ACCEPTED", "updatedAt" to now),
        SetOptions.merge()
      ).awaitTask()

      // 2. Create friendship record
      val friendshipData = mapOf(
        "id" to friendshipDocId,
        "users" to listOf(currentUserId, requesterId),
        "status" to "ACCEPTED",
        "relationshipLevel" to "FRIEND",
        "createdAt" to now,
        "updatedAt" to now,
      )
      firestore.collection("friendships").document(friendshipDocId).set(friendshipData, SetOptions.merge()).awaitTask()
      Log.i(TAG, "Friendship established between $currentUserId and $requesterId")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error accepting friend request", e)
      Result.failure(e)
    }
  }

  /**
   * Declines a friend request in Firestore.
   */
  suspend fun declineFriendRequest(currentUserId: String, requesterId: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))

    try {
      val requestId = "${requesterId}_${currentUserId}"
      firestore.collection("friend_requests").document(requestId).set(
        mapOf("status" to "DECLINED", "updatedAt" to System.currentTimeMillis()),
        SetOptions.merge()
      ).awaitTask()
      Log.i(TAG, "Friend request declined between $requesterId and $currentUserId")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error declining friend request", e)
      Result.failure(e)
    }
  }

  /**
   * Removes an existing friendship in Firestore.
   */
  suspend fun removeFriend(currentUserId: String, friendId: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))

    try {
      val friendshipDocId = if (currentUserId < friendId) "${currentUserId}_${friendId}" else "${friendId}_${currentUserId}"
      firestore.collection("friendships").document(friendshipDocId).delete().awaitTask()
      
      // Also delete any existing friend requests between them
      firestore.collection("friend_requests").document("${currentUserId}_${friendId}").delete().awaitTask()
      firestore.collection("friend_requests").document("${friendId}_${currentUserId}").delete().awaitTask()

      Log.i(TAG, "Removed friendship between $currentUserId and $friendId")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error removing friend", e)
      Result.failure(e)
    }
  }

  /**
   * Blocks a user in Firestore.
   */
  suspend fun blockUser(currentUserId: String, targetUserId: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))

    try {
      val friendshipDocId = if (currentUserId < targetUserId) "${currentUserId}_${targetUserId}" else "${targetUserId}_${currentUserId}"
      val now = System.currentTimeMillis()
      val blockData = mapOf(
        "id" to friendshipDocId,
        "users" to listOf(currentUserId, targetUserId),
        "status" to "BLOCKED",
        "blockedBy" to currentUserId,
        "updatedAt" to now,
      )
      firestore.collection("friendships").document(friendshipDocId).set(blockData, SetOptions.merge()).awaitTask()
      Log.i(TAG, "User $targetUserId blocked by $currentUserId")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error blocking user", e)
      Result.failure(e)
    }
  }

  /**
   * Unblocks a user in Firestore.
   */
  suspend fun unblockUser(currentUserId: String, targetUserId: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))
    try {
      val friendshipDocId = if (currentUserId < targetUserId) "${currentUserId}_${targetUserId}" else "${targetUserId}_${currentUserId}"
      firestore.collection("friendships").document(friendshipDocId).delete().awaitTask()
      Log.i(TAG, "User $targetUserId unblocked by $currentUserId")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error unblocking user", e)
      Result.failure(e)
    }
  }

  /**
   * Cancels an outgoing pending friend request in Firestore.
   */
  suspend fun cancelSentFriendRequest(senderId: String, receiverId: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))
    try {
      val requestId = "${senderId}_${receiverId}"
      firestore.collection("friend_requests").document(requestId).set(
        mapOf("status" to "CANCELLED", "updatedAt" to System.currentTimeMillis()),
        SetOptions.merge()
      ).awaitTask()
      Log.i(TAG, "Friend request cancelled between $senderId and $receiverId")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error cancelling friend request", e)
      Result.failure(e)
    }
  }

  /**
   * Updates friendship relationship level (FRIEND, CLOSE_FRIEND, BESTIE) in Firestore.
   */
  suspend fun updateRelationshipLevel(currentUserId: String, otherUserId: String, level: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))
    try {
      val friendshipDocId = if (currentUserId < otherUserId) "${currentUserId}_${otherUserId}" else "${otherUserId}_${currentUserId}"
      val updateData = mapOf(
        "relationshipLevel" to level,
        "updatedAt" to System.currentTimeMillis(),
      )
      firestore.collection("friendships").document(friendshipDocId).set(updateData, SetOptions.merge()).awaitTask()
      Log.i(TAG, "Updated friendship level to $level for $friendshipDocId")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error updating relationship level", e)
      Result.failure(e)
    }
  }

  /**
   * Writes/updates real user profile document in Firestore at /users/{uid}.
   */
  suspend fun saveUserProfile(user: User): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = getFirestore() ?: return@withContext Result.failure(
      IllegalStateException("Firestore is unavailable")
    )
    try {
      val docRef = firestore.collection("users").document(user.id)
      val data = userToFirestoreMap(user)
      docRef.set(data, SetOptions.merge()).awaitTask()
      Log.i(TAG, "User profile saved to Firestore for UID ${user.id}")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error saving user profile for ${user.id}", e)
      Result.failure(e)
    }
  }

  /**
   * Signs out current user from Firebase.
   */
  fun signOut() {
    try {
      getAuth()?.signOut()
      Log.i(TAG, "User signed out from Firebase")
    } catch (e: Exception) {
      Log.e(TAG, "Error signing out", e)
    }
  }

  /**
   * Deletes user document and Firebase Auth account.
   */
  suspend fun deleteAccount(): Result<Unit> = withContext(Dispatchers.IO) {
    val auth = getAuth() ?: return@withContext Result.failure(IllegalStateException("Firebase Auth unavailable"))
    val user = auth.currentUser ?: return@withContext Result.failure(IllegalStateException("No authenticated user"))
    val uid = user.uid

    try {
      getFirestore()?.collection("users")?.document(uid)?.delete()?.awaitTask()
      user.delete().awaitTask()
      Log.i(TAG, "Account deleted from Firestore and Firebase Auth for $uid")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error deleting account", e)
      Result.failure(e)
    }
  }

  // --- Document Mapping Helpers ---

  private fun userToFirestoreMap(user: User): Map<String, Any?> {
    val now = System.currentTimeMillis()
    return mapOf(
      "uid" to user.id,
      "name" to user.name,
      "username" to user.username,
      "phone" to user.phone,
      "countryFlag" to user.countryFlag,
      "avatarUrl" to user.avatarUrl,
      "animeAvatarCategory" to user.animeAvatarCategory,
      "status" to user.status,
      "isOnline" to user.isOnline,
      "lastSeen" to user.lastSeen,
      "bio" to user.bio,
      "location" to user.location,
      "qrToken" to user.qrToken,
      "accountState" to user.accountState.name,
      "createdAt" to now,
      "updatedAt" to now,
    )
  }

  fun firestoreDocToUser(data: Map<String, Any?>, id: String): User {
    return User(
      id = id,
      name = (data["name"] as? String) ?: "User",
      username = (data["username"] as? String) ?: "@user",
      phone = (data["phone"] as? String) ?: "",
      countryFlag = (data["countryFlag"] as? String) ?: "🌐",
      avatarUrl = (data["avatarUrl"] as? String) ?: AnimeAvatarCatalog.avatars.first().avatarUrl,
      animeAvatarCategory = (data["animeAvatarCategory"] as? String) ?: "Anime",
      status = (data["status"] as? String) ?: "Available to chat",
      isOnline = (data["isOnline"] as? Boolean) ?: false,
      lastSeen = (data["lastSeen"] as? String) ?: "Active recently",
      bio = (data["bio"] as? String) ?: "",
      location = (data["location"] as? String) ?: "",
      qrToken = (data["qrToken"] as? String) ?: "olive_user_$id",
      accountState = when (data["accountState"] as? String) {
        "ACTIVE" -> AccountState.ACTIVE
        "PENDING_VERIFICATION" -> AccountState.PENDING_VERIFICATION
        "VERIFIED" -> AccountState.VERIFIED
        else -> AccountState.ACTIVE
      },
    )
  }

  fun mapFirebasePhoneAuthError(e: FirebaseException): String {
    val msg = e.localizedMessage ?: ""
    return when {
      msg.contains("API key not valid", ignoreCase = true) || msg.contains("invalid api key", ignoreCase = true) ->
        "Firebase API key is invalid or not configured. Please download your actual google-services.json from your Firebase Console for package 'com.aistudio.olive.lounge' and place it in the app directory."
      msg.contains("quota", ignoreCase = true) ->
        "SMS quota exceeded for this project. Please wait or check your Firebase billing."
      msg.contains("invalid-phone-number", ignoreCase = true) ->
        "The phone number format is invalid. Please check your country code and number."
      msg.contains("too-many-requests", ignoreCase = true) ->
        "Too many attempts. Please wait a few minutes before trying again."
      msg.contains("app-not-authorized", ignoreCase = true) ->
        "App is not authorized for Firebase Phone Auth. Please verify SHA-1 and SHA-256 fingerprints in Firebase Console."
      msg.contains("recaptcha", ignoreCase = true) ->
        "Safety verification check failed. Please ensure Google Play Services is available."
      msg.contains("network", ignoreCase = true) ->
        "Network connection error. Please check your internet connection."
      else -> "Verification error: $msg"
    }
  }
}

/**
 * Extension helper to safely await a Google Play Services / Firebase Task with coroutines.
 */
suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
  addOnSuccessListener { result ->
    continuation.resume(result)
  }
  addOnFailureListener { exception ->
    continuation.resumeWithException(exception)
  }
  addOnCanceledListener {
    continuation.cancel()
  }
}
