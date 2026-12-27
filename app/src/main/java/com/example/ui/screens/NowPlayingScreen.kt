package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.example.data.RepeatModeState
import com.example.data.Song
import com.example.data.formatTimeMs
import com.example.ui.PlaybackUiState
import com.example.ui.SleepTimerOption
import androidx.compose.foundation.border
import com.example.ui.components.ArtworkImage
import com.example.ui.components.M3EmphasizedAccelerate
import com.example.ui.components.PlayingEqualizerBars
import com.example.ui.components.liquidAccentBrush
import com.example.ui.components.liquidArtworkGlow
import com.example.ui.components.liquidArtworkRim
import com.example.ui.components.liquidPanelBrush
import com.example.ui.components.liquidSpecPillRim
import com.example.ui.components.pressBounceClickable
import com.example.ui.components.pressIconFeedback
import com.example.ui.theme.LiquidCoral
import com.example.ui.theme.LocalDesignSpec
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.sin

/**
 * HarmonyMusicPlayer V4.0 Now Playing Screen:
 * - Preserves V3 aesthetic: large rounded square artwork, cached StackBlur background + deep black overlay
 * - Exact control order: Repeat · Previous · Prominent Play/Pause · Next · Shuffle
 * - Authentic Google Material 3 expressive wavy progress bar (zero-allocation Canvas Path,
 *   isolated positionMs observer so artwork/controls never recompose during playback!)
 * - Clean 4 bottom actions: Favorite · Sleep Timer · Queue · More Options (Lyrics removed)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    playbackState: PlaybackUiState,
    positionMsFlow: StateFlow<Long>,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayFromQueue: (Int) -> Unit,
    onOpenSongOptions: (Song) -> Unit,
    onSetSleepTimer: (SleepTimerOption) -> Unit,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = true,
) {
    val song = playbackState.currentSong ?: return
    val spec = LocalDesignSpec.current
    BackHandler(enabled = isExpanded, onBack = onDismiss)

    val colors = playbackState.artworkColors
    val animDuration = if (spec.decorativeAnimations) 260 else 0
    val targetAccent = if (spec.isLiquid) LiquidCoral else colors.vibrant
    val animatedDominant by animateColorAsState(colors.dominant, tween(animDuration), label = "dom")
    val animatedVibrant by animateColorAsState(targetAccent, tween(animDuration), label = "vib")

    val artScale by animateFloatAsState(
        targetValue = if (playbackState.isPlaying || !spec.decorativeAnimations) 1.0f else 0.94f,
        animationSpec = if (spec.decorativeAnimations) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        } else {
            tween(0)
        },
        label = "art_scale",
    )
    val playBtnCorner by animateDpAsState(
        targetValue = if (playbackState.isPlaying) 24.dp else 40.dp,
        animationSpec = if (spec.decorativeAnimations) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            tween(0)
        },
        label = "play_corner",
    )

    var showQueueSheet by remember { mutableStateOf(false) }
    var showSleepSheet by remember { mutableStateOf(false) }

    LaunchedEffect(isExpanded) {
        if (!isExpanded) {
            showQueueSheet = false
            showSleepSheet = false
        }
    }

    val sleepActive = playbackState.sleepTimerRemainingSec != null || playbackState.sleepTimerEndOfTrack
    val solidBaseColor = if (spec.isLiquid) Color(0xFF0A0610) else Color.Black

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(solidBaseColor),
    ) {
        // Pre-blurred cached ImageBitmap — strictly clipped inside bounds so 1.18x scale NEVER bleeds over top edge
        AnimatedContent(
            targetState = playbackState.blurredArtwork,
            transitionSpec = {
                fadeIn(tween(if (spec.decorativeAnimations) 240 else 0)) togetherWith
                    fadeOut(tween(if (spec.decorativeAnimations) 240 else 0))
            },
            label = "cached_blurred_bg",
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds(),
        ) { blurredBmp ->
            if (blurredBmp != null) {
                Image(
                    bitmap = blurredBmp,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.18f
                            scaleY = 1.18f
                        },
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(animatedDominant),
                )
            }
        }

        // Deep atmospheric scrim + static coral/lavender liquid halos (zero real-time GPU blur!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (spec.isLiquid) {
                        Brush.verticalGradient(
                            0.0f to Color(0xFF1A0D2B).copy(alpha = 0.72f),
                            0.35f to Color(0xFF11091C).copy(alpha = 0.56f),
                            0.68f to Color(0xFF160B22).copy(alpha = 0.80f),
                            1.0f to Color(0xFF08040E).copy(alpha = 0.96f),
                        )
                    } else {
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.80f),
                            0.32f to Color.Black.copy(alpha = 0.68f),
                            0.68f to Color.Black.copy(alpha = 0.88f),
                            1.0f to Color.Black.copy(alpha = 0.97f),
                        )
                    }
                )
                .liquidArtworkGlow(spec.isLiquid),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 500.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Minimal Top Handle / Dismiss Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .pressIconFeedback()
                        .testTag("now_playing_dismiss_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimize player",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Text(
                    text = song.album,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                )

                Box(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.weight(0.6f))

            // Sharp Large Square Album Artwork
            AnimatedContent(
                targetState = song,
                contentKey = { it.id },
                transitionSpec = {
                    if (spec.decorativeAnimations) {
                        (fadeIn(tween(160)) + scaleIn(initialScale = 0.96f) + slideInHorizontally { it / 16 })
                            .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.96f) + slideOutHorizontally { -it / 16 })
                    } else {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    }
                },
                label = "hero_artwork",
            ) { currentSong ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = artScale
                            scaleY = artScale
                        }
                        .shadow(
                            elevation = 14.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = Color.Black,
                            spotColor = Color.Black,
                        )
                        .clip(RoundedCornerShape(if (spec.isLiquid) 26.dp else 22.dp))
                        .liquidArtworkRim(if (spec.isLiquid) 26.dp else 22.dp, spec.style),
                ) {
                    ArtworkImage(
                        artworkUri = currentSong.artworkUri,
                        contentDescription = "${currentSong.title} cover artwork",
                        crossfadeMillis = 200,
                        sizePx = 880,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            // Song Title, Artist & Favorite Button (Expressive Header Section)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee(),
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.74f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(48.dp)
                        .pressIconFeedback()
                        .testTag("np_header_favorite_button"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove from Favorites" else "Add to Favorites",
                        tint = if (isFavorite) animatedVibrant else Color.White.copy(alpha = 0.86f),
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Authentic Google Material 3 Expressive Wavy Seek Bar (pauses idle clock when collapsed)
            MaterialWavySeekBar(
                positionMsFlow = positionMsFlow,
                durationMs = playbackState.durationMs,
                isPlaying = playbackState.isPlaying,
                animateWave = isExpanded && playbackState.isPlaying && spec.decorativeAnimations,
                accentColor = animatedVibrant,
                onSeekTo = onSeekTo,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Exact Control Order: Repeat → Previous → Play/Pause → Next → Shuffle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onCycleRepeat,
                    modifier = Modifier
                        .size(48.dp)
                        .pressIconFeedback()
                        .testTag("repeat_button"),
                ) {
                    val active = playbackState.repeatMode != RepeatModeState.OFF
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (playbackState.repeatMode == RepeatModeState.ONE) {
                                Icons.Rounded.RepeatOne
                            } else {
                                Icons.Rounded.Repeat
                            },
                            contentDescription = "Repeat mode",
                            tint = if (active) Color.White else Color.White.copy(alpha = 0.50f),
                            modifier = Modifier.size(22.dp),
                        )
                        if (active) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onSkipPrevious,
                    modifier = Modifier
                        .size(56.dp)
                        .pressIconFeedback(0.88f)
                        .testTag("previous_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous track",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp),
                    )
                }

                Surface(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(playBtnCorner))
                        .pressBounceClickable(pressedScale = 0.94f, onClick = onTogglePlayPause)
                        .testTag("play_pause_button"),
                    color = if (spec.isLiquid) Color.Transparent else Color.White,
                    shape = RoundedCornerShape(playBtnCorner),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (spec.isLiquid) {
                                    Modifier
                                        .background(liquidAccentBrush())
                                        .border(
                                            width = 1.dp,
                                            color = Color.White.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(playBtnCorner),
                                        )
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AnimatedContent(
                            targetState = playbackState.isPlaying,
                            transitionSpec = {
                                if (spec.decorativeAnimations) {
                                    (fadeIn(tween(85)) + scaleIn(initialScale = 0.90f)) togetherWith
                                        (fadeOut(tween(70)) + scaleOut(targetScale = 0.90f))
                                } else {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                }
                            },
                            label = "play_icon",
                        ) { playing ->
                            Icon(
                                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play",
                                tint = if (spec.isLiquid) Color(0xFF2B0D10) else Color(0xFF0E0E12),
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onSkipNext,
                    modifier = Modifier
                        .size(56.dp)
                        .pressIconFeedback(0.88f)
                        .testTag("next_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next track",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp),
                    )
                }

                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier
                        .size(48.dp)
                        .pressIconFeedback()
                        .testTag("shuffle_button"),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (playbackState.shuffleEnabled) Color.White else Color.White.copy(alpha = 0.50f),
                            modifier = Modifier.size(22.dp),
                        )
                        if (playbackState.shuffleEnabled) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            // Rounded Material / Translucent Liquid Glass Bottom Action Panel
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(32.dp),
                color = if (spec.isLiquid) Color.Transparent else Color.White.copy(alpha = 0.08f),
                border = liquidSpecPillRim(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true))
                            else Modifier
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BottomActionButton(
                        icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove from Favorites" else "Add to Favorites",
                        active = isFavorite,
                        activeTint = animatedVibrant,
                        onClick = onToggleFavorite,
                        testTag = "now_playing_favorite_button",
                    )
                    BottomActionButton(
                        icon = Icons.Rounded.Bedtime,
                        contentDescription = "Sleep Timer",
                        active = sleepActive,
                        activeTint = animatedVibrant,
                        onClick = { showSleepSheet = true },
                        testTag = "np_sleep_timer_button",
                    )
                    BottomActionButton(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Queue",
                        active = false,
                        onClick = { showQueueSheet = true },
                        testTag = "up_next_queue_button",
                    )
                    BottomActionButton(
                        icon = Icons.Rounded.MoreVert,
                        contentDescription = "More Options",
                        active = false,
                        onClick = { onOpenSongOptions(song) },
                        testTag = "now_playing_options_button",
                    )
                }
            }

            if (sleepActive) {
                val badgeText = when {
                    playbackState.sleepTimerEndOfTrack -> "Sleep timer: end of track"
                    playbackState.sleepTimerRemainingSec != null -> {
                        val s = playbackState.sleepTimerRemainingSec
                        "Sleep timer: %d:%02d".format(s / 60, s % 60)
                    }
                    else -> ""
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = animatedVibrant,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
        }
    }

    // Queue Sheet
    if (showQueueSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = sheetState,
            containerColor = if (spec.isLiquid) Color(0xFF1D132A).copy(alpha = 0.94f) else MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            ) {
                Text(
                    text = "Up Next Queue",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    itemsIndexed(
                        items = playbackState.queue,
                        key = { idx, item -> "${idx}_${item.id}" },
                        contentType = { _, _ -> "queue_row" },
                    ) { index, qSong ->
                        val isCurrent = index == playbackState.currentIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isCurrent) MaterialTheme.colorScheme.surfaceContainerHigh
                                    else Color.Transparent
                                )
                                .pressBounceClickable(pressedScale = 0.985f) {
                                    onPlayFromQueue(index)
                                    showQueueSheet = false
                                }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ArtworkImage(
                                artworkUri = qSong.artworkUri,
                                contentDescription = qSong.title,
                                sizePx = 144,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = qSong.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = qSong.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (isCurrent) {
                                PlayingEqualizerBars(isPlaying = playbackState.isPlaying, maxHeight = 14.dp)
                            } else {
                                Text(
                                    text = qSong.formattedDuration,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Sleep Timer Sheet
    if (showSleepSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSleepSheet = false },
            sheetState = sheetState,
            containerColor = if (spec.isLiquid) Color(0xFF1D132A).copy(alpha = 0.94f) else MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = "Sleep Timer",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "Pause playback automatically after a set time",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                SleepTimerOption.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSetSleepTimer(option)
                                showSleepSheet = false
                            }
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(option.label, style = MaterialTheme.typography.titleMedium)
                        val isSelected = when {
                            option == SleepTimerOption.OFF -> !sleepActive
                            option == SleepTimerOption.END_OF_TRACK -> playbackState.sleepTimerEndOfTrack
                            else -> false
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomActionButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
    activeTint: Color = Color.White,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .pressIconFeedback()
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) activeTint else Color.White.copy(alpha = 0.86f),
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * Google Material 3 Expressive wavy seek bar tuned for MediaTek Helio G99:
 * - Collects positionMsFlow locally so sibling Now Playing views never recompose.
 * - Reuses a single Path object (zero allocations per frame).
 * - Smoothly flattens and stops infinite phase animation when paused or decorative animations off.
 */
