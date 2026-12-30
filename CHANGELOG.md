# Changelog

All notable changes to AerooMusic are recorded here. The project uses `v0.1.0-beta.N` pre-release tags.

## [0.1.0-beta.12] - 2026-12-30 (production-signed, published)

Twelfth public beta pre-release, hardening Search guest-identity recovery after beta.11. App version `0.1.0` (`versionCode 12`); tag `v0.1.0-beta.12`; channel Beta (Pre-release); published on GitHub Releases and the website. Canonical APK `AerooMusic-v0.1.0-beta.12.apk`, 24,091,882 bytes, SHA-256 `0a67819c37abfcccda309dc05232ffebf68fd3096d48c8ec74f8b7ca2e640c1a`, package `com.aeroomusic.app`, non-debuggable, v2-signed with the production certificate SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`.

- Release: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/tag/v0.1.0-beta.12`
- Asset: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.12/AerooMusic-v0.1.0-beta.12.apk`
- Website: `https://aeroomusic.kanaeldev.dpdns.org/` (download links use `?v=20261230f`)

### Fixed

- **Search HTTP 403 recovery on guest search:** a forced guest-config refresh now always mints a fresh visitor id, even when the initial home/config scrape fails or returns the same stale id, and never reuses the rejected visitor id. On HTTP 401/403 the lightweight client retries with the fresh identity, then retries once without visitor data/header if still rejected; recovery is bounded to two steps and applies only to 401/403.
- **Bounded Search network calls:** the lightweight client uses dedicated bounded HTTP clients — 6 seconds for config calls and 15 seconds for search request calls — with interrupted calls mapped to the timeout error. The UI search budget is raised from 45 seconds to 75 seconds so recovery has room without hanging.
- **Carried forward from beta.11:** Play All / Shuffle playlist queue order fix, 6-hour guest-config TTL, and Search timeout/fallback behavior.

### Verification

- Unit tests: 114 tests across 19 suites, 0 failures (including `AnonymousWebConfigTest` 4, with new coverage that a refreshed visitor never reuses the rejected identity and the two-step 401/403 recovery policy).
- Build: signed production beta.12 release (`-PaerooReleaseLine=beta9`, `versionCode 12`) builds cleanly; `apksigner verify --print-certs` reports v2 Verified and production signer SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`; APK is 24,091,882 bytes, `versionName 0.1.0`, non-debuggable.
- Live release check on Android 13 x86_64 emulator: installed production beta.11, upgraded in place with `adb install -r` beta.12 (no uninstall), completed onboarding, and Search returned real results for `sekian` (Top result The Jeblogs, 4.37M monthly), `tulus` (Top result Tulus, 45.7M monthly), and after force-stop cold start `pamungkas` (Top result Pamungkas, 9.67M monthly), with no 403, no timeout, and no `FATAL EXCEPTION`.
- GitHub pre-release and website serve the canonical beta.12 artifact and updated page with the new hash and cache-busted links; public APK downloads re-hash to `0a67819c37abfcccda309dc05232ffebf68fd3096d48c8ec74f8b7ca2e640c1a`.

## [0.1.0-beta.11] - 2026-12-30 (production-signed, published)

Eleventh public beta pre-release, published so production-signed beta.10 installs can update in place from inside the app. App version `0.1.0` (`versionCode 11`); tag `v0.1.0-beta.11`; channel Beta (Pre-release); published on GitHub Releases and the website. Canonical APK `AerooMusic-v0.1.0-beta.11.apk`, 24,091,882 bytes, SHA-256 `bc7ea04c14d7c978240712dc8c8aad5baded966578679e1a32ae8be82d0cf480`, package `com.aeroomusic.app`, non-debuggable, v2-signed with the production certificate SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`.

- Release: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/tag/v0.1.0-beta.11`
- Asset: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.11/AerooMusic-v0.1.0-beta.11.apk`
- Website: `https://aeroomusic.kanaeldev.dpdns.org/` (download links use `?v=20261230e`)

### Fixed

