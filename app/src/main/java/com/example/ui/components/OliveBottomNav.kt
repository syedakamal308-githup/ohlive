package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalOnPrimaryContainer

enum class OliveTab(
  val title: String,
  val activeIcon: ImageVector,
  val inactiveIcon: ImageVector,
  val testTag: String,
) {
  CHATS("Chat", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_tab_chats"),
  FRIENDS("Contacts", Icons.Filled.People, Icons.Outlined.PeopleOutline, "nav_tab_contacts"),
  ROOMS("Rooms", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_tab_rooms"),
  GAMES("Games", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_tab_games"),
  PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline, "nav_tab_profile");

  companion object {
    val CHAT: OliveTab get() = CHATS
    val CONTACTS: OliveTab get() = FRIENDS
    val HOME: OliveTab get() = CHATS
    val EXPLORE: OliveTab get() = FRIENDS
  }
}

@Composable
fun OliveBottomNav(
  currentTab: OliveTab,
  onTabSelected: (OliveTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .shadow(
        elevation = 8.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ambientColor = Color(0x1A5C612D),
        spotColor = Color(0x145C612D),
      )
      .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
      .background(com.example.ui.theme.DarkOliveSecondary)
      .border(
        width = 1.dp,
        color = com.example.ui.theme.DarkOliveCardBorder,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
      )
      .navigationBarsPadding()
      .height(78.dp)
      .padding(horizontal = 8.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceAround,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OliveTab.entries.forEach { tab ->
        val isSelected = tab == currentTab

        Column(
          modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onTabSelected(tab) }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(tab.testTag),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          // Pill container for active tab icon
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(percent = 50))
              .background(
                if (isSelected) com.example.ui.theme.DarkOliveSurfaceVariant
                else Color.Transparent
              )
              .padding(
                horizontal = if (isSelected) 16.dp else 8.dp,
                vertical = 4.dp,
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
              contentDescription = tab.title,
              tint = if (isSelected) com.example.ui.theme.DarkOlivePrimary
              else if (com.example.ui.theme.isOliveDark()) com.example.ui.theme.DarkOliveTextSecondary.copy(alpha = 0.65f)
              else Color(0xFF4A5A38),
              modifier = Modifier.size(24.dp),
            )
          }

          Spacer(modifier = Modifier.height(2.dp))

          Text(
            text = tab.title.uppercase(),
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = if (isSelected) com.example.ui.theme.DarkOlivePrimary
            else if (com.example.ui.theme.isOliveDark()) com.example.ui.theme.DarkOliveTextSecondary.copy(alpha = 0.65f)
            else Color(0xFF4A5A38),
          )
        }
      }
    }
  }
}

