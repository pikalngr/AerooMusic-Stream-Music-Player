# Changelog

All notable changes to AerooMusic are recorded here. This project follows a simple beta versioning scheme using `v0.1.0-beta.N` pre-release tags.

## [0.1.0-beta.7] - 2026-12-29

Seventh public beta pre-release. App version: `0.1.0` (`versionCode 7`); release tag: `v0.1.0-beta.7`; channel: Beta (Pre-release).

### New Features

- **Startup update notification**: when a newer AerooMusic beta is available as the app opens, a global update dialog appears with two clear choices: **Update sekarang** (downloads the APK and opens the system installer flow immediately) and **Update nanti** (dismisses the prompt; the update stays available from Settings -> General -> Updates).
- **Update now flow**: after download completes, the app proceeds to the install step automatically (requesting the install-packages permission if needed).
- Update prompt is rendered globally above the main app, so it can appear from any screen at launch; manual update checks in Settings continue to work as before.

### Changed

- Automatic update check at startup now surfaces the update dialog instead of only marking a pending update in Settings.
- Manual **Update sekarang** action starts download with auto-install; Settings still offers the existing download/install controls and release notes.

### Verification

- `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:provider:ytmusic:testDebugUnitTest` pass; 19 unit tests green (`HomePersonalizerTest` 4, `PlaylistLinkTest` 4, `UpdateVersionTest` 5, `InnerTubeParsersTest` 6).
- Live on Android 13 x86_64 emulator with an older build (`v0.1.0-beta.5`, `versionCode 5`) against published `v0.1.0-beta.7`: startup dialog appears over Home with `Update tersedia` (`Terpasang: v0.1.0-beta.5`, `Terbaru: v0.1.0-beta.7`), `Update nanti` dismisses to Home, and `Update sekarang` downloads the APK with progress then opens Android's install-unknown-apps permission flow. No fatal exception in logcat.
- Live website `https://aeroomusic.kanaeldev.dpdns.org/` and GitHub pre-release serve `v0.1.0-beta.7`; APK size 33,802,351 bytes, SHA-256 `275b3b13ea790422024782b34a500d282c28b0eaf9b6fbbebf83b5188ec9a5ec`.

## [0.1.0-beta.6] - 2026-12-29

Sixth public beta pre-release. App version: `0.1.0` (`versionCode 6`); release tag: `v0.1.0-beta.6`; channel: Beta (Pre-release).

### New Features

- **Trending Now from Spotify Top 50 Indonesia**: Home's Trending Now now reads Spotify's public **Top 50 - Indonesia** playlist (`37i9dQZEVXbObFQZ3JLcXt`) via its public embed page, resolves tracks to YouTube Music via search/matching, and displays them in Spotify chart order. No Spotify login or account is required.
- In-memory 20-minute cache for resolved Spotify trending tracks to avoid refetching on every Home refresh.
- If Spotify trending fails, Trending Now falls back to the YouTube Music **Trending 20 Indonesia** chart when available; otherwise the section is hidden.

### Fixed

- None beyond beta.5; the beta.5 personalization relevance fixes and chart/fallback behavior remain included.

### Verification

- `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:provider:ytmusic:testDebugUnitTest` pass (19 unit tests green).
- Live on Android 13 x86_64 emulator: Home > Trending Now showed Spotify Top 50 Indonesia order resolved to YouTube Music tracks, e.g. 01 `iqro'` - Raim Laode, 02 `Dunia Yang Nanti` - Raim Laode, 03 `Sesi Potret (feat. Ari Lesmana)` - e?au, Ari Lesmana, 04 `Amnesia` - Al Ghazali, 05 `Separuh Aku` - NOAH, 06 `Jatuh Suka` - Tulus, 07 `About You` - The 1975, 09 `Teh Hijau` - Tulus; no FATAL EXCEPTION in logcat.

## [0.1.0-beta.5] - 2026-12-29

Fifth public beta pre-release. App version: `0.1.0` (`versionCode 5`); release tag: `v0.1.0-beta.5`; channel: Beta (Pre-release).

### New Features

