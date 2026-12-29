# AerooMusic — Beta

AerooMusic is an Android music streaming application currently in beta development.

<p align="center">
  <a href="https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.7/AerooMusic-v0.1.0-beta.7-debug.apk">
    <img src="https://img.shields.io/badge/%E2%AC%87%20Download%20APK-v0.1.0--beta.7-7DE8D2?style=for-the-badge&labelColor=0B1F1B&logo=android&logoColor=7DE8D2" alt="Download AerooMusic v0.1.0-beta.7 APK" height="44">
  </a>
  <a href="https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/tag/v0.1.0-beta.7">
    <img src="https://img.shields.io/badge/Release%20Notes-v0.1.0--beta.7-111827?style=for-the-badge&labelColor=0B1F1B&logo=github&logoColor=white" alt="AerooMusic v0.1.0-beta.7 release notes" height="44">
  </a>
  <a href="https://saweria.co/pikalngr">
    <img src="https://img.shields.io/badge/%E2%9D%A4%20Support%20Saweria-Donasi%20Sukarela-FF7A6B?style=for-the-badge&labelColor=0B1F1B" alt="Support AerooMusic via Saweria" height="44">
  </a>
  <a href="https://aeroomusic.kanaeldev.dpdns.org/">
    <img src="https://img.shields.io/badge/Website-aeroomusic.kanaeldev.dpdns.org-7DE8D2?style=for-the-badge&labelColor=0B1F1B&logo=googlechrome&logoColor=7DE8D2" alt="AerooMusic website" height="44">
  </a>
</p>

