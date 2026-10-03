package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ripple
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import com.example.data.api.ExternalSmsAuthRepository
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.AnimeAvatarCatalog
import com.example.data.CountryCode
import com.example.data.FirebaseBackendService
import com.example.data.RealBackendRepository
import com.example.data.SampleData
import com.example.model.AnimeAvatar
import com.example.model.AuthSession
import com.example.model.CompleteRegistrationResult
import com.example.model.OtpRequestResult
import com.example.model.User
import com.example.model.VerifyOtpResult
import com.example.ui.theme.DarkOliveSecondary
import com.example.ui.theme.NaturalBackground
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import android.util.Log
import com.example.data.SessionManager

enum class AuthStep {
  REGISTRATION,
  WELCOME,
  REG_NAME,
  REG_PHONE,
  REG_OTP,
  REG_USERNAME,
  REG_AVATAR,
  COMPLETE_PROFILE,
  REG_SUCCESS,
  LOGIN_PHONE,
  LOGIN_ACCOUNT_NOT_FOUND,
  LOGIN_OTP,
}

@Composable
fun LoginAndAuthScreen(
  onLoginSuccess: (User, AuthSession?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val activity = remember(context) {
    var ctx = context
    while (ctx is android.content.ContextWrapper) {
      if (ctx is Activity) return@remember ctx
      ctx = ctx.baseContext
    }
    null
  }

  val coroutineScope = rememberCoroutineScope()
  val sessionManager = remember { SessionManager(context) }
  var currentStep by remember {
    mutableStateOf(if (sessionManager.hasValidSession()) AuthStep.LOGIN_PHONE else AuthStep.REGISTRATION)
  }
  var selectedCountry by remember { mutableStateOf(SampleData.countries.first()) }
  var nameInput by remember { mutableStateOf("") }
  var phoneInput by remember { mutableStateOf("") }
  var otpInput by remember { mutableStateOf("") }
  var usernameInput by remember { mutableStateOf("") }
  var selectedAvatar by remember { mutableStateOf<AnimeAvatar>(AnimeAvatarCatalog.avatars.first()) }
  var registeredUserResult by remember { mutableStateOf<User?>(null) }
  var registeredSessionResult by remember { mutableStateOf<AuthSession?>(null) }

  var verificationId by remember { mutableStateOf("") }
  var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
  var verifiedUid by remember { mutableStateOf("") }
  var verifiedPhone by remember { mutableStateOf("") }
  var verifiedSessionToken by remember { mutableStateOf<String?>(null) }

  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isProcessing by remember { mutableStateOf(false) }
  var showServerConfigDialog by remember { mutableStateOf(false) }

  val fullFormattedPhone = "${selectedCountry.dialCode} ${phoneInput.trim()}"

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF131B0D).copy(alpha = 0.35f)),
  ) {
    when (currentStep) {
      AuthStep.REGISTRATION -> {
        AuthRegistrationView(
          name = nameInput,
          onNameChange = {
            nameInput = it
            errorMessage = null
          },
          phoneNumber = phoneInput,
          onPhoneChange = {
            phoneInput = it
            errorMessage = null
          },
          selectedCountry = selectedCountry,
          onCountrySelected = { selectedCountry = it },
          selectedAvatar = selectedAvatar,
          onAvatarSelected = { selectedAvatar = it },
          errorMessage = errorMessage,
          isProcessing = isProcessing,
          onGoToLogin = {
            errorMessage = null
            phoneInput = ""
            currentStep = AuthStep.LOGIN_PHONE
          },
          onSubmit = {
            if (isProcessing) return@AuthRegistrationView
            Log.i("OLIVE_AUTH", "REGISTRATION_STARTED: name='${nameInput.trim()}', rawPhone='$phoneInput'")
            val trimmedName = nameInput.trim()
            if (trimmedName.length < 2 || trimmedName.length > 50) {
              val err = "Please enter your full name (at least 2 characters)."
              Log.w("OLIVE_AUTH", "REGISTRATION_VALIDATION_FAILED: $err")
              errorMessage = err
              return@AuthRegistrationView
            }
            val cleanDigits = phoneInput.filter { it.isDigit() }
            if (cleanDigits.length < 7 || cleanDigits.length > 15) {
              val err = "Please enter a valid phone number (7 to 15 digits)."
              Log.w("OLIVE_AUTH", "REGISTRATION_VALIDATION_FAILED: $err")
              errorMessage = err
              return@AuthRegistrationView
            }

            val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
            Log.i("OLIVE_AUTH", "REGISTRATION_REQUEST_SENT: name='$trimmedName', normalizedPhone='$formattedE164'")

            isProcessing = true
            coroutineScope.launch {
              try {
                // Prevent duplicate accounts
                val existing = RealBackendRepository.findAccountByPhone(formattedE164)
                  ?: sessionManager.getAllRegisteredUsers().firstOrNull { it.phone == formattedE164 }
                  ?: FirebaseBackendService.getUserByPhone(formattedE164)

                if (existing != null && existing.accountState == com.example.model.AccountState.ACTIVE) {
                  val err = "This phone number is already registered. Please log in instead."
                  Log.w("OLIVE_AUTH", "REGISTRATION_FAILED: $err")
                  errorMessage = err
                  isProcessing = false
                  return@launch
                }

                val normalizedPhone = RealBackendRepository.normalizePhone(formattedE164)

                val uid = "user_${System.currentTimeMillis()}_${cleanDigits.takeLast(4)}"
                val baseHandle = trimmedName.lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }
                val username = "@${baseHandle.ifEmpty { "user" }}"

                val newUser = User(
                  id = uid,
                  name = trimmedName,
                  username = username,
                  phone = normalizedPhone,
                  country = selectedCountry.name,
                  countryFlag = selectedCountry.flag,
                  avatarUrl = selectedAvatar.avatarUrl,
                  animeAvatarCategory = selectedAvatar.series,
                  profilePfpId = selectedAvatar.id,
                  profilePfpName = selectedAvatar.name,
                  profilePfpSeries = selectedAvatar.series,
                  status = "Available to chat",
                  isOnline = true,
                  lastSeen = "Active now",
                  bio = "Hey there! I am using OLIVE.",
                  accountState = com.example.model.AccountState.ACTIVE,
                )

                // 1. Authoritative Shared Backend Registration (PRD Section 1)
                var sessionToken = "session_${newUser.id}_${System.currentTimeMillis()}"
                try {
                  val backendResult = com.example.data.api.ExternalSmsAuthRepository.registerUserDirect(
                    userId = uid,
                    name = trimmedName,
                    phone = normalizedPhone,
                    avatarUrl = selectedAvatar.avatarUrl,
                    username = username,
                    country = selectedCountry.name,
                  )
                  if (backendResult.isSuccess) {
                    val (savedBackendUser, token) = backendResult.getOrThrow()
                    sessionToken = token
                    Log.i("OLIVE_AUTH", "Saved to shared backend DB: ${savedBackendUser.id}")
                  }
                } catch (e: Exception) {
                  Log.w("OLIVE_AUTH", "Non-blocking backend registration: ${e.message}")
                }

                // 2. Firestore Persistence (PRD Section 1)
                try {
                  if (FirebaseBackendService.getFirestore() != null) {
                    kotlinx.coroutines.withTimeoutOrNull(2500L) {
                      FirebaseBackendService.saveUserProfile(newUser)
                    }
                  }
                } catch (e: Exception) {
                  Log.w("OLIVE_AUTH", "Non-blocking Firestore sync: ${e.localizedMessage}")
                }

                // 3. Local session & persistent registry
                sessionManager.saveUser(newUser)
                RealBackendRepository.registerAccount(newUser)
                sessionManager.saveRegisteredUserAccount(newUser)

                Log.i("OLIVE_AUTH", "REGISTRATION_SUCCESS: userId=${newUser.id}, name=${newUser.name}, phone=${newUser.phone}")

                val session = AuthSession(
                  token = sessionToken,
                  userId = newUser.id,
                  createdAtMillis = System.currentTimeMillis(),
                  expiresAtMillis = System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000L,
                )
                sessionManager.saveSession(session.token, newUser.id, session.expiresAtMillis)

                // Synchronize all registered accounts from shared DB immediately
                try {
                  RealBackendRepository.syncRegisteredAccounts(sessionToken)
                } catch (e: Exception) {
                  Log.w("OLIVE_AUTH", "Initial sync registered accounts: ${e.message}")
                }

                isProcessing = false
                onLoginSuccess(newUser, session)
              } catch (e: Exception) {
                isProcessing = false
                Log.e("OLIVE_AUTH", "REGISTRATION_FAILED: ${e.localizedMessage}", e)
                errorMessage = e.localizedMessage ?: "Registration failed. Please try again."
              }
            }
          },
        )
      }

      AuthStep.WELCOME -> {
        AuthWelcomeView(
          onCreateAccountClick = {
            errorMessage = null
            nameInput = ""
            phoneInput = ""
            otpInput = ""
            usernameInput = ""
            currentStep = AuthStep.REGISTRATION
          },
          onLoginClick = {
            errorMessage = null
            phoneInput = ""
            otpInput = ""
            currentStep = AuthStep.LOGIN_PHONE
          },
          onOpenServerSettings = { showServerConfigDialog = true },
        )
      }

      AuthStep.REG_NAME -> {
        AuthNameStepView(
          name = nameInput,
          onNameChange = {
            nameInput = it
            errorMessage = null
          },
          errorMessage = errorMessage,
          isProcessing = isProcessing,
          onContinue = {
            if (nameInput.trim().length < 2) {
              errorMessage = "Please enter your name (at least 2 characters)."
            } else {
              errorMessage = null
              isProcessing = true
              coroutineScope.launch {
                delay(200)
                isProcessing = false
                currentStep = AuthStep.REG_PHONE
              }
            }
          },
          onBack = { currentStep = AuthStep.WELCOME },
        )
      }

      AuthStep.REG_PHONE -> {
        AuthPhoneStepView(
          stepIndicator = "Step 2 of 3 • Phone Number",
          title = "Phone Number",
          subtitle = "Enter your phone number. It remains private and is only used for mutual contact discovery.",
          selectedCountry = selectedCountry,
          phoneNumber = phoneInput,
          onCountrySelected = { selectedCountry = it },
          onPhoneChange = {
            phoneInput = it
            errorMessage = null
          },
          errorMessage = errorMessage,
          isProcessing = isProcessing,
          buttonText = "CONTINUE • CHOOSE AVATAR",
          processingText = "CHECKING...",
          onOpenServerSettings = { showServerConfigDialog = true },
          onContinue = {
            val cleanDigits = phoneInput.filter { it.isDigit() }
            if (cleanDigits.length < 7 || cleanDigits.length > 15) {
              errorMessage = "Please enter a valid phone number (7 to 15 digits)."
              return@AuthPhoneStepView
            }
            errorMessage = null
            isProcessing = true
            coroutineScope.launch {
              val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
              val isRegistered = FirebaseBackendService.isPhoneRegistered(formattedE164) ||
                RealBackendRepository.findAccountByPhone(formattedE164) != null
              isProcessing = false
              if (isRegistered) {
                errorMessage = "This phone number is already registered. Please log in."
              } else {
                verifiedUid = "user_${System.currentTimeMillis()}_${cleanDigits.takeLast(4)}"
                verifiedPhone = formattedE164
                val baseHandle = nameInput.trim().lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }
                usernameInput = "@${baseHandle.ifEmpty { "user" }}"
                currentStep = AuthStep.REG_AVATAR
              }
            }
          },
          onBack = { currentStep = AuthStep.REG_NAME },
        )
      }

      AuthStep.REG_OTP -> {
        AuthOtpStepView(
          phoneNumber = fullFormattedPhone,
          otp = otpInput,
          onOtpChange = {
            otpInput = it.take(6)
            errorMessage = null
          },
          errorMessage = errorMessage,
          isProcessing = isProcessing,
          onVerify = {
            if (otpInput.trim().length != 6) {
              errorMessage = "Please enter all 6 digits."
              return@AuthOtpStepView
            }
            errorMessage = null
            isProcessing = true
            coroutineScope.launch {
              val signInResult = FirebaseBackendService.verifyOtpAndSignIn(
                verificationId = verificationId,
                smsCode = otpInput.trim(),
              )
              isProcessing = false
              signInResult.fold(
                onSuccess = { fbUser ->
                  verifiedUid = fbUser.uid
                  val effectivePhone = fbUser.phoneNumber ?: FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
                  verifiedPhone = effectivePhone
                  val existingProfile = FirebaseBackendService.getUserProfile(fbUser.uid)
                  if (existingProfile != null && existingProfile.accountState == com.example.model.AccountState.ACTIVE) {
                    val session = AuthSession(
                      token = "fb_session_${fbUser.uid}_${System.currentTimeMillis()}",
                      userId = existingProfile.id,
                    )
                    onLoginSuccess(existingProfile, session)
                  } else {
                    val baseHandle = nameInput.trim().lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }
                    usernameInput = "@${baseHandle.ifEmpty { "user" }}"
                    currentStep = AuthStep.COMPLETE_PROFILE
                  }
                },
                onFailure = { error ->
                  errorMessage = error.localizedMessage ?: "Invalid verification code. Please try again."
                }
              )
            }
          },
          onResend = {
            if (activity == null) {
              errorMessage = "Activity unavailable"
              return@AuthOtpStepView
            }
            isProcessing = true
            coroutineScope.launch {
              val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
              FirebaseBackendService.sendPhoneOtp(
                activity = activity,
                e164PhoneNumber = formattedE164,
                resendToken = resendToken,
                callbacks = object : FirebaseBackendService.PhoneOtpCallbacks {
                  override fun onCodeSent(codeVerificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    isProcessing = false
                    verificationId = codeVerificationId
                    resendToken = token
                    errorMessage = null
                  }
                  override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    coroutineScope.launch {
                      val signInResult = FirebaseBackendService.signInWithCredential(credential)
                      isProcessing = false
                      signInResult.fold(
                        onSuccess = { fbUser ->
                          verifiedUid = fbUser.uid
                          verifiedPhone = fbUser.phoneNumber ?: formattedE164
                          currentStep = AuthStep.COMPLETE_PROFILE
                        },
                        onFailure = { error ->
                          errorMessage = error.localizedMessage ?: "Verification failed"
                        }
                      )
                    }
                  }
                  override fun onVerificationFailed(exception: Exception, userFriendlyMessage: String) {
                    isProcessing = false
                    errorMessage = userFriendlyMessage
                  }
                }
              )
            }
          },
          onChangePhoneNumber = {
            otpInput = ""
            errorMessage = null
            currentStep = AuthStep.REG_PHONE
          },
          onBack = { currentStep = AuthStep.REG_PHONE },
        )
      }

      AuthStep.REG_USERNAME -> {
        AuthUsernameStepView(
          username = usernameInput,
          onUsernameChange = {
            usernameInput = if (it.startsWith("@")) it else "@$it"
            errorMessage = null
          },
          errorMessage = errorMessage,
          isProcessing = isProcessing,
          onContinue = {
            val handle = usernameInput.removePrefix("@").trim()
            if (handle.length < 3 || handle.length > 25) {
              errorMessage = "Username must be between 3 and 25 characters."
              return@AuthUsernameStepView
            }
            if (!handle.all { it.isLetterOrDigit() || it == '_' }) {
              errorMessage = "Username can only contain letters, numbers, and underscores."
              return@AuthUsernameStepView
            }
            isProcessing = true
            coroutineScope.launch {
              val taken = FirebaseBackendService.isUsernameTaken("@$handle", verifiedUid)
              isProcessing = false
              if (taken) {
                errorMessage = "Username @$handle is already taken. Please choose another."
              } else {
                errorMessage = null
                currentStep = AuthStep.REG_AVATAR
              }
            }
          },
          onBack = { currentStep = AuthStep.REG_OTP },
        )
      }

      AuthStep.REG_AVATAR -> {
        AuthAvatarStepView(
          selectedAvatar = selectedAvatar,
          onAvatarSelected = { selectedAvatar = it },
          isProcessing = isProcessing,
          onContinue = {
            isProcessing = true
            coroutineScope.launch {
              val effectivePhone = if (verifiedPhone.isNotBlank()) verifiedPhone else fullFormattedPhone
              Log.i("OLIVE_AUTH", "REGISTRATION_REQUEST_SENT: name='$nameInput', normalizedPhone='$effectivePhone'")
              val result = RealBackendRepository.completeRegistration(
                uid = verifiedUid,
                name = nameInput,
                rawPhone = effectivePhone,
                username = usernameInput,
                avatar = selectedAvatar,
              )
              isProcessing = false
              when (result) {
                is CompleteRegistrationResult.Success -> {
                  Log.i("OLIVE_AUTH", "REGISTRATION_SUCCESS: userId=${result.user.id}, name=${result.user.name}, phone=${result.user.phone}")
                  sessionManager.saveUser(result.user)
                  sessionManager.saveSession(result.session.token, result.user.id, result.session.expiresAtMillis)
                  onLoginSuccess(result.user, result.session)
                }
                is CompleteRegistrationResult.Error -> {
                  Log.w("OLIVE_AUTH", "REGISTRATION_FAILED: ${result.message}")
                  errorMessage = result.message
                }
              }
            }
          },
          onBack = { currentStep = AuthStep.REG_PHONE },
        )
      }

      AuthStep.COMPLETE_PROFILE -> {
        AuthCompleteProfileStepView(
          verifiedPhone = if (verifiedPhone.isNotBlank()) verifiedPhone else fullFormattedPhone,
          initialName = nameInput,
          sessionToken = verifiedSessionToken,
          isProcessing = isProcessing,
          errorMessage = errorMessage,
          onComplete = { displayName, username, bio, country, avatarUrl ->
            errorMessage = null
            isProcessing = true
            coroutineScope.launch {
              val effectivePhone = if (verifiedPhone.isNotBlank()) verifiedPhone else fullFormattedPhone
              val result = RealBackendRepository.completeRegistration(
                uid = verifiedUid,
                name = displayName,
                rawPhone = effectivePhone,
                username = username,
                avatarUrl = avatarUrl,
                country = country,
                bio = bio,
                sessionToken = null,
              )
              isProcessing = false
              when (result) {
                is CompleteRegistrationResult.Success -> {
                  sessionManager.saveUser(result.user)
                  sessionManager.saveSession(result.session.token, result.user.id, result.session.expiresAtMillis)
                  onLoginSuccess(result.user, result.session)
                }
                is CompleteRegistrationResult.Error -> {
                  errorMessage = result.message
                }
              }
            }
          },
          onBack = { currentStep = AuthStep.REG_PHONE },
        )
      }

      AuthStep.REG_SUCCESS -> {
        val user = registeredUserResult
        if (user != null) {
          AuthRegistrationSuccessView(
            user = user,
            onEnterApp = {
              onLoginSuccess(user, registeredSessionResult)
            },
          )
        } else {
          errorMessage = "Registration data was missing. Please try again."
          currentStep = AuthStep.REG_PHONE
        }
      }

      AuthStep.LOGIN_PHONE -> {
        AuthPhoneStepView(
          stepIndicator = "Existing User • Sign In",
          title = "Login",
          subtitle = "Enter your registered phone number to access your account.",
          selectedCountry = selectedCountry,
          phoneNumber = phoneInput,
          onCountrySelected = { selectedCountry = it },
          onPhoneChange = {
            phoneInput = it
            errorMessage = null
          },
          errorMessage = errorMessage,
          isProcessing = isProcessing,
          buttonText = "LOG IN",
          processingText = "LOGGING IN...",
          onOpenServerSettings = { showServerConfigDialog = true },
          onContinue = {
            val cleanDigits = phoneInput.filter { it.isDigit() }
            if (cleanDigits.length < 7 || cleanDigits.length > 15) {
              errorMessage = "Please enter a valid phone number (7 to 15 digits)."
              return@AuthPhoneStepView
            }
            errorMessage = null
            isProcessing = true
            coroutineScope.launch {
              val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
              val normalizedPhone = RealBackendRepository.normalizePhone(formattedE164)
              Log.i("OLIVE_AUTH", "LOGIN_REQUEST_SENT: phone='$formattedE164', normalized='$normalizedPhone'")
              val existingUser = RealBackendRepository.findAccountByPhone(formattedE164)
                ?: RealBackendRepository.findAccountByPhone(normalizedPhone)
                ?: sessionManager.getAllRegisteredUsers().firstOrNull {
                  val uClean = RealBackendRepository.normalizePhone(it.phone)
                  uClean == normalizedPhone ||
                    (cleanDigits.length >= 7 && it.phone.filter { c -> c.isDigit() }.endsWith(cleanDigits))
                }
                ?: FirebaseBackendService.getUserByPhone(formattedE164)

              isProcessing = false
              if (existingUser != null && existingUser.accountState == com.example.model.AccountState.ACTIVE) {
                FirebaseBackendService.setUserOnlineStatus(existingUser.id, true)
                val sessionToken = "session_${existingUser.id}_${System.currentTimeMillis()}"
                val session = AuthSession(
                  token = sessionToken,
                  userId = existingUser.id,
                  createdAtMillis = System.currentTimeMillis(),
                  expiresAtMillis = System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000L,
                )
                sessionManager.saveSession(session.token, existingUser.id, session.expiresAtMillis)
                sessionManager.saveUser(existingUser)
                sessionManager.saveRegisteredUserAccount(existingUser)
                RealBackendRepository.registerAccount(existingUser)
                Log.i("OLIVE_AUTH", "LOGIN_SUCCESS: userId=${existingUser.id}, name=${existingUser.name}, token=${session.token}")
                onLoginSuccess(existingUser, session)
              } else {
                Log.w("OLIVE_AUTH", "LOGIN_FAILED: Account not found for phone '$formattedE164'")
                errorMessage = "Account not found. Please register first."
                currentStep = AuthStep.LOGIN_ACCOUNT_NOT_FOUND
              }
            }
          },
          onBack = { currentStep = AuthStep.REGISTRATION },
        )
      }

      AuthStep.LOGIN_ACCOUNT_NOT_FOUND -> {
        AuthAccountNotFoundView(
          phoneNumber = fullFormattedPhone,
          onCreateAccount = {
            errorMessage = null
            nameInput = ""
            currentStep = AuthStep.REGISTRATION
          },
          onTryAnotherNumber = {
            errorMessage = null
            phoneInput = ""
            currentStep = AuthStep.LOGIN_PHONE
          },
        )
      }

      AuthStep.LOGIN_OTP -> {
        LaunchedEffect(Unit) {
          currentStep = AuthStep.LOGIN_PHONE
        }
      }
    }

    if (showServerConfigDialog) {
      FirebaseDiagnosticsDialog(
        onDismiss = { showServerConfigDialog = false },
      )
    }
  }
}

