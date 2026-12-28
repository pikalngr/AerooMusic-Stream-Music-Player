package com.aeroomusic.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroAvatar
import com.aeroomusic.core.designsystem.components.AeroCard
import com.aeroomusic.core.designsystem.components.AeroCircleIconButton
import com.aeroomusic.core.designsystem.components.AeroCoverArt
import com.aeroomusic.core.designsystem.components.AeroSectionHeader
import com.aeroomusic.core.designsystem.components.formatDuration
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.model.HomeFeed
import com.aeroomusic.core.model.Playlist
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.state.EmptyState
import com.aeroomusic.core.ui.state.ErrorState
import com.aeroomusic.core.ui.state.OfflineState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.absoluteValue

@Composable
fun HomeScreen(
    state: UiState<HomeFeed>,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
    onPlayHero: () -> Unit = {},
    onHeroPlaylistClick: (Playlist) -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSeeAllRecently: () -> Unit = {},
    onSeeAllTrending: () -> Unit = {},
    onNotifications: () -> Unit = {},
    onProfile: () -> Unit = {},
    onRetry: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp),
    profileAvatarPath: String? = null,
    recentTracks: List<Track> = emptyList(),
    likedTracks: List<Track> = emptyList(),
) {
    Box(modifier.fillMaxSize().statusBarsPadding()) {
        when (state) {
            is UiState.Content -> HomeContent(
                feed = state.data,
                onTrackClick = onTrackClick,
                onPlayHero = onPlayHero,
                onHeroPlaylistClick = onHeroPlaylistClick,
                onSeeAllRecently = onSeeAllRecently,
                onSeeAllTrending = onSeeAllTrending,
                onNotifications = onNotifications,
                onProfile = onProfile,
                bottomPadding = contentPadding.calculateBottomPadding(),
                profileAvatarPath = profileAvatarPath,
                recentTracks = recentTracks,
                likedTracks = likedTracks,
            )
            UiState.Loading -> HomeLoading(bottomPadding = contentPadding.calculateBottomPadding())
            UiState.Empty -> Box(
                Modifier.fillMaxSize().padding(bottom = contentPadding.calculateBottomPadding()),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    title = "Your home is quiet",
                    message = "Pick a song from Search and Aeroomusic builds the queue around its genre.",
                    icon = Icons.Rounded.PlayArrow,
                    actionLabel = "Find music",
                    onAction = onSearchClick,
                )
            }
            UiState.Offline -> Box(
                Modifier.fillMaxSize().padding(bottom = contentPadding.calculateBottomPadding()),
                contentAlignment = Alignment.Center,
            ) {
                OfflineState(onRetry = onRetry)
            }
            is UiState.Error -> Box(
                Modifier.fillMaxSize().padding(bottom = contentPadding.calculateBottomPadding()),
                contentAlignment = Alignment.Center,
            ) {
                ErrorState(message = state.message, onRetry = onRetry)
            }
        }
    }
}

