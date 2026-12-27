package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Album
import com.example.data.Artist
import com.example.data.Playlist
import com.example.data.Song
import com.example.data.db.WeeklyReportEntity
import com.example.data.formatDurationReadable
import com.example.ui.PlaybackUiState
import com.example.ui.components.ArtworkImage
import com.example.ui.components.SongRowItem
import com.example.ui.components.liquidAccentBrush
import com.example.ui.components.liquidArtworkRim
import com.example.ui.components.liquidCardBorder
import com.example.ui.components.liquidPanelBrush
import com.example.ui.components.liquidSurfaceColor
import com.example.ui.components.pressIconFeedback
import com.example.ui.theme.LocalDesignSpec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AlbumDetailScreen(
    album: Album,
    playbackState: PlaybackUiState,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onPlayAlbum: (Album, Boolean) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
    BackHandler(onBack = onBack)
    val spec = LocalDesignSpec.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .then(if (spec.isLiquid) Modifier else Modifier.background(MaterialTheme.colorScheme.background)),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 28.dp),
    ) {
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            if (spec.isLiquid) {
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = if (spec.isLight) 0.22f else 0.16f),
                                    Color.Transparent,
                                )
                            } else {
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    MaterialTheme.colorScheme.background,
                                )
                            }
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                            border = if (spec.isLiquid) liquidCardBorder(0.95f) else null,
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .pressIconFeedback()
                                    .testTag("detail_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                )
                            }
                        }
                    }

                    ArtworkImage(
                        artworkUri = album.artworkUri,
                        contentDescription = album.name,
                        modifier = Modifier
                            .size(210.dp)
                            .shadow(if (spec.isLiquid) 14.dp else 20.dp, RoundedCornerShape(28.dp))
                            .clip(RoundedCornerShape(28.dp))
                            .liquidArtworkRim(28.dp, spec.style),
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = album.name,
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = album.artist,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val yearText = if (album.year > 0) "${album.year} · " else ""
                    Text(
                        text = "$yearText${album.songCount} ${if (album.songCount == 1) "song" else "songs"} · ${formatDurationReadable(album.totalDurationMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Button(
                            onClick = { onPlayAlbum(album, false) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .pressIconFeedback(0.96f)
                                .testTag("album_play_all_button"),
                            shape = RoundedCornerShape(if (spec.isLiquid) 25.dp else 16.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play All")
                        }
                        FilledTonalButton(
                            onClick = { onPlayAlbum(album, true) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .pressIconFeedback(0.96f)
                                .testTag("album_shuffle_button"),
                            shape = RoundedCornerShape(if (spec.isLiquid) 25.dp else 16.dp),
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shuffle")
                        }
                    }
                }
            }
        }

        itemsIndexed(album.songs, key = { _, s -> s.id }) { index, song ->
            Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                SongRowItem(
                    song = song,
                    isCurrent = playbackState.currentSong?.id == song.id,
                    isPlaying = playbackState.isPlaying,
                    leadingIndex = if (song.trackNumber > 0) song.trackNumber else index + 1,
                    showArtwork = false,
                    onClick = { onPlaySong(song, album.songs) },
                    onMoreClick = { onSongMoreClick(song) },
                )
            }
        }
    }
}

