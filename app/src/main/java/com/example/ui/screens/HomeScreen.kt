package com.example.ui.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnPrimaryContainer
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalPrimaryDeep
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalTertiary
import com.example.ui.theme.NaturalTertiaryContainer

@Composable
fun HomeScreen(
  onlineUsers: List<User>,
  besties: List<User>,
  popularRooms: List<Room>,
  onDiscoverPeopleClick: () -> Unit,
  onUserClick: (User) -> Unit,
  onRoomClick: (Room) -> Unit,
  onViewAllRoomsClick: () -> Unit,
  onCreateRoomClick: () -> Unit,
  onJoinRoomClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("home_screen_lazy_column"),
    contentPadding = PaddingValues(
      start = 20.dp,
      end = 20.dp,
      top = 16.dp,
      bottom = 96.dp, // Space for bottom nav
    ),
    verticalArrangement = Arrangement.spacedBy(26.dp),
  ) {
    // 1. Header / Greeting
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("home_greeting_section"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "Good morning, Elena 👋",
          style = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.SemiBold,
            color = NaturalOnBackground,
          ),
          modifier = Modifier.testTag("home_greeting_title"),
        )
        Text(
          text = "Welcome to your mindful sanctuary.",
          style = MaterialTheme.typography.bodyLarge.copy(
            color = NaturalOnSurfaceVariant,
          ),
          modifier = Modifier.testTag("home_greeting_subtitle"),
        )
      }
    }

    // 2. Meet the World (Natural Tones Hero Card)
    item {
      MeetTheWorldCard(
        onDiscoverClick = onDiscoverPeopleClick,
      )
    }

    // 3. Online Now (Horizontal Avatars)
    item {
      OnlineNowSection(
        users = onlineUsers,
        onUserClick = onUserClick,
        onMoreClick = onDiscoverPeopleClick,
      )
    }

    // 4. Your Besties (Carousel)
    item {
      BestiesSection(
        besties = besties,
        onBestieClick = onUserClick,
      )
    }

    // 5. Popular Rooms (Bento Grid)
    item {
      PopularRoomsSection(
        rooms = popularRooms,
        onRoomClick = onRoomClick,
        onViewAllClick = onViewAllRoomsClick,
      )
    }

    // 6. Quick Actions (Create / Join Room)
    item {
      QuickActionsSection(
        onCreateRoomClick = onCreateRoomClick,
        onJoinRoomClick = onJoinRoomClick,
      )
    }
  }
}