@Composable
private fun HomeContent(
    feed: HomeFeed,
    onTrackClick: (Track) -> Unit,
    onPlayHero: () -> Unit,
    onHeroPlaylistClick: (Playlist) -> Unit,
    onSeeAllRecently: () -> Unit,
    onSeeAllTrending: () -> Unit,
    onNotifications: () -> Unit,
    onProfile: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    profileAvatarPath: String?,
    recentTracks: List<Track>,
    likedTracks: List<Track>,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomPadding + 20.dp),
    ) {
        HomeHeader(
            feed = feed,
            onNotifications = onNotifications,
            onProfile = onProfile,
            profileAvatarPath = profileAvatarPath,
        )
        Spacer(Modifier.height(18.dp))
        HeroSection(feed = feed, onPlay = onPlayHero, onPlaylistClick = onHeroPlaylistClick)
        Spacer(Modifier.height(24.dp))
        if (recentTracks.isNotEmpty()) {
            AeroSectionHeader(
                title = "Continue Listening",
                onAction = onSeeAllRecently,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                recentTracks.take(12).forEach { track ->
                    RecentTile(track = track, onClick = { onTrackClick(track) })
                }
            }
            Spacer(Modifier.height(22.dp))
        }
        if (likedTracks.isNotEmpty()) {
            AeroSectionHeader(
                title = "Liked Songs",
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                likedTracks.take(12).forEach { track ->
                    RecentTile(track = track, onClick = { onTrackClick(track) })
                }
            }
            Spacer(Modifier.height(22.dp))
        }
        if (feed.recentlyPlayed.isNotEmpty()) {
            AeroSectionHeader(
                title = "Recently Played",
                onAction = onSeeAllRecently,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                feed.recentlyPlayed.forEach { track ->
                    RecentTile(track = track, onClick = { onTrackClick(track) })
                }
            }
            Spacer(Modifier.height(22.dp))
        }
        if (feed.trending.isNotEmpty()) {
            AeroSectionHeader(
                title = "Trending Now",
                onAction = onSeeAllTrending,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(4.dp))
            feed.trending.forEachIndexed { index, track ->
                TrendingRow(
                    rank = index + 1,
                    track = track,
                    onClick = { onTrackClick(track) },
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(
    feed: HomeFeed,
    onNotifications: () -> Unit,
    onProfile: () -> Unit,
    profileAvatarPath: String?,
) {
    val greeting = rememberTimeGreeting()
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AeroAvatar(
            name = feed.greetingName,
            imagePath = profileAvatarPath,
            modifier = Modifier.clickable(onClick = onProfile),
            size = 48.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = feed.greetingName,
                style = MaterialTheme.typography.headlineMedium,
                color = AeroBrand.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = greeting,
                style = MaterialTheme.typography.labelLarge,
                color = AeroBrand.OnDarkMuted,
            )
        }
        AeroCircleIconButton(
            icon = Icons.Rounded.Refresh,
            contentDescription = "Refresh home",
            onClick = onNotifications,
            containerColor = Color.Transparent,
            borderColor = Color.Transparent,
        )
    }
}

@Composable
private fun rememberTimeGreeting(): String {
    var greeting by remember { mutableStateOf(greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))) }
    LaunchedEffect(Unit) {
        while (true) {
            greeting = greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
            delay(15_000L)
        }
    }
    return greeting
}

internal fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    else -> "Good evening"
}

