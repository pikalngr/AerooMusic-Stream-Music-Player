package com.aeroomusic.app

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.components.AeroGlassSurface
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.designsystem.theme.AeroMotion
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.designsystem.theme.LocalAnimationsEnabled
import com.aeroomusic.core.designsystem.theme.rememberCoverPalette
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.chrome.AeroChrome
import com.aeroomusic.core.ui.chrome.BottomTab
import com.aeroomusic.core.ui.chrome.MiniPlayerData
import com.aeroomusic.feature.detail.DetailScreen
import com.aeroomusic.feature.home.HomeScreen
import com.aeroomusic.feature.library.LibraryScreen
import com.aeroomusic.feature.library.LibraryTab
import com.aeroomusic.feature.nowplaying.LyricsScreen
import com.aeroomusic.feature.nowplaying.NowPlayingScreen
import com.aeroomusic.feature.onboarding.OnboardingScreen
import com.aeroomusic.feature.onboarding.OnboardingState
import com.aeroomusic.feature.queue.QueueScreen
import com.aeroomusic.feature.search.SearchScreen
import com.aeroomusic.feature.settings.SettingsScreen
import com.aeroomusic.provider.ytmusic.download.DownloadStatus
import kotlinx.coroutines.delay

private object Routes {
    const val TABS = "tabs"
    const val NOW_PLAYING = "nowplaying"
    const val QUEUE = "queue"
    const val LYRICS = "lyrics"
    const val DETAIL = "detail/{kind}/{id}"
    fun detail(kind: DetailKind, id: String): String = "detail/${kind.name}/${Uri.encode(id)}"
}

@Composable
fun AeroApp(viewModel: AeroAppViewModel) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    LaunchedEffect(ui.ready, ui.onboardingDone, ui.playerState.current?.id != null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ui.onboardingDone &&
            ui.playerState.current != null &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    AeroTheme {
        CompositionLocalProvider(LocalAnimationsEnabled provides ui.settings.animationsEnabled) {
            Box(Modifier.fillMaxSize().background(AeroBrand.Deep)) {
                AnimatedContent(
                    targetState = if (!ui.ready) 0 else if (!ui.onboardingDone) 1 else 2,
                    transitionSpec = {
                        if (ui.settings.animationsEnabled) {
                            fadeIn(tween(300, easing = AeroMotion.IosEasing)) togetherWith
                                fadeOut(tween(240, easing = AeroMotion.IosEasing))
                        } else {
                            EnterTransition.None togetherWith ExitTransition.None
                        }
                    },
                    label = "rootStage",
                ) { stage ->
                    when (stage) {
                        0 -> SplashView()
                        1 -> AeroBackground(palette = CoverPalette.Sage) {
                            OnboardingScreen(
                                state = UiState.Content(
                                    OnboardingState(selectedProvider = ui.onboardingSelection ?: ui.provider),
                                ),
                                onSelectProvider = viewModel::setOnboardingSelection,
                                onContinue = viewModel::completeOnboarding,
                            )
                        }
                        else -> {
                            val coverModel = if (ui.settings.dynamicCoverColors) ui.playerState.current?.coverUrl else null
                            val palette by rememberCoverPalette(model = coverModel, fallback = CoverPalette.Sage)
                            MainNav(ui = ui, viewModel = viewModel, palette = palette)
                        }
                    }
                }
                AnimatedContent(
                    targetState = ui.toast,
                    transitionSpec = {
                        if (ui.settings.animationsEnabled) {
                            (
                                fadeIn(tween(260, easing = AeroMotion.IosEasing)) +
                                    slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = 0.9f,
                                            stiffness = 320f,
                                            visibilityThreshold = IntOffset(1, 1),
                                        ),
                                    ) { -it / 2 } +
                                    scaleIn(
                                        initialScale = 0.96f,
                                        animationSpec = tween(280, easing = AeroMotion.IosEasing),
                                    )
                                ) togetherWith (
                                fadeOut(tween(200, easing = AeroMotion.IosEasing)) +
                                    slideOutVertically(
                                        animationSpec = tween(240, easing = AeroMotion.IosEasing),
                                    ) { -it / 3 }
                                )
                        } else {
                            EnterTransition.None togetherWith ExitTransition.None
                        }
                    },
                    label = "toast",
                    modifier = Modifier.fillMaxSize(),
                ) { message ->
                    if (message != null) {
                        ToastPill(message = message, onDismiss = viewModel::consumeToast)
                    }
                }
            }
        }
    }
}

