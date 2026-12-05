package com.language.finebulary.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    val context = LocalContext.current
    var liveRoom by remember { mutableStateOf<LiveDuelRoom?>(null) }
    var countdownSeconds by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(roomCode) {
        LiveRoomManager.listenToRoom(roomCode) { updated ->
            liveRoom = updated
        }
    }

    LaunchedEffect(liveRoom?.guestUid) {
        val room = liveRoom
        if (room?.guestUid != null && countdownSeconds == null) {
            countdownSeconds = 3
            while (countdownSeconds!! > 0) {
                delay(1000L)
                countdownSeconds = countdownSeconds!! - 1
            }
            onStartGame(room)
        }
    }

    val qrBitmap = remember(roomCode) {
        QrCodeGenerator.generateQrCodeBitmap("finebulary://join_room?code=$roomCode")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("⚔️ Canlı Düello Lobisi", fontWeight = FontWeight.Bold)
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
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Oda Kodu", style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = roomCode,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap,
                        contentDescription = "QR Code",
                        modifier = Modifier
                            .size(180.dp)
                            .padding(4.dp)
                    )
                }

                if (countdownSeconds != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔥 Rakip Katıldı!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text("Kapışma Başlıyor: $countdownSeconds", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Text("Arkadaşınız bekleniyor... ⏳", style = MaterialTheme.typography.bodyMedium)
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