- **Search HTTP 403 on guest search:** the lightweight guest client caches its config for 6 hours instead of forever, refreshes the guest identity once on 401/403, and mints a fresh visitor id from the YouTube bootstrap when the music home shell returns the same stale id. The signed-out catalog path also guarantees a forced refresh never reuses the rejected visitor id. Fixes "The music service refused this request (403)" on Search.
- **Play All queue leaves the playlist:** `Play All` and `Shuffle` from playlist/album/artist/Trending detail enable a fixed playlist queue mode. Auto-queue genre/radio refills are disabled for that queue, so short playlists and the last few songs no longer pull in off-playlist tracks. Single-track user picks keep Auto mix/radio. Player shuffle is reset for pre-ordered playlists.
- **Skip and append ordering:** `appendQueue` serializes pending appends instead of cancelling the unresolved tail, so playlist tracks can no longer be truncated by a concurrent refill. `next()` waits briefly for the next playlist item to finish resolving before skipping. Removing a track from the queue keeps the remaining order.
- **Unit coverage:** new `PlaybackQueueControllerTest` (5 tests) covers Play All order through skips without refills, short/single-track Play All, single pick Auto mix, shuffle permutation, and remove-from-queue ordering.

### Verification

- Unit tests: 113 tests across 19 suites, 0 failures (including `PlaybackQueueControllerTest` 5 and `AnonymousWebConfigTest` 3).
- Build: signed production beta.11 release (`-PaerooReleaseLine=beta9`, `versionCode 11`) builds cleanly; `apksigner verify --print-certs` reports v2 Verified and production signer SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`; APK is 24,091,882 bytes, `versionName 0.1.0`, non-debuggable.
- Debug build live check on Android 13 x86_64 emulator: Search query `sekian` returns results (`Top result` playlist `sekian terimakasih`) with `BitChord: search:ALL ok`; playlist detail opens with 37 songs and Play All wired. Streaming itself hit emulator network/YouTube extraction limits (`no playable clients`), unrelated to queue logic.
- Queue behavior verified deterministically by `:domain:queue:test` (Play All + next/skip stays within playlist order, zero radio refill calls).
- GitHub pre-release and website serve the canonical beta.11 artifact and updated page with the new hash and cache-busted links.

## [0.1.0-beta.10] - 2026-12-30 (production-signed, published)

Tenth public beta pre-release, published so production-signed beta.9 installs can update in place from inside the app. App version `0.1.0` (`versionCode 10`); tag `v0.1.0-beta.10`; channel Beta (Pre-release); published on GitHub Releases and the website. Canonical APK `AerooMusic-v0.1.0-beta.10.apk`, 24,075,498 bytes, SHA-256 `d241662e6c3c13e0c2ab64abf5a5bd32b77bb973436e260d161c1299bc01b2bd`, package `com.aeroomusic.app`, non-debuggable, v2-signed with the production certificate SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`.

- Release: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/tag/v0.1.0-beta.10`
- Asset: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.10/AerooMusic-v0.1.0-beta.10.apk`
- Website: `https://aeroomusic.kanaeldev.dpdns.org/` (download links use `?v=20261230d`)

### Changed

- Version bump only (`versionCode 9` to `10`); Search timeout/fallback fixes, the global Trending Now chart and dedicated screen, update notifications, Now Playing upgrade, and the rest of the beta.9 feature set are carried forward unchanged. Same production signing key, so beta.9 updates in place.

### Verification

- Unit tests: 108 tests across 18 suites, 0 failures (90 tests / 16 suites via `testDebugUnitTest`, 18 tests / 2 suites via `:domain:queue:test`).
- Build: signed production beta.10 release (`-PaerooReleaseLine=beta9`, `versionCode 10`) builds cleanly; `apksigner verify --print-certs` reports v2 Verified and production signer SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`; APK is 24,075,498 bytes and non-debuggable.
- Emulator production beta.10 (Android 13 x86_64): installed production-signed beta.9, checked update from the app, downloaded the canonical beta.10 APK from GitHub Releases, verified signer/versionCode, and opened the system installer in place; no app `FATAL EXCEPTION`.
- GitHub pre-release and website serve the canonical beta.10 artifact and updated page; website contains the new hash and cache-busted links, with no references to upstream data sources.

## [0.1.0-beta.9] - 2026-12-30 (production-signed, published)

Ninth public beta pre-release. App version `0.1.0` (`versionCode 9`); tag `v0.1.0-beta.9`; channel Beta (Pre-release); published on GitHub Releases and the website. Canonical APK `AerooMusic-v0.1.0-beta.9.apk`, 24,075,498 bytes, SHA-256 `a4473a9246f0aaafe8080d40b83e7eda0f19923f2cf668fc89ba00ef4f0d3195`, package `com.aeroomusic.app`, non-debuggable, v2-signed with production certificate SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`.

