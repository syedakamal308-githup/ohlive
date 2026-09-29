package com.example.companion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

/**
 * Floating Olive AI Chat dialog (PRD Section 4 & 15).
 * Appears as an elegant dark-olive glass floating panel above the screen.
 */
@Composable
fun OliveAiChatDialog(
  onDismiss: () -> Unit,
) {
  val coroutineScope = rememberCoroutineScope()
  val listState = rememberLazyListState()

  val messages = remember {
    mutableStateListOf(
      AiChatMessage(
        sender = "olive",
        text = "Hi! I'm Olive. What are you doing? 🫒✨ Ask me anything or let's chat!",
      ),
    )
  }

  var inputText by remember { mutableStateOf("") }
  var isThinking by remember { mutableStateOf(false) }

  val quickPrompts = remember {
    listOf(
      "Tell me a joke! 😂",
      "What games can we play? 🎲",
      "How do I add friends? 📱",
      "Why do you walk when sad? 🥹",
    )
  }

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  fun sendUserMessage(text: String) {
    val clean = text.trim()
    if (clean.isBlank() || isThinking) return

    messages.add(AiChatMessage(sender = "user", text = clean))
    inputText = ""
    isThinking = true

    coroutineScope.launch {
      val reply = OliveAiService.sendMessage(clean, messages)
      messages.add(AiChatMessage(sender = "olive", text = reply))
      isThinking = false
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .padding(vertical = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xF21A2511), // Dark olive translucent background
        border = BorderStroke(1.dp, Color(0x668BA742)),
        shadowElevation = 16.dp,
        modifier = Modifier
          .fillMaxWidth()
          .shadow(24.dp, shape = RoundedCornerShape(24.dp), spotColor = Color(0xFF10170A))
          .testTag("olive_ai_chat_panel"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        ) {
          // HEADER (PRD Section 15)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              // Mini Olive Avatar
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF384A22)),
                contentAlignment = Alignment.Center,
              ) {
                Text("🫒", fontSize = 20.sp)
              }

              Column {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = "OLIVE AI",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = Color(0xFFF1F4E8),
                    letterSpacing = 0.5.sp,
                  )
                  Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFA5C34A),
                    modifier = Modifier.size(15.dp),
                  )
                }
                Text(
                  text = "Your 3D pocket companion • Online",
                  fontSize = 11.sp,
                  color = Color(0xFFBAC7A7),
                )
              }
            }

            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("close_olive_ai_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close AI Chat",
                tint = Color(0xFFDFE6C8),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // CHAT MESSAGES LIST
          LazyColumn(
            state = listState,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 180.dp, max = 340.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0x33000000))
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(messages, key = { it.id }) { msg ->
              val isOlive = msg.sender == "olive"
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (isOlive) Arrangement.Start else Arrangement.End,
              ) {
                if (isOlive) {
                  Box(
                    modifier = Modifier
                      .size(24.dp)
                      .clip(CircleShape)
                      .background(Color(0xFF4A612A)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text("🫒", fontSize = 13.sp)
                  }
                  Spacer(modifier = Modifier.width(6.dp))
                }

                Surface(
                  shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isOlive) 4.dp else 16.dp,
                    bottomEnd = if (isOlive) 16.dp else 4.dp,
                  ),
                  color = if (isOlive) Color(0xFF2B3A1C) else Color(0xFF556B2F),
                  border = BorderStroke(
                    width = 1.dp,
                    color = if (isOlive) Color(0x448BA742) else Color(0x66B0C878),
                  ),
                ) {
                  Text(
                    text = msg.text,
                    color = Color(0xFFF1F4E8),
                    fontSize = 13.5.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }
              }
            }

            if (isThinking) {
              item {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Color(0xFFA5C34A),
                    strokeWidth = 2.dp,
                  )
                  Text(
                    "Olive is thinking...",
                    fontSize = 11.sp,
                    color = Color(0xFFBAC7A7),
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // QUICK PROMPTS
          LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
          ) {
            items(quickPrompts) { prompt ->
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0x333A4C25),
                border = BorderStroke(1.dp, Color(0x446B8349)),
                modifier = Modifier.clickable { sendUserMessage(prompt) },
              ) {
                Text(
                  text = prompt,
                  fontSize = 11.sp,
                  color = Color(0xFFDFE6C8),
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // INPUT ROW (PRD Section 15)
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = inputText,
              onValueChange = { inputText = it },
              placeholder = { Text("Talk to Olive...", color = Color(0xFF7A8D65), fontSize = 13.sp) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
              keyboardActions = KeyboardActions(onSend = { sendUserMessage(inputText) }),
              shape = RoundedCornerShape(20.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xB3151F0D),
                unfocusedContainerColor = Color(0xB3151F0D),
                focusedBorderColor = Color(0xFF8BA742),
                unfocusedBorderColor = Color(0x446B8349),
                focusedTextColor = Color(0xFFF1F4E8),
                unfocusedTextColor = Color(0xFFF1F4E8),
                cursorColor = Color(0xFFA5C34A),
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("olive_ai_input"),
            )

            IconButton(
              onClick = { sendUserMessage(inputText) },
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF556B2F))
                .testTag("olive_ai_send_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send",
                tint = Color(0xFFF1F4E8),
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}