- **Trending Now from YouTube Music charts**: Home's Trending Now section is now populated from `FEmusic_charts` and the local **Trending 20 Indonesia** chart instead of a slice of Home shelves. Chart order is preserved.

### Fixed

- **Saran Untukmu no longer falls back to unrelated Trending tracks**: when taste enrichment returns nothing or times out, the section is hidden instead of showing generic trending songs that do not match the user's favorite artists.
- Personalization now runs favorite-artist searches (up to 3 artists) and seed radios (up to 3 taste seeds) concurrently with per-query 18-second timeouts, keeping partial results instead of discarding all requests on a single timeout. Seeds are prioritized by favorite-artist weight.
- Home Trending ordering is no longer re-ranked by favorite artist; the real chart order is kept.

### Verification

- `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:provider:ytmusic:testDebugUnitTest` pass; 19 unit tests green (`HomePersonalizerTest` 4, `PlaylistLinkTest` 4, `UpdateVersionTest` 5, `InnerTubeParsersTest` 6).
- Live on Android 13 x86_64 emulator: Home shows real YouTube Music **Trending 20 Indonesia** chart rows (Perceraian Lara, Rindu Tapi Jauh, SATU RASA CINTA, Salah, Kita Lewati Berdua, etc.) and Saran Untukmu cards matched to the taste summary (Bernadya, Nadin Amizah, Tulus); no FATAL EXCEPTION in logcat.

## [0.1.0-beta.4] - 2026-12-29

Fourth public beta pre-release. App version: `0.1.0` (`versionCode 4`); release tag: `v0.1.0-beta.4`; channel: Beta (Pre-release).

### New Features

- Personalized Home recommendations built from a local taste profile: Liked songs (weight 3), listening history (weight 2), and own playlists (weight 1); each source can be toggled independently.
- Generated **Made For You** mix and **Mix: <favorite artist>** playlist cards in the Home hero deck; each opens a full local detail playlist and can be played like any playlist.
- New **Saran Untukmu** section with taste summary line (e.g. "Karena kamu suka Bernadya, Nadin Amizah, Tulus"), plus taste chip under the hero.
- Discovery modes: **Familiar** (favorite artists first), **Seimbang** (alternating familiar and discovery), **Jelajah** (discovery-first).
- Tune icon in the Home header / "Atur" actions opens **Atur saran musikmu** modal with personalization toggle, source toggles, and mode selector; settings persisted in DataStore.
- Soft Home refresh on personalization changes, likes, playlist mutations, and import; safe fallback to the normal feed on network failure or timeout.
- Home playlist recommendations and Trending are re-ranked to favor favorite artists.

### Fixed

- None in this release; base functionality from `v0.1.0-beta.3` (playlists and link import) is unchanged.

### Verification

- `:app:assembleDebug` and `:app:testDebugUnitTest` pass; unit tests 12/12 green (`HomePersonalizerTest` 3, `PlaylistLinkTest` 4, `UpdateVersionTest` 5).
- Live on Android 13 x86_64 emulator: Home showed Made For You + Mix: Bernadya hero cards, taste chip, and Saran Untukmu row; tune modal rendered all toggles and modes; switching to Jelajah changed suggestions after reload; opening Made For You showed a 30-song detail page; no FATAL EXCEPTION in logcat.

## [0.1.0-beta.3] - 2026-12-29

Third public beta pre-release. App version: `0.1.0` (`versionCode 3`); release tag: `v0.1.0-beta.3`; channel: Beta (Pre-release).

### New Features

- User playlists: create local playlists (title + optional description) from Library -> Playlists -> "Buat playlist", persisted on-device in DataStore (`user_playlists_json`).
- Add to playlist: overflow menu "Add to playlist" on every song row in detail screens and a PlaylistAdd button on Now Playing; picker dialog lists local playlists and offers creating a new one with the pending track.
- Playlist management: local playlist detail with play/shuffle, per-track "Remove from playlist", and delete playlist from the top bar.
- Import modal ("Impor link") supporting public Spotify playlists (`open.spotify.com/playlist/...`, `spotify:playlist:...`, localized intl URLs) and YouTube Music playlists (`music.youtube.com/playlist?list=...`, `youtube.com/watch?...&list=...`, raw `PL`/`OLAK`/`RD`/`LL` IDs).
- Spotify import reads playlist metadata/tracks through BitChord's Spotify embed importer and matches each track against YouTube Music search in parallel (up to 300 tracks, title/artist scoring, unmatched count displayed). YouTube Music import uses the provider's playlist detail (title, description, cover, tracks).
- Import dialog shows progress, current status, and clear errors; a successful import opens the new playlist automatically.

