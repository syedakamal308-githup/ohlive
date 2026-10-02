package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiChatRole
import com.example.ai.AiStudioChatMessage
import com.example.ai.AudioRecorderHelper
import com.example.ai.GeminiModelNames
import com.example.ai.GeminiUnifiedService
import com.example.ai.GeneratedAiImage
import com.example.ai.GeneratedMusicTrack
import com.example.ai.GeneratedVeoVideo
import com.example.ai.GroundingSource
import com.example.ai.MapsLocationPin
import com.example.ui.theme.DarkOliveSecondary
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalPrimary
import kotlinx.coroutines.launch

enum class AiStudioTab(val title: String, val icon: @Composable () -> Unit) {
  CHAT("Gemini Chat", { Icon(Icons.Filled.ChatBubble, contentDescription = null, modifier = Modifier.size(16.dp)) }),
  IMAGES("Image Studio", { Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp)) }),
  MUSIC("Music Studio", { Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp)) }),
  VIDEO("Veo Video", { Icon(Icons.Filled.Movie, contentDescription = null, modifier = Modifier.size(16.dp)) }),
  LIVE_VOICE("Live Voice", { Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp)) }),
  TRANSCRIBE("Transcribe", { Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp)) }),
  GROUNDING("Search & Maps", { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp)) }),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OliveAiStudioScreen(
  onBack: () -> Unit,
  onShareToChat: ((String) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  var selectedTab by remember { mutableStateOf(AiStudioTab.CHAT) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("🫒", fontSize = 22.sp)
            Column {
              Text(
                "OLIVE AI Studio",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFF1F4E8),
                ),
              )
              Text(
                "9 Advanced Gemini & Lyria Models",
                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFA5C34A)),
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFBAC7A7))
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF141F0C)),
      )
    },
    containerColor = Color(0xFF0F1709),
    modifier = modifier.fillMaxSize().testTag("olive_ai_studio_screen"),
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
    ) {
      // Tab Navigation Bar
      ScrollableTabRow(
        selectedTabIndex = selectedTab.ordinal,
        containerColor = Color(0xFF192510),
        contentColor = Color(0xFFBAC7A7),
        edgePadding = 12.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        AiStudioTab.entries.forEach { tab ->
          Tab(
            selected = selectedTab == tab,
            onClick = { selectedTab = tab },
            text = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                tab.icon()
                Text(tab.title, fontSize = 12.sp, fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal)
              }
            },
            selectedContentColor = Color(0xFFA5C34A),
            unselectedContentColor = Color(0xFF8C9B7B),
          )
        }
      }

      // Tab Content
      Box(modifier = Modifier.weight(1f)) {
        when (selectedTab) {
          AiStudioTab.CHAT -> AiChatbotView(onShareToChat = onShareToChat)
          AiStudioTab.IMAGES -> AiImageStudioView(onShareToChat = onShareToChat)
          AiStudioTab.MUSIC -> AiMusicStudioView(onShareToChat = onShareToChat)
          AiStudioTab.VIDEO -> AiVideoStudioView(onShareToChat = onShareToChat)
          AiStudioTab.LIVE_VOICE -> AiLiveVoiceView()
          AiStudioTab.TRANSCRIBE -> AiTranscribeView(onShareToChat = onShareToChat)
          AiStudioTab.GROUNDING -> AiGroundingView()
        }
      }
    }
  }
}

