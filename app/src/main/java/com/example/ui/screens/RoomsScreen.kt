package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Room
import com.example.ui.theme.OliveOnPrimary
import com.example.ui.theme.OliveOnSurface
import com.example.ui.theme.OliveOnSurfaceVariant
import com.example.ui.theme.OliveOutline
import com.example.ui.theme.OliveOutlineVariant
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.OliveSecondaryFixed
import com.example.ui.theme.OliveSurfaceContainer
import com.example.ui.theme.OliveSurfaceContainerLow
import com.example.ui.theme.OliveSurfaceContainerLowest

@Composable
fun RoomsScreen(
  rooms: List<Room>,
  onRoomClick: (Room) -> Unit,
  onCreateRoomClick: () -> Unit,
  onJoinRoomClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .testTag("rooms_screen"),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(
        start = 20.dp,
        end = 20.dp,
        top = 16.dp,
        bottom = 100.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Lounge Rooms",
            style = MaterialTheme.typography.headlineLarge.copy(
              fontWeight = FontWeight.Bold,
              color = OlivePrimary,
            ),
            modifier = Modifier.testTag("rooms_title"),
          )
          Text(
            text = "Drop into ongoing discussions or start your own public lounge.",
            style = MaterialTheme.typography.bodyMedium.copy(
              color = OliveOnSurfaceVariant,
            ),
          )
        }
      }

      // Quick Actions row
      item {
        QuickActionsSection(
          onCreateRoomClick = onCreateRoomClick,
          onJoinRoomClick = onJoinRoomClick,
        )
      }

      item {
        Text(
          text = "ALL ACTIVE ROOMS",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = OliveOutline,
          ),
        )
      }

      items(rooms) { room ->
        RoomCard(
          room = room,
          onClick = { onRoomClick(room) },
        )
      }
    }

    // FAB to create room
    FloatingActionButton(
      onClick = onCreateRoomClick,
      containerColor = OlivePrimary,
      contentColor = OliveOnPrimary,
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 24.dp, bottom = 88.dp)
        .testTag("rooms_fab_create_room"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Create Lounge")
        Text("Host Room", fontWeight = FontWeight.Bold)
      }
    }
  }
}
