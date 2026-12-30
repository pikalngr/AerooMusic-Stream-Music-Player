# AerooMusic — Beta

AerooMusic is an Android music streaming application currently in beta development.

<p align="center">
  <a href="https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.9/AerooMusic-v0.1.0-beta.9.apk">
    <img src="https://img.shields.io/badge/%E2%AC%87%20Download%20APK-v0.1.0--beta.9-7DE8D2?style=for-the-badge&labelColor=0B1F1B&logo=android&logoColor=7DE8D2" alt="Download AerooMusic v0.1.0-beta.9 APK" height="44">
  </a>
  <a href="https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/tag/v0.1.0-beta.9">
    <img src="https://img.shields.io/badge/Release%20Notes-v0.1.0--beta.9-111827?style=for-the-badge&labelColor=0B1F1B&logo=github&logoColor=white" alt="AerooMusic v0.1.0-beta.9 release notes" height="44">
  </a>
  <a href="https://saweria.co/pikalngr">
    <img src="https://img.shields.io/badge/%E2%9D%A4%20Support%20Saweria-Donasi%20Sukarela-FF7A6B?style=for-the-badge&labelColor=0B1F1B" alt="Support AerooMusic via Saweria" height="44">
  </a>
  <a href="https://aeroomusic.kanaeldev.dpdns.org/">
    <img src="https://img.shields.io/badge/Website-aeroomusic.kanaeldev.dpdns.org-7DE8D2?style=for-the-badge&labelColor=0B1F1B&logo=googlechrome&logoColor=7DE8D2" alt="AerooMusic website" height="44">
  </a>
</p>

