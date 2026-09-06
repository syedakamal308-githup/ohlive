package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.User
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalPrimary

/**
 * 💌 Invite Friends Dialog per PRD Section 5
 * Options:
 * - Share invite link
 * - Share invite code
 * - WhatsApp
 * - SMS
 * - Copy invite code
 */
@Composable
fun InviteFriendsDialog(
  currentUser: User,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val inviteCode = "OLIVE-${currentUser.id.takeLast(4).uppercase()}"
  val inviteMessage = "Join me on the secure contacts-only chat app! Download the app and connect with me using my invite code: $inviteCode https://olivechat.app/join/$inviteCode"

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(26.dp),
    containerColor = Color.White,
    modifier = modifier.testTag("invite_friends_dialog"),
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Invite Friends 💌",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = NaturalPrimary),
          )
          Text(
            text = "Connect with contacts not on the app yet",
            style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray),
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = NaturalPrimary)
        }
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F8)),
          border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "YOUR PERSONAL INVITE CODE",
              style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray, fontWeight = FontWeight.Bold),
            )
            Text(
              text = inviteCode,
              style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                color = NaturalPrimary,
                letterSpacing = 3.sp,
              ),
            )
          }
        }

        // WhatsApp Share Option
        Button(
          onClick = {
            try {
              val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage("com.whatsapp")
                putExtra(Intent.EXTRA_TEXT, inviteMessage)
              }
              context.startActivity(sendIntent)
            } catch (e: Exception) {
              val genericIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, inviteMessage)
              }
              context.startActivity(Intent.createChooser(genericIntent, "Invite friends via"))
            }
          },
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
          modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .testTag("invite_whatsapp_button"),
        ) {
          Text("Share via WhatsApp", color = Color.White, fontWeight = FontWeight.Bold)
        }

        // SMS Option
        OutlinedButton(
          onClick = {
            val smsIntent = Intent(Intent.ACTION_VIEW).apply {
              putExtra("sms_body", inviteMessage)
              type = "vnd.android-dir/mms-sms"
            }
            try {
              context.startActivity(smsIntent)
            } catch (e: Exception) {
              Toast.makeText(context, "SMS app not available", Toast.LENGTH_SHORT).show()
            }
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .testTag("invite_sms_button"),
        ) {
          Icon(Icons.Filled.Message, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Invite via SMS", color = NaturalPrimary)
        }

        // Copy Link / General Share Option
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
              clipboard.setPrimaryClip(ClipData.newPlainText("Invite Link", inviteMessage))
              Toast.makeText(context, "Invite link & code copied!", Toast.LENGTH_SHORT).show()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("copy_invite_link_button"),
          ) {
            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Copy Link", fontSize = 12.sp)
          }

          OutlinedButton(
            onClick = {
              val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, inviteMessage)
              }
              context.startActivity(Intent.createChooser(sendIntent, "Share invite via"))
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("share_invite_sheet_button"),
          ) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Share Link", fontSize = 12.sp)
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
      ) {
        Text("Done")
      }
    },
  )
}
