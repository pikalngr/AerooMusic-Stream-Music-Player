package com.aeroomusic.feature.nowplaying

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroSkeletonLine
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.designsystem.theme.LocalAnimationsEnabled
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.components.AeroTopBar
import com.aeroomusic.core.ui.state.EmptyState
import com.aeroomusic.core.ui.state.ErrorState

/** One lyric line ready for rendering: start offset in the track and its text. */
data class LyricLineData(val timeMs: Long, val text: String)

@Composable
fun LyricsScreen(
    state: UiState<List<LyricLineData>>,
    positionMs: Long,
    title: String,
    artist: String,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val subtitle = listOf(title, artist).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Lyrics" }
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AeroTopBar(title = "Lyrics", subtitle = subtitle, onBack = onBack)
        when (state) {
            is UiState.Loading -> Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 32.dp)) {
                repeat(8) { index ->
                    AeroSkeletonLine(
                        modifier = Modifier.padding(vertical = 8.dp),
                        widthFraction = if (index % 2 == 0) 0.78f else 0.62f,
                        height = 18.dp,
                    )
                }
            }
            UiState.Empty -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                EmptyState(
                    title = "No lyrics found",
                    message = "None of the lyric providers returned lines for this track.",
                    icon = Icons.Rounded.Lyrics,
                )
            }
            UiState.Offline -> ErrorState(message = "You're offline. Connect to load lyrics.", onRetry = onRetry)
            is UiState.Error -> ErrorState(message = state.message, onRetry = onRetry)
            is UiState.Content -> Box(Modifier.fillMaxWidth().weight(1f)) {
                LyricsContent(lines = state.data, positionMs = positionMs)
            }
        }
    }
}

@Composable
private fun LyricsContent(lines: List<LyricLineData>, positionMs: Long) {
    if (lines.isEmpty()) return
    val timed = lines.any { it.timeMs > 0L }
    val listState = rememberLazyListState()
    if (!timed) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 28.dp),
        ) {
            itemsIndexed(lines, key = { index, line -> "$index-plain" }) { _, line ->
                Text(
                    text = line.text,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AeroBrand.OnDarkMuted,
                    textAlign = TextAlign.Center,
                )
            }
            item { Spacer(Modifier.height(120.dp)) }
        }
        return
    }
    val activeIndex = lines.indexOfLast { it.timeMs <= positionMs }.coerceAtLeast(0)
    val animationsEnabled = LocalAnimationsEnabled.current
    LaunchedEffect(activeIndex, animationsEnabled) {
        val target = (activeIndex - 2).coerceAtLeast(0)
        if (animationsEnabled) listState.animateScrollToItem(target) else listState.scrollToItem(target)
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 28.dp),
    ) {
        itemsIndexed(lines, key = { index, line -> "$index-${line.timeMs}" }) { index, line ->
            val active = index == activeIndex
            Text(
                text = line.text,
                modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                style = if (active) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                color = if (active) AeroBrand.White else AeroBrand.OnDarkMuted,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
            )
        }
        item { Spacer(Modifier.height(120.dp)) }
    }
}