/**
 * Direct Real-Data Registration Screen.
 * First launch always presents this screen if no account exists on this device.
 * Collects Full Name, Phone Number, and Anime Character Profile Picture without OTP or SMS.
 */
@Composable
fun AuthRegistrationView(
  name: String,
  onNameChange: (String) -> Unit,
  phoneNumber: String,
  onPhoneChange: (String) -> Unit,
  selectedCountry: CountryCode,
  onCountrySelected: (CountryCode) -> Unit,
  selectedAvatar: AnimeAvatar,
  onAvatarSelected: (AnimeAvatar) -> Unit,
  errorMessage: String?,
  isProcessing: Boolean,
  onSubmit: () -> Unit,
  onGoToLogin: () -> Unit,
) {
  var showAvatarGallery by remember { mutableStateOf(false) }
  var showCountryPicker by remember { mutableStateOf(false) }

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val buttonScale by animateFloatAsState(
    targetValue = if (isPressed) 0.97f else 1f,
    animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
    label = "button_scale"
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 22.dp, vertical = 20.dp)
      .testTag("auth_registration_view"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 8. Top Action Buttons / Branding Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Transparent olive glass logo icon
      Surface(
        shape = CircleShape,
        color = Color(0x332A381D),
        border = BorderStroke(1.dp, Color(0x666B8349)),
        shadowElevation = 2.dp,
        modifier = Modifier.size(46.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = "OLIVE Logo",
            tint = Color(0xFFDFE6C8),
            modifier = Modifier.size(24.dp),
          )
        }
      }

      // Mode switch: Register / Login glass pill
      Surface(
        shape = RoundedCornerShape(percent = 50),
        color = Color(0x401E2A15),
        border = BorderStroke(1.dp, Color(0x336B8349)),
      ) {
        Row(
          modifier = Modifier.padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(percent = 50),
            color = Color(0xFF384A22),
            border = BorderStroke(1.dp, Color(0x608FAF45)),
          ) {
            Text(
              text = "Create Account",
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = Color(0xFFF7F9EE),
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(percent = 50),
            color = Color.Transparent,
            modifier = Modifier
              .clickable { onGoToLogin() }
              .testTag("login_button"),
          ) {
            Text(
              text = "Log In",
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
              color = Color(0xFFBAC7A7),
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }
      }
    }

    // Title & Subtitle with Light-Cream typography
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(vertical = 4.dp),
    ) {
      Text(
        text = "Welcome to OLIVE",
        style = MaterialTheme.typography.headlineMedium.copy(
          fontWeight = FontWeight.Bold,
          color = Color(0xFFF1F4E8),
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("auth_welcome_title"),
      )

      Text(
        text = "Private chatting for real contacts. Create your account to start chatting.",
        style = MaterialTheme.typography.bodyMedium.copy(
          color = Color(0xFFBAC7A7),
          textAlign = TextAlign.Center,
        ),
        modifier = Modifier.padding(horizontal = 12.dp),
      )
    }

    // PRD Section 7 & 8: Pending Friend Invitation Banner for Logged-Out / Unregistered User
    val context = LocalContext.current
    val pendingInviteToken = remember(context) { SessionManager(context).getPendingFriendInviteToken() }
    var pendingSenderName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pendingInviteToken) {
      if (!pendingInviteToken.isNullOrBlank()) {
        try {
          val res = com.example.data.api.ExternalSmsAuthRepository.getFriendInviteInfo(pendingInviteToken)
          pendingSenderName = res.getOrNull()?.sender?.displayName ?: "A friend"
        } catch (_: Exception) {}
      }
    }

    if (!pendingInviteToken.isNullOrBlank()) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xF21C2612),
        border = BorderStroke(1.dp, Color(0xFF8BA742)),
        shadowElevation = 6.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp)
          .testTag("pending_invite_banner"),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = Color(0x338BA742),
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("💚", fontSize = 18.sp)
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "You have a Friend Request 💚",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = Color(0xFFF1F4E8),
            )
            Text(
              text = "${pendingSenderName ?: "A friend"} wants to add you on OLIVE. Create your account or log in to connect.",
              fontSize = 11.sp,
              color = Color(0xFFDFE6C8),
              lineHeight = 15.sp,
            )
          }
        }
      }
    }

    // Main Card: Semi-transparent dark-olive glass panel (ZERO white rectangular patches)
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = Color(0xCC1A2512), // Semi-transparent dark olive glass (~80% opacity)
      border = BorderStroke(1.dp, Color(0x556B8349)), // Subtle olive border
      shadowElevation = 4.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // 3. PROFILE PICTURE SECTION (Clean circular avatar, NO white rectangular background)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Anime Profile Picture",
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDFE6C8),
              ),
            )
            Text(
              text = "100 Famous Characters",
              style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFFBAC7A7),
              ),
            )
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("anime_pfp_selector_card"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            // Circular anime profile picture with thin cream/olive-gold circular border
            Box(
              modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(Color(0xFF243218))
                .border(2.dp, Color(0xFFD6C89E), CircleShape)
                .clickable { showAvatarGallery = true },
            ) {
              AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                  .data(selectedAvatar.avatarUrl)
                  .crossfade(true)
                  .build(),
                contentDescription = selectedAvatar.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = selectedAvatar.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFFF1F4E8),
              )
              Text(
                text = selectedAvatar.series,
                fontSize = 12.sp,
                color = Color(0xFFBAC7A7),
              )
            }

            // Compact dark-olive pill with cream text: [ Change ]
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = Color(0xFF28361C),
              border = BorderStroke(1.dp, Color(0x808FAF45)),
              shadowElevation = 2.dp,
              modifier = Modifier
                .clickable { showAvatarGallery = true }
                .testTag("change_pfp_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Edit,
                  contentDescription = null,
                  tint = Color(0xFFF1F4E8),
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = "Change",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFF1F4E8),
                )
              }
            }
          }
        }

        // 5. FULL NAME FIELD
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Full Name",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = Color(0xFFDFE6C8),
            ),
          )
          OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = { Text("e.g. Alex Morgan", color = Color(0xFF8A9A7B)) },
            leadingIcon = {
              Icon(
                Icons.Filled.Person,
                contentDescription = null,
                tint = Color(0xFFBAC7A7),
                modifier = Modifier.size(20.dp),
              )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = Color(0xFFB0C878),
              unfocusedBorderColor = Color(0x666B8349),
              focusedContainerColor = Color(0xB31E2A15),
              unfocusedContainerColor = Color(0xB31E2A15),
              focusedTextColor = Color(0xFFF1F4E8),
              unfocusedTextColor = Color(0xFFF1F4E8),
              cursorColor = Color(0xFFB0C878),
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("name_input_field"),
          )
        }

        // 4. PHONE NUMBER FIELD
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Phone Number",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = Color(0xFFDFE6C8),
            ),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Country selector glass pill
            Box {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xB31E2A15),
                border = BorderStroke(1.dp, Color(0x666B8349)),
                modifier = Modifier
                  .height(56.dp)
                  .clickable { showCountryPicker = true }
                  .testTag("phone_country_selector"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(selectedCountry.flag, fontSize = 18.sp)
                  Text(
                    selectedCountry.dialCode,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF1F4E8),
                    fontSize = 14.sp,
                  )
                  Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = Color(0xFFBAC7A7),
                  )
                }
              }

              DropdownMenu(
                expanded = showCountryPicker,
                onDismissRequest = { showCountryPicker = false },
                modifier = Modifier.background(Color(0xFF1E2A15)),
              ) {
                SampleData.countries.forEach { country ->
                  DropdownMenuItem(
                    text = {
                      Text(
                        "${country.flag} ${country.name} (${country.dialCode})",
                        color = Color(0xFFF1F4E8),
                      )
                    },
                    onClick = {
                      onCountrySelected(country)
                      showCountryPicker = false
                    },
                  )
                }
              }
            }

            // Phone digits input with phone icon
            OutlinedTextField(
              value = phoneNumber,
              onValueChange = onPhoneChange,
              placeholder = { Text("300 1234567", color = Color(0xFF8A9A7B)) },
              leadingIcon = {
                Icon(
                  Icons.Filled.Call,
                  contentDescription = null,
                  tint = Color(0xFFBAC7A7),
                  modifier = Modifier.size(19.dp),
                )
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              shape = RoundedCornerShape(14.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFB0C878),
                unfocusedBorderColor = Color(0x666B8349),
                focusedContainerColor = Color(0xB31E2A15),
                unfocusedContainerColor = Color(0xB31E2A15),
                focusedTextColor = Color(0xFFF1F4E8),
                unfocusedTextColor = Color(0xFFF1F4E8),
                cursorColor = Color(0xFFB0C878),
              ),
              modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .testTag("phone_input_field"),
            )
          }
        }
      }
    }

    // Error Message (Dark ruby / olive glass, no bright white card!)
    if (errorMessage != null) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0x403A1818),
        border = BorderStroke(1.dp, Color(0xFFE57373).copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            Icons.Filled.Warning,
            contentDescription = null,
            tint = Color(0xFFFFB4AB),
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = errorMessage,
            color = Color(0xFFFFB4AB),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // 6. MAIN "CREATE ACCOUNT & ENTER OLIVE" BUTTON (Prominent premium CTA)
    val buttonGradient = remember(isProcessing) {
      if (isProcessing) {
        Brush.horizontalGradient(
          listOf(Color(0xFF2B3A1C), Color(0xFF3B4F26), Color(0xFF2B3A1C))
        )
      } else {
        Brush.horizontalGradient(
          listOf(Color(0xFF384A22), Color(0xFF556B2F), Color(0xFF425628))
        )
      }
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .graphicsLayer {
          scaleX = buttonScale
          scaleY = buttonScale
        }
        .shadow(
          elevation = if (isPressed) 2.dp else 6.dp,
          shape = RoundedCornerShape(percent = 50),
          spotColor = Color(0xFF17210F),
        )
        .clip(RoundedCornerShape(percent = 50))
        .background(buttonGradient)
        .border(
          width = 1.dp,
          color = Color(0xFF8FAF45).copy(alpha = 0.5f),
          shape = RoundedCornerShape(percent = 50),
        )
        .clickable(
          enabled = !isProcessing,
          interactionSource = interactionSource,
          indication = ripple(color = Color(0xFFDFE6C8)),
          onClick = onSubmit,
        )
        .testTag("register_button")
        .testTag("name_continue_button"),
      contentAlignment = Alignment.Center,
    ) {
      if (isProcessing) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          CircularProgressIndicator(
            color = Color(0xFFF1F4E8),
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "CREATING ACCOUNT...",
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            fontSize = 14.sp,
            color = Color(0xFFF1F4E8),
          )
        }
      } else {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Text(
            text = "CREATE ACCOUNT",
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
            fontSize = 14.sp,
            color = Color(0xFFF7F9EE),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = Color(0xFFDCE8BD),
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "ENTER OLIVE",
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
            fontSize = 14.sp,
            color = Color(0xFFDCE8BD),
          )
        }
      }
    }

    // 7. LOGIN BUTTON ("Already have an account?  LOG IN")
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Text(
        text = "Already have an account?",
        style = MaterialTheme.typography.bodyMedium.copy(
          color = Color(0xFFBAC7A7),
          fontSize = 14.sp,
        ),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Surface(
        shape = RoundedCornerShape(percent = 50),
        color = Color(0x332A381D),
        border = BorderStroke(1.dp, Color(0xFF8FAF45).copy(alpha = 0.7f)),
        shadowElevation = 1.dp,
        modifier = Modifier
          .clickable { onGoToLogin() }
          .testTag("login_button"),
      ) {
        Text(
          text = "LOG IN",
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = Color(0xFFF1F4E8),
          letterSpacing = 0.6.sp,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }

  if (showAvatarGallery) {
    com.example.ui.components.AnimeAvatarGalleryDialog(
      currentAvatar = selectedAvatar,
      onAvatarSelected = {
        onAvatarSelected(it)
        showAvatarGallery = false
      },
      onDismiss = { showAvatarGallery = false },
    )
  }
}

/**
 * 1. PRD Section 2: First Screen — Authentication Only
 */
@Composable
fun AuthWelcomeView(
  onCreateAccountClick: () -> Unit,
  onLoginClick: () -> Unit,
  onOpenServerSettings: () -> Unit = {},
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 28.dp, vertical = 24.dp)
      .testTag("auth_welcome_view"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.End,
    ) {
      IconButton(
        onClick = onOpenServerSettings,
        modifier = Modifier.testTag("server_settings_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Settings,
          contentDescription = "Server Settings",
          tint = NaturalPrimary.copy(alpha = 0.7f),
        )
      }
    }

    // Centered Hero Branding
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(32.dp),
        color = NaturalPrimary,
        shadowElevation = 8.dp,
        modifier = Modifier.size(96.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = "App Logo",
            tint = Color.White,
            modifier = Modifier.size(54.dp),
          )
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = NaturalPrimary,
            modifier = Modifier.size(24.dp),
          )
        }
      }

      Text(
        text = "Welcome to OLIVE",
        style = MaterialTheme.typography.headlineLarge.copy(
          fontWeight = FontWeight.Bold,
          color = NaturalPrimary,
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("auth_welcome_title"),
      )

      Text(
        text = "Private chatting for real contacts only",
        style = MaterialTheme.typography.bodyLarge.copy(
          color = NaturalOnSurfaceVariant,
          fontWeight = FontWeight.Medium,
        ),
        textAlign = TextAlign.Center,
      )

      Surface(
        shape = RoundedCornerShape(percent = 50),
        color = NaturalPrimaryContainer.copy(alpha = 0.6f),
        modifier = Modifier.padding(top = 4.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(Icons.Filled.Lock, contentDescription = null, tint = NaturalPrimary, modifier = Modifier.size(14.dp))
          Text(
            text = "Mutual Contact Protection Active",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = NaturalPrimary,
          )
        }
      }
    }

    // Strict 2-Button Action Bar: CREATE ACCOUNT and LOGIN
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Button(
        onClick = onCreateAccountClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp)
          .testTag("create_account_button"),
      ) {
        Text(
          text = "CREATE ACCOUNT",
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.sp,
          fontSize = 15.sp,
          color = NaturalOnPrimary,
        )
      }

      OutlinedButton(
        onClick = onLoginClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, Color(0xFF8FAF45).copy(alpha = 0.7f)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0x332A381D)),
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp)
          .testTag("login_button"),
      ) {
        Text(
          text = "LOGIN",
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.sp,
          fontSize = 15.sp,
          color = Color(0xFFF1F4E8),
        )
      }
    }
  }
}