@Composable
fun MeetTheWorldCard(
  onDiscoverClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .shadow(
        elevation = 6.dp,
        shape = RoundedCornerShape(32.dp),
        ambientColor = NaturalPrimary.copy(alpha = 0.15f),
        spotColor = NaturalPrimary.copy(alpha = 0.20f),
      )
      .testTag("meet_the_world_card"),
    shape = RoundedCornerShape(32.dp),
    colors = CardDefaults.cardColors(
      containerColor = NaturalPrimaryContainer,
    ),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(32.dp))
        .padding(26.dp),
    ) {
      // Decorative organic circle in top-right corner from Natural Tones HTML design
      Box(
        modifier = Modifier
          .size(128.dp)
          .align(Alignment.TopEnd)
          .offset(x = 40.dp, y = (-40).dp)
          .clip(CircleShape)
          .background(NaturalPrimary.copy(alpha = 0.06f)),
      )

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "CURRENT DISCOVERY",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              letterSpacing = 1.5.sp,
              color = NaturalOnPrimaryContainer.copy(alpha = 0.75f),
            ),
          )
          Text(
            text = "Meet the World &\nConnect",
            style = MaterialTheme.typography.headlineMedium.copy(
              fontWeight = FontWeight.Light,
              fontSize = 28.sp,
              lineHeight = 34.sp,
              color = NaturalPrimaryDeep,
            ),
          )
          Text(
            text = "Connect with mindful souls globally. Your next thoughtful conversation is just a tap away.",
            style = MaterialTheme.typography.bodyMedium.copy(
              color = NaturalOnPrimaryContainer.copy(alpha = 0.85f),
              lineHeight = 22.sp,
            ),
          )
        }

        Button(
          onClick = onDiscoverClick,
          shape = RoundedCornerShape(22.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = NaturalPrimary,
            contentColor = NaturalOnPrimary,
          ),
          contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("discover_people_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = "Discover People",
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
              ),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun OnlineNowSection(
  users: List<User>,
  onUserClick: (User) -> Unit,
  onMoreClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = "ONLINE NOW",
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        fontSize = 11.sp,
        color = NaturalPrimary,
      ),
      modifier = Modifier.testTag("online_now_header"),
    )

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      contentPadding = PaddingValues(vertical = 4.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      items(users) { user ->
        Box(
          modifier = Modifier
            .size(68.dp)
            .clickable { onUserClick(user) }
            .testTag("online_user_${user.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .border(2.dp, Color.White, CircleShape)
              .background(NaturalSecondaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = ImageRequest.Builder(LocalContext.current)
                .data(user.avatarUrl)
                .crossfade(true)
                .build(),
              contentDescription = "${user.name} avatar",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }

          // Active online green badge
          Box(
            modifier = Modifier
              .size(16.dp)
              .align(Alignment.BottomEnd)
              .border(2.dp, Color.White, CircleShape)
              .clip(CircleShape)
              .background(NaturalPrimary),
          )
        }
      }

      // More button (+ ... horizontally)
      item {
        Box(
          modifier = Modifier
            .size(68.dp)
            .clickable { onMoreClick() }
            .testTag("online_more_button"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .border(2.dp, Color.White, CircleShape)
              .background(NaturalSecondaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.MoreHoriz,
              contentDescription = "More Online Users",
              tint = NaturalPrimary,
              modifier = Modifier.size(28.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun BestiesSection(
  besties: List<User>,
  onBestieClick: (User) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "YOUR BESTIES",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            fontSize = 11.sp,
            color = NaturalPrimary,
          ),
          modifier = Modifier.testTag("your_besties_header"),
        )
        Icon(
          imageVector = Icons.Filled.Star,
          contentDescription = "Star",
          tint = NaturalTertiary,
          modifier = Modifier.size(16.dp),
        )
      }
    }

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      contentPadding = PaddingValues(vertical = 4.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      items(besties) { bestie ->
        Card(
          modifier = Modifier
            .width(140.dp)
            .clickable { onBestieClick(bestie) }
            .shadow(
              elevation = 3.dp,
              shape = RoundedCornerShape(24.dp),
              ambientColor = Color(0x145C612D),
            )
            .border(
              width = 1.dp,
              color = NaturalCardBorder,
              shape = RoundedCornerShape(24.dp),
            )
            .testTag("bestie_card_${bestie.id}"),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(
            containerColor = Color.White,
          ),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(NaturalPrimaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                  .data(bestie.avatarUrl)
                  .crossfade(true)
                  .build(),
                contentDescription = bestie.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }

            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "${bestie.name} ${bestie.countryFlag}",
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = FontWeight.Bold,
                  color = NaturalOnBackground,
                ),
              )
              Text(
                text = bestie.status,
                style = MaterialTheme.typography.labelSmall.copy(
                  color = if (bestie.isOnline) NaturalPrimary else NaturalOnSurfaceVariant,
                  fontWeight = if (bestie.isOnline) FontWeight.SemiBold else FontWeight.Normal,
                ),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun PopularRoomsSection(
  rooms: List<Room>,
  onRoomClick: (Room) -> Unit,
  onViewAllClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "POPULAR ROOMS",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.5.sp,
          fontSize = 11.sp,
          color = NaturalPrimary,
        ),
        modifier = Modifier.testTag("popular_rooms_header"),
      )
      TextButton(
        onClick = onViewAllClick,
        modifier = Modifier.testTag("view_all_rooms_button"),
      ) {
        Text(
          text = "View All",
          style = MaterialTheme.typography.labelMedium.copy(
            color = NaturalPrimary,
            fontWeight = FontWeight.Bold,
          ),
        )
      }
    }

    // Room Cards in Column
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      rooms.take(2).forEach { room ->
        RoomCard(
          room = room,
          onClick = { onRoomClick(room) },
        )
      }
    }
  }
}

@Composable
fun RoomCard(
  room: Room,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .shadow(
        elevation = 3.dp,
        shape = RoundedCornerShape(28.dp),
        ambientColor = Color(0x145C612D),
      )
      .border(
        width = 1.dp,
        color = NaturalCardBorder,
        shape = RoundedCornerShape(28.dp),
      )
      .testTag("room_card_${room.id}"),
    shape = RoundedCornerShape(28.dp),
    colors = CardDefaults.cardColors(
      containerColor = Color.White,
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top header with Room Icon + Member badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val isGaming = room.iconType == "sports_esports"
        val isMusic = room.iconType == "music_note"
        val isCode = room.iconType == "code"

        // Using Natural Tones accent containers (Sage #F3F4E9 or Terracotta #F9F0E8)
        val iconBg = when {
          isGaming -> NaturalTertiaryContainer
          isMusic -> NaturalTertiaryContainer
          isCode -> NaturalSecondaryContainer
          else -> NaturalSecondaryContainer
        }

        val iconTint = when {
          isGaming -> NaturalTertiary
          isMusic -> NaturalTertiary
          isCode -> NaturalPrimary
          else -> NaturalPrimary
        }

        val iconVector: ImageVector = when {
          isGaming -> Icons.Filled.SportsEsports
          isMusic -> Icons.Filled.MusicNote
          isCode -> Icons.Filled.Code
          else -> Icons.Filled.Public
        }

        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(iconBg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = iconVector,
            contentDescription = room.title,
            tint = iconTint,
            modifier = Modifier.size(24.dp),
          )
        }

        // Live member count pill
        Surface(
          shape = RoundedCornerShape(percent = 50),
          color = NaturalSecondaryContainer,
          modifier = Modifier.height(28.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp),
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
              text = String.format("%,d", room.memberCount),
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              ),
            )
          }
        }
      }

      // Title & Description
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = room.title,
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalOnBackground,
          ),
        )
        Text(
          text = room.description,
          style = MaterialTheme.typography.bodyMedium.copy(
            color = NaturalOnSurfaceVariant,
            lineHeight = 20.sp,
          ),
        )
      }

      // Tags
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        room.tags.forEach { tag ->
          Surface(
            shape = RoundedCornerShape(percent = 50),
            color = NaturalSecondaryContainer,
            modifier = Modifier.height(26.dp),
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 12.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = NaturalPrimary,
                ),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun QuickActionsSection(
  onCreateRoomClick: () -> Unit,
  onJoinRoomClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Create Room Button
    OutlinedButton(
      onClick = onCreateRoomClick,
      shape = RoundedCornerShape(22.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      colors = ButtonDefaults.outlinedButtonColors(
        containerColor = Color.White,
        contentColor = NaturalPrimary,
      ),
      modifier = Modifier
        .weight(1f)
        .height(78.dp)
        .shadow(2.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x105C612D))
        .testTag("quick_action_create_room"),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.AddCircle,
          contentDescription = null,
          modifier = Modifier.size(26.dp),
          tint = NaturalPrimary,
        )
        Text(
          text = "Create Room",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
      }
    }

    // Join Room Button
    OutlinedButton(
      onClick = onJoinRoomClick,
      shape = RoundedCornerShape(22.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      colors = ButtonDefaults.outlinedButtonColors(
        containerColor = Color.White,
        contentColor = NaturalPrimary,
      ),
      modifier = Modifier
        .weight(1f)
        .height(78.dp)
        .shadow(2.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x105C612D))
        .testTag("quick_action_join_room"),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Login,
          contentDescription = null,
          modifier = Modifier.size(26.dp),
          tint = NaturalPrimary,
        )
        Text(
          text = "Join Room",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
      }
    }
  }
}
