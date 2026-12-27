package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.example.data.Song
import com.example.data.SongSortOrder
import com.example.ui.LibraryUiState
import com.example.ui.PlaybackUiState
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import com.example.ui.components.EmptyLibraryCard
import com.example.ui.components.SongRowItem
import com.example.ui.components.liquidCardBorder
import com.example.ui.components.liquidPanelBrush
import com.example.ui.components.liquidSurfaceColor
import com.example.ui.components.pressBounceClickable
import com.example.ui.components.pressIconFeedback
import com.example.ui.theme.LocalDesignSpec

/**
 * Reference Image 2 recreation:
 * - Large rounded charcoal top search bar with menu icon and "Search your music" placeholder
 * - Sort order dropdown selector on the left + Shuffle button on the right
 * - Uniform fixed-height (68.dp) song rows with clean artwork and active equalizer on right
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllSongsScreen(
    libraryState: LibraryUiState,
    playbackState: PlaybackUiState,
    listState: LazyListState,
    bottomPadding: PaddingValues,
    onSearchChange: (String) -> Unit,
    onSortChange: (SongSortOrder) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onPlayAll: (List<Song>, Boolean) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    onOpenSettings: () -> Unit,
    onGrantPermission: () -> Unit,
    onImportAudio: () -> Unit,
    onRescanLibrary: () -> Unit,
    searchFocusRequestId: Int = 0,
    modifier: Modifier = Modifier,
) {
    val spec = LocalDesignSpec.current
    var showSortMenu by remember { mutableStateOf(false) }
    var showDrawerSheet by remember { mutableStateOf(false) }
    // Synchronous local state prevents cursor jump/reversal caused by async StateFlow round-trips
    var localQuery by remember { mutableStateOf(libraryState.songSearchQuery) }
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(searchFocusRequestId) {
        if (searchFocusRequestId > 0) {
            delay(120)
            runCatching {
                searchFocusRequester.requestFocus()
                keyboardController?.show()
            }
        }
    }

    val filteredSongs by remember(libraryState.allSongs, localQuery) {
        derivedStateOf {
            val q = localQuery.trim()
            if (q.isEmpty()) libraryState.allSongs
            else libraryState.allSongs.filter { song ->
                song.title.contains(q, ignoreCase = true) ||
                    song.artist.contains(q, ignoreCase = true) ||
                    song.album.contains(q, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Large rounded search bar — translucent Liquid Glass capsule in Liquid Theme
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = CircleShape,
            color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.3f else 1f)
                ?: BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = true)) else Modifier)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { showDrawerSheet = true },
                    modifier = Modifier
                        .size(48.dp)
                        .pressIconFeedback()
                        .testTag("songs_menu_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (localQuery.isEmpty()) {
                        Text(
                            text = "Search your music",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    BasicTextField(
                        value = localQuery,
                        onValueChange = { updated ->
                            localQuery = updated
                            onSearchChange(updated)
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester)
                            .testTag("all_songs_search_input"),
                    )
                }

                if (localQuery.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            localQuery = ""
                            onSearchChange("")
                        },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .pressIconFeedback()
                            .testTag("all_songs_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Sort Selector (left) & Shuffle button (right) — Reference Image 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box {
                Surface(
                    shape = CircleShape,
                    color = if (spec.isLiquid) liquidSurfaceColor(highContrast = false) else Color.Transparent,
                    border = if (spec.isLiquid) liquidCardBorder(0.95f) else null,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .pressBounceClickable(pressedScale = 0.96f) { showSortMenu = true }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("songs_sort_selector"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = libraryState.songSortOrder.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "Change sort order",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    }
                }

                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false },
                    containerColor = liquidSurfaceColor(highContrast = true, fallback = MaterialTheme.colorScheme.surfaceContainerHigh),
                ) {
                    SongSortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = order.label,
                                    color = if (libraryState.songSortOrder == order) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            },
                            onClick = {
                                onSortChange(order)
                                showSortMenu = false
                            },
                        )
                    }
                }
            }

            if (filteredSongs.isNotEmpty()) {
                Surface(
                    shape = CircleShape,
                    color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                    border = if (spec.isLiquid) liquidCardBorder(1.05f) else null,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .pressBounceClickable(pressedScale = 0.94f) {
                                onPlayAll(filteredSongs, true)
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("shuffle_all_songs_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Shuffle",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle all songs",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        if (libraryState.allSongs.isEmpty()) {
            LazyColumn(
                contentPadding = PaddingValues(
                    top = 8.dp,
                    bottom = bottomPadding.calculateBottomPadding() + 20.dp,
                ),
            ) {
                item {
                    EmptyLibraryCard(
                        hasPermission = libraryState.hasAudioPermission,
                        isScanning = libraryState.isScanning,
                        onGrantPermission = onGrantPermission,
                        onImportFiles = onImportAudio,
                        onRescan = onRescanLibrary,
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(
                    bottom = bottomPadding.calculateBottomPadding() + 16.dp,
                ),
            ) {
                items(
                    items = filteredSongs,
                    key = { it.id },
                    contentType = { "song_row" },
                ) { song ->
                    SongRowItem(
                        song = song,
                        isCurrent = playbackState.currentSong?.id == song.id,
                        isPlaying = playbackState.isPlaying,
                        onClick = { onPlaySong(song, filteredSongs) },
                        onMoreClick = { onSongMoreClick(song) },
                    )
                }
                if (filteredSongs.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No matching songs found",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDrawerSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showDrawerSheet = false },
            sheetState = sheetState,
            containerColor = if (spec.isLiquid) Color(0xFF1E152B).copy(alpha = 0.92f) else MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = "HarmonyMusicPlayer",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "${libraryState.allSongs.size} offline tracks · Version 12.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showDrawerSheet = false
                            onRescanLibrary()
                        }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("Rescan Local Library", style = MaterialTheme.typography.titleMedium)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showDrawerSheet = false
                            onImportAudio()
                        }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("Import Audio Files", style = MaterialTheme.typography.titleMedium)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showDrawerSheet = false
                            onOpenSettings()
                        }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("Settings & Design Styles", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
