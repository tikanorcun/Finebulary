package com.language.finebulary.ui.screens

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import com.language.finebulary.R
import com.language.finebulary.data.pref.AppThemeColor
import com.language.finebulary.data.pref.FolderViewStyle
import com.language.finebulary.data.pref.ThemeMode
import com.language.finebulary.ui.components.AppLanguageDialog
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
    onReplayAppTour: () -> Unit,
    onBack: () -> Unit
) {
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

    // Statistics
    val coursesWithCount by viewModel.allCoursesWithCount.collectAsState(initial = emptyList())
    val ieltsHistory by viewModel.ieltsHistory.collectAsState()

    val totalFolders = coursesWithCount.size
    val totalWords = coursesWithCount.sumOf { it.wordCount }
    val totalPassages = ieltsHistory.size

    var showTimePicker by remember { mutableStateOf(false) }
    var showNotificationSettings by remember { mutableStateOf(false) }
    var showAppLanguageDialog by remember { mutableStateOf(false) }
    var isSettingStartHour by remember { mutableStateOf(true) }

    if (showAppLanguageDialog) {
        AppLanguageDialog(
            currentLanguageCode = appLanguage,
            onSelectLanguage = { newLang ->
                viewModel.setAppLanguage(newLang)
                showAppLanguageDialog = false
            },
            onDismiss = { showAppLanguageDialog = false }
        )
    }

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

    if (showNotificationSettings) {
        AlertDialog(
            onDismissRequest = { showNotificationSettings = false },
            confirmButton = {
                TextButton(onClick = { showNotificationSettings = false }) {
                    Text(stringResource(R.string.close))
                }
            },
            title = {
                Text(
                    stringResource(R.string.notification_settings),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Active Time Range
                    Text(
                        stringResource(R.string.active_hours),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { isSettingStartHour = true; showTimePicker = true }) {
                            Text(String.format(Locale.getDefault(), "%02d:00", startHour))
                        }
                        Text("-")
                        OutlinedButton(onClick = { isSettingStartHour = false; showTimePicker = true }) {
                            Text(String.format(Locale.getDefault(), "%02d:00", endHour))
                        }
                    }

                    // Frequency Slider
                    Text(
                        stringResource(R.string.daily_notification_count_label, dailyNotificationCount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = dailyNotificationCount.toFloat(),
                        onValueChange = { viewModel.setDailyNotificationCount(it.toInt()) },
                        valueRange = 1f..12f,
                        steps = 10
                    )

                    // Folders to include
                    Text(
                        stringResource(R.string.included_folders),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (personalFolders.isEmpty()) {
                        Text(
                            stringResource(R.string.no_word_folders),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        personalFolders.forEach { folderItem ->
                            val folderIdStr = folderItem.course.id.toString()
                            val isSelected = reminderCourseIds.contains(folderIdStr)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val newSet = if (isSelected) reminderCourseIds - folderIdStr else reminderCourseIds + folderIdStr
                                        viewModel.setReminderCourseIds(newSet)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = {
                                        val newSet = if (isSelected) reminderCourseIds - folderIdStr else reminderCourseIds + folderIdStr
                                        viewModel.setReminderCourseIds(newSet)
                                    }
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(folderItem.course.name, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header Bar
            Spacer(modifier = Modifier.statusBarsPadding())
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.settings),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // App Storage & Data Overview Banner Card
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

            // 1. App Interface Section (Görünüm & Arayüz)
            SettingsSection(title = stringResource(R.string.app_interface), icon = Icons.Default.Palette) {
                // App Language Selector
                Text(stringResource(R.string.app_language_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                OutlinedCard(
                    onClick = { showAppLanguageDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = if (appLanguage == "tr") "🇹🇷" else "🇬🇧", fontSize = 22.sp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (appLanguage == "tr") "Türkçe" else "English",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                    }
                }

                Spacer(Modifier.height(8.dp))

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
            }

            // 2. Notifications & Feedback Section (Bildirimler & Geri Bildirim)
            SettingsSection(title = stringResource(R.string.engagement_habit), icon = Icons.Default.Notifications) {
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

                Spacer(Modifier.height(4.dp))
                SettingsToggle(stringResource(R.string.sound_effects), stringResource(R.string.sound_effects_desc), soundEnabled) { viewModel.setSoundEnabled(it) }
                SettingsToggle(stringResource(R.string.haptic_feedback), stringResource(R.string.haptic_feedback_desc), hapticEnabled) { viewModel.setHapticEnabled(it) }
            }

            // 3. Data & Services Section (Veri, Servisler & Hakkında)
            SettingsSection(title = stringResource(R.string.data_backup), icon = Icons.Default.Storage) {
                SettingsHubItem(
                    title = stringResource(R.string.connectivity_ai),
                    subtitle = stringResource(R.string.connectivity_ai_desc),
                    icon = Icons.Default.CloudQueue,
                    onClick = onNavigateToApiKeys
                )

                Spacer(Modifier.height(8.dp))

                SettingsToggle(
                    label = stringResource(R.string.auto_cloud_backup),
                    subtitle = stringResource(R.string.auto_cloud_backup_desc),
                    checked = autoCloudBackup
                ) { viewModel.setAutoCloudBackup(it) }

                Spacer(Modifier.height(8.dp))

                SettingsHubItem(
                    title = stringResource(R.string.danger_zone),
                    subtitle = stringResource(R.string.danger_zone_desc),
                    icon = Icons.Default.Warning,
                    onClick = onNavigateToDangerZone,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(Modifier.height(8.dp))

                SettingsHubItem(
                    title = stringResource(R.string.replay_app_tour),
                    subtitle = stringResource(R.string.replay_app_tour_desc),
                    icon = Icons.Default.Explore,
                    onClick = onReplayAppTour
                )

                Spacer(Modifier.height(8.dp))

                SettingsHubItem(
                    title = stringResource(R.string.about_app),
                    subtitle = stringResource(R.string.about_desc),
                    icon = Icons.Default.Info,
                    onClick = onNavigateToAbout
                )
            }
        }
    }
}

@Composable
fun SettingsHubItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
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
fun SettingsSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }
}

@Composable
fun SettingsToggle(
    label: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
