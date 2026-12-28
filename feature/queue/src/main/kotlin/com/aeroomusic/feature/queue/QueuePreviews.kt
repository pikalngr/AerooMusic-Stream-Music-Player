package com.aeroomusic.feature.queue

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.QueueEntry
import com.aeroomusic.core.model.QueueSource
import com.aeroomusic.core.model.QueueState
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState

/** Preview-only fixtures. */
object QueuePreviewData {
    private val provider = ProviderId.YOUTUBE_MUSIC
    private var counter = 0

    private fun track(title: String, artist: String, durationMs: Long, album: String? = null): Track {
        counter += 1
        return Track(
            id = "preview-queue-$counter",
            provider = provider,
            title = title,
            artist = artist,
            album = album,
            durationMs = durationMs,
        )
    }

    val entries: List<QueueEntry> = listOf(
        "Sakitnya Tuh Disini" to "Cita Citata",
        "Kangen" to "Vita Alvia",
        "Minggat" to "Vita Alvia",
        "Ojo Dibandingke" to "Denny Caknan",
        "Cinta Satu Malam" to "Melinda",
        "Tarik Sis Semongko" to "Vita Alvia",
        "Kopi Dangdut" to "Ayu Ting Ting",
        "Cinta Terlarang" to "Vita Alvia",
    ).mapIndexed { index, (title, artist) ->
        QueueEntry(
            id = "preview-q-$index",
            track = track(title, artist, 210_000L + index * 7_000L),
            source = QueueSource.AUTO_QUEUE,
            matchedGenre = "Dangdut",
            matchScore = 0.92f - index * 0.03f,
        )
    }

    val nowPlaying = QueueEntry(
        id = "preview-q-anchor",
        track = track("Teh Hijau", "Tulus", 214_000L, "Manusia"),
        source = QueueSource.USER_PICK,
        matchedGenre = "Dangdut",
        matchScore = 1f,
    )

    val state = QueueState(
        nowPlaying = nowPlaying,
        upcoming = entries,
        anchorGenre = "Dangdut",
        anchorSubGenres = listOf("Koplo", "House Dangdut", "Melayu"),
        anchorTrackTitle = "Sakitnya Tuh Disini",
        stoppedReason = null,
        refillThreshold = 3,
    )

    val stopped = state.copy(upcoming = emptyList(), stoppedReason = "No more dangdut tracks matched your genre filter on YouTube Music.")
    val emptyUpcoming = state.copy(upcoming = emptyList())
}

@Composable
private fun QueueFrame(state: UiState<QueueState>) {
    AeroTheme {
        AeroBackground(palette = CoverPalette.Ember) {
            QueueScreen(
                state = state,
                onBack = {},
                onEntryClick = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(name = "Queue · Dangdut queue", widthDp = 390, heightDp = 900)
@Composable
private fun QueueContentPreview() = QueueFrame(UiState.Content(QueuePreviewData.state))

@Preview(name = "Queue · Stopped by fallback", widthDp = 390, heightDp = 900)
@Composable
private fun QueueStoppedPreview() = QueueFrame(UiState.Content(QueuePreviewData.stopped))

@Preview(name = "Queue · Empty upcoming", widthDp = 390, heightDp = 900)
@Composable
private fun QueueEmptyUpcomingPreview() = QueueFrame(UiState.Content(QueuePreviewData.emptyUpcoming))

@Preview(name = "Queue · Loading", widthDp = 390, heightDp = 900)
@Composable
private fun QueueLoadingPreview() = QueueFrame(UiState.Loading)

@Preview(name = "Queue · Empty", widthDp = 390, heightDp = 900)
@Composable
private fun QueueEmptyPreview() = QueueFrame(UiState.Empty)

@Preview(name = "Queue · Error", widthDp = 390, heightDp = 900)
@Composable
private fun QueueErrorPreview() = QueueFrame(UiState.Error("Last.fm tags are unavailable right now."))

@Preview(name = "Queue · Offline", widthDp = 390, heightDp = 900)
@Composable
private fun QueueOfflinePreview() = QueueFrame(UiState.Offline)

@Preview(name = "Queue · Small screen", widthDp = 320, heightDp = 568)
@Composable
private fun QueueSmallPreview() = QueueFrame(UiState.Content(QueuePreviewData.state))
