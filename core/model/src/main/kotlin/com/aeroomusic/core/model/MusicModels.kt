package com.aeroomusic.core.model

/**
 * Provider-neutral music models. Nothing here may reference provider SDK types,
 * so the UI can never tell which source is playing.
 */
data class Track(
    val id: String,
    val provider: ProviderId,
    val title: String,
    val artist: String,
    val artistId: String? = null,
    val album: String? = null,
    val albumId: String? = null,
    val durationMs: Long = 0L,
    val coverUrl: String? = null,
    val explicit: Boolean = false,
)

data class Artist(
    val id: String,
    val provider: ProviderId,
    val name: String,
    val imageUrl: String? = null,
    val subtitle: String? = null,
)

data class Album(
    val id: String,
    val provider: ProviderId,
    val title: String,
    val artist: String,
    val coverUrl: String? = null,
    val year: Int? = null,
    val trackCount: Int? = null,
)

data class Playlist(
    val id: String,
    val provider: ProviderId,
    val title: String,
    val description: String? = null,
    val coverUrl: String? = null,
    val trackCount: Int? = null,
    val owner: String? = null,
)

enum class DetailKind(val label: String) {
    PLAYLIST("Playlist"),
    ALBUM("Album"),
    ARTIST("Artist"),
}

data class MediaDetail(
    val kind: DetailKind,
    val id: String,
    val provider: ProviderId,
    val title: String,
    val subtitle: String,
    val coverUrl: String? = null,
    val description: String? = null,
    val tracks: List<Track> = emptyList(),
    val externalUrl: String? = null,
)

data class HomeFeed(
    val greetingName: String,
    val heroTitle: String = "Discover Your Sound",
    val heroSubtitle: String = "Today's Playlist",
    val heroTrack: Track? = null,
    val heroPlaylists: List<Playlist> = emptyList(),
    val recentlyPlayed: List<Track> = emptyList(),
    val trending: List<Track> = emptyList(),
)

enum class SearchFilter(val label: String) {
    ALL("All"),
    SONGS("Songs"),
    ARTISTS("Artists"),
    ALBUMS("Albums"),
    PLAYLISTS("Playlists"),
}

data class SearchTopResult(
    val kind: DetailKind,
    val id: String,
    val title: String,
    val subtitle: String,
    val provider: ProviderId,
    val coverUrl: String? = null,
)

data class SearchResults(
    val query: String,
    val top: SearchTopResult? = null,
    val tracks: List<Track> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val albums: List<Album> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
) {
    fun isEmpty(): Boolean =
        top == null && tracks.isEmpty() && artists.isEmpty() && albums.isEmpty() && playlists.isEmpty()
}

data class LibraryContent(
    val playlists: List<Playlist> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val albums: List<Album> = emptyList(),
)
