package com.aeroomusic.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroCard
import com.aeroomusic.core.designsystem.components.AeroCoverArt
import com.aeroomusic.core.designsystem.components.AeroGlassSurface
import com.aeroomusic.core.designsystem.components.AeroIconButton
import com.aeroomusic.core.designsystem.components.AeroSectionHeader
import com.aeroomusic.core.designsystem.components.formatDuration
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.model.Album
import com.aeroomusic.core.model.Artist
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.Playlist
import com.aeroomusic.core.model.SearchFilter
import com.aeroomusic.core.model.SearchResults
import com.aeroomusic.core.model.SearchTopResult
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.state.DefaultLoadingSkeleton
import com.aeroomusic.core.ui.state.EmptyState
import com.aeroomusic.core.ui.state.ErrorState
import com.aeroomusic.core.ui.state.OfflineState

data class SearchUiState(
    val query: String = "",
    val filter: SearchFilter = SearchFilter.ALL,
    val recent: List<String> = emptyList(),
    /** `null` means the user has not searched yet: show recent searches and suggestions. */
    val results: UiState<SearchResults>? = null,
)

@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (SearchFilter) -> Unit,
    onTrackClick: (Track) -> Unit,
    onOpenDetail: (DetailKind, String) -> Unit,
    modifier: Modifier = Modifier,
    onRecentClick: (String) -> Unit = {},
    onGenreClick: (String) -> Unit = {},
    onSubmit: () -> Unit = {},
    onClearRecent: () -> Unit = {},
    onRetry: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val bottomPadding = contentPadding.calculateBottomPadding()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomPadding + 20.dp),
    ) {
        Text(
            text = "Search",
            style = MaterialTheme.typography.displaySmall,
            color = AeroBrand.White,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp),
        )
        Spacer(Modifier.height(12.dp))
        SearchField(
            query = state.query,
            onQueryChange = onQueryChange,
            onClear = { onQueryChange("") },
            onSearch = {
                keyboard?.hide()
                onSubmit()
            },
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(12.dp))
        FilterRow(
            selected = state.filter,
            onSelect = onFilterChange,
        )
        Spacer(Modifier.height(8.dp))

        val results = state.results
        when {
            results == null -> SearchIdle(
                recent = state.recent,
                onRecentClick = onRecentClick,
                onClearRecent = onClearRecent,
                onGenreClick = onGenreClick,
            )
            results is UiState.Loading -> DefaultLoadingSkeleton()
            results is UiState.Empty -> Box(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    title = if (state.query.isBlank()) "Nothing to show" else "No results for \u201C${state.query}\u201D",
                    message = "Check the spelling or try a different artist, album, or playlist.",
                    icon = Icons.Rounded.Search,
                )
            }
            results is UiState.Offline -> OfflineState(onRetry = onRetry)
            results is UiState.Error -> ErrorState(message = results.message, onRetry = onRetry)
            results is UiState.Content -> {
                val data = results.data
                if (data.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        EmptyState(
                            title = "No results for \u201C${data.query}\u201D",
                            message = "Check the spelling or try a different artist, album, or playlist.",
                            icon = Icons.Rounded.Search,
                        )
                    }
                } else {
                    SearchResultsBody(
                        results = data,
                        filter = state.filter,
                        onTrackClick = onTrackClick,
                        onOpenDetail = onOpenDetail,
                        onPlayTop = { top -> onOpenDetail(top.kind, top.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AeroGlassSurface(
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(28.dp),
        color = AeroBrand.White.copy(alpha = 0.14f),
        borderColor = AeroBrand.White.copy(alpha = 0.24f),
        contentPadding = PaddingValues(start = 16.dp, end = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = AeroBrand.OnDarkMuted,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = "Songs, artists, albums",
                        style = MaterialTheme.typography.bodyLarge,
                        color = AeroBrand.White.copy(alpha = 0.55f),
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = AeroBrand.White),
                    singleLine = true,
                    cursorBrush = SolidColor(AeroBrand.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                )
            }
            if (query.isNotEmpty()) {
                AeroIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    onClick = onClear,
                    tint = AeroBrand.OnDarkMuted,
                )
            }
        }
    }
}

@Composable
private fun FilterRow(
    selected: SearchFilter,
    onSelect: (SearchFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SearchFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clickable(role = Role.Tab) { onSelect(filter) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) AeroBrand.Card else AeroBrand.White.copy(alpha = 0.12f))
                        .then(
                            if (isSelected) Modifier else Modifier.border(
                                width = 1.dp,
                                color = AeroBrand.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50),
                            ),
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) AeroBrand.Ink else AeroBrand.White,
                    )
                }
            }
        }
    }
}

private val genreSuggestions = listOf("Pop", "Dangdut", "Lo-fi", "Metal", "Hip-Hop", "Jazz")

