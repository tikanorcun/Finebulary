package com.language.finebulary.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.language.finebulary.R
import com.language.finebulary.ui.components.AppSpotlightTourOverlay
import com.language.finebulary.ui.components.ConfettiView
import com.language.finebulary.ui.components.TourTarget
import com.language.finebulary.ui.components.tourTarget
import com.language.finebulary.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(
    viewModel: HomeViewModel,
    onNavigateToCourses: () -> Unit,
    onNavigateToMyWords: () -> Unit,
    onNavigateToGlobalCourses: () -> Unit,
    onNavigateToIelts: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onStartQrScan: () -> Unit
) {
    val todayProgress by viewModel.todayProgress.collectAsState()
    val dailyGoal by viewModel.dailyGoal.collectAsState()
    
    val importedCourses by viewModel.importedCourses.collectAsState()
    val personalFolders by viewModel.personalFolders.collectAsState()

    val userNickname by viewModel.userNickname.collectAsState()
    val userAvatar by viewModel.userAvatar.collectAsState()
    val showAppTour by viewModel.showAppTour.collectAsState()

    var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val tourTargets = remember { mutableStateMapOf<TourTarget, Rect>() }

    val totalWords = (importedCourses + personalFolders).sumOf { it.wordCount }
    val totalStreaks = (importedCourses + personalFolders).sumOf { it.course.currentStreak }

    val isGoalReached = todayProgress >= dailyGoal && dailyGoal > 0
    var showGoalPicker by remember { mutableStateOf(false) }

    if (showGoalPicker) {
        var customGoal by remember { mutableStateOf(dailyGoal.toString()) }
        AlertDialog(
            onDismissRequest = { showGoalPicker = false },
            title = { Text(stringResource(R.string.daily_goal_label), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.goal_description), style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoalOptionCard("5", dailyGoal == 5, Modifier.weight(1f)) { viewModel.setDailyGoal(5); showGoalPicker = false }
                        GoalOptionCard("15", dailyGoal == 15, Modifier.weight(1f)) { viewModel.setDailyGoal(15); showGoalPicker = false }
                        GoalOptionCard("30", dailyGoal == 30, Modifier.weight(1f)) { viewModel.setDailyGoal(30); showGoalPicker = false }
                    }
                    
                    OutlinedTextField(
                        value = customGoal,
                        onValueChange = { if (it.all { char -> char.isDigit() }) customGoal = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.custom_goal)) },
                        suffix = { Text(stringResource(R.string.words_caps).lowercase()) },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        singleLine = true,
                        shape = MaterialTheme.shapes.small
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val goal = customGoal.toIntOrNull() ?: 10
                    if (goal > 0) {
                        viewModel.setDailyGoal(goal)
                        showGoalPicker = false
                    }
                }) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalPicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { rootCoords = it }
        ) {
            if (isGoalReached) {
                ConfettiView(modifier = Modifier.fillMaxSize())
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                val availableHeight = maxHeight
                val isCompact = availableHeight < 680.dp
                val isTall = availableHeight > 820.dp

                val verticalPadding = (availableHeight * 0.02f).coerceIn(10.dp, 20.dp)
                val heroCardHeight = (availableHeight * 0.145f).coerceIn(84.dp, 128.dp)
                val heroCardGap = (availableHeight * 0.018f).coerceIn(10.dp, 18.dp)
                val specialCardHeight = (availableHeight * 0.105f).coerceIn(70.dp, 92.dp)
                val actionButtonSize = (availableHeight * 0.068f).coerceIn(44.dp, 56.dp)
                val actionIconSize = (actionButtonSize * 0.46f).coerceIn(22.dp, 26.dp)
                val settingsButtonSize = (availableHeight * 0.058f).coerceIn(42.dp, 48.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = availableHeight)
                        .padding(horizontal = 24.dp, vertical = verticalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Branding Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = when {
                                isCompact -> MaterialTheme.typography.headlineLarge
                                isTall -> MaterialTheme.typography.displayMedium
                                else -> MaterialTheme.typography.displaySmall
                            },
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        if (userNickname.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${if (userAvatar.isBlank()) "🦁" else userAvatar} @$userNickname",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // QUICK STATS RIBBON
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .tourTarget(TourTarget.STATS_RIBBON, { rootCoords }, tourTargets),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = if (isCompact) 10.dp else 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            // Daily Progress Stat
                            StatItem(
                                icon = Icons.Default.Adjust,
                                value = "$todayProgress / $dailyGoal",
                                label = stringResource(R.string.goal_reached_label),
                                color = if (isGoalReached) Color(0xFFFFD700) else MaterialTheme.colorScheme.primary,
                                onClick = { showGoalPicker = true }
                            )

                            VerticalDivider(modifier = Modifier.height(if (isCompact) 32.dp else 40.dp).alpha(0.3f))

                            // Streak Stat
                            StatItem(
                                icon = Icons.Default.Whatshot,
                                value = "$totalStreaks",
                                label = stringResource(R.string.streak_label),
                                color = Color(0xFFFF5722)
                            )

                            VerticalDivider(modifier = Modifier.height(if (isCompact) 32.dp else 40.dp).alpha(0.3f))

                            // Total Words Stat
                            StatItem(
                                icon = Icons.Default.AutoStories,
                                value = "$totalWords",
                                label = stringResource(R.string.vocabulary_label),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // HERO ACTION CARDS
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(heroCardGap)
                    ) {
                        WelcomeHeroCard(
                            title = stringResource(R.string.courses),
                            subtitle = stringResource(R.string.courses_subtitle),
                            icon = Icons.AutoMirrored.Filled.List,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            minHeight = heroCardHeight,
                            isCompact = isCompact,
                            modifier = Modifier.tourTarget(TourTarget.COURSES_CARD, { rootCoords }, tourTargets),
                            onClick = onNavigateToCourses
                        )

                        WelcomeHeroCard(
                            title = stringResource(R.string.my_words),
                            subtitle = stringResource(R.string.my_words_subtitle),
                            icon = Icons.Default.Create,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            minHeight = heroCardHeight,
                            isCompact = isCompact,
                            modifier = Modifier.tourTarget(TourTarget.MY_WORDS_CARD, { rootCoords }, tourTargets),
                            onClick = onNavigateToMyWords
                        )
                    }

                    // Special Mode Section (IELTS Academy)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.special_mode),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = if (isCompact) 4.dp else 6.dp)
                        )

                        WelcomeSpecialCard(
                            title = stringResource(R.string.ielts_academy),
                            subtitle = stringResource(R.string.ielts_academy_desc),
                            icon = Icons.Default.School,
                            minHeight = specialCardHeight,
                            isCompact = isCompact,
                            modifier = Modifier.tourTarget(TourTarget.IELTS_CARD, { rootCoords }, tourTargets),
                            onClick = onNavigateToIelts
                        )
                    }

                    // 1. ACTION BUTTONS ROW (Keşfet & Tara - Separated with 1-word labels, placed above settings)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 🌐 Keşfet
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onNavigateToGlobalCourses() }
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(actionButtonSize)
                                    .tourTarget(TourTarget.EXPLORE_BUTTON, { rootCoords }, tourTargets),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                tonalElevation = 2.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = stringResource(R.string.explore_tab_label),
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(actionIconSize)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.explore_tab_label),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // 📷 Tara (QR Okut)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onStartQrScan() }
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(actionButtonSize)
                                    .tourTarget(TourTarget.QR_SCAN_BUTTON, { rootCoords }, tourTargets),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                tonalElevation = 2.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = stringResource(R.string.scan_qr_short),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(actionIconSize)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.scan_qr_short),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // 2. SETTINGS BUTTON (Below at bottom, separate)
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(settingsButtonSize)
                            .tourTarget(TourTarget.SETTINGS_BUTTON, { rootCoords }, tourTargets)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            if (showAppTour) {
                AppSpotlightTourOverlay(
                    targets = tourTargets,
                    onFinish = { viewModel.completeAppTour() }
                )
            }
        }
    }
}

