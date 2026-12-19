package com.language.finebulary.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.language.finebulary.R
import com.language.finebulary.data.model.LiveDuelRoom
import com.language.finebulary.util.LiveRoomManager
import com.language.finebulary.util.QrCodeGenerator
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveLobbyDialog(
    roomCode: String,
    isHost: Boolean,
    onStartGame: (LiveDuelRoom) -> Unit,
    onDismiss: () -> Unit
) {
    var liveRoom by remember { mutableStateOf<LiveDuelRoom?>(null) }
    var countdownSeconds by remember { mutableStateOf<Int?>(null) }
    var isCountingDown by remember { mutableStateOf(false) }

    LaunchedEffect(roomCode) {
        LiveRoomManager.listenToRoom(roomCode) { updated ->
            liveRoom = updated
            if (updated != null) {
                val bothReady = updated.hostReady && updated.guestReady
                if ((updated.status == "COUNTDOWN" || bothReady) && !isCountingDown) {
                    isCountingDown = true
                }
            }
        }
    }

    LaunchedEffect(isCountingDown) {
        if (isCountingDown && countdownSeconds == null) {
            countdownSeconds = 3
            while (countdownSeconds!! > 0) {
                delay(1000L)
                countdownSeconds = countdownSeconds!! - 1
            }
            liveRoom?.let { room ->
                onStartGame(room)
            }
        }
    }

    val qrBitmap = remember(roomCode) {
        QrCodeGenerator.generateQrCodeBitmap("finebulary://join_room?code=$roomCode")
    }

    val isMyReady = if (isHost) (liveRoom?.hostReady == true) else (liveRoom?.guestReady == true)
    val hasGuest = liveRoom?.guestUid != null

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.live_lobby_title), fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(R.string.room_code_label), style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = roomCode,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Players Status Cards (Host vs Guest)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Host Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = if (liveRoom?.hostReady == true) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(liveRoom?.hostAvatar ?: "🦁", fontSize = 28.sp)
                            Text(liveRoom?.hostName ?: "Host", fontWeight = FontWeight.Bold, maxLines = 1)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (liveRoom?.hostReady == true) "✅ HAZIR" else "⏳ Bekliyor",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (liveRoom?.hostReady == true) Color(0xFF2E7D32) else MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Guest Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = if (liveRoom?.guestReady == true) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(liveRoom?.guestAvatar ?: "🦊", fontSize = 28.sp)
                            Text(if (hasGuest) (liveRoom?.guestName ?: "Guest") else "Bekleniyor...", fontWeight = FontWeight.Bold, maxLines = 1)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (!hasGuest) "⏳ Katılmadı" else if (liveRoom?.guestReady == true) "✅ HAZIR" else "⏳ Bekliyor",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (liveRoom?.guestReady == true) Color(0xFF2E7D32) else MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (countdownSeconds != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.opponent_joined), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.battle_starts_fmt, countdownSeconds!!), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    }
                } else if (!hasGuest && qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap,
                        contentDescription = "QR Code",
                        modifier = Modifier
                            .size(160.dp)
                            .padding(4.dp)
                    )
                }

                // Ready Button
                if (countdownSeconds == null) {
                    Button(
                        onClick = {
                            LiveRoomManager.setPlayerReady(roomCode, isHost, !isMyReady)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = hasGuest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isMyReady) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        if (isMyReady) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("✅ Hazırsın! (Bekleniyor)", fontWeight = FontWeight.Bold)
                        } else {
                            Text("👍 Hazırım!", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