/**
 * 2. PRD Section 3 Step 1: Name Step
 */
@Composable
fun AuthNameStepView(
  name: String,
  onNameChange: (String) -> Unit,
  errorMessage: String?,
  isProcessing: Boolean,
  onContinue: () -> Unit,
  onBack: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Step 1 of 5 • Your Identity",
          style = MaterialTheme.typography.labelMedium.copy(
            color = NaturalPrimary,
            fontWeight = FontWeight.Bold,
          ),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "What's your name?",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = "Enter your real full name or nickname so your mutual contacts can recognize you.",
          style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
        )
      }

      OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text("Your Name", color = Color(0xFFBAC7A7)) },
        placeholder = { Text("e.g. Ali Khan", color = Color(0xFF8A9A7B)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        isError = errorMessage != null,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = Color(0xFFB0C878),
          unfocusedBorderColor = Color(0x666B8349),
          focusedContainerColor = Color(0xB31E2A15),
          unfocusedContainerColor = Color(0xB31E2A15),
          focusedTextColor = Color(0xFFF1F4E8),
          unfocusedTextColor = Color(0xFFF1F4E8),
          cursorColor = Color(0xFFB0C878),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("name_input_field"),
      )

      if (errorMessage != null) {
        Text(
          text = errorMessage,
          color = Color(0xFFBA1A1A),
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.padding(start = 4.dp),
        )
      }
    }

    Button(
      onClick = onContinue,
      enabled = !isProcessing && name.trim().isNotBlank(),
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("name_continue_button"),
    ) {
      Text(
        text = if (isProcessing) "CHECKING..." else "CONTINUE",
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        fontSize = 15.sp,
      )
    }
  }
}

