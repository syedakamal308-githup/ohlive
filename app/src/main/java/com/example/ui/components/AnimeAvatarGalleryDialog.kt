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
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.AnimeAvatarCatalog
import com.example.model.AnimeAvatar
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalSecondaryContainer

/**
 * 🎌 OLIVE 100 Famous Anime Character Profile Pictures Gallery
 * Conforms strictly to PRD:
 * - Exactly 100 characters from 14 famous anime series
 * - Clean 4-column scrollable grid layout on phone
 * - Square avatar cards with character image, name, and series
 * - Search by character name or anime series
 * - Series filter chips: All, Naruto, One Piece, Dragon Ball, Demon Slayer, etc.
 * - Circular avatar preview modal before confirmation
 * - Confirmation: "Set as Profile Picture"
 */
@Composable
fun AnimeAvatarGalleryDialog(
  currentAvatar: AnimeAvatar?,
  onDismiss: () -> Unit,
  onAvatarSelected: (AnimeAvatar) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedSeries by remember { mutableStateOf("All") }
  var previewAvatar by remember { mutableStateOf<AnimeAvatar?>(null) }

  val filteredAvatars = remember(searchQuery, selectedSeries) {
    AnimeAvatarCatalog.search(searchQuery, selectedSeries)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = modifier
        .fillMaxSize()
        .background(com.example.ui.theme.DarkOliveBackground)
        .testTag("anime_avatar_gallery_dialog"),
      color = com.example.ui.theme.DarkOliveBackground,
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp, bottom = 8.dp),
        ) {
          // Top Header Bar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 4.dp),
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
                text = "Anime Characters 🎌",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.Bold,
                  color = NaturalPrimary,
                  fontSize = 20.sp,
                ),
              )
              Text(
                text = "100 Famous Anime Character PFPs",
                style = MaterialTheme.typography.labelMedium.copy(
                  color = Color(0xFF5E605B),
                  fontSize = 12.sp,
                ),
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
            placeholder = { Text("Search Anime Characters (e.g. Gojo, Luffy)...", fontSize = 13.sp) },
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
              focusedContainerColor = com.example.ui.theme.DarkOliveSecondary,
              unfocusedContainerColor = com.example.ui.theme.DarkOliveSecondary,
              focusedBorderColor = NaturalPrimary,
              unfocusedBorderColor = NaturalCardBorder,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 6.dp)
              .testTag("avatar_search_input"),
          )

          // Series Filter Chips
          LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(AnimeAvatarCatalog.seriesFilters) { series ->
              val isSelected = selectedSeries == series
              FilterChip(
                selected = isSelected,
                onClick = { selectedSeries = series },
                label = {
                  Text(
                    series,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NaturalPrimary,
                  selectedLabelColor = Color.White,
                  containerColor = com.example.ui.theme.DarkOliveSecondary,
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

          // Counter / Subtitle Indicator
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${filteredAvatars.size} of 100 characters",
              style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF7A7C75),
                fontWeight = FontWeight.Medium,
              ),
            )
            if (selectedSeries != "All") {
              Text(
                text = "Filter: $selectedSeries",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = NaturalPrimary,
                  fontWeight = FontWeight.Bold,
                ),
              )
            }
          }

          // 4-Column Grid of Anime Characters (PRD Recommended Layout)
          LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("avatar_gallery_grid"),
          ) {
            items(filteredAvatars, key = { it.id }) { avatar ->
              val isCurrent = currentAvatar?.id == avatar.id || currentAvatar?.name == avatar.name
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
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
                    .padding(6.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  // Square Avatar Portrait with Circular Character Crop
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .aspectRatio(1f)
                      .clip(RoundedCornerShape(10.dp))
                      .background(NaturalSecondaryContainer)
                      .border(
                        1.5.dp,
                        if (isCurrent) NaturalPrimary else Color(avatar.accentColorHex).copy(alpha = 0.6f),
                        RoundedCornerShape(10.dp),
                      ),
                    contentAlignment = Alignment.Center,
                  ) {
                    SubcomposeAsyncImage(
                      model = ImageRequest.Builder(LocalContext.current)
                        .data(avatar.avatarUrl)
                        .crossfade(true)
                        .build(),
                      contentDescription = avatar.name,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                      loading = {
                        Box(
                          modifier = Modifier
                            .fillMaxSize()
                            .background(Color(avatar.accentColorHex).copy(alpha = 0.15f)),
                          contentAlignment = Alignment.Center,
                        ) {
                          Text(avatar.emoji, fontSize = 22.sp)
                        }
                      },
                      error = {
                        Box(
                          modifier = Modifier
                            .fillMaxSize()
                            .background(Color(avatar.accentColorHex).copy(alpha = 0.20f)),
                          contentAlignment = Alignment.Center,
                        ) {
                          Text(avatar.emoji, fontSize = 22.sp)
                        }
                      },
                    )

                    // Small indicator badge if this is currently active PFP
                    if (isCurrent) {
                      Box(
                        modifier = Modifier
                          .size(16.dp)
                          .align(Alignment.TopEnd)
                          .background(NaturalPrimary, CircleShape),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          Icons.Filled.Check,
                          contentDescription = "Active",
                          tint = Color.White,
                          modifier = Modifier.size(11.dp),
                        )
                      }
                    }
                  }

                  // Character Name (1-2 lines, compact)
                  Text(
                    text = avatar.name,
                    style = MaterialTheme.typography.bodySmall.copy(
                      fontWeight = FontWeight.Bold,
                      fontSize = 10.sp,
                      color = NaturalPrimary,
                      lineHeight = 12.sp,
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(24.dp),
                  )

                  // Anime Series Name
                  Text(
                    text = avatar.series,
                    style = MaterialTheme.typography.labelSmall.copy(
                      color = Color(0xFF7A7C75),
                      fontSize = 8.5.sp,
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          // Licensing / Rights & Attribution Footnote (Copyright Compliance)
          Surface(
            color = NaturalSecondaryContainer.copy(alpha = 0.6f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 4.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "⚖️ Artwork Notice: Stylized avatars inspired by anime series. All trademarks and character designs belong to their respective copyright holders.",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 9.5.sp,
                  color = Color(0xFF5E605B),
                  lineHeight = 12.sp,
                ),
              )
            }
          }
        }

        // Preview & Confirmation Modal (PRD Preview Flow)
        AnimatedVisibility(
          visible = previewAvatar != null,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          previewAvatar?.let { avatar ->
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable { previewAvatar = null }
                .padding(20.dp),
              contentAlignment = Alignment.Center,
            ) {
              Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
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
                  verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                  Text(
                    text = "Profile Picture Preview",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = NaturalPrimary,
                    ),
                  )

                  // Square PFP Portrait Preview with Circular In-App Crop Badge
                  Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    // 1. Full Square Anime PFP (Reference Style)
                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Box(
                        modifier = Modifier
                          .size(120.dp)
                          .clip(RoundedCornerShape(16.dp))
                          .background(NaturalSecondaryContainer)
                          .border(3.dp, Color(avatar.accentColorHex), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                      ) {
                        SubcomposeAsyncImage(
                          model = ImageRequest.Builder(LocalContext.current)
                            .data(avatar.avatarUrl)
                            .crossfade(true)
                            .build(),
                          contentDescription = avatar.name,
                          contentScale = ContentScale.Crop,
                          modifier = Modifier.fillMaxSize(),
                          loading = {
                            Box(
                              modifier = Modifier
                                .fillMaxSize()
                                .background(Color(avatar.accentColorHex).copy(alpha = 0.15f)),
                              contentAlignment = Alignment.Center,
                            ) {
                              Text(avatar.emoji, fontSize = 38.sp)
                            }
                          },
                          error = {
                            Box(
                              modifier = Modifier
                                .fillMaxSize()
                                .background(Color(avatar.accentColorHex).copy(alpha = 0.20f)),
                              contentAlignment = Alignment.Center,
                            ) {
                              Text(avatar.emoji, fontSize = 38.sp)
                            }
                          },
                        )
                      }
                      Text("Square PFP", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = NaturalPrimary)
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    // 2. Circular Profile Crop (Chat / Call preview)
                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Box(
                        modifier = Modifier
                          .size(80.dp)
                          .clip(CircleShape)
                          .background(NaturalSecondaryContainer)
                          .border(2.5.dp, Color(avatar.accentColorHex), CircleShape),
                        contentAlignment = Alignment.Center,
                      ) {
                        SubcomposeAsyncImage(
                          model = ImageRequest.Builder(LocalContext.current)
                            .data(avatar.avatarUrl)
                            .crossfade(true)
                            .build(),
                          contentDescription = avatar.name,
                          contentScale = ContentScale.Crop,
                          modifier = Modifier.fillMaxSize(),
                          loading = {
                            Box(
                              modifier = Modifier
                                .fillMaxSize()
                                .background(Color(avatar.accentColorHex).copy(alpha = 0.15f)),
                              contentAlignment = Alignment.Center,
                            ) {
                              Text(avatar.emoji, fontSize = 28.sp)
                            }
                          },
                          error = {
                            Box(
                              modifier = Modifier
                                .fillMaxSize()
                                .background(Color(avatar.accentColorHex).copy(alpha = 0.20f)),
                              contentAlignment = Alignment.Center,
                            ) {
                              Text(avatar.emoji, fontSize = 28.sp)
                            }
                          },
                        )
                      }
                      Text("Circle View", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF5E605B))
                    }
                  }

                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = "${avatar.name} ${avatar.emoji}",
                      style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = NaturalPrimary,
                      ),
                      textAlign = TextAlign.Center,
                    )
                    Text(
                      text = avatar.series,
                      style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF5E605B),
                        fontWeight = FontWeight.SemiBold,
                      ),
                      textAlign = TextAlign.Center,
                    )
                    Text(
                      text = "ID: ${avatar.id}",
                      style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF9E9E9E),
                        fontSize = 10.sp,
                      ),
                      textAlign = TextAlign.Center,
                      modifier = Modifier.padding(top = 2.dp),
                    )
                  }

                  Spacer(modifier = Modifier.height(4.dp))

                  // Primary Action: "Set as Profile Picture" (PRD Requirement)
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
                      .testTag("set_as_profile_picture_button"),
                  ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set as Profile Picture", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                  }

                  OutlinedButton(
                    onClick = { previewAvatar = null },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text("Cancel", color = NaturalPrimary)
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
