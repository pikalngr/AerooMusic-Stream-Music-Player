package com.aeroomusic.app.gallery

import androidx.compose.ui.graphics.Color
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.UiState

enum class GalleryScreen(
    val label: String,
    val caption: String,
) {
    ONBOARDING("Onboarding", "Pick a source, privacy note, continue action"),
    HOME("Home", "Hero card, recently played, trending list"),
    SEARCH("Search", "Query field, filters, results, recent searches"),
    LIBRARY("Library", "Playlists, artists, albums"),
    DETAIL("Detail", "Playlist / album / artist detail"),
    NOW_PLAYING("Now Playing", "Dynamic cover colors, transport, up-next pill"),
    QUEUE("Queue", "Genre anchor, auto-queue entries, stop notice"),
    SETTINGS("Settings", "Account, source switch dialog, toggles, credits"),
}

enum class GalleryState(val label: String) {
    CONTENT("Content"),
    LOADING("Loading"),
    EMPTY("Empty"),
    ERROR("Error"),
    OFFLINE("Offline"),
}

internal val GalleryScreen.palette: CoverPalette
    get() = when (this) {
        GalleryScreen.ONBOARDING -> CoverPalette.Lagoon
        GalleryScreen.HOME -> CoverPalette.Sage
        GalleryScreen.SEARCH -> CoverPalette.Lagoon
        GalleryScreen.LIBRARY -> CoverPalette.Moss
        GalleryScreen.DETAIL -> CoverPalette.Ember
        GalleryScreen.NOW_PLAYING -> CoverPalette.Rose
        GalleryScreen.QUEUE -> CoverPalette.Ember
        GalleryScreen.SETTINGS -> CoverPalette.Sage
    }

internal fun <T> GalleryState.toUiState(content: T, errorMessage: String): UiState<T> = when (this) {
    GalleryState.CONTENT -> UiState.Content(content)
    GalleryState.LOADING -> UiState.Loading
    GalleryState.EMPTY -> UiState.Empty
    GalleryState.ERROR -> UiState.Error(errorMessage)
    GalleryState.OFFLINE -> UiState.Offline
}

@Suppress("unused")
private val placeholder = Color.Transparent
