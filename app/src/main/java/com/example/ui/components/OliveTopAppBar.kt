package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalTertiary

@Composable
fun OliveTopAppBar(
  hasUnreadNotifications: Boolean = true,
  onEcoClick: () -> Unit = {},
  onNotificationsClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding()
      .height(68.dp)
      .padding(horizontal = 20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Left Eco button with Natural Tones rounded pill container
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(NaturalPrimary.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center,
      ) {
        IconButton(
          onClick = onEcoClick,
          modifier = Modifier
            .size(44.dp)
            .testTag("top_app_bar_eco_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Eco,
            contentDescription = "Olive Lounge Eco Philosophy",
            tint = NaturalPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      // Center Title & Eyebrow Subtitle (Sanctuary / Lounge)
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "OLIVE",
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = (-0.5).sp,
          ),
          color = NaturalOnBackground,
          modifier = Modifier.testTag("top_app_bar_title"),
        )
        Text(
          text = "SANCTUARY & LOUNGE",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            letterSpacing = 2.sp,
          ),
          color = NaturalPrimary,
        )
      }

      // Right Notifications button with terracotta badge
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(NaturalPrimary.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center,
      ) {
        IconButton(
          onClick = onNotificationsClick,
          modifier = Modifier
            .size(44.dp)
            .testTag("top_app_bar_notifications_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Notifications,
              contentDescription = "Notifications",
              tint = NaturalOnBackground,
              modifier = Modifier.size(22.dp),
            )
            if (hasUnreadNotifications) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .offset(x = 6.dp, y = (-6).dp)
                  .clip(CircleShape)
                  .background(NaturalTertiary)
                  .testTag("notification_badge_dot"),
              )
            }
          }
        }
      }
    }
  }
}