**Website:** [https://aeroomusic.kanaeldev.dpdns.org/](https://aeroomusic.kanaeldev.dpdns.org/)

**Direct APK shortcut:** [Download AerooMusic-v0.1.0-beta.9.apk (24.1 MB, production-signed)](https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.9/AerooMusic-v0.1.0-beta.9.apk)

**Migration bridge (legacy-signed, for beta.1–beta.7 users):** [Download AerooMusic-v0.1.0-beta.8.apk (23.9 MB)](https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.8/AerooMusic-v0.1.0-beta.8.apk)

**Support the developer:** [Donate via Saweria](https://saweria.co/pikalngr)

This repository is the public showcase and release page for the **v0.1.0-beta.9** beta build of AerooMusic, an early build intended for testing and feedback. It contains release notes, screenshots, and the downloadable APK release assets. **Application source code is not published in this repository.** The release is a pre-release and is not intended for production use.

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
| Version | `0.1.0-beta.9` (published pre-release) |
| App version (`versionName` / `versionCode`) | `0.1.0` / `9` |
| Release tag | `v0.1.0-beta.9` |
| Release channel | Beta (Pre-release) |
| Status | Published on GitHub Releases and the website |
| Stability | Not guaranteed for production |

The current release uses project version `0.1.0` (`versionCode = 9`), is non-debuggable, and is signed with the production key (certificate SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173` pinned in the app). `v0.1.0-beta.8` is the legacy-signed migration bridge (`versionCode 8`) that lets beta.1–beta.7 update in place with data intact. Moving from beta.8 to production beta.9 requires backup export in beta.8, uninstall, clean install, and backup import. Gradle isolates the identities: default `-PaerooReleaseLine=beta8` (versionCode 8) reads local git-ignored `legacy-keystore.properties`; `-PaerooReleaseLine=beta9` (versionCode 9) reads local git-ignored `keystore.properties`. Without the selected signing properties Gradle emits an unsigned internal-only `app-release-unsigned.apk`, which is not a public artifact. Debug-signed APKs are internal test builds only.

## Screenshots

Captured on an Android 13 x86_64 emulator (`1080 × 2340`) from the older `v0.1.0-beta.7` debug build; layout and visual style remain representative of the beta.9 UI.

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
- **Home shelves**: Continue Listening (recent tracks), Liked Songs, Recently Played, and **Trending Now** from **Spotify Top 50 - Indonesia** (public playlist `37i9dQZEVXbObFQZ3JLcXt`, resolved to YouTube Music tracks in Spotify chart order, with YouTube Music charts as fallback). Tapping the Home Trending tile or the Trending Now section header opens a dedicated ranked **Trending Now** screen with all 20 tracks, Play all / Shuffle, and loading/empty/error/offline states. A working Refresh action reloads the feed.
- **Word-synced lyrics & translation**: karaoke sweep on word-timed lyrics, active-line highlight and auto-scroll, tap-to-seek, source/sync attribution, and an Indonesian/English translation toggle.
- **Share Poster editor**: 9:16 1080x1920 PNG export with Focus/Card/Minimal layouts and Gradient/Cover/Solid backdrops, saved to `Pictures/AerooMusic` on Android 10+ and offered to the Android share sheet.
- **Home Quick Access**: tiles for Liked, Recent, Trending (opens the ranked Trending screen), and For You personalization alongside the hero deck and existing rows.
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
- **Personalized Home**: builds a taste profile from Liked songs, listening history, and your playlists (each source can be toggled) and ranks Home recommendations accordingly. Home shows generated **Made For You** / **Mix: <artist>** hero cards, a **Saran Untukmu** row (only artist-matched or seed-radio tracks; hidden when no relevant candidates are available — never generic Trending fallback), and a taste summary chip; a tune modal in the Home header switches personalization on/off, selects sources, and picks **Familiar / Seimbang / Jelajah** discovery mode. Preferences persist on-device and Home refreshes softly on changes.
- **In-app update**: checks GitHub Releases automatically when the app opens (once per process) and manually from Settings -> General -> Updates. When a newer beta is available at launch, a global dialog appears with **Update sekarang** (downloads the APK with progress and opens the system installer via FileProvider) and **Update nanti** (dismisses the prompt while keeping the update available in Settings). Shows installed vs latest version and release notes, and falls back to the public `releases.atom` feed when the GitHub API is rate-limited. Release builds accept only canonical `AerooMusic-<tag>.apk` assets (never `-debug.apk`) and verify package, version, non-downgrade, and signing certificate before install. Downloaded update APKs are also saved to the phone's public `Download/AerooMusic-<tag>.apk` folder before verification (MediaStore on Android 10+, legacy public Downloads on Android 8-9), so the file survives an uninstall for manual installation or migration.
- **Update notifications**: a high-importance `app_updates` notification channel, Android 13+ notification permission prompt after onboarding, WorkManager periodic background update check (15-minute minimum, network-connected) plus foreground checks, one notification per release tag via SharedPreferences dedupe, and notification tap that opens the in-app update dialog. Notifications are near-real-time polling, not instant server push; true push would require FCM/backend infrastructure.
- **Search fixes**: signed-out Search bootstraps a live guest identity from the music.youtube.com shell, sends a browser User-Agent, keeps the guest visitor separate from the signed-in visitor, refreshes/retries once on HTTP 401/403, and falls back to the lightweight InnerTube client only if recovery fails. Localized dotted durations (`3.33`) and `Lagu` rows are parsed correctly; unknown durations are hidden instead of showing `0:00`.
- **Backup & restore (Settings -> General)**: versioned JSON export/import for playlists, liked tracks, recent-play history, and safe preferences via Android's document picker. Strict schema validation, duplicate-free merge, existing-data preservation; tokens, visitor data, caches, and downloaded audio are excluded.
- **Settings tabs**: General and Developer & Support, including developer credit (KanaeL Dev), Saweria support link, and attribution.
- **Logo**: user-provided AerooMusic artwork used for the launcher icon and in-app logo.
- **Accessibility**: 48 dp touch targets for interactive icon buttons, content descriptions, visible loading/disabled/error feedback, and ellipsizing tab labels.

### Not wired into the UI

Some engine capabilities are not exposed in AerooMusic yet: crossfade/Automix, Hi-Res module sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, cloud sync, and listen together. Local JSON backup/restore is available in Settings.

## Installation

> **Current public release (`v0.1.0-beta.9`):** production-signed pre-release, `versionCode 9`, non-debuggable. Download the canonical asset [AerooMusic-v0.1.0-beta.9.apk](https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.9/AerooMusic-v0.1.0-beta.9.apk) (24,075,498 bytes; SHA-256 `a251ebe4e1e8d974b12cc909d7529bfef23d0b11eb80d9283d41737a4b0fc20c`; production certificate SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`) or download from the [website](https://aeroomusic.kanaeldev.dpdns.org/).
>
> **Coming from beta.1–beta.7:** update in place to the published legacy-signed bridge [AerooMusic-v0.1.0-beta.8.apk](https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.8/AerooMusic-v0.1.0-beta.8.apk) first (same debug-period certificate, data intact). Then in beta.8 open **Settings -> General -> Backup data -> Ekspor backup**, save the JSON, uninstall beta.8, clean-install beta.9, and import the backup. Downloaded audio is not in the backup.
>
> Beta.8 cannot update to beta.9 in place because beta.9 uses the distinct production key. See [docs/SIGNING_MIGRATION.md](docs/SIGNING_MIGRATION.md), [docs/BETA_INSTALL_GUIDE.md](docs/BETA_INSTALL_GUIDE.md), [docs/KNOWN_ISSUES.md](docs/KNOWN_ISSUES.md), [docs/RELEASE_VERIFICATION.md](docs/RELEASE_VERIFICATION.md), and [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

Use the GitHub **Releases** page or the website to download the latest pre-release APK; the binary is not committed to this repository.

> **Android install warning:** On Android with developer verification active, the system installer may show **"Tidak dapat memverifikasi developer aplikasi" / "Cannot verify the app developer"** with `Tetap install` / `Install anyway` and `Tutup` / `Close`. This is Android's standard sideloading warning for apps outside Play Store whose developer is not enrolled in Android Developer Verification — it is not a virus detection. AerooMusic beta.9 is production-signed; verify the SHA-256 above and tap **Tetap install** to continue. The app requests only Internet, network state, notifications, foreground media playback, wake lock, installer permission for updates, and (Android 8–9 only) legacy Downloads write access; it does not request contacts, SMS, location, camera, or microphone. Removing this system prompt permanently requires enrolling the package `com.aeroomusic.app` and its production signing certificate in the Google Android Developer Console (account and identity verification required; not done yet).

- On a device, allow installation from the source used to download the file, then install the APK.
- Or install the current production build over ADB:

```bash
adb install -r AerooMusic-v0.1.0-beta.9.apk
```

- Verify the SHA-256 and certificate fingerprint before installing (see `docs/RELEASE_VERIFICATION.md`). Back up important data before replacing an existing beta build.
## Requirements

### Running the app

- Android 8.0 (API 26) or newer (minSdk 26; targetSdk 37).
- Internet connection for YouTube Music catalog/search/streaming. Downloaded tracks can play offline.
- Free storage for downloaded tracks.
- Optional: a Last.fm API key configured in the build for genre-tagged auto queue. Without it, the app uses the "Auto mix" fallback.
- The app requests notification permission on Android 13+ after onboarding, used for playback notifications and app-update notifications. It does not request sensitive permissions beyond network/storage/notification/install-package needs declared in the manifest.

## Verification Status

Verified on Android 13 x86_64 emulator (`emulator-5554`, `1080x2340`) with the production-signed beta.9 build on 2026-12-30:

- Build: `assembleRelease -PaerooReleaseLine=beta9` succeeds; APK `AerooMusic-v0.1.0-beta.9.apk` is 24,075,498 bytes, package `com.aeroomusic.app`, `versionCode 9`, `versionName 0.1.0`, non-debuggable, v2 signature verified with production certificate SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`.
- Unit tests: 105 tests across 17 suites, 0 failures (87 tests / 15 suites via `testDebugUnitTest`, including `UpdateNotificationPolicyTest` 5, `UpdateRepositoryParsingTest` 9, `UpdateSecurityTest` 17, `SearchDurationParsingTest` 4, `AnonymousWebConfigTest` 3, `BackupCodecTest` 11; plus 18 tests / 2 suites via `:domain:queue:test`).
- Fresh install + onboarding: live Home loaded (`Discover Your Sound`, `Dance Pop Bangers`, `Trending` with 20 songs, `Trending Now`). Notification channel `app_updates` created and WorkManager update job scheduled; Android 13 notification permission prompt shown after onboarding.
- Trending Now fix: both Home Trending tile and `See all` open the dedicated `Trending Now` screen showing `20 lagu sedang naik`, `Putar semua`, `Acak`, and ranked rows; Back returns to Home.
- Search fix: searching `Tulus` returned artist `Tulus` and songs including `Teh Hijau` / `Tulus` / `3:33` and `1000 Tahun Lamanya` / `3:53`, with no HTTP 403 and no `FATAL EXCEPTION` in logcat.
- Live updater and notification: a legacy beta.8 QA build with published `v0.1.0-beta.9` available posted notification id 2560 on `app_updates` (`Update AerooMusic tersedia` / `Versi v0.1.0-beta.9 sudah tersedia. Ketuk untuk membuka pembaruan.`); tapping it opened the update dialog showing installed `v0.1.0-beta.8`, latest `v0.1.0-beta.9`, and published release notes. `Update sekarang` downloaded the canonical beta.9 asset to 100%, then displayed the expected legacy -> production migration instructions instead of installing. The downloaded APK was saved to public storage at `/sdcard/Download/AerooMusic-v0.1.0-beta.9.apk` (MediaStore `Download/`, 24,075,450 bytes at QA time; the republished beta.9 asset is 24,075,498 bytes with SHA-256 `a251ebe4e1e8d974b12cc909d7529bfef23d0b11eb80d9283d41737a4b0fc20c`). The legacy published beta.8 builds cannot write to public Downloads and still use app-private storage.
- Publishing: GitHub pre-releases `v0.1.0-beta.8` and `v0.1.0-beta.9` serve canonical assets whose SHA-256 matches; the website `https://aeroomusic.kanaeldev.dpdns.org/` serves the beta.9 page and both APK downloads, re-hashed and matched.
- Prior QA (beta.8 base/candidate): beta.7 -> beta.8 in-place update with unchanged preferences/downloads, SAF backup export/uninstall/beta.9 install/import with identical restored data (downloaded audio excluded, expected), direct signer-mismatch install rejection (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`), Home hero deck, queue reorder, lyrics, poster save/share, Sleep timer persistence, downloaded playback.

Not yet verified live / known test gaps:

- In-place update between two production-signed releases (needs a later beta.9+ release; signer-compatible verifier logic is unit-tested).
- Full physical-device beta.8 -> beta.9 migration (uninstall deletes phone data); emulator-only.
- Physical-device verification of final beta.9, cellular/mobile-data behavior, lock-screen/Bluetooth controls, and screen-off battery behavior.
- Successful lyrics translation path (failed on test emulator), API 26-28 poster storage/share runtime, and download retry/cancel under failing networks.
- Androids other than the Android 13 x86_64 emulator.
## Known Issues

- Beta software: crashes, incomplete flows, and data resets are possible.
- Only YouTube Music is supported. Music availability, playback URLs, metadata, lyrics, and artwork can break or change when the upstream provider changes. Unofficial access can be rate-limited or return HTTP 403.
- Update notifications are near-real-time WorkManager polling (Android minimum period 15 minutes) plus foreground checks, not instant FCM/server push. Android 13+ requires notification permission after onboarding; denying it leaves the in-app update dialog working.
- Beta.8 -> beta.9 changes signing keys: backup export in beta.8, uninstall, clean install beta.9, and import are required; downloaded audio is not included in backups.
- Android's system installer can show the developer-verification warning **"Tidak dapat memverifikasi developer aplikasi"** because the package is sideloaded and not yet enrolled in Android Developer Verification. It is not a malware alert; tap **Tetap install**. This OS prompt cannot be removed by app code; permanent removal requires Google Android Developer Console enrollment for `com.aeroomusic.app` with production certificate SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`. Release-note and website instructions explain the prompt so users are not misled.
- Real-device lock-screen/screen-off/headset behavior and cellular-data behavior are **Not yet fully tested**. Physical QA of the final beta.9 build is pending phone reconnection.
- Last.fm genre-locked queue with a real API key is **Not yet fully tested**.
- Download retry/cancel under failing networks, the 15-second search timeout under slow networks, and successful lyrics translation are **Not yet fully tested**.
- Playlist recommendations on Home come from YouTube Music shelves; if none are returned, the hero falls back to the single-track card.
- Startup update prompt depends on GitHub Releases / Atom feed availability; when unavailable, the prompt is skipped silently and manual checks show the error.
- Personalized Home suggestions rely on YouTube Music search/radio results for your taste profile; if enrichment fails or times out, Saran Untukmu is hidden and Home keeps the standard feed. Trending Now depends on Spotify's public Top 50 Indonesia chart and track matching to YouTube Music; if that fails it falls back to the YouTube Music charts, and if neither loads the section is omitted.
- The Home hero carousel does not auto-advance; it is swipe/tap only.
- The build contains some lint warnings (mostly Gradle version-catalog suggestions); none are build errors.
- Some engine features listed above are not wired into the app UI.
## Bug Reports

Report bugs and feedback via GitHub Issues on this repository. Please include:

- Device model and Android version.
- AerooMusic version/tag (`v0.1.0-beta.9` or latest) and build type (release, production-signed).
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

See [CHANGELOG.md](CHANGELOG.md) for the real changes in `v0.1.0-beta.9` (and earlier betas).