@Composable
fun StatItem(icon: ImageVector, value: String, label: String, color: Color, onClick: (() -> Unit)? = null) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
fun GoalOptionCard(label: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else Color.Transparent
        )
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(label, fontWeight = FontWeight.Bold, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeSpecialCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    minHeight: Dp = 90.dp,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "special_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    OutlinedCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(horizontal = 16.dp, vertical = if (isCompact) 10.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(if (isCompact) 40.dp else 46.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(if (isCompact) 22.dp else 24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeHeroCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    minHeight: Dp = 112.dp,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isWip: Boolean = false
) {
    ElevatedCard(
        onClick = { if (!isWip) onClick() },
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isWip) containerColor.copy(alpha = 0.5f) else containerColor,
            contentColor = if (isWip) contentColor.copy(alpha = 0.5f) else contentColor
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isWip) 2.dp else 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(horizontal = if (isCompact) 16.dp else 20.dp, vertical = if (isCompact) 12.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(if (isCompact) 48.dp else 56.dp),
                shape = CircleShape,
                color = contentColor.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(if (isCompact) 24.dp else 28.dp),
                        tint = contentColor
                    )
                }
            }
            Spacer(modifier = Modifier.width(if (isCompact) 14.dp else 18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = if (isCompact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (isWip) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = MaterialTheme.shapes.extraSmall
                        ) {
                            Text(
                                text = stringResource(R.string.coming_soon),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    style = if (isCompact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.7f)
                )
            }

            if (!isWip) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = contentColor.copy(alpha = 0.4f)
                )
            }
        }
    }
}
