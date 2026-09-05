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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.CountryCode
import com.example.data.SampleData
import com.example.model.AnimeAvatar
import com.example.model.User
import com.example.ui.theme.NaturalBackground
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondary
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface

enum class AuthStep {
  MAIN_SELECTION,
  PHONE_INPUT,
  OTP_VERIFICATION,
  CREATE_PROFILE,
}

@Composable
fun LoginAndAuthScreen(
  onLoginSuccess: (User) -> Unit,
  onScanQrClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var currentStep by remember { mutableStateOf(AuthStep.MAIN_SELECTION) }
  var selectedCountry by remember { mutableStateOf(SampleData.countries.first()) }
  var phoneNumberInput by remember { mutableStateOf("") }
  var otpInput by remember { mutableStateOf("482913") }
  var usernameInput by remember { mutableStateOf("Elena") }
  var userBioInput by remember { mutableStateOf("Ambient sound lover & casual gamer 🌸") }
  var selectedAvatar by remember { mutableStateOf(SampleData.animeAvatars[0]) }
  var readReceiptsEnabled by remember { mutableStateOf(true) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(NaturalBackground),
  ) {
    when (currentStep) {
      AuthStep.MAIN_SELECTION -> {
        MainAuthChoiceView(
          onContinuePhone = { currentStep = AuthStep.PHONE_INPUT },
          onContinueGoogle = {
            // Instant Google Auth simulation
            val googleUser = SampleData.currentUser.copy(
              id = "google_user_${System.currentTimeMillis()}",
              name = "Elena Vance",
              username = "@elena_google",
            )
            onLoginSuccess(googleUser)
          },
          onScanQr = onScanQrClick,
          onGuestLogin = {
            onLoginSuccess(SampleData.currentUser)
          },
        )
      }

      AuthStep.PHONE_INPUT -> {
        PhoneRegistrationView(
          selectedCountry = selectedCountry,
          phoneNumber = phoneNumberInput,
          onCountrySelected = { selectedCountry = it },
          onPhoneNumberChange = { phoneNumberInput = it },
          onSendOtp = { currentStep = AuthStep.OTP_VERIFICATION },
          onBack = { currentStep = AuthStep.MAIN_SELECTION },
        )
      }

      AuthStep.OTP_VERIFICATION -> {
        OtpVerificationView(
          phoneNumber = "${selectedCountry.dialCode} $phoneNumberInput",
          otpValue = otpInput,
          onOtpChange = { otpInput = it },
          onVerifySuccess = { currentStep = AuthStep.CREATE_PROFILE },
          onBack = { currentStep = AuthStep.PHONE_INPUT },
        )
      }

      AuthStep.CREATE_PROFILE -> {
        CreateAnimeProfileView(
          username = usernameInput,
          bio = userBioInput,
          selectedAvatar = selectedAvatar,
          readReceipts = readReceiptsEnabled,
          onUsernameChange = { usernameInput = it },
          onBioChange = { userBioInput = it },
          onAvatarSelected = { selectedAvatar = it },
          onReadReceiptsToggle = { readReceiptsEnabled = it },
          onCompleteProfile = {
            val newUser = User(
              id = "user_${System.currentTimeMillis()}",
              name = usernameInput.ifBlank { "Lounge User" },
              username = "@${usernameInput.lowercase().replace(" ", "_")}",
              countryFlag = selectedCountry.flag,
              avatarUrl = selectedAvatar.avatarUrl,
              animeAvatarCategory = selectedAvatar.category,
              status = "Online • Just joined",
              isOnline = true,
              bio = userBioInput,
              location = "${selectedCountry.name}",
              phone = "${selectedCountry.dialCode} $phoneNumberInput",
              gamesWon = 0,
              gamesPlayed = 0,
            )
            onLoginSuccess(newUser)
          },
        )
      }
    }
  }
}

/**
 * 1. Main Welcome & Sign-In Options View
 */