/**
 * 3. PRD Section 3 Step 2 & Section 6 Step 1: Phone Input View
 */
@Composable
fun AuthPhoneStepView(
  stepIndicator: String,
  title: String,
  subtitle: String,
  selectedCountry: CountryCode,
  phoneNumber: String,
  onCountrySelected: (CountryCode) -> Unit,
  onPhoneChange: (String) -> Unit,
  errorMessage: String?,
  isProcessing: Boolean,
  buttonText: String,
  processingText: String,
  onContinue: () -> Unit,
  onBack: () -> Unit,
  onOpenServerSettings: (() -> Unit)? = null,
) {
  var showCountryPicker by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stepIndicator,
            style = MaterialTheme.typography.labelMedium.copy(
              color = NaturalPrimary,
              fontWeight = FontWeight.Bold,
            ),
          )
        }
        if (onOpenServerSettings != null) {
          IconButton(
            onClick = onOpenServerSettings,
            modifier = Modifier.testTag("phone_server_settings_button"),
          ) {
            Icon(
              Icons.Filled.Settings,
              contentDescription = "Server Settings",
              tint = NaturalPrimary,
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
        )
      }

      // Phone Input Box with Country Code Dropdown
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Country Selector Pill
        Box {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xB31E2A15),
            border = BorderStroke(1.dp, Color(0x666B8349)),
            modifier = Modifier
              .height(56.dp)
              .clickable { showCountryPicker = true }
              .testTag("phone_country_selector"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(selectedCountry.flag, fontSize = 20.sp)
              Text(
                selectedCountry.dialCode,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF1F4E8),
                fontSize = 15.sp,
              )
              Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Color(0xFFBAC7A7))
            }
          }

          DropdownMenu(
            expanded = showCountryPicker,
            onDismissRequest = { showCountryPicker = false },
            modifier = Modifier.background(Color(0xFF1E2A15)),
          ) {
            SampleData.countries.forEach { country ->
              DropdownMenuItem(
                text = { Text("${country.flag} ${country.name} (${country.dialCode})", color = Color(0xFFF1F4E8)) },
                onClick = {
                  onCountrySelected(country)
                  showCountryPicker = false
                },
              )
            }
          }
        }

        // Phone Digits
        OutlinedTextField(
          value = phoneNumber,
          onValueChange = onPhoneChange,
          placeholder = { Text("300 1234567", color = Color(0xFF8A9A7B)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFB0C878),
            unfocusedBorderColor = Color(0x666B8349),
            focusedContainerColor = Color(0xB31E2A15),
            unfocusedContainerColor = Color(0xB31E2A15),
            focusedTextColor = Color(0xFFF1F4E8),
            unfocusedTextColor = Color(0xFFF1F4E8),
            cursorColor = Color(0xFFB0C878),
          ),
          modifier = Modifier
            .weight(1f)
            .height(56.dp)
            .testTag("phone_input_field"),
        )
      }

      if (errorMessage != null) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0x403A1818),
          border = BorderStroke(1.dp, Color(0xFFE57373).copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFFFB4AB), modifier = Modifier.size(18.dp))
              Text(
                text = errorMessage,
                color = Color(0xFFFFB4AB),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f),
              )
            }
            if (onOpenServerSettings != null && (errorMessage.contains("server", ignoreCase = true) || errorMessage.contains("backend", ignoreCase = true) || errorMessage.contains("unreachable", ignoreCase = true))) {
              TextButton(
                onClick = onOpenServerSettings,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.align(Alignment.End),
              ) {
                Text(
                  text = "Configure Server URL",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFDFE6C8)),
                )
              }
            }
          }
        }
      }
    }

    Button(
      onClick = onContinue,
      enabled = !isProcessing && phoneNumber.trim().length >= 7,
      shape = RoundedCornerShape(percent = 50),
      colors = ButtonDefaults.buttonColors(
        containerColor = Color(0xFF384A22),
        contentColor = Color(0xFFF7F9EE),
        disabledContainerColor = Color(0xFF243018).copy(alpha = 0.6f),
        disabledContentColor = Color(0xFFBAC7A7).copy(alpha = 0.6f),
      ),
      border = BorderStroke(1.dp, Color(0xFF8FAF45).copy(alpha = 0.5f)),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("phone_send_otp_button"),
    ) {
      Text(
        text = if (isProcessing) processingText else buttonText,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        fontSize = 15.sp,
      )
    }
  }
}