@Composable
private fun SearchIdle(
    recent: List<String>,
    onRecentClick: (String) -> Unit,
    onClearRecent: () -> Unit,
    onGenreClick: (String) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        if (recent.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recent searches",
                    style = MaterialTheme.typography.titleMedium,
                    color = AeroBrand.White,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(role = Role.Button, onClick = onClearRecent)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelLarge,
                        color = AeroBrand.Blush,
                    )
                }
            }
            recent.forEach { term ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRecentClick(term) }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = AeroBrand.OnDarkMuted,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = term,
                        style = MaterialTheme.typography.bodyLarge,
                        color = AeroBrand.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Try a genre",
            style = MaterialTheme.typography.titleMedium,
            color = AeroBrand.White,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            genreSuggestions.forEach { genre ->
                AeroGlassSurface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onGenreClick(genre) },
                    shape = RoundedCornerShape(24.dp),
                    color = AeroBrand.White.copy(alpha = 0.12f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = genre,
                        style = MaterialTheme.typography.labelLarge,
                        color = AeroBrand.White,
                        fontWeight = FontWeight.W700,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultsBody(
    results: SearchResults,
    filter: SearchFilter,
    onTrackClick: (Track) -> Unit,
    onOpenDetail: (DetailKind, String) -> Unit,
    onPlayTop: (SearchTopResult) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        val showTop = results.top != null && (filter == SearchFilter.ALL || filter == SearchFilter.SONGS)
        if (showTop) {
            val top = results.top!!
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Top result",
                style = MaterialTheme.typography.titleMedium,
                color = AeroBrand.White,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(8.dp))
            AeroCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable { onPlayTop(top) },
                shape = RoundedCornerShape(24.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AeroCoverArt(
                        imageUrl = top.coverUrl,
                        title = top.title,
                        modifier = Modifier.size(68.dp),
                        shape = if (top.kind == DetailKind.ARTIST) CircleShape else RoundedCornerShape(20.dp),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = top.kind.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = AeroBrand.OnDarkMuted,
                        )
                        Text(
                            text = top.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = AeroBrand.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = top.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AeroBrand.OnDarkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(AeroBrand.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Open ${top.title}",
                            tint = AeroBrand.Ink,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        if ((filter == SearchFilter.ALL || filter == SearchFilter.SONGS) && results.tracks.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            AeroSectionHeader(
                title = "Songs",
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            results.tracks.forEach { track ->
                TrackRow(track = track, onClick = { onTrackClick(track) })
            }
        }

        if ((filter == SearchFilter.ALL || filter == SearchFilter.ARTISTS) && results.artists.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            SectionTitle("Artists")
            results.artists.forEach { artist ->
                ArtistRow(artist = artist, onClick = { onOpenDetail(DetailKind.ARTIST, artist.id) })
            }
        }

        if ((filter == SearchFilter.ALL || filter == SearchFilter.ALBUMS) && results.albums.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            SectionTitle("Albums")
            results.albums.forEach { album ->
                AlbumRow(album = album, onClick = { onOpenDetail(DetailKind.ALBUM, album.id) })
            }
        }

        if ((filter == SearchFilter.ALL || filter == SearchFilter.PLAYLISTS) && results.playlists.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            SectionTitle("Playlists")
            results.playlists.forEach { playlist ->
                PlaylistRow(playlist = playlist, onClick = { onOpenDetail(DetailKind.PLAYLIST, playlist.id) })
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = AeroBrand.White,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
    )
}

@Composable
private fun TrackRow(track: Track, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AeroCoverArt(
            imageUrl = track.coverUrl,
            title = track.title,
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleSmall,
                color = AeroBrand.White,
                fontWeight = FontWeight.W800,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(track.artist)
                    if (track.explicit) append(" · E")
                },
                style = MaterialTheme.typography.labelMedium,
                color = AeroBrand.OnDarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = formatDuration(track.durationMs),
            style = MaterialTheme.typography.labelMedium,
            color = AeroBrand.OnDarkMuted,
        )
    }
}

@Composable
private fun ArtistRow(artist: Artist, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AeroCoverArt(
            imageUrl = artist.imageUrl,
            title = artist.name,
            modifier = Modifier.size(52.dp),
            shape = CircleShape,
            placeholderIcon = Icons.Rounded.PlayArrow,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = artist.name,
                style = MaterialTheme.typography.titleSmall,
                color = AeroBrand.White,
                fontWeight = FontWeight.W800,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = artist.subtitle ?: "Artist",
                style = MaterialTheme.typography.labelMedium,
                color = AeroBrand.OnDarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = "Open",
            style = MaterialTheme.typography.labelMedium,
            color = AeroBrand.Blush,
        )
    }
}

@Composable
private fun AlbumRow(album: Album, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AeroCoverArt(
            imageUrl = album.coverUrl,
            title = album.title,
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = album.title,
                style = MaterialTheme.typography.titleSmall,
                color = AeroBrand.White,
                fontWeight = FontWeight.W800,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(album.artist)
                    album.year?.let { append(" · $it") }
                },
                style = MaterialTheme.typography.labelMedium,
                color = AeroBrand.OnDarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PlaylistRow(playlist: Playlist, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AeroCoverArt(
            imageUrl = playlist.coverUrl,
            title = playlist.title,
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = playlist.title,
                style = MaterialTheme.typography.titleSmall,
                color = AeroBrand.White,
                fontWeight = FontWeight.W800,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    playlist.owner?.let { append("$it · ") }
                    playlist.trackCount?.let { append("$it songs") }
                }.ifEmpty { "Playlist" },
                style = MaterialTheme.typography.labelMedium,
                color = AeroBrand.OnDarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Suppress("unused")
private val UnusedColor = Color.Transparent