@Composable
private fun MaterialWavySeekBar(
    positionMsFlow: StateFlow<Long>,
    durationMs: Long,
    isPlaying: Boolean,
    animateWave: Boolean,
    accentColor: Color,
    onSeekTo: (Long) -> Unit,
) {
    val positionMs by positionMsFlow.collectAsStateWithLifecycle()
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val safeDuration = durationMs.coerceAtLeast(1L)
    val liveFraction = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val targetFraction = if (dragging) dragFraction else liveFraction
    val displayedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (dragging) tween(0) else tween(180, easing = LinearEasing),
        label = "wavy_progress",
    )
    val displayedMs = if (dragging) (dragFraction * safeDuration).toLong() else positionMs

    // Smooth wave amplitude: alive while playing, gracefully flat when paused or scrubbing
    val waveAmplitudeFactor by animateFloatAsState(
        targetValue = if (isPlaying && !dragging && animateWave) 1f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "wave_amp",
    )

    // Only run the infinite clock while wave is actually moving (saves CPU/GPU/battery!)
    val phaseState = if (animateWave && !dragging) {
        rememberInfiniteTransition(label = "m3_wave_phase").animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wave_phase",
        )
    } else null

    val reusablePath = remember { Path() }

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .testTag("wavy_seek_bar")
                .pointerInput(safeDuration) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onSeekTo((f * safeDuration).toLong())
                    }
                }
                .pointerInput(safeDuration) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            dragging = true
                            dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            onSeekTo((dragFraction * safeDuration).toLong())
                            dragging = false
                        },
                        onDragCancel = { dragging = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                    )
                },
        ) {
            val midY = size.height / 2f
            val strokePx = 3.5.dp.toPx()
            val trackGap = 6.dp.toPx()
            val thumbW = if (dragging) 5.dp.toPx() else 4.dp.toPx()
            val thumbH = if (dragging) 22.dp.toPx() else 18.dp.toPx()
            val edgePad = thumbW / 2f
            val usableW = (size.width - edgePad * 2f).coerceAtLeast(1f)
            val thumbX = edgePad + usableW * displayedFraction

            // Unplayed straight translucent track (right side after thumb gap)
            val inactiveStart = (thumbX + trackGap).coerceAtMost(size.width)
            if (inactiveStart < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.24f),
                    start = Offset(inactiveStart, midY),
                    end = Offset(size.width - edgePad, midY),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )
            }

            // Played expressive Material 3 wavy track (accent-colored for V6 Expressive + Liquid!)
            val activeEnd = (thumbX - trackGap).coerceAtLeast(edgePad)
            if (activeEnd > edgePad) {
                val amplitudePx = 3.6.dp.toPx() * waveAmplitudeFactor
                if (amplitudePx > 0.25f) {
                    val wavelengthPx = 34.dp.toPx()
                    val freq = (2.0 * PI / wavelengthPx).toFloat()
                    val phase = phaseState?.value ?: 0f
                    val stepPx = 4.dp.toPx()

                    reusablePath.reset()
                    var x = edgePad
                    val startY = midY + sin((x * freq) - phase) * amplitudePx
                    reusablePath.moveTo(x, startY)
                    x += stepPx
                    while (x < activeEnd) {
                        val y = midY + sin((x * freq) - phase) * amplitudePx
                        reusablePath.lineTo(x, y)
                        x += stepPx
                    }
                    val endY = midY + sin((activeEnd * freq) - phase) * amplitudePx
                    reusablePath.lineTo(activeEnd, endY)

                    drawPath(
                        path = reusablePath,
                        color = accentColor,
                        style = Stroke(
                            width = strokePx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                } else {
                    drawLine(
                        color = accentColor,
                        start = Offset(edgePad, midY),
                        end = Offset(activeEnd, midY),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // Soft drag halo
            if (dragging) {
                drawCircle(
                    color = accentColor.copy(alpha = 0.36f),
                    radius = 15.dp.toPx(),
                    center = Offset(thumbX, midY),
                )
            }

            // Expressive Material 3 vertical pill thumb
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(thumbX - thumbW / 2f, midY - thumbH / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbW / 2f, thumbW / 2f),
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = formatTimeMs(displayedMs),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.86f),
            )
            Text(
                text = formatTimeMs(durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.86f),
            )
        }
    }
}
