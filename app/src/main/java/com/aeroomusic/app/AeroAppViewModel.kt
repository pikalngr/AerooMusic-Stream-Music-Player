package com.aeroomusic.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aeroomusic.app.provider.ProviderRegistry
import com.aeroomusic.app.system.NetworkMonitor
import com.aeroomusic.core.datastore.AppSettings
import com.aeroomusic.core.datastore.SettingsRepository
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.HomeFeed
import com.aeroomusic.core.model.LibraryContent
import com.aeroomusic.core.model.MediaDetail
import com.aeroomusic.core.model.PlayerState
import com.aeroomusic.core.model.ProviderAccount
import com.aeroomusic.core.model.ProviderError
import com.aeroomusic.core.model.ProviderException
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.QueueEntry
import com.aeroomusic.core.model.QueueState
import com.aeroomusic.core.model.RepeatMode
import com.aeroomusic.core.model.SearchFilter
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.domain.provider.MusicProvider
import com.aeroomusic.domain.queue.PlaybackQueueController
import com.aeroomusic.feature.nowplaying.LyricLineData
import com.aeroomusic.feature.onboarding.OnboardingState
import com.aeroomusic.feature.search.SearchUiState
import com.aeroomusic.feature.settings.SettingsUiState
import com.aeroomusic.provider.ytmusic.YtEngineBootstrap
import com.aeroomusic.provider.ytmusic.download.DownloadEntry
import com.aeroomusic.provider.ytmusic.download.DownloadStatus
import com.aeroomusic.provider.ytmusic.download.DownloadStore
import com.music.bitchord.data.lyrics.LyricsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppUiState(
    val ready: Boolean = false,
    val onboardingDone: Boolean = false,
    val provider: ProviderId = ProviderId.YOUTUBE_MUSIC,
    val onboardingSelection: ProviderId? = null,
    val home: UiState<HomeFeed> = UiState.Loading,
    val library: UiState<LibraryContent> = UiState.Loading,
    val detail: UiState<MediaDetail> = UiState.Loading,
    val queue: UiState<QueueState> = UiState.Empty,
    val lyrics: UiState<List<LyricLineData>> = UiState.Empty,
    val player: UiState<PlayerState> = UiState.Empty,
    val settings: SettingsUiState = SettingsUiState(),
    val search: SearchUiState = SearchUiState(),
    val playerState: PlayerState = PlayerState(),
    val queueState: QueueState = QueueState(),
    val likedIds: Set<String> = emptySet(),
    val likedTracks: List<Track> = emptyList(),
    val recentTracks: List<Track> = emptyList(),
    val downloads: Map<String, DownloadEntry> = emptyMap(),
    val downloadsBytes: Long = 0L,
    val online: Boolean = true,
    val toast: String? = null,
)

