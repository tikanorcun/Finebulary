package com.language.finebulary.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.language.finebulary.R
import com.language.finebulary.data.model.Course
import com.language.finebulary.data.model.Word
import com.language.finebulary.ui.components.EmptyStateView
import com.language.finebulary.ui.viewmodel.HomeViewModel
import com.language.finebulary.ui.viewmodel.QuestionType
import com.language.finebulary.ui.viewmodel.StudyMode
import com.language.finebulary.util.TtsManager
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailsScreen(
    course: Course,
    viewModel: HomeViewModel,
    onReviewClick: (String, String) -> Unit,
    onStartDuel: () -> Unit,
    onAddClick: (() -> Unit)? = null,
    onBack: () -> Unit,
    onStartLiveDuel: ((roomCode: String, isHost: Boolean) -> Unit)? = null
) {
    val words by viewModel.getWordsForCourse(course.id).collectAsState(initial = emptyList())
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userNickname by viewModel.userNickname.collectAsState()
    val userAvatar by viewModel.userAvatar.collectAsState()
    val userUid by viewModel.userUid.collectAsState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showProfileSetupDialog by remember { mutableStateOf(false) }

    var selectedWordForDetails by remember { mutableStateOf<Word?>(null) }
    var wordToEdit by remember { mutableStateOf<Word?>(null) }
    var showReviewConfig by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showMicroStoryDialog by remember { mutableStateOf(false) }
    var showMoveDialog by remember { mutableStateOf(false) }
    var showChallengeDialog by remember { mutableStateOf(false) }
    var showPublishDialog by remember { mutableStateOf(false) }
    var showLiveLobbyDialog by remember { mutableStateOf(false) }
    var activeLiveRoomCode by remember { mutableStateOf<String?>(null) }
    var isHostLobby by remember { mutableStateOf(true) }
    var showJoinRoomDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var qrBitmapState by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    var wordsToMove by remember { mutableStateOf<List<Word>>(emptyList()) }
    val reviewState by viewModel.selectedWordReviewState.collectAsState()
    
    // Pagination State
    var currentPage by remember { mutableIntStateOf(0) }
    val pageSize = 20

    // Search State
    var searchQuery by remember { mutableStateOf("") }
    
    // Reset page on search
    LaunchedEffect(searchQuery) {
        currentPage = 0
    }

    val allFilteredWords = words.filter { 
        it.front.contains(searchQuery, ignoreCase = true) || 
        it.backsPacked.contains(searchQuery, ignoreCase = true) 
    }
    
    val totalPages = if (allFilteredWords.isEmpty()) 0 else ((allFilteredWords.size + pageSize - 1) / pageSize)
    val startIndex = currentPage * pageSize
    val endIndex = minOf(startIndex + pageSize, allFilteredWords.size)
    val pagedWords = if (allFilteredWords.isNotEmpty()) allFilteredWords.subList(startIndex, endIndex) else emptyList()

    // Selection State
    var selectedWordIds by remember { mutableStateOf(setOf<Long>()) }
    val isSelectionMode = selectedWordIds.isNotEmpty()

    if (selectedWordForDetails != null) {
        WordDetailsBottomSheet(
            word = selectedWordForDetails!!,
            reviewState = reviewState,
            onEdit = {
                wordToEdit = selectedWordForDetails
                selectedWordForDetails = null
            },
            onMove = {
                wordsToMove = listOf(selectedWordForDetails!!)
                showMoveDialog = true
                selectedWordForDetails = null
            },
            onDismiss = {
                selectedWordForDetails = null
                viewModel.clearSelectedWord()
            }
        )
    }

    if (wordToEdit != null) {
        EditWordDialog(
            word = wordToEdit!!,
            onDismiss = { wordToEdit = null },
            onConfirm = { updatedWord ->
                viewModel.updateWord(updatedWord)
                wordToEdit = null
            }
        )
    }

    if (showMicroStoryDialog) {
        val microStory by viewModel.microStoryState.collectAsState()
        val isGenerating by viewModel.isGeneratingStory.collectAsState()

        AlertDialog(
            onDismissRequest = {
                showMicroStoryDialog = false
                viewModel.clearMicroStoryState()
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ai_micro_story_title), fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isGenerating) {
                        Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator()
                                Text(stringResource(R.string.ai_micro_story_generating), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else if (!microStory.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = microStory!!,
                                style = MaterialTheme.typography.bodyLarge,
                                lineHeight = 24.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showMicroStoryDialog = false
                    viewModel.clearMicroStoryState()
                }) {
                    Text("Kapat")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Surface(
                color = if (isSelectionMode) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSelectionMode) {
                        IconButton(onClick = { selectedWordIds = emptySet() }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear_selection))
                        }
                        Text(
                            text = stringResource(R.string.selected_count, selectedWordIds.size),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f).padding(start = 12.dp)
                        )
                        IconButton(onClick = {
                            val selectedWordsList = words.filter { it.id in selectedWordIds }.map { it.front }
                            if (selectedWordsList.isNotEmpty()) {
                                viewModel.generateMicroStory(selectedWordsList, course.targetLanguageCode, course.nativeLanguageCode)
                                showMicroStoryDialog = true
                            }
                        }) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI Hikaye Üret", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = {
                            val selectedList = words.filter { it.id in selectedWordIds }
                            if (selectedList.isNotEmpty()) {
                                wordsToMove = selectedList
                                showMoveDialog = true
                            }
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.DriveFileMove,
                                contentDescription = stringResource(R.string.move_to_folder),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = {
                            if (selectedWordIds.size == words.size) {
                                selectedWordIds = emptySet()
                            } else {
                                selectedWordIds = words.map { it.id }.toSet()
                            }
                        }) {
                            Icon(
                                imageVector = if (selectedWordIds.size == words.size) Icons.Default.CloseFullscreen else Icons.Default.SelectAll,
                                contentDescription = if (selectedWordIds.size == words.size) stringResource(R.string.deselect_all) else stringResource(R.string.select_all)
                            )
                        }
                        IconButton(onClick = {
                            val wordsToDelete = words.filter { it.id in selectedWordIds }
                            viewModel.deleteWordsBatch(wordsToDelete)
                            selectedWordIds = emptySet()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.go_back))
                        }
                        Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = course.name, 
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            ) 
                        }
                        
                        Box {
                            IconButton(onClick = { showMoreMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "More options")
                            }
                            DropdownMenu(
                                expanded = showMoreMenu,
                                onDismissRequest = { showMoreMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.share_course)) },
                                    leadingIcon = { Icon(Icons.Default.Share, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        val json = com.language.finebulary.util.BackupManager.createBackupJson(
                                            courses = listOf(course),
                                            words = words
                                        )
                                        val file = java.io.File(context.cacheDir, "${course.name.replace(" ", "_")}_course.finebulary")
                                        file.writeText(json)
                                        val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/json"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Kursu Paylaş"))
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.start_coop_duel)) },
                                    leadingIcon = { Icon(Icons.Default.SportsEsports, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        showChallengeDialog = true
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.publish_to_community)) },
                                    leadingIcon = { Icon(Icons.Default.Public, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        showPublishDialog = true
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.restart_progress)) },
                                    leadingIcon = { Icon(Icons.Default.Refresh, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        viewModel.restartCourse(course.id)
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        showMoreMenu = false
                                        showDeleteConfirm = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (!isSelectionMode) {
                Column(horizontalAlignment = Alignment.End) {
                    if (onAddClick != null) {
                        SmallFloatingActionButton(
                            onClick = onAddClick,
                            modifier = Modifier.padding(bottom = 8.dp),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.quick_add_word))
                        }
                    }
                    if (words.isNotEmpty()) {
                        ExtendedFloatingActionButton(
                            onClick = { showReviewConfig = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                            text = { Text(stringResource(R.string.start_review), fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (totalPages > 1) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 4.dp,
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .navigationBarsPadding(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { if (currentPage > 0) currentPage-- },
                            enabled = currentPage > 0
                        ) {
                            Icon(Icons.Default.ChevronLeft, null)
                            Text(stringResource(R.string.previous))
                        }

                        Text(
                            text = stringResource(R.string.page_info, currentPage + 1, totalPages),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        TextButton(
                            onClick = { if (currentPage < totalPages - 1) currentPage++ },
                            enabled = currentPage < totalPages - 1
                        ) {
                            Text(stringResource(R.string.next))
                            Icon(Icons.Default.ChevronRight, null)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (!course.isPersonal) {
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text(stringResource(R.string.words_tab), fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = {
                            if (userNickname.isBlank()) {
                                showProfileSetupDialog = true
                            }
                            selectedTabIndex = 1
                        },
                        text = { Text(stringResource(R.string.leaderboard_tab), fontWeight = FontWeight.Bold) }
                    )
                }
            }

            if (!course.isPersonal && selectedTabIndex == 1) {
                CourseLeaderboardView(
                    courseName = course.name,
                    currentUserUid = userUid,
                    currentUserNickname = userNickname,
                    currentUserAvatar = userAvatar,
                    userXp = words.size * 25 + 150,
                    onChangeProfile = { showProfileSetupDialog = true }
                )
            } else {
                if (words.isNotEmpty()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text(stringResource(R.string.search_words)) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, null)
                            }
                        }
                    },
                    shape = MaterialTheme.shapes.small,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            if (pagedWords.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                    EmptyStateView(
                        icon = if (searchQuery.isEmpty()) Icons.Default.Description else Icons.Default.SearchOff,
                        title = if (searchQuery.isEmpty()) stringResource(R.string.no_words) else stringResource(R.string.no_matches),
                        description = if (searchQuery.isEmpty()) "Tap the + button to add your first word." else "Try adjusting your search query."
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(pagedWords, key = { it.id }) { word ->
                        val isSelected = selectedWordIds.contains(word.id)
                        
                        WordRowItem(
                            word = word,
                            isSelected = isSelected,
                            isSelectionMode = isSelectionMode,
                            onToggleSelection = {
                                selectedWordIds = if (isSelected) selectedWordIds - word.id else selectedWordIds + word.id
                            },
                            onClick = {
                                if (isSelectionMode) {
                                    selectedWordIds = if (isSelected) selectedWordIds - word.id else selectedWordIds + word.id
                                } else {
                                    selectedWordForDetails = word
                                    viewModel.fetchReviewState(word.id)
                                }
                            }
                        )
                    }
                }
            }
            }
        }
    }

    if (showProfileSetupDialog) {
        com.language.finebulary.ui.components.UserProfileDialog(
            initialNickname = userNickname,
            initialAvatar = userAvatar,
            onSave = { nickname, avatar ->
                viewModel.saveUserProfile(nickname, avatar)
                showProfileSetupDialog = false
            },
            onDismiss = { showProfileSetupDialog = false }
        )
    }

    if (showPublishDialog) {
        com.language.finebulary.ui.components.PublishCommunityCourseDialog(
            courseName = course.name,
            defaultCreatorName = userNickname,
            onPublish = { description, iconEmoji, creatorName ->
                com.language.finebulary.util.LeaderboardManager.publishCourseToCommunity(
                    courseName = course.name,
                    description = description,
                    iconEmoji = iconEmoji,
                    creatorName = creatorName,
                    words = words
                ) { success ->
                    if (success) {
                        Toast.makeText(context, "Klasörünüz Firebase sunucusuna gönderildi! Onaylandıktan sonra 'Topluluk' alanında yayınlanacaktır. ⏳", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Firebase yükleme hatası! Lütfen Firebase Konsolunda Firestore Database Kurallarınızı (Rules) kontrol edin.", Toast.LENGTH_LONG).show()
                    }
                }
                showPublishDialog = false
            },
            onDismiss = { showPublishDialog = false }
        )
    }
    
    if (showReviewConfig) {
        LaunchedEffect(Unit) {
            showReviewConfig = false
            onReviewClick(StudyMode.WORD.name, "MULTIPLE_CHOICE,SPELLING,PRONUNCIATION,WRITING,MATCHING")
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = MaterialTheme.shapes.large,
            title = { Text(stringResource(R.string.delete_course_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.delete_course_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCourse(course)
                        showDeleteConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showMoveDialog && wordsToMove.isNotEmpty()) {
        MoveWordsDialog(
            wordsToMove = wordsToMove,
            currentCourseId = course.id,
            viewModel = viewModel,
            onDismiss = {
                showMoveDialog = false
                wordsToMove = emptyList()
            },
            onConfirm = { targetCourse ->
                val countMoved = wordsToMove.size
                val targetName = targetCourse.name
                viewModel.moveWordsToCourse(wordsToMove, targetCourse.id)
                showMoveDialog = false
                wordsToMove = emptyList()
                selectedWordIds = emptySet()
                Toast.makeText(
                    context,
                    context.getString(R.string.words_moved_success, countMoved, targetName),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    if (showChallengeDialog) {
        AlertDialog(
            onDismissRequest = { showChallengeDialog = false },
            shape = MaterialTheme.shapes.large,
            title = { Text(stringResource(R.string.challenge_packet_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Bu klasörün dondurulmuş kelime paketi ile arkadaşına meydan oku!",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Button(
                        onClick = {
                            showChallengeDialog = false
                            scope.launch {
                                val packet = com.language.finebulary.util.DuelChallengeManager.createPacket(course.name, words)
                                val urlData = com.language.finebulary.util.DuelChallengeManager.encodePacketToUrlData(packet)
                                val longUrl = "https://tikanorcun.github.io/Finebulary/?data=$urlData"
                                val shortUrl = com.language.finebulary.util.DuelChallengeManager.shortenUrl(longUrl)
                                val shareMsg = "⚔️ Finebulary '${course.name}' Düellosuna davet edildin!\nDoğrudan katılmak için tıkla: $shortUrl"

                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, shareMsg)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.challenge_share_title)))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.share_duel_link))
                    }

                    OutlinedButton(
                        onClick = {
                            showChallengeDialog = false
                            val packet = com.language.finebulary.util.DuelChallengeManager.createPacket(course.name, words)
                            val urlData = com.language.finebulary.util.DuelChallengeManager.encodePacketToUrlData(packet)
                            val challengeUrl = "finebulary://duel?data=$urlData"
                            qrBitmapState = com.language.finebulary.util.QrCodeGenerator.generateQrCodeBitmap(challengeUrl)
                            showQrDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.QrCode, null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.share_duel_qr))
                    }

                    ElevatedButton(
                        onClick = {
                            showChallengeDialog = false
                            val creatorName = if (userNickname.isBlank()) "Host" else userNickname
                            val avatar = if (userAvatar.isBlank()) "🦁" else userAvatar
                            com.language.finebulary.util.LiveRoomManager.createRoom(
                                courseName = course.name,
                                words = words,
                                hostName = creatorName,
                                hostAvatar = avatar,
                                hostUid = userUid
                            ) { createdRoomCode ->
                                if (createdRoomCode != null) {
                                    activeLiveRoomCode = createdRoomCode
                                    showLiveLobbyDialog = true
                                } else {
                                    Toast.makeText(context, context.getString(R.string.room_created_error), Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.SportsEsports, null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.create_live_room))
                    }

                    OutlinedButton(
                        onClick = {
                            showChallengeDialog = false
                            showJoinRoomDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.VpnKey, null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.join_live_room))
                    }

                    TextButton(
                        onClick = {
                            showChallengeDialog = false
                            onStartDuel()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.play_solo))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChallengeDialog = false }) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }

    if (showQrDialog && qrBitmapState != null) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            shape = MaterialTheme.shapes.large,
            title = { Text(stringResource(R.string.share_duel_qr), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Arkadaşın bu QR kodu Finebulary ile taratarak anında aynı düelloya girebilir!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    androidx.compose.foundation.Image(
                        bitmap = qrBitmapState!!,
                        contentDescription = "QR Code",
                        modifier = Modifier
                            .size(240.dp)
                            .padding(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showQrDialog = false }) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }

    if (showLiveLobbyDialog && activeLiveRoomCode != null) {
        com.language.finebulary.ui.components.LiveLobbyDialog(
            roomCode = activeLiveRoomCode!!,
            isHost = isHostLobby,
            onStartGame = { room ->
                showLiveLobbyDialog = false
                if (onStartLiveDuel != null) {
                    onStartLiveDuel(room.roomCode, isHostLobby)
                }
            },
            onDismiss = { showLiveLobbyDialog = false }
        )
    }

    if (showJoinRoomDialog) {
        var roomCodeInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJoinRoomDialog = false },
            title = { Text("🔑 Canlı Odaya Katıl", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Arkadaşınızın verdiği 4 haneli Oda Kodunu girin:")
                    OutlinedTextField(
                        value = roomCodeInput,
                        onValueChange = { roomCodeInput = it.take(6) },
                        label = { Text("Oda Kodu (Ör: 4829)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (roomCodeInput.isNotBlank()) {
                            val guestName = if (userNickname.isBlank()) "Guest" else userNickname
                            val guestAvatar = if (userAvatar.isBlank()) "🦊" else userAvatar
                            com.language.finebulary.util.LiveRoomManager.joinRoom(
                                roomCode = roomCodeInput,
                                guestName = guestName,
                                guestAvatar = guestAvatar,
                                guestUid = userUid
                            ) { success ->
                                if (success) {
                                    showJoinRoomDialog = false
                                    activeLiveRoomCode = roomCodeInput
                                    isHostLobby = false
                                    showLiveLobbyDialog = true
                                } else {
                                    Toast.makeText(context, "Geçersiz veya kapalı Oda Kodu!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    enabled = roomCodeInput.isNotBlank()
                ) {
                    Text("Odaya Katıl")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJoinRoomDialog = false }) { Text("İptal") }
            }
        )
    }
}

@Composable
fun WordRowItem(
    word: Word,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onToggleSelection: () -> Unit,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { onToggleSelection() },
                    onTap = { onClick() }
                )
            },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelection() },
                    modifier = Modifier.padding(end = 8.dp)
                )
            } else if (!word.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = word.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(MaterialTheme.shapes.small),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = word.front,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = word.backsPacked.replace("|", ", "),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (!word.definition.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = word.definition,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            if (!isSelectionMode) {
                IconButton(
                    onClick = { TtsManager.speak(word.front) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Pronounce",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CourseLeaderboardView(
    courseName: String,
    currentUserUid: String,
    currentUserNickname: String,
    currentUserAvatar: String,
    userXp: Int,
    onChangeProfile: () -> Unit
) {
    val entries = remember(courseName, currentUserUid, currentUserNickname, currentUserAvatar, userXp) {
        com.language.finebulary.util.LeaderboardManager.getCourseLeaderboard(
            globalId = courseName,
            currentUserUid = currentUserUid,
            currentUserNickname = currentUserNickname,
            currentUserAvatar = currentUserAvatar,
            userXp = userXp
        )
    }

    val top3 = entries.take(3)
    val rest = if (entries.size > 3) entries.subList(3, entries.size) else emptyList()
    val userEntry = entries.find { it.userUid == currentUserUid }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Change profile bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = if (currentUserAvatar.isBlank()) "🦁" else currentUserAvatar, fontSize = 24.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (currentUserNickname.isBlank()) "Kullanıcı" else currentUserNickname,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = onChangeProfile) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.edit_profile))
            }
        }

        // Podium for Top 3
        if (top3.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // 2nd Place (Silver)
                    if (top3.size > 1) {
                        PodiumColumn(entry = top3[1], crownEmoji = "🥈", color = Color(0xFFC0C0C0), height = 90.dp)
                    }
                    // 1st Place (Gold)
                    PodiumColumn(entry = top3[0], crownEmoji = "🥇", color = Color(0xFFFFD700), height = 110.dp)
                    // 3rd Place (Bronze)
                    if (top3.size > 2) {
                        PodiumColumn(entry = top3[2], crownEmoji = "🥉", color = Color(0xFFCD7F32), height = 80.dp)
                    }
                }
            }
        }

        // Ranks 4+
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(rest) { entry ->
                val isMe = entry.userUid == currentUserUid
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isMe) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "#${entry.rank}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(36.dp)
                            )
                            Text(text = entry.avatar, fontSize = 22.sp)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = entry.displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isMe) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${entry.pointsXP} XP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // Pinned Bottom User Rank Bar
        if (userEntry != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = userEntry.avatar, fontSize = 24.sp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.your_rank_fmt, userEntry.rank, userEntry.pointsXP),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (userEntry.rank > 1) {
                                val aheadEntry = entries.getOrNull(userEntry.rank - 2)
                                if (aheadEntry != null) {
                                    val diff = aheadEntry.pointsXP - userEntry.pointsXP + 10
                                    Text(
                                        text = stringResource(R.string.xp_diff_fmt, userEntry.rank - 1, diff),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}

@Composable
fun PodiumColumn(entry: com.language.finebulary.data.model.LeaderboardEntry, crownEmoji: String, color: Color, height: androidx.compose.ui.unit.Dp) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(text = crownEmoji, fontSize = 24.sp)
        Text(text = entry.avatar, fontSize = 28.sp)
        Text(
            text = entry.displayName.take(10),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = "${entry.pointsXP} XP",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(4.dp))
        Surface(
            modifier = Modifier
                .width(60.dp)
                .height(height),
            color = color.copy(alpha = 0.8f),
            shape = MaterialTheme.shapes.small
        ) {}
    }
}
