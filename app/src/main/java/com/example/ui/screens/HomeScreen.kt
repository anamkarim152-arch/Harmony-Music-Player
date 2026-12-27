package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Song
import com.example.ui.LibraryUiState
import com.example.ui.PlaybackUiState
import com.example.ui.components.ArtworkImage
import com.example.ui.components.PlayingEqualizerBars
import com.example.ui.components.liquidAccentBrush
import com.example.ui.components.liquidArtworkRim
import com.example.ui.components.liquidCardBorder
import com.example.ui.components.liquidPanelBrush
import com.example.ui.components.liquidSurfaceColor
import com.example.ui.components.pressBounceClickable
import com.example.ui.components.pressIconFeedback
import com.example.ui.theme.LocalDesignSpec

/**
 * HarmonyMusicPlayer V12 Home Screen — strictly 5 focused sections:
 * 1. Harmony Header (title, subtitle, Search, Refresh)
 * 2. Quick Access Pills (Top Tracks, Favorites with dynamic count, Screen Time)
 * 3. Now Playing / Continue Listening Card (real Media3 / listening history state)
 * 4. Your Library (3 compact rows: Recently Played, Playlists, All Songs)
 * 5. Listening Insight (Last 7 Days — Total Listening Time only)
 */
@Composable
fun HomeScreen(
    libraryState: LibraryUiState,
    playbackState: PlaybackUiState,
    listState: LazyListState,
    bottomPadding: PaddingValues,
    onPlaySong: (Song, List<Song>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenTopTracks: () -> Unit,
    onOpenScreenTime: () -> Unit,
    onOpenRecentlyPlayed: () -> Unit,
    onOpenPlaylistsTab: () -> Unit,
    onOpenAllSongsTab: () -> Unit,
    onImportAudio: () -> Unit,
    onRescanLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stats = libraryState.homeStats
    val favoritesCount = libraryState.favoriteSongIds.size
    val totalListened7dMs = stats.weeklySummary?.totalListenedMs ?: 0L
    val recentlyPlayedSongs = stats.recentlyPlayed
    val lastPlayedSong = recentlyPlayedSongs.firstOrNull()
    val featuredSong = playbackState.currentSong ?: lastPlayedSong
    val featuredIsCurrent = featuredSong != null && playbackState.currentSong?.id == featuredSong.id
    val featuredIsPlaying = featuredIsCurrent && playbackState.isPlaying

    val featuredQueue = remember(recentlyPlayedSongs, featuredSong) {
        when {
            recentlyPlayedSongs.isNotEmpty() -> recentlyPlayedSongs
            featuredSong != null -> listOf(featuredSong)
            else -> emptyList()
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_v12"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Harmony Header
        item(key = "v12_header") {
            HarmonyHomeHeader(
                isScanning = libraryState.isScanning,
                onSearchClick = onOpenSearch,
                onRefreshClick = onRescanLibrary,
            )
        }

        // 2. Quick Access Pills (EXACTLY 3: Top Tracks, Favorites, Screen Time)
        item(key = "v12_quick_pills") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_quick_pills_row"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                QuickAccessPill(
                    label = "Top Tracks",
                    icon = Icons.Rounded.TrendingUp,
                    accent = MaterialTheme.colorScheme.primary,
                    highlighted = true,
                    badge = null,
                    onClick = onOpenTopTracks,
                    modifier = Modifier
                        .weight(1.00f)
                        .testTag("pill_top_tracks"),
                )
                QuickAccessPill(
                    label = "Favorites",
                    icon = Icons.Rounded.Favorite,
                    accent = MaterialTheme.colorScheme.secondary,
                    highlighted = false,
                    badge = favoritesCount.toString(),
                    onClick = onOpenFavorites,
                    modifier = Modifier
                        .weight(1.12f)
                        .testTag("pill_favorites"),
                )
                QuickAccessPill(
                    label = "Screen Time",
                    icon = Icons.Rounded.Schedule,
                    accent = MaterialTheme.colorScheme.tertiary,
                    highlighted = false,
                    badge = null,
                    onClick = onOpenScreenTime,
                    modifier = Modifier
                        .weight(1.06f)
                        .testTag("pill_screen_time"),
                )
            }
        }

        // 3. Now Playing / Continue Listening Card
        item(key = "v12_continue_listening") {
            if (featuredSong != null) {
                HomeNowPlayingCard(
                    song = featuredSong,
                    isCurrent = featuredIsCurrent,
                    isPlaying = featuredIsPlaying,
                    onCardClick = {
                        if (featuredIsCurrent) onOpenNowPlaying()
                        else onPlaySong(featuredSong, featuredQueue)
                    },
                    onPlayClick = {
                        if (featuredIsCurrent) onTogglePlayPause()
                        else onPlaySong(featuredSong, featuredQueue)
                    },
                )
            } else {
                HomeEmptyListeningCard(
                    hasSongs = libraryState.allSongs.isNotEmpty(),
                    onBrowseLibrary = onOpenAllSongsTab,
                    onImportAudio = onImportAudio,
                )
            }
        }

        // 4. Your Library (EXACTLY 3 compact shortcut rows: Recently Played, Playlists, All Songs)
        item(key = "v12_your_library") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Your Library",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
                YourLibraryShortcutGroup(
                    lastPlayedSong = lastPlayedSong,
                    recentlyPlayedCount = recentlyPlayedSongs.size,
                    playlistCount = libraryState.playlists.size,
                    songCount = libraryState.allSongs.size,
                    onRecentlyPlayedClick = onOpenRecentlyPlayed,
                    onPlaylistsClick = onOpenPlaylistsTab,
                    onAllSongsClick = onOpenAllSongsTab,
                )
            }
        }

        // 5. Listening Insight (Last 7 Days — Total Listening Time only)
        item(key = "v12_listening_insight") {
            ListeningInsightCard(
                totalListened7dMs = totalListened7dMs,
                onClick = onOpenScreenTime,
            )
        }
    }
}