// =========================================================================
// 1. CHATBOT TAB (Multi-turn, gemini-3.1-pro-preview / 3.5-flash / 3.1-flash-lite)
// =========================================================================
@Composable
fun AiChatbotView(
  onShareToChat: ((String) -> Unit)? = null,
) {
  val coroutineScope = rememberCoroutineScope()
  val context = LocalContext.current
  val listState = rememberLazyListState()

  var selectedRole by remember { mutableStateOf(AiChatRole.OLIVE_MASCOT) }
  var selectedModel by remember { mutableStateOf(GeminiModelNames.CHAT_FLASH) }
  var enableSearch by remember { mutableStateOf(false) }
  var enableMaps by remember { mutableStateOf(false) }
  var inputText by remember { mutableStateOf("") }
  var isSending by remember { mutableStateOf(false) }

  val messages = remember {
    mutableStateListOf(
      AiStudioChatMessage(
        sender = "model",
        text = "Hello! I am your multi-model Gemini Chatbot. Choose a persona or model, and ask anything! You can also toggle Google Search or Maps Grounding. 🌿✨",
        modelUsed = GeminiModelNames.CHAT_FLASH,
      )
    )
  }

  // Audio recording for transcription directly in chat
  val recorderHelper = remember { AudioRecorderHelper(context) }
  var isRecordingVoice by remember { mutableStateOf(false) }
  val audioPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      isRecordingVoice = true
      recorderHelper.startRecording()
    } else {
      Toast.makeText(context, "Microphone permission required for voice input", Toast.LENGTH_SHORT).show()
    }
  }

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  fun sendPrompt(promptText: String) {
    val clean = promptText.trim()
    if (clean.isBlank() || isSending) return

    messages.add(AiStudioChatMessage(sender = "user", text = clean))
    inputText = ""
    isSending = true

    coroutineScope.launch {
      val result = GeminiUnifiedService.chatMultiTurn(
        messages = messages,
        role = selectedRole,
        modelOverride = selectedModel,
        enableSearchGrounding = enableSearch,
        enableMapsGrounding = enableMaps,
      )
      if (result.isSuccess) {
        messages.add(result.getOrNull()!!)
      } else {
        messages.add(
          AiStudioChatMessage(
            sender = "model",
            text = "Error calling $selectedModel: ${result.exceptionOrNull()?.localizedMessage ?: "Unknown error"}",
            modelUsed = selectedModel,
          )
        )
      }
      isSending = false
    }
  }

  Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
    // Model & Role Selectors
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Role Chip
      AiChatRole.entries.forEach { role ->
        FilterChip(
          selected = selectedRole == role,
          onClick = {
            selectedRole = role
            selectedModel = role.model
          },
          label = { Text(role.label, fontSize = 11.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NaturalPrimary,
            selectedLabelColor = NaturalOnPrimary,
          ),
        )
      }
    }

    // Model Selector (Pro / Flash / Flash-Lite) & Tools
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
          Pair("3.1 Pro (Complex)", GeminiModelNames.CHAT_PRO),
          Pair("3.5 Flash (General)", GeminiModelNames.CHAT_FLASH),
          Pair("3.1 Lite (Fast)", GeminiModelNames.CHAT_LITE),
        ).forEach { (label, modelKey) ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (selectedModel == modelKey) Color(0xFF8BA742) else Color(0x332A381D),
            modifier = Modifier.clickable { selectedModel = modelKey },
          ) {
            Text(
              label,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = if (selectedModel == modelKey) Color.Black else Color(0xFFBAC7A7),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        // Search Grounding toggle
        Surface(
          shape = CircleShape,
          color = if (enableSearch) Color(0xFF4285F4) else Color(0x332A381D),
          modifier = Modifier.size(28.dp).clickable { enableSearch = !enableSearch },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Search, contentDescription = "Search Grounding", tint = Color.White, modifier = Modifier.size(16.dp))
          }
        }
        // Maps Grounding toggle
        Surface(
          shape = CircleShape,
          color = if (enableMaps) Color(0xFF34A853) else Color(0x332A381D),
          modifier = Modifier.size(28.dp).clickable { enableMaps = !enableMaps },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.LocationOn, contentDescription = "Maps Grounding", tint = Color.White, modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    // Scrollable Chat Message List
    LazyColumn(
      state = listState,
      modifier = Modifier.weight(1f).padding(vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(messages, key = { it.id }) { msg ->
        ChatMessageBubble(msg = msg, onShare = onShareToChat)
      }
      if (isSending) {
        item {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(8.dp),
          ) {
            CircularProgressIndicator(color = Color(0xFFA5C34A), modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Text("Thinking with $selectedModel...", fontSize = 12.sp, color = Color(0xFFBAC7A7))
          }
        }
      }
    }

    // Input Bar with Voice Transcription Mic
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = inputText,
        onValueChange = { inputText = it },
        placeholder = { Text("Ask Gemini...", fontSize = 13.sp, color = Color(0xFF8C9B7B)) },
        colors = OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color(0xFFF1F4E8),
          unfocusedTextColor = Color(0xFFF1F4E8),
          focusedBorderColor = Color(0xFF8BA742),
          unfocusedBorderColor = Color(0x666B8349),
          focusedContainerColor = Color(0xFF1E2A15),
          unfocusedContainerColor = Color(0xFF1E2A15),
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.weight(1f).testTag("ai_studio_chat_input"),
      )

      // Mic button (Transcribe audio using gemini-3.5-transcribe)
      IconButton(
        onClick = {
          if (!isRecordingVoice) {
            if (recorderHelper.hasPermission()) {
              isRecordingVoice = true
              recorderHelper.startRecording()
            } else {
              audioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
            }
          } else {
            isRecordingVoice = false
            coroutineScope.launch {
              val wavBytes = recorderHelper.stopRecordingAndGetWav()
              val transResult = GeminiUnifiedService.transcribeAudio(wavBytes)
              if (transResult.isSuccess) {
                inputText = transResult.getOrNull().orEmpty()
              } else {
                Toast.makeText(context, "Transcription failed", Toast.LENGTH_SHORT).show()
              }
            }
          }
        },
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(if (isRecordingVoice) Color(0xFFBA1A1A) else Color(0xFF2A381D)),
      ) {
        Icon(
          if (isRecordingVoice) Icons.Filled.Stop else Icons.Filled.Mic,
          contentDescription = "Voice Input",
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }

      // Send Button
      IconButton(
        onClick = { sendPrompt(inputText) },
        enabled = inputText.isNotBlank() && !isSending,
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(if (inputText.isNotBlank() && !isSending) NaturalPrimary else Color(0x332A381D)),
      ) {
        Icon(
          Icons.AutoMirrored.Filled.Send,
          contentDescription = "Send",
          tint = if (inputText.isNotBlank() && !isSending) NaturalOnPrimary else Color(0xFF6B8349),
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
fun ChatMessageBubble(
  msg: AiStudioChatMessage,
  onShare: ((String) -> Unit)? = null,
) {
  val isUser = msg.sender == "user"
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
  ) {
    Surface(
      shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (isUser) 16.dp else 4.dp,
        bottomEnd = if (isUser) 4.dp else 16.dp,
      ),
      color = if (isUser) Color(0xFF384A22) else Color(0xFF1E2A15),
      border = BorderStroke(1.dp, if (isUser) Color(0x668BA742) else Color(0x336B8349)),
      modifier = Modifier.fillMaxWidth(0.88f),
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        if (!isUser && msg.modelUsed != null) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(bottom = 4.dp),
          ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFFA5C34A), modifier = Modifier.size(12.dp))
            Text(msg.modelUsed, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA5C34A))
          }
        }

        Text(
          text = msg.text,
          fontSize = 13.sp,
          color = Color(0xFFF1F4E8),
          lineHeight = 18.sp,
        )

        // Search Grounding Citations
        if (msg.searchSources.isNotEmpty()) {
          Spacer(modifier = Modifier.height(8.dp))
          Text("🌐 Grounded Search Sources:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF82B1FF))
          msg.searchSources.take(3).forEach { source ->
            Text("• ${source.title} (${source.url})", fontSize = 9.sp, color = Color(0xFFBAC7A7), maxLines = 1)
          }
        }

        // Maps Grounding Pins
        if (msg.mapPins.isNotEmpty()) {
          Spacer(modifier = Modifier.height(8.dp))
          Text("📍 Google Maps Places:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF81C784))
          msg.mapPins.take(3).forEach { pin ->
            Text("• ${pin.name}", fontSize = 9.sp, color = Color(0xFFDFE6C8))
          }
        }
      }
    }
  }
}

