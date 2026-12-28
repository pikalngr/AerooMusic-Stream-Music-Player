# AerooMusic — Beta

AerooMusic is an Android music streaming application currently in beta development.

This repository hosts the **v0.1.0-beta.1** beta release of AerooMusic, an early build intended for testing and feedback. The release is a pre-release and is not intended for production use.

## Beta Disclaimer

- AerooMusic is under active development. Features, behavior, and compatibility may change between builds.
- Some features are incomplete, experimental, or unreliable.
- Bugs and crashes may occur.
- Music availability, playback, metadata, lyrics, and artwork depend on third-party providers and network conditions, and may change or become unavailable at any time.
- Back up your data before installing or updating. Beta builds may reset or lose locally stored data such as liked songs, downloads, playlists, history, profile settings, or preferences.
- Report bugs and issues via GitHub Issues (see [Bug Reports](#bug-reports)).

## Development Status

| Field | Value |
| --- | --- |
| Version | `0.1.0-beta.1` |
| App version (`versionName` / `versionCode`) | `0.1.0` / `1` |
| Release label / tag | `v0.1.0-beta.1` |
| Release channel | Beta (Pre-release) |
| Status | Beta — Under Active Development |
| Stability | Not guaranteed for production |

This beta is built from the real project configuration in `app/build.gradle.kts` (`versionName = "0.1.0"`, `versionCode = 1`). The release asset is a **debug** APK and is not a production-signed build.

## Features

Only YouTube Music is integrated as a real metadata and audio streaming source. No Spotify, Apple Music, or other streaming provider is included. Last.fm is optional and used only for genre tags/similarity data.

- **YouTube Music catalog**: home feed, search with filters (All/Songs/Artists/Albums/Playlists), artist/album/playlist detail pages, radio, and library views.
- **Stream engine (BitChord)**: InnerTubeX resolver with multi-client format selection and NewPipe fallback; requests carry the headers of the minting client.
- **Playback**: Media3 `MediaSessionService` background playback with play/pause, previous/next, seek, shuffle, repeat (off/all/one), queue, and media-session controls.
- **Auto queue**: genre-locked queue using Last.fm tags/similarity when an API key is configured, with a YouTube Music radio + same-artist fallback ("Auto mix") when Last.fm tags/key are unavailable.
- **Queue controls**: play all from playlist/album/artist detail, play next, move up/down, remove from queue, add to queue, clear queue, and manual skip.
- **Home hero card deck**: swipeable playlist recommendations from YouTube Music home shelves (up to 8 cards, with `FEmusic_explore` / `FEmusic_new_releases` supplements when fewer than 8 are found). Centered active card, peeking neighbours, page dots, tap neighbour to snap, tap active card to open playlist detail. Falls back to the single-track hero card only when no playlist recommendations are returned.
- **Home shelves**: Continue Listening (recent tracks), Liked Songs, Recently Played, Trending Now, and a working Refresh action.
- **Now Playing**: rounded-square cover, title/artist, persisted Like toggle, seek bar with times, transport controls, and header actions for Download, Lyrics, Sleep timer, and Queue.
- **Lyrics**: synced line view with active-line highlight and auto-scroll when the provider supplies timestamps; plain untimed lyrics are rendered as a readable list. Providers include LrcLib, BetterLyrics, BiniLyrics, KuGou, Megalobiz, SimpMusic, Unison, LyricsPlus, LrcRed, Genius, and YouTubeLyrics.
- **Offline downloads**: download from Now Playing or track rows in Detail using the selected quality ceiling; saved under app storage with a metadata index. Library **Downloads** shows total size, progress %, failed state, Retry, Cancel while active, Remove, and offline playback of saved files.
- **Library**: Playlists / Liked / Artists / Albums / Downloads tabs. Liked tracks, recently played tracks, playlists, history, and settings persist locally.
- **Search**: immediate reset on query change, stale-response guard, debounce with 15-second timeout, genre chips/recents submit, and offline error state with Retry.
- **Playback tweaks** (Settings): skip silence, playback speed 0.5x–2.0x, equalizer presets, audio quality ceiling (Low 64 / Normal 128 / High 256 kbps / Best available; applies to streams and downloads), and sleep timer (15/30/45/60 min) with persisted remaining time across restarts.
- **Appearance & motion**: dark-first emerald/teal palette with mint/aqua accent (`#7DE8D2`), dynamic cover colors, animations toggle, iOS-style horizontal navigation transitions, frosted dark glass cards/dialogs, and system predictive-back preview disabled. Animations respect the system animation scale.
- **Profile**: editable display name and profile photo stored locally; Home greeting is time-aware.
- **Settings tabs**: General and Developer & Support, including developer credit (KanaeL Dev), Saweria support link, and attribution.
- **Logo**: user-provided AerooMusic artwork used for the launcher icon and in-app logo.
- **Accessibility**: 48 dp touch targets for interactive icon buttons, content descriptions, visible loading/disabled/error feedback, and ellipsizing tab labels.

### Not wired into the UI

Some BitChord engine capabilities are not exposed in AerooMusic yet: crossfade/Automix, Hi-Res module sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, backup/sync, and listen together.

## Installation

Beta builds are distributed as **debug APKs** attached to GitHub Releases (the APK is not committed to this repository):

- Go to the repository's **Releases** page and download the latest pre-release asset for `v0.1.0-beta.1` (`AerooMusic-v0.1.0-beta.1-debug.apk`).
- On a device, allow installation from the source used to download the file, then install the APK.
- Or install over ADB:

```bash
adb install -r AerooMusic-v0.1.0-beta.1-debug.apk
```

- This is a debug build: it uses the Android debug signing key, is not production-signed, and is intended for testing only.
- Back up important data before installing or replacing an existing build. Beta builds may reset local data.

## Requirements

### Running the app

- Android 8.0 (API 26) or newer (minSdk 26; targetSdk 37).
- Internet connection for YouTube Music catalog/search/streaming. Downloaded tracks can play offline.
- Free storage for downloaded tracks.
- Optional: a Last.fm API key baked in at build time for genre-tagged auto queue. Without it, the app uses the "Auto mix" fallback.
- The app requests notification permission on Android 13+ when it starts playback (foreground playback notification). It does not request sensitive permissions beyond network/storage/notification needs declared in the manifest.

### Building from source

- JDK 17 (`JAVA_HOME`).
- Android SDK with platform/build-tools matching the project configuration.
- `local.properties` in the project root (UTF-8 **without BOM**):

```properties
sdk.dir=D:/path/to/android-sdk
LASTFM_API_KEY=
YTM_API_KEY=
YTM_CLIENT_VERSION=1.20261213.16.00
YTM_VISITOR_DATA=
BITCHORD_GOOGLE_API_KEY=
```

- `LASTFM_API_KEY` is optional. `YTM_*` values are optional overrides for the lightweight fallback InnerTube parser; the primary metadata path uses the BitChord engine.
- `BITCHORD_GOOGLE_API_KEY` is the public YouTube web InnerTube key used by the PoToken WebView (`x-goog-api-key`). It is injected into `bitchord` as `BuildConfig.BITCHORD_GOOGLE_API_KEY` at build time so the key stays out of the repository. Fill it in before building; streaming/playback resolution needs it.
- `local.properties` is ignored by git. Do not commit API keys, tokens, signing keys, or other local secrets.

### Build and test commands

```powershell
$env:JAVA_HOME='D:\path\to\jdk17'
.\gradlew.bat :app:assembleDebug :core:designsystem:test :domain:queue:test :provider:ytmusic:test --console=plain
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Unit tests (28 total):

- `:core:designsystem` ColorContrastTest — 4
- `:domain:queue` AutoQueueEngineTest — 11 (genre locks, variation rules, Last.fm fallback, radio "Auto mix" fallback)
- `:domain:queue` CoreLogicTest — 7
- `:provider:ytmusic` InnerTubeParsersTest — 6

Static analysis: `.\gradlew.bat :app:lintDebug` (0 errors, 7 warnings at last run).

## Project layout

```
app/                     Application, navigation, AeroAppViewModel, Hilt DI
bitchord/                BitChord shared engine (InnerTube/InnertubeX, StreamResolver, models, lyrics/proxy utilities)
core/model/              Track, Artist, Album, Playlist, PlayerState, ProviderError, HomeFeed
core/designsystem/       Theme, components, palette
core/ui/                 Chrome, top bar, state views
core/datastore/          DataStore settings (provider fixed to YouTube Music, tweaks, recent/liked tracks, sleep timer)
domain/provider/         MusicProvider interface
domain/queue/            AutoQueueEngine, GenreTaxonomy, PlaybackQueueController, TitleNormalizer
data/lastfm/             Last.fm tag/similarity client with Room cache
provider/ytmusic/        YtMusicProvider, BitChordCatalog, InnerTube fallback parser, playback controller/service, DownloadStore
feature/*                onboarding, home, search, library, detail, nowplaying, queue, settings
```

## Verification Status

Verified on Android 13 x86_64 emulator (`farm01`, AVD, 1080x2340) with debug builds from 2026-12-29:

- Home loads live YouTube Music data; hero card deck swipes left/right between playlist recommendations (e.g. Mellow Pop Classics, Indo Indie On Repeat, Lagu Untuk Bersantai), peeking neighbours scale/dim, tapping a neighbour snaps, tapping the active card opens playlist Detail (`Indo Indie On Repeat`, 95 songs), Play all starts playback (`media_session state=3 PLAYING`, metadata `Menari-nari, Raim laode`).
- Search idle/results/offline states, artist detail, queue reorder/play-next/remove menu, plain lyrics, Library Playlists/Liked/Downloads, Settings sleep timer persistence (`14 min left` after force-stop), offline downloaded track playback, notification permission prompt, and background playback refresh verified in the prior upgrade run.
- Persistence: liked track and sleep timer survive force-stop/relaunch.
- No `FATAL EXCEPTION` entries observed during tested flows.
- Unit tests 28/28 green; `:app:lintDebug` succeeded with 0 errors and 7 warnings.

Not yet verified live / known test gaps:

- Real physical phone, lock-screen controls on a physical device, screen-off playback, and physical headset/Bluetooth controls.
- Last.fm-tagged genre-locked queue with a real `LASTFM_API_KEY` (logic covered by fixtures/tests; key blank in builds).
- Download retry/cancel under slow or failing networks.
- Search 15-second timeout under an artificially slow network (offline error state was verified).
- Devices other than the Android 13 x86_64 emulator, and Android versions below/above 13.

## Known Issues

- Beta software: crashes, incomplete flows, and data resets are possible.
- Only YouTube Music is supported. Music availability, playback URLs, metadata, lyrics, and artwork can break or change when the upstream provider changes.
- `v0.1.0-beta.1` ships as a debug APK only; there is no production-signed release.
- Real-device lock-screen/screen-off/headset behavior is **Not yet fully tested**.
- Last.fm genre-locked queue with a real API key is **Not yet fully tested**.
- Download retry/cancel under failing networks and the 15-second search timeout under slow networks are **Not yet fully tested**.
- Playlist recommendations on Home come from YouTube Music shelves; if none are returned, the hero falls back to the single-track card.
- The Home hero carousel does not auto-advance; it is swipe/tap only.
- The app contains some lint warnings (7, mostly Gradle version-catalog suggestions); none are build errors.
- Real physical-device testing is limited; the primary test target is an Android 13 x86_64 emulator.
- Some BitChord features listed above are not wired into the app UI.

## Bug Reports

Report bugs and feedback via GitHub Issues on this repository. Please include:

- Device model and Android version.
- AerooMusic version/tag (`v0.1.0-beta.1`) and build type (debug).
- Clear reproduction steps and what you expected vs. what happened.
- Relevant logcat lines or screenshots if available.
- Do **not** include API keys, tokens, passwords, or personal data.

This is a beta project; reports help prioritise fixes.

## License

No open-source license has been chosen for this repository yet. No `LICENSE` file is included at this time, and the absence of a license file means the source is not automatically licensed for redistribution or reuse. A license will be chosen explicitly before any public license terms are declared.

Third-party components and data sources retain their own licenses, terms, and attribution requirements, including (without limitation) YouTube Music (unofficial access for personal use; AerooMusic is not affiliated with YouTube or Google), Last.fm API data, and the BitChord engine components (InnerTubeX, NewPipe fallback). See the in-app **Settings → Developer & Support** attribution section and dependency licenses for details. No third-party attribution, copyright notice, or license requirement is removed or replaced by this repository.

## Attribution

- Developer credit: KanaeL Dev.
- Support link shown in-app: `https://saweria.co/pikalngr`.
- AerooMusic logo: user-provided artwork.
- YouTube Music and Last.fm names are trademarks of their respective owners; AerooMusic is unofficial and not affiliated with YouTube, Google, or Last.fm.

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for the real changes in `v0.1.0-beta.1`.
