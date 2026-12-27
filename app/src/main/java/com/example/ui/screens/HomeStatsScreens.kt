package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DailyListeningBucket
import com.example.data.HomeStats
import com.example.data.RankedSong
import com.example.data.Song
import com.example.data.formatDurationReadable
import com.example.ui.PlaybackUiState
import com.example.ui.components.ArtworkImage
import com.example.ui.components.SongRowItem
import com.example.ui.components.liquidAccentBrush
import com.example.ui.components.liquidArtworkRim
import com.example.ui.components.liquidCardBorder
import com.example.ui.components.liquidPanelBrush
import com.example.ui.components.liquidSurfaceColor
import com.example.ui.components.pressBounceClickable
import com.example.ui.components.pressIconFeedback
import com.example.ui.theme.LocalDesignSpec

/**
 * Dedicated Top Tracks (Last 7 Days) screen sorted strictly by actual play frequency (highest first).
 * Zero modification to historical Room records.
 */
@Composable
fun TopTracks7DaysScreen(
    rankedSongs: List<RankedSong>,
    playbackState: PlaybackUiState,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onPlayAll: (List<Song>, Boolean) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
    BackHandler(onBack = onBack)
    val spec = LocalDesignSpec.current
    val sortedTracks = rankedSongs.sortedWith(
        compareByDescending<RankedSong> { it.playCount }
            .thenByDescending { it.listenedMs }
            .thenByDescending { it.lastPlayedMs }
    )
    val songList = sortedTracks.map { it.song }
    val totalPlays7d = sortedTracks.sumOf { it.playCount }
    val totalListenedMs7d = sortedTracks.sumOf { it.listenedMs }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .then(if (spec.isLiquid) Modifier else Modifier.background(MaterialTheme.colorScheme.background))
            .testTag("top_tracks_7d_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = if (spec.isLiquid) liquidCardBorder(1.0f) else null,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .pressIconFeedback()
                            .testTag("top_tracks_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Top Tracks",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Most played in the last 7 days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item(key = "summary_card") {
            val shape = RoundedCornerShape(spec.cardCornerRadius)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.25f else 1f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (spec.isLiquid) liquidAccentBrush()
                                    else Brush.linearGradient(
                                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = if (spec.isLiquid) Color(0xFF280D16) else MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${sortedTracks.size} ranked tracks",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$totalPlays7d plays · ${formatDurationReadable(totalListenedMs7d)} listened",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (songList.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onPlayAll(songList, false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .pressIconFeedback(0.96f),
                                shape = CircleShape,
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Play All")
                            }
                            FilledTonalButton(
                                onClick = { onPlayAll(songList, true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .pressIconFeedback(0.96f),
                                shape = CircleShape,
                            ) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Shuffle")
                            }
                        }
                    }
                }
            }
        }

        if (sortedTracks.isEmpty()) {
            item(key = "empty") {
                val shape = RoundedCornerShape(spec.cardCornerRadius)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = liquidCardBorder(alphaMultiplier = 1.15f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = "No plays in the last 7 days yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Start playing your offline music and Harmony will rank your most-played tracks here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                items = sortedTracks,
                key = { _, item -> "top7d_${item.song.id}" },
                contentType = { _, _ -> "ranked_song_row" },
            ) { index, ranked ->
                SongRowItem(
                    song = ranked.song,
                    isCurrent = playbackState.currentSong?.id == ranked.song.id,
                    isPlaying = playbackState.isPlaying,
                    leadingIndex = index + 1,
                    trailingBadge = "${ranked.playCount}x",
                    onClick = { onPlaySong(ranked.song, songList) },
                    onMoreClick = { onSongMoreClick(ranked.song) },
                )
            }
        }
    }
}

/**
 * Dedicated Listening Screen Time statistics screen backed strictly by existing Room listening records.
 */
@Composable
fun ScreenTimeScreen(
    stats: HomeStats,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onOpenWeeklyHistory: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
) {
    BackHandler(onBack = onBack)
    val spec = LocalDesignSpec.current
    val weekly = stats.weeklySummary
    val buckets = weekly?.dailyBuckets.orEmpty()
    val listened7dMs = weekly?.totalListenedMs ?: 0L
    val avgDailyMs = if (buckets.isNotEmpty()) listened7dMs / buckets.size else 0L
    val mostActiveBucket = buckets.maxByOrNull { it.listenedMinutes }
    val topWeekSongs = weekly?.mostPlayedSongs.orEmpty().take(3)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .then(if (spec.isLiquid) Modifier else Modifier.background(MaterialTheme.colorScheme.background))
            .testTag("screen_time_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = if (spec.isLiquid) liquidCardBorder(1.0f) else null,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .pressIconFeedback()
                            .testTag("screen_time_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Screen Time",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Your offline listening duration & insights",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Hero Last 7 Days Listening Duration Card
        item(key = "hero_duration") {
            val shape = RoundedCornerShape(spec.cardCornerRadius)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.3f else 1f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "LAST 7 DAYS LISTENING",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        text = if (listened7dMs > 0L) formatDurationReadable(listened7dMs) else "0m",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${weekly?.totalPlays ?: 0} plays · ${weekly?.uniqueSongsPlayed ?: 0} unique tracks · Avg ${if (avgDailyMs > 0L) formatDurationReadable(avgDailyMs) else "0m"}/day",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 2x2 Key Metrics Grid
        item(key = "metrics_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ScreenTimeMetricCard(
                        label = "Last 24 Hours",
                        value = if (stats.listenedMsLast24h > 0L) formatDurationReadable(stats.listenedMsLast24h) else "0m",
                        icon = Icons.Rounded.History,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    ScreenTimeMetricCard(
                        label = "All-Time Listening",
                        value = if (stats.totalListenedMsAllTime > 0L) formatDurationReadable(stats.totalListenedMsAllTime) else "0m",
                        icon = Icons.Rounded.Schedule,
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ScreenTimeMetricCard(
                        label = "Total Plays",
                        value = stats.totalPlaysAllTime.toString(),
                        icon = Icons.Rounded.GraphicEq,
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                    ScreenTimeMetricCard(
                        label = "Peak Day",
                        value = if ((mostActiveBucket?.listenedMinutes ?: 0f) > 0f) {
                            "${mostActiveBucket?.dayLabel} (${mostActiveBucket?.listenedMinutes?.toInt()}m)"
                        } else "—",
                        icon = Icons.Rounded.CalendarMonth,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Lightweight Daily Bar Chart (zero third-party chart overhead)
        if (buckets.isNotEmpty()) {
            item(key = "daily_chart") {
                DailyListeningBarCard(buckets = buckets)
            }
        }

        // Top 3 tracks contributing to this week's listening time
        if (topWeekSongs.isNotEmpty()) {
            item(key = "top_contributors") {
                val shape = RoundedCornerShape(spec.cardCornerRadius)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.2f else 1f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Most Listened This Week",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val queue = topWeekSongs.map { it.song }
                        topWeekSongs.forEachIndexed { idx, ranked ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .pressBounceClickable(pressedScale = 0.98f) {
                                        onPlaySong(ranked.song, queue)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.width(18.dp),
                                    textAlign = TextAlign.Center,
                                )
                                ArtworkImage(
                                    artworkUri = ranked.song.artworkUri,
                                    contentDescription = ranked.song.title,
                                    sizePx = 128,
                                    crossfadeMillis = 0,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .liquidArtworkRim(10.dp, spec.style),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ranked.song.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${ranked.song.artist} · ${ranked.playCount} plays",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = formatDurationReadable(ranked.listenedMs),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Link to preserved Weekly Summaries archive
        item(key = "weekly_history_link") {
            val shape = RoundedCornerShape(spec.cardCornerRadius)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .pressBounceClickable(pressedScale = 0.98f, onClick = onOpenWeeklyHistory)
                    .testTag("open_weekly_history_button"),
                shape = shape,
                color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.2f else 1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Weekly Summaries Archive",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "View saved 7-day listening snapshots",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenTimeMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val spec = LocalDesignSpec.current
    val shape = RoundedCornerShape(spec.cardCornerRadius)
    Surface(
        modifier = modifier.height(104.dp),
        shape = shape,
        color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.2f else 1f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DailyListeningBarCard(buckets: List<DailyListeningBucket>) {
    val spec = LocalDesignSpec.current
    val maxMin = (buckets.maxOfOrNull { it.listenedMinutes } ?: 0f).coerceAtLeast(1f)
    val shape = RoundedCornerShape(spec.cardCornerRadius)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.2f else 1f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Daily Listening Activity",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                buckets.forEach { bucket ->
                    val fraction = (bucket.listenedMinutes / maxMin).coerceIn(0f, 1f)
                    val barHeightFraction = if (bucket.listenedMinutes > 0f) fraction.coerceAtLeast(0.08f) else 0.04f
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Text(
                            text = if (bucket.listenedMinutes >= 1f) "${bucket.listenedMinutes.toInt()}m" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(80.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(barHeightFraction)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (bucket.listenedMinutes > 0f) {
                                            if (spec.isLiquid) liquidAccentBrush()
                                            else Brush.verticalGradient(
                                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                                                )
                                            )
                                        }
                                    ),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = bucket.dayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Recently Played screen backed strictly by actual Room playback history.
 */
@Composable
fun RecentlyPlayedScreen(
    songs: List<Song>,
    playbackState: PlaybackUiState,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
    BackHandler(onBack = onBack)
    val spec = LocalDesignSpec.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .then(if (spec.isLiquid) Modifier else Modifier.background(MaterialTheme.colorScheme.background))
            .testTag("recently_played_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = if (spec.isLiquid) liquidCardBorder(1.0f) else null,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .pressIconFeedback()
                            .testTag("recently_played_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Recently Played",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${songs.size} ${if (songs.size == 1) "track" else "tracks"} in history",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (songs.isEmpty()) {
            item(key = "empty") {
                val shape = RoundedCornerShape(spec.cardCornerRadius)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = liquidCardBorder(alphaMultiplier = 1.15f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "No recently played songs yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Songs you play will appear here automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                items = songs,
                key = { idx, song -> "recent_hist_${song.id}_$idx" },
                contentType = { _, _ -> "recent_song_row" },
            ) { _, song ->
                SongRowItem(
                    song = song,
                    isCurrent = playbackState.currentSong?.id == song.id,
                    isPlaying = playbackState.isPlaying,
                    onClick = { onPlaySong(song, songs) },
                    onMoreClick = { onSongMoreClick(song) },
                )
            }
        }
    }
}

