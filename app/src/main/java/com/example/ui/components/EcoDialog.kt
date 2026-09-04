package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.OliveOnPrimary
import com.example.ui.theme.OliveOnSurfaceVariant
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.OliveSurfaceContainerLowest

@Composable
fun EcoDialog(
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = OliveSurfaceContainerLowest,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Eco,
          contentDescription = null,
          tint = OlivePrimary,
          modifier = Modifier.size(26.dp),
        )
        Text(
          text = "The OLIVE Philosophy",
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            color = OlivePrimary,
          ),
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Olive is designed as a calm, organic sanctuary for human connection.",
          style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.SemiBold,
            color = OlivePrimary,
          ),
        )
        Text(
          text = "No doomscrolling, no algorithm-driven anger. Just genuine real-time audio lounges, respectful conversation, and global besties across cultures.",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = OliveOnSurfaceVariant,
          ),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = OlivePrimary,
          contentColor = OliveOnPrimary,
        ),
      ) {
        Text("Got it", fontWeight = FontWeight.Bold)
      }
    },
  )
}