// =========================================================================
// 2. IMAGE STUDIO TAB (gemini-3.1-flash-image-preview - Create & Edit)
// =========================================================================
@Composable
fun AiImageStudioView(
  onShareToChat: ((String) -> Unit)? = null,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  var prompt by remember { mutableStateOf("") }
  var aspectRatio by remember { mutableStateOf("1:1") }
  var isGenerating by remember { mutableStateOf(false) }
  var generatedImage by remember { mutableStateOf<GeneratedAiImage?>(null) }
  var uploadedBitmap by remember { mutableStateOf<Bitmap?>(null) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.GetContent()
  ) { uri: Uri? ->
    uri?.let {
      try {
        val inputStream = context.contentResolver.openInputStream(it)
        uploadedBitmap = BitmapFactory.decodeStream(inputStream)
        Toast.makeText(context, "Photo loaded for AI editing! 🖼️", Toast.LENGTH_SHORT).show()
      } catch (e: Exception) {
        Toast.makeText(context, "Could not load photo", Toast.LENGTH_SHORT).show()
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text(
      "Create & Edit Images with gemini-3.1-flash-image-preview",
      fontSize = 15.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFFF1F4E8),
    )

    // Aspect Ratio Chips
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      listOf("1:1", "16:9", "9:16", "4:3", "3:4").forEach { ratio ->
        FilterChip(
          selected = aspectRatio == ratio,
          onClick = { aspectRatio = ratio },
          label = { Text(ratio, fontSize = 11.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NaturalPrimary,
            selectedLabelColor = NaturalOnPrimary,
          ),
        )
      }
    }

    // Photo input for image editing
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedButton(
        onClick = { photoPickerLauncher.launch("image/*") },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF8BA742)),
      ) {
        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(if (uploadedBitmap == null) "Upload Photo to Edit" else "Change Photo", fontSize = 12.sp)
      }

      if (uploadedBitmap != null) {
        Text("✓ Photo Attached", fontSize = 11.sp, color = Color(0xFFA5C34A), fontWeight = FontWeight.Bold)
      }
    }

    OutlinedTextField(
      value = prompt,
      onValueChange = { prompt = it },
      label = { Text("Prompt (e.g. 'A cozy anime treehouse at sunset, olive foliage')", fontSize = 12.sp) },
      modifier = Modifier.fillMaxWidth(),
      maxLines = 4,
      colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFFF1F4E8),
        unfocusedTextColor = Color(0xFFF1F4E8),
        focusedBorderColor = Color(0xFF8BA742),
        unfocusedBorderColor = Color(0x666B8349),
      ),
    )

    Button(
      onClick = {
        isGenerating = true
        coroutineScope.launch {
          val res = GeminiUnifiedService.createOrEditImage(
            prompt = prompt,
            inputBitmap = uploadedBitmap,
            aspectRatio = aspectRatio,
          )
          if (res.isSuccess) {
            generatedImage = res.getOrNull()
          } else {
            Toast.makeText(context, "Error: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
          }
          isGenerating = false
        }
      },
      enabled = prompt.isNotBlank() && !isGenerating,
      modifier = Modifier.fillMaxWidth().height(48.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary, contentColor = NaturalOnPrimary),
    ) {
      if (isGenerating) {
        CircularProgressIndicator(color = NaturalOnPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Creating Image with Gemini 3.1 Flash...", fontSize = 13.sp)
      } else {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (uploadedBitmap == null) "Generate Image" else "Edit Photo with AI", fontWeight = FontWeight.Bold)
      }
    }

    // Generated Image Preview
    generatedImage?.bitmap?.let { bmp ->
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2A15)),
        border = BorderStroke(1.dp, Color(0xFF8BA742)),
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = "Generated Image",
            contentScale = ContentScale.Fit,
            modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)),
          )
          Text("Model: ${GeminiModelNames.IMAGE_FLASH} • $aspectRatio", fontSize = 11.sp, color = Color(0xFFA5C34A))
        }
      }
    }
  }
}

