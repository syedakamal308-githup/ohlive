package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.AnimeAvatarCatalog
import com.example.model.AnimeAvatar
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalSecondaryContainer

/**
 * 🎌 100 Anime Character Profile Picture Gallery
 * Conforms to Anime Profile Picture PRD:
 * - 100 choices organized by anime series
 * - Search by character or anime
 * - Category filters (Popular, Trending, Series)
 * - Preview modal before confirming: Avatar, Name, Series, [USE THIS AVATAR]
 * - Direct replacement on profile confirmation
 */
@Composable
fun AnimeAvatarGalleryDialog(
  currentAvatar: AnimeAvatar?,
  onDismiss: () -> Unit,
  onAvatarSelected: (AnimeAvatar) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("⭐ Popular") }
  var previewAvatar by remember { mutableStateOf<AnimeAvatar?>(null) }

  val filteredAvatars = remember(searchQuery, selectedCategory) {
    AnimeAvatarCatalog.search(searchQuery, selectedCategory)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = modifier
        .fillMaxSize()
        .background(Color(0xFFFBFBFA))
        .testTag("anime_avatar_gallery_dialog"),
      color = Color(0xFFFBFBFA),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp, bottom = 12.dp),
        ) {
          // Top Header Bar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("avatar_gallery_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = NaturalPrimary,
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Choose Anime Avatar 🎌",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.Bold,
                  color = NaturalPrimary,
                ),
              )
              Text(
                text = "100 curated anime character choices",
                style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF5E605B)),
              )
            }

            IconButton(onClick = onDismiss) {
              Icon(Icons.Filled.Close, contentDescription = "Close", tint = NaturalPrimary)
            }
          }

          // Search Field
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search character or anime (e.g. Gojo, Luffy)...") },
            leadingIcon = {
              Icon(Icons.Filled.Search, contentDescription = null, tint = NaturalPrimary)
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = Color.Gray)
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = Color.White,
              unfocusedContainerColor = Color.White,
              focusedBorderColor = NaturalPrimary,
              unfocusedBorderColor = NaturalCardBorder,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp)
              .testTag("avatar_search_input"),
          )

          // Category Chips
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(AnimeAvatarCatalog.seriesList) { series ->
              val isSelected = selectedCategory == series
              FilterChip(
                selected = isSelected,
                onClick = { selectedCategory = series },
                label = { Text(series, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NaturalPrimary,
                  selectedLabelColor = Color.White,
                  containerColor = Color.White,
                  labelColor = NaturalPrimary,
                ),
                border = FilterChipDefaults.filterChipBorder(
                  borderColor = if (isSelected) NaturalPrimary else NaturalCardBorder,
                  enabled = true,
                  selected = isSelected,
                ),
              )
            }
          }

          // Counter indicator
          Text(
            text = "${filteredAvatars.size} characters found",
            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF7A7C75)),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
          )

          // Grid of Avatars
          LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("avatar_gallery_grid"),
          ) {
            items(filteredAvatars, key = { it.id }) { avatar ->
              val isCurrent = currentAvatar?.name == avatar.name
              Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(
                  width = if (isCurrent) 2.dp else 1.dp,
                  color = if (isCurrent) NaturalPrimary else NaturalCardBorder,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { previewAvatar = avatar }
                  .testTag("avatar_card_${avatar.id}"),
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(72.dp)
                      .clip(CircleShape)
                      .background(NaturalSecondaryContainer)
                      .border(
                        1.5.dp,
                        if (isCurrent) NaturalPrimary else Color(avatar.accentColorHex),
                        CircleShape,
                      ),
                    contentAlignment = Alignment.Center,
                  ) {
                    AsyncImage(
                      model = ImageRequest.Builder(LocalContext.current)
                        .data(avatar.avatarUrl)
                        .crossfade(true)
                        .build(),
                      contentDescription = avatar.name,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  }

                  Text(
                    text = avatar.name,
                    style = MaterialTheme.typography.bodySmall.copy(
                      fontWeight = FontWeight.Bold,
                      fontSize = 11.sp,
                      color = NaturalPrimary,
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )

                  Text(
                    text = avatar.series,
                    style = MaterialTheme.typography.labelSmall.copy(
                      color = Color(0xFF7A7C75),
                      fontSize = 9.sp,
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        // Preview Overlay (PRD Section 7)
        AnimatedVisibility(
          visible = previewAvatar != null,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          previewAvatar?.let { avatar ->
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { previewAvatar = null }
                .padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                  .fillMaxWidth(0.92f)
                  .clickable(enabled = false) {}
                  .testTag("avatar_preview_modal"),
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  Text(
                    text = "Avatar Preview",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = NaturalPrimary,
                    ),
                  )

                  Box(
                    modifier = Modifier
                      .size(130.dp)
                      .clip(CircleShape)
                      .background(NaturalSecondaryContainer)
                      .border(3.dp, Color(avatar.accentColorHex), CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    AsyncImage(
                      model = ImageRequest.Builder(LocalContext.current)
                        .data(avatar.avatarUrl)
                        .crossfade(true)
                        .build(),
                      contentDescription = avatar.name,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  }

                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = avatar.name,
                      style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = NaturalPrimary,
                      ),
                      textAlign = TextAlign.Center,
                    )
                    Text(
                      text = "${avatar.series} • ${avatar.category}",
                      style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF5E605B),
                      ),
                      textAlign = TextAlign.Center,
                    )
                  }

                  Spacer(modifier = Modifier.height(4.dp))

                  Button(
                    onClick = {
                      onAvatarSelected(avatar)
                      previewAvatar = null
                      onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(48.dp)
                      .testTag("use_this_avatar_button"),
                  ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("USE THIS AVATAR", fontWeight = FontWeight.Bold)
                  }

                  OutlinedButton(
                    onClick = { previewAvatar = null },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text("Back to Gallery", color = NaturalPrimary)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
