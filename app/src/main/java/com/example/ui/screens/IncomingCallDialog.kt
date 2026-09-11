package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.ActiveCallSession
import com.example.model.CallType
import com.example.model.RelationshipLevel
import com.example.ui.theme.NaturalSecondaryContainer

/**
 * Fullscreen Incoming Call UI (PRD Part 6 Section 4).
 * - Distinguishes Incoming Voice Call vs Incoming Video Call
 * - Pulsing avatar ring
 * - Direct [ DECLINE ] (Red) & [ ACCEPT ] (Green) actions
 */
@Composable
fun IncomingCallScreen(
  session: ActiveCallSession,
  onAccept: () -> Unit,
  onDecline: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val friend = session.remoteUser

  // Pulsing animation for incoming call alert
  val infiniteTransition = rememberInfiniteTransition(label = "incoming_pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.2f,
    animationSpec = infiniteRepeatable(
      animation = tween(1000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_scale",
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color(0xFF131A10),
            Color(0xFF1E2819),
            Color(0xFF0F140D),
          )
        )
      )
      .testTag("incoming_call_screen"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 28.dp, vertical = 48.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top Call Category Header
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(percent = 50),
          color = Color(0xFF5C612D).copy(alpha = 0.3f),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA3B18A).copy(alpha = 0.4f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = if (session.type == CallType.VIDEO) Icons.Filled.Videocam else Icons.Filled.Call,
              contentDescription = null,
              tint = Color(0xFF64FFDA),
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (session.type == CallType.VIDEO) "Incoming Video Call" else "Incoming Voice Call",
              color = Color.White,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            )
          }
        }

        Text(
          text = "${friend.name} is calling you",
          style = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFA3B18A)),
        )
      }

      // Center: Profile Avatar with Pulsing Rings
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Box(
            modifier = Modifier
              .size(180.dp)
              .scale(pulseScale)
              .clip(CircleShape)
              .background(Color(0xFF2A9D8F).copy(alpha = 0.2f))
          )
          Box(
            modifier = Modifier
              .size(150.dp)
              .scale(pulseScale * 0.95f)
              .clip(CircleShape)
              .background(Color(0xFF2A9D8F).copy(alpha = 0.35f))
          )

          Box(
            modifier = Modifier
              .size(130.dp)
              .clip(CircleShape)
              .background(NaturalSecondaryContainer)
              .border(3.dp, Color(0xFF64FFDA), CircleShape),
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
        }
      }

      // Bottom Actions: [ DECLINE ] and [ ACCEPT ]
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Decline Action
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onDecline,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
            shape = CircleShape,
            modifier = Modifier
              .size(68.dp)
              .testTag("incoming_call_decline_btn"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
          ) {
            Icon(
              Icons.Filled.CallEnd,
              contentDescription = "Decline",
              tint = Color.White,
              modifier = Modifier.size(30.dp),
            )
          }
          Text("Decline", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
        }

        // Accept Action
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onAccept,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A9D8F)),
            shape = CircleShape,
            modifier = Modifier
              .size(68.dp)
              .testTag("incoming_call_accept_btn"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
          ) {
            Icon(
              imageVector = if (session.type == CallType.VIDEO) Icons.Filled.Videocam else Icons.Filled.Call,
              contentDescription = "Accept",
              tint = Color.White,
              modifier = Modifier.size(30.dp),
            )
          }
          Text("Accept", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
        }
      }
    }
  }
}