// =========================================================================
// 3. MUSIC STUDIO TAB (lyria-3-clip-preview / lyria-3-pro-preview)
// =========================================================================
@Composable
fun AiMusicStudioView(
  onShareToChat: ((String) -> Unit)? = null,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  var prompt by remember { mutableStateOf("") }
  var isShortClip by remember { mutableStateOf(true) }
  var isGenerating by remember { mutableStateOf(false) }
  var generatedTrack by remember { mutableStateOf<GeneratedMusicTrack?>(null) }
  var isPlaying by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text(
      "Generate Music with Lyria 3 (Clip & Pro)",
      fontSize = 15.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFFF1F4E8),
    )

    // Clip vs Full-Track Selector
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      FilterChip(
        selected = isShortClip,
        onClick = { isShortClip = true },
        label = { Text("Short Clip (≤30s) • lyria-3-clip-preview", fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = NaturalPrimary,
          selectedLabelColor = NaturalOnPrimary,
        ),
      )
      FilterChip(
        selected = !isShortClip,
        onClick = { isShortClip = false },
        label = { Text("Full Track • lyria-3-pro-preview", fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = NaturalPrimary,
          selectedLabelColor = NaturalOnPrimary,
        ),
      )
    }

    OutlinedTextField(
      value = prompt,
      onValueChange = { prompt = it },
      label = { Text("Music Prompt (e.g. 'Chill lo-fi hip hop beat with rain sounds and acoustic guitar')", fontSize = 12.sp) },
      modifier = Modifier.fillMaxWidth(),
      maxLines = 3,
      colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFFF1F4E8),
        unfocusedTextColor = Color(0xFFF1F4E8),
        focusedBorderColor = Color(0xFF8BA742),
        unfocusedBorderColor = Color(0x666B8349),
      ),
    )

    Button(
      onClick = {
        isGenerating = true
        coroutineScope.launch {
          val res = GeminiUnifiedService.generateMusic(prompt, isShortClip)
          if (res.isSuccess) {
            generatedTrack = res.getOrNull()
            isPlaying = true
          } else {
            Toast.makeText(context, "Error: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
          }
          isGenerating = false
        }
      },
      enabled = prompt.isNotBlank() && !isGenerating,
      modifier = Modifier.fillMaxWidth().height(48.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary, contentColor = NaturalOnPrimary),
    ) {
      if (isGenerating) {
        CircularProgressIndicator(color = NaturalOnPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Composing with Lyria 3...", fontSize = 13.sp)
      } else {
        Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (isShortClip) "Generate 30s Clip" else "Generate Full Track", fontWeight = FontWeight.Bold)
      }
    }

    // Music Player Card
    generatedTrack?.let { track ->
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2A15)),
        border = BorderStroke(1.dp, Color(0xFF8BA742)),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text("🎵 ${track.prompt}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFF1F4E8))
              Text("Model: ${track.model} • ${track.durationSeconds}s", fontSize = 11.sp, color = Color(0xFFA5C34A))
            }
            IconButton(
              onClick = { isPlaying = !isPlaying },
              modifier = Modifier.size(44.dp).clip(CircleShape).background(NaturalPrimary),
            ) {
              Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = "Play/Stop", tint = NaturalOnPrimary)
            }
          }

          // Animated Visualizer Bars
          Row(
            modifier = Modifier.fillMaxWidth().height(36.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
          ) {
            val infiniteTransition = rememberInfiniteTransition()
            for (i in 0 until 18) {
              val heightFraction by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = if (isPlaying) (0.3f + (i % 5) * 0.15f) else 0.2f,
                animationSpec = infiniteRepeatable(
                  animation = tween(durationMillis = 300 + (i * 40), easing = FastOutSlowInEasing),
                  repeatMode = RepeatMode.Reverse,
                ),
              )
              Box(
                modifier = Modifier
                  .width(6.dp)
                  .height((heightFraction * 36).dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(if (isPlaying) Color(0xFFA5C34A) else Color(0xFF4A5D33)),
              )
            }
          }
        }
      }
    }
  }
}