@Composable
fun MainAuthChoiceView(
  onContinuePhone: () -> Unit,
  onContinueGoogle: () -> Unit,
  onScanQr: () -> Unit,
  onGuestLogin: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp, vertical = 32.dp)
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    // App Logo & Branding
    Surface(
      shape = CircleShape,
      color = NaturalPrimaryContainer,
      modifier = Modifier
        .size(96.dp)
        .shadow(8.dp, CircleShape, ambientColor = NaturalPrimary.copy(alpha = 0.2f)),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text("🌿", fontSize = 46.sp)
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
      text = "Welcome to OLIVE",
      style = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.Black,
        color = NaturalPrimary,
        letterSpacing = 0.5.sp,
      ),
      modifier = Modifier.testTag("auth_welcome_title"),
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = "Simple, secure social chatting with anime avatars, private 6-digit rooms, and multiplayer games.",
      style = MaterialTheme.typography.bodyMedium.copy(
        color = NaturalOnSurfaceVariant,
        textAlign = TextAlign.Center,
      ),
      modifier = Modifier.padding(horizontal = 16.dp),
    )

    Spacer(modifier = Modifier.height(36.dp))

    // Action Buttons
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 📱 Continue with Phone Number
      Button(
        onClick = onContinuePhone,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaturalPrimary,
          contentColor = NaturalOnPrimary,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("auth_phone_button"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Filled.Phone, contentDescription = null)
          Text("Continue with Phone Number", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
      }

      // 🔵 Continue with Google
      OutlinedButton(
        onClick = onContinueGoogle,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = Color.White,
          contentColor = NaturalOnBackground,
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .shadow(2.dp, RoundedCornerShape(16.dp))
          .testTag("auth_google_button"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text("🔵", fontSize = 18.sp)
          Text("Continue with Google", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
      }

      // 📷 Scan QR Code
      OutlinedButton(
        onClick = onScanQr,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = Color.White,
          contentColor = NaturalPrimary,
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("auth_scan_qr_button"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = NaturalPrimary)
          Text("Scan QR Code to Login", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
      }

      // 🔐 Quick Demo / Sign In
      Button(
        onClick = onGuestLogin,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaturalSecondaryContainer,
          contentColor = NaturalPrimary,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("auth_guest_button"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
          Text("Quick Demo Login (Elena)", fontWeight = FontWeight.SemiBold)
        }
      }
    }

    Spacer(modifier = Modifier.height(28.dp))

    // Privacy notice
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(Icons.Filled.Shield, contentDescription = null, tint = NaturalPrimary, modifier = Modifier.size(16.dp))
      Text(
        text = "End-to-End Encrypted & Privacy Protected",
        style = MaterialTheme.typography.labelSmall.copy(color = NaturalOnSurfaceVariant),
      )
    }
  }
}

/**
 * 2. Phone Registration Screen
 */