@Composable
private fun HeroSection(
    feed: HomeFeed,
    onPlay: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
) {
    val playlists = feed.heroPlaylists
    if (playlists.isEmpty()) {
        HeroCard(feed = feed, onPlay = onPlay)
        return
    }
    val pagerState = rememberPagerState(pageCount = { playlists.size })
    val scope = rememberCoroutineScope()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    // Narrow card centred in the viewport so both neighbours peek in like a deck.
    val cardWidth = (screenWidthDp * 0.60f).dp.coerceIn(220.dp, 248.dp)
    val horizontalPadding = ((screenWidthDp - cardWidth.value) / 2f).dp.coerceAtLeast(16.dp)
    Column(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(
                text = feed.heroTitle,
                style = MaterialTheme.typography.titleLarge,
                color = AeroBrand.White,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (playlists.size > 1) "Playlist picks for you \u00B7 swipe" else feed.heroSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = AeroBrand.OnDarkMuted,
            )
        }
        Spacer(Modifier.height(14.dp))
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            pageSpacing = 14.dp,
            pageSize = PageSize.Fixed(cardWidth),
        ) { page ->
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                .absoluteValue.coerceIn(0f, 1f)
            val scale = 1f - 0.10f * pageOffset
            val alpha = 1f - 0.40f * pageOffset
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    },
            ) {
                val playlist = playlists[page]
                HeroPlaylistCard(
                    playlist = playlist,
                    onClick = {
                        if (page == pagerState.currentPage) {
                            onPlaylistClick(playlist)
                        } else {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        }
                    },
                )
            }
        }
        if (playlists.size > 1) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                playlists.indices.forEach { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (selected) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) AeroBrand.Blush else AeroBrand.White.copy(alpha = 0.22f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroPlaylistCard(
    playlist: Playlist,
    onClick: () -> Unit,
) {
    val detailLine = playlist.owner ?: playlist.description ?: "Playlist"
    AeroCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Open playlist: ${playlist.title}. $detailLine"
            }
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
        ) {
            AeroCoverArt(
                imageUrl = playlist.coverUrl,
                title = playlist.title,
                seed = playlist.title,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                shape = RoundedCornerShape(18.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = playlist.title,
                style = MaterialTheme.typography.titleMedium,
                color = AeroBrand.White,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = detailLine,
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = AeroBrand.Blush,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun HeroCard(
    feed: HomeFeed,
    onPlay: () -> Unit,
) {
    AeroCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable(onClick = onPlay),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = feed.heroTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = AeroBrand.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = feed.heroSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = AeroBrand.OnDarkMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Box(contentAlignment = Alignment.Center) {
                AeroCoverArt(
                    imageUrl = feed.heroTrack?.coverUrl,
                    title = feed.heroTrack?.title ?: feed.heroTitle,
                    seed = feed.heroTrack?.album ?: "aero-hero-mix",
                    modifier = Modifier.size(116.dp),
                    shape = CircleShape,
                )
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(AeroBrand.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play mix",
                        tint = AeroBrand.Ink,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = feed.heroTrack?.let { "${it.title} \u00B7 ${it.artist}" } ?: "Built from your last pick",
                style = MaterialTheme.typography.labelMedium,
                color = AeroBrand.OnDarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecentTile(
    track: Track,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.width(104.dp).clickable(onClick = onClick),
    ) {
        AeroCoverArt(
            imageUrl = track.coverUrl,
            title = track.title,
            modifier = Modifier.size(104.dp),
            shape = RoundedCornerShape(22.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = track.title,
            style = MaterialTheme.typography.labelLarge,
            color = AeroBrand.White,
            fontWeight = FontWeight.W800,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = track.artist,
            style = MaterialTheme.typography.labelSmall,
            color = AeroBrand.OnDarkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TrendingRow(
    rank: Int,
    track: Track,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rank.toString().padStart(2, '0'),
            style = MaterialTheme.typography.titleMedium,
            color = AeroBrand.White.copy(alpha = 0.6f),
            modifier = Modifier.width(32.dp),
        )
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
                text = track.artist,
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
private fun HomeLoading(bottomPadding: androidx.compose.ui.unit.Dp) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomPadding),
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            com.aeroomusic.core.designsystem.components.AeroSkeletonLine(widthFraction = 0.45f, height = 24.dp)
            Spacer(Modifier.height(8.dp))
            com.aeroomusic.core.designsystem.components.AeroSkeletonLine(widthFraction = 0.3f, height = 14.dp)
            Spacer(Modifier.height(22.dp))
            com.aeroomusic.core.designsystem.components.AeroSkeleton(
                modifier = Modifier.fillMaxWidth().height(236.dp),
                shape = RoundedCornerShape(28.dp),
            )
            Spacer(Modifier.height(26.dp))
            com.aeroomusic.core.designsystem.components.AeroSkeletonLine(widthFraction = 0.4f, height = 18.dp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(3) {
                    Column(Modifier.width(104.dp)) {
                        com.aeroomusic.core.designsystem.components.AeroSkeleton(
                            modifier = Modifier.size(104.dp),
                            shape = RoundedCornerShape(22.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        com.aeroomusic.core.designsystem.components.AeroSkeletonLine(widthFraction = 0.85f, height = 12.dp)
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
            repeat(4) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    com.aeroomusic.core.designsystem.components.AeroSkeleton(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(14.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        com.aeroomusic.core.designsystem.components.AeroSkeletonLine(widthFraction = 0.7f, height = 13.dp)
                        Spacer(Modifier.height(6.dp))
                        com.aeroomusic.core.designsystem.components.AeroSkeletonLine(widthFraction = 0.45f, height = 11.dp)
                    }
                }
            }
        }
    }
}

@Suppress("unused")
@Composable
private fun AeroThemeUnusedReference() = AeroTheme {}