- Release: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/tag/v0.1.0-beta.9`
- Asset: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.9/AerooMusic-v0.1.0-beta.9.apk`
- Website: `https://aeroomusic.kanaeldev.dpdns.org/` (download links use `?v=20261230c`)

### Fixed

- **Search timeout and slow-network recovery:** the UI search budget is 45 seconds, primary catalog search is bounded to 12 seconds, and Forbidden/Timeout/Network failures fall through to the lightweight client with its own live config. Unit coverage: `SearchFallbackPolicyTest` 3.
- **Search HTTP 403 regression:** signed-out Search bootstraps a live guest identity, sends a browser User-Agent, keeps guest visitor data separate from signed-in data, refreshes and retries once on HTTP 401/403, then falls back to the lightweight client if recovery still fails.
- **Trending Now:** Home shows a global top chart in ranked order with a fallback chart, and the Home Trending tile plus the see-all action open the dedicated ranked `TrendingScreen` (20 tracks, Play all / Shuffle) instead of jumping to Library.
- **Localized durations:** dotted durations (`3.33`, `3.55`) and localized type words (`Lagu`) parse correctly; unknown durations are hidden instead of showing `0:00`.
- Provider failures are classified into typed errors (timeout, HTTP 401/403/429/5xx, parse, network); HTTP 403 shows a provider-neutral message. Repository failure logs redact URLs, query parameters, tokens, and credentials.
- Sleep timer ownership moved to `YtPlaybackService` (`MediaSessionService`): deadline persisted in DataStore, restored on service start, pauses playback at expiry, and clears the deadline.

### New

- **App-update notifications:** high-importance `app_updates` notification channel, `POST_NOTIFICATIONS` prompt after onboarding on Android 13+, WorkManager periodic update check (15-minute minimum, network-connected) plus foreground checks, one notification per release tag via SharedPreferences dedupe, and notification tap opens the in-app update dialog. Delivery is near-real-time polling, not instant server push.
- **Updater hardening:** release builds accept only canonical `AerooMusic-<tag>.apk` assets, never `-debug.apk`. Downloads and cached APKs are verified for package name, expected version, no downgrade, and signer compatibility before install.
- **Update downloads in public Downloads:** completed update APKs are copied to the phone's public `Download/AerooMusic-<tag>.apk` folder (MediaStore on Android 10+, legacy public Downloads on Android 8-9) so they survive uninstall. Install continues from the re-verified app-private copy via FileProvider.
- **Now Playing upgrade:** ambient cover palette, swipe-down dismiss, lyric preview, next-track preview, poster entry.
- **Word-synced lyrics** with translation toggle, **9:16 Share Poster** editor, Home Quick Access tiles, and **Backup & restore** (versioned JSON for playlists, liked tracks, recent history, safe preferences; downloaded audio excluded) with Settings Backup data UI.

### Release preparation

- Production certificate pinned in `PINNED_PRODUCTION_SIGNER_SHA256`; fingerprint comparison normalizes case and separators, requires strict 64-hex validation, and fails closed.
- Fail-closed release signing: `-PaerooReleaseLine=beta9` builds `versionCode 9` and reads only local git-ignored `keystore.properties`. A missing or incomplete file yields an unsigned internal-only release. Signing files remain git-ignored.
- Added `PRIVACY_POLICY.md`, `docs/BETA_INSTALL_GUIDE.md`, `docs/KNOWN_ISSUES.md`, and `docs/RELEASE_VERIFICATION.md`; removed obsolete migration notes and the retired bridge release from the public repository and website.

### Verification

