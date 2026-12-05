package com.language.finebulary.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import com.language.finebulary.R
import com.language.finebulary.data.pref.AppThemeColor
import com.language.finebulary.data.pref.FolderViewStyle
import com.language.finebulary.data.pref.ThemeMode
import com.language.finebulary.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: HomeViewModel,
    onNavigateToApiKeys: () -> Unit,
    onNavigateToDangerZone: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    val appLanguage by viewModel.appLanguage.collectAsState()
    val autoCloudBackup by viewModel.autoCloudBackup.collectAsState()

    val soundEnabled by viewModel.soundEnabled.collectAsState()
    val hapticEnabled by viewModel.hapticEnabled.collectAsState()

    val remindersEnabled by viewModel.remindersEnabled.collectAsState()
    val startHour by viewModel.reminderStartHour.collectAsState()
    val endHour by viewModel.reminderEndHour.collectAsState()
    val dailyNotificationCount by viewModel.dailyNotificationCount.collectAsState()
    val reminderCourseIds by viewModel.reminderCourseIds.collectAsState()
    val personalFolders by viewModel.personalFolders.collectAsState()
    val themeColor by viewModel.appThemeColor.collectAsState()
    val currentTheme by viewModel.themeMode.collectAsState()
    val folderViewStyle by viewModel.folderViewStyle.collectAsState()

    // SRS & Learning
    val dailyGoal by viewModel.dailyGoal.collectAsState()
    val srsMaxDailyCap by viewModel.srsMaxDailyCap.collectAsState()
    val srsPrioritizeWeakWords by viewModel.srsPrioritizeWeakWords.collectAsState()
    val ttsSpeedRate by viewModel.ttsSpeedRate.collectAsState()

    // Statistics
    val coursesWithCount by viewModel.allCoursesWithCount.collectAsState(initial = emptyList())
    val ieltsHistory by viewModel.ieltsHistory.collectAsState()

    val totalFolders = coursesWithCount.size
    val totalWords = coursesWithCount.sumOf { it.wordCount }
    val totalPassages = ieltsHistory.size

    var showTimePicker by remember { mutableStateOf(false) }
    var showNotificationSettings by remember { mutableStateOf(false) }
    var isSettingStartHour by remember { mutableStateOf(true) }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = if (isSettingStartHour) startHour else endHour,
            initialMinute = 0
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isSettingStartHour) {
                            viewModel.setReminderTimeRange(timePickerState.hour, 0, endHour, 0)
                        } else {
                            viewModel.setReminderTimeRange(startHour, 0, timePickerState.hour, 0)
                        }
                        showTimePicker = false
                    }
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.cancel)) }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.select_time),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    TimePicker(state = timePickerState)
                }
            }
        )
    }

    var showAppLangMenu by remember { mutableStateOf(false) }
    val dataRestoredMsg = stringResource(R.string.data_restored)
    val saveSuccessMsg = stringResource(R.string.backup_saved_success)
    val saveErrorMsg = stringResource(R.string.backup_saved_error)

    val exportLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let {
            viewModel.viewModelScope.launch {
                try {
                    val json = viewModel.exportData(includeVocabulary = true, includeSettings = true)
                    context.contentResolver.openOutputStream(it)?.use { out ->
                        out.write(json.toByteArray())
                    }
                    android.widget.Toast.makeText(context, saveSuccessMsg, android.widget.Toast.LENGTH_SHORT).show()
                } catch (_: Exception) {
                    android.widget.Toast.makeText(context, saveErrorMsg, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val content = context.contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() }
            if (content != null) {
                viewModel.importData(content)
                android.widget.Toast.makeText(context, dataRestoredMsg, android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showNotificationSettings) {
        ModalBottomSheet(onDismissRequest = { showNotificationSettings = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(stringResource(R.string.notification_settings), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                Text(stringResource(R.string.active_hours), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { isSettingStartHour = true; showTimePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.reminder_start, startHour))
                    }
                    OutlinedButton(
                        onClick = { isSettingStartHour = false; showTimePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.reminder_end, endHour))
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(stringResource(R.string.daily_notification_count_label, dailyNotificationCount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Slider(
                    value = dailyNotificationCount.toFloat(),
                    onValueChange = { viewModel.setDailyNotificationCount(it.toInt()) },
                    valueRange = 1f..24f,
                    steps = 22
                )

                Spacer(Modifier.height(8.dp))

                Text(stringResource(R.string.included_folders), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (personalFolders.isEmpty()) {
                    Text(stringResource(R.string.no_word_folders), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                } else {
                    Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                        personalFolders.forEach { folderItem ->
                            val courseIdStr = folderItem.course.id.toString()
                            val isChecked = reminderCourseIds.isEmpty() || reminderCourseIds.contains(courseIdStr)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val currentSet = reminderCourseIds.toMutableSet()
                                        if (reminderCourseIds.isEmpty()) {
                                            personalFolders.forEach { currentSet.add(it.course.id.toString()) }
                                        }
                                        if (currentSet.contains(courseIdStr)) {
                                            currentSet.remove(courseIdStr)
                                        } else {
                                            currentSet.add(courseIdStr)
                                        }
                                        viewModel.setReminderCourseIds(currentSet)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        val currentSet = reminderCourseIds.toMutableSet()
                                        if (reminderCourseIds.isEmpty()) {
                                            personalFolders.forEach { currentSet.add(it.course.id.toString()) }
                                        }
                                        if (checked) {
                                            currentSet.add(courseIdStr)
                                        } else {
                                            currentSet.remove(courseIdStr)
                                        }
                                        viewModel.setReminderCourseIds(currentSet)
                                    }
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(folderItem.course.name, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    fun matchesQuery(vararg texts: String): Boolean {
        if (searchQuery.isBlank()) return true
        val q = searchQuery.trim().lowercase()
        return texts.any { it.lowercase().contains(q) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Compact Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.settings_hub),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.search_settings_placeholder)) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, null)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                singleLine = true
            )

            // App Storage & Data Overview Banner Card
            if (searchQuery.isBlank()) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PieChart, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.app_summary_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$totalFolders", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                Text(stringResource(R.string.summary_folders, totalFolders).substringAfter(" "), style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$totalWords", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                Text(stringResource(R.string.summary_words, totalWords).substringAfter(" "), style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$totalPassages", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                Text(stringResource(R.string.summary_passages, totalPassages).substringAfter(" "), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Connectivity Hub Item
            if (matchesQuery("api", "key", "ai", "gemini", "openai", "groq", "deepseek", "pexels")) {
                SettingsHubItem(
                    title = stringResource(R.string.connectivity_ai),
                    subtitle = stringResource(R.string.connectivity_ai_desc),
                    icon = Icons.Default.CloudQueue,
                    onClick = onNavigateToApiKeys
                )
            }

            // Learning & SRS Preferences Section
            if (matchesQuery("learning", "srs", "goal", "speed", "review", "weak", "hedef", "tekrar", "hız")) {
                SettingsSection(title = stringResource(R.string.learning_srs_settings), icon = Icons.Default.School) {
                    // Daily Goal
                    Text(
                        text = stringResource(R.string.daily_goal_setting_label, dailyGoal),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = dailyGoal.toFloat(),
                        onValueChange = { viewModel.setDailyGoal(it.toInt()) },
                        valueRange = 5f..30f,
                        steps = 4
                    )

                    Spacer(Modifier.height(4.dp))

                    // SRS Max Cap
                    Text(
                        text = stringResource(R.string.srs_cap_setting_label, srsMaxDailyCap),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = srsMaxDailyCap.toFloat(),
                        onValueChange = { viewModel.setSrsMaxDailyCap(it.toInt()) },
                        valueRange = 10f..100f,
                        steps = 8
                    )

                    Spacer(Modifier.height(4.dp))

                    // Prioritize Weak Words
                    SettingsToggle(
                        label = stringResource(R.string.srs_prioritize_weak_words),
                        subtitle = "Tekrar seanslarında zayıf kelimeleri öne al",
                        checked = srsPrioritizeWeakWords,
                        onCheckedChange = { viewModel.setSrsPrioritizeWeakWords(it) }
                    )

                    Spacer(Modifier.height(4.dp))

                    // TTS Speed Rate
                    Text(
                        text = stringResource(R.string.tts_speed_setting_label, ttsSpeedRate),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = ttsSpeedRate,
                        onValueChange = { viewModel.setTtsSpeedRate(it) },
                        valueRange = 0.75f..1.5f,
                        steps = 2
                    )
                }
            }

            // Interface Section
            if (matchesQuery("interface", "theme", "color", "language", "view", "grid", "list", "tema", "renk", "dil")) {
                SettingsSection(title = stringResource(R.string.app_interface), icon = Icons.Default.Palette) {
                    // Folder Layout Style
                    Text(stringResource(R.string.folder_view_style_label), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedCard(
                            onClick = { viewModel.setFolderViewStyle(FolderViewStyle.GRID) },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.small,
                            border = if (folderViewStyle == FolderViewStyle.GRID) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.GridView, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.folder_style_grid), style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        OutlinedCard(
                            onClick = { viewModel.setFolderViewStyle(FolderViewStyle.LIST) },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.small,
                            border = if (folderViewStyle == FolderViewStyle.LIST) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ViewList, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.folder_style_list), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Live Color Palette Swatches
                    Text(stringResource(R.string.theme_color_label), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppThemeColor.entries.forEach { colorEnum ->
                            val hexColor = when (colorEnum) {
                                AppThemeColor.WARM -> Color(0xFFFF7043)
                                AppThemeColor.OCEAN -> Color(0xFF0288D1)
                                AppThemeColor.FOREST -> Color(0xFF388E3C)
                                AppThemeColor.NIGHT_PLUS -> Color.Black
                                AppThemeColor.SYSTEM -> Color(0xFF6200EE)
                            }
                            val isSelected = themeColor == colorEnum

                            Surface(
                                onClick = { viewModel.setAppThemeColor(colorEnum) },
                                shape = CircleShape,
                                color = hexColor,
                                border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.size(42.dp)
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Theme Mode Selector
                    Text(stringResource(R.string.theme_mode), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val isSelected = currentTheme == mode
                            val modeLabel = when (mode) {
                                ThemeMode.AUTO -> stringResource(R.string.theme_auto)
                                ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                                ThemeMode.NIGHT -> stringResource(R.string.theme_night)
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(modeLabel, fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // App Language Selector
                    Text(stringResource(R.string.app_language_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Box {
                        OutlinedTextField(
                            value = if (appLanguage == "tr") "Türkçe" else "English",
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth().clickable { showAppLangMenu = true },
                            enabled = false,
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                            shape = MaterialTheme.shapes.small
                        )
                        DropdownMenu(expanded = showAppLangMenu, onDismissRequest = { showAppLangMenu = false }) {
                            DropdownMenuItem(text = { Text("English") }, onClick = { viewModel.setAppLanguage("en"); showAppLangMenu = false })
                            DropdownMenuItem(text = { Text("Türkçe") }, onClick = { viewModel.setAppLanguage("tr"); showAppLangMenu = false })
                        }
                    }
                }
            }

            // Sensory Section
            if (matchesQuery("sound", "haptic", "sensory", "ses", "titreşim")) {
                SettingsSection(title = stringResource(R.string.sensory_sound), icon = Icons.AutoMirrored.Filled.VolumeUp) {
                    SettingsToggle(stringResource(R.string.sound_effects), stringResource(R.string.sound_effects_desc), soundEnabled) { viewModel.setSoundEnabled(it) }
                    SettingsToggle(stringResource(R.string.haptic_feedback), stringResource(R.string.haptic_feedback_desc), hapticEnabled) { viewModel.setHapticEnabled(it) }
                }
            }

            // Engagement & Habit Section
            if (matchesQuery("reminder", "notification", "habit", "bildirim", "hatırlatıcı")) {
                SettingsSection(title = stringResource(R.string.engagement_habit), icon = Icons.Default.EventRepeat) {
                    SettingsToggle(
                        label = stringResource(R.string.reminder_label),
                        subtitle = stringResource(R.string.reminder_desc),
                        checked = remindersEnabled
                    ) { viewModel.setRemindersEnabled(it) }

                    if (remindersEnabled) {
                        OutlinedButton(
                            onClick = { showNotificationSettings = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Settings, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.advanced_notification_settings))
                        }
                    }
                }
            }

            // Data & Backup Grid
            if (matchesQuery("data", "backup", "export", "import", "yedek", "aktar")) {
                SettingsSection(title = stringResource(R.string.data_backup), icon = Icons.Default.Storage) {
                    SettingsToggle(
                        label = stringResource(R.string.auto_cloud_backup),
                        subtitle = stringResource(R.string.auto_cloud_backup_desc),
                        checked = autoCloudBackup,
                        onCheckedChange = { viewModel.setAutoCloudBackup(it) }
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        BackupGridItem(
                            title = stringResource(R.string.export_backup),
                            icon = Icons.Default.CloudUpload,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.getDefault()).format(Date())
                                exportLauncher.launch("finebulary_backup_$timestamp.json")
                            }
                        )
                        BackupGridItem(
                            title = stringResource(R.string.restore_backup),
                            icon = Icons.Default.CloudDownload,
                            modifier = Modifier.weight(1f),
                            onClick = { importLauncher.launch("application/json") }
                        )
                    }
                }
            }

            // Diğer İzinler (Overlay)
            if (matchesQuery("permission", "overlay", "izin")) {
                SettingsSection(title = stringResource(R.string.other_permissions), icon = Icons.Default.Layers) {
                    val overlayPermissionGranted = Settings.canDrawOverlays(context)
                    SettingsToggle(
                        stringResource(R.string.overlay_permission_title),
                        stringResource(R.string.overlay_permission_desc),
                        overlayPermissionGranted
                    ) {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                }
            }

            // Danger Zone Link
            if (matchesQuery("danger", "reset", "wipe", "sıfırla", "tehlikeli")) {
                SettingsHubItem(
                    title = stringResource(R.string.danger_zone),
                    subtitle = stringResource(R.string.danger_zone_desc),
                    icon = Icons.Default.WarningAmber,
                    color = MaterialTheme.colorScheme.error,
                    onClick = onNavigateToDangerZone
                )
            }

            // About App Link
            if (matchesQuery("about", "version", "hakkında", "sürüm")) {
                SettingsHubItem(
                    title = stringResource(R.string.about_app),
                    subtitle = stringResource(R.string.about_desc),
                    icon = Icons.Default.Info,
                    onClick = onNavigateToAbout
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun SettingsHubItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun BackupGridItem(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    icon: ImageVector,
    color: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(Modifier.height(12.dp))
        ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) { content() }
        }
    }
}

@Composable
fun SettingsToggle(label: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