@Composable
private fun SplashView() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = AeroBrand.White, strokeWidth = 3.dp)
    }
}

@Composable
private fun ToastPill(message: String, onDismiss: () -> Unit) {
    LaunchedEffect(message) {
        delay(3_500)
        onDismiss()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AeroGlassSurface(
            shape = RoundedCornerShape(20.dp),
            color = AeroBrand.Ink.copy(alpha = 0.88f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.labelLarge,
                color = AeroBrand.White,
            )
        }
    }
}

@Composable
private fun MainNav(
    ui: AppUiState,
    viewModel: AeroAppViewModel,
    palette: CoverPalette,
) {
    val navController = rememberNavController()
    val animated = ui.settings.animationsEnabled
    val enterTransition = if (animated) {
        slideInHorizontally(
            animationSpec = tween(360, easing = AeroMotion.IosEasing),
        ) { it }
    } else {
        EnterTransition.None
    }
    val exitTransition = if (animated) {
        slideOutHorizontally(
            animationSpec = tween(360, easing = AeroMotion.IosEasing),
        ) { -it / 3 }
    } else {
        ExitTransition.None
    }
    val popEnterTransition = if (animated) {
        slideInHorizontally(
            animationSpec = tween(360, easing = AeroMotion.IosEasing),
        ) { -it / 3 }
    } else {
        EnterTransition.None
    }
    val popExitTransition = if (animated) {
        slideOutHorizontally(
            animationSpec = tween(360, easing = AeroMotion.IosEasing),
        ) { it }
    } else {
        ExitTransition.None
    }
    NavHost(
        navController = navController,
        startDestination = Routes.TABS,
        modifier = Modifier.fillMaxSize(),
        enterTransition = { enterTransition },
        exitTransition = { exitTransition },
        popEnterTransition = { popEnterTransition },
        popExitTransition = { popExitTransition },
    ) {
        composable(Routes.TABS) {
            TabsRoot(ui = ui, viewModel = viewModel, palette = palette, navController = navController)
        }
        composable(Routes.NOW_PLAYING) {
            AeroBackground(palette = palette) {
                NowPlayingScreen(
                    state = ui.player,
                    onBack = { navController.popBackStack() },
                    onTogglePlay = viewModel::togglePlayPause,
                    onNext = viewModel::next,
                    onPrevious = viewModel::previous,
                    onSeek = viewModel::seekTo,
                    onToggleShuffle = viewModel::toggleShuffle,
                    onCycleRepeat = viewModel::cycleRepeat,
                    sourceLabel = ui.provider.displayName,
                    isLiked = ui.playerState.current?.id in ui.likedIds,
                    onToggleLike = { viewModel.toggleLike() },
                    onOpenQueue = { navController.navigate(Routes.QUEUE) },
                    queueCount = ui.queueState.upcoming.size,
                    onOpenLyrics = { navController.navigate(Routes.LYRICS) },
                    sleepTimerMinutes = ui.settings.sleepTimerMinutes,
                    onCycleTimer = viewModel::cycleSleepTimer,
                    isDownloaded = ui.downloads[ui.playerState.current?.id]?.status == DownloadStatus.DOWNLOADED,
                    isDownloading = ui.downloads[ui.playerState.current?.id]?.status == DownloadStatus.DOWNLOADING,
                    onToggleDownload = { ui.playerState.current?.let(viewModel::toggleDownload) },
                    onRetry = viewModel::togglePlayPause,
                )
            }
        }
        composable(Routes.LYRICS) {
            AeroBackground(palette = palette) {
                LyricsScreen(
                    state = ui.lyrics,
                    positionMs = ui.playerState.positionMs,
                    title = ui.playerState.current?.title.orEmpty(),
                    artist = ui.playerState.current?.artist.orEmpty(),
                    onBack = { navController.popBackStack() },
                    onRetry = viewModel::retryLyrics,
                )
            }
        }
        composable(Routes.QUEUE) {
            AeroBackground(palette = palette) {
                QueueScreen(
                    state = ui.queue,
                    onBack = { navController.popBackStack() },
                    onEntryClick = viewModel::playQueueEntry,
                    sourceLabel = ui.provider.displayName,
                    onClearQueue = viewModel::clearQueue,
                    onRetry = { navController.popBackStack() },
                    onPlayNext = viewModel::playQueueEntryNext,
                    onMove = viewModel::moveQueueEntry,
                    onRemove = viewModel::removeQueueEntry,
                )
            }
        }
        composable(Routes.DETAIL) { entry ->
            val kind = entry.arguments?.getString("kind")?.let { runCatching { DetailKind.valueOf(it) }.getOrNull() } ?: DetailKind.PLAYLIST
            val id = entry.arguments?.getString("id").orEmpty()
            LaunchedEffect(kind, id) { viewModel.loadDetail(kind, id) }
            AeroBackground(palette = palette) {
                DetailScreen(
                    state = ui.detail,
                    onBack = { navController.popBackStack() },
                    onTrackClick = viewModel::playTrack,
                    onPlayAll = { viewModel.playDetailAll(shuffle = false) },
                    onShuffleAll = { viewModel.playDetailAll(shuffle = true) },
                    onOpenExternal = viewModel::openExternal,
                    onRetry = viewModel::retryDetail,
                    downloadedIds = ui.downloads.values
                        .filter { it.status == DownloadStatus.DOWNLOADED }
                        .map { it.track.id }
                        .toSet(),
                    downloadingIds = ui.downloads.values
                        .filter { it.status == DownloadStatus.DOWNLOADING }
                        .map { it.track.id }
                        .toSet(),
                    onToggleDownload = viewModel::toggleDownload,
                    onPlayNext = viewModel::playTrackNext,
                    onAddToQueue = viewModel::addTrackToQueue,
                )
            }
        }
    }
}