- Unit tests: 108 tests across 18 suites, 0 failures (90 tests / 16 suites via `testDebugUnitTest`, including `SearchFallbackPolicyTest` 3, `UpdateRepositoryParsingTest` 9, `UpdateSecurityTest` 17, `UpdateNotificationPolicyTest` 5, `SearchDurationParsingTest` 4, `AnonymousWebConfigTest` 3, `BackupCodecTest` 11; plus 18 tests / 2 suites via `:domain:queue:test`).
- Build: signed production beta.9 release (`-PaerooReleaseLine=beta9`, `versionCode 9`) builds cleanly; `apksigner verify --print-certs` reports v2 Verified and production signer SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`; APK is 24,075,498 bytes and non-debuggable. Public GitHub asset download and website APK download re-hashed and matched `a4473a9246f0aaafe8080d40b83e7eda0f19923f2cf668fc89ba00ef4f0d3195`.
- Emulator production beta.9 (Android 13 x86_64): Search query `sekian` returns results without timeout; Trending Now opens the dedicated ranked screen with global chart tracks; no app `FATAL EXCEPTION` in logcat.
- Public website page contains the new beta.9 hash and cache-busted links, with no references to the retired release or upstream data sources.

### Still unverified / known gaps in beta.9

- Live in-place update between two production-signed releases (requires a later published beta.9+ build); the signer-compatible path is unit-tested.
- Physical-device verification, cellular/mobile data, lock-screen/Bluetooth controls, and screen-off battery behavior.
- Successful lyrics translation path (translation failed on the test emulator), API 26-28 poster storage/share runtime, and download retry/cancel under failing networks.
- Update notifications are WorkManager polling (minimum 15 minutes) plus foreground checks, not FCM instant push.

## [0.1.0-beta.7] - 2026-12-29

Seventh public beta pre-release. App version `0.1.0` (`versionCode 7`); tag `v0.1.0-beta.7`; channel Beta (Pre-release).

### New Features

- **Startup update notification:** a global update dialog at launch with **Update sekarang** (downloads and opens the installer flow) and **Update nanti** (keeps the update in Settings -> General -> Updates).
- **Update now flow:** after download completes, the app proceeds to install and requests install-packages permission if needed.
- Update prompt renders globally above the main app; manual update checks continue to work.

### Changed

- Automatic startup check surfaces the update dialog instead of only marking a pending update in Settings.
- Manual **Update sekarang** starts download with auto-install.

### Verification

- `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:provider:ytmusic:testDebugUnitTest` pass; 19 unit tests green (`HomePersonalizerTest` 4, `PlaylistLinkTest` 4, `UpdateVersionTest` 5, `InnerTubeParsersTest` 6).
- Live Android 13 x86_64 emulator: startup dialog over Home, `Update nanti` dismisses, `Update sekarang` downloads and opens installer permission flow. No fatal exception.
- Website and GitHub pre-release serve `v0.1.0-beta.7`; APK 33,802,351 bytes, SHA-256 `275b3b13ea790422024782b34a500d282c28b0eaf9b6fbbebf83b5188ec9a5ec`.

## [0.1.0-beta.6] - 2026-12-29

Sixth public beta pre-release. App version `0.1.0` (`versionCode 6`); tag `v0.1.0-beta.6`; channel Beta (Pre-release).

### New Features

- **Trending Now update:** Home's Trending Now list shows the global top chart in ranked order, matched to the app catalog, with a 20-minute in-memory cache.
- If the primary chart cannot load, Trending Now falls back to a regional chart when available; otherwise the section is hidden.

### Fixed

- None beyond beta.5; personalization relevance fixes and chart/fallback behavior remain included.

### Verification

- `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:provider:ytmusic:testDebugUnitTest` pass (19 unit tests green).
- Live Android 13 x86_64 emulator: Home > Trending Now showed the global chart order matched to catalog tracks; no `FATAL EXCEPTION`.

## [0.1.0-beta.5] - 2026-12-29

Fifth public beta pre-release. App version `0.1.0` (`versionCode 5`); tag `v0.1.0-beta.5`; channel Beta (Pre-release).

### New Features

- **Trending Now from charts:** Home's Trending Now section is populated from a chart feed in ranked order instead of a slice of Home shelves.

### Fixed

- **Saran Untukmu no longer falls back to unrelated Trending tracks:** when taste enrichment returns nothing or times out, the section is hidden.
- Personalization runs favorite-artist searches (up to 3) and seed radios (up to 3) concurrently with per-query 18-second timeouts, keeping partial results.
- Home Trending ordering is no longer re-ranked by favorite artist; chart order is kept.

### Verification

- `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:provider:ytmusic:testDebugUnitTest` pass; 19 unit tests green.
- Live Android 13 x86_64 emulator: Home showed chart rows and matched Saran Untukmu cards; no `FATAL EXCEPTION`.

## [0.1.0-beta.4] - 2026-12-29

Fourth public beta pre-release. App version `0.1.0` (`versionCode 4`); tag `v0.1.0-beta.4`; channel Beta (Pre-release).

### New Features

- Personalized Home recommendations built from a local taste profile: Liked songs (weight 3), listening history (weight 2), and own playlists (weight 1); each source can be toggled.
- Generated **Made For You** mix and **Mix: <favorite artist>** playlist cards in the Home hero deck.
- **Saran Untukmu** section with taste summary line plus taste chip under the hero.
- Discovery modes: **Familiar**, **Seimbang**, and **Jelajah**.
- **Atur saran musikmu** modal with personalization toggle, source toggles, and mode selector; settings persisted in DataStore.
- Soft Home refresh on personalization changes, likes, playlist mutations, and import; safe fallback on network failure or timeout.

### Verification

- `:app:assembleDebug` and `:app:testDebugUnitTest` pass; 12 unit tests green (`HomePersonalizerTest` 3, `PlaylistLinkTest` 4, `UpdateVersionTest` 5).
- Live Android 13 x86_64 emulator: Home showed Made For You + Mix: Bernadya cards, taste chip, and Saran Untukmu row; tune modal rendered all toggles and modes; no `FATAL EXCEPTION`.

## [0.1.0-beta.3] - 2026-12-29

Third public beta pre-release. App version `0.1.0` (`versionCode 3`); tag `v0.1.0-beta.3`; channel Beta (Pre-release).

### New Features

- User playlists: create local playlists (title + optional description) from Library -> Playlists -> "Buat playlist", persisted on-device in DataStore (`user_playlists_json`).
- Add to playlist: overflow menu on song rows and PlaylistAdd button on Now Playing, with inline new-playlist creation.
- Playlist management: local playlist detail with play/shuffle, per-track remove, and delete playlist.
- **Impor link** modal supporting public playlist links; matched tracks are added to a local playlist with progress, status, and unmatched count.
- Import dialog shows progress, current status, and clear errors; successful import opens the new playlist.

### Verification

- `:app:assembleDebug` and `:app:testDebugUnitTest` pass; 9 unit tests green (`PlaylistLinkTest` 4, `UpdateVersionTest` 5).
- Android 13 x86_64 emulator: create playlist "Drive", add and remove a track, invalid-link error, live import of public playlists; no fatal exceptions.

## [0.1.0-beta.2] - 2026-12-29

Second public beta pre-release. App version `0.1.0` (`versionCode 2`); tag `v0.1.0-beta.2`; channel Beta (Pre-release).

### New Features

- In-app update: automatic check once after onboarding and manual check via Settings -> General -> Updates ("Cek"), showing installed vs latest GitHub release tag and release notes.
- Update download with progress bar into app-private `files/updates/`, APK header/size validation, and install handoff via FileProvider (`REQUEST_INSTALL_PACKAGES` + unknown-sources permission flow).
- GitHub Releases lookup uses the API first and falls back to the public `releases.atom` feed when rate-limited; semantic comparison handles `vX.Y.Z-beta.N` and stable tags.
- Settings Updates card states: idle, checking, up to date, available, downloading, ready to install, error.

### Verification

- `:app:assembleDebug` and `:app:testDebugUnitTest` pass; `UpdateVersionTest` 5/5 green.
- Live Android 13 x86_64 emulator: Settings -> Updates shows `v0.1.0-beta.2`, auto/manual checks report "Kamu sudah pakai versi terbaru" against GitHub release `v0.1.0-beta.2`.

## [0.1.0-beta.1] - 2026-12-29

First public beta pre-release. App version `0.1.0` (`versionCode 1`); tag `v0.1.0-beta.1`; channel Beta (Pre-release).

### New Features

- Music catalog and streaming integration: home feed, search with filters, artist/album/playlist detail pages, radio, and library views.
- Stream engine (multi-client resolver with fallback) inside one Media3 `MediaSessionService` for background playback.
- Auto queue with genre locking when a tag provider key is configured, and same-artist "Auto mix" fallback when tags/key are unavailable.
- Full queue controls: play all, play next, move up/down, remove, add, clear, shuffle, repeat (off/all/one), manual skip.
- Home hero playlist recommendations as a horizontal card-deck carousel (up to 8 playlists); single-track hero fallback.
- Home shelves: Continue Listening, Liked Songs, Recently Played, Trending Now, Refresh.
- Persistent liked and recently played tracks, with Liked tab in Library and Liked Songs shelf on Home.
- Search: debounce with 15-second timeout, genre chips/recents submission, query-change reset, stale-result guard, offline error with Retry.
- Offline downloads with quality ceiling applied to resolution; Downloads tab with storage used, progress %, failed state, Retry, Cancel, Remove; offline playback of saved files.
- Playback tweaks: skip silence, speed 0.5x–2.0x, equalizer presets, audio quality ceiling, sleep timer (15/30/45/60 min) with persisted end time and remaining-time display.
- Synced lyrics when timestamps are available, plus plain untimed lyrics.
- Editable profile name/photo and time-aware Home greeting.
- Runtime notification permission request on Android 13+ when playback starts.
- Settings tabs (General / Developer & Support) with saved tab state, choice dialogs, developer credit, support link, and attribution.
- Dark-first emerald/teal design system with mint/aqua accent (`#7DE8D2`), glass cards/dialogs, iOS-style navigation motion, persistent predictive-back disabled, and logo-based launcher icon.

