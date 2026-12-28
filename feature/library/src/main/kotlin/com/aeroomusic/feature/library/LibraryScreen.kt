package com.aeroomusic.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroCoverArt
import com.aeroomusic.core.designsystem.components.AeroSkeleton
import com.aeroomusic.core.designsystem.components.AeroSkeletonLine
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.model.Album
import com.aeroomusic.core.model.Artist
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.LibraryContent
import com.aeroomusic.core.model.Playlist
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.components.AeroTabHeader
import com.aeroomusic.core.ui.state.EmptyState
import com.aeroomusic.core.ui.state.ErrorState
import com.aeroomusic.core.ui.state.OfflineState

enum class LibraryTab(val label: String) {
    PLAYLISTS("Playlists"),
    LIKED("Liked"),
    ARTISTS("Artists"),
    ALBUMS("Albums"),
    DOWNLOADS("Downloads"),
}

enum class DownloadUiStatus { DOWNLOADING, DOWNLOADED, FAILED }

data class DownloadItem(
    val track: Track,
    val status: DownloadUiStatus,
    val progress: Float = 0f,
)

@Composable
fun LibraryScreen(
    state: UiState<LibraryContent>,
    selectedTab: LibraryTab,
    onTabSelected: (LibraryTab) -> Unit,
    onOpenDetail: (DetailKind, String) -> Unit,
    modifier: Modifier = Modifier,
    sourceLabel: String = "YouTube Music",
    onRetry: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp),
    downloads: List<Track> = emptyList(),
    onDownloadClick: (Track) -> Unit = {},
    onRemoveDownload: (Track) -> Unit = {},
    likedTracks: List<Track> = emptyList(),
    downloadItems: List<DownloadItem> = emptyList(),
    downloadsBytes: Long = 0L,
    onCancelDownload: (Track) -> Unit = {},
    onRetryDownload: (Track) -> Unit = {},
    onLikedTrackClick: (Track) -> Unit = {},
) {
    val effectiveDownloads = if (downloadItems.isNotEmpty()) {
        downloadItems
    } else {
        downloads.map { DownloadItem(track = it, status = DownloadUiStatus.DOWNLOADED) }
    }
    val bottomPadding = contentPadding.calculateBottomPadding()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = bottomPadding + 20.dp),
    ) {
        item(key = "header") {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(10.dp))
                AeroTabHeader(
                    title = "My Library",
                    subtitle = "Saved in $sourceLabel",
                )
                Spacer(Modifier.height(14.dp))
                LibraryTabs(selected = selectedTab, onSelected = onTabSelected)
                Spacer(Modifier.height(16.dp))
            }
        }

        if (selectedTab == LibraryTab.LIKED) {
            if (likedTracks.isEmpty()) {
                item(key = "liked-empty") {
                    EmptyState(
                        title = "No liked songs yet",
                        message = "Tap the heart on any track and it will be saved here on this device.",
                        icon = Icons.Rounded.Favorite,
                        modifier = Modifier.padding(top = 40.dp),
                    )
                }
            } else {
                item(key = "liked-summary") {
                    Text(
                        text = "${likedTracks.size} songs saved on this device",
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.OnDarkMuted,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    )
                }
                items(likedTracks, key = { "liked-${it.id}" }) { track ->
                    DownloadRow(
                        track = track,
                        onClick = { onLikedTrackClick(track) },
                        onRemove = null,
                    )
                }
            }
        } else if (selectedTab == LibraryTab.DOWNLOADS) {
            if (effectiveDownloads.isEmpty()) {
                item(key = "downloads-empty") {
                    EmptyState(
                        title = "No downloads yet",
                        message = "Tap the download icon on a song to save it for offline listening.",
                        icon = Icons.Rounded.Download,
                        modifier = Modifier.padding(top = 40.dp),
                    )
                }
            } else {
                val downloadedCount = effectiveDownloads.count { it.status == DownloadUiStatus.DOWNLOADED }
                item(key = "downloads-summary") {
                    Text(
                        text = "$downloadedCount downloaded · ${formatStorageSize(downloadsBytes)} used",
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.OnDarkMuted,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    )
                }
                items(effectiveDownloads, key = { "dl-${it.track.id}" }) { entry ->
                    DownloadRow(
                        track = entry.track,
                        entry = entry,
                        onClick = { onDownloadClick(entry.track) },
                        onRemove = { onRemoveDownload(entry.track) },
                        onCancel = { onCancelDownload(entry.track) },
                        onRetry = { onRetryDownload(entry.track) },
                    )
                }
            }
        } else when (state) {
            is UiState.Loading -> item(key = "loading") { LibraryLoading() }
            is UiState.Empty -> item(key = "empty") {
                EmptyState(
                    title = "Your library is empty",
                    message = "Playlists, artists, and albums you save in $sourceLabel show up here.",
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    modifier = Modifier.padding(top = 40.dp),
                )
            }
            is UiState.Offline -> item(key = "offline") {
                OfflineState(modifier = Modifier.padding(top = 24.dp), onRetry = onRetry)
            }
            is UiState.Error -> item(key = "error") {
                ErrorState(
                    message = state.message,
                    modifier = Modifier.padding(top = 24.dp),
                    onRetry = onRetry,
                )
            }
            is UiState.Content -> {
                val data = state.data
                when (selectedTab) {
                    LibraryTab.DOWNLOADS, LibraryTab.LIKED -> Unit
                    LibraryTab.PLAYLISTS -> {
                        if (data.playlists.isEmpty()) {
                            item(key = "playlists-empty") {
                                EmptyState(
                                    title = "No playlists yet",
                                    message = "Playlists from $sourceLabel appear here once they are in your library.",
                                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                    modifier = Modifier.padding(top = 40.dp),
                                )
                            }
                        } else {
                            items(data.playlists.chunked(2), key = { row -> "pl-${row.first().id}" }) { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    row.forEach { playlist ->
                                        PlaylistTile(
                                            playlist = playlist,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onOpenDetail(DetailKind.PLAYLIST, playlist.id) },
                                        )
                                    }
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    LibraryTab.ARTISTS -> {
                        if (data.artists.isEmpty()) {
                            item(key = "artists-empty") {
                                EmptyState(
                                    title = "No artists yet",
                                    message = "Artists you follow or save in $sourceLabel show up here.",
                                    icon = Icons.Rounded.Person,
                                    modifier = Modifier.padding(top = 40.dp),
                                )
                            }
                        } else {
                            items(data.artists, key = { "ar-${it.id}" }) { artist ->
                                ArtistRow(
                                    artist = artist,
                                    onClick = { onOpenDetail(DetailKind.ARTIST, artist.id) },
                                )
                            }
                        }
                    }
                    LibraryTab.ALBUMS -> {
                        if (data.albums.isEmpty()) {
                            item(key = "albums-empty") {
                                EmptyState(
                                    title = "No albums yet",
                                    message = "Albums saved in $sourceLabel show up here.",
                                    icon = Icons.Rounded.Album,
                                    modifier = Modifier.padding(top = 40.dp),
                                )
                            }
                        } else {
                            items(data.albums.chunked(2), key = { row -> "al-${row.first().id}" }) { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    row.forEach { album ->
                                        AlbumTile(
                                            album = album,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onOpenDetail(DetailKind.ALBUM, album.id) },
                                        )
                                    }
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatStorageSize(bytes: Long): String = when {
    bytes <= 0L -> "0 MB"
    bytes < 1_048_576L -> "${(bytes / 1024L).coerceAtLeast(1L)} KB"
    else -> String.format(java.util.Locale.US, "%.1f MB", bytes / 1_048_576.0)
}

@Composable
private fun DownloadRow(
    track: Track,
    onClick: () -> Unit,
    onRemove: (() -> Unit)?,
    entry: DownloadItem? = null,
    onCancel: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
) {
    val status = entry?.status ?: DownloadUiStatus.DOWNLOADED
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = status == DownloadUiStatus.DOWNLOADED,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AeroCoverArt(
            imageUrl = track.coverUrl,
            title = track.title,
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(12.dp),
            seed = track.album ?: track.title,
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
                text = when (status) {
                    DownloadUiStatus.DOWNLOADING -> "${track.artist} · ${(entry?.progress ?: 0f).coerceIn(0f, 1f).times(100).toInt()}%"
                    DownloadUiStatus.FAILED -> "${track.artist} · Download failed"
                    DownloadUiStatus.DOWNLOADED -> track.artist
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (status == DownloadUiStatus.FAILED) AeroBrand.Amber else AeroBrand.OnDarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (status == DownloadUiStatus.DOWNLOADING) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (entry?.progress ?: 0f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = AeroBrand.Blush,
                    trackColor = AeroBrand.White.copy(alpha = 0.16f),
                )
            }
        }
        if (status == DownloadUiStatus.DOWNLOADED) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Play ${track.title}",
                tint = AeroBrand.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 6.dp).size(20.dp),
            )
        }
        if (status == DownloadUiStatus.FAILED) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onRetry ?: onClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Retry download ${track.title}",
                    tint = AeroBrand.Blush,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        if (onRemove != null) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = if (status == DownloadUiStatus.DOWNLOADING) onCancel ?: onRemove else onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = if (status == DownloadUiStatus.DOWNLOADING) {
                        "Cancel download ${track.title}"
                    } else {
                        "Remove download ${track.title}"
                    },
                    tint = AeroBrand.OnDarkMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun LibraryTabs(
    selected: LibraryTab,
    onSelected: (LibraryTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(AeroBrand.White.copy(alpha = 0.12f))
            .padding(4.dp),
    ) {
        LibraryTab.entries.forEach { tab ->
            val isSelected = tab == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .then(
                        if (isSelected) {
                            Modifier.background(AeroBrand.Card)
                        } else {
                            Modifier
                        },
                    )
                    .clickable(role = Role.Tab) { onSelected(tab) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) AeroBrand.Ink else AeroBrand.White,
                    fontWeight = FontWeight.W800,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PlaylistTile(
    playlist: Playlist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(bottom = 4.dp),
    ) {
        AeroCoverArt(
            imageUrl = playlist.coverUrl,
            title = playlist.title,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            shape = RoundedCornerShape(22.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = playlist.title,
            style = MaterialTheme.typography.titleSmall,
            color = AeroBrand.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = listOfNotNull(playlist.owner, playlist.trackCount?.let { "$it songs" })
                .joinToString(" · ")
                .ifEmpty { "Playlist" },
            style = MaterialTheme.typography.labelMedium,
            color = AeroBrand.OnDarkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AlbumTile(
    album: Album,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(bottom = 4.dp),
    ) {
        AeroCoverArt(
            imageUrl = album.coverUrl,
            title = album.title,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            shape = RoundedCornerShape(22.dp),
            seed = album.title,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.titleSmall,
            color = AeroBrand.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = listOfNotNull(album.artist, album.year?.toString()).joinToString(" · "),
            style = MaterialTheme.typography.labelMedium,
            color = AeroBrand.OnDarkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ArtistRow(
    artist: Artist,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AeroCoverArt(
            imageUrl = artist.imageUrl,
            title = artist.name,
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            placeholderIcon = Icons.Rounded.Person,
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = artist.name,
                style = MaterialTheme.typography.titleMedium,
                color = AeroBrand.White,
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
        Icon(
            imageVector = Icons.Rounded.Album,
            contentDescription = null,
            tint = AeroBrand.White.copy(alpha = 0.55f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun LibraryLoading() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        repeat(2) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    AeroSkeleton(
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                        shape = RoundedCornerShape(22.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    AeroSkeletonLine(widthFraction = 0.8f, height = 12.dp)
                }
                Column(Modifier.weight(1f)) {
                    AeroSkeleton(
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                        shape = RoundedCornerShape(22.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    AeroSkeletonLine(widthFraction = 0.7f, height = 12.dp)
                }
            }
        }
    }
}

@Suppress("unused")
private val borderHint = Modifier.border(1.dp, AeroBrand.White, RoundedCornerShape(10.dp))
