package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.media.AudioManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.CallRepository
import com.example.model.ActiveCallSession
import com.example.model.CallSessionStatus
import com.example.model.RelationshipLevel
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalSecondaryContainer
import kotlinx.coroutines.delay

/**
 * Fullscreen Voice Call Screen (PRD Part 6 Section 2, 7, 14, 16).
 * - Real audio routing with Android AudioManager
 * - Live duration timer starting strictly upon CONNECTED
 * - Speaker toggle, Mic mute, End Call
 * - Pulsing audio ripple wave animation
 * - End-to-end encryption indicator
 */
@Composable
fun VoiceCallScreen(
  session: ActiveCallSession,
  onEndCall: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

  var isMuted by remember { mutableStateOf(session.isMicMuted) }
  var isSpeakerOn by remember { mutableStateOf(session.isSpeakerOn) }
  var callDurationSec by remember { mutableIntStateOf(session.durationSeconds) }

  // Microphone permission launcher (PRD Section 11)
  var hasAudioPermission by remember { mutableStateOf(false) }
  val audioPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasAudioPermission = granted
  }

  LaunchedEffect(Unit) {
    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
  }

  // Audio routing lifecycle
  DisposableEffect(Unit) {
    try {
      audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
      audioManager?.isMicrophoneMute = isMuted
      audioManager?.isSpeakerphoneOn = isSpeakerOn
    } catch (_: Exception) {}

    onDispose {
      try {
        audioManager?.mode = AudioManager.MODE_NORMAL
        audioManager?.isMicrophoneMute = false
        audioManager?.isSpeakerphoneOn = false
      } catch (_: Exception) {}
    }
  }

  // Live duration timer: starts strictly when status == CONNECTED (PRD Section 14)
  LaunchedEffect(session.status) {
    if (session.status == CallSessionStatus.CONNECTED) {
      while (true) {
        delay(1000L)
        callDurationSec++
      }
    }
  }

  // Pulsing animation for calling / active audio
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_scale",
  )

  val friend = session.remoteUser

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color(0xFF1E2413), // Deep forest olive
            Color(0xFF2E341C),
            Color(0xFF161A0C),
          )
        )
      )
      .testTag("voice_call_screen"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp, vertical = 40.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top Status Bar: Call Type & Encryption
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            Icons.Filled.Lock,
            contentDescription = null,
            tint = Color(0xFFA3B18A),
            modifier = Modifier.size(14.dp),
          )
          Text(
            "End-to-End Encrypted Voice",
            fontSize = 12.sp,
            color = Color(0xFFA3B18A),
            fontWeight = FontWeight.Medium,
          )
        }

        Text(
          text = when (session.status) {
            CallSessionStatus.RINGING -> if (session.isIncoming) "Incoming call..." else "Ringing..."
            CallSessionStatus.CONNECTING -> "Connecting..."
            CallSessionStatus.CONNECTED -> CallRepository.formatDuration(callDurationSec)
            CallSessionStatus.REJECTED -> "Call Declined"
            CallSessionStatus.MISSED -> "Missed Call"
            CallSessionStatus.ENDED -> "Call Ended"
            else -> session.status.label
          },
          fontSize = if (session.status == CallSessionStatus.CONNECTED) 26.sp else 16.sp,
          fontWeight = if (session.status == CallSessionStatus.CONNECTED) FontWeight.Bold else FontWeight.Normal,
          color = Color.White,
        )
      }

      // Center: Profile Avatar with Pulsing Rings
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          // Animated glow ring
          if (session.status == CallSessionStatus.RINGING || session.status == CallSessionStatus.CONNECTED) {
            Box(
              modifier = Modifier
                .size(180.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(Color(0xFF5C612D).copy(alpha = 0.25f))
            )
            Box(
              modifier = Modifier
                .size(150.dp)
                .scale(pulseScale * 0.95f)
                .clip(CircleShape)
                .background(Color(0xFF5C612D).copy(alpha = 0.4f))
            )
          }

          // User Avatar
          Box(
            modifier = Modifier
              .size(130.dp)
              .clip(CircleShape)
              .background(NaturalSecondaryContainer)
              .border(3.dp, Color(0xFFA3B18A), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = ImageRequest.Builder(context)
                .data(friend.avatarUrl)
                .crossfade(true)
                .build(),
              contentDescription = friend.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }

        // Friend Name and Relationship Badge
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = friend.name,
              style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
              ),
            )
            when (friend.relationshipLevel) {
              RelationshipLevel.BESTIE -> Text("⭐", fontSize = 16.sp)
              RelationshipLevel.CLOSE_FRIEND -> Text("💚", fontSize = 16.sp)
              else -> {}
            }
          }

          Text(
            text = friend.username,
            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFA3B18A)),
          )

          if (!friend.isOnline && session.status == CallSessionStatus.RINGING) {
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = Color(0xFFE76F51).copy(alpha = 0.2f),
              modifier = Modifier.padding(top = 4.dp),
            ) {
              Text(
                text = "Friend is offline",
                color = Color(0xFFE76F51),
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      }

      // Bottom: Controls (Speaker, Mute, End Call)
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Speaker Toggle (PRD Section 2)
          CallControlButton(
            icon = if (isSpeakerOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeDown,
            label = if (isSpeakerOn) "Speaker" else "Earpiece",
            isActive = isSpeakerOn,
            onClick = {
              isSpeakerOn = !isSpeakerOn
              audioManager?.isSpeakerphoneOn = isSpeakerOn
            },
            testTag = "voice_call_speaker_toggle",
          )

          // Microphone Mute Toggle (PRD Section 2)
          CallControlButton(
            icon = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
            label = if (isMuted) "Unmute" else "Mute",
            isActive = isMuted,
            onClick = {
              isMuted = !isMuted
              audioManager?.isMicrophoneMute = isMuted
            },
            testTag = "voice_call_mic_toggle",
          )
        }

        // End Call Button (PRD Section 2)
        IconButton(
          onClick = { onEndCall(callDurationSec) },
          modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(Color(0xFFBA1A1A))
            .testTag("voice_call_end_btn"),
        ) {
          Icon(
            Icons.Filled.CallEnd,
            contentDescription = "End Call",
            tint = Color.White,
            modifier = Modifier.size(32.dp),
          )
        }
      }
    }
  }
}

/**
 * Reusable Call Control Button with Glassmorphism / Dark Olive Styling.
 */
@Composable
fun CallControlButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  isActive: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
    modifier = modifier,
  ) {
    IconButton(
      onClick = onClick,
      modifier = Modifier
        .size(56.dp)
        .clip(CircleShape)
        .background(if (isActive) Color.White else Color.White.copy(alpha = 0.15f))
        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
        .testTag(testTag),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (isActive) Color(0xFF1E2413) else Color.White,
        modifier = Modifier.size(26.dp),
      )
    }
    Text(
      text = label,
      color = Color.White.copy(alpha = 0.8f),
      fontSize = 12.sp,
    )
  }
}