### Fixed

- Liked tracks persisted in DataStore; survive force-stop/relaunch.
- Sleep timer persisted as absolute end timestamp, restores remaining minutes after restart.
- Queue play-all, move, remove, and play-next actions added with serialized queue operations and playback race guards.
- Search stale results cleared on query change; older responses ignored.
- Equalizer, playback speed, and skip-silence re-applied on audio-session change or player ready.
- Dead/no-op controls fixed or removed; Queue rows gained a working actions menu.
- Plain untimed lyrics no longer attempt fake syncing/auto-scroll.
- Downloads UI exposes real progress, failure, retry, cancel, and remove.
- Settings tab selection saved across recomposition; small touch targets fixed to 48 dp with content descriptions.
- Moved the web client API key out of tracked source into build-time `BuildConfig.BITCHORD_GOOGLE_API_KEY`, loaded from ignored `local.properties`, so no key literal is committed.

### UI/UX Changes

- Redesigned Now Playing: rounded-square cover, title/artist with Like, seek bar, transport controls, Up next pill, and header actions for Download, Lyrics, Sleep timer, Queue.
- Home hero changed to a centered card-deck pager with peeking neighbours, page dots, tap neighbour to snap, tap active card to open detail.
- Search results include Top result card and tabbed filters; Library uses Playlists / Liked / Artists / Albums / Downloads tabs.
- Dark glass cards, dialogs, bottom chrome scrim, animated bottom navigation; skeletons and fades respect system animation settings.
- Mini-player shows buffering/playing state with 48 dp play/pause and Next.
- Profile photo/name card in Settings and time-aware Home greeting.

### Known Issues

- Beta software: incomplete features, bugs, crashes, and local data resets are possible.
- Third-party catalog changes can break playback, metadata, lyrics, or artwork.
- Debug APK only; no production signing or store release.
- Real-device lock-screen, screen-off playback, and physical headset/Bluetooth controls: not yet fully tested.
- Genre-locked auto queue with a real API key: not yet fully tested.
- Download retry/cancel under failing networks and search timeout under slow networks: not yet fully tested.
- Primary verification is on an Android 13 x86_64 emulator.
- Home hero carousel is swipe/tap only; falls back to a single-track card when no playlist recommendations are returned.
- Some engine features are not wired into the UI: crossfade/Automix, Hi-Res module sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, backup/sync, listen together.
