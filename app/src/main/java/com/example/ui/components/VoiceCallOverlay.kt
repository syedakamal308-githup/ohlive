package com.example.ui.components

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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.CallStatus
import com.example.model.VoiceCallSession
import java.util.Locale

/**
 * 📞 Voice Calling Interface per PRD Section 8
 * Conforms to:
 * - Incoming Call (Accept / Decline)
 * - Outgoing Call (Ringing state)
 * - Active Call (Call Duration mm:ss, Mute button, Speaker button, End Call button)
 * - End / Declined state
 */
@Composable
fun VoiceCallOverlay(
  callSession: VoiceCallSession,
  onAccept: () -> Unit,
  onDecline: () -> Unit,
  onEndCall: () -> Unit,
  onToggleMute: () -> Unit,
  onToggleSpeaker: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val remoteUser = callSession.remoteUser
  val minutes = callSession.durationSeconds / 60
  val seconds = callSession.durationSeconds % 60
  val formattedDuration = String.format(Locale.US, "%02d:%02d", minutes, seconds)

  // Pulsing animation for ringing
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulseScale",
  )

  Dialog(
    onDismissRequest = {
      if (callSession.status == CallStatus.CONNECTED) {
        onEndCall()
      } else {
        onDecline()
      }
    },
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = modifier
        .fillMaxSize()
        .testTag("voice_call_overlay"),
      color = Color(0xFF1E232A),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Header info
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = when (callSession.status) {
              CallStatus.INCOMING_RINGING -> "Incoming Voice Call"
              CallStatus.OUTGOING_RINGING -> "Calling..."
              CallStatus.CONNECTED -> "Voice Call Active • E2EE 🔒"
              CallStatus.DECLINED -> "Call Declined"
              CallStatus.NO_ANSWER -> "No Answer"
              CallStatus.ENDED, CallStatus.IDLE -> "Call Ended"
            },
            style = MaterialTheme.typography.titleMedium.copy(
              color = Color.White.copy(alpha = 0.8f),
              letterSpacing = 1.sp,
            ),
          )

          Text(
            text = remoteUser.name,
            style = MaterialTheme.typography.headlineMedium.copy(
              fontWeight = FontWeight.Bold,
              color = Color.White,
            ),
          )

          if (callSession.status == CallStatus.CONNECTED) {
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
            ) {
              Text(
                text = formattedDuration,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF48CAE4),
                ),
                modifier = Modifier
                  .padding(horizontal = 14.dp, vertical = 4.dp)
                  .testTag("call_duration_timer"),
              )
            }
          } else {
            Text(
              text = "Verified Contact",
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF90E0EF)),
            )
          }
        }

        // Central Avatar with Ring animation
        Box(
          modifier = Modifier.size(200.dp),
          contentAlignment = Alignment.Center,
        ) {
          if (callSession.status == CallStatus.INCOMING_RINGING || callSession.status == CallStatus.OUTGOING_RINGING) {
            Box(
              modifier = Modifier
                .size(190.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(Color(0xFF2A9D8F).copy(alpha = 0.25f)),
            )
          }

          Box(
            modifier = Modifier
              .size(140.dp)
              .clip(CircleShape)
              .background(Color.DarkGray)
              .border(3.dp, Color(0xFF48CAE4), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = ImageRequest.Builder(LocalContext.current)
                .data(remoteUser.avatarUrl)
                .crossfade(true)
                .build(),
              contentDescription = remoteUser.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }

        // Status text / audio visualization note
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (callSession.status == CallStatus.CONNECTED) {
            Text(
              text = "🟢 HD Audio Connected • Mic ${if (callSession.isMuted) "Muted" else "Live"}",
              style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF52B788)),
              textAlign = TextAlign.Center,
            )
          } else if (callSession.status == CallStatus.INCOMING_RINGING) {
            Text(
              text = "${remoteUser.name} is calling you",
              style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.7f)),
            )
          }
        }

        // Control Buttons
        when (callSession.status) {
          CallStatus.INCOMING_RINGING -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // Decline button
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FilledIconButton(
                  onClick = onDecline,
                  colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFE63946)),
                  modifier = Modifier
                    .size(68.dp)
                    .testTag("decline_call_button"),
                ) {
                  Icon(
                    Icons.Filled.CallEnd,
                    contentDescription = "Decline Call",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp),
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Decline", color = Color.White, fontSize = 12.sp)
              }

              // Accept button
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FilledIconButton(
                  onClick = onAccept,
                  colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF2A9D8F)),
                  modifier = Modifier
                    .size(68.dp)
                    .testTag("accept_call_button"),
                ) {
                  Icon(
                    Icons.Filled.Call,
                    contentDescription = "Accept Call",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp),
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Accept", color = Color.White, fontSize = 12.sp)
              }
            }
          }

          CallStatus.CONNECTED, CallStatus.OUTGOING_RINGING -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // Mute Button
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FilledIconButton(
                  onClick = onToggleMute,
                  colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (callSession.isMuted) Color(0xFFE76F51) else Color.White.copy(alpha = 0.2f),
                  ),
                  modifier = Modifier
                    .size(56.dp)
                    .testTag("mute_call_button"),
                ) {
                  Icon(
                    if (callSession.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                    contentDescription = "Mute",
                    tint = Color.White,
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(if (callSession.isMuted) "Unmute" else "Mute", color = Color.White, fontSize = 11.sp)
              }

              // End Call Button
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FilledIconButton(
                  onClick = onEndCall,
                  colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFE63946)),
                  modifier = Modifier
                    .size(68.dp)
                    .testTag("end_call_button"),
                ) {
                  Icon(
                    Icons.Filled.CallEnd,
                    contentDescription = "End Call",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp),
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("End Call", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }

              // Speaker Button
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FilledIconButton(
                  onClick = onToggleSpeaker,
                  colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (callSession.isSpeakerOn) Color(0xFF48CAE4) else Color.White.copy(alpha = 0.2f),
                  ),
                  modifier = Modifier
                    .size(56.dp)
                    .testTag("speaker_call_button"),
                ) {
                  Icon(
                    if (callSession.isSpeakerOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    contentDescription = "Speaker",
                    tint = Color.White,
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Speaker", color = Color.White, fontSize = 11.sp)
              }
            }
          }

          else -> {
            // Dismiss button for ended / declined state
            FilledIconButton(
              onClick = onEndCall,
              colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Gray),
              modifier = Modifier
                .size(64.dp)
                .testTag("dismiss_ended_call_button"),
            ) {
              Icon(Icons.Filled.CallEnd, contentDescription = "Close", tint = Color.White)
            }
          }
        }
      }
    }
  }
}