@Composable
private fun TabsRoot(
    ui: AppUiState,
    viewModel: AeroAppViewModel,
    palette: CoverPalette,
    navController: NavHostController,
) {
    var tabName by rememberSaveable { mutableStateOf(BottomTab.HOME.name) }
    var libraryTab by rememberSaveable { mutableStateOf(LibraryTab.PLAYLISTS.name) }
    val currentTab = runCatching { BottomTab.valueOf(tabName) }.getOrDefault(BottomTab.HOME)
    val animated = ui.settings.animationsEnabled
    AeroBackground(palette = palette) {
        AeroChrome(
            selectedTab = currentTab,
            onTabSelected = { tabName = it.name },
            miniPlayer = miniPlayerFor(ui),
            onMiniPlayerClick = { navController.navigate(Routes.NOW_PLAYING) },
            onMiniPlayerToggle = viewModel::togglePlayPause,
            onMiniPlayerNext = viewModel::next,
        ) { padding ->
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    if (!animated) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        val forward = targetState.ordinal > initialState.ordinal
                        (
                            fadeIn(tween(240, easing = AeroMotion.IosEasing)) +
                                slideInHorizontally(
                                    animationSpec = tween(320, easing = AeroMotion.IosEasing),
                                ) { if (forward) it / 14 else -it / 14 }
                            ) togetherWith (
                            fadeOut(tween(200, easing = AeroMotion.IosEasing)) +
                                slideOutHorizontally(
                                    animationSpec = tween(280, easing = AeroMotion.IosEasing),
                                ) { if (forward) -it / 20 else it / 20 }
                            )
                    }
                },
                label = "tabContent",
                modifier = Modifier.fillMaxSize(),
            ) { tab ->
                when (tab) {
                    BottomTab.HOME -> HomeScreen(
                        state = ui.home,
                        onTrackClick = viewModel::playTrack,
                        onPlayHero = {
                            (ui.home as? UiState.Content)?.data?.heroTrack?.let(viewModel::playTrack)
                        },
                        onHeroPlaylistClick = { playlist ->
                            navController.navigate(Routes.detail(DetailKind.PLAYLIST, playlist.id))
                        },
                        onSearchClick = { tabName = BottomTab.SEARCH.name },
                        onSeeAllRecently = { tabName = BottomTab.LIBRARY.name },
                        onSeeAllTrending = { tabName = BottomTab.LIBRARY.name },
                        onNotifications = viewModel::refreshHome,
                        onProfile = { tabName = BottomTab.SETTINGS.name },
                        onRetry = viewModel::refreshHome,
                        contentPadding = padding,
                        profileAvatarPath = ui.settings.profileAvatarPath,
                        recentTracks = ui.recentTracks,
                        likedTracks = ui.likedTracks,
                    )

                    BottomTab.SEARCH -> SearchScreen(
                        state = ui.search,
                        onQueryChange = viewModel::onSearchQueryChange,
                        onFilterChange = viewModel::onSearchFilterChange,
                        onTrackClick = viewModel::playTrack,
                        onOpenDetail = { kind, id -> navController.navigate(Routes.detail(kind, id)) },
                        onRecentClick = { query -> viewModel.searchFromSuggestion(query) },
                        onGenreClick = { query -> viewModel.searchFromSuggestion(query) },
                        onSubmit = viewModel::submitSearch,
                        onClearRecent = viewModel::clearRecentSearches,
                        onRetry = viewModel::retrySearch,
                        contentPadding = padding,
                    )

                    BottomTab.LIBRARY -> LibraryScreen(
                        state = ui.library,
                        selectedTab = runCatching { LibraryTab.valueOf(libraryTab) }.getOrDefault(LibraryTab.PLAYLISTS),
                        onTabSelected = { libraryTab = it.name },
                        onOpenDetail = { kind, id -> navController.navigate(Routes.detail(kind, id)) },
                        sourceLabel = ui.provider.displayName,
                        onRetry = viewModel::refreshLibrary,
                        contentPadding = padding,
                        downloads = ui.downloads.values
                            .filter { it.status == DownloadStatus.DOWNLOADED }
                            .map { it.track },
                        onDownloadClick = viewModel::playTrack,
                        onRemoveDownload = viewModel::removeDownload,
                        likedTracks = ui.likedTracks,
                        downloadItems = ui.downloads.values.map { entry ->
                            com.aeroomusic.feature.library.DownloadItem(
                                track = entry.track,
                                status = when (entry.status) {
                                    DownloadStatus.DOWNLOADING -> com.aeroomusic.feature.library.DownloadUiStatus.DOWNLOADING
                                    DownloadStatus.DOWNLOADED -> com.aeroomusic.feature.library.DownloadUiStatus.DOWNLOADED
                                    DownloadStatus.FAILED -> com.aeroomusic.feature.library.DownloadUiStatus.FAILED
                                },
                                progress = entry.progress,
                            )
                        },
                        downloadsBytes = ui.downloadsBytes,
                        onCancelDownload = viewModel::cancelDownload,
                        onRetryDownload = viewModel::retryDownload,
                        onLikedTrackClick = viewModel::playTrack,
                    )

                    BottomTab.SETTINGS -> SettingsScreen(
                        state = UiState.Content(ui.settings),
                        onDynamicColorsChange = viewModel::setDynamicCoverColors,
                        onAutoQueueChange = viewModel::setAutoQueueEnabled,
                        onSkipSilenceChange = viewModel::setSkipSilence,
                        onSpeedSelected = viewModel::setPlaybackSpeed,
                        onEqualizerSelected = viewModel::setEqualizerPreset,
                        onSleepTimerSelected = viewModel::setSleepTimer,
                        onQualitySelected = viewModel::setAudioQuality,
                        onAnimationsChange = viewModel::setAnimationsEnabled,
                        onProfileNameChange = viewModel::setProfileName,
                        onProfileAvatarChange = viewModel::setProfileAvatar,
                        onOpenAttribution = viewModel::openExternal,
                        onRetry = viewModel::refreshAccount,
                        contentPadding = padding,
                    )
                }
            }
        }
    }
}

private fun miniPlayerFor(ui: AppUiState): MiniPlayerData? {
    val ps = ui.playerState
    val track = ps.current ?: return null
    val duration = ps.durationMs.takeIf { it > 0L } ?: track.durationMs
    val progress = if (duration > 0L) (ps.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    return MiniPlayerData(
        track = track,
        isPlaying = ps.isPlaying,
        progress = progress,
        isBuffering = ps.isBuffering,
    )
}