### Verification

- `:app:assembleDebug` and `:app:testDebugUnitTest` pass; 9/9 unit tests green (`PlaylistLinkTest` 4 + `UpdateVersionTest` 5).
- Android 13 x86_64 emulator: create playlist "Drive", add a track from detail overflow -> 1 song, delete button present; invalid link error shown; live import of Spotify "Today's Top Hits" matched 49/50 tracks and YouTube Music "Top 50 Global" imported 50 tracks; no fatal exceptions.

### Fixed

- None in this release.

## [0.1.0-beta.2] - 2026-12-29

Second public beta pre-release. App version: `0.1.0` (`versionCode 2`); release tag: `v0.1.0-beta.2`; channel: Beta (Pre-release).

### New Features

- In-app update: automatic check once after onboarding and manual check via Settings -> General -> Updates ("Cek"), showing installed version vs latest GitHub release tag and release notes.
- Update download with progress bar into app-private `files/updates/`, APK header/size validation, and install handoff through the system package installer using FileProvider (`REQUEST_INSTALL_PACKAGES` + unknown-sources permission flow).
- GitHub Releases lookup uses the API first and falls back to the public `releases.atom` feed when the API is rate-limited; semantic version comparison handles `vX.Y.Z-beta.N` and stable tags.
- Settings Updates card visible on the General tab with status states: idle, checking, up to date, available, downloading, ready to install, error.

### Fixed

- None in this release; base functionality matches `v0.1.0-beta.1`.

### Verification

- `:app:assembleDebug` and `:app:testDebugUnitTest` pass; `UpdateVersionTest` 5/5 green.
- Live on Android 13 x86_64 emulator: Settings -> Updates shows `v0.1.0-beta.2`, auto-check and manual check report "Kamu sudah pakai versi terbaru" against GitHub release `v0.1.0-beta.2`.

## [0.1.0-beta.1] - 2026-12-29

First public beta pre-release. App version: `0.1.0` (`versionCode 1`); release tag: `v0.1.0-beta.1`; channel: Beta (Pre-release).

### New Features

- YouTube Music integration as the only metadata/streaming provider: home feed, search with filters, artist/album/playlist detail pages, radio, and library views.
- BitChord stream engine (InnerTubeX resolver with multi-client format selection and NewPipe fallback) inside one Media3 `MediaSessionService` for background playback.
- Auto queue with genre locking via Last.fm tags/similarity when an API key is configured, and YouTube Music radio + same-artist "Auto mix" fallback when tags/key are unavailable.
- Full queue controls: play all from playlist/album/artist detail, play next, move up/down, remove from queue, add to queue, clear queue, shuffle, repeat (off/all/one), and manual skip.
- Home hero playlist recommendations as a horizontal card-deck carousel from YouTube Music home shelves (up to 8 playlists, with `FEmusic_explore` / `FEmusic_new_releases` supplements when fewer than 8 are returned); single-track hero card remains only as fallback.
- Home shelves: Continue Listening (recent tracks), Liked Songs, Recently Played, Trending Now, and Refresh.
- Persistent liked tracks and recently played tracks, with a Liked tab in Library and Liked Songs shelf on Home.
- Search: debounce with 15-second timeout, genre chips/recents submission, query-change reset, stale-result guard, and offline error state with Retry.
- Offline downloads with quality ceiling applied to resolution, Downloads tab showing storage used, progress %, failed state, Retry, Cancel, and Remove; saved tracks play offline from local files.
- Playback tweaks: skip silence, speed 0.5x–2.0x, equalizer presets, audio quality ceiling, sleep timer (15/30/45/60 min) with persisted end time and remaining-time display; tweaks re-apply on player ready and audio-session changes.
- Synced lyrics from multiple providers when timestamps are available, plus plain untimed lyrics rendering.
- Editable profile name/photo and time-aware Home greeting.
- Runtime notification permission request on Android 13+ when playback starts.
- Settings top tabs (General / Developer & Support) with saved tab state, choice dialogs, developer credit, support link, and attribution.
- Dark-first emerald/teal design system with mint/aqua accent (`#7DE8D2`), glass cards/dialogs, iOS-style navigation motion, persistent predictive-back disabled, and logo-based launcher icon.

