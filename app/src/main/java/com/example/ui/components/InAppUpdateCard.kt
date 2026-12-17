package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.update.UpdateUiState
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.OutlineSand
import com.example.ui.theme.WarmPaper

@Composable
fun InAppUpdateCard(
    updateState: UpdateUiState,
    onStartUpdate: () -> Unit,
    onCompleteUpdate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDismissed by remember { mutableStateOf(false) }

    val shouldShow = !isDismissed && (
            updateState.isUpdateAvailable ||
            updateState.isDownloading ||
            updateState.isUpdateDownloaded
    )

    AnimatedVisibility(
        visible = shouldShow,
        enter = fadeIn() + slideInVertically(),
        exit = fadeOut() + slideOutVertically(),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(WarmPaper)
                .border(2.dp, HoneyGold, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.SystemUpdate,
                    contentDescription = null,
                    tint = HoneyGold
                )
                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            updateState.isUpdateDownloaded -> "✨ Mise à jour prête !"
                            updateState.isDownloading -> "Téléchargement de la mise à jour..."
                            else -> "🎉 Nouvelle version disponible !"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color(0xFF3E2723)
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = when {
                            updateState.isUpdateDownloaded -> "Le téléchargement est terminé. Redémarrez l'application pour appliquer les nouveautés."
                            updateState.isDownloading -> "Patientez pendant le téléchargement des nouveautés."
                            else -> "Une nouvelle version de La Bible App pour les Enfants est disponible sur le Play Store !"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF5D4037)
                        )
                    )
                }

                if (!updateState.isDownloading && !updateState.isUpdateDownloaded) {
                    IconButton(onClick = { isDismissed = true }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fermer",
                            tint = Color.Gray
                        )
                    }
                }
            }

            if (updateState.isDownloading) {
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { updateState.downloadProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MeadowGreen,
                    trackColor = OutlineSand
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${(updateState.downloadProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.End)
                )
            }

            Spacer(Modifier.height(12.dp))

            when {
                updateState.isUpdateDownloaded -> {
                    Button(
                        onClick = onCompleteUpdate,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Redémarrer et installer", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                updateState.isUpdateAvailable && !updateState.isDownloading -> {
                    Button(
                        onClick = onStartUpdate,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = HoneyGold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Mettre à jour maintenant", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                else -> {}
            }
        }
    }
}
