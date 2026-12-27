package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.abs
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.data.Song
import com.example.playback.HarmonyPlaybackService
import com.example.ui.DetailDestination
import com.example.ui.HarmonyViewModel
import com.example.ui.PrimaryTab
import com.example.ui.components.M3EmphasizedAccelerate
import com.example.ui.components.M3EmphasizedDecelerate
import com.example.ui.components.M3SnappyEasing
import com.example.ui.components.M3StandardEasing
import com.example.ui.components.MINI_PLAYER_TOTAL_HEIGHT
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.SongOptionsSheet
import com.example.ui.components.liquidAppBackdrop
import com.example.ui.components.liquidCardBorder
import com.example.ui.components.liquidPanelBrush
import com.example.ui.components.pressIconFeedback
import com.example.ui.theme.LocalDesignSpec
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.AlbumsScreen
import com.example.ui.screens.AllSongsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.RecentlyPlayedScreen
import com.example.ui.screens.ScreenTimeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TopTracks7DaysScreen
import com.example.ui.screens.WeeklyHistoryScreen
import com.example.ui.theme.HarmonyMusicTheme

class MainActivity : ComponentActivity() {
    private val viewModel: HarmonyViewModel by viewModels()
    private val openNowPlayingSignal = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent?.getBooleanExtra(HarmonyPlaybackService.EXTRA_OPEN_NOW_PLAYING, false) == true) {
            openNowPlayingSignal.value = true
        }
        setContent {
            val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
            val openSignal by openNowPlayingSignal

            HarmonyMusicTheme(
                themeMode = libraryState.themeMode,
                designStyle = libraryState.designStyle,
                decorativeAnimations = libraryState.decorativeAnimations,
                dynamicColor = libraryState.dynamicColor,
            ) {
                HarmonyAppRoot(
                    viewModel = viewModel,
                    openNowPlayingRequest = openSignal,
                    onConsumeOpenRequest = { openNowPlayingSignal.value = false },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(HarmonyPlaybackService.EXTRA_OPEN_NOW_PLAYING, false)) {
            openNowPlayingSignal.value = true
        }
    }
}

