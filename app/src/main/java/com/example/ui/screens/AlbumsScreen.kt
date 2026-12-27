package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Album
import com.example.data.AlbumSortOrder
import com.example.ui.LibraryUiState
import com.example.ui.components.ArtworkImage
import com.example.ui.components.EmptyLibraryCard
import com.example.ui.components.liquidAccentBrush
import com.example.ui.components.liquidCardBorder
import com.example.ui.components.liquidPanelBrush
import com.example.ui.components.liquidSurfaceColor
import com.example.ui.components.pressBounceClickable
import com.example.ui.components.pressIconFeedback
import com.example.ui.theme.LocalDesignSpec

@Composable
fun AlbumsScreen(
    libraryState: LibraryUiState,
    albumGridState: LazyGridState,
    bottomPadding: PaddingValues,
    onSearchChange: (String) -> Unit,
    onSortChange: (AlbumSortOrder) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onPlayAlbum: (Album) -> Unit,
    onOpenSettings: () -> Unit,
    onGrantPermission: () -> Unit,
    onImportAudio: () -> Unit,
    onRescanLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalDesignSpec.current
    // Synchronous local state prevents cursor jump/reversal from async flowOn round-trips
    var localQuery by remember { mutableStateOf(libraryState.albumSearchQuery) }
    val filteredAlbums by remember(libraryState.allAlbums, localQuery) {
        derivedStateOf {
            val q = localQuery.trim()
            if (q.isEmpty()) libraryState.allAlbums
            else libraryState.allAlbums.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.artist.contains(q, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Albums",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${filteredAlbums.size} albums",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = CircleShape,
                color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                border = if (spec.isLiquid) liquidCardBorder(0.95f) else null,
            ) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .pressIconFeedback()
                        .testTag("albums_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Open Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = localQuery,
            onValueChange = { updated ->
                localQuery = updated
                onSearchChange(updated)
            },
            placeholder = {
                Text(
                    "Search albums...",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailingIcon = {
                if (localQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        localQuery = ""
                        onSearchChange("")
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = liquidSurfaceColor(highContrast = true),
                unfocusedContainerColor = liquidSurfaceColor(highContrast = false),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = if (spec.isLiquid) {
                    Color.White.copy(alpha = if (spec.isLight) 0.72f else 0.24f)
                } else {
                    Color.Transparent
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("albums_search_input"),
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(AlbumSortOrder.entries, key = { it.name }) { order ->
                FilterChip(
                    selected = libraryState.albumSortOrder == order,
                    onClick = { onSortChange(order) },
                    shape = CircleShape,
                    colors = if (spec.isLiquid) {
                        FilterChipDefaults.filterChipColors(
                            containerColor = liquidSurfaceColor(highContrast = false),
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.26f),
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                        )
                    } else {
                        FilterChipDefaults.filterChipColors()
                    },
                    border = if (spec.isLiquid) {
                        FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = libraryState.albumSortOrder == order,
                            borderColor = Color.White.copy(alpha = if (spec.isLight) 0.65f else 0.16f),
                            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                        )
                    } else {
                        FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = libraryState.albumSortOrder == order,
                        )
                    },
                    label = { Text(order.label, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }

        if (libraryState.allSongs.isEmpty()) {
            LazyColumn(
                contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 20.dp),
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
            LazyVerticalGrid(
                state = albumGridState,
                columns = GridCells.Adaptive(minSize = 156.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(
                    top = 2.dp,
                    bottom = bottomPadding.calculateBottomPadding() + 20.dp,
                ),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    items = filteredAlbums,
                    key = { it.id },
                    contentType = { "album_card" },
                ) { album ->
                    AlbumGridCard(
                        album = album,
                        onClick = { onAlbumClick(album) },
                        onPlayClick = { onPlayAlbum(album) },
                    )
                }
                if (filteredAlbums.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No matching albums",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumGridCard(
    album: Album,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val shape = RoundedCornerShape(spec.cardCornerRadius)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .pressBounceClickable(pressedScale = 0.97f, onClick = onClick)
            .testTag("album_card_${album.id}"),
        shape = shape,
        color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.2f else 1f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush()) else Modifier),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(topStart = spec.cardCornerRadius, topEnd = spec.cardCornerRadius)),
            ) {
                ArtworkImage(
                    artworkUri = album.artworkUri,
                    contentDescription = "${album.name} album art",
                    sizePx = 360,
                    crossfadeMillis = 0,
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.68f),
                ) {
                    Text(
                        text = "${album.songCount} ${if (album.songCount == 1) "song" else "songs"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(48.dp)
                        .pressIconFeedback(),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (spec.isLiquid) liquidAccentBrush()
                                else Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary))
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play ${album.name}",
                            tint = if (spec.isLiquid) Color(0xFF280D16) else MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = album.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = album.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