@Composable
fun ArtistDetailScreen(
    artist: Artist,
    playbackState: PlaybackUiState,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onPlayAll: (List<Song>, Boolean) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
    BackHandler(onBack = onBack)
    val spec = LocalDesignSpec.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .then(if (spec.isLiquid) Modifier else Modifier.background(MaterialTheme.colorScheme.background)),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 28.dp),
    ) {
        item(key = "artist_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            if (spec.isLiquid) {
                                listOf(
                                    MaterialTheme.colorScheme.secondary.copy(alpha = if (spec.isLight) 0.22f else 0.16f),
                                    Color.Transparent,
                                )
                            } else {
                                listOf(
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    MaterialTheme.colorScheme.background,
                                )
                            }
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
                ArtworkImage(
                    artworkUri = artist.artworkUri,
                    contentDescription = artist.name,
                    modifier = Modifier
                        .size(164.dp)
                        .clip(CircleShape),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = artist.name,
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${artist.albumCount} albums · ${artist.songCount} songs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { onPlayAll(artist.songs, false) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play All")
                    }
                    FilledTonalButton(
                        onClick = { onPlayAll(artist.songs, true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Shuffle")
                    }
                }
            }
        }
        itemsIndexed(artist.songs, key = { _, s -> s.id }) { _, song ->
            Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                SongRowItem(
                    song = song,
                    isCurrent = playbackState.currentSong?.id == song.id,
                    isPlaying = playbackState.isPlaying,
                    onClick = { onPlaySong(song, artist.songs) },
                    onMoreClick = { onSongMoreClick(song) },
                )
            }
        }
    }
}

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist,
    playbackState: PlaybackUiState,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onPlayAll: (List<Song>, Boolean) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
    BackHandler(onBack = onBack)
    val spec = LocalDesignSpec.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .then(if (spec.isLiquid) Modifier else Modifier.background(MaterialTheme.colorScheme.background)),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 28.dp),
    ) {
        item(key = "pl_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            if (spec.isLiquid) {
                                listOf(
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = if (spec.isLight) 0.20f else 0.14f),
                                    Color.Transparent,
                                )
                            } else {
                                listOf(
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                                    MaterialTheme.colorScheme.background,
                                )
                            }
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                        border = if (spec.isLiquid) liquidCardBorder(0.95f) else null,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.pressIconFeedback(),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                    if (!playlist.isSystem) {
                        Surface(
                            shape = CircleShape,
                            color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                            border = if (spec.isLiquid) liquidCardBorder(0.95f) else null,
                        ) {
                            IconButton(
                                onClick = {
                                    onDeletePlaylist(playlist.id)
                                    onBack()
                                },
                                modifier = Modifier.pressIconFeedback(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete playlist",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            if (spec.isLiquid) liquidAccentBrush()
                            else Brush.linearGradient(listOf(Color(0xFF4B213A), Color(0xFF9C415A)))
                        )
                        .liquidArtworkRim(28.dp, spec.style),
                    contentAlignment = Alignment.Center,
                ) {
                    if (playlist.artworkUri != null) {
                        ArtworkImage(
                            artworkUri = playlist.artworkUri,
                            contentDescription = playlist.name,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = if (spec.isLiquid) Color(0xFF280D16) else Color.White,
                            modifier = Modifier.size(56.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(playlist.name, style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "${playlist.songCount} ${if (playlist.songCount == 1) "track" else "tracks"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (playlist.songs.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Button(
                            onClick = { onPlayAll(playlist.songs, false) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .pressIconFeedback(0.96f),
                            shape = RoundedCornerShape(if (spec.isLiquid) 24.dp else 16.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play All")
                        }
                        FilledTonalButton(
                            onClick = { onPlayAll(playlist.songs, true) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .pressIconFeedback(0.96f),
                            shape = RoundedCornerShape(if (spec.isLiquid) 24.dp else 16.dp),
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shuffle")
                        }
                    }
                }
            }
        }
        if (playlist.songs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Tap the menu icon on any song to add it here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            itemsIndexed(playlist.songs, key = { _, s -> s.id }) { _, song ->
                Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SongRowItem(
                        song = song,
                        isCurrent = playbackState.currentSong?.id == song.id,
                        isPlaying = playbackState.isPlaying,
                        onClick = { onPlaySong(song, playlist.songs) },
                        onMoreClick = { onSongMoreClick(song) },
                    )
                }
            }
        }
    }
}

@Composable
fun WeeklyHistoryScreen(
    reports: List<WeeklyReportEntity>,
    allSongs: List<Song>,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val spec = LocalDesignSpec.current
    val songMap = allSongs.associateBy { it.id }
    val dateFmt = SimpleDateFormat("MMM d", Locale.getDefault())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .then(if (spec.isLiquid) Modifier else Modifier.background(MaterialTheme.colorScheme.background)),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                    border = if (spec.isLiquid) liquidCardBorder(0.95f) else null,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.pressIconFeedback(),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Weekly Summaries", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Generated automatically every 7 days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (reports.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(spec.cardCornerRadius),
                    color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.2f else 1f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush()) else Modifier)
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp),
                        )
                        Text("First report coming soon", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Keep playing offline tracks — Harmony automatically saves a snapshot of your top music every 7 days.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            itemsIndexed(reports, key = { _, r -> r.id }) { _, report ->
                val topSong = report.topSongId?.let { songMap[it] }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(spec.cardCornerRadius),
                    color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.2f else 1f)
                        ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush()) else Modifier)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${dateFmt.format(Date(report.weekStartMs))} – ${dateFmt.format(Date(report.weekEndMs))}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            Column {
                                Text("${report.totalPlays}", style = MaterialTheme.typography.headlineSmall)
                                Text("plays", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column {
                                Text(formatDurationReadable(report.totalListenedMs), style = MaterialTheme.typography.headlineSmall)
                                Text("listened", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column {
                                Text("${report.uniqueSongsPlayed}", style = MaterialTheme.typography.headlineSmall)
                                Text("tracks", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (topSong != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ArtworkImage(
                                    artworkUri = topSong.artworkUri,
                                    contentDescription = topSong.title,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "Top track · ${topSong.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        topSong.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