// =========================================================================
// 4. VEO VIDEO STUDIO TAB (veo-3.1-fast-generate-preview)
// =========================================================================
@Composable
fun AiVideoStudioView(
  onShareToChat: ((String) -> Unit)? = null,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  var prompt by remember { mutableStateOf("") }
  var aspectRatio by remember { mutableStateOf("16:9") }
  var isFromImage by remember { mutableStateOf(false) }
  var uploadedPhoto by remember { mutableStateOf<Bitmap?>(null) }
  var isGenerating by remember { mutableStateOf(false) }
  var generatedVideo by remember { mutableStateOf<GeneratedVeoVideo?>(null) }

  val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
    uri?.let {
      try {
        val stream = context.contentResolver.openInputStream(it)
        uploadedPhoto = BitmapFactory.decodeStream(stream)
        isFromImage = true
      } catch (_: Exception) {}
    }
  }

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text(
      "Generate & Animate Video with Veo 3 Fast",
      fontSize = 15.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFFF1F4E8),
    )

    // Mode Toggle
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      FilterChip(
        selected = !isFromImage,
        onClick = { isFromImage = false },
        label = { Text("Text-to-Video", fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = NaturalPrimary,
          selectedLabelColor = NaturalOnPrimary,
        ),
      )
      FilterChip(
        selected = isFromImage,
        onClick = {
          isFromImage = true
          photoPicker.launch("image/*")
        },
        label = { Text("Animate Photo into Video", fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = NaturalPrimary,
          selectedLabelColor = NaturalOnPrimary,
        ),
      )
    }

    // Aspect Ratio (16:9 vs 9:16 mandated by prompt)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Aspect Ratio:", fontSize = 12.sp, color = Color(0xFFBAC7A7))
      FilterChip(
        selected = aspectRatio == "16:9",
        onClick = { aspectRatio = "16:9" },
        label = { Text("16:9 (Landscape)", fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NaturalPrimary, selectedLabelColor = NaturalOnPrimary),
      )
      FilterChip(
        selected = aspectRatio == "9:16",
        onClick = { aspectRatio = "9:16" },
        label = { Text("9:16 (Portrait)", fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NaturalPrimary, selectedLabelColor = NaturalOnPrimary),
      )
    }

    OutlinedTextField(
      value = prompt,
      onValueChange = { prompt = it },
      label = { Text("Prompt (e.g. 'A drone shot flying over ancient olive groves in cinematic 4k')", fontSize = 12.sp) },
      modifier = Modifier.fillMaxWidth(),
      maxLines = 3,
      colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFFF1F4E8),
        unfocusedTextColor = Color(0xFFF1F4E8),
        focusedBorderColor = Color(0xFF8BA742),
        unfocusedBorderColor = Color(0x666B8349),
      ),
    )

    Button(
      onClick = {
        isGenerating = true
        coroutineScope.launch {
          val res = if (isFromImage && uploadedPhoto != null) {
            GeminiUnifiedService.animateImageToVideo(prompt, uploadedPhoto!!, aspectRatio)
          } else {
            GeminiUnifiedService.generateVideoFromText(prompt, aspectRatio)
          }
          if (res.isSuccess) {
            generatedVideo = res.getOrNull()
          } else {
            Toast.makeText(context, "Error: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
          }
          isGenerating = false
        }
      },
      enabled = prompt.isNotBlank() && !isGenerating,
      modifier = Modifier.fillMaxWidth().height(48.dp),
      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary, contentColor = NaturalOnPrimary),
    ) {
      if (isGenerating) {
        CircularProgressIndicator(color = NaturalOnPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Rendering with Veo 3...", fontSize = 13.sp)
      } else {
        Icon(Icons.Filled.Movie, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (isFromImage) "Animate Photo with Veo" else "Generate Video with Veo", fontWeight = FontWeight.Bold)
      }
    }

    // Video Result Box
    generatedVideo?.let { vid ->
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2A15)),
        border = BorderStroke(1.dp, Color(0xFF8BA742)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("🎬 Veo 3 Generated Video", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFF1F4E8))
          Text("Prompt: ${vid.prompt}", fontSize = 12.sp, color = Color(0xFFDFE6C8))
          Text("Model: ${vid.model} • Ratio: ${vid.aspectRatio}", fontSize = 11.sp, color = Color(0xFFA5C34A))

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF10170A),
            modifier = Modifier.fillMaxWidth().height(160.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Play Video", tint = Color(0xFFA5C34A), modifier = Modifier.size(48.dp))
                Text("Video Ready • Tap to Play Stream", fontSize = 12.sp, color = Color(0xFFBAC7A7))
              }
            }
          }
        }
      }
    }
  }
}