/**
 * 4. PRD Section 3 Step 3 & Section 6 Step 3: 6-Digit OTP Verification View
 */
@Composable
fun AuthOtpStepView(
  phoneNumber: String,
  otp: String,
  onOtpChange: (String) -> Unit,
  simulatedCarrierSms: String? = null,
  errorMessage: String?,
  isProcessing: Boolean,
  onVerify: () -> Unit,
  onResend: () -> Unit,
  onChangePhoneNumber: () -> Unit = {},
  onBack: () -> Unit,
) {
  var remainingCooldown by remember { mutableIntStateOf(60) }

  LaunchedEffect(remainingCooldown) {
    if (remainingCooldown > 0) {
      delay(1000)
      remainingCooldown -= 1
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Verification Code",
          style = MaterialTheme.typography.labelMedium.copy(
            color = NaturalPrimary,
            fontWeight = FontWeight.Bold,
          ),
        )
      }

      // External SMS Provider Notice (Backend-verified OTP)
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NaturalPrimaryContainer),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("otp_carrier_sms_banner"),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Filled.Security, contentDescription = null, tint = NaturalPrimary, modifier = Modifier.size(16.dp))
              Text("SMS Verification • Twilio Verify", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NaturalPrimary)
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = NaturalPrimary.copy(alpha = 0.15f),
            ) {
              Text(
                text = "External SMS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
          Text(
            text = "Enter the 6-digit code sent to your phone. Codes are verified securely by the backend.",
            fontSize = 12.sp,
            color = NaturalOnBackground,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Enter the 6-digit code sent to your phone.",
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = "Sent via SMS to $phoneNumber",
          style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
        )
      }

      // 6-digit input
      OutlinedTextField(
        value = otp,
        onValueChange = { newDigits ->
          onOtpChange(newDigits.filter { it.isDigit() }.take(6))
        },
        placeholder = { Text("• • • • • •") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        isError = errorMessage != null,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.titleLarge.copy(
          textAlign = TextAlign.Center,
          fontFamily = FontFamily.Monospace,
          letterSpacing = 8.sp,
          fontWeight = FontWeight.Bold,
        ),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = Color(0xFFB0C878),
          unfocusedBorderColor = Color(0x666B8349),
          focusedContainerColor = Color(0xB31E2A15),
          unfocusedContainerColor = Color(0xB31E2A15),
          focusedTextColor = Color(0xFFF1F4E8),
          unfocusedTextColor = Color(0xFFF1F4E8),
          cursorColor = Color(0xFFB0C878),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("otp_input_field"),
      )

      if (errorMessage != null) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0x403A1818),
          border = BorderStroke(1.dp, Color(0xFFE57373).copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFFFB4AB), modifier = Modifier.size(18.dp))
            Text(
              text = errorMessage,
              color = Color(0xFFFFB4AB),
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (remainingCooldown > 0) {
          Text(
            text = "Resend OTP in ${remainingCooldown}s",
            color = NaturalOnSurfaceVariant,
            fontSize = 13.sp,
            modifier = Modifier.padding(vertical = 8.dp),
          )
        } else {
          Text(
            text = "Didn't receive code? Resend OTP",
            color = NaturalPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier
              .clickable(enabled = !isProcessing) {
                remainingCooldown = 60
                onResend()
              }
              .padding(vertical = 8.dp)
              .testTag("otp_resend_button"),
          )
        }

        TextButton(
          onClick = onChangePhoneNumber,
          enabled = !isProcessing,
          modifier = Modifier.testTag("otp_change_phone_button"),
        ) {
          Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = NaturalPrimary)
          Spacer(modifier = Modifier.width(4.dp))
          Text("Change number", color = NaturalPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
      }
    }

    Button(
      onClick = onVerify,
      enabled = !isProcessing && otp.trim().length == 6,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("otp_verify_button"),
    ) {
      Text(
        text = if (isProcessing) "VERIFYING..." else "VERIFY",
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        fontSize = 15.sp,
      )
    }
  }
}

