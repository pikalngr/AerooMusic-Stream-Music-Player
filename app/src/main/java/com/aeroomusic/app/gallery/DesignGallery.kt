package com.aeroomusic.app.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.components.AeroGlassSurface
import com.aeroomusic.core.designsystem.components.AeroIconButton
import com.aeroomusic.core.designsystem.components.AeroLogo
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.chrome.AeroChrome
import com.aeroomusic.core.ui.chrome.BottomTab
import com.aeroomusic.core.ui.chrome.MiniPlayerData
import com.aeroomusic.feature.detail.DetailPreviewData
import com.aeroomusic.feature.detail.DetailScreen
import com.aeroomusic.feature.home.HomePreviewData
import com.aeroomusic.feature.home.HomeScreen
import com.aeroomusic.feature.library.LibraryPreviewData
import com.aeroomusic.feature.library.LibraryScreen
import com.aeroomusic.feature.library.LibraryTab
import com.aeroomusic.feature.nowplaying.NowPlayingPreviewData
import com.aeroomusic.feature.nowplaying.NowPlayingScreen
import com.aeroomusic.feature.onboarding.OnboardingScreen
import com.aeroomusic.feature.onboarding.OnboardingState
import com.aeroomusic.feature.queue.QueuePreviewData
import com.aeroomusic.feature.queue.QueueScreen
import com.aeroomusic.feature.search.SearchPreviewData
import com.aeroomusic.feature.search.SearchScreen
import com.aeroomusic.feature.settings.SettingsPreviewData
import com.aeroomusic.feature.settings.SettingsScreen

@Composable
fun DesignGallery() {
    var screen by rememberSaveable { mutableStateOf<String?>(null) }
    var stateKey by rememberSaveable { mutableStateOf(GalleryState.CONTENT.name) }

    AeroTheme {
        val current = screen?.let { name -> GalleryScreen.entries.firstOrNull { it.name == name } }
        if (current == null) {
            GalleryList(
                onOpen = { picked ->
                    screen = picked.name
                    stateKey = GalleryState.CONTENT.name
                },
            )
        } else {
            GalleryViewer(
                screen = current,
                state = GalleryState.valueOf(stateKey),
                onStateChange = { stateKey = it.name },
                onBackToList = { screen = null },
            )
        }
    }
}

@Composable
private fun GalleryList(onOpen: (GalleryScreen) -> Unit) {
    AeroBackground(palette = CoverPalette.Sage) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                AeroLogo(markSize = 44.dp)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Design Kit",
                    style = MaterialTheme.typography.displaySmall,
                    color = AeroBrand.White,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Fase 1 · 8 layar, tiap layar punya Content, Loading, Empty, Error, dan Offline. Ketuk satu untuk melihat semua state-nya.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AeroBrand.OnDarkMuted,
                )
                Spacer(Modifier.height(10.dp))
            }
            itemsIndexed(GalleryScreen.entries, key = { _, item -> item.name }) { index, item ->
                GalleryRow(index = index, screen = item, onClick = { onOpen(item) })
            }
        }
    }
}

@Composable
private fun GalleryRow(index: Int, screen: GalleryScreen, onClick: () -> Unit) {
    AeroGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = AeroBrand.White.copy(alpha = 0.11f),
        borderColor = AeroBrand.White.copy(alpha = 0.2f),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(AeroBrand.Card),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = (index + 1).toString().padStart(2, '0'),
                    style = MaterialTheme.typography.labelLarge,
                    color = AeroBrand.Ink,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = screen.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = AeroBrand.White,
                    fontWeight = FontWeight.W800,
                )
                Text(
                    text = screen.caption,
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = AeroBrand.OnDarkMuted,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun GalleryViewer(
    screen: GalleryScreen,
    state: GalleryState,
    onStateChange: (GalleryState) -> Unit,
    onBackToList: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(AeroBrand.Deep)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .background(AeroBrand.Deep),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(start = 4.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AeroIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to design kit",
                    onClick = onBackToList,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = screen.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = AeroBrand.White,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = state.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GalleryState.entries.forEach { item ->
                    val selected = item == state
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clickable(role = Role.Tab) { onStateChange(item) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) AeroBrand.Card else AeroBrand.White.copy(alpha = 0.12f))
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) AeroBrand.Ink else AeroBrand.White,
                                fontWeight = FontWeight.W700,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            GalleryPreview(screen = screen, state = state)
        }
    }
}

