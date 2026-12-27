package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.RepeatModeState
import com.example.ui.LibraryUiState
import com.example.ui.PlaybackUiState
import androidx.compose.foundation.border
import com.example.ui.components.liquidCardBorder
import com.example.ui.components.liquidPanelBrush
import com.example.ui.components.liquidSurfaceColor
import com.example.ui.components.pressBounceClickable
import com.example.ui.components.pressIconFeedback
import com.example.ui.theme.AppDesignStyle
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalDesignSpec

@Composable
fun SettingsScreen(
    libraryState: LibraryUiState,
    playbackState: PlaybackUiState,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onSelectDesignStyle: (AppDesignStyle) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleDecorativeAnimations: (Boolean) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onRescanLibrary: () -> Unit,
    onImportAudio: () -> Unit,
    onOpenAbout: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val spec = LocalDesignSpec.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (spec.isLiquid) Modifier
                else Modifier.background(MaterialTheme.colorScheme.background)
            ),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 10.dp,
            bottom = bottomPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Unified Top Bar
        item(key = "settings_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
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
                            .size(48.dp)
                            .pressIconFeedback()
                            .testTag("settings_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Design, theme, library & playback",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 1. Design Style (Featured Liquid Theme + 4 selectable styles with live mini previews)
        item(key = "design_styles") {
            SettingsSectionCard(
                title = "Design & Appearance",
                icon = Icons.Rounded.Style,
            ) {
                Text(
                    text = "Choose one of five distinct interface styles. All your songs, playlists, and statistics stay identical.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val featuredStyle = AppDesignStyle.LIQUID
                    DesignStylePreviewCard(
                        style = featuredStyle,
                        selected = libraryState.designStyle == featuredStyle,
                        onClick = { onSelectDesignStyle(featuredStyle) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("design_style_${featuredStyle.name.lowercase()}"),
                    )
                    AppDesignStyle.entries
                        .filter { it != featuredStyle }
                        .chunked(2)
                        .forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { style ->
                                    DesignStylePreviewCard(
                                        style = style,
                                        selected = libraryState.designStyle == style,
                                        onClick = { onSelectDesignStyle(style) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("design_style_${style.name.lowercase()}"),
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                }
            }
        }

        // 2. Color Theme
        item(key = "color_theme") {
            SettingsSectionCard(
                title = "Color Theme",
                icon = Icons.Rounded.Palette,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ThemeModeTile(
                        label = "Light",
                        icon = Icons.Rounded.LightMode,
                        selected = libraryState.themeMode == AppThemeMode.LIGHT,
                        enabled = libraryState.designStyle != AppDesignStyle.AMOLED_PREMIUM,
                        onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_light_button"),
                    )
                    ThemeModeTile(
                        label = "Dark",
                        icon = Icons.Rounded.DarkMode,
                        selected = libraryState.themeMode == AppThemeMode.DARK,
                        enabled = libraryState.designStyle != AppDesignStyle.AMOLED_PREMIUM,
                        onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_dark_button"),
                    )
                    ThemeModeTile(
                        label = "AMOLED",
                        icon = Icons.Rounded.NightlightRound,
                        selected = libraryState.themeMode == AppThemeMode.AMOLED ||
                            libraryState.designStyle == AppDesignStyle.AMOLED_PREMIUM,
                        enabled = true,
                        onClick = { onSelectThemeMode(AppThemeMode.AMOLED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_amoled_button"),
                    )
                }

                if (libraryState.designStyle == AppDesignStyle.AMOLED_PREMIUM) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "AMOLED Premium locks surfaces to pure black for maximum OLED contrast.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(10.dp))

                SettingsSwitchRow(
                    title = "Material You Dynamic Color",
                    subtitle = "Match app accents to your Android 14 wallpaper",
                    checked = libraryState.dynamicColor,
                    onCheckedChange = onToggleDynamicColor,
                    testTag = "dynamic_color_switch",
                )
            }
        }

        // 3. Animation Settings (NO haptic or vibration controls!)
        item(key = "animation_settings") {
            SettingsSectionCard(
                title = "Animations & Smoothness",
                icon = Icons.Rounded.Animation,
            ) {
                SettingsSwitchRow(
                    title = "Decorative Animations",
                    subtitle = "Enable press feedback, wavy seekbar motion, and equalizer animation. Disable for maximum battery efficiency.",
                    checked = libraryState.decorativeAnimations,
                    onCheckedChange = onToggleDecorativeAnimations,
                    testTag = "decorative_animations_switch",
                )
            }
        }

        // 4. Music Library
        item(key = "library_settings") {
            SettingsSectionCard(
                title = "Music Library",
                icon = Icons.Rounded.LibraryMusic,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LibraryMiniStat("Tracks", libraryState.allSongs.size.toString(), Modifier.weight(1f))
                    LibraryMiniStat("Albums", libraryState.allAlbums.size.toString(), Modifier.weight(1f))
                    LibraryMiniStat("Artists", libraryState.allArtists.size.toString(), Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onRescanLibrary,
                        enabled = !libraryState.isScanning,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .pressIconFeedback(0.96f)
                            .testTag("settings_rescan_button"),
                        shape = RoundedCornerShape(spec.rowCornerRadius),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (libraryState.isScanning) "Scanning..." else "Rescan")
                    }
                    Button(
                        onClick = onImportAudio,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .pressIconFeedback(0.96f)
                            .testTag("settings_import_button"),
                        shape = RoundedCornerShape(spec.rowCornerRadius),
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import")
                    }
                }
            }
        }

        // 5. Playback Preferences
        item(key = "playback_settings") {
            SettingsSectionCard(
                title = "Playback Settings",
                icon = Icons.Rounded.GraphicEq,
            ) {
                SettingsSwitchRow(
                    title = "Shuffle Playback",
                    subtitle = "Play queued tracks in randomized order",
                    checked = playbackState.shuffleEnabled,
                    onCheckedChange = { onToggleShuffle() },
                    testTag = "settings_shuffle_switch",
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(spec.rowCornerRadius))
                        .pressBounceClickable(pressedScale = 0.98f, onClick = onCycleRepeat)
                        .padding(vertical = 8.dp)
                        .testTag("settings_repeat_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Repeat Mode",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = when (playbackState.repeatMode) {
                                RepeatModeState.OFF -> "Stop after current queue ends"
                                RepeatModeState.ALL -> "Loop entire album or queue"
                                RepeatModeState.ONE -> "Repeat current track continuously"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = when (playbackState.repeatMode) {
                                    RepeatModeState.ONE -> Icons.Rounded.RepeatOne
                                    else -> Icons.Rounded.Repeat
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = when (playbackState.repeatMode) {
                                    RepeatModeState.OFF -> "Off"
                                    RepeatModeState.ALL -> "All"
                                    RepeatModeState.ONE -> "One"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Original audio bitrate preserved with direct hardware decoding.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 6. About / App Information
        item(key = "app_info") {
            SettingsSectionCard(
                title = stringResource(R.string.about_title),
                icon = Icons.Rounded.Info,
            ) {
                InfoLine(
                    stringResource(R.string.about_app_name_label),
                    stringResource(R.string.about_app_name_value),
                )
                InfoLine(
                    "Version",
                    "${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                )
                InfoLine(
                    stringResource(R.string.about_publisher_label),
                    stringResource(R.string.about_developer_publisher),
                )
                InfoLine(
                    stringResource(R.string.about_playback_label),
                    stringResource(R.string.about_playback_value),
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(spec.rowCornerRadius))
                        .pressBounceClickable(pressedScale = 0.98f, onClick = onOpenAbout)
                        .padding(vertical = 10.dp, horizontal = 2.dp)
                        .testTag("settings_about_entry_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.about_entry_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.about_entry_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    val spec = LocalDesignSpec.current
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
                .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush()) else Modifier)
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun DesignStylePreviewCard(
    style: AppDesignStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        animationSpec = tween(220),
        label = "style_border",
    )
    val previewBg = when (style) {
        AppDesignStyle.LIQUID -> Brush.linearGradient(listOf(Color(0xFF2B1F3A), Color(0xFF4E232A)))
        AppDesignStyle.MATERIAL_3 -> Brush.linearGradient(listOf(Color(0xFF28224A), Color(0xFF1A1E30)))
        AppDesignStyle.MINIMAL -> Brush.linearGradient(listOf(Color(0xFF1C1C20), Color(0xFF16161A)))
        AppDesignStyle.MODERN -> Brush.linearGradient(listOf(Color(0xFF3E224A), Color(0xFF182C3E)))
        AppDesignStyle.AMOLED_PREMIUM -> Brush.linearGradient(listOf(Color(0xFF000000), Color(0xFF08080A)))
    }
    val corner = when (style) {
        AppDesignStyle.LIQUID -> 22.dp
        AppDesignStyle.MATERIAL_3 -> 16.dp
        AppDesignStyle.MINIMAL -> 10.dp
        AppDesignStyle.MODERN -> 20.dp
        AppDesignStyle.AMOLED_PREMIUM -> 14.dp
    }

    val currentSpec = LocalDesignSpec.current
    Surface(
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(if (currentSpec.isLiquid) 22.dp else 18.dp))
            .pressBounceClickable(pressedScale = 0.96f, onClick = onClick),
        shape = RoundedCornerShape(if (currentSpec.isLiquid) 22.dp else 18.dp),
        color = when {
            selected && currentSpec.isLiquid -> Color(0xFFFF9A8B).copy(alpha = if (currentSpec.isLight) 0.22f else 0.16f)
            selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
            currentSpec.isLiquid -> liquidSurfaceColor(highContrast = false)
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Mini UI schematic preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(corner))
                    .background(previewBg)
                    .then(
                        if (style == AppDesignStyle.LIQUID) {
                            Modifier.border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.42f),
                                        Color(0xFFC8B6FF).copy(alpha = 0.22f),
                                        Color(0xFFFF9A8B).copy(alpha = 0.36f),
                                    )
                                ),
                                shape = RoundedCornerShape(corner),
                            )
                        } else Modifier
                    )
                    .padding(8.dp),
            ) {
                if (style == AppDesignStyle.LIQUID) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .align(Alignment.CenterEnd)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFFF9A8B).copy(alpha = 0.55f), Color.Transparent)
                                ),
                                shape = CircleShape,
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .align(Alignment.TopStart)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFC8B6FF).copy(alpha = 0.48f), Color.Transparent)
                                ),
                                shape = CircleShape,
                            ),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(corner / 2))
                            .background(
                                when (style) {
                                    AppDesignStyle.LIQUID -> Color(0xFFFF9A8B)
                                    AppDesignStyle.MODERN -> Color(0xFFFF8F85)
                                    AppDesignStyle.MINIMAL -> Color(0xFF8C8C96)
                                    AppDesignStyle.AMOLED_PREMIUM -> Color(0xFF282830)
                                    AppDesignStyle.MATERIAL_3 -> Color(0xFF9C8CFF)
                                }
                            ),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.85f)),
                        )
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.45f)),
                        )
                    }
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = style.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ThemeModeTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalDesignSpec.current
    Surface(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(if (spec.isLiquid) 20.dp else 16.dp))
            .pressBounceClickable(enabled = enabled, pressedScale = 0.95f, onClick = onClick),
        shape = RoundedCornerShape(if (spec.isLiquid) 20.dp else 16.dp),
        color = when {
            selected && spec.isLiquid -> MaterialTheme.colorScheme.primary.copy(alpha = if (spec.isLight) 0.24f else 0.22f)
            selected -> MaterialTheme.colorScheme.primaryContainer
            spec.isLiquid -> liquidSurfaceColor(highContrast = false)
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else if (spec.isLiquid) Color.White.copy(alpha = if (spec.isLight) 0.65f else 0.16f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.45f),
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.45f),
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun LibraryMiniStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val spec = LocalDesignSpec.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (spec.isLiquid) 18.dp else 14.dp),
        color = liquidSurfaceColor(highContrast = true, fallback = MaterialTheme.colorScheme.surfaceContainer),
        border = if (spec.isLiquid) liquidCardBorder(0.95f) else null,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