/**
 * 5. PRD Section 4 Step 4A: Username Setup
 */
@Composable
fun AuthUsernameStepView(
  username: String,
  onUsernameChange: (String) -> Unit,
  errorMessage: String?,
  isProcessing: Boolean,
  onContinue: () -> Unit,
  onBack: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Step 4 of 5 • Choose Username",
          style = MaterialTheme.typography.labelMedium.copy(
            color = NaturalPrimary,
            fontWeight = FontWeight.Bold,
          ),
        )
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = NaturalPrimaryContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NaturalPrimary)
          Column {
            Text("ACCOUNT VERIFIED ✓", fontWeight = FontWeight.Bold, color = NaturalPrimary, fontSize = 13.sp)
            Text("Phone verified successfully. Now claim your handle.", fontSize = 11.sp, color = NaturalOnSurfaceVariant)
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Choose Username",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = "Must be unique. 3-25 alphanumeric characters or underscores.",
          style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
        )
      }

      OutlinedTextField(
        value = username,
        onValueChange = onUsernameChange,
        label = { Text("Handle") },
        placeholder = { Text("@your_handle") },
        singleLine = true,
        isError = errorMessage != null,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = NaturalPrimary,
          unfocusedBorderColor = NaturalCardBorder,
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("username_input_field"),
      )

      if (errorMessage != null) {
        Text(
          text = errorMessage,
          color = Color(0xFFBA1A1A),
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
          modifier = Modifier.padding(start = 4.dp),
        )
      }
    }

    Button(
      onClick = onContinue,
      enabled = !isProcessing && username.trim().length >= 3,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("username_continue_button"),
    ) {
      Text(
        text = if (isProcessing) "CHECKING..." else "CONTINUE",
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        fontSize = 15.sp,
      )
    }
  }
}

/**
 * 6. PRD Section 4 Step 4B: Choose Anime Avatar View
 */
@Composable
fun AuthAvatarStepView(
  selectedAvatar: AnimeAvatar,
  onAvatarSelected: (AnimeAvatar) -> Unit,
  isProcessing: Boolean,
  onContinue: () -> Unit,
  onBack: () -> Unit,
) {
  var selectedSeries by remember { mutableStateOf("All") }
  val allSeries = remember {
    listOf("All") + AnimeAvatarCatalog.seriesList.filter { !it.contains("Popular") && !it.contains("Trending") }
  }

  val filteredAvatars = remember(selectedSeries) {
    if (selectedSeries == "All") {
      AnimeAvatarCatalog.avatars
    } else {
      AnimeAvatarCatalog.avatars.filter { it.series.contains(selectedSeries, ignoreCase = true) }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Step 5 of 5 • Anime Avatar",
          style = MaterialTheme.typography.labelMedium.copy(
            color = NaturalPrimary,
            fontWeight = FontWeight.Bold,
          ),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "CHOOSE YOUR ANIME AVATAR",
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = "Selected: ${selectedAvatar.name} (${selectedAvatar.series})",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = NaturalPrimary,
            fontWeight = FontWeight.SemiBold,
          ),
        )
      }

      // Series Filter Tabs
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp),
      ) {
        items(allSeries) { series ->
          val isSelected = selectedSeries == series
          Surface(
            shape = RoundedCornerShape(percent = 50),
            color = if (isSelected) NaturalPrimary else Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
            modifier = Modifier.clickable { selectedSeries = series },
          ) {
            Text(
              text = series,
              fontSize = 12.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) Color.White else NaturalOnSurfaceVariant,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
          }
        }
      }

      // Anime Avatars Grid
      LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(340.dp),
      ) {
        items(
          items = filteredAvatars,
          key = { it.id },
        ) { avatar ->
          val isSelected = selectedAvatar.id == avatar.id
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = if (isSelected) NaturalPrimaryContainer else Color.White),
            border = androidx.compose.foundation.BorderStroke(
              width = if (isSelected) 2.5.dp else 1.dp,
              color = if (isSelected) NaturalPrimary else NaturalCardBorder,
            ),
            modifier = Modifier
              .aspectRatio(0.85f)
              .clickable { onAvatarSelected(avatar) }
              .testTag("avatar_item_${avatar.id}"),
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Box(
                modifier = Modifier
                  .size(50.dp)
                  .clip(CircleShape)
                  .background(NaturalSecondaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                AsyncImage(
                  model = ImageRequest.Builder(LocalContext.current)
                    .data(avatar.avatarUrl)
                    .crossfade(true)
                    .build(),
                  contentDescription = avatar.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = avatar.name,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                textAlign = TextAlign.Center,
                color = if (isSelected) NaturalPrimary else NaturalOnBackground,
              )
            }
          }
        }
      }
    }

    Button(
      onClick = onContinue,
      enabled = !isProcessing,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("avatar_continue_button"),
    ) {
      Text(
        text = if (isProcessing) "CREATING ACCOUNT..." else "CONTINUE",
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        fontSize = 15.sp,
      )
    }
  }
}

/**
 * 7. PRD Section 5: Registration Complete View
 */
@Composable
fun AuthRegistrationSuccessView(
  user: User,
  onEnterApp: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 28.dp, vertical = 40.dp)
      .testTag("auth_success_view"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Big Celebration Checkmark
      Surface(
        shape = CircleShape,
        color = Color(0xFF2E7D32),
        modifier = Modifier.size(80.dp),
        shadowElevation = 6.dp,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(50.dp))
        }
      }

      Text(
        text = "✓ ACCOUNT CREATED",
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.Bold,
          color = Color(0xFF2E7D32),
          letterSpacing = 1.2.sp,
        ),
      )

      Text(
        text = "Welcome, ${user.name}!",
        style = MaterialTheme.typography.headlineMedium.copy(
          fontWeight = FontWeight.Bold,
          color = NaturalPrimary,
        ),
        textAlign = TextAlign.Center,
      )

      Text(
        text = "Your account is ready. You can now chat securely with verified mutual contacts.",
        style = MaterialTheme.typography.bodyMedium.copy(
          color = NaturalOnSurfaceVariant,
          textAlign = TextAlign.Center,
        ),
      )

      // Profile Summary Card
      Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DarkOliveSecondary),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier = Modifier
              .size(60.dp)
              .clip(CircleShape)
              .border(2.dp, NaturalPrimary, CircleShape),
          ) {
            AsyncImage(
              model = ImageRequest.Builder(LocalContext.current)
                .data(user.avatarUrl)
                .crossfade(true)
                .build(),
              contentDescription = user.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = "${user.name} ${user.countryFlag}",
              fontWeight = FontWeight.Bold,
              color = NaturalPrimary,
              fontSize = 17.sp,
            )
            Text(
              text = user.username,
              fontSize = 13.sp,
              color = NaturalOnSurfaceVariant,
              fontWeight = FontWeight.Medium,
            )
            Text(
              text = user.phone,
              fontSize = 12.sp,
              fontFamily = FontFamily.Monospace,
              color = NaturalOnSurfaceVariant,
            )
          }
        }
      }
    }

    Button(
      onClick = onEnterApp,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .testTag("enter_app_button"),
    ) {
      Text(
        text = "ENTER APP",
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        fontSize = 16.sp,
        color = NaturalOnPrimary,
      )
    }
  }
}

/**
 * 8. PRD Section 7: Account Not Found View
 */
@Composable
fun AuthAccountNotFoundView(
  phoneNumber: String,
  onCreateAccount: () -> Unit,
  onTryAnotherNumber: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 28.dp, vertical = 36.dp)
      .testTag("account_not_found_view"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Spacer(modifier = Modifier.height(20.dp))

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = Color(0xFFFDE8E8),
        modifier = Modifier.size(88.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = "Not Found",
            tint = Color(0xFFBA1A1A),
            modifier = Modifier.size(44.dp),
          )
        }
      }

      Text(
        text = "ACCOUNT NOT FOUND",
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          color = Color(0xFFBA1A1A),
          letterSpacing = 1.sp,
        ),
        textAlign = TextAlign.Center,
      )

      Text(
        text = "This phone number ($phoneNumber) is not registered.",
        style = MaterialTheme.typography.bodyLarge.copy(
          color = NaturalOnSurfaceVariant,
          fontWeight = FontWeight.Medium,
        ),
        textAlign = TextAlign.Center,
      )

      Text(
        text = "Create an account in less than a minute to start chatting with your mutual contacts.",
        style = MaterialTheme.typography.bodySmall.copy(
          color = NaturalOnSurfaceVariant,
          textAlign = TextAlign.Center,
        ),
      )
    }

    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Button(
        onClick = onCreateAccount,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("account_not_found_create_btn"),
      ) {
        Text(
          text = "CREATE ACCOUNT",
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.sp,
          fontSize = 15.sp,
        )
      }

      OutlinedButton(
        onClick = onTryAnotherNumber,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkOliveSecondary),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("account_not_found_retry_btn"),
      ) {
        Text(
          text = "TRY ANOTHER NUMBER",
          fontWeight = FontWeight.SemiBold,
          color = NaturalPrimary,
          fontSize = 14.sp,
        )
      }
    }
  }
}

