package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.PlaybackUiState
import com.example.ui.theme.AppDesignStyle
import com.example.ui.theme.LocalDesignSpec
import kotlin.math.abs
import kotlinx.coroutines.flow.StateFlow

val MINI_PLAYER_TOTAL_HEIGHT = 76.dp

/**
 * Permanently stable root-level Mini Player docked directly above the 4-tab navigation bar.
 * - Fixed 68.dp card container (+ 4.dp vertical padding = 76.dp slot) guarantees zero resizing,
 *   zero jumping, and zero layout shifts across Home, Albums, Songs, and Playlists.
 * - Adapts seamlessly to Liquid Theme (rounded plum glass gradient + specular rim) and all M3 styles.
 */
@Composable
fun MiniPlayerBar(
    playbackState: PlaybackUiState,
    positionMsFlow: StateFlow<Long>,
    onOpenNowPlaying: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier,
    expandProgressProvider: () -> Float = { 0f },
    rootHeightPxProvider: () -> Float = { 1f },
    onExpandDragProgress: (Float) -> Unit = {},
    onExpandDragEnd: (Float, Float) -> Unit = { _, _ -> },
    onExpandDragCancel: (Float) -> Unit = {},
) {
    val song = playbackState.currentSong ?: return
    val spec = LocalDesignSpec.current

    val targetContainer = when (spec.style) {
        AppDesignStyle.LIQUID -> Color.Transparent
        AppDesignStyle.AMOLED_PREMIUM -> Color(0xFF101014)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val bgColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = tween(if (spec.decorativeAnimations) 130 else 0),
        label = "mini_bg",
    )
    val accent by animateColorAsState(
        targetValue = when (spec.style) {
            AppDesignStyle.MODERN -> playbackState.artworkColors.vibrant
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(if (spec.decorativeAnimations) 150 else 0),
        label = "mini_accent",
    )
    val primaryText = MaterialTheme.colorScheme.onSurface
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant
    val shape = RoundedCornerShape(if (spec.isLiquid) 26.dp else 18.dp)

    val currentExpandProgress by rememberUpdatedState(expandProgressProvider)
    val currentRootHeight by rememberUpdatedState(rootHeightPxProvider)
    val currentOnDragProgress by rememberUpdatedState(onExpandDragProgress)
    val currentOnDragEnd by rememberUpdatedState(onExpandDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onExpandDragCancel)

    // Outer Box remains stationary so upward drag coordinates never shift under the thumb
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MINI_PLAYER_TOTAL_HEIGHT)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .pointerInput(Unit) {
                val velocityTracker = VelocityTracker()
                val dragSlop = viewConfiguration.touchSlop * 0.65f
                awaitEachGesture {
                    val down = awaitFirstDown(
                        requireUnconsumed = false,
                        pass = PointerEventPass.Main,
                    )
                    val pointerId = down.id
                    val downPos = down.position
                    var dragging = false
                    var settled = false
                    var aborted = false
                    var anchorY = downPos.y
                    var anchorP = currentExpandProgress().coerceIn(0f, 1f)
                    var latestP = anchorP
                    velocityTracker.resetTracking()
                    velocityTracker.addPosition(down.uptimeMillis, downPos)

                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        velocityTracker.addPosition(change.uptimeMillis, change.position)

                        if (!change.pressed) {
                            if (dragging) {
                                settled = true
                                val vy = velocityTracker.calculateVelocity().y
                                currentOnDragEnd(vy, latestP)
                            }
                            break
                        }

                        if (aborted) continue

                        if (!dragging) {
                            if (change.isConsumed) {
                                aborted = true
                                continue
                            }
                            val totalDx = change.position.x - downPos.x
                            val totalDy = change.position.y - downPos.y
                            if (abs(totalDx) > dragSlop && abs(totalDx) >= abs(totalDy)) {
                                aborted = true
                                continue
                            }
                            if (totalDy < -dragSlop && abs(totalDy) > abs(totalDx) * 1.1f) {
                                dragging = true
                                anchorY = change.position.y
                                anchorP = currentExpandProgress().coerceIn(0f, 1f)
                                latestP = anchorP
                                change.consume()
                            }
                        } else {
                            val range = currentRootHeight().coerceAtLeast(1f)
                            val deltaY = change.position.y - anchorY
                            latestP = (anchorP - (deltaY / range)).coerceIn(0f, 1f)
                            change.consume()
                            currentOnDragProgress(latestP)
                        }
                    }
                    if (dragging && !settled) {
                        currentOnDragCancel(latestP)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = expandProgressProvider().coerceIn(0f, 1f)
                    alpha = (1f - (p / 0.40f)).coerceIn(0f, 1f)
                    translationY = p * 20.dp.toPx()
                }
                .clip(shape)
                .pressBounceClickable(pressedScale = 0.985f, onClick = onOpenNowPlaying)
                .testTag("mini_player_bar"),
            shape = shape,
            color = bgColor,
            tonalElevation = 0.dp,
            border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.35f else 1f),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true))
                        else Modifier
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 8.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArtworkImage(
                        artworkUri = song.artworkUri,
                        contentDescription = song.title,
                        sizePx = 144,
                        crossfadeMillis = 120,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(if (spec.isLiquid) 15.dp else 10.dp))
                            .liquidArtworkRim(if (spec.isLiquid) 15.dp else 10.dp, spec.style),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = primaryText,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryText,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier
                            .size(48.dp)
                            .pressIconFeedback()
                            .testTag("mini_play_pause_button"),
                    ) {
                        if (spec.isLiquid) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(liquidAccentBrush()),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                    tint = Color(0xFF280D16),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                tint = primaryText,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }

                // Isolated progress observer so playback ticks only redraw this 2.5.dp Canvas strip
                MiniPlayerProgressStrip(
                    positionMsFlow = positionMsFlow,
                    durationMs = playbackState.durationMs,
                    trackColor = primaryText.copy(alpha = 0.14f),
                    activeColor = accent,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(2.5.dp),
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerProgressStrip(
    positionMsFlow: StateFlow<Long>,
    durationMs: Long,
    trackColor: Color,
    activeColor: Color,
    modifier: Modifier = Modifier,
) {
    val positionMs by positionMsFlow.collectAsStateWithLifecycle()
    val progress = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Canvas(modifier = modifier) {
        drawRect(color = trackColor, topLeft = Offset.Zero, size = size)
        if (progress > 0f) {
            drawRect(
                color = activeColor,
                topLeft = Offset.Zero,
                size = Size(width = size.width * progress, height = size.height),
            )
        }
    }
}
