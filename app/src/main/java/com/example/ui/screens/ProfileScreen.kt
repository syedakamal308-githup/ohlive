package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.OliveOnPrimary
import com.example.ui.theme.OliveOnSurface
import com.example.ui.theme.OliveOnSurfaceVariant
import com.example.ui.theme.OliveOutline
import com.example.ui.theme.OliveOutlineVariant
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.OlivePrimaryContainer
import com.example.ui.theme.OliveSecondaryContainer
import com.example.ui.theme.OliveSecondaryFixed
import com.example.ui.theme.OliveSurfaceContainer
import com.example.ui.theme.OliveSurfaceContainerLow
import com.example.ui.theme.OliveSurfaceContainerLowest
import com.example.ui.theme.OliveTertiary
import com.example.ui.theme.OliveTertiaryFixed
import com.example.ui.theme.OliveTertiaryFixedDim

@Composable
fun ProfileScreen(
  isDarkTheme: Boolean,
  onToggleTheme: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var spatialAudioEnabled by remember { mutableStateOf(true) }
  var noiseCancellationEnabled by remember { mutableStateOf(true) }
  var notificationsEnabled by remember { mutableStateOf(true) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("profile_screen_lazy_column"),
    contentPadding = PaddingValues(
      start = 20.dp,
      end = 20.dp,
      top = 16.dp,
      bottom = 96.dp,
    ),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Header Profile Card
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .shadow(
            elevation = 4.dp,
            shape = RoundedCornerShape(28.dp),
            ambientColor = Color(0x145C612D),
          )
          .border(
            width = 1.dp,
            color = NaturalCardBorder,
            shape = RoundedCornerShape(28.dp),
          )
          .testTag("profile_header_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
          containerColor = Color.White,
        ),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Large Avatar
          Box(
            modifier = Modifier
              .size(92.dp)
              .clip(CircleShape)
              .border(3.dp, NaturalPrimary, CircleShape)
              .background(NaturalPrimaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "🌿",
              fontSize = 42.sp,
            )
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
                text = "Elena Vance 🇺🇸",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.Bold,
                  color = NaturalOnBackground,
                  fontSize = 22.sp,
                ),
              )
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Verified",
                tint = NaturalPrimary,
                modifier = Modifier.size(18.dp),
              )
            }
            Text(
              text = "@elenavance • San Francisco, CA",
              style = MaterialTheme.typography.labelSmall.copy(
                color = NaturalPrimary,
                fontWeight = FontWeight.SemiBold,
              ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Designing mindful audio sanctuaries. Always up for thoughtful conversations & gentle ambient loops.",
              style = MaterialTheme.typography.bodyMedium.copy(
                color = NaturalOnSurfaceVariant,
              ),
              modifier = Modifier.padding(horizontal = 8.dp),
            )
          }

          // Stats row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(NaturalSecondaryContainer)
              .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ProfileStatItem(count = "3", label = "Besties")
            Box(
              modifier = Modifier
                .height(28.dp)
                .size(width = 1.dp, height = 28.dp)
                .background(NaturalCardBorder),
            )
            ProfileStatItem(count = "14", label = "Rooms Hosted")
            Box(
              modifier = Modifier
                .height(28.dp)
                .size(width = 1.dp, height = 28.dp)
                .background(NaturalCardBorder),
            )
            ProfileStatItem(count = "42h", label = "In Sanctuary")
          }
        }
      }
    }

    // Badges Section
    item {
      Text(
        text = "SANCTUARY REPUTATION & BADGES",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.5.sp,
          fontSize = 11.sp,
          color = NaturalPrimary,
        ),
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        LoungeBadgeChip(title = "Founding Soul", emoji = "⭐", modifier = Modifier.weight(1f))
        LoungeBadgeChip(title = "Stage Speaker", emoji = "🎙️", modifier = Modifier.weight(1f))
        LoungeBadgeChip(title = "Night Owl", emoji = "🦉", modifier = Modifier.weight(1f))
      }
    }

    // Preferences & Settings
    item {
      Text(
        text = "AUDIO & SANCTUARY PREFERENCES",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.5.sp,
          fontSize = 11.sp,
          color = NaturalPrimary,
        ),
      )
    }

    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .shadow(2.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x125C612D))
          .border(
            width = 1.dp,
            color = NaturalCardBorder,
            shape = RoundedCornerShape(28.dp),
          ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
          containerColor = Color.White,
        ),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          PreferenceToggleRow(
            icon = Icons.Filled.Hearing,
            title = "Spatial Audio",
            subtitle = "3D directional audio for room participants",
            checked = spatialAudioEnabled,
            onCheckedChange = { spatialAudioEnabled = it },
            testTag = "pref_spatial_audio",
          )

          PreferenceToggleRow(
            icon = Icons.Filled.Mic,
            title = "Noise Suppression",
            subtitle = "Natural ambient background filtering",
            checked = noiseCancellationEnabled,
            onCheckedChange = { noiseCancellationEnabled = it },
            testTag = "pref_noise_suppression",
          )

          PreferenceToggleRow(
            icon = Icons.Filled.Notifications,
            title = "Bestie Notifications",
            subtitle = "Alert when besties join or host rooms",
            checked = notificationsEnabled,
            onCheckedChange = { notificationsEnabled = it },
            testTag = "pref_notifications",
          )

          PreferenceToggleRow(
            icon = Icons.Filled.DarkMode,
            title = "Dark Theme",
            subtitle = "Comfortable twilight natural palette",
            checked = isDarkTheme,
            onCheckedChange = onToggleTheme,
            testTag = "pref_dark_theme",
          )
        }
      }
    }
  }
}

@Composable
fun ProfileStatItem(
  count: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = count,
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
      ),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        color = NaturalOnSurfaceVariant,
        fontWeight = FontWeight.Medium,
      ),
    )
  }
}

@Composable
fun LoungeBadgeChip(
  title: String,
  emoji: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = Color.White,
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    shadowElevation = 1.dp,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(text = emoji, fontSize = 22.sp)
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = NaturalPrimary,
        ),
        maxLines = 1,
      )
    }
  }
}

@Composable
fun PreferenceToggleRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(NaturalSecondaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = NaturalPrimary,
          modifier = Modifier.size(22.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalOnBackground,
          ),
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall.copy(
            color = NaturalOnSurfaceVariant,
          ),
        )
      }
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = NaturalPrimary,
        uncheckedThumbColor = NaturalCardBorder,
        uncheckedTrackColor = NaturalSecondaryContainer,
      ),
      modifier = Modifier.testTag(testTag),
    )
  }
}