**Website:** [https://aeroomusic.kanaeldev.dpdns.org/](https://aeroomusic.kanaeldev.dpdns.org/)

**Direct APK shortcut:** [Download AerooMusic-v0.1.0-beta.7-debug.apk (33.8 MB)](https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.7/AerooMusic-v0.1.0-beta.7-debug.apk)

**Support the developer:** [Donate via Saweria](https://saweria.co/pikalngr)

This repository is the public showcase and release page for the **v0.1.0-beta.7** beta build of AerooMusic, an early build intended for testing and feedback. It contains release notes, screenshots, and the downloadable APK release asset. **Application source code is not published in this repository.** The release is a pre-release and is not intended for production use.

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
| Version | `0.1.0-beta.7` |
| App version (`versionName` / `versionCode`) | `0.1.0` / `7` |
| Release label / tag | `v0.1.0-beta.7` |
| Release channel | Beta (Pre-release) |
| Status | Beta — Under Active Development |
| Stability | Not guaranteed for production |

The beta build uses project version `0.1.0` (`versionCode = 7`). The release asset is a **debug** APK and is not a production-signed build.

## Screenshots

Captured on an Android 13 x86_64 emulator (`1080 × 2340`) from the `v0.1.0-beta.7` debug build.

| Home — hero playlist card deck | Now Playing |
| --- | --- |
| <img src="docs/screenshots/home-card-deck.jpg" width="340" alt="Home screen with swipeable playlist card deck"> | <img src="docs/screenshots/now-playing.jpg" width="340" alt="Now Playing screen"> |

| Playlist Detail | Search Results |
| --- | --- |
| <img src="docs/screenshots/playlist-detail.jpg" width="340" alt="Playlist detail with play and shuffle actions"> | <img src="docs/screenshots/search-results.jpg" width="340" alt="Search results for Tulus"> |

| Library — Downloads | Queue |
| --- | --- |
| <img src="docs/screenshots/library-downloads.jpg" width="340" alt="Library downloads tab with storage usage"> | <img src="docs/screenshots/queue.jpg" width="340" alt="Queue screen with coming up list"> |

| Lyrics | Settings — Playback |
| --- | --- |
| <img src="docs/screenshots/lyrics.jpg" width="340" alt="Lyrics screen"> | <img src="docs/screenshots/settings-playback.jpg" width="340" alt="Playback settings including equalizer, audio quality, and sleep timer"> |

## Features

Only YouTube Music is integrated as a real metadata and audio streaming source. No Spotify, Apple Music, or other streaming provider is included. Last.fm is optional and used only for genre tags/similarity data.

- **YouTube Music catalog**: home feed, search with filters (All/Songs/Artists/Albums/Playlists), artist/album/playlist detail pages, radio, and library views.
- **Stream engine (BitChord)**: InnerTubeX resolver with multi-client format selection and NewPipe fallback; requests carry the headers of the minting client.
- **Playback**: Media3 `MediaSessionService` background playback with play/pause, previous/next, seek, shuffle, repeat (off/all/one), queue, and media-session controls.
- **Auto queue**: genre-locked queue using Last.fm tags/similarity when an API key is configured, with a YouTube Music radio + same-artist fallback ("Auto mix") when Last.fm tags/key are unavailable.
- **Queue controls**: play all from playlist/album/artist detail, play next, move up/down, remove from queue, add to queue, clear queue, and manual skip.
- **Home hero card deck**: swipeable playlist recommendations from YouTube Music home shelves (up to 8 cards, with additional home shelves when fewer than 8 are found). Centered active card, peeking neighbours, page dots, tap neighbour to snap, tap active card to open playlist detail. Falls back to the single-track hero card only when no playlist recommendations are returned.
- **Home shelves**: Continue Listening (recent tracks), Liked Songs, Recently Played, **Trending Now** from **Spotify Top 50 - Indonesia** (public playlist `37i9dQZEVXbObFQZ3JLcXt`, resolved to YouTube Music tracks in Spotify chart order, with YouTube Music charts as fallback), and a working Refresh action.
- **Now Playing**: rounded-square cover, title/artist, persisted Like toggle, seek bar with times, transport controls, and header actions for Download, Lyrics, Sleep timer, and Queue.
- **Lyrics**: synced line view with active-line highlight and auto-scroll when the provider supplies timestamps; plain untimed lyrics are rendered as a readable list.
- **Offline downloads**: download from Now Playing or track rows in Detail using the selected quality ceiling; saved under app storage with a metadata index. Library **Downloads** shows total size, progress %, failed state, Retry, Cancel while active, Remove, and offline playback of saved files.
- **Library**: Playlists / Liked / Artists / Albums / Downloads tabs. Liked tracks, recently played tracks, playlists, history, and settings persist locally.
- **Search**: immediate reset on query change, stale-response guard, debounce with 15-second timeout, genre chips/recents submit, and offline error state with Retry.
- **Playback tweaks** (Settings): skip silence, playback speed 0.5x–2.0x, equalizer presets, audio quality ceiling (Low 64 / Normal 128 / High 256 kbps / Best available; applies to streams and downloads), and sleep timer (15/30/45/60 min) with persisted remaining time across restarts.
- **Appearance & motion**: dark-first emerald/teal palette with mint/aqua accent (`#7DE8D2`), dynamic cover colors, animations toggle, iOS-style horizontal navigation transitions, frosted dark glass cards/dialogs, and system predictive-back preview disabled. Animations respect the system animation scale.
- **Profile**: editable display name and profile photo stored locally; Home greeting is time-aware.
- **User playlists**: create your own playlists from Library -> Playlists (name + optional description), add songs from the overflow menu on any detail track row or the PlaylistAdd button on Now Playing (or create a new playlist on the spot), remove songs, and delete playlists. Stored on-device and persisted across restarts.
- **Spotify/YouTube Music playlist import**: paste a public Spotify playlist URL (`open.spotify.com/playlist/...`, `spotify:playlist:...`) or YouTube Music playlist URL/ID into the **Impor link** dialog; Spotify tracks are matched against YouTube Music search in parallel (up to 300 tracks, unmatched count reported), YouTube Music playlists import directly; progress, status, and errors shown in the modal.
- **Personalized Home**: builds a taste profile from Liked songs, listening history, and your playlists (each source can be toggled) and ranks Home recommendations accordingly. Home shows generated **Made For You** / **Mix: <artist>** hero cards, a **Saran Untukmu** row (only artist-matched or seed-radio tracks; hidden when no relevant candidates are available ? never generic Trending fallback), and a taste summary chip; a tune modal in the Home header switches personalization on/off, selects sources, and picks **Familiar / Seimbang / Jelajah** discovery mode. Preferences persist on-device and Home refreshes softly on changes.
- **In-app update**: checks GitHub Releases automatically when the app opens (once per process) and manually from Settings -> General -> Updates. When a newer beta is available at launch, a global dialog appears with **Update sekarang** (downloads the APK with progress and opens the system installer via FileProvider) and **Update nanti** (dismisses the prompt while keeping the update available in Settings). Shows installed vs latest version and release notes, and falls back to the public `releases.atom` feed when the GitHub API is rate-limited.
- **Settings tabs**: General and Developer & Support, including developer credit (KanaeL Dev), Saweria support link, and attribution.
- **Logo**: user-provided AerooMusic artwork used for the launcher icon and in-app logo.
- **Accessibility**: 48 dp touch targets for interactive icon buttons, content descriptions, visible loading/disabled/error feedback, and ellipsizing tab labels.

### Not wired into the UI

Some engine capabilities are not exposed in AerooMusic yet: crossfade/Automix, Hi-Res module sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, backup/sync, and listen together.

## Installation

Beta builds are distributed as **debug APKs** attached to GitHub Releases (the APK is not committed to this repository):

- **Direct download:** [AerooMusic-v0.1.0-beta.7-debug.apk](https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.7/AerooMusic-v0.1.0-beta.7-debug.apk) (debug build, 33.8 MB).
- Go to the repository's **Releases** page and download the latest pre-release asset for `v0.1.0-beta.7` (`AerooMusic-v0.1.0-beta.7-debug.apk`).
- On a device, allow installation from the source used to download the file, then install the APK.
- Or install over ADB:

```bash
adb install -r AerooMusic-v0.1.0-beta.7-debug.apk
```

- This is a debug build: it uses the Android debug signing key, is not production-signed, and is intended for testing only.
- Back up important data before installing or replacing an existing build. Beta builds may reset local data.

## Requirements

### Running the app

- Android 8.0 (API 26) or newer (minSdk 26; targetSdk 37).
- Internet connection for YouTube Music catalog/search/streaming. Downloaded tracks can play offline.
- Free storage for downloaded tracks.
- Optional: a Last.fm API key configured in the build for genre-tagged auto queue. Without it, the app uses the "Auto mix" fallback.
- The app requests notification permission on Android 13+ when it starts playback (foreground playback notification). It does not request sensitive permissions beyond network/storage/notification needs declared in the manifest.

## Verification Status

Verified on Android 13 x86_64 emulator (`farm01`, AVD, 1080x2340) with debug builds from 2026-12-29:

- Home loads live YouTube Music data; hero card deck swipes left/right between playlist recommendations (e.g. Mellow Pop Classics, Indo Indie On Repeat, Lagu Untuk Bersantai), peeking neighbours scale/dim, tapping a neighbour snaps, tapping the active card opens playlist Detail (`Indo Indie On Repeat`, 95 songs), Play all starts playback (`media_session state=3 PLAYING`, metadata `Menari-nari, Raim laode`).
- Search idle/results/offline states, artist detail, queue reorder/play-next/remove menu, plain lyrics, Library Playlists/Liked/Downloads, Settings sleep timer persistence (`14 min left` after force-stop), offline downloaded track playback, notification permission prompt, and background playback refresh verified in the prior upgrade run.
- Persistence: liked track and sleep timer survive force-stop/relaunch.
- No `FATAL EXCEPTION` entries observed during tested flows.
- Unit tests 28/28 green at build time; static analysis at build time reported 0 errors and 7 warnings.

Not yet verified live / known test gaps:

- Real physical phone, lock-screen controls on a physical device, screen-off playback, and physical headset/Bluetooth controls.
- Last.fm-tagged genre-locked queue with a real API key (logic covered by tests only).
- Download retry/cancel under slow or failing networks.
- Search 15-second timeout under an artificially slow network (offline error state was verified).
- Devices other than the Android 13 x86_64 emulator, and Android versions below/above 13.

## Known Issues

- Beta software: crashes, incomplete flows, and data resets are possible.
- Only YouTube Music is supported. Music availability, playback URLs, metadata, lyrics, and artwork can break or change when the upstream provider changes.
- `v0.1.0-beta.7` ships as a debug APK only; there is no production-signed release.
- Real-device lock-screen/screen-off/headset behavior is **Not yet fully tested**.
- Last.fm genre-locked queue with a real API key is **Not yet fully tested**.
- Download retry/cancel under failing networks and the 15-second search timeout under slow networks are **Not yet fully tested**.
- Playlist recommendations on Home come from YouTube Music shelves; if none are returned, the hero falls back to the single-track card.
- Startup update prompt depends on GitHub Releases / Atom feed availability; when unavailable, the prompt is skipped silently and manual checks show the error.
- Personalized Home suggestions rely on YouTube Music search/radio results for your taste profile; if enrichment fails or times out, Saran Untukmu is hidden and Home keeps the standard feed. Trending Now depends on Spotify's public Top 50 Indonesia chart and track matching to YouTube Music; if that fails it falls back to the YouTube Music charts, and if neither loads the section is omitted.
- The Home hero carousel does not auto-advance; it is swipe/tap only.
- The build contains some lint warnings (7, mostly Gradle version-catalog suggestions); none are build errors.
- Real physical-device testing is limited; the primary test target is an Android 13 x86_64 emulator.
- Some engine features listed above are not wired into the app UI.

## Bug Reports

Report bugs and feedback via GitHub Issues on this repository. Please include:

- Device model and Android version.
- AerooMusic version/tag (`v0.1.0-beta.7`) and build type (debug).
- Clear reproduction steps and what you expected vs. what happened.
- Relevant logcat lines or screenshots if available.
- Do **not** include API keys, tokens, passwords, or personal data.

This is a beta project; reports help prioritise fixes.

## Support & Donation

AerooMusic is free to download and use. If you find it useful, you can support the developer (KanaeL Dev) with an optional donation via **Saweria**:

- **Saweria:** [https://saweria.co/pikalngr](https://saweria.co/pikalngr)
- **In-app:** Settings → Developer & Support → Saweria
- **Website:** [aeroomusic.kanaeldev.dpdns.org](https://aeroomusic.kanaeldev.dpdns.org/#dukung)

Donations are voluntary and do not unlock extra features or change the beta build.

## License

No open-source license has been chosen for this repository yet. No `LICENSE` file is included at this time, and no source code is published in this repository. The absence of a license file means no license is granted for redistribution or reuse of the published materials.

Third-party components and data sources retain their own licenses, terms, and attribution requirements, including (without limitation) YouTube Music (unofficial access for personal use; AerooMusic is not affiliated with YouTube or Google), Last.fm API data, and the engine components used by the app. See the in-app **Settings → Developer & Support** attribution section for details. No third-party attribution, copyright notice, or license requirement is removed or replaced by this repository.

## Attribution

- Developer credit: KanaeL Dev.
- Support link shown in-app: `https://saweria.co/pikalngr`.
- AerooMusic logo: user-provided artwork.
- YouTube Music and Last.fm names are trademarks of their respective owners; AerooMusic is unofficial and not affiliated with YouTube, Google, or Last.fm.

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for the real changes in `v0.1.0-beta.7`.