private data class NavDestination(
    val tab: PrimaryTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

// V4.0: Exactly 4 evenly distributed primary destinations (Artists removed)
private val primaryDestinations = listOf(
    NavDestination(
        tab = PrimaryTab.HOME,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home",
    ),
    NavDestination(
        tab = PrimaryTab.ALBUMS,
        label = "Albums",
        selectedIcon = Icons.Rounded.Album,
        unselectedIcon = Icons.Outlined.Album,
        testTag = "nav_albums",
    ),
    NavDestination(
        tab = PrimaryTab.SONGS,
        label = "Songs",
        selectedIcon = Icons.Rounded.MusicNote,
        unselectedIcon = Icons.Outlined.MusicNote,
        testTag = "nav_songs",
    ),
    NavDestination(
        tab = PrimaryTab.PLAYLISTS,
        label = "Playlists",
        selectedIcon = Icons.AutoMirrored.Rounded.QueueMusic,
        unselectedIcon = Icons.AutoMirrored.Outlined.QueueMusic,
        testTag = "nav_playlists",
    ),
)

@Composable
private fun HarmonyAppRoot(
    viewModel: HarmonyViewModel,
    openNowPlayingRequest: Boolean,
    onConsumeOpenRequest: () -> Unit,
) {
    val context = LocalContext.current
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(PrimaryTab.HOME) }
    var previousTab by remember { mutableStateOf(PrimaryTab.HOME) }
    val visitedTabs = remember { mutableStateMapOf(PrimaryTab.HOME to true) }
    val tabTransitionAnim = remember { Animatable(1f) }
    var tabSlideDir by remember { mutableFloatStateOf(1f) }
    val isTabTransitioning by remember {
        derivedStateOf { previousTab != currentTab && tabTransitionAnim.value < 0.999f }
    }
    var detailDestination by remember { mutableStateOf<DetailDestination?>(null) }
    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var songSearchFocusRequest by remember { mutableIntStateOf(0) }

    // Single continuous expand/collapse progress: 0f = collapsed Mini Player, 1f = full-screen Now Playing
    val expandProgress = remember { Animatable(0f) }
    var rootHeightPx by remember { mutableFloatStateOf(1f) }
    val expandScope = rememberCoroutineScope()
    val isNowPlayingVisible by remember { derivedStateOf { expandProgress.value > 0.01f } }
    val nowPlayingCoversStatusBar by remember { derivedStateOf { expandProgress.value > 0.55f } }
    val sheetMidFlightShape = remember { RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp) }

    // Hoisted scroll states preserve scroll position across all 4 tabs
    val homeListState = rememberLazyListState()
    val albumGridState = rememberLazyGridState()
    val allSongsListState = rememberLazyListState()
    val playlistsGridState = rememberLazyGridState()

    val snackbarHostState = remember { SnackbarHostState() }

    val requiredAudioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionsToRequest = remember {
        buildList {
            add(requiredAudioPermission)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val audioGranted = results[requiredAudioPermission] == true
        viewModel.onPermissionResult(audioGranted)
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importAudioFiles(uris)
        }
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            requiredAudioPermission,
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.onPermissionResult(granted)
    }

    val spec = LocalDesignSpec.current
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = spec.isLight && !nowPlayingCoversStatusBar
                controller.isAppearanceLightNavigationBars = spec.isLight && !nowPlayingCoversStatusBar
            }
        }
    }

    val animateToExpanded: () -> Unit = {
        expandScope.launch {
            expandProgress.animateTo(
                targetValue = 1f,
                animationSpec = if (libraryState.decorativeAnimations) {
                    tween(durationMillis = 220, easing = M3SnappyEasing)
                } else {
                    tween(durationMillis = 0)
                },
            )
        }
    }
    val animateToCollapsed: () -> Unit = {
        expandScope.launch {
            expandProgress.animateTo(
                targetValue = 0f,
                animationSpec = if (libraryState.decorativeAnimations) {
                    tween(durationMillis = 190, easing = M3EmphasizedAccelerate)
                } else {
                    tween(durationMillis = 0)
                },
            )
        }
    }
    val density = LocalDensity.current
    val tabSlidePx = remember(density) { with(density) { 18.dp.toPx() } }
    val collapseDragThresholdPx = remember(density) { with(density) { 52.dp.toPx() } }
    val expandDragThresholdPx = remember(density) { with(density) { 36.dp.toPx() } }

    val snapExpandProgress: (Float) -> Unit = { targetP ->
        val clamped = targetP.coerceIn(0f, 1f)
        expandScope.launch(start = CoroutineStart.UNDISPATCHED) {
            expandProgress.snapTo(clamped)
        }
    }
    val settleExpandProgress: (Float, Float, Boolean) -> Unit = { velocityYPx, currentP, startedExpanded ->
        val range = rootHeightPx.coerceAtLeast(1f)
        val p = currentP.coerceIn(0f, 1f)
        val shouldExpand = if (startedExpanded) {
            // Effortless collapse: light downward flick (> 220px/s) OR gentle pull >= 52.dp
            val draggedDownPx = (1f - p) * range
            val flickDown = velocityYPx > 220f
            val pulledEnough = draggedDownPx >= collapseDragThresholdPx && velocityYPx >= -180f
            !(flickDown || pulledEnough)
        } else {
            // Effortless expand: light upward flick (< -200px/s) OR gentle pull >= 36.dp
            val draggedUpPx = p * range
            val flickUp = velocityYPx < -200f
            val pulledEnough = draggedUpPx >= expandDragThresholdPx && velocityYPx <= 180f
            flickUp || pulledEnough
        }
        expandScope.launch {
            val target = if (shouldExpand) 1f else 0f
            val fastFlick = abs(velocityYPx) > 700f
            val isCancelling = (startedExpanded && shouldExpand) || (!startedExpanded && !shouldExpand)
            if (!libraryState.decorativeAnimations) {
                expandProgress.snapTo(target)
            } else if (isCancelling) {
                expandProgress.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = 0.88f,
                        stiffness = 480f,
                    ),
                    initialVelocity = (-velocityYPx / range).coerceIn(-5f, 5f),
                )
            } else {
                expandProgress.animateTo(
                    targetValue = target,
                    animationSpec = tween(
                        durationMillis = if (shouldExpand) {
                            if (fastFlick) 180 else 210
                        } else {
                            if (fastFlick) 160 else 190
                        },
                        easing = if (shouldExpand) M3SnappyEasing else M3EmphasizedAccelerate,
                    ),
                )
            }
        }
    }
    val currentSnapExpand by rememberUpdatedState(snapExpandProgress)
    val currentSettleExpand by rememberUpdatedState(settleExpandProgress)

    LaunchedEffect(openNowPlayingRequest, playbackState.currentSong) {
        if (openNowPlayingRequest && playbackState.currentSong != null) {
            animateToExpanded()
            onConsumeOpenRequest()
        }
    }

    LaunchedEffect(playbackState.currentSong == null) {
        if (playbackState.currentSong == null) {
            expandProgress.snapTo(0f)
        }
    }

    LaunchedEffect(libraryState.statusMessage) {
        libraryState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val tabAnimMillis = if (libraryState.decorativeAnimations) 135 else 0
    val detailAnimMillis = if (libraryState.decorativeAnimations) 170 else 0

    // Quietly pre-compose inactive tabs after initial frame settles so even the very first tap is instant
    LaunchedEffect(Unit) {
        delay(260)
        PrimaryTab.entries.forEach { tab ->
            if (visitedTabs[tab] != true) {
                visitedTabs[tab] = true
                delay(120)
            }
        }
    }

    val switchTab: (PrimaryTab) -> Unit = { targetTab ->
        if (targetTab != currentTab) {
            visitedTabs[targetTab] = true
            tabSlideDir = if (targetTab.ordinal > currentTab.ordinal) 1f else -1f
            previousTab = currentTab
            currentTab = targetTab
            expandScope.launch(start = CoroutineStart.UNDISPATCHED) {
                if (!libraryState.decorativeAnimations) {
                    tabTransitionAnim.snapTo(1f)
                } else {
                    tabTransitionAnim.snapTo(0f)
                    tabTransitionAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = tabAnimMillis, easing = M3SnappyEasing),
                    )
                }
            }
        }
        detailDestination = null
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(MaterialTheme.colorScheme.background)
            .liquidAppBackdrop()
            .onSizeChanged { size ->
                if (size.height > 0) rootHeightPx = size.height.toFloat()
            },
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    Column(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        // Permanently mounted root Mini Player — identical position & size across all 4 tabs
                        if (playbackState.currentSong != null) {
                            MiniPlayerBar(
                                playbackState = playbackState,
                                positionMsFlow = viewModel.positionMs,
                                onOpenNowPlaying = animateToExpanded,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                expandProgressProvider = { expandProgress.value },
                                rootHeightPxProvider = { rootHeightPx },
                                onExpandDragProgress = currentSnapExpand,
                                onExpandDragEnd = { vy, p -> currentSettleExpand(vy, p, false) },
                                onExpandDragCancel = { p -> currentSettleExpand(0f, p, false) },
                            )
                        }
                        val navShape = RoundedCornerShape(if (spec.isLiquid) 30.dp else 0.dp)
                        val navBorder = if (spec.isLiquid) liquidCardBorder(alphaMultiplier = 1.2f) else null
                        Box(
                            modifier = Modifier
                                .padding(
                                    start = if (spec.isLiquid) 10.dp else 0.dp,
                                    end = if (spec.isLiquid) 10.dp else 0.dp,
                                    bottom = if (spec.isLiquid) 8.dp else 0.dp,
                                )
                                .clip(navShape)
                                .background(liquidPanelBrush(highContrast = true))
                                .then(
                                    if (navBorder != null) {
                                        Modifier.border(border = navBorder, shape = navShape)
                                    } else {
                                        Modifier
                                    }
                                ),
                        ) {
                            val navItemColors = if (spec.isLiquid) {
                                NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = if (spec.isLight) 0.24f else 0.20f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                NavigationBarItemDefaults.colors()
                            }
                            NavigationBar(
                                containerColor = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets(0, 0, 0, 0),
                            ) {
                                primaryDestinations.forEach { dest ->
                                    val selected = currentTab == dest.tab && detailDestination == null
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { switchTab(dest.tab) },
                                        colors = navItemColors,
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        modifier = Modifier
                                            .pressIconFeedback(pressedScale = 0.92f)
                                            .testTag(dest.testTag),
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    val railColors = if (spec.isLiquid) {
                        NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = if (spec.isLight) 0.24f else 0.20f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        NavigationRailItemDefaults.colors()
                    }
                    NavigationRail(
                        containerColor = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.then(
                            if (spec.isLiquid) Modifier.background(liquidPanelBrush(highContrast = false)) else Modifier
                        ),
                    ) {
                        primaryDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab && detailDestination == null
                            NavigationRailItem(
                                selected = selected,
                                onClick = { switchTab(dest.tab) },
                                colors = railColors,
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier
                                    .pressIconFeedback(pressedScale = 0.92f)
                                    .testTag(dest.testTag),
                            )
                        }
                    }
                }

                val contentBottomPadding = PaddingValues(
                    bottom = if (useNavRail && playbackState.currentSong != null) {
                        MINI_PLAYER_TOTAL_HEIGHT
                    } else {
                        0.dp
                    },
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clipToBounds(),
                ) {
                    // V10 Keep-Alive Primary Tab Host: tabs stay composed in memory so switching
                    // Home <-> Albums <-> Songs <-> Playlists is 0ms rebuild with GPU-only 135ms glide.
                    PrimaryTab.entries.forEach { tab ->
                        if (visitedTabs[tab] == true) {
                            val isCurrent = tab == currentTab
                            val isExiting = isTabTransitioning && tab == previousTab && tab != currentTab
                            val shouldDisplay = isCurrent || isExiting

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .zIndex(if (isCurrent) 1f else 0f)
                                    .layout { measurable, constraints ->
                                        if (!shouldDisplay) {
                                            layout(0, 0) {}
                                        } else {
                                            val placeable = measurable.measure(constraints)
                                            layout(placeable.width, placeable.height) {
                                                placeable.placeRelative(0, 0)
                                            }
                                        }
                                    }
                                    .then(
                                        if (isTabTransitioning && shouldDisplay) {
                                            Modifier.graphicsLayer {
                                                val t = tabTransitionAnim.value.coerceIn(0f, 1f)
                                                if (isCurrent) {
                                                    translationX = tabSlideDir * (1f - t) * tabSlidePx
                                                    alpha = 0.35f + 0.65f * t
                                                } else {
                                                    translationX = -tabSlideDir * t * (tabSlidePx * 0.65f)
                                                    alpha = (1f - (t / 0.72f)).coerceIn(0f, 1f)
                                                }
                                            }
                                        } else {
                                            Modifier
                                        }
                                    ),
                            ) {
                                when (tab) {
                                    PrimaryTab.HOME -> HomeScreen(
                                        libraryState = libraryState,
                                        playbackState = playbackState,
                                        listState = homeListState,
                                        bottomPadding = contentBottomPadding,
                                        onPlaySong = { song, q -> viewModel.playSong(song, q) },
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onOpenNowPlaying = animateToExpanded,
                                        onOpenSearch = {
                                            switchTab(PrimaryTab.SONGS)
                                            songSearchFocusRequest++
                                        },
                                        onOpenFavorites = {
                                            val favPlaylist = libraryState.playlists.firstOrNull {
                                                it.isSystem && it.name == "Favorites"
                                            }
                                            if (favPlaylist != null) {
                                                detailDestination = DetailDestination.PlaylistDetail(favPlaylist.id)
                                            } else {
                                                switchTab(PrimaryTab.PLAYLISTS)
                                            }
                                        },
                                        onOpenTopTracks = { detailDestination = DetailDestination.TopTracks7Days },
                                        onOpenScreenTime = { detailDestination = DetailDestination.ScreenTime },
                                        onOpenRecentlyPlayed = { detailDestination = DetailDestination.RecentlyPlayed },
                                        onOpenPlaylistsTab = { switchTab(PrimaryTab.PLAYLISTS) },
                                        onOpenAllSongsTab = { switchTab(PrimaryTab.SONGS) },
                                        onImportAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                        onRescanLibrary = viewModel::rescanLibrary,
                                    )

                                    PrimaryTab.ALBUMS -> AlbumsScreen(
                                        libraryState = libraryState,
                                        albumGridState = albumGridState,
                                        bottomPadding = contentBottomPadding,
                                        onSearchChange = viewModel::updateAlbumSearch,
                                        onSortChange = viewModel::setAlbumSortOrder,
                                        onAlbumClick = { album -> detailDestination = DetailDestination.AlbumDetail(album.id) },
                                        onPlayAlbum = { album -> viewModel.playAlbum(album) },
                                        onOpenSettings = { detailDestination = DetailDestination.Settings },
                                        onGrantPermission = { permissionLauncher.launch(permissionsToRequest) },
                                        onImportAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                        onRescanLibrary = viewModel::rescanLibrary,
                                    )

                                    PrimaryTab.SONGS -> AllSongsScreen(
                                        libraryState = libraryState,
                                        playbackState = playbackState,
                                        listState = allSongsListState,
                                        bottomPadding = contentBottomPadding,
                                        onSearchChange = viewModel::updateSongSearch,
                                        onSortChange = viewModel::setSongSortOrder,
                                        onPlaySong = { song, q -> viewModel.playSong(song, q) },
                                        onPlayAll = { list, sh -> viewModel.playAll(list, sh) },
                                        onSongMoreClick = { optionsSong = it },
                                        onOpenSettings = { detailDestination = DetailDestination.Settings },
                                        onGrantPermission = { permissionLauncher.launch(permissionsToRequest) },
                                        onImportAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                        onRescanLibrary = viewModel::rescanLibrary,
                                        searchFocusRequestId = songSearchFocusRequest,
                                    )

                                    PrimaryTab.PLAYLISTS -> PlaylistsScreen(
                                        libraryState = libraryState,
                                        gridState = playlistsGridState,
                                        bottomPadding = contentBottomPadding,
                                        onOpenPlaylist = { id -> detailDestination = DetailDestination.PlaylistDetail(id) },
                                        onPlayPlaylist = { songs -> viewModel.playAll(songs) },
                                        onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                                        onOpenSettings = { detailDestination = DetailDestination.Settings },
                                    )
                                }
                            }
                        }
                    }

                    // Overlay detail/settings screens smoothly over the warm kept-alive tab host
                    AnimatedContent(
                        targetState = detailDestination,
                        contentKey = { d ->
                            when (d) {
                                is DetailDestination.AlbumDetail -> "album_${d.albumId}"
                                is DetailDestination.PlaylistDetail -> "playlist_${d.playlistId}"
                                DetailDestination.TopTracks7Days -> "top_tracks_7d"
                                DetailDestination.ScreenTime -> "screen_time"
                                DetailDestination.RecentlyPlayed -> "recently_played"
                                DetailDestination.WeeklyHistory -> "weekly"
                                DetailDestination.Settings -> "settings"
                                DetailDestination.About -> "about"
                                null -> "none"
                            }
                        },
                        transitionSpec = {
                            when {
                                initialState == null && targetState != null -> {
                                    (slideInHorizontally(
                                        animationSpec = tween(detailAnimMillis, easing = M3SnappyEasing),
                                        initialOffsetX = { fullWidth -> fullWidth / 12 },
                                    ) + fadeIn(tween(detailAnimMillis, easing = M3SnappyEasing)))
                                        .togetherWith(fadeOut(tween((detailAnimMillis * 0.6f).toInt())))
                                        .using(SizeTransform(clip = false))
                                }
                                initialState != null && targetState == null -> {
                                    fadeIn(tween(0))
                                        .togetherWith(
                                            slideOutHorizontally(
                                                animationSpec = tween((detailAnimMillis * 0.85f).toInt(), easing = M3EmphasizedAccelerate),
                                                targetOffsetX = { fullWidth -> fullWidth / 10 },
                                            ) + fadeOut(tween((detailAnimMillis * 0.7f).toInt(), easing = M3EmphasizedAccelerate))
                                        )
                                        .using(SizeTransform(clip = false))
                                }
                                else -> {
                                    (fadeIn(tween(detailAnimMillis, easing = M3SnappyEasing)) togetherWith
                                        fadeOut(tween((detailAnimMillis * 0.7f).toInt(), easing = M3StandardEasing)))
                                        .using(SizeTransform(clip = false))
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(2f),
                        label = "detail_overlay_transition",
                    ) { detail ->
                        if (detail != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background)
                                    .liquidAppBackdrop(),
                            ) {
                                when (detail) {
                                    is DetailDestination.AlbumDetail -> {
                                        val album = libraryState.allAlbums.firstOrNull { it.id == detail.albumId }
                                        if (album != null) {
                                            AlbumDetailScreen(
                                                album = album,
                                                playbackState = playbackState,
                                                bottomPadding = contentBottomPadding,
                                                onBack = { detailDestination = null },
                                                onPlaySong = { song, q -> viewModel.playSong(song, q) },
                                                onPlayAlbum = { a, sh -> viewModel.playAlbum(a, sh) },
                                                onSongMoreClick = { optionsSong = it },
                                            )
                                        } else {
                                            detailDestination = null
                                        }
                                    }

                                    is DetailDestination.PlaylistDetail -> {
                                        val playlist = libraryState.playlists.firstOrNull { it.id == detail.playlistId }
                                        if (playlist != null) {
                                            PlaylistDetailScreen(
                                                playlist = playlist,
                                                playbackState = playbackState,
                                                bottomPadding = contentBottomPadding,
                                                onBack = { detailDestination = null },
                                                onPlaySong = { song, q -> viewModel.playSong(song, q) },
                                                onPlayAll = { list, sh -> viewModel.playAll(list, sh) },
                                                onDeletePlaylist = viewModel::deletePlaylist,
                                                onSongMoreClick = { optionsSong = it },
                                            )
                                        } else {
                                            detailDestination = null
                                        }
                                    }

                                    DetailDestination.TopTracks7Days -> {
                                        TopTracks7DaysScreen(
                                            rankedSongs = libraryState.homeStats.weeklySummary?.mostPlayedSongs.orEmpty(),
                                            playbackState = playbackState,
                                            bottomPadding = contentBottomPadding,
                                            onBack = { detailDestination = null },
                                            onPlaySong = { song, q -> viewModel.playSong(song, q) },
                                            onPlayAll = { list, sh -> viewModel.playAll(list, sh) },
                                            onSongMoreClick = { optionsSong = it },
                                        )
                                    }

                                    DetailDestination.ScreenTime -> {
                                        ScreenTimeScreen(
                                            stats = libraryState.homeStats,
                                            bottomPadding = contentBottomPadding,
                                            onBack = { detailDestination = null },
                                            onOpenWeeklyHistory = { detailDestination = DetailDestination.WeeklyHistory },
                                            onPlaySong = { song, q -> viewModel.playSong(song, q) },
                                        )
                                    }

                                    DetailDestination.RecentlyPlayed -> {
                                        RecentlyPlayedScreen(
                                            songs = libraryState.homeStats.recentlyPlayed,
                                            playbackState = playbackState,
                                            bottomPadding = contentBottomPadding,
                                            onBack = { detailDestination = null },
                                            onPlaySong = { song, q -> viewModel.playSong(song, q) },
                                            onSongMoreClick = { optionsSong = it },
                                        )
                                    }

                                    DetailDestination.WeeklyHistory -> {
                                        WeeklyHistoryScreen(
                                            reports = libraryState.weeklyReports,
                                            allSongs = libraryState.allSongs,
                                            bottomPadding = contentBottomPadding,
                                            onBack = { detailDestination = null },
                                        )
                                    }

                                    DetailDestination.Settings -> {
                                        SettingsScreen(
                                            libraryState = libraryState,
                                            playbackState = playbackState,
                                            bottomPadding = contentBottomPadding,
                                            onBack = { detailDestination = null },
                                            onSelectDesignStyle = viewModel::setDesignStyle,
                                            onSelectThemeMode = viewModel::setThemeMode,
                                            onToggleDynamicColor = viewModel::setDynamicColor,
                                            onToggleDecorativeAnimations = viewModel::setDecorativeAnimations,
                                            onToggleShuffle = viewModel::toggleShuffle,
                                            onCycleRepeat = viewModel::cycleRepeat,
                                            onRescanLibrary = viewModel::rescanLibrary,
                                            onImportAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                            onOpenAbout = { detailDestination = DetailDestination.About },
                                        )
                                    }

                                    DetailDestination.About -> {
                                        AboutScreen(
                                            bottomPadding = contentBottomPadding,
                                            onBack = { detailDestination = DetailDestination.Settings },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (useNavRail && playbackState.currentSong != null) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            positionMsFlow = viewModel.positionMs,
                            onOpenNowPlaying = animateToExpanded,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            expandProgressProvider = { expandProgress.value },
                            rootHeightPxProvider = { rootHeightPx },
                            onExpandDragProgress = currentSnapExpand,
                            onExpandDragEnd = { vy, p -> currentSettleExpand(vy, p, false) },
                            onExpandDragCancel = { p -> currentSettleExpand(0f, p, false) },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }

        // Permanently mounted Now Playing overlay + full-bleed edge-to-edge dim scrim
        // Keeps artwork/state alive (zero reload flicker!) and strictly clips top edge against artifacts
        if (playbackState.currentSong != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val p = expandProgress.value.coerceIn(0f, 1f)
                        if (p > 0.001f) {
                            drawRect(color = Color.Black, alpha = p * 0.52f)
                        }
                    },
            )

            val currentId = playbackState.currentSong?.id
            // Stationary non-translated gesture wrapper: eliminates coordinate feedback loop so
            // even a light downward swipe/flick anywhere on Now Playing tracks 1:1 smoothly.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .then(
                        if (isNowPlayingVisible) {
                            Modifier.pointerInput(isNowPlayingVisible) {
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
                                    var anchorP = expandProgress.value.coerceIn(0f, 1f)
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
                                                currentSettleExpand(vy, latestP, true)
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
                                                // Horizontal gesture (e.g. wavy seek bar scrub) — leave untouched
                                                aborted = true
                                                continue
                                            }
                                            if (totalDy > dragSlop && totalDy > abs(totalDx) * 1.1f) {
                                                dragging = true
                                                anchorY = change.position.y
                                                anchorP = expandProgress.value.coerceIn(0f, 1f)
                                                latestP = anchorP
                                                change.consume()
                                            }
                                        } else {
                                            val range = rootHeightPx.coerceAtLeast(1f)
                                            val deltaY = change.position.y - anchorY
                                            latestP = (anchorP - (deltaY / range)).coerceIn(0f, 1f)
                                            change.consume()
                                            currentSnapExpand(latestP)
                                        }
                                    }
                                    if (dragging && !settled) {
                                        currentSettleExpand(0f, latestP, true)
                                    }
                                }
                            }
                        } else {
                            Modifier
                        }
                    ),
            ) {
                NowPlayingScreen(
                    playbackState = playbackState,
                    positionMsFlow = viewModel.positionMs,
                    isFavorite = currentId != null && libraryState.favoriteSongIds.contains(currentId),
                    isExpanded = isNowPlayingVisible,
                    onDismiss = animateToCollapsed,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onSkipNext = viewModel::skipNext,
                    onSkipPrevious = viewModel::skipPrevious,
                    onSeekTo = viewModel::seekTo,
                    onToggleShuffle = viewModel::toggleShuffle,
                    onCycleRepeat = viewModel::cycleRepeat,
                    onToggleFavorite = { currentId?.let { viewModel.toggleFavorite(it) } },
                    onSetSleepTimer = viewModel::setSleepTimer,
                    onPlayFromQueue = viewModel::playFromQueue,
                    onOpenSongOptions = { optionsSong = it },
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .graphicsLayer {
                            val p = expandProgress.value.coerceIn(0f, 1f)
                            translationY = (1f - p) * rootHeightPx
                            alpha = if (p <= 0.001f) 0f else 1f
                            val midFlight = p > 0.004f && p < 0.996f
                            shape = if (midFlight) sheetMidFlightShape else RectangleShape
                            clip = true
                        },
                )
            }
        }
    }

    // Song Options & Add-to-Playlist Sheet
    optionsSong?.let { song ->
        SongOptionsSheet(
            song = song,
            isFavorite = libraryState.favoriteSongIds.contains(song.id),
            playlists = libraryState.playlists,
            onDismiss = { optionsSong = null },
            onPlayNow = { viewModel.playSong(song, libraryState.allSongs) },
            onToggleFavorite = { viewModel.toggleFavorite(song.id) },
            onAddToPlaylist = { pl -> viewModel.addSongToPlaylist(pl.id, song.id, pl.name) },
            onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
        )
    }
}