@HiltViewModel
class AeroAppViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val settingsRepo: SettingsRepository,
    private val registry: ProviderRegistry,
    private val queueController: PlaybackQueueController,
    private val networkMonitor: NetworkMonitor,
    private val downloads: DownloadStore,
) : ViewModel() {

    private val _ui = MutableStateFlow(AppUiState())
    val ui: StateFlow<AppUiState> = _ui.asStateFlow()

    private var activeProvider: MusicProvider? = null
    private var currentSettings: AppSettings = AppSettings()
    private var playerJob: Job? = null
    private var searchJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var lyricsJob: Job? = null
    private var lyricsTrackId: String? = null
    private var lastDetail: Pair<DetailKind, String>? = null
    private var homeJob: Job? = null
    private var libraryJob: Job? = null
    private var detailJob: Job? = null
    private var scheduledSleepEndAt: Long? = null
    private var appliedSpeed: Float? = null
    private var appliedSkipSilence: Boolean? = null
    private var appliedEqualizer: String? = null
    private var appliedQuality: String? = null

    init {
        viewModelScope.launch {
            queueController.queueState.collect { qs ->
                _ui.update { s ->
                    val stopped = qs.stoppedReason
                    val queueUi: UiState<QueueState> = when {
                        qs.nowPlaying != null || qs.upcoming.isNotEmpty() -> UiState.Content(qs)
                        stopped != null -> UiState.Error(stopped)
                        else -> UiState.Empty
                    }
                    s.copy(queueState = qs, queue = queueUi)
                }
            }
        }
        viewModelScope.launch {
            networkMonitor.online.collect { online ->
                _ui.update { it.copy(online = online) }
            }
        }
        viewModelScope.launch {
            downloads.entries.collect { entries ->
                val usedBytes = entries.values
                    .filter { it.status == DownloadStatus.DOWNLOADED }
                    .sumOf { entry -> entry.filePath?.let { File(it).length() } ?: 0L }
                _ui.update { it.copy(downloads = entries, downloadsBytes = usedBytes) }
            }
        }
        viewModelScope.launch {
            settingsRepo.settings.collect { s ->
                val previous = currentSettings
                currentSettings = s
                val provider = registry.get(s.provider)
                val providerChanged = activeProvider == null || activeProvider?.id != provider.id
                val onboardingJustDone = s.onboardingDone && !previous.onboardingDone
                if (providerChanged) {
                    switchActiveProvider(provider, s.autoQueueEnabled)
                } else {
                    queueController.setAutoQueueEnabled(s.autoQueueEnabled)
                }
                if (appliedQuality != s.audioQuality || appliedSpeed != s.playbackSpeed ||
                    appliedSkipSilence != s.skipSilence || appliedEqualizer != s.equalizerPreset ||
                    providerChanged
                ) {
                    applyPlaybackTweaks(provider, s)
                    appliedQuality = s.audioQuality
                    appliedSpeed = s.playbackSpeed
                    appliedSkipSilence = s.skipSilence
                    appliedEqualizer = s.equalizerPreset
                }
                syncSleepTimer(s.sleepTimerEndAtMs)
                val recent = runCatching { SettingsRepository.decodeTracks(s.recentTracksJson) }.getOrDefault(emptyList())
                val likedTracks = s.likedTracks
                _ui.update { st ->
                    st.copy(
                        ready = true,
                        onboardingDone = s.onboardingDone,
                        provider = s.provider,
                        search = st.search.copy(recent = s.recentSearches),
                        likedTracks = likedTracks,
                        likedIds = likedTracks.map { it.id }.toSet(),
                        recentTracks = recent,
                        settings = st.settings.copy(
                            provider = s.provider,
                            dynamicCoverColors = s.dynamicCoverColors,
                            autoQueueEnabled = s.autoQueueEnabled,
                            playbackSpeed = s.playbackSpeed,
                            skipSilence = s.skipSilence,
                            equalizerPreset = s.equalizerPreset,
                            audioQuality = s.audioQuality,
                            animationsEnabled = s.animationsEnabled,
                            profileName = s.profileName,
                            profileAvatarPath = s.profileAvatarPath,
                            sleepTimerEndAtMs = s.sleepTimerEndAtMs,
                        ),
                    )
                }
                if (s.profileName.isNotBlank()) {
                    _ui.update { st ->
                        val homeState = st.home
                        if (homeState is UiState.Content) {
                            st.copy(home = UiState.Content(homeState.data.copy(greetingName = s.profileName)))
                        } else {
                            st
                        }
                    }
                }
                if (s.onboardingDone && (providerChanged || onboardingJustDone)) {
                    _ui.update { it.copy(onboardingDone = true) }
                    loadHome()
                    loadLibrary()
                    refreshAccount()
                }
            }
        }
    }

    // ------------------------------------------------------------- providers

    private fun switchActiveProvider(provider: MusicProvider, autoQueueEnabled: Boolean) {
        playerJob?.cancel()
        activeProvider = provider
        queueController.attach(provider, viewModelScope, autoQueueEnabled)
        playerJob = viewModelScope.launch {
            provider.playerState.collect { ps ->
                _ui.update { st ->
                    st.copy(
                        playerState = ps,
                        player = if (ps.current == null) UiState.Empty else UiState.Content(ps),
                    )
                }
                val current = ps.current
                if (current != null && current.id != lyricsTrackId) {
                    loadLyrics(current)
                } else if (current == null && lyricsTrackId != null) {
                    lyricsTrackId = null
                    lyricsJob?.cancel()
                    _ui.update { it.copy(lyrics = UiState.Empty) }
                }
            }
        }
    }

    // ------------------------------------------------------------ onboarding

    fun setOnboardingSelection(id: ProviderId) {
        _ui.update { it.copy(onboardingSelection = id) }
    }

    fun completeOnboarding() {
        val selected = _ui.value.onboardingSelection ?: _ui.value.provider
        viewModelScope.launch {
            settingsRepo.setProvider(selected)
            settingsRepo.setOnboardingDone(true)
        }
    }

    fun onboardingState(): OnboardingState = OnboardingState(selectedProvider = _ui.value.onboardingSelection ?: _ui.value.provider)

    // ------------------------------------------------------------------ home

    fun refreshHome() = loadHome()

    private fun loadHome() {
        val provider = activeProvider ?: return
        homeJob?.cancel()
        _ui.update { it.copy(home = UiState.Loading) }
        homeJob = viewModelScope.launch {
            try {
                val feed = provider.home()
                if (activeProvider !== provider) return@launch
                val profileName = currentSettings.profileName
                val displayFeed = if (profileName.isNotBlank()) {
                    feed.copy(greetingName = profileName)
                } else {
                    feed
                }
                val empty = displayFeed.heroTrack == null && displayFeed.heroPlaylists.isEmpty() && displayFeed.recentlyPlayed.isEmpty() && displayFeed.trending.isEmpty()
                _ui.update { it.copy(home = if (empty) UiState.Empty else UiState.Content(displayFeed)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ProviderException) {
                if (activeProvider !== provider) return@launch
                _ui.update { it.copy(home = errorFor(e.error)) }
            } catch (e: Exception) {
                if (activeProvider !== provider) return@launch
                _ui.update { it.copy(home = UiState.Error(e.message ?: "Could not load Home.")) }
            }
        }
    }

    // --------------------------------------------------------------- library

    fun refreshLibrary() = loadLibrary()

    private fun loadLibrary() {
        val provider = activeProvider ?: return
        libraryJob?.cancel()
        _ui.update { it.copy(library = UiState.Loading) }
        libraryJob = viewModelScope.launch {
            try {
                val content = provider.library()
                if (activeProvider !== provider) return@launch
                val empty = content.playlists.isEmpty() && content.artists.isEmpty() && content.albums.isEmpty()
                _ui.update { it.copy(library = if (empty) UiState.Empty else UiState.Content(content)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ProviderException) {
                if (activeProvider !== provider) return@launch
                _ui.update { it.copy(library = errorFor(e.error)) }
            } catch (e: Exception) {
                if (activeProvider !== provider) return@launch
                _ui.update { it.copy(library = UiState.Error(e.message ?: "Could not load your library.")) }
            }
        }
    }

    // ---------------------------------------------------------------- search

    fun onSearchQueryChange(query: String) {
        // Never leave old results on screen for a changed query: drop straight back to idle/loading.
        _ui.update { st ->
            st.copy(
                search = st.search.copy(
                    query = query,
                    results = if (query.isBlank()) null else UiState.Loading,
                ),
            )
        }
        searchJob?.cancel()
        if (query.isBlank()) return
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            runSearch(query, _ui.value.search.filter)
        }
    }

    fun searchFromSuggestion(query: String) {
        _ui.update { st ->
            st.copy(search = st.search.copy(query = query, results = if (query.isBlank()) null else UiState.Loading))
        }
        submitSearch()
    }

    fun submitSearch() {
        val q = _ui.value.search.query.trim()
        if (q.isEmpty()) return
        searchJob?.cancel()
        viewModelScope.launch { runCatching { settingsRepo.addRecentSearch(q) } }
        searchJob = viewModelScope.launch { runSearch(q, _ui.value.search.filter) }
    }

    fun onSearchFilterChange(filter: SearchFilter) {
        _ui.update { it.copy(search = it.search.copy(filter = filter)) }
        val q = _ui.value.search.query.trim()
        if (q.isNotEmpty() && _ui.value.search.results != null) {
            searchJob?.cancel()
            searchJob = viewModelScope.launch { runSearch(q, filter) }
        }
    }

    fun retrySearch() {
        val q = _ui.value.search.query.trim()
        if (q.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch { runSearch(q, _ui.value.search.filter) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { settingsRepo.clearRecentSearches() }
    }

    private suspend fun runSearch(query: String, filter: SearchFilter) {
        val provider = activeProvider ?: return
        if (_ui.value.search.query.trim() != query.trim()) return
        _ui.update { it.copy(search = it.search.copy(results = UiState.Loading)) }
        try {
            val results = withTimeoutOrNull(SEARCH_TIMEOUT_MS) { provider.search(query.trim(), filter) }
            if (activeProvider !== provider) return
            if (_ui.value.search.query.trim() != query.trim()) return
            val next = when {
                results == null -> UiState.Error("Search timed out. Check your connection and try again.")
                results.isEmpty() -> UiState.Empty
                else -> UiState.Content(results)
            }
            _ui.update { it.copy(search = it.search.copy(results = next)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: ProviderException) {
            if (activeProvider !== provider) return
            if (_ui.value.search.query.trim() != query.trim()) return
            _ui.update { it.copy(search = it.search.copy(results = errorFor(e.error))) }
        } catch (e: Exception) {
            if (_ui.value.search.query.trim() != query.trim()) return
            _ui.update { it.copy(search = it.search.copy(results = UiState.Error(e.message ?: "Search failed."))) }
        }
    }

    // ---------------------------------------------------------------- detail

    fun loadDetail(kind: DetailKind, id: String) {
        val provider = activeProvider ?: return
        lastDetail = kind to id
        detailJob?.cancel()
        _ui.update { it.copy(detail = UiState.Loading) }
        detailJob = viewModelScope.launch {
            try {
                val detail = provider.detail(kind, id)
                if (activeProvider !== provider || lastDetail != (kind to id)) return@launch
                _ui.update {
                    it.copy(detail = if (detail.tracks.isEmpty()) UiState.Empty else UiState.Content(detail))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ProviderException) {
                if (activeProvider !== provider || lastDetail != (kind to id)) return@launch
                _ui.update { it.copy(detail = errorFor(e.error)) }
            } catch (e: Exception) {
                if (activeProvider !== provider || lastDetail != (kind to id)) return@launch
                _ui.update { it.copy(detail = UiState.Error(e.message ?: "Could not load this page.")) }
            }
        }
    }

    fun retryDetail() {
        lastDetail?.let { (kind, id) -> loadDetail(kind, id) }
    }

    /** Play every track in the currently open detail (in order or shuffled) as the user queue. */
    fun playDetailAll(shuffle: Boolean = false) {
        val detail = (_ui.value.detail as? UiState.Content)?.data ?: return
        if (detail.tracks.isEmpty()) return
        queueController.playAll(detail.tracks, shuffle)
    }

    // -------------------------------------------------------------- playback

    fun playTrack(track: Track) {
        if (activeProvider == null) return
        queueController.onUserPick(track)
    }

    fun playQueueEntry(entry: QueueEntry) {
        if (activeProvider == null) return
        queueController.onUserPick(entry.track)
    }

    fun togglePlayPause() = queueController.togglePlayPause()

    fun next() = queueController.next()

    fun previous() = queueController.previous()

    fun seekTo(fraction: Float) {
        val ps = _ui.value.playerState
        val duration = ps.durationMs.takeIf { it > 0 } ?: ps.current?.durationMs ?: return
        queueController.seekTo((fraction.coerceIn(0f, 1f) * duration).toLong())
    }

    fun toggleShuffle() = queueController.setShuffle(!_ui.value.playerState.shuffle)

    fun cycleRepeat() {
        val next = when (_ui.value.playerState.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        queueController.setRepeat(next)
    }

    fun clearQueue() = queueController.clearQueue()

    fun removeQueueEntry(entryId: String) = queueController.removeUpcoming(entryId)

    fun playQueueEntryNext(entryId: String) {
        queueController.playNext(entryId)
        notify("Playing next")
    }

    fun moveQueueEntry(entryId: String, delta: Int) = queueController.moveUpcoming(entryId, delta)

    fun playTrackNext(track: Track) {
        if (activeProvider == null) return
        queueController.enqueueNextTrack(track)
        notify("Playing next: ${track.title}")
    }

    fun addTrackToQueue(track: Track) {
        if (activeProvider == null) return
        queueController.addToQueueTrack(track)
        notify("Added to queue: ${track.title}")
    }

    fun toggleLike(track: Track? = null) {
        val target = track ?: _ui.value.playerState.current ?: return
        val existing = _ui.value.likedTracks
        val updated = if (existing.any { it.id == target.id }) {
            existing.filterNot { it.id == target.id }
        } else {
            listOf(target) + existing
        }
        _ui.update {
            it.copy(
                likedTracks = updated,
                likedIds = updated.map { t -> t.id }.toSet(),
            )
        }
        viewModelScope.launch { settingsRepo.setLikedTracks(updated) }
    }

    // -------------------------------------------------------------- settings

    fun requestProviderSwitch(target: ProviderId) {
        _ui.update { it.copy(settings = it.settings.copy(pendingSwitch = target)) }
    }

    fun dismissProviderSwitch() {
        _ui.update { it.copy(settings = it.settings.copy(pendingSwitch = null)) }
    }

    fun confirmProviderSwitch() {
        val target = _ui.value.settings.pendingSwitch ?: return
        if (target == _ui.value.provider) {
            dismissProviderSwitch()
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(settings = it.settings.copy(isSwitching = true)) }
            val old = activeProvider
            // Switching sources always stops playback and empties the queue before the new source attaches.
            queueController.detach()
            if (old != null) {
                runCatching { old.stop() }
            }
            _ui.update { s ->
                s.copy(
                    home = UiState.Loading,
                    library = UiState.Loading,
                    detail = UiState.Loading,
                    queue = UiState.Empty,
                    player = UiState.Empty,
                    playerState = PlayerState(),
                    queueState = QueueState(),
                    search = SearchUiState(recent = s.search.recent),
                    likedIds = emptySet(),
                    likedTracks = emptyList(),
                    settings = s.settings.copy(
                        pendingSwitch = null,
                        isSwitching = false,
                        provider = target,
                        account = ProviderAccount(provider = target, isSignedIn = false),
                        notice = "Switched to ${target.displayName}. Playback stopped and the queue was cleared.",
                    ),
                )
            }
            settingsRepo.setProvider(target)
        }
    }

    fun setDynamicCoverColors(enabled: Boolean) {
        _ui.update { it.copy(settings = it.settings.copy(dynamicCoverColors = enabled)) }
        viewModelScope.launch { settingsRepo.setDynamicCoverColors(enabled) }
    }

    fun setAutoQueueEnabled(enabled: Boolean) {
        _ui.update { it.copy(settings = it.settings.copy(autoQueueEnabled = enabled)) }
        viewModelScope.launch { settingsRepo.setAutoQueueEnabled(enabled) }
    }

    private fun applyPlaybackTweaks(provider: MusicProvider, s: AppSettings) {
        runCatching { YtEngineBootstrap.setAudioQuality(s.audioQuality) }
        viewModelScope.launch {
            runCatching { provider.setPlaybackSpeed(s.playbackSpeed) }
            runCatching { provider.setSkipSilence(s.skipSilence) }
            runCatching { provider.setEqualizerPreset(s.equalizerPreset) }
        }
    }

    private fun qualityKbps(quality: String): Int = when (quality) {
        "low" -> 64
        "normal" -> 128
        "high" -> 256
        else -> Int.MAX_VALUE
    }

    fun setSkipSilence(enabled: Boolean) {
        _ui.update { it.copy(settings = it.settings.copy(skipSilence = enabled)) }
        viewModelScope.launch {
            settingsRepo.setSkipSilence(enabled)
            activeProvider?.let { p -> runCatching { p.setSkipSilence(enabled) } }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _ui.update { it.copy(settings = it.settings.copy(playbackSpeed = speed)) }
        viewModelScope.launch {
            settingsRepo.setPlaybackSpeed(speed)
            activeProvider?.let { p -> runCatching { p.setPlaybackSpeed(speed) } }
        }
        notify("Playback speed ${speed}x")
    }

    fun cyclePlaybackSpeed() {
        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val current = _ui.value.settings.playbackSpeed
        val index = speeds.indexOfFirst { kotlin.math.abs(it - current) < 0.01f }
        setPlaybackSpeed(speeds[(index + 1) % speeds.size])
    }

    fun setEqualizerPreset(preset: String) {
        _ui.update { it.copy(settings = it.settings.copy(equalizerPreset = preset)) }
        viewModelScope.launch {
            settingsRepo.setEqualizerPreset(preset)
            activeProvider?.let { p -> runCatching { p.setEqualizerPreset(preset) } }
        }
        notify("Equalizer: ${preset.replaceFirstChar { it.uppercase() }}")
    }

    fun cycleEqualizer() {
        val presets = listOf("off", "flat", "bass", "vocal", "treble", "rock", "pop", "jazz", "classical", "electronic")
        val index = presets.indexOf(_ui.value.settings.equalizerPreset)
        setEqualizerPreset(presets[(index + 1) % presets.size])
    }

    fun setAudioQuality(quality: String) {
        val labels = mapOf(
            "low" to "Low · 64 kbps",
            "normal" to "Normal · 128 kbps",
            "high" to "High · 256 kbps",
            "max" to "Best available",
        )
        _ui.update { it.copy(settings = it.settings.copy(audioQuality = quality)) }
        viewModelScope.launch { settingsRepo.setAudioQuality(quality) }
        runCatching { YtEngineBootstrap.setAudioQuality(quality) }
        notify("Audio quality: ${labels[quality] ?: quality}")
    }

    fun cycleAudioQuality() {
        val qualities = listOf("low", "normal", "high", "max")
        val index = qualities.indexOf(_ui.value.settings.audioQuality)
        setAudioQuality(qualities[(index + 1) % qualities.size])
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        _ui.update { it.copy(settings = it.settings.copy(animationsEnabled = enabled)) }
        viewModelScope.launch { settingsRepo.setAnimationsEnabled(enabled) }
    }

    fun setProfileName(name: String) {
        val cleaned = name.trim().take(40)
        _ui.update { st ->
            val updatedHome = if (st.home is UiState.Content && cleaned.isNotBlank()) {
                UiState.Content(st.home.data.copy(greetingName = cleaned))
            } else st.home
            st.copy(
                settings = st.settings.copy(profileName = cleaned),
                home = updatedHome,
            )
        }
        viewModelScope.launch { settingsRepo.setProfileName(cleaned) }
    }

    fun setProfileAvatar(uriString: String?) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                val dir = appContext.filesDir
                if (uriString == null) {
                    dir.listFiles()
                        ?.filter { it.name.startsWith("profile_avatar") }
                        ?.forEach { runCatching { it.delete() } }
                    null
                } else {
                    runCatching {
                        val file = File(dir, "profile_avatar_${System.currentTimeMillis()}.img")
                        val input = appContext.contentResolver.openInputStream(uriString.toUri())
                            ?: return@runCatching null
                        input.use { src -> file.outputStream().use { dst -> src.copyTo(dst) } }
                        dir.listFiles()
                            ?.filter { it.name.startsWith("profile_avatar") && it != file }
                            ?.forEach { runCatching { it.delete() } }
                        file.absolutePath
                    }.getOrNull()
                }
            }
            _ui.update { it.copy(settings = it.settings.copy(profileAvatarPath = savedPath)) }
            settingsRepo.setProfileAvatarPath(savedPath)
        }
    }

    fun retryLyrics() {
        val track = _ui.value.playerState.current ?: return
        lyricsTrackId = null
        loadLyrics(track)
    }

    fun toggleDownload(track: Track) {
        when (_ui.value.downloads[track.id]?.status) {
            DownloadStatus.DOWNLOADED -> {
                downloads.remove(track.id)
                notify("Download removed")
            }
            DownloadStatus.DOWNLOADING -> {
                val percent = ((_ui.value.downloads[track.id]?.progress ?: 0f) * 100).toInt()
                notify("Downloading ${track.title} · $percent%")
            }
            else -> {
                downloads.download(track, qualityKbps(currentSettings.audioQuality))
                notify("Downloading ${track.title}")
            }
        }
    }

    fun cancelDownload(track: Track) {
        downloads.remove(track.id)
        notify("Download cancelled")
    }

    fun retryDownload(track: Track) {
        downloads.download(track, qualityKbps(currentSettings.audioQuality))
        notify("Retrying download: ${track.title}")
    }

    fun removeDownload(track: Track) {
        downloads.remove(track.id)
        notify("Download removed")
    }

    private fun loadLyrics(track: Track) {
        lyricsTrackId = track.id
        lyricsJob?.cancel()
        _ui.update { it.copy(lyrics = UiState.Loading) }
        lyricsJob = viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    LyricsRepository.lyrics(
                        videoId = track.id,
                        title = track.title,
                        artist = track.artist,
                        durationMs = if (track.durationMs > 0) track.durationMs else _ui.value.playerState.durationMs,
                        album = track.album,
                    )
                }
            }.getOrNull()
            if (lyricsTrackId != track.id) return@launch
            val lines = result?.lines
                ?.filter { it.text.isNotBlank() }
                ?.map { LyricLineData(timeMs = it.timeMs, text = it.text) }
                .orEmpty()
            _ui.update { it.copy(lyrics = if (lines.isEmpty()) UiState.Empty else UiState.Content(lines)) }
        }
    }

    fun setSleepTimer(minutes: Int?) {
        val endAt = minutes?.let { System.currentTimeMillis() + it * 60_000L }
        scheduledSleepEndAt = endAt
        scheduleSleepTimer(endAt, persist = true)
        _ui.update {
            it.copy(settings = it.settings.copy(sleepTimerMinutes = minutes, sleepTimerEndAtMs = endAt))
        }
        if (minutes != null) {
            notify("Sleep timer set for $minutes min")
        } else {
            notify("Sleep timer off")
        }
        viewModelScope.launch { settingsRepo.setSleepTimerEndAt(endAt) }
    }

    private fun syncSleepTimer(endAt: Long?) {
        if (endAt == scheduledSleepEndAt) return
        scheduledSleepEndAt = endAt
        if (endAt == null) {
            scheduleSleepTimer(null, persist = false)
            _ui.update { it.copy(settings = it.settings.copy(sleepTimerMinutes = null, sleepTimerEndAtMs = null)) }
        } else {
            scheduleSleepTimer(endAt, persist = false)
            val remainingMin = ((endAt - System.currentTimeMillis() + 59_999L) / 60_000L).toInt().coerceAtLeast(1)
            _ui.update {
                it.copy(settings = it.settings.copy(sleepTimerMinutes = remainingMin, sleepTimerEndAtMs = endAt))
            }
        }
    }

    private fun scheduleSleepTimer(endAt: Long?, persist: Boolean) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (endAt == null) return
        sleepTimerJob = viewModelScope.launch {
            val remaining = endAt - System.currentTimeMillis()
            if (remaining > 0L) delay(remaining)
            queueController.pause()
            scheduledSleepEndAt = null
            _ui.update { it.copy(settings = it.settings.copy(sleepTimerMinutes = null, sleepTimerEndAtMs = null)) }
            settingsRepo.setSleepTimerEndAt(null)
            notify("Sleep timer ended. Playback paused.")
        }
    }

    fun cycleSleepTimer() {
        val options = listOf<Int?>(null, 15, 30, 45, 60)
        val current = _ui.value.settings.sleepTimerMinutes
        val index = options.indexOf(current)
        setSleepTimer(options[(index + 1) % options.size])
    }

    fun refreshAccount() {
        val provider = activeProvider ?: return
        viewModelScope.launch {
            val account = runCatching { provider.account() }.getOrElse { e ->
                if (e is CancellationException) throw e
                ProviderAccount(provider = provider.id, isSignedIn = false)
            }
            if (activeProvider !== provider) return@launch
            _ui.update { it.copy(settings = it.settings.copy(account = account)) }
        }
    }

    fun openExternal(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
        }.onFailure { notify("No browser available for this link.") }
    }

    fun notify(message: String) {
        _ui.update { it.copy(toast = message) }
    }

    fun consumeToast() {
        _ui.update { it.copy(toast = null) }
    }

    private fun errorFor(error: ProviderError): UiState<Nothing> = when (error) {
        ProviderError.Network, ProviderError.Timeout -> UiState.Offline
        else -> UiState.Error(error.userMessage)
    }

    override fun onCleared() {
        queueController.detach()
        super.onCleared()
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 450L
        const val SEARCH_TIMEOUT_MS = 15_000L
    }
}
