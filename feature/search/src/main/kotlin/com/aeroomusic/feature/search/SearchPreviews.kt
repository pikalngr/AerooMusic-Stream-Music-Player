package com.aeroomusic.feature.search

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.Album
import com.aeroomusic.core.model.Artist
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.Playlist
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.SearchResults
import com.aeroomusic.core.model.SearchTopResult
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.chrome.AeroChrome
import com.aeroomusic.core.ui.chrome.BottomTab
import com.aeroomusic.core.ui.chrome.MiniPlayerData

/** Preview-only fixtures. */
object SearchPreviewData {
    private val provider = ProviderId.YOUTUBE_MUSIC

    val tracks = listOf(
        Track(
            id = "preview-teh-hijau",
            provider = provider,
            title = "Teh Hijau",
            artist = "Tulus",
            album = "Manusia",
            durationMs = 214_000,
        ),
        Track(
            id = "preview-hati-hati",
            provider = provider,
            title = "Hati-Hati di Jalan",
            artist = "Tulus",
            album = "Manusia",
            durationMs = 258_000,
        ),
        Track(
            id = "preview-monokrom",
            provider = provider,
            title = "Monokrom",
            artist = "Tulus",
            album = "Monokrom",
            durationMs = 224_000,
        ),
        Track(
            id = "preview-interaksi",
            provider = provider,
            title = "Interaksi",
            artist = "Tulus",
            album = "Manusia",
            durationMs = 197_000,
        ),
    )

    val results = SearchResults(
        query = "tulus",
        top = SearchTopResult(
            kind = DetailKind.ARTIST,
            id = "preview-artist-tulus",
            title = "Tulus",
            subtitle = "Artist · 4.2M monthly listeners",
            provider = provider,
        ),
        tracks = tracks,
        artists = listOf(
            Artist(id = "preview-artist-tulus", provider = provider, name = "Tulus", subtitle = "Indonesian singer-songwriter"),
        ),
        albums = listOf(
            Album(id = "preview-album-manusia", provider = provider, title = "Manusia", artist = "Tulus", year = 2022, trackCount = 10),
            Album(id = "preview-album-monokrom", provider = provider, title = "Monokrom", artist = "Tulus", year = 2016, trackCount = 10),
        ),
        playlists = listOf(
            Playlist(id = "preview-playlist-tulus", provider = provider, title = "Tulus Radio", owner = "Aeroomusic", trackCount = 50),
        ),
    )

    val contentState = SearchUiState(
        query = "tulus",
        filter = com.aeroomusic.core.model.SearchFilter.ALL,
        recent = listOf("tulus", "dangdut koplo", "lofi rain"),
        results = UiState.Content(results),
    )

    val idleState = SearchUiState(
        query = "",
        recent = listOf("tulus", "dangdut koplo", "lofi rain"),
        results = null,
    )

    val miniPlayer = MiniPlayerData(track = tracks.first(), isPlaying = true, progress = 0.3f)
}

@Composable
private fun SearchFrame(state: SearchUiState) {
    AeroTheme {
        AeroBackground(palette = CoverPalette.Sage) {
            AeroChrome(
                selectedTab = BottomTab.SEARCH,
                onTabSelected = {},
                modifier = Modifier.fillMaxSize(),
                miniPlayer = if (state.results is UiState.Content) SearchPreviewData.miniPlayer else null,
            ) { padding ->
                SearchScreen(
                    state = state,
                    onQueryChange = {},
                    onFilterChange = {},
                    onTrackClick = {},
                    onOpenDetail = { _, _ -> },
                    contentPadding = padding,
                )
            }
        }
    }
}

@Preview(name = "Search · Results", widthDp = 390, heightDp = 900)
@Composable
private fun SearchResultsPreview() = SearchFrame(SearchPreviewData.contentState)

@Preview(name = "Search · Idle", widthDp = 390, heightDp = 900)
@Composable
private fun SearchIdlePreview() = SearchFrame(SearchPreviewData.idleState)

@Preview(name = "Search · Songs only", widthDp = 390, heightDp = 900)
@Composable
private fun SearchSongsPreview() = SearchFrame(
    SearchPreviewData.contentState.copy(filter = com.aeroomusic.core.model.SearchFilter.SONGS),
)

@Preview(name = "Search · Loading", widthDp = 390, heightDp = 900)
@Composable
private fun SearchLoadingPreview() = SearchFrame(
    SearchPreviewData.contentState.copy(results = UiState.Loading),
)

@Preview(name = "Search · Empty", widthDp = 390, heightDp = 900)
@Composable
private fun SearchEmptyPreview() = SearchFrame(
    SearchPreviewData.contentState.copy(query = "zzzz", results = UiState.Empty),
)

@Preview(name = "Search · Error", widthDp = 390, heightDp = 900)
@Composable
private fun SearchErrorPreview() = SearchFrame(
    SearchPreviewData.contentState.copy(results = UiState.Error("Search is rate limited. Try again shortly.")),
)

@Preview(name = "Search · Offline", widthDp = 390, heightDp = 900)
@Composable
private fun SearchOfflinePreview() = SearchFrame(
    SearchPreviewData.contentState.copy(results = UiState.Offline),
)
