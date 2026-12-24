package com.language.finebulary.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.language.finebulary.R
import kotlin.math.roundToInt

enum class TourTarget {
    STATS_RIBBON,
    COURSES_CARD,
    MY_WORDS_CARD,
    IELTS_CARD,
    EXPLORE_BUTTON,
    QR_SCAN_BUTTON,
    SETTINGS_BUTTON
}

data class SpotlightStep(
    val target: TourTarget,
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector,
    val isCircular: Boolean = false
)

fun Modifier.tourTarget(
    target: TourTarget,
    rootCoordinates: () -> LayoutCoordinates?,
    targets: MutableMap<TourTarget, Rect>
): Modifier = this.onGloballyPositioned { coords ->
    val root = rootCoordinates()
    if (root != null && root.isAttached && coords.isAttached) {
        targets[target] = root.localBoundingBoxOf(coords, clipBounds = false)
    }
}

@Composable
fun AppSpotlightTourOverlay(
    targets: Map<TourTarget, Rect>,
    onFinish: () -> Unit
) {
    val steps = remember {
        listOf(
            SpotlightStep(
                target = TourTarget.STATS_RIBBON,
                titleRes = R.string.tour_stats_title,
                descRes = R.string.tour_stats_desc,
                icon = Icons.Default.Adjust
            ),
            SpotlightStep(
                target = TourTarget.COURSES_CARD,
                titleRes = R.string.tour_courses_title,
                descRes = R.string.tour_courses_desc,
                icon = Icons.AutoMirrored.Filled.List
            ),
            SpotlightStep(
                target = TourTarget.MY_WORDS_CARD,
                titleRes = R.string.tour_my_words_title,
                descRes = R.string.tour_my_words_desc,
                icon = Icons.Default.Create
            ),
            SpotlightStep(
                target = TourTarget.IELTS_CARD,
                titleRes = R.string.tour_ielts_title,
                descRes = R.string.tour_ielts_desc,
                icon = Icons.Default.School
            ),
            SpotlightStep(
                target = TourTarget.EXPLORE_BUTTON,
                titleRes = R.string.tour_explore_title,
                descRes = R.string.tour_explore_desc,
                icon = Icons.Default.Public,
                isCircular = true
            ),
            SpotlightStep(
                target = TourTarget.QR_SCAN_BUTTON,
                titleRes = R.string.tour_qr_title,
                descRes = R.string.tour_qr_desc,
                icon = Icons.Default.QrCodeScanner,
                isCircular = true
            ),
            SpotlightStep(
                target = TourTarget.SETTINGS_BUTTON,
                titleRes = R.string.tour_settings_title,
                descRes = R.string.tour_settings_desc,
                icon = Icons.Default.Settings,
                isCircular = true
            )
        )
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    val currentStep = steps[currentIndex]
    val rawRect = targets[currentStep.target]

    BackHandler {
        if (currentIndex > 0) {
            currentIndex--
        } else {
            onFinish()
        }
    }

    val density = LocalDensity.current
    val spotlightPaddingPx = with(density) { 8.dp.toPx() }
    val defaultCornerPx = with(density) { 24.dp.toPx() }
    val strokeWidthPx = with(density) { 2.5.dp.toPx() }
    val tooltipGapPx = with(density) { 16.dp.toPx() }
    val horizontalMarginPx = with(density) { 20.dp.toPx() }
    val primaryColor = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(currentIndex) {
                detectTapGestures {
                    if (currentIndex < steps.lastIndex) {
                        currentIndex++
                    } else {
                        onFinish()
                    }
                }
            }
    ) {
        val containerHeightPx = with(density) { maxHeight.toPx() }
        val containerWidthPx = with(density) { maxWidth.toPx() }

        val targetRect = rawRect?.let {
            Rect(
                left = (it.left - spotlightPaddingPx).coerceAtLeast(0f),
                top = (it.top - spotlightPaddingPx).coerceAtLeast(0f),
                right = (it.right + spotlightPaddingPx).coerceAtMost(containerWidthPx),
                bottom = (it.bottom + spotlightPaddingPx).coerceAtMost(containerHeightPx)
            )
        } ?: Rect(
            left = containerWidthPx * 0.15f,
            top = containerHeightPx * 0.4f,
            right = containerWidthPx * 0.85f,
            bottom = containerHeightPx * 0.55f
        )

        val animSpec = spring<Float>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
        val animLeft by animateFloatAsState(targetValue = targetRect.left, animationSpec = animSpec, label = "spot_left")
        val animTop by animateFloatAsState(targetValue = targetRect.top, animationSpec = animSpec, label = "spot_top")
        val animRight by animateFloatAsState(targetValue = targetRect.right, animationSpec = animSpec, label = "spot_right")
        val animBottom by animateFloatAsState(targetValue = targetRect.bottom, animationSpec = animSpec, label = "spot_bottom")

        // Dimmed scrim with spotlight cutout
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.74f))

            val spotWidth = (animRight - animLeft).coerceAtLeast(1f)
            val spotHeight = (animBottom - animTop).coerceAtLeast(1f)
            val corner = if (currentStep.isCircular) {
                minOf(spotWidth, spotHeight) / 2f
            } else {
                defaultCornerPx
            }

            // Punch transparent hole
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(animLeft, animTop),
                size = Size(spotWidth, spotHeight),
                cornerRadius = CornerRadius(corner, corner),
                blendMode = BlendMode.Clear
            )

            // Highlight border ring
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(animLeft, animTop),
                size = Size(spotWidth, spotHeight),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = strokeWidthPx)
            )
        }

        // Measure tooltip height to position accurately above or below the spotlight
        var tooltipHeightPx by remember { mutableIntStateOf(0) }
        val showBelow = targetRect.center.y < containerHeightPx * 0.48f
        val safeTopPx = with(density) { WindowInsets.statusBars.getTop(density) + 12.dp.toPx() }
        val safeBottomPx = with(density) { containerHeightPx - WindowInsets.navigationBars.getBottom(density) - 12.dp.toPx() }

        val tooltipY = if (showBelow) {
            (targetRect.bottom + tooltipGapPx).coerceAtMost((safeBottomPx - tooltipHeightPx).coerceAtLeast(safeTopPx))
        } else {
            (targetRect.top - tooltipGapPx - tooltipHeightPx).coerceAtLeast(safeTopPx)
        }

        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = with(density) { horizontalMarginPx.toDp() })
                .offset { IntOffset(0, tooltipY.roundToInt()) }
                .onGloballyPositioned { tooltipHeightPx = it.size.height }
                .pointerInput(Unit) {
                    // Absorb taps inside the card so they don't bubble to the background
                    detectTapGestures { }
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header: step badge + skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = stringResource(R.string.tour_step_counter, currentIndex + 1, steps.size),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    TextButton(
                        onClick = onFinish,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.tour_skip),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Animated step content
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tour_step_content"
                ) { step ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = step.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(step.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(step.descRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress indicator
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / steps.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentIndex > 0) {
                        OutlinedButton(
                            onClick = { currentIndex-- },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.tour_back))
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Button(
                        onClick = {
                            if (currentIndex < steps.lastIndex) {
                                currentIndex++
                            } else {
                                onFinish()
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (currentIndex < steps.lastIndex) {
                                stringResource(R.string.tour_next)
                            } else {
                                stringResource(R.string.tour_finish)
                            },
                            fontWeight = FontWeight.Bold
                        )
                        if (currentIndex < steps.lastIndex) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