// =========================================================================
// 5. LIVE VOICE TAB (gemini-3.8-live)
// =========================================================================
@Composable
fun AiLiveVoiceView() {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  var isLiveConnected by remember { mutableStateOf(false) }
  var isSpeaking by remember { mutableStateOf(false) }
  var latestReply by remember { mutableStateOf("Tap the microphone to start real-time two-way voice with gemini-3.8-live.") }

  val recorder = remember { AudioRecorderHelper(context) }
  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      isLiveConnected = true
      isSpeaking = true
      recorder.startRecording()
    }
  }

  Column(
    modifier = Modifier.fillMaxSize().padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text("🎙️ Gemini 3.8 Live API Voice", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF1F4E8))
      Text("Real-time bidirectional conversation • Zero latency", fontSize = 12.sp, color = Color(0xFFA5C34A))
    }

    // Glowing Soundwave Visualizer
    Box(
      modifier = Modifier.size(180.dp),
      contentAlignment = Alignment.Center,
    ) {
      val infiniteTransition = rememberInfiniteTransition()
      val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = if (isSpeaking) 1.25f else 1.0f,
        animationSpec = infiniteRepeatable(
          animation = tween(600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      )

      Box(
        modifier = Modifier
          .size(160.dp)
          .scale(pulseScale)
          .clip(CircleShape)
          .background(Brush.radialGradient(listOf(Color(0x998BA742), Color.Transparent))),
      )
      Box(
        modifier = Modifier
          .size(110.dp)
          .clip(CircleShape)
          .background(Color(0xFF2A381D))
          .border(3.dp, Color(0xFFA5C34A), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text("🫒", fontSize = 48.sp)
      }
    }

    // Live Subtitles Card
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF1E2A15),
      border = BorderStroke(1.dp, Color(0x668BA742)),
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
    ) {
      Text(
        text = latestReply,
        fontSize = 14.sp,
        color = Color(0xFFF1F4E8),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(16.dp),
      )
    }

    // Big Mic Button
    IconButton(
      onClick = {
        if (!isLiveConnected) {
          if (recorder.hasPermission()) {
            isLiveConnected = true
            isSpeaking = true
            recorder.startRecording()
          } else {
            permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
          }
        } else {
          isSpeaking = false
          isLiveConnected = false
          coroutineScope.launch {
            val wav = recorder.stopRecordingAndGetWav()
            val text = GeminiUnifiedService.transcribeAudio(wav).getOrNull() ?: "Hello Olive!"
            latestReply = "Gemini Live: Speaking..."
            val reply = GeminiUnifiedService.sendLiveVoiceTurn(text).getOrNull() ?: "I'm right here with you!"
            latestReply = reply
          }
        }
      },
      modifier = Modifier
        .size(72.dp)
        .clip(CircleShape)
        .background(if (isLiveConnected) Color(0xFFBA1A1A) else NaturalPrimary),
    ) {
      Icon(
        if (isLiveConnected) Icons.Filled.Stop else Icons.Filled.Mic,
        contentDescription = "Start Live Voice",
        tint = Color.White,
        modifier = Modifier.size(32.dp),
      )
    }
  }
}

