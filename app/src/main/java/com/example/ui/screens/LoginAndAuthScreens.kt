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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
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
  var verifiedSessionToken by remember { mutableStateOf<String?>(null) }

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
            val cleanDigits = phoneInput.filter { it.isDigit() }
            if (cleanDigits.length < 7 || cleanDigits.length > 15) {
              errorMessage = "Please enter a valid phone number."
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

              val otpResult = RealBackendRepository.requestExternalSmsOtp(formattedE164)
              isProcessing = false
              when (otpResult) {
                is OtpRequestResult.CodeSent -> {
                  otpInput = ""
                  errorMessage = null
                  currentStep = AuthStep.REG_OTP
                }
                is OtpRequestResult.ProviderNotConfigured -> {
                  errorMessage = otpResult.message
                }
                is OtpRequestResult.RateLimited -> {
                  errorMessage = otpResult.message
                }
                is OtpRequestResult.Error -> {
                  errorMessage = otpResult.message
                }
                else -> {
                  errorMessage = "Backend connection failed"
                }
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
              val result = RealBackendRepository.verifyExternalSmsOtp(
                e164PhoneNumber = fullFormattedPhone,
                smsCode = otpInput.trim(),
              )
              isProcessing = false
              when (result) {
                is VerifyOtpResult.RegistrationVerified -> {
                  verifiedUid = result.uid
                  verifiedPhone = result.phone
                  verifiedSessionToken = result.sessionToken
                  val baseHandle = nameInput.trim().lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }
                  usernameInput = "@${baseHandle.ifEmpty { "user" }}"
                  currentStep = AuthStep.COMPLETE_PROFILE
                }
                is VerifyOtpResult.LoginSuccess -> {
                  onLoginSuccess(result.user, result.session)
                }
                is VerifyOtpResult.InvalidOtp -> {
                  errorMessage = "Invalid verification code. Please try again."
                }
                is VerifyOtpResult.Expired -> {
                  errorMessage = result.message
                }
                is VerifyOtpResult.TooManyAttempts -> {
                  errorMessage = result.message
                }
                is VerifyOtpResult.ProviderNotConfigured -> {
                  errorMessage = result.message
                }
                is VerifyOtpResult.Error -> {
                  errorMessage = result.message
                }
                else -> {
                  errorMessage = "Invalid verification code. Please try again."
                }
              }
            }
          },
          onResend = {
            isProcessing = true
            coroutineScope.launch {
              val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
              val result = RealBackendRepository.requestExternalSmsOtp(formattedE164)
              isProcessing = false
              when (result) {
                is OtpRequestResult.CodeSent -> {
                  errorMessage = null
                }
                is OtpRequestResult.RateLimited -> {
                  errorMessage = result.message
                }
                is OtpRequestResult.ProviderNotConfigured -> {
                  errorMessage = result.message
                }
                is OtpRequestResult.Error -> {
                  errorMessage = result.message
                }
                else -> {
                  errorMessage = "Unable to send verification SMS."
                }
              }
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
                sessionToken = verifiedSessionToken,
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
          onBack = { currentStep = AuthStep.REG_OTP },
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
            val cleanDigits = phoneInput.filter { it.isDigit() }
            if (cleanDigits.length < 7 || cleanDigits.length > 15) {
              errorMessage = "Please enter a valid phone number."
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

              val otpResult = RealBackendRepository.requestExternalSmsOtp(formattedE164)
              isProcessing = false
              when (otpResult) {
                is OtpRequestResult.CodeSent -> {
                  otpInput = ""
                  errorMessage = null
                  currentStep = AuthStep.LOGIN_OTP
                }
                is OtpRequestResult.ProviderNotConfigured -> {
                  errorMessage = otpResult.message
                }
                is OtpRequestResult.RateLimited -> {
                  errorMessage = otpResult.message
                }
                is OtpRequestResult.Error -> {
                  errorMessage = otpResult.message
                }
                else -> {
                  errorMessage = "Backend connection failed"
                }
              }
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
              val result = RealBackendRepository.verifyExternalSmsOtp(
                e164PhoneNumber = fullFormattedPhone,
                smsCode = otpInput.trim(),
              )
              isProcessing = false
              when (result) {
                is VerifyOtpResult.LoginSuccess -> {
                  onLoginSuccess(result.user, result.session)
                }
                is VerifyOtpResult.RegistrationVerified -> {
                  verifiedUid = result.uid
                  verifiedPhone = result.phone
                  verifiedSessionToken = result.sessionToken
                  val baseHandle = nameInput.trim().lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }
                  usernameInput = "@${baseHandle.ifEmpty { "user" }}"
                  currentStep = AuthStep.COMPLETE_PROFILE
                }
                is VerifyOtpResult.InvalidOtp -> {
                  errorMessage = "Invalid verification code. Please try again."
                }
                is VerifyOtpResult.Expired -> {
                  errorMessage = result.message
                }
                is VerifyOtpResult.TooManyAttempts -> {
                  errorMessage = result.message
                }
                is VerifyOtpResult.ProviderNotConfigured -> {
                  errorMessage = result.message
                }
                is VerifyOtpResult.AccountNotFound -> {
                  currentStep = AuthStep.LOGIN_ACCOUNT_NOT_FOUND
                }
                is VerifyOtpResult.Error -> {
                  errorMessage = result.message
                }
                else -> {
                  errorMessage = "Invalid verification code. Please try again."
                }
              }
            }
          },
          onResend = {
            isProcessing = true
            coroutineScope.launch {
              val formattedE164 = FirebaseBackendService.formatE164(selectedCountry.dialCode, phoneInput)
              val result = RealBackendRepository.requestExternalSmsOtp(formattedE164)
              isProcessing = false
              when (result) {
                is OtpRequestResult.CodeSent -> {
                  errorMessage = null
                }
                is OtpRequestResult.RateLimited -> {
                  errorMessage = result.message
                }
                is OtpRequestResult.ProviderNotConfigured -> {
                  errorMessage = result.message
                }
                is OtpRequestResult.Error -> {
                  errorMessage = result.message
                }
                else -> {
                  errorMessage = "Unable to send verification SMS."
                }
              }
            }
          },
          onChangePhoneNumber = {
            otpInput = ""
            errorMessage = null
            currentStep = AuthStep.LOGIN_PHONE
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
          colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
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

  // Preset Avatar Selection Dialog
  if (showPresetDialog) {
    AlertDialog(
      onDismissRequest = { showPresetDialog = false },
      title = {
        Text(
          "Choose an Avatar Preset",
          fontWeight = FontWeight.Bold,
          color = NaturalPrimary,
        )
      },
      text = {
        Box(modifier = Modifier.height(320.dp)) {
          LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(AnimeAvatarCatalog.avatars.take(24)) { avatar ->
              val isSelected = selectedPresetAvatar?.id == avatar.id
              Box(
                modifier = Modifier
                  .size(80.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (isSelected) NaturalPrimary.copy(alpha = 0.15f) else Color.White)
                  .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) NaturalPrimary else NaturalCardBorder,
                    shape = RoundedCornerShape(12.dp),
                  )
                  .clickable {
                    selectedPresetAvatar = avatar
                    selectedImageUri = null
                    showPresetDialog = false
                  },
                contentAlignment = Alignment.Center,
              ) {
                AsyncImage(
                  model = ImageRequest.Builder(LocalContext.current)
                    .data(avatar.avatarUrl)
                    .crossfade(true)
                    .build(),
                  contentDescription = avatar.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showPresetDialog = false }) {
          Text("Cancel", color = NaturalPrimary)
        }
      },
      shape = RoundedCornerShape(20.dp),
      containerColor = Color.White,
    )
  }
}
