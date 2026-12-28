package com.aeroomusic.feature.library

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.Album
import com.aeroomusic.core.model.Artist
import com.aeroomusic.core.model.LibraryContent
import com.aeroomusic.core.model.Playlist
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.chrome.AeroChrome
import com.aeroomusic.core.ui.chrome.BottomTab
import com.aeroomusic.core.ui.chrome.MiniPlayerData

/** Preview-only fixtures. */
object LibraryPreviewData {
    private val provider = ProviderId.YOUTUBE_MUSIC

    val content = LibraryContent(
        playlists = listOf(
            Playlist(id = "pl-1", provider = provider, title = "Discover Your Sound", owner = "Aeroomusic", trackCount = 24),
            Playlist(id = "pl-2", provider = provider, title = "Dangdut Koplo Nights", owner = "You", trackCount = 38),
            Playlist(id = "pl-3", provider = provider, title = "Lo-fi Rain", owner = "Aeroomusic", trackCount = 50),
            Playlist(id = "pl-4", provider = provider, title = "Indonesian Pop 2026", owner = "You", trackCount = 31),
        ),
        artists = listOf(
            Artist(id = "ar-1", provider = provider, name = "Tulus", subtitle = "Indonesian singer-songwriter"),
            Artist(id = "ar-2", provider = provider, name = "Hozier", subtitle = "Irish singer-songwriter"),
            Artist(id = "ar-3", provider = provider, name = "Ludovico Einaudi", subtitle = "Italian composer"),
            Artist(id = "ar-4", provider = provider, name = "Vita Alvia", subtitle = "Dangdut koplo"),
        ),
        albums = listOf(
            Album(id = "al-1", provider = provider, title = "Manusia", artist = "Tulus", year = 2022, trackCount = 10),
            Album(id = "al-2", provider = provider, title = "Unreal Unearth", artist = "Hozier", year = 2023, trackCount = 16),
            Album(id = "al-3", provider = provider, title = "In a Time Lapse", artist = "Ludovico Einaudi", year = 2013, trackCount = 14),
            Album(id = "al-4", provider = provider, title = "Kangen", artist = "Vita Alvia", year = 2024, trackCount = 8),
        ),
    )

    val miniPlayer = MiniPlayerData(
        track = Track(
            id = "preview-too-sweet",
            provider = provider,
            title = "Too Sweet",
            artist = "Hozier",
            durationMs = 205_000,
        ),
        isPlaying = true,
        progress = 0.2f,
    )
}

@Composable
private fun LibraryFrame(
    state: UiState<LibraryContent>,
    tab: LibraryTab = LibraryTab.PLAYLISTS,
) {
    AeroTheme {
        AeroBackground(palette = CoverPalette.Sage) {
            AeroChrome(
                selectedTab = BottomTab.LIBRARY,
                onTabSelected = {},
                modifier = Modifier.fillMaxSize(),
                miniPlayer = if (state is UiState.Content) LibraryPreviewData.miniPlayer else null,
            ) { padding ->
                LibraryScreen(
                    state = state,
                    selectedTab = tab,
                    onTabSelected = {},
                    onOpenDetail = { _, _ -> },
                    contentPadding = padding,
                )
            }
        }
    }
}

@Preview(name = "Library · Playlists", widthDp = 390, heightDp = 900)
@Composable
private fun LibraryPlaylistsPreview() = LibraryFrame(UiState.Content(LibraryPreviewData.content))

@Preview(name = "Library · Artists", widthDp = 390, heightDp = 900)
@Composable
private fun LibraryArtistsPreview() = LibraryFrame(UiState.Content(LibraryPreviewData.content), LibraryTab.ARTISTS)

@Preview(name = "Library · Albums", widthDp = 390, heightDp = 900)
@Composable
private fun LibraryAlbumsPreview() = LibraryFrame(UiState.Content(LibraryPreviewData.content), LibraryTab.ALBUMS)

@Preview(name = "Library · Empty tab", widthDp = 390, heightDp = 900)
@Composable
private fun LibraryEmptyTabPreview() = LibraryFrame(
    UiState.Content(LibraryContent(playlists = LibraryPreviewData.content.playlists)),
    LibraryTab.ARTISTS,
)

@Preview(name = "Library · Loading", widthDp = 390, heightDp = 900)
@Composable
private fun LibraryLoadingPreview() = LibraryFrame(UiState.Loading)

@Preview(name = "Library · Empty", widthDp = 390, heightDp = 900)
@Composable
private fun LibraryEmptyPreview() = LibraryFrame(UiState.Empty)

@Preview(name = "Library · Error", widthDp = 390, heightDp = 900)
@Composable
private fun LibraryErrorPreview() = LibraryFrame(UiState.Error("Could not open your library."))

@Preview(name = "Library · Offline", widthDp = 390, heightDp = 900)
@Composable
private fun LibraryOfflinePreview() = LibraryFrame(UiState.Offline)