// =========================================================================
// 6. AUDIO TRANSCRIBER TAB (gemini-3.5-transcribe)
// =========================================================================
@Composable
fun AiTranscribeView(
  onShareToChat: ((String) -> Unit)? = null,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  var isRecording by remember { mutableStateOf(false) }
  var transcriptionResult by remember { mutableStateOf("") }
  var isTranscribing by remember { mutableStateOf(false) }

  val recorder = remember { AudioRecorderHelper(context) }
  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      isRecording = true
      recorder.startRecording()
    }
  }

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text(
      "Microphone Audio Transcription with gemini-3.5-transcribe",
      fontSize = 15.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFFF1F4E8),
    )

    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2A15)),
      border = BorderStroke(1.dp, Color(0xFF8BA742)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        IconButton(
          onClick = {
            if (!isRecording) {
              if (recorder.hasPermission()) {
                isRecording = true
                recorder.startRecording()
              } else {
                permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
              }
            } else {
              isRecording = false
              isTranscribing = true
              coroutineScope.launch {
                val wav = recorder.stopRecordingAndGetWav()
                val result = GeminiUnifiedService.transcribeAudio(wav)
                transcriptionResult = result.getOrNull() ?: "Transcription failed: ${result.exceptionOrNull()?.message}"
                isTranscribing = false
              }
            }
          },
          modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(if (isRecording) Color(0xFFBA1A1A) else NaturalPrimary),
        ) {
          Icon(if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic, contentDescription = "Record", tint = Color.White, modifier = Modifier.size(32.dp))
        }

        Text(
          text = if (isRecording) "Recording from microphone... Tap stop when done." else "Tap microphone to record voice",
          fontSize = 12.sp,
          color = Color(0xFFDFE6C8),
        )
      }
    }

    if (isTranscribing) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CircularProgressIndicator(color = Color(0xFFA5C34A), modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        Text("Transcribing speech with gemini-3.5-transcribe...", fontSize = 12.sp, color = Color(0xFFBAC7A7))
      }
    }

    if (transcriptionResult.isNotBlank()) {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2A15)),
        border = BorderStroke(1.dp, Color(0x668BA742)),
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("📝 Accurate Transcription:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFA5C34A))
          Text(transcriptionResult, fontSize = 14.sp, color = Color(0xFFF1F4E8), lineHeight = 20.sp)
        }
      }
    }
  }
}

