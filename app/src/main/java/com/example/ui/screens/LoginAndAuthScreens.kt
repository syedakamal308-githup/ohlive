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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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

enum class AuthStep {
  WELCOME,
  REG_NAME,
  REG_PHONE,
  REG_OTP,
  REG_USERNAME,
  REG_AVATAR,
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
  var currentStep by remember { mutableStateOf(AuthStep.WELCOME) }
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

  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isProcessing by remember { mutableStateOf(false) }

  val fullFormattedPhone = "${selectedCountry.dialCode} ${phoneInput.trim()}"

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(NaturalBackground),
  ) {
    when (currentStep) {
      AuthStep.WELCOME -> {
        AuthWelcomeView(
          onCreateAccountClick = {
            errorMessage = null
            nameInput = ""
            phoneInput = ""
            otpInput = ""
            usernameInput = ""
            currentStep = AuthStep.REG_NAME
          },
          onLoginClick = {
            errorMessage = null
            phoneInput = ""
            otpInput = ""
            currentStep = AuthStep.LOGIN_PHONE
          },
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
          stepIndicator = "Step 2 of 5 • Phone Verification",
          title = "Phone Number",
          subtitle = "We'll send a 6-digit verification code to confirm your number.",
          selectedCountry = selectedCountry,
          phoneNumber = phoneInput,
          onCountrySelected = { selectedCountry = it },
          onPhoneChange = {
            phoneInput = it
            errorMessage = null
          },
          errorMessage = errorMessage,
          isProcessing = isProcessing,
          buttonText = "SEND OTP",
          processingText = "SENDING...",
          onContinue = {
            if (phoneInput.trim().length < 7) {
              errorMessage = "Please enter a valid phone number."
              return@AuthPhoneStepView
            }
            if (activity == null) {
              errorMessage = "System error: Android Activity unavailable."
              return@AuthPhoneStepView
            }
            errorMessage = null
            isProcessing = true
            coroutineScope.launch {
              val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
              val isRegistered = FirebaseBackendService.isPhoneRegistered(formattedE164)
              if (isRegistered) {
                isProcessing = false
                errorMessage = "This phone number is already registered. Please log in."
                return@launch
              }

              FirebaseBackendService.sendPhoneOtp(
                activity = activity,
                e164PhoneNumber = formattedE164,
                resendToken = resendToken,
                callbacks = object : FirebaseBackendService.PhoneOtpCallbacks {
                  override fun onCodeSent(codeVerificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    verificationId = codeVerificationId
                    resendToken = token
                    otpInput = ""
                    isProcessing = false
                    currentStep = AuthStep.REG_OTP
                  }

                  override fun onCodeAutoRetrievalTimeOut(codeVerificationId: String) {
                    verificationId = codeVerificationId
                    isProcessing = false
                  }

                  override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    isProcessing = true
                    coroutineScope.launch {
                      val result = FirebaseBackendService.signInWithCredential(credential)
                      isProcessing = false
                      result.fold(
                        onSuccess = { firebaseUser ->
                          verifiedUid = firebaseUser.uid
                          verifiedPhone = firebaseUser.phoneNumber ?: formattedE164
                          val baseHandle = nameInput.trim().lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }
                          usernameInput = "@${baseHandle.ifEmpty { "user" }}"
                          currentStep = AuthStep.REG_USERNAME
                        },
                        onFailure = { err ->
                          errorMessage = err.localizedMessage ?: "Verification error"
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
              val result = FirebaseBackendService.verifyOtpAndSignIn(
                verificationId = verificationId,
                smsCode = otpInput.trim(),
              )
              isProcessing = false
              result.fold(
                onSuccess = { firebaseUser ->
                  verifiedUid = firebaseUser.uid
                  verifiedPhone = firebaseUser.phoneNumber ?: fullFormattedPhone
                  val baseHandle = nameInput.trim().lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }
                  usernameInput = "@${baseHandle.ifEmpty { "user" }}"
                  currentStep = AuthStep.REG_USERNAME
                },
                onFailure = { err ->
                  errorMessage = err.localizedMessage ?: "Incorrect verification code. Please try again."
                }
              )
            }
          },
          onResend = {
            if (activity != null) {
              isProcessing = true
              val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
              FirebaseBackendService.sendPhoneOtp(
                activity = activity,
                e164PhoneNumber = formattedE164,
                resendToken = resendToken,
                callbacks = object : FirebaseBackendService.PhoneOtpCallbacks {
                  override fun onCodeSent(codeVerificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    verificationId = codeVerificationId
                    resendToken = token
                    isProcessing = false
                    errorMessage = null
                  }

                  override fun onCodeAutoRetrievalTimeOut(codeVerificationId: String) {
                    verificationId = codeVerificationId
                    isProcessing = false
                  }

                  override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    isProcessing = true
                    coroutineScope.launch {
                      val result = FirebaseBackendService.signInWithCredential(credential)
                      isProcessing = false
                      result.fold(
                        onSuccess = { firebaseUser ->
                          verifiedUid = firebaseUser.uid
                          verifiedPhone = firebaseUser.phoneNumber ?: formattedE164
                          val baseHandle = nameInput.trim().lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }
                          usernameInput = "@${baseHandle.ifEmpty { "user" }}"
                          currentStep = AuthStep.REG_USERNAME
                        },
                        onFailure = { err ->
                          errorMessage = err.localizedMessage ?: "Verification error"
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
                  registeredUserResult = result.user
                  registeredSessionResult = result.session
                  currentStep = AuthStep.REG_SUCCESS
                }
                is CompleteRegistrationResult.Error -> {
                  errorMessage = result.message
                }
              }
            }
          },
          onBack = { currentStep = AuthStep.REG_USERNAME },
        )
      }

      AuthStep.REG_SUCCESS -> {
        val user = registeredUserResult ?: SampleData.defaultUser
        AuthRegistrationSuccessView(
          user = user,
          onEnterApp = {
            onLoginSuccess(user, registeredSessionResult)
          },
        )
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
          buttonText = "CONTINUE",
          processingText = "CHECKING...",
          onContinue = {
            if (phoneInput.trim().length < 7) {
              errorMessage = "Please enter a valid phone number."
              return@AuthPhoneStepView
            }
            if (activity == null) {
              errorMessage = "System error: Android Activity unavailable."
              return@AuthPhoneStepView
            }
            errorMessage = null
            isProcessing = true
            coroutineScope.launch {
              val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
              val isRegistered = FirebaseBackendService.isPhoneRegistered(formattedE164)
              if (!isRegistered) {
                isProcessing = false
                currentStep = AuthStep.LOGIN_ACCOUNT_NOT_FOUND
                return@launch
              }

              FirebaseBackendService.sendPhoneOtp(
                activity = activity,
                e164PhoneNumber = formattedE164,
                resendToken = resendToken,
                callbacks = object : FirebaseBackendService.PhoneOtpCallbacks {
                  override fun onCodeSent(codeVerificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    verificationId = codeVerificationId
                    resendToken = token
                    otpInput = ""
                    isProcessing = false
                    currentStep = AuthStep.LOGIN_OTP
                  }

                  override fun onCodeAutoRetrievalTimeOut(codeVerificationId: String) {
                    verificationId = codeVerificationId
                    isProcessing = false
                  }

                  override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    isProcessing = true
                    coroutineScope.launch {
                      val result = FirebaseBackendService.signInWithCredential(credential)
                      isProcessing = false
                      result.fold(
                        onSuccess = { firebaseUser ->
                          val profile = FirebaseBackendService.getUserProfile(firebaseUser.uid)
                          if (profile != null) {
                            val session = AuthSession(
                              token = "fb_session_${firebaseUser.uid}",
                              userId = profile.id,
                            )
                            onLoginSuccess(profile, session)
                          } else {
                            verifiedUid = firebaseUser.uid
                            verifiedPhone = firebaseUser.phoneNumber ?: formattedE164
                            currentStep = AuthStep.REG_NAME
                          }
                        },
                        onFailure = { err ->
                          errorMessage = err.localizedMessage ?: "Verification error"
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
          onBack = { currentStep = AuthStep.WELCOME },
        )
      }

      AuthStep.LOGIN_ACCOUNT_NOT_FOUND -> {
        AuthAccountNotFoundView(
          phoneNumber = fullFormattedPhone,
          onCreateAccount = {
            errorMessage = null
            nameInput = ""
            otpInput = ""
            currentStep = AuthStep.REG_NAME
          },
          onTryAnotherNumber = {
            errorMessage = null
            phoneInput = ""
            currentStep = AuthStep.LOGIN_PHONE
          },
        )
      }

      AuthStep.LOGIN_OTP -> {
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
              val result = RealBackendRepository.verifyOtpWithFirebase(
                verificationId = verificationId,
                smsCode = otpInput.trim(),
                rawPhone = fullFormattedPhone,
              )
              isProcessing = false
              when (result) {
                is VerifyOtpResult.LoginSuccess -> {
                  onLoginSuccess(result.user, result.session)
                }
                is VerifyOtpResult.RegistrationVerified -> {
                  verifiedUid = result.uid
                  verifiedPhone = result.phone
                  currentStep = AuthStep.REG_NAME
                }
                is VerifyOtpResult.InvalidOtp -> {
                  errorMessage = result.message
                }
                is VerifyOtpResult.AccountNotFound -> {
                  currentStep = AuthStep.LOGIN_ACCOUNT_NOT_FOUND
                }
                else -> {
                  errorMessage = "Verification failed. Please check the code and try again."
                }
              }
            }
          },
          onResend = {
            if (activity != null) {
              isProcessing = true
              val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
              FirebaseBackendService.sendPhoneOtp(
                activity = activity,
                e164PhoneNumber = formattedE164,
                resendToken = resendToken,
                callbacks = object : FirebaseBackendService.PhoneOtpCallbacks {
                  override fun onCodeSent(codeVerificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    verificationId = codeVerificationId
                    resendToken = token
                    isProcessing = false
                    errorMessage = null
                  }

                  override fun onCodeAutoRetrievalTimeOut(codeVerificationId: String) {
                    verificationId = codeVerificationId
                    isProcessing = false
                  }

                  override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    isProcessing = true
                    coroutineScope.launch {
                      val result = FirebaseBackendService.signInWithCredential(credential)
                      isProcessing = false
                      result.fold(
                        onSuccess = { firebaseUser ->
                          val profile = FirebaseBackendService.getUserProfile(firebaseUser.uid)
                          if (profile != null) {
                            val session = AuthSession(
                              token = "fb_session_${firebaseUser.uid}",
                              userId = profile.id,
                            )
                            onLoginSuccess(profile, session)
                          } else {
                            verifiedUid = firebaseUser.uid
                            verifiedPhone = firebaseUser.phoneNumber ?: formattedE164
                            currentStep = AuthStep.REG_NAME
                          }
                        },
                        onFailure = { err ->
                          errorMessage = err.localizedMessage ?: "Verification error"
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
          onBack = { currentStep = AuthStep.LOGIN_PHONE },
        )
      }
    }
  }
}

/**
 * 1. PRD Section 2: First Screen — Authentication Only
 */
@Composable
fun AuthWelcomeView(
  onCreateAccountClick: () -> Unit,
  onLoginClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 28.dp, vertical = 36.dp)
      .testTag("auth_welcome_view"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Spacer(modifier = Modifier.height(16.dp))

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
        border = androidx.compose.foundation.BorderStroke(1.5.dp, NaturalPrimary),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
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
          color = NaturalPrimary,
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
        label = { Text("Your Name") },
        placeholder = { Text("e.g. Ali Khan") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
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
      ) {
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
            color = Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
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
                color = NaturalPrimary,
                fontSize = 15.sp,
              )
              Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = NaturalPrimary)
            }
          }

          DropdownMenu(
            expanded = showCountryPicker,
            onDismissRequest = { showCountryPicker = false },
          ) {
            SampleData.countries.forEach { country ->
              DropdownMenuItem(
                text = { Text("${country.flag} ${country.name} (${country.dialCode})") },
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
          placeholder = { Text("300 1234567") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NaturalPrimary,
            unfocusedBorderColor = NaturalCardBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
          ),
          modifier = Modifier
            .weight(1f)
            .height(56.dp)
            .testTag("phone_input_field"),
        )
      }

      if (errorMessage != null) {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFFDE8E8)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFBA1A1A), modifier = Modifier.size(18.dp))
            Text(
              text = errorMessage,
              color = Color(0xFFBA1A1A),
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            )
          }
        }
      }
    }

    Button(
      onClick = onContinue,
      enabled = !isProcessing && phoneNumber.trim().length >= 7,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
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
  onBack: () -> Unit,
) {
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

      // Real Cellular Carrier SMS Delivery Notice (Zero local/fake OTP generation)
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
              Icon(Icons.Filled.Chat, contentDescription = null, tint = NaturalPrimary, modifier = Modifier.size(16.dp))
              Text("SMS Verification • Firebase", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NaturalPrimary)
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = NaturalPrimary.copy(alpha = 0.15f),
            ) {
              Text(
                text = "Carrier SMS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
          Text(
            text = "Enter the 6-digit security code sent to $phoneNumber. Standard carrier messaging rates may apply.",
            fontSize = 12.sp,
            color = NaturalOnBackground,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Enter 6-digit verification code",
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
        onValueChange = onOtpChange,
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
          focusedBorderColor = NaturalPrimary,
          unfocusedBorderColor = NaturalCardBorder,
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("otp_input_field"),
      )

      if (errorMessage != null) {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFFDE8E8)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFBA1A1A), modifier = Modifier.size(18.dp))
            Text(
              text = errorMessage,
              color = Color(0xFFBA1A1A),
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
      ) {
        Text(
          text = "Didn't receive code? Resend OTP",
          color = NaturalPrimary,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          modifier = Modifier
            .clickable { onResend() }
            .padding(8.dp)
            .testTag("otp_resend_button"),
        )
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
        colors = CardDefaults.cardColors(containerColor = Color.White),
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
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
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
