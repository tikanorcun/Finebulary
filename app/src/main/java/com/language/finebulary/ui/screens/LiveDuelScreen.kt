package com.language.finebulary.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.language.finebulary.R
import com.language.finebulary.data.model.LiveDuelRoom
import com.language.finebulary.data.model.WordSnapshot
import com.language.finebulary.ui.viewmodel.HomeViewModel
import com.language.finebulary.util.LiveRoomManager
import com.language.finebulary.util.SoundManager
import com.language.finebulary.util.TtsManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Random

data class LiveQuestion(
    val snapshot: WordSnapshot,
    val options: List<String>,
    val correctAnswer: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveDuelScreen(
    roomCode: String,
    isHost: Boolean,
    viewModel: HomeViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var roomState by remember { mutableStateOf<LiveDuelRoom?>(null) }
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var questions by remember { mutableStateOf<List<LiveQuestion>>(emptyList()) }
    var currentQuestion by remember { mutableStateOf<LiveQuestion?>(null) }

    var myScore by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var isCorrectAnswer by remember { mutableStateOf<Boolean?>(null) }

    val myUid = if (isHost) (roomState?.hostUid ?: "host") else (roomState?.guestUid ?: "guest")

    DisposableEffect(roomCode) {
        onDispose {
            if (!isFinished) {
                LiveRoomManager.abandonRoom(roomCode, myUid)
            }
        }
    }

    LaunchedEffect(roomCode) {
        SoundManager.init()
        TtsManager.init(context)
        LiveRoomManager.listenToRoom(roomCode) { updated ->
            if (updated != null) {
                roomState = updated
                if (questions.isEmpty() && updated.words.isNotEmpty()) {
                    val generated = generateLiveQuestions(updated.words, updated.seed)
                    questions = generated
                    if (generated.isNotEmpty()) {
                        currentQuestion = generated[0]
                    }
                }
            }
        }
    }

    val isOpponentAbandoned = roomState?.status == "ABANDONED" && roomState?.abandonedBy != null && roomState?.abandonedBy != myUid
    val opponentName = if (isHost) (roomState?.guestName ?: "Rakip") else (roomState?.hostName ?: "Host")
    val opponentAvatar = if (isHost) (roomState?.guestAvatar ?: "🦊") else (roomState?.hostAvatar ?: "🦁")
    val opponentScore = if (isHost) (roomState?.guestScore ?: 0) else (roomState?.hostScore ?: 0)
    val myAvatar = if (isHost) (roomState?.hostAvatar ?: "🦁") else (roomState?.guestAvatar ?: "🦊")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = roomState?.courseName ?: stringResource(R.string.live_duel_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        LiveRoomManager.abandonRoom(roomCode, myUid)
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isFinished || isOpponentAbandoned) {
                // Battle Result
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    val isWinner = isOpponentAbandoned || myScore > opponentScore
                    val isTie = !isOpponentAbandoned && myScore == opponentScore

                    Text(
                        text = if (isOpponentAbandoned) "🏆 HÜKMEN ZAFER SENİN!\nRakip düellodan çekildi."
                        else if (isWinner) stringResource(R.string.victory_title)
                        else if (isTie) stringResource(R.string.tie_title)
                        else stringResource(R.string.defeat_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        color = if (isWinner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(24.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(myAvatar, fontSize = 32.sp)
                                Text("Sen", fontWeight = FontWeight.Bold)
                                Text("$myScore Puan", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                            }
                            Text("VS", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(opponentAvatar, fontSize = 32.sp)
                                Text(opponentName, fontWeight = FontWeight.Bold)
                                Text("$opponentScore Puan", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.close), fontWeight = FontWeight.Bold)
                    }
                }
            } else if (currentQuestion != null) {
                val q = currentQuestion!!
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // LIVE REALTIME PROGRESS BAR
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(myAvatar, fontSize = 20.sp)
                                Spacer(Modifier.width(6.dp))
                                Text("Sen: $myScore", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            }

                            Text(stringResource(R.string.live_score_label), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("$opponentName: $opponentScore", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.width(6.dp))
                                Text(opponentAvatar, fontSize = 20.sp)
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = q.snapshot.front,
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center
                                    )
                                    IconButton(onClick = { TtsManager.speak(q.snapshot.front) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen")
                                    }
                                }

                                if (!q.snapshot.example.isNullOrBlank()) {
                                    Text(
                                        text = "\"${q.snapshot.example}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        q.options.forEach { option ->
                            val isSelected = selectedAnswer == option
                            val buttonColor = when {
                                selectedAnswer == null -> ButtonDefaults.buttonColors()
                                option == q.correctAnswer -> ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                isSelected -> ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                else -> ButtonDefaults.buttonColors()
                            }

                            Button(
                                onClick = {
                                    if (selectedAnswer == null) {
                                        selectedAnswer = option
                                        val correct = option == q.correctAnswer
                                        isCorrectAnswer = correct
                                        if (correct) {
                                            myScore++
                                            SoundManager.playSuccess()
                                            LiveRoomManager.updateScore(roomCode, isHost, myScore)
                                        } else {
                                            SoundManager.playError()
                                        }

                                        scope.launch {
                                            delay(600L)
                                            selectedAnswer = null
                                            isCorrectAnswer = null
                                            currentQuestionIndex++
                                            if (currentQuestionIndex < questions.size) {
                                                currentQuestion = questions[currentQuestionIndex]
                                            } else {
                                                isFinished = true
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = MaterialTheme.shapes.medium,
                                colors = buttonColor
                            ) {
                                Text(text = option, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun generateLiveQuestions(words: List<WordSnapshot>, seed: Long): List<LiveQuestion> {
    val random = Random(seed)
    val shuffledWords = words.shuffled(random)
    val allMeanings = words.map { it.backsPacked.split("|").first().trim() }

    return shuffledWords.map { word ->
        val correct = word.backsPacked.split("|").first().trim()
        val wrongOptions = allMeanings
            .filter { it != correct }
            .shuffled(random)
            .take(3)
        val options = (wrongOptions + correct).shuffled(random)
        LiveQuestion(
            snapshot = word,
            options = options,
            correctAnswer = correct
        )
    }
}