/**
 * Part 2: Complete Your Profile (First-Time Registration Setup)
 * Allows user to:
 * - Select an image from device (Android PhotoPicker), choose an Anime Avatar preset, or remove picture
 * - Enter Display Name (required)
 * - Enter Username with real-time server check and visual availability feedback
 * - Enter Bio (optional)
 * - Select Country (auto-detected from phone dial code, editable)
 * - View verified phone badge (protected, never public)
 * - Save & Continue with loading state and backend persistence
 */
sealed interface UsernameStatus {
  object Idle : UsernameStatus
  object Checking : UsernameStatus
  object Available : UsernameStatus
  data class Taken(val message: String = "Username is already taken") : UsernameStatus
  data class Invalid(val message: String = "3-25 alphanumeric or underscore characters") : UsernameStatus
}

@Composable
fun AuthCompleteProfileStepView(
  verifiedPhone: String,
  initialName: String,
  sessionToken: String?,
  isProcessing: Boolean,
  errorMessage: String?,
  onComplete: (name: String, username: String, bio: String, country: String, avatarUrl: String) -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  var displayName by remember { mutableStateOf(initialName) }
  val baseHandle = remember(initialName) {
    initialName.trim().lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }
  }
  var usernameInput by remember { mutableStateOf(if (baseHandle.isNotBlank()) "@$baseHandle" else "@") }
  var bioInput by remember { mutableStateOf("") }

  // Auto-detect country from phone dial code
  val detectedCountry = remember(verifiedPhone) {
    RealBackendRepository.countries.firstOrNull { verifiedPhone.startsWith(it.dialCode) }
      ?: RealBackendRepository.countries.first()
  }
  var selectedCountry by remember { mutableStateOf(detectedCountry) }
  var showCountryDropdown by remember { mutableStateOf(false) }

  // Profile image: device image or preset avatar
  var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
  var selectedPresetAvatar by remember { mutableStateOf<AnimeAvatar?>(AnimeAvatarCatalog.avatars.first()) }
  var showPresetDialog by remember { mutableStateOf(false) }
  var isUploadingAvatar by remember { mutableStateOf(false) }

  // Photo Picker
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      selectedImageUri = uri
      selectedPresetAvatar = null
    }
  }

  // Real-time server-side username validation
  var usernameStatus by remember { mutableStateOf<UsernameStatus>(UsernameStatus.Idle) }

  LaunchedEffect(usernameInput) {
    val clean = usernameInput.removePrefix("@").trim()
    if (clean.length < 3) {
      usernameStatus = if (clean.isEmpty()) UsernameStatus.Idle else UsernameStatus.Invalid("At least 3 characters")
      return@LaunchedEffect
    }
    if (clean.length > 25) {
      usernameStatus = UsernameStatus.Invalid("Max 25 characters")
      return@LaunchedEffect
    }
    if (!clean.all { it.isLetterOrDigit() || it == '_' }) {
      usernameStatus = UsernameStatus.Invalid("Letters, numbers, and underscores only")
      return@LaunchedEffect
    }
    usernameStatus = UsernameStatus.Checking
    delay(350)
    val takenLocally = FirebaseBackendService.isUsernameTaken("@$clean", "")
    val takenInRepo = RealBackendRepository.registeredAccounts.value.values.any { it.username.equals("@$clean", ignoreCase = true) }
    val backendCheck = ExternalSmsAuthRepository.checkUsername("@$clean")
    if (takenLocally || takenInRepo || backendCheck?.available == false) {
      usernameStatus = UsernameStatus.Taken("Username @$clean is already taken")
    } else {
      usernameStatus = UsernameStatus.Available
    }
  }

  val isFormValid = displayName.trim().length >= 2 && usernameStatus is UsernameStatus.Available && !isProcessing && !isUploadingAvatar

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp)
      .verticalScroll(rememberScrollState())
      .testTag("auth_complete_profile_view"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Spacer(modifier = Modifier.height(20.dp))

    // Top Navigation
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("complete_profile_back_btn"),
      ) {
        Icon(
          Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = NaturalPrimary,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Step 2 of 2 • Profile Setup",
        style = MaterialTheme.typography.labelLarge.copy(
          color = NaturalPrimary,
          fontWeight = FontWeight.Bold,
        ),
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Complete Your Profile 🌿",
      style = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
      ),
      textAlign = TextAlign.Center,
      modifier = Modifier.testTag("complete_profile_title"),
    )

    Text(
      text = "Set up your public identity on Olive. Your phone number is verified and never shown publicly.",
      style = MaterialTheme.typography.bodySmall.copy(
        color = NaturalOnSurfaceVariant,
        textAlign = TextAlign.Center,
      ),
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    )

    Spacer(modifier = Modifier.height(16.dp))

    // --- Profile Picture Section ---
    Box(
      modifier = Modifier
        .size(100.dp)
        .clip(CircleShape)
        .background(NaturalSecondaryContainer)
        .border(3.dp, NaturalPrimary, CircleShape)
        .testTag("profile_avatar_preview"),
      contentAlignment = Alignment.Center,
    ) {
      when {
        selectedImageUri != null -> {
          AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
              .data(selectedImageUri)
              .crossfade(true)
              .build(),
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        selectedPresetAvatar != null -> {
          AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
              .data(selectedPresetAvatar!!.avatarUrl)
              .crossfade(true)
              .build(),
            contentDescription = selectedPresetAvatar!!.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        else -> {
          Icon(
            Icons.Filled.Person,
            contentDescription = "Default Avatar",
            tint = NaturalPrimary,
            modifier = Modifier.size(54.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Image Action Buttons
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedButton(
        onClick = {
          photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
          )
        },
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalPrimary.copy(alpha = 0.5f)),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        modifier = Modifier.testTag("pick_device_photo_btn"),
      ) {
        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp), tint = NaturalPrimary)
        Spacer(modifier = Modifier.width(4.dp))
        Text("From Device", fontSize = 12.sp, color = NaturalPrimary, fontWeight = FontWeight.SemiBold)
      }

      OutlinedButton(
        onClick = { showPresetDialog = true },
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        modifier = Modifier.testTag("pick_preset_avatar_btn"),
      ) {
        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp), tint = NaturalPrimary)
        Spacer(modifier = Modifier.width(4.dp))
        Text("Avatars", fontSize = 12.sp, color = NaturalPrimary, fontWeight = FontWeight.SemiBold)
      }

      if (selectedImageUri != null || (selectedPresetAvatar != null && selectedPresetAvatar != AnimeAvatarCatalog.avatars.first())) {
        IconButton(
          onClick = {
            selectedImageUri = null
            selectedPresetAvatar = AnimeAvatarCatalog.avatars.first()
          },
          modifier = Modifier.size(36.dp).testTag("remove_avatar_btn"),
        ) {
          Icon(Icons.Filled.Delete, contentDescription = "Remove Picture", tint = Color(0xFFC62828), modifier = Modifier.size(20.dp))
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // --- Display Name Input ---
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "Display Name *",
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        color = NaturalPrimary,
      )
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedTextField(
        value = displayName,
        onValueChange = { displayName = it },
        placeholder = { Text("e.g. Maya Lin") },
        leadingIcon = {
          Icon(Icons.Filled.Person, contentDescription = null, tint = NaturalPrimary)
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = NaturalPrimary,
          unfocusedBorderColor = NaturalCardBorder,
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("complete_profile_display_name_input"),
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // --- Username Input with Real-time Check ---
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "Username *",
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        color = NaturalPrimary,
      )
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedTextField(
        value = usernameInput,
        onValueChange = {
          val clean = it.filter { char -> char.isLetterOrDigit() || char == '_' || char == '@' }
          usernameInput = if (clean.startsWith("@")) clean else "@$clean"
        },
        placeholder = { Text("@username") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = when (usernameStatus) {
            is UsernameStatus.Available -> Color(0xFF2E7D32)
            is UsernameStatus.Taken -> Color(0xFFC62828)
            else -> NaturalPrimary
          },
          unfocusedBorderColor = NaturalCardBorder,
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White,
        ),
        trailingIcon = {
          when (usernameStatus) {
            is UsernameStatus.Checking -> {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = NaturalPrimary,
              )
            }
            is UsernameStatus.Available -> {
              Icon(Icons.Filled.Check, contentDescription = "Available", tint = Color(0xFF2E7D32))
            }
            is UsernameStatus.Taken -> {
              Icon(Icons.Filled.Close, contentDescription = "Taken", tint = Color(0xFFC62828))
            }
            else -> null
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("complete_profile_username_input"),
      )

      Spacer(modifier = Modifier.height(4.dp))

      // Status Indicator
      when (val st = usernameStatus) {
        is UsernameStatus.Checking -> {
          Text(
            text = "Checking username availability...",
            fontSize = 11.sp,
            color = NaturalOnSurfaceVariant,
          )
        }
        is UsernameStatus.Available -> {
          Text(
            text = "✓ Username is available",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF2E7D32),
          )
        }
        is UsernameStatus.Taken -> {
          Text(
            text = "✕ ${st.message}",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFC62828),
          )
        }
        is UsernameStatus.Invalid -> {
          Text(
            text = st.message,
            fontSize = 11.sp,
            color = NaturalOnSurfaceVariant,
          )
        }
        UsernameStatus.Idle -> {
          Text(
            text = "3-25 alphanumeric characters or underscores",
            fontSize = 11.sp,
            color = NaturalOnSurfaceVariant,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // --- Country Selection ---
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "Country",
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        color = NaturalPrimary,
      )
      Spacer(modifier = Modifier.height(4.dp))

      Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = { showCountryDropdown = true },
          shape = RoundedCornerShape(14.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
          colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkOliveSecondary),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("complete_profile_country_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(selectedCountry.flag, fontSize = 20.sp)
              Text(
                text = "${selectedCountry.name} (${selectedCountry.dialCode})",
                color = NaturalPrimary,
                fontWeight = FontWeight.Medium,
              )
            }
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = NaturalPrimary)
          }
        }

        DropdownMenu(
          expanded = showCountryDropdown,
          onDismissRequest = { showCountryDropdown = false },
          modifier = Modifier.height(300.dp),
        ) {
          RealBackendRepository.countries.forEach { country ->
            DropdownMenuItem(
              text = {
                Text("${country.flag} ${country.name} (${country.dialCode})")
              },
              onClick = {
                selectedCountry = country
                showCountryDropdown = false
              },
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // --- Bio Input (Optional) ---
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "Bio (Optional)",
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        color = NaturalPrimary,
      )
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedTextField(
        value = bioInput,
        onValueChange = { if (it.length <= 160) bioInput = it },
        placeholder = { Text("Tell friends a little about yourself...") },
        minLines = 2,
        maxLines = 3,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = NaturalPrimary,
          unfocusedBorderColor = NaturalCardBorder,
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("complete_profile_bio_input"),
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Verified Phone Badge
    Card(
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = NaturalSecondaryContainer.copy(alpha = 0.5f)),
      border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = NaturalPrimary, modifier = Modifier.size(16.dp))
        Text(
          text = "Phone $verifiedPhone is verified and will not be shared publicly.",
          style = MaterialTheme.typography.bodySmall.copy(color = NaturalPrimary, fontSize = 11.sp),
        )
      }
    }

    // Error banner
    if (errorMessage != null) {
      Spacer(modifier = Modifier.height(10.dp))
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(18.dp))
          Text(errorMessage, color = Color(0xFFC62828), fontSize = 12.sp)
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Save & Continue Button
    Button(
      onClick = {
        coroutineScope.launch {
          var avatarUrl = selectedPresetAvatar?.avatarUrl ?: "https://api.dicebear.com/7.x/bottts/png?seed=${usernameInput.removePrefix("@")}"
          if (selectedImageUri != null) {
            isUploadingAvatar = true
            try {
              val inputStream = context.contentResolver.openInputStream(selectedImageUri!!)
              val bytes = inputStream?.use { it.readBytes() }
              if (bytes != null && bytes.isNotEmpty()) {
                val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val dataUri = "data:image/jpeg;base64,$base64"
                if (!sessionToken.isNullOrBlank()) {
                  val uploadRes = ExternalSmsAuthRepository.uploadAvatar(sessionToken, dataUri)
                  if (uploadRes.isSuccess) {
                    avatarUrl = uploadRes.getOrThrow()
                  }
                }
              }
            } catch (e: Exception) {
              // Fallback to preset avatar URL
            }
            isUploadingAvatar = false
          }
          val cleanUsername = if (usernameInput.startsWith("@")) usernameInput.trim() else "@${usernameInput.trim()}"
          onComplete(displayName.trim(), cleanUsername, bioInput.trim(), selectedCountry.name, avatarUrl)
        }
      },
      enabled = isFormValid,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("complete_profile_save_btn"),
    ) {
      if (isProcessing || isUploadingAvatar) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = Color.White,
            strokeWidth = 2.dp,
          )
          Text(
            text = if (isUploadingAvatar) "UPLOADING AVATAR..." else "SAVING PROFILE...",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = 1.sp,
            fontSize = 14.sp,
          )
        }
      } else {
        Text(
          text = "SAVE & CONTINUE",
          fontWeight = FontWeight.Bold,
          color = Color.White,
          letterSpacing = 1.sp,
          fontSize = 15.sp,
        )
      }
    }

    Spacer(modifier = Modifier.height(30.dp))
  }

  // Preset Avatar Selection Dialog (100 Famous Anime Characters)
  if (showPresetDialog) {
    com.example.ui.components.AnimeAvatarGalleryDialog(
      currentAvatar = selectedPresetAvatar,
      onDismiss = { showPresetDialog = false },
      onAvatarSelected = { avatar ->
        selectedPresetAvatar = avatar
        selectedImageUri = null
        showPresetDialog = false
      },
    )
  }
}

