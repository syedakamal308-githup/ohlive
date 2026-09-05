package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.Room
import com.example.model.User
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface

/**
 * High-precision decorative QR code canvas renderer that renders authentic-looking
 * matrix blocks and standard corner finder patterns.
 */
@Composable
fun StylizedQrCanvas(
  dataSeed: String,
  modifier: Modifier = Modifier,
  tintColor: Color = NaturalPrimary,
) {
  Canvas(modifier = modifier) {
    val canvasSize = size.minDimension
    val gridSize = 21 // Standard Version 1 QR matrix is 21x21
    val cellSize = canvasSize / gridSize

    // Background white canvas
    drawRoundRect(
      color = Color.White,
      cornerRadius = CornerRadius(16f, 16f),
      size = Size(canvasSize, canvasSize),
    )

    fun drawFinderPattern(startX: Int, startY: Int) {
      // Outer 7x7 box
      drawRect(
        color = tintColor,
        topLeft = Offset(startX * cellSize, startY * cellSize),
        size = Size(7 * cellSize, 7 * cellSize),
      )
      // Inner 5x5 white space
      drawRect(
        color = Color.White,
        topLeft = Offset((startX + 1) * cellSize, (startY + 1) * cellSize),
        size = Size(5 * cellSize, 5 * cellSize),
      )
      // Central 3x3 solid box
      drawRect(
        color = tintColor,
        topLeft = Offset((startX + 2) * cellSize, (startY + 2) * cellSize),
        size = Size(3 * cellSize, 3 * cellSize),
      )
    }

    // Draw 3 standard corner finder patterns
    drawFinderPattern(1, 1) // Top-Left
    drawFinderPattern(gridSize - 8, 1) // Top-Right
    drawFinderPattern(1, gridSize - 8) // Bottom-Left

    // Draw deterministic pseudo-random QR data bits from seed string
    val hash = dataSeed.hashCode()
    for (row in 0 until gridSize) {
      for (col in 0 until gridSize) {
        // Skip finder pattern zones
        val inTopLeft = row < 9 && col < 9
        val inTopRight = row < 9 && col >= gridSize - 9
        val inBottomLeft = row >= gridSize - 9 && col < 9
        if (!inTopLeft && !inTopRight && !inBottomLeft) {
          val bit = ((hash * (row * 31 + col * 17) + row * 7 + col * 13) % 7) in listOf(0, 2, 4)
          if (bit) {
            drawRect(
              color = tintColor,
              topLeft = Offset(col * cellSize, row * cellSize),
              size = Size(cellSize * 0.92f, cellSize * 0.92f),
            )
          }
        }
      }
    }
  }
}

/**
 * QR / Barcode Scanner Modal with camera viewfinder overlay and scan beam.
 */
@Composable
fun QrScannerDialog(
  onDismiss: () -> Unit,
  onScanResult: (String) -> Unit,
  title: String = "Scan QR Code",
  subtitle: String = "Align QR code inside the frame to join room or add friend",
) {
  var isFlashOn by remember { mutableStateOf(false) }
  val infiniteTransition = rememberInfiniteTransition(label = "scan_beam")
  val scanPosition by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1800, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "scan_beam_anim",
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.92f))
        .padding(24.dp),
    ) {
      // Top Bar Controls
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.TopCenter)
          .padding(top = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier
            .size(44.dp)
            .background(Color.White.copy(alpha = 0.2f), CircleShape)
            .testTag("qr_scanner_close_button"),
        ) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
        }

        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = Color.White,
          ),
        )

        IconButton(
          onClick = { isFlashOn = !isFlashOn },
          modifier = Modifier
            .size(44.dp)
            .background(
              if (isFlashOn) NaturalPrimary else Color.White.copy(alpha = 0.2f),
              CircleShape,
            )
            .testTag("qr_scanner_flash_button"),
        ) {
          Icon(
            imageVector = if (isFlashOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
            contentDescription = "Flashlight",
            tint = Color.White,
          )
        }
      }

      // Scanner Viewfinder
      Column(
        modifier = Modifier
          .align(Alignment.Center)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        Box(
          modifier = Modifier
            .size(260.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1E2318))
            .border(2.dp, NaturalPrimary, RoundedCornerShape(24.dp)),
          contentAlignment = Alignment.Center,
        ) {
          // Scanner Reticle & Simulated Camera View
          Canvas(modifier = Modifier.fillMaxSize()) {
            val cornerLen = 36.dp.toPx()
            val strokeW = 4.dp.toPx()
            val cornerRadius = 24.dp.toPx()

            // 4 Reticle Corners
            // Top-Left
            drawLine(NaturalPrimary, Offset(16f, 16f), Offset(16f + cornerLen, 16f), strokeW)
            drawLine(NaturalPrimary, Offset(16f, 16f), Offset(16f, 16f + cornerLen), strokeW)
            // Top-Right
            drawLine(NaturalPrimary, Offset(size.width - 16f, 16f), Offset(size.width - 16f - cornerLen, 16f), strokeW)
            drawLine(NaturalPrimary, Offset(size.width - 16f, 16f), Offset(size.width - 16f, 16f + cornerLen), strokeW)
            // Bottom-Left
            drawLine(NaturalPrimary, Offset(16f, size.height - 16f), Offset(16f + cornerLen, size.height - 16f), strokeW)
            drawLine(NaturalPrimary, Offset(16f, size.height - 16f), Offset(16f, size.height - 16f - cornerLen), strokeW)
            // Bottom-Right
            drawLine(NaturalPrimary, Offset(size.width - 16f, size.height - 16f), Offset(size.width - 16f - cornerLen, size.height - 16f), strokeW)
            drawLine(NaturalPrimary, Offset(size.width - 16f, size.height - 16f), Offset(size.width - 16f, size.height - 16f - cornerLen), strokeW)

            // Scanning Laser Line
            val laserY = size.height * scanPosition
            drawLine(
              color = Color(0xFF90BE6D),
              start = Offset(24f, laserY),
              end = Offset(size.width - 24f, laserY),
              strokeWidth = 3.dp.toPx(),
            )
          }

          Icon(
            imageVector = Icons.Filled.QrCode,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.15f),
            modifier = Modifier.size(120.dp),
          )
        }

        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium.copy(
            color = Color.White.copy(alpha = 0.8f),
          ),
          modifier = Modifier.padding(horizontal = 24.dp),
        )

        // Quick Simulated Scan Actions for Demo & Testing
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "QUICK SIMULATION TARGETS",
            style = MaterialTheme.typography.labelSmall.copy(
              color = Color.White.copy(alpha = 0.6f),
              letterSpacing = 1.sp,
              fontWeight = FontWeight.Bold,
            ),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = { onScanResult("olive_room_482913") },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = Color.White.copy(alpha = 0.15f),
                contentColor = Color.White,
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("scan_sample_room_button"),
            ) {
              Text("Room #482913", fontSize = 12.sp)
            }

            Button(
              onClick = { onScanResult("olive_friend_sarah") },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = Color.White.copy(alpha = 0.15f),
                contentColor = Color.White,
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("scan_sample_friend_button"),
            ) {
              Text("Friend Sarah", fontSize = 12.sp)
            }
          }
        }
      }
    }
  }
}

