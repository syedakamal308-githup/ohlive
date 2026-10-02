package com.example.ui.components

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.User
import com.example.ui.theme.DarkOliveSecondary
import com.example.ui.theme.DarkOliveSurfaceVariantStatic
import com.example.ui.theme.isOliveDark
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import kotlinx.coroutines.delay

/**
 * User Search Dialog (PRD Part 2 - User Discovery)
 * Allows users to search the backend registered user database by @username or display name.
 * Phone numbers are strictly never exposed publicly.
 */
@Composable
fun UserSearchDialog(
  searchResults: List<User>,
  isSearching: Boolean,
  onSearchQueryChange: (String) -> Unit,
  onDismiss: () -> Unit,
  onSelectUser: (User) -> Unit,
  onStartChatWithUser: (User) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }

  LaunchedEffect(searchQuery) {
    delay(300)
    onSearchQueryChange(searchQuery)
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = DarkOliveSecondary,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Find Users 🔍",
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
              color = NaturalPrimary,
            ),
          )
          Text(
            text = "Search registered users on Olive",
            style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("user_search_close_btn"),
        ) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = NaturalPrimary)
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .height(420.dp),
      ) {
        // Search Input Field
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search by @username or name...") },
          leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = null, tint = NaturalPrimary)
          },
          trailingIcon = {
            if (isSearching) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = NaturalPrimary,
              )
            } else if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Filled.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NaturalPrimary,
            unfocusedBorderColor = NaturalCardBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("user_search_text_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Results Section
        when {
          isSearching -> {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                CircularProgressIndicator(color = NaturalPrimary, modifier = Modifier.size(32.dp))
                Text("Searching registered accounts...", color = NaturalOnSurfaceVariant, fontSize = 12.sp)
              }
            }
          }
          searchQuery.isBlank() -> {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(24.dp),
              ) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = NaturalPrimary.copy(alpha = 0.4f), modifier = Modifier.size(48.dp))
                Text(
                  text = "Type a @username or display name to find friends and colleagues on Olive.",
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
                )
              }
            }
          }
          searchResults.isEmpty() -> {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "No users found matching \"$searchQuery\"",
                color = NaturalOnSurfaceVariant,
                fontSize = 13.sp,
              )
            }
          }
          else -> {
            LazyColumn(
              verticalArrangement = Arrangement.spacedBy(8.dp),
              contentPadding = PaddingValues(vertical = 4.dp),
              modifier = Modifier.fillMaxSize().testTag("user_search_results_list"),
            ) {
              items(searchResults) { user ->
                UserSearchResultCard(
                  user = user,
                  onSelect = { onSelectUser(user) },
                  onChat = { onStartChatWithUser(user) },
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Close", color = NaturalPrimary, fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun UserSearchResultCard(
  user: User,
  onSelect: () -> Unit,
  onChat: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isOliveDark()) DarkOliveSurfaceVariantStatic else Color(0xFFF7FAF2).copy(alpha = 0.90f),
    ),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onSelect() }
      .testTag("user_result_${user.id}"),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Avatar with online status
      Box(modifier = Modifier.size(44.dp)) {
        AsyncImage(
          model = ImageRequest.Builder(LocalContext.current)
            .data(user.avatarUrl)
            .crossfade(true)
            .build(),
          contentDescription = user.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(NaturalSecondaryContainer),
        )
        // Online badge
        Box(
          modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(if (user.onlineStatus.equals("ONLINE", ignoreCase = true) || user.isOnline) Color(0xFF2E7D32) else Color(0xFF9E9E9E))
            .border(1.5.dp, Color.White, CircleShape)
            .align(Alignment.BottomEnd),
        )
      }

      // User details
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = user.name,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = NaturalPrimary,
          )
          Text(
            text = user.countryFlag,
            fontSize = 14.sp,
          )
        }
        Text(
          text = user.username,
          color = NaturalOnSurfaceVariant,
          fontSize = 12.sp,
        )
        if (user.bio.isNotBlank()) {
          Text(
            text = user.bio,
            maxLines = 1,
            color = NaturalOnSurfaceVariant.copy(alpha = 0.8f),
            fontSize = 11.sp,
          )
        }
      }

      // Action button
      IconButton(
        onClick = onChat,
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(NaturalPrimaryContainer),
      ) {
        Icon(
          Icons.Filled.Chat,
          contentDescription = "Message",
          tint = NaturalPrimary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}