/**
 * Comprehensive Firebase and Backend Diagnostics Dialog (PRD Sections 14 & 22)
 */
@Composable
fun FirebaseDiagnosticsDialog(
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var isRunning by remember { mutableStateOf(false) }
  var diagnostics by remember { mutableStateOf<com.example.data.FirebaseDiagnosticsResult?>(null) }
  val coroutineScope = rememberCoroutineScope()

  LaunchedEffect(Unit) {
    isRunning = true
    diagnostics = FirebaseBackendService.runDiagnostics(context)
    isRunning = false
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = DarkOliveSecondary,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Security,
          contentDescription = null,
          tint = NaturalPrimary,
          modifier = Modifier.size(24.dp),
        )
        Text(
          text = "Firebase Backend Diagnostics",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Real-time health report for OLIVE backend infrastructure and configuration:",
          style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
        )

        // Config Info Card
        val activeProjectId = try {
          com.google.firebase.FirebaseApp.getInstance().options.projectId ?: "ohlive-28080"
        } catch (e: Exception) {
          "ohlive-28080"
        }
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = NaturalSecondaryContainer.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Target Package: com.aistudio.olive.lounge", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("Firebase Project: $activeProjectId", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("Config File: app/google-services.json", fontSize = 11.sp, color = NaturalOnSurfaceVariant)
          }
        }

        if (isRunning) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = NaturalPrimary)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Running diagnostics...", fontSize = 12.sp)
          }
        } else if (diagnostics != null) {
          val diag = diagnostics!!

          // Status rows
          DiagnosticItemRow(
            label = "Network Connectivity",
            status = if (diag.isNetworkAvailable) "Online (Active Internet)" else "Offline (No Network)",
            isSuccess = diag.isNetworkAvailable,
          )

          DiagnosticItemRow(
            label = "FirebaseApp Core",
            status = if (diag.isFirebaseInitialized) "Initialized" else "Initialization Failed",
            isSuccess = diag.isFirebaseInitialized,
          )

          DiagnosticItemRow(
            label = "Firebase Auth Service",
            status = if (diag.isAuthAccessible) "Available" else "Unavailable",
            isSuccess = diag.isAuthAccessible,
          )

          DiagnosticItemRow(
            label = "Firestore Service",
            status = if (diag.isFirestoreAccessible) "Available" else "Unavailable",
            isSuccess = diag.isFirestoreAccessible,
          )

          DiagnosticItemRow(
            label = "Firestore Read Test",
            status = diag.firestoreReadTestStatus,
            isSuccess = diag.firestoreReadTestStatus.startsWith("OK"),
          )

          DiagnosticItemRow(
            label = "Firestore Write Test",
            status = diag.firestoreWriteTestStatus,
            isSuccess = diag.firestoreWriteTestStatus.startsWith("OK"),
          )

          DiagnosticItemRow(
            label = "google-services.json Status",
            status = when (diag.configState) {
              is com.example.data.FirebaseConfigState.Valid -> "Valid configuration (${diag.configState.apiKeyPrefix})"
              is com.example.data.FirebaseConfigState.PlaceholderDetected -> "Placeholder Key Detected"
              is com.example.data.FirebaseConfigState.Uninitialized -> "Uninitialized"
            },
            isSuccess = diag.configState is com.example.data.FirebaseConfigState.Valid,
          )

          if (diag.currentFirebaseUid != null) {
            DiagnosticItemRow(
              label = "Current Auth UID",
              status = diag.currentFirebaseUid,
              isSuccess = true,
            )
          }

          // Summary box
          Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (diag.configState is com.example.data.FirebaseConfigState.Valid) Color(0xFFE8F5E9) else Color(0xFFFDE8E8)
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = if (diag.configState is com.example.data.FirebaseConfigState.Valid) "Status Overview:" else "Attention Required:",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = if (diag.configState is com.example.data.FirebaseConfigState.Valid) Color(0xFF2E7D32) else Color(0xFFBA1A1A),
                ),
              )
              Text(
                text = diag.summaryMessage,
                fontSize = 11.sp,
                color = if (diag.configState is com.example.data.FirebaseConfigState.Valid) Color(0xFF1B5E20) else Color(0xFF8C1D18),
                lineHeight = 15.sp,
              )
            }
          }
        }

        Button(
          onClick = {
            isRunning = true
            coroutineScope.launch {
              diagnostics = FirebaseBackendService.runDiagnostics(context)
              isRunning = false
            }
          },
          enabled = !isRunning,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = NaturalPrimaryContainer,
            contentColor = NaturalPrimary,
          ),
          modifier = Modifier.fillMaxWidth().testTag("rerun_diagnostics_button"),
        ) {
          Text("Re-run Diagnostics", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        modifier = Modifier.testTag("dismiss_diagnostics_button"),
      ) {
        Text("Close", fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun DiagnosticItemRow(
  label: String,
  status: String,
  isSuccess: Boolean,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, fontSize = 11.sp, color = NaturalOnSurfaceVariant, modifier = Modifier.weight(1f))
    Text(
      text = status,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      color = if (isSuccess) Color(0xFF2E7D32) else Color(0xFFBA1A1A),
    )
  }
}