### Fixed

- Liked tracks were previously in-memory only; they are now persisted in DataStore and survive force-stop/relaunch.
- Sleep timer was not persisted; it now stores an absolute end timestamp, restores remaining minutes after restart, and clears itself on expiry.
- Queue play-all, move, remove, and play-next actions were missing or not applied by the provider; added serialized queue operations and play-generation race guards in the playback controller.
- Search could show stale results from earlier queries and had no timeout; query changes now clear results immediately and older responses are ignored.
- Equalizer, playback speed, and skip-silence could be lost on audio-session change or player ready; they are now re-applied.
- Dead/no-op controls were fixed or removed: Home header bell replaced with Refresh; Detail MoreHoriz removed and replaced by external-open plus per-track Play next / Add to queue; Queue rows gained a working actions menu.
- Plain untimed lyrics no longer attempt fake syncing/auto-scroll.
- Downloads UI now exposes real progress, failure, retry, cancel, and remove instead of a static list.
- Settings tab selection is saved across recomposition; misleading captions for equalizer/quality/sleep timer were corrected.
- Fixed small touch targets on interactive icon buttons (48 dp) and added content descriptions.
- Moved the YouTube web client API key out of tracked source into build-time `BuildConfig.BITCHORD_GOOGLE_API_KEY`, loaded from ignored `local.properties` (`BITCHORD_GOOGLE_API_KEY`) so no key literal is committed.

### UI/UX Changes

- Redesigned Now Playing: rounded-square cover scaling with viewport, title/artist with persisted Like, seek bar with times, transport controls, and bottom-anchored Up next pill; header actions for Download, Lyrics, Sleep timer, and Queue.
- Home hero changed from a single full-width card to a centered card-deck pager: active card ~60% screen width (clamped 220–248 dp), both neighbours peeking with 0.90 scale / 0.60 alpha, header outside cards, cover without overlapping badge, consistent two-line titles, tap neighbour to snap, and compact mint page indicator dots.
- Search results layout includes Top result card and tabbed filters; Library uses Playlists / Liked / Artists / Albums / Downloads tabs with clear empty/error/offline states.
- Dark glass cards, dialogs, bottom chrome scrim, and bottom navigation with animated pill/icon scale; skeletons and fades respect the system animation setting.
- Mini-player shows buffering/playing state with a 48 dp play/pause control and Next button.
- Profile photo/name card in Settings and time-aware greeting on Home.

### Known Issues

- Beta software: incomplete features, bugs, crashes, and local data resets are possible.
- Only YouTube Music is supported; provider changes can break playback, metadata, lyrics, or artwork.
- Debug APK only; no production signing or store release.
- Real-device lock-screen, screen-off playback, and physical headset/Bluetooth controls: Not yet fully tested.
- Last.fm genre-locked auto queue with a real API key: Not yet fully tested (logic covered by unit tests).
- Download retry/cancel under failing networks and search 15-second timeout under slow networks: Not yet fully tested.
- Real-device testing is limited; primary verification is on an Android 13 x86_64 emulator.
- Home hero carousel is swipe/tap only (no auto-advance) and falls back to a single-track card when the provider returns no playlist recommendations.
- 7 lint warnings remain (mostly Gradle version-catalog suggestions); 0 lint errors.
- Some BitChord features are not wired into the UI: crossfade/Automix, Hi-Res module sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, backup/sync, listen together.