@Composable
private fun HarmonyHomeHeader(
    isScanning: Boolean,
    onSearchClick: () -> Unit,
    onRefreshClick: () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val actionBg = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent
    val actionBorder = if (spec.isLiquid) liquidCardBorder(alphaMultiplier = 1.05f) else null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Harmony",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Your music, your space.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HeaderIconButton(
                bgColor = actionBg,
                border = actionBorder,
                onClick = onSearchClick,
                contentDescription = "Search music library",
                testTag = "home_search_button",
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(21.dp),
                )
            }

            HeaderIconButton(
                bgColor = actionBg,
                border = actionBorder,
                enabled = !isScanning,
                onClick = onRefreshClick,
                contentDescription = "Rescan library",
                testTag = "home_rescan_button",
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderIconButton(
    bgColor: Color,
    border: androidx.compose.foundation.BorderStroke?,
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = bgColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = border,
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .size(48.dp)
                .pressIconFeedback()
                .testTag(testTag),
        ) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}

@Composable
private fun QuickAccessPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    highlighted: Boolean,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalDesignSpec.current
    val useLiquidAccent = highlighted && spec.isLiquid
    val containerColor = when {
        spec.isLiquid -> Color.Transparent
        highlighted -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fgColor = when {
        useLiquidAccent -> Color(0xFF280D16)
        highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val iconColor = when {
        useLiquidAccent -> Color(0xFF280D16)
        highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> accent
    }
    val border = when {
        useLiquidAccent -> null
        spec.isLiquid -> liquidCardBorder(alphaMultiplier = 1.2f)
        else -> null
    }

    Surface(
        modifier = modifier
            .height(50.dp)
            .clip(CircleShape)
            .pressBounceClickable(pressedScale = 0.96f, onClick = onClick),
        shape = CircleShape,
        color = containerColor,
        contentColor = fgColor,
        border = border,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    when {
                        useLiquidAccent -> Modifier.background(liquidAccentBrush())
                        spec.isLiquid -> Modifier.background(liquidPanelBrush(highContrast = true))
                        else -> Modifier
                    }
                )
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    letterSpacing = (-0.1).sp,
                    fontWeight = FontWeight.SemiBold,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                color = fgColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (!badge.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                        .clip(CircleShape)
                        .background(
                            if (useLiquidAccent) Color(0xFF280D16).copy(alpha = 0.16f)
                            else accent.copy(alpha = if (spec.isLight) 0.16f else 0.22f)
                        )
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 10.sp,
                            fontWeight = FontWeight.Bold,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        color = fgColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeNowPlayingCard(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onCardClick: () -> Unit,
    onPlayClick: () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val shape = RoundedCornerShape(spec.cardCornerRadius + 2.dp)
    val artRadius = spec.artworkCornerRadius + 6.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .pressBounceClickable(pressedScale = 0.985f, onClick = onCardClick)
            .testTag("home_continue_listening_card"),
        shape = shape,
        color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.3f else 1f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (spec.isLiquid) {
                        Modifier.background(liquidPanelBrush(highContrast = true))
                    } else {
                        Modifier.background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                                )
                            )
                        )
                    }
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                if (isPlaying) {
                    PlayingEqualizerBars(
                        isPlaying = true,
                        color = MaterialTheme.colorScheme.primary,
                        maxHeight = 12.dp,
                    )
                }
                Text(
                    text = if (isPlaying) "NOW PLAYING" else "CONTINUE LISTENING",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.0.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ArtworkImage(
                    artworkUri = song.artworkUri,
                    contentDescription = "${song.title} album art",
                    sizePx = 320,
                    crossfadeMillis = 0,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(artRadius))
                        .liquidArtworkRim(artRadius, spec.style),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .size(56.dp)
                        .pressIconFeedback(0.90f)
                        .testTag("home_continue_play_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (spec.isLiquid) liquidAccentBrush()
                                else Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.primary,
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else if (isCurrent) "Resume" else "Play",
                            tint = if (spec.isLiquid) Color(0xFF280D16) else MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeEmptyListeningCard(
    hasSongs: Boolean,
    onBrowseLibrary: () -> Unit,
    onImportAudio: () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val shape = RoundedCornerShape(spec.cardCornerRadius + 2.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .pressBounceClickable(
                pressedScale = 0.985f,
                onClick = if (hasSongs) onBrowseLibrary else onImportAudio,
            )
            .testTag("home_empty_listening_card"),
        shape = shape,
        color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.2f else 1f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (spec.isLiquid) liquidAccentBrush()
                        else Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = null,
                    tint = if (spec.isLiquid) Color(0xFF280D16) else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "CONTINUE LISTENING",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.0.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = if (hasSongs) "Start playing from your library" else "Add local music to get started",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                )
                Text(
                    text = if (hasSongs) {
                        "Your most recently played song will appear here."
                    } else {
                        "Tap here to import offline audio files from your device."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun YourLibraryShortcutGroup(
    lastPlayedSong: Song?,
    recentlyPlayedCount: Int,
    playlistCount: Int,
    songCount: Int,
    onRecentlyPlayedClick: () -> Unit,
    onPlaylistsClick: () -> Unit,
    onAllSongsClick: () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val shape = RoundedCornerShape(spec.cardCornerRadius)
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (spec.isLiquid) 0.45f else 0.35f)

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
                .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier),
        ) {
            LibraryShortcutRow(
                title = "Recently Played",
                subtitle = when {
                    lastPlayedSong != null -> lastPlayedSong.title
                    recentlyPlayedCount > 0 -> "$recentlyPlayedCount tracks"
                    else -> "Your playback history"
                },
                leading = {
                    if (lastPlayedSong != null) {
                        ArtworkImage(
                            artworkUri = lastPlayedSong.artworkUri,
                            contentDescription = "Recently played artwork",
                            sizePx = 128,
                            crossfadeMillis = 0,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .liquidArtworkRim(12.dp, spec.style),
                        )
                    } else {
                        LibraryIconTile(
                            icon = Icons.Rounded.History,
                            accent = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                onClick = onRecentlyPlayedClick,
                testTag = "home_library_recently_played",
            )

            HorizontalDivider(
                color = dividerColor,
                thickness = 0.75.dp,
                modifier = Modifier.padding(start = 72.dp, end = 16.dp),
            )

            LibraryShortcutRow(
                title = "Playlists",
                subtitle = "$playlistCount ${if (playlistCount == 1) "playlist" else "playlists"}",
                leading = {
                    LibraryIconTile(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        accent = MaterialTheme.colorScheme.secondary,
                    )
                },
                onClick = onPlaylistsClick,
                testTag = "home_library_playlists",
            )

            HorizontalDivider(
                color = dividerColor,
                thickness = 0.75.dp,
                modifier = Modifier.padding(start = 72.dp, end = 16.dp),
            )

            LibraryShortcutRow(
                title = "All Songs",
                subtitle = "$songCount offline ${if (songCount == 1) "track" else "tracks"}",
                leading = {
                    LibraryIconTile(
                        icon = Icons.Rounded.LibraryMusic,
                        accent = MaterialTheme.colorScheme.tertiary,
                    )
                },
                onClick = onAllSongsClick,
                testTag = "home_library_all_songs",
            )
        }
    }
}

@Composable
private fun LibraryShortcutRow(
    title: String,
    subtitle: String,
    leading: @Composable () -> Unit,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .pressBounceClickable(pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        leading()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun LibraryIconTile(
    icon: ImageVector,
    accent: Color,
) {
    val spec = LocalDesignSpec.current
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = if (spec.isLight) 0.16f else 0.22f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun ListeningInsightCard(
    totalListened7dMs: Long,
    onClick: () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val shape = RoundedCornerShape(spec.cardCornerRadius)
    val durationLabel = remember(totalListened7dMs) {
        formatListeningInsight(totalListened7dMs)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .pressBounceClickable(pressedScale = 0.985f, onClick = onClick)
            .testTag("home_listening_insight_card"),
        shape = shape,
        color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.2f else 1f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = if (spec.isLight) 0.16f else 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Listening Insight",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Last 7 Days — Total Listening Time",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = durationLabel,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

private fun formatListeningInsight(ms: Long): String {
    if (ms <= 0L) return "0m"
    val totalMinutes = ms / 60_000L
    if (totalMinutes < 1L) return "<1m"
    val hours = totalMinutes / 60L
    val mins = totalMinutes % 60L
    return when {
        hours > 0L && mins > 0L -> "${hours}h ${mins}m"
        hours > 0L -> "${hours}h"
        else -> "${mins}m"
    }
}
