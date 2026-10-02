package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import com.example.ui.theme.DarkOliveAccent
import com.example.ui.theme.DarkOlivePrimary
import com.example.ui.theme.DarkOliveText
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalTertiary

@Composable
fun OliveTopAppBar(
  hasUnreadNotifications: Boolean = true,
  onSettingsClick: (() -> Unit)? = null,
  onSearchClick: (() -> Unit)? = null,
  onAiStudioClick: (() -> Unit)? = null,
  onEcoClick: () -> Unit = {},
  onNotificationsClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(Color.Transparent)
      .statusBarsPadding()
      .height(68.dp)
      .padding(horizontal = 16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Left Settings / Eco direct button - clean, transparent, no container box
      IconButton(
        onClick = onSettingsClick ?: onEcoClick,
        modifier = Modifier
          .size(44.dp)
          .testTag("top_app_bar_eco_button"),
      ) {
        Icon(
          imageVector = if (onSettingsClick != null) Icons.Filled.Settings else Icons.Filled.Eco,
          contentDescription = if (onSettingsClick != null) "Settings" else "Olive Lounge Eco Philosophy",
          tint = DarkOliveText,
          modifier = Modifier.size(24.dp),
        )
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
          color = DarkOliveText,
          modifier = Modifier.testTag("top_app_bar_title"),
        )
        Text(
          text = "SANCTUARY & LOUNGE",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            letterSpacing = 2.sp,
          ),
          color = DarkOlivePrimary,
        )
      }

      // Right action buttons - direct Search and Notifications without white boxes
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        if (onAiStudioClick != null) {
          IconButton(
            onClick = onAiStudioClick,
            modifier = Modifier
              .size(44.dp)
              .testTag("top_app_bar_ai_studio_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.AutoAwesome,
              contentDescription = "Olive AI Studio",
              tint = DarkOlivePrimary,
              modifier = Modifier.size(24.dp),
            )
          }
        }

        if (onSearchClick != null) {
          IconButton(
            onClick = onSearchClick,
            modifier = Modifier
              .size(44.dp)
              .testTag("top_app_bar_search_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = "Search",
              tint = DarkOliveText,
              modifier = Modifier.size(24.dp),
            )
          }
        }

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
              tint = DarkOliveText,
              modifier = Modifier.size(24.dp),
            )
            if (hasUnreadNotifications) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .offset(x = 6.dp, y = (-6).dp)
                  .clip(CircleShape)
                  .background(DarkOliveAccent)
                  .testTag("notification_badge_dot"),
              )
            }
          }
        }
      }
    }
  }
}