@Composable
private fun GalleryPreview(screen: GalleryScreen, state: GalleryState) {
    AeroBackground(palette = screen.palette, modifier = Modifier.fillMaxSize()) {
        when (screen) {
            GalleryScreen.ONBOARDING -> {
                OnboardingScreen(
                    state = state.toUiState(
                        content = OnboardingState(selectedProvider = ProviderId.YOUTUBE_MUSIC),
                        errorMessage = "Could not reach the music sources.",
                    ),
                    onSelectProvider = {},
                    onContinue = {},
                )
            }

            GalleryScreen.HOME -> ScreenChrome(
                tab = BottomTab.HOME,
                miniPlayer = if (state == GalleryState.CONTENT) HomePreviewData.miniPlayer else null,
            ) { padding ->
                HomeScreen(
                    state = state.toUiState(
                        content = HomePreviewData.feed,
                        errorMessage = "YouTube Music did not answer in time.",
                    ),
                    onTrackClick = {},
                    contentPadding = padding,
                )
            }

            GalleryScreen.SEARCH -> ScreenChrome(
                tab = BottomTab.SEARCH,
                miniPlayer = if (state == GalleryState.CONTENT) SearchPreviewData.miniPlayer else null,
            ) { padding ->
                val searchState = if (state == GalleryState.CONTENT) {
                    SearchPreviewData.contentState
                } else {
                    SearchPreviewData.contentState.copy(
                        results = state.toUiState(
                            content = SearchPreviewData.results,
                            errorMessage = "Search is rate limited. Try again shortly.",
                        ),
                    )
                }
                SearchScreen(
                    state = searchState,
                    onQueryChange = {},
                    onFilterChange = {},
                    onTrackClick = {},
                    onOpenDetail = { _, _ -> },
                    contentPadding = padding,
                )
            }

            GalleryScreen.LIBRARY -> ScreenChrome(
                tab = BottomTab.LIBRARY,
                miniPlayer = if (state == GalleryState.CONTENT) LibraryPreviewData.miniPlayer else null,
            ) { padding ->
                LibraryScreen(
                    state = state.toUiState(
                        content = LibraryPreviewData.content,
                        errorMessage = "Library could not be loaded.",
                    ),
                    selectedTab = LibraryTab.PLAYLISTS,
                    onTabSelected = {},
                    onOpenDetail = { _, _ -> },
                    contentPadding = padding,
                )
            }

            GalleryScreen.DETAIL -> ScreenChrome(
                tab = BottomTab.HOME,
                miniPlayer = null,
            ) { padding ->
                DetailScreen(
                    state = state.toUiState(
                        content = DetailPreviewData.playlist,
                        errorMessage = "This page could not be loaded.",
                    ),
                    onBack = {},
                    onTrackClick = {},
                    contentPadding = padding,
                )
            }

            GalleryScreen.NOW_PLAYING -> ScreenChrome(
                tab = BottomTab.HOME,
                miniPlayer = null,
            ) { padding ->
                NowPlayingScreen(
                    state = state.toUiState(
                        content = NowPlayingPreviewData.playing,
                        errorMessage = "Stream link expired. Tap play to try again.",
                    ),
                    onBack = {},
                    onTogglePlay = {},
                    onNext = {},
                    onPrevious = {},
                    onSeek = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    sourceLabel = ProviderId.YOUTUBE_MUSIC.displayName,
                    queueCount = 12,
                    contentPadding = padding,
                )
            }

            GalleryScreen.QUEUE -> ScreenChrome(
                tab = BottomTab.HOME,
                miniPlayer = null,
            ) { padding ->
                QueueScreen(
                    state = state.toUiState(
                        content = QueuePreviewData.state,
                        errorMessage = "The queue could not be loaded.",
                    ),
                    onBack = {},
                    onEntryClick = {},
                    contentPadding = padding,
                )
            }

            GalleryScreen.SETTINGS -> ScreenChrome(
                tab = BottomTab.SETTINGS,
                miniPlayer = if (state == GalleryState.CONTENT) SettingsPreviewData.miniPlayer else null,
            ) { padding ->
                SettingsScreen(
                    state = state.toUiState(
                        content = SettingsPreviewData.ytMusic,
                        errorMessage = "Settings could not be loaded.",
                    ),
                    onDynamicColorsChange = {},
                    onAutoQueueChange = {},
                    contentPadding = padding,
                )
            }
        }
    }
}

@Composable
private fun ScreenChrome(
    tab: BottomTab,
    miniPlayer: MiniPlayerData?,
    content: @Composable (PaddingValues) -> Unit,
) {
    AeroChrome(
        selectedTab = tab,
        onTabSelected = {},
        modifier = Modifier.fillMaxSize(),
        miniPlayer = miniPlayer,
        content = content,
    )
}

@Suppress("unused")
private val unusedDetailKind = DetailKind.PLAYLIST

@Suppress("unused")
private val unusedUiState: UiState<Unit> = UiState.Loading
