package com.aeroomusic.core.datastore

import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.Track

data class AppSettings(
    val onboardingDone: Boolean = false,
    val provider: ProviderId = ProviderId.YOUTUBE_MUSIC,
    val dynamicCoverColors: Boolean = true,
    val autoQueueEnabled: Boolean = true,
    val playbackSpeed: Float = 1.0f,
    val skipSilence: Boolean = false,
    val equalizerPreset: String = "off",
    val audioQuality: String = "high",
    val animationsEnabled: Boolean = true,
    val profileName: String = "",
    val profileAvatarPath: String? = null,
    val recentSearches: List<String> = emptyList(),
    val visitorData: String? = null,
    val recentTracksJson: String? = null,
    val likedTracksJson: String? = null,
    val likedTracks: List<Track> = emptyList(),
    val sleepTimerEndAtMs: Long? = null,
)