@Composable
fun PhoneRegistrationView(
  selectedCountry: CountryCode,
  phoneNumber: String,
  onCountrySelected: (CountryCode) -> Unit,
  onPhoneNumberChange: (String) -> Unit,
  onSendOtp: () -> Unit,
  onBack: () -> Unit,
) {
  var countryDropdownOpen by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    IconButton(onClick = onBack, modifier = Modifier.testTag("phone_reg_back_button")) {
      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
    }

    Text(
      text = "Enter your phone number",
      style = MaterialTheme.typography.headlineSmall.copy(
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
      ),
    )

    Text(
      text = "OLIVE will send a one-time SMS verification code (OTP) to verify your account.",
      style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Country Selector Dropdown
    Box(modifier = Modifier.fillMaxWidth()) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { countryDropdownOpen = true }
          .testTag("country_picker_button"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${selectedCountry.flag}  ${selectedCountry.name} (${selectedCountry.dialCode})",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
          )
          Text("▼", color = NaturalPrimary, fontSize = 12.sp)
        }
      }

      DropdownMenu(
        expanded = countryDropdownOpen,
        onDismissRequest = { countryDropdownOpen = false },
      ) {
        SampleData.countries.forEach { country ->
          DropdownMenuItem(
            text = { Text("${country.flag} ${country.name} (${country.dialCode})") },
            onClick = {
              onCountrySelected(country)
              countryDropdownOpen = false
            },
          )
        }
      }
    }

    // Phone Number Input
    OutlinedTextField(
      value = phoneNumber,
      onValueChange = onPhoneNumberChange,
      label = { Text("Phone Number") },
      placeholder = { Text("e.g. 555 0192") },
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
        .fillMaxWidth()
        .testTag("phone_input_field"),
    )

    Spacer(modifier = Modifier.weight(1f))

    Button(
      onClick = onSendOtp,
      shape = RoundedCornerShape(percent = 50),
      colors = ButtonDefaults.buttonColors(
        containerColor = NaturalPrimary,
        contentColor = NaturalOnPrimary,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .testTag("send_otp_button"),
    ) {
      Text("Send Verification OTP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
  }
}

/**
 * 3. 6-Digit OTP Verification Screen
 */
@Composable
fun OtpVerificationView(
  phoneNumber: String,
  otpValue: String,
  onOtpChange: (String) -> Unit,
  onVerifySuccess: () -> Unit,
  onBack: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    IconButton(onClick = onBack, modifier = Modifier.testTag("otp_back_button")) {
      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
    }

    Text(
      text = "Verify Code",
      style = MaterialTheme.typography.headlineSmall.copy(
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
      ),
    )

    Text(
      text = "Enter the 6-digit code sent to $phoneNumber",
      style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
    )

    Spacer(modifier = Modifier.height(12.dp))

    // 6-digit OTP Display Box
    OutlinedTextField(
      value = otpValue,
      onValueChange = {
        if (it.length <= 6) onOtpChange(it)
      },
      label = { Text("6-Digit Secret OTP") },
      placeholder = { Text("482913") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      textStyle = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 8.sp,
        textAlign = TextAlign.Center,
        color = NaturalPrimary,
      ),
      shape = RoundedCornerShape(16.dp),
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

    Text(
      text = "Didn't receive code? Resend in 30s",
      style = MaterialTheme.typography.labelSmall.copy(color = NaturalPrimary),
      modifier = Modifier.align(Alignment.CenterHorizontally),
    )

    Spacer(modifier = Modifier.weight(1f))

    Button(
      onClick = onVerifySuccess,
      enabled = otpValue.length >= 4,
      shape = RoundedCornerShape(percent = 50),
      colors = ButtonDefaults.buttonColors(
        containerColor = NaturalPrimary,
        contentColor = NaturalOnPrimary,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .testTag("verify_otp_button"),
    ) {
      Text("Verify & Continue", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
  }
}

/**
 * 4. Create Your Profile View with Anime Avatars Picker (PRD Section 2 & 11)
 */
@Composable
fun CreateAnimeProfileView(
  username: String,
  bio: String,
  selectedAvatar: AnimeAvatar,
  readReceipts: Boolean,
  onUsernameChange: (String) -> Unit,
  onBioChange: (String) -> Unit,
  onAvatarSelected: (AnimeAvatar) -> Unit,
  onReadReceiptsToggle: (Boolean) -> Unit,
  onCompleteProfile: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp)
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text(
      text = "Create Your Profile",
      style = MaterialTheme.typography.headlineSmall.copy(
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
      ),
    )

    Text(
      text = "Real human profile photos are not allowed. Choose your unique anime avatar persona!",
      style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
    )

    // Current Selected Avatar Preview
    Box(
      modifier = Modifier
        .align(Alignment.CenterHorizontally)
        .size(104.dp),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .size(96.dp)
          .clip(CircleShape)
          .background(NaturalSecondaryContainer)
          .border(3.dp, NaturalPrimary, CircleShape),
        contentAlignment = Alignment.Center,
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

      Surface(
        shape = CircleShape,
        color = NaturalPrimary,
        modifier = Modifier
          .size(28.dp)
          .align(Alignment.BottomEnd),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(selectedAvatar.emoji, fontSize = 14.sp)
        }
      }
    }

    Text(
      text = "Selected: ${selectedAvatar.name} (${selectedAvatar.category})",
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
      ),
      modifier = Modifier.align(Alignment.CenterHorizontally),
    )

    // Anime Avatar Picker Carousel
    Text(
      text = "CHOOSE ANIME AVATAR STYLE",
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = NaturalOnSurfaceVariant,
      ),
    )

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
      items(SampleData.animeAvatars) { avatar ->
        val isSelected = avatar.id == selectedAvatar.id
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (isSelected) NaturalPrimaryContainer else Color.White,
          ),
          border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) NaturalPrimary else NaturalCardBorder,
          ),
          modifier = Modifier
            .width(86.dp)
            .clickable { onAvatarSelected(avatar) }
            .testTag("avatar_option_${avatar.id}"),
        ) {
          Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(NaturalSecondaryContainer),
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
            Text(
              text = avatar.name,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
              ),
              maxLines = 1,
            )
            Text(
              text = avatar.category,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.sp,
                color = NaturalOnSurfaceVariant,
              ),
              maxLines = 1,
            )
          }
        }
      }
    }

    // Username Field
    OutlinedTextField(
      value = username,
      onValueChange = onUsernameChange,
      label = { Text("Display Name") },
      placeholder = { Text("e.g. Elena") },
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
        .testTag("profile_setup_name_input"),
    )

    // Bio Field
    OutlinedTextField(
      value = bio,
      onValueChange = onBioChange,
      label = { Text("Bio / Status") },
      placeholder = { Text("What are you up to?") },
      maxLines = 2,
      shape = RoundedCornerShape(14.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NaturalPrimary,
        unfocusedBorderColor = NaturalCardBorder,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("profile_setup_bio_input"),
    )

    // Privacy Quick Toggle
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color.White,
      border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Read Receipts",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
          )
          Text(
            text = "Let friends see when you read their messages",
            style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
          )
        }
        Switch(
          checked = readReceipts,
          onCheckedChange = onReadReceiptsToggle,
          colors = SwitchDefaults.colors(
            checkedThumbColor = NaturalOnPrimary,
            checkedTrackColor = NaturalPrimary,
          ),
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Button(
      onClick = onCompleteProfile,
      shape = RoundedCornerShape(percent = 50),
      colors = ButtonDefaults.buttonColors(
        containerColor = NaturalPrimary,
        contentColor = NaturalOnPrimary,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .testTag("complete_profile_button"),
    ) {
      Text("Enter OLIVE Chat 🌿", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
  }
}
