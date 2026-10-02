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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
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
import com.example.ui.theme.DarkOliveSurfaceVariant
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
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
import com.example.ui.theme.OliveSurfaceContainerLowest
import com.example.ui.theme.OliveTertiaryFixedDim

@Composable
fun ExploreScreen(
  rooms: List<Room>,
  creators: List<User>,
  onRoomClick: (Room) -> Unit,
  onUserClick: (User) -> Unit,
  onWaveToUser: (User) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("All") }

  val categories = listOf("All", "Trending", "Gaming", "Casual", "Tech", "Music", "English")

  val filteredRooms = rooms.filter { room ->
    val matchesSearch = room.title.contains(searchQuery, ignoreCase = true) ||
      room.description.contains(searchQuery, ignoreCase = true) ||
      room.tags.any { it.contains(searchQuery, ignoreCase = true) }
    val matchesCategory = selectedCategory == "All" ||
      room.tags.any { it.equals(selectedCategory, ignoreCase = true) }
    matchesSearch && matchesCategory
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("explore_screen_lazy_column"),
    contentPadding = PaddingValues(
      start = 20.dp,
      end = 20.dp,
      top = 16.dp,
      bottom = 96.dp,
    ),
    verticalArrangement = Arrangement.spacedBy(24.dp),
  ) {
    // Title
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "DISCOVERY & SOUNDS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            fontSize = 11.sp,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = "Explore Lounges",
          style = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.SemiBold,
            color = NaturalOnBackground,
          ),
          modifier = Modifier.testTag("explore_title"),
        )
        Text(
          text = "Drop in to live audio rooms and connect with mindful friends globally.",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = NaturalOnSurfaceVariant,
          ),
        )
      }
    }

    // Search bar
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search topics, languages, lounges...") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = NaturalPrimary,
          )
        },
        shape = RoundedCornerShape(22.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = DarkOliveSurfaceVariant,
          unfocusedContainerColor = DarkOliveSurfaceVariant,
          focusedBorderColor = NaturalPrimary,
          unfocusedBorderColor = NaturalCardBorder,
        ),
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("explore_search_input"),
      )
    }

    // Filter chips
    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        items(categories) { category ->
          val isSelected = category == selectedCategory
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = category },
            label = {
              Text(
                category,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              )
            },
            shape = RoundedCornerShape(percent = 50),
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NaturalPrimary,
              selectedLabelColor = Color.White,
              containerColor = DarkOliveSecondary,
              labelColor = NaturalOnSurfaceVariant,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = isSelected,
              borderColor = if (isSelected) NaturalPrimary else NaturalCardBorder,
            ),
            modifier = Modifier.testTag("filter_chip_$category"),
          )
        }
      }
    }

    // Live Audio Lounges
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.GraphicEq,
            contentDescription = null,
            tint = NaturalPrimary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = "LIVE AUDIO ROOMS",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.5.sp,
              fontSize = 11.sp,
              color = NaturalPrimary,
            ),
          )
        }
        Text(
          text = "${filteredRooms.size} Active",
          style = MaterialTheme.typography.labelSmall.copy(
            color = NaturalPrimary,
            fontWeight = FontWeight.Bold,
          ),
        )
      }
    }

    items(filteredRooms) { room ->
      ExploreRoomCard(
        room = room,
        onClick = { onRoomClick(room) },
      )
    }

    // Discover People Section
    item {
      Text(
        text = "GLOBAL MINDS ONLINE",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.5.sp,
          fontSize = 11.sp,
          color = NaturalPrimary,
        ),
      )
    }

    item {
      Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        creators.forEach { user ->
          CreatorRow(
            user = user,
            onUserClick = { onUserClick(user) },
            onWaveClick = { onWaveToUser(user) },
          )
        }
      }
    }
  }
}

@Composable
fun ExploreRoomCard(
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
      .testTag("explore_room_card_${room.id}"),
    shape = RoundedCornerShape(28.dp),
    colors = CardDefaults.cardColors(
      containerColor = DarkOliveSecondary,
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = room.title,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = NaturalOnBackground,
            ),
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = room.description,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = NaturalOnSurfaceVariant,
            ),
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Tune In button
        Button(
          onClick = onClick,
          shape = RoundedCornerShape(22.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = NaturalPrimary,
            contentColor = Color.White,
          ),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          modifier = Modifier.height(40.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Mic,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Tune In",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }

      // Speaker avatars + Listener count
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy((-8).dp),
        ) {
          room.speakers.forEach { speaker ->
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape)
                .background(NaturalSecondaryContainer),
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
          }
          if (room.speakers.isNotEmpty()) {
            Spacer(modifier = Modifier.width(14.dp))
            Text(
              text = "${room.speakers.first().name} speaking",
              style = MaterialTheme.typography.labelSmall.copy(
                color = NaturalOnSurfaceVariant,
              ),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(percent = 50),
          color = NaturalSecondaryContainer,
          modifier = Modifier.height(28.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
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
              text = "${room.memberCount}",
              style = MaterialTheme.typography.labelSmall.copy(
                color = NaturalPrimary,
                fontWeight = FontWeight.Bold,
              ),
            )
          }
        }
      }
    }
  }
}

@Composable
fun CreatorRow(
  user: User,
  onUserClick: () -> Unit,
  onWaveClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onUserClick() }
      .shadow(2.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x125C612D))
      .border(
        width = 1.dp,
        color = NaturalCardBorder,
        shape = RoundedCornerShape(24.dp),
      ),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(
      containerColor = DarkOliveSecondary,
    ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(OliveSecondaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
              .data(user.avatarUrl)
              .crossfade(true)
              .build(),
            contentDescription = user.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "${user.name} ${user.countryFlag}",
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.Bold,
              color = OliveOnSurface,
            ),
          )
          Text(
            text = user.bio,
            style = MaterialTheme.typography.bodySmall.copy(
              color = OliveOnSurfaceVariant,
            ),
            maxLines = 1,
          )
        }
      }

      Button(
        onClick = onWaveClick,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = OliveSecondaryFixed.copy(alpha = 0.5f),
          contentColor = OlivePrimary,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        modifier = Modifier.height(34.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.WavingHand,
            contentDescription = null,
            tint = OlivePrimary,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "Wave",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          )
        }
      }
    }
  }
}