/**
 * User's Personal QR Code Dialog (PRD Section 3 & 11)
 */
@Composable
fun MyQrCodeDialog(
  user: User,
  onDismiss: () -> Unit,
  onShare: () -> Unit = {},
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = Color.White,
    title = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "My Personal QR Code",
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = "Friends can scan this to add you instantly",
          style = MaterialTheme.typography.bodySmall.copy(
            color = NaturalOnSurfaceVariant,
          ),
        )
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Stylized QR Card
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = NaturalSecondaryContainer,
          border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
          shadowElevation = 2.dp,
          modifier = Modifier.padding(8.dp),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            StylizedQrCanvas(
              dataSeed = user.qrToken,
              modifier = Modifier.size(190.dp),
            )

            Text(
              text = "${user.name} (${user.username})",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              ),
            )
            Text(
              text = "Unique ID: ${user.qrToken}",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                color = NaturalOnSurfaceVariant,
              ),
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onShare,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaturalPrimary,
          contentColor = NaturalOnPrimary,
        ),
        modifier = Modifier.testTag("share_qr_button"),
      ) {
        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Share QR Code", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(percent = 50),
      ) {
        Text("Close", color = NaturalPrimary)
      }
    },
  )
}

/**
 * Room 6-digit Secret Code & QR Invitation Dialog (PRD Section 3 & 4)
 */
@Composable
fun RoomQrCodeDialog(
  room: Room,
  onDismiss: () -> Unit,
  onRegenerateCode: () -> Unit,
  onToggleDisableCode: () -> Unit,
  onCopyCode: (String) -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = Color.White,
    title = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = room.title,
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = "Secret 6-Digit Room Code & QR Invite",
          style = MaterialTheme.typography.bodySmall.copy(
            color = NaturalOnSurfaceVariant,
          ),
        )
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // 6-Digit Secret Room Code Banner
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = NaturalPrimaryContainer,
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onCopyCode(room.secretCode) }
            .testTag("copy_room_code_banner"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "ROOM SECRET CODE",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.1.sp,
                  color = NaturalPrimary,
                ),
              )
              Text(
                text = if (room.isCodeDisabled) "DISABLED" else room.secretCode,
                style = MaterialTheme.typography.headlineMedium.copy(
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  letterSpacing = 4.sp,
                  color = if (room.isCodeDisabled) Color.Red else NaturalPrimary,
                ),
              )
            }

            IconButton(onClick = { onCopyCode(room.secretCode) }) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy Code",
                tint = NaturalPrimary,
              )
            }
          }
        }

        // Room QR Code Canvas
        StylizedQrCanvas(
          dataSeed = room.qrToken,
          modifier = Modifier.size(170.dp),
        )

        Text(
          text = "Scan with any OLIVE app to confirm and join",
          style = MaterialTheme.typography.bodySmall.copy(
            color = NaturalOnSurfaceVariant,
            fontSize = 11.sp,
          ),
        )

        // Security controls: Regenerate & Revoke/Disable
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onRegenerateCode,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("regenerate_room_code_button"),
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Regenerate", fontSize = 11.sp, color = NaturalPrimary)
          }

          OutlinedButton(
            onClick = onToggleDisableCode,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("toggle_room_code_button"),
          ) {
            Text(
              text = if (room.isCodeDisabled) "Enable Code" else "Disable Code",
              fontSize = 11.sp,
              color = if (room.isCodeDisabled) NaturalPrimary else Color(0xFFBA1A1A),
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaturalPrimary,
          contentColor = NaturalOnPrimary,
        ),
      ) {
        Text("Done", fontWeight = FontWeight.Bold)
      }
    },
  )
}
