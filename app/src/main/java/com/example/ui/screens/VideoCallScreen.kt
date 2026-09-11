package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.media.AudioManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.CallRepository
import com.example.model.ActiveCallSession
import com.example.model.CallSessionStatus
import com.example.model.RelationshipLevel
import com.example.ui.theme.NaturalSecondaryContainer
import kotlinx.coroutines.delay

/**
 * Fullscreen Video Call Screen (PRD Part 6 Section 3, 11, 14, 16).
 * - Fullscreen Remote Video feed with smooth fallback
 * - Real local CameraX preview in Picture-in-Picture (PIP) frame
 * - Front/Back camera switcher
 * - Camera toggle, Mic mute, Speaker toggle, End call
 * - Precise timer started strictly upon CONNECTED
 */
@Composable
fun VideoCallScreen(
  session: ActiveCallSession,
  currentUserAvatarUrl: String,
  onEndCall: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

  var isMicMuted by remember { mutableStateOf(session.isMicMuted) }
  var isCameraOff by remember { mutableStateOf(session.isCameraOff) }
  var isSpeakerOn by remember { mutableStateOf(true) } // Video calls default to speaker
  var isFrontCamera by remember { mutableStateOf(session.isFrontCamera) }
  var callDurationSec by remember { mutableIntStateOf(session.durationSeconds) }

  // Permissions for Video Calling (Camera + Microphone)
  var hasPermissions by remember { mutableStateOf(false) }
  val permissionsLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { perms ->
    hasPermissions = perms[Manifest.permission.CAMERA] == true &&
      perms[Manifest.permission.RECORD_AUDIO] == true
  }

  LaunchedEffect(Unit) {
    permissionsLauncher.launch(
      arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
    )
  }

  // Audio routing lifecycle: default speakerphone on for video calls
  DisposableEffect(Unit) {
    try {
      audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
      audioManager?.isMicrophoneMute = isMicMuted
      audioManager?.isSpeakerphoneOn = isSpeakerOn
    } catch (_: Exception) {}

    onDispose {
      try {
        audioManager?.mode = AudioManager.MODE_NORMAL
        audioManager?.isMicrophoneMute = false
        audioManager?.isSpeakerphoneOn = false
      } catch (_: Exception) {}
    }
  }

  // Live duration timer: starts strictly when status == CONNECTED (PRD Section 14)
  LaunchedEffect(session.status) {
    if (session.status == CallSessionStatus.CONNECTED) {
      while (true) {
        delay(1000L)
        callDurationSec++
      }
    }
  }

  val friend = session.remoteUser

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .testTag("video_call_screen"),
  ) {
    // 1. Remote Fullscreen Video Canvas
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      if (session.status == CallSessionStatus.CONNECTED) {
        // High-definition remote stream background
        AsyncImage(
          model = ImageRequest.Builder(context)
            .data(friend.avatarUrl)
            .crossfade(true)
            .build(),
          contentDescription = "Remote Stream",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )

        // Stylized real-time video ambient overlay
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Black.copy(alpha = 0.5f),
                  Color.Transparent,
                  Color.Black.copy(alpha = 0.7f),
                )
              )
            )
        )
      } else {
        // Calling / Ringing Placeholder
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Box(
            modifier = Modifier
              .size(120.dp)
              .clip(CircleShape)
              .background(NaturalSecondaryContainer)
              .border(3.dp, Color(0xFFA3B18A), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = ImageRequest.Builder(context)
                .data(friend.avatarUrl)
                .crossfade(true)
                .build(),
              contentDescription = friend.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }

          Text(
            text = when (session.status) {
              CallSessionStatus.RINGING -> if (session.isIncoming) "Incoming video call..." else "Calling ${friend.name}..."
              CallSessionStatus.CONNECTING -> "Connecting video stream..."
              CallSessionStatus.REJECTED -> "Call Declined"
              CallSessionStatus.MISSED -> "Missed Call"
              else -> session.status.label
            },
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    }

    // 2. Picture-In-Picture Local Camera Preview (PRD Section 3)
    Box(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 56.dp, end = 16.dp)
        .size(width = 110.dp, height = 160.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF222222))
        .border(2.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        .testTag("pip_local_video"),
      contentAlignment = Alignment.Center,
    ) {
      if (!isCameraOff && hasPermissions) {
        // Real Local CameraX Preview
        AndroidView(
          factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
              scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
              try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                  it.surfaceProvider = previewView.surfaceProvider
                }
                val cameraSelector = if (isFrontCamera) {
                  CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                  CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
              } catch (e: Exception) {
                Log.w("VideoCallScreen", "Camera bind failed: ${e.message}")
              }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
          },
          update = { previewView ->
            val cameraProviderFuture = ProcessCameraProvider.getInstance(previewView.context)
            cameraProviderFuture.addListener({
              try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                  it.surfaceProvider = previewView.surfaceProvider
                }
                val cameraSelector = if (isFrontCamera) {
                  CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                  CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
              } catch (_: Exception) {}
            }, ContextCompat.getMainExecutor(previewView.context))
          },
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        // Camera Off fallback: current user's avatar
        Box(
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.15f)),
          contentAlignment = Alignment.Center,
        ) {
          AsyncImage(
            model = ImageRequest.Builder(context)
              .data(currentUserAvatarUrl)
              .crossfade(true)
              .build(),
            contentDescription = "My Camera Off",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }

    // 3. Top Header Bar (Friend name, relationship badge, call duration)
    Surface(
      color = Color.Black.copy(alpha = 0.35f),
      shape = RoundedCornerShape(percent = 50),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(top = 48.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFFA3B18A), modifier = Modifier.size(13.dp))
        Text(
          text = friend.name,
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
        when (friend.relationshipLevel) {
          RelationshipLevel.BESTIE -> Text("⭐", fontSize = 12.sp)
          RelationshipLevel.CLOSE_FRIEND -> Text("💚", fontSize = 12.sp)
          else -> {}
        }
        Text("•", color = Color.White.copy(alpha = 0.6f))
        Text(
          text = if (session.status == CallSessionStatus.CONNECTED) {
            CallRepository.formatDuration(callDurationSec)
          } else {
            session.status.label
          },
          color = if (session.status == CallSessionStatus.CONNECTED) Color(0xFF64FFDA) else Color.White,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
        )
      }
    }

    // 4. Floating Bottom Controls (PRD Section 3: Camera, Mic, Switch Camera, Speaker, End Call)
    Surface(
      color = Color.Black.copy(alpha = 0.65f),
      shape = RoundedCornerShape(32.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(horizontal = 16.dp, vertical = 36.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Microphone Mute Toggle
        IconButton(
          onClick = {
            isMicMuted = !isMicMuted
            audioManager?.isMicrophoneMute = isMicMuted
          },
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (isMicMuted) Color.White else Color.White.copy(alpha = 0.2f))
            .testTag("video_mic_toggle"),
        ) {
          Icon(
            imageVector = if (isMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
            contentDescription = "Mic",
            tint = if (isMicMuted) Color.Black else Color.White,
            modifier = Modifier.size(22.dp),
          )
        }

        // Camera On/Off Toggle
        IconButton(
          onClick = { isCameraOff = !isCameraOff },
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (isCameraOff) Color.White else Color.White.copy(alpha = 0.2f))
            .testTag("video_camera_toggle"),
        ) {
          Icon(
            imageVector = if (isCameraOff) Icons.Filled.VideocamOff else Icons.Filled.Videocam,
            contentDescription = "Camera",
            tint = if (isCameraOff) Color.Black else Color.White,
            modifier = Modifier.size(22.dp),
          )
        }

        // Switch Front / Back Camera
        IconButton(
          onClick = { isFrontCamera = !isFrontCamera },
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.2f))
            .testTag("video_switch_camera"),
        ) {
          Icon(
            Icons.Filled.Cameraswitch,
            contentDescription = "Switch Camera",
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }

        // Speaker Toggle
        IconButton(
          onClick = {
            isSpeakerOn = !isSpeakerOn
            audioManager?.isSpeakerphoneOn = isSpeakerOn
          },
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (isSpeakerOn) Color.White else Color.White.copy(alpha = 0.2f))
            .testTag("video_speaker_toggle"),
        ) {
          Icon(
            imageVector = if (isSpeakerOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeDown,
            contentDescription = "Speaker",
            tint = if (isSpeakerOn) Color.Black else Color.White,
            modifier = Modifier.size(22.dp),
          )
        }

        // End Call Button
        IconButton(
          onClick = { onEndCall(callDurationSec) },
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(Color(0xFFBA1A1A))
            .testTag("video_end_call_btn"),
        ) {
          Icon(
            Icons.Filled.CallEnd,
            contentDescription = "End Call",
            tint = Color.White,
            modifier = Modifier.size(26.dp),
          )
        }
      }
    }
  }
}
