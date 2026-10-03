package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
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
import com.example.model.Room
import com.example.model.User
import com.example.ui.theme.DarkOliveSecondary
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalTertiary
import com.example.ui.theme.NaturalTertiaryContainer
import com.example.ui.theme.OliveBackground
import com.example.ui.theme.OliveBottomNavBg
import com.example.ui.theme.OliveError
import com.example.ui.theme.OliveOnPrimary
import com.example.ui.theme.OliveOnSurface
import com.example.ui.theme.OliveOnSurfaceVariant
import com.example.ui.theme.OliveOutline
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.OlivePrimaryContainer
import com.example.ui.theme.OliveSecondaryContainer
import com.example.ui.theme.OliveSecondaryFixed
import com.example.ui.theme.OliveSurfaceContainer
import com.example.ui.theme.OliveSurfaceContainerLow
import com.example.ui.theme.OliveSurfaceContainerLowest
import com.example.ui.theme.OliveTertiary
import com.example.ui.theme.OliveTertiaryFixed

@Composable
fun LiveRoomScreen(
  room: Room,
  listenerUsers: List<User>,
  onLeaveRoom: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isMicMuted by remember { mutableStateOf(true) }
  var isHandRaised by remember { mutableStateOf(false) }
  var recentReaction by remember { mutableStateOf<String?>(null) }

  val infiniteTransition = rememberInfiniteTransition(label = "audio_pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1.0f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(800),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_scale",
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(OliveBackground)
      .statusBarsPadding()
      .navigationBarsPadding()
      .testTag("live_room_screen"),
  ) {
    // Top Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(
          onClick = onLeaveRoom,
          modifier = Modifier.testTag("leave_room_icon_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Leave",
            tint = OlivePrimary,
          )
        }
        Text(
          text = "LIVE LOUNGE",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            color = OlivePrimary,
            letterSpacing = 1.2.sp,
          ),
        )
      }

      Button(
        onClick = onLeaveRoom,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = OliveError.copy(alpha = 0.12f),
          contentColor = OliveError,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        modifier = Modifier.height(34.dp).testTag("leave_quietly_button"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Leave quietly",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          )
        }
      }
    }

    // Room Info Header Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 8.dp)
        .shadow(3.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x145C612D))
        .border(
          width = 1.dp,
          color = NaturalCardBorder,
          shape = RoundedCornerShape(28.dp),
        ),
      shape = RoundedCornerShape(28.dp),
      colors = CardDefaults.cardColors(
        containerColor = DarkOliveSecondary,
      ),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = room.title,
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
              color = NaturalOnBackground,
            ),
          )

          Surface(
            shape = RoundedCornerShape(percent = 50),
            color = NaturalSecondaryContainer,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Group,
                contentDescription = null,
                tint = NaturalPrimary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "${room.memberCount} in sanctuary",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = NaturalPrimary,
                ),
              )
            }
          }
        }

        Text(
          text = room.description,
          style = MaterialTheme.typography.bodyMedium.copy(
            color = NaturalOnSurfaceVariant,
          ),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          room.tags.forEach { tag ->
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = NaturalSecondaryContainer,
            ) {
              Text(
                text = "#$tag",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = NaturalPrimary,
                  fontWeight = FontWeight.Bold,
                ),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    }

    // Stage area with speakers
    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      contentPadding = PaddingValues(vertical = 16.dp),
    ) {
      item {
        Text(
          text = "ON STAGE (SPEAKERS)",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            color = OliveOutline,
            letterSpacing = 1.2.sp,
          ),
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          room.speakers.forEach { speaker ->
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(80.dp),
                contentAlignment = Alignment.Center,
              ) {
                // Pulsing audio ring
                Box(
                  modifier = Modifier
                    .size(76.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(OlivePrimary.copy(alpha = 0.2f)),
                )

                Box(
                  modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .border(3.dp, OlivePrimary, CircleShape)
                    .background(OlivePrimaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                      .data(speaker.avatarUrl)
                      .crossfade(true)
                      .build(),
                    contentDescription = speaker.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                }

                // Speaking Mic badge
                Box(
                  modifier = Modifier
                    .size(22.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(OlivePrimary),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = "Speaking",
                    tint = OliveOnPrimary,
                    modifier = Modifier.size(14.dp),
                  )
                }
              }

              Text(
                text = "${speaker.name} ${speaker.countryFlag}",
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = FontWeight.Bold,
                  color = OliveOnSurface,
                ),
              )
              Text(
                text = "Host / Speaker",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = OlivePrimary,
                  fontWeight = FontWeight.SemiBold,
                ),
              )
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "IN AUDIENCE (LISTENERS)",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            color = OliveOutline,
            letterSpacing = 1.2.sp,
          ),
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          listenerUsers.forEach { listener ->
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(54.dp)
                  .clip(CircleShape)
                  .background(OliveSecondaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                AsyncImage(
                  model = ImageRequest.Builder(LocalContext.current)
                    .data(listener.avatarUrl)
                    .crossfade(true)
                    .build(),
                  contentDescription = listener.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
              }
              Text(
                text = listener.name,
                style = MaterialTheme.typography.labelSmall.copy(
                  color = OliveOnSurfaceVariant,
                ),
              )
            }
          }
        }
      }

      // Reaction toast preview
      if (recentReaction != null) {
        item {
          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = OliveSurfaceContainerLowest,
              shadowElevation = 6.dp,
            ) {
              Text(
                text = recentReaction ?: "",
                fontSize = 32.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
              )
            }
          }
        }
      }
    }

    // Floating reaction bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceAround,
    ) {
      listOf("👏", "🔥", "❤️", "☕", "🎉").forEach { emoji ->
        Box(
          modifier = Modifier
            .size(44.dp)
            .shadow(2.dp, CircleShape, ambientColor = Color(0x105C612D))
            .border(1.dp, NaturalCardBorder, CircleShape)
            .clip(CircleShape)
            .background(DarkOliveSecondary)
            .clickable {
              recentReaction = emoji
            },
          contentAlignment = Alignment.Center,
        ) {
          Text(text = emoji, fontSize = 20.sp)
        }
      }
    }

    // Bottom Stage Controls
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color = NaturalCardBorder,
          shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ),
      color = DarkOliveSecondary,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
      shadowElevation = 8.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Mic button
        IconButton(
          onClick = { isMicMuted = !isMicMuted },
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(
              if (!isMicMuted) NaturalPrimary else NaturalSecondaryContainer
            )
            .testTag("toggle_mic_button"),
        ) {
          Icon(
            imageVector = if (isMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
            contentDescription = "Toggle Mic",
            tint = if (!isMicMuted) Color.White else NaturalPrimary,
            modifier = Modifier.size(24.dp),
          )
        }

        // Raise Hand button
        IconButton(
          onClick = { isHandRaised = !isHandRaised },
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(
              if (isHandRaised) NaturalTertiaryContainer else NaturalSecondaryContainer
            )
            .testTag("raise_hand_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.PanTool,
            contentDescription = "Raise Hand",
            tint = if (isHandRaised) NaturalTertiary else NaturalPrimary,
            modifier = Modifier.size(24.dp),
          )
        }

        // Share button
        IconButton(
          onClick = {},
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(NaturalSecondaryContainer),
        ) {
          Icon(
            imageVector = Icons.Filled.Share,
            contentDescription = "Share Lounge",
            tint = NaturalPrimary,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}
