package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.User
import com.example.ui.FriendInviteDetails
import com.example.ui.theme.DarkOliveSecondary
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalPrimary

/**
 * 🫒 Real Friend Request Screen / Dialog (PRD Section 5, 6, 14, 15, 16, 17, 18, 19).
 * Opened automatically when receiver clicks a real OLIVE friend request link.
 *
 * Displays:
 * - Sender's Anime PFP
 * - "Sara wants to add you as a friend on OLIVE."
 * - [ Accept Friend ] -> Calls backend POST /api/friends/accept-invite
 * - [ Decline ] -> Calls backend POST /api/friends/decline-invite
 * - Success state with [ Open Chat ]
 * - Already friends state
 * - Expired / Invalid state
 */
@Composable
fun FriendRequestDialog(
  inviteDetails: FriendInviteDetails,
  isAccepting: Boolean,
  successMessage: String?,
  errorMessage: String?,
  onAccept: (String) -> Unit,
  onDecline: (String) -> Unit,
  onOpenChat: (User) -> Unit,
  onEnterFriendCode: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val sender = inviteDetails.sender
  val isInvalid = inviteDetails.notFound || inviteDetails.isExpired
  val isAlreadyFriends = inviteDetails.isAlreadyFriends || inviteDetails.status == "ACCEPTED" || successMessage != null

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = Color(0xF21C2612), // Translucent dark-olive glass
    tonalElevation = 8.dp,
    modifier = modifier.testTag("friend_request_dialog"),
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("🫒", fontSize = 20.sp)
          Text(
            text = when {
              isInvalid -> "Invalid Invite"
              isAlreadyFriends -> "Connected! 💚"
              else -> "Friend Request 💚"
            },
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = Color(0xFFF1F4E8),
            ),
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(32.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Close",
            tint = Color(0xFFBAC7A7),
          )
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (isInvalid) {
          // PRD Section 15: Invalid or Expired link
          Surface(
            shape = CircleShape,
            color = Color(0x33BA1A1A),
            modifier = Modifier.size(68.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("⏳", fontSize = 32.sp)
            }
          }

          Text(
            text = "This OLIVE invitation is invalid or has expired.",
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = Color(0xFFF1F4E8),
            textAlign = TextAlign.Center,
          )

          Text(
            text = "Ask your friend to send a fresh invite link, or enter their Friend Code manually.",
            fontSize = 12.sp,
            color = Color(0xFFBAC7A7),
            textAlign = TextAlign.Center,
          )
        } else {
          // Sender Anime Avatar
          Box(
            modifier = Modifier
              .size(88.dp)
              .clip(CircleShape)
              .background(Color(0xFF2A381D))
              .border(3.dp, Color(0xFF8BA742), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = ImageRequest.Builder(LocalContext.current)
                .data(sender.avatarUrl)
                .crossfade(true)
                .build(),
              contentDescription = sender.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = sender.name,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFFF1F4E8),
              )
              if (sender.countryFlag.isNotBlank()) {
                Text(text = sender.countryFlag, fontSize = 16.sp)
              }
            }

            Text(
              text = if (sender.username.startsWith("@")) sender.username else "@${sender.username}",
              fontSize = 12.sp,
              color = Color(0xFFA5C34A),
              fontWeight = FontWeight.SemiBold,
            )

            if (sender.bio.isNotBlank()) {
              Text(
                text = sender.bio,
                fontSize = 11.sp,
                color = Color(0xFFBAC7A7),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }

          // Status & Message
          if (successMessage != null || isAlreadyFriends) {
            // PRD Section 6 & 16: Accepted / Already Friends
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Color(0x332E7D32),
              border = BorderStroke(1.dp, Color(0xFF6B8349)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = successMessage ?: "You and ${sender.name} are now friends. 🌿",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = Color(0xFFF1F4E8),
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = "You can now chat, call, and play games together!",
                  fontSize = 11.sp,
                  color = Color(0xFFBAC7A7),
                  textAlign = TextAlign.Center,
                )
              }
            }
          } else {
            // Invitation prompt
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Color(0x332A381D),
              border = BorderStroke(1.dp, Color(0x666B8349)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "${sender.name} wants to add you as a friend on OLIVE.",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFDFE6C8),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          // Error Message Display
          if (errorMessage != null) {
            Text(
              text = errorMessage,
              fontSize = 12.sp,
              color = Color(0xFFFF897D),
              fontWeight = FontWeight.SemiBold,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    },
    confirmButton = {
      if (isInvalid) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDFE6C8)),
            border = BorderStroke(1.dp, Color(0x666B8349)),
            modifier = Modifier
              .weight(1f)
              .testTag("go_to_olive_button"),
          ) {
            Text("Go to OLIVE", fontSize = 12.sp)
          }
          Button(
            onClick = {
              onDismiss()
              onEnterFriendCode()
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NaturalPrimary,
              contentColor = NaturalOnPrimary,
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("enter_friend_code_button"),
          ) {
            Icon(Icons.Filled.QrCode, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Enter Code", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      } else if (isAlreadyFriends) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBAC7A7)),
            border = BorderStroke(1.dp, Color(0x666B8349)),
            modifier = Modifier.weight(1f),
          ) {
            Text("Close", fontSize = 12.sp)
          }
          Button(
            onClick = {
              onDismiss()
              onOpenChat(sender)
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NaturalPrimary,
              contentColor = NaturalOnPrimary,
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("open_chat_button"),
          ) {
            Icon(Icons.Filled.ChatBubble, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Open Chat", fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      } else {
        // Pending State: Accept / Decline
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { onDecline(inviteDetails.token) },
            enabled = !isAccepting,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBAC7A7)),
            border = BorderStroke(1.dp, Color(0x666B8349)),
            modifier = Modifier
              .weight(1f)
              .height(44.dp)
              .testTag("decline_friend_button"),
          ) {
            Text("Decline", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
          }

          Button(
            onClick = { onAccept(inviteDetails.token) },
            enabled = !isAccepting,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NaturalPrimary,
              contentColor = NaturalOnPrimary,
            ),
            modifier = Modifier
              .weight(1.3f)
              .height(44.dp)
              .testTag("accept_friend_button"),
          ) {
            if (isAccepting) {
              CircularProgressIndicator(
                color = NaturalOnPrimary,
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Connecting...", fontSize = 13.sp)
            } else {
              Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Accept Friend", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
          }
        }
      }
    },
  )
}