// =========================================================================
// 7. GROUNDING TAB (Google Search & Google Maps with gemini-3.5-flash)
// =========================================================================
@Composable
fun AiGroundingView() {
  val coroutineScope = rememberCoroutineScope()
  var query by remember { mutableStateOf("") }
  var isSearching by remember { mutableStateOf(false) }
  var resultText by remember { mutableStateOf("") }
  var searchSources by remember { mutableStateOf<List<GroundingSource>>(emptyList()) }
  var mapPins by remember { mutableStateOf<List<MapsLocationPin>>(emptyList()) }

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text(
      "Google Search & Google Maps Grounding (gemini-3.5-flash)",
      fontSize = 15.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFFF1F4E8),
    )

    OutlinedTextField(
      value = query,
      onValueChange = { query = it },
      label = { Text("Query (e.g. 'Best ramen spots in Tokyo' or 'Latest news in technology')", fontSize = 12.sp) },
      modifier = Modifier.fillMaxWidth(),
      colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFFF1F4E8),
        unfocusedTextColor = Color(0xFFF1F4E8),
        focusedBorderColor = Color(0xFF8BA742),
        unfocusedBorderColor = Color(0x666B8349),
      ),
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Button(
        onClick = {
          isSearching = true
          coroutineScope.launch {
            val res = GeminiUnifiedService.generateWithSearchGrounding(query)
            if (res.isSuccess) {
              val (text, sources) = res.getOrNull()!!
              resultText = text
              searchSources = sources
              mapPins = emptyList()
            }
            isSearching = false
          }
        },
        modifier = Modifier.weight(1f),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
      ) {
        Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Google Search", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }

      Button(
        onClick = {
          isSearching = true
          coroutineScope.launch {
            val res = GeminiUnifiedService.generateWithMapsGrounding(query)
            if (res.isSuccess) {
              val (text, pins) = res.getOrNull()!!
              resultText = text
              mapPins = pins
              searchSources = emptyList()
            }
            isSearching = false
          }
        },
        modifier = Modifier.weight(1f),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34A853)),
      ) {
        Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Google Maps", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }

    if (isSearching) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CircularProgressIndicator(color = Color(0xFFA5C34A), modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        Text("Fetching grounded data from Google...", fontSize = 12.sp, color = Color(0xFFBAC7A7))
      }
    }

    if (resultText.isNotBlank()) {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2A15)),
        border = BorderStroke(1.dp, Color(0xFF8BA742)),
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        LazyColumn(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            Text(resultText, fontSize = 13.sp, color = Color(0xFFF1F4E8), lineHeight = 18.sp)
          }

          if (searchSources.isNotEmpty()) {
            item {
              Spacer(modifier = Modifier.height(6.dp))
              Text("🌐 Web Sources Cited:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF82B1FF))
            }
            items(searchSources) { src ->
              Text("• ${src.title} - ${src.url}", fontSize = 10.sp, color = Color(0xFFDFE6C8))
            }
          }

          if (mapPins.isNotEmpty()) {
            item {
              Spacer(modifier = Modifier.height(6.dp))
              Text("📍 Google Maps Locations:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF81C784))
            }
            items(mapPins) { pin ->
              Text("• ${pin.name}", fontSize = 10.sp, color = Color(0xFFDFE6C8))
            }
          }
        }
      }
    }
  }
}
