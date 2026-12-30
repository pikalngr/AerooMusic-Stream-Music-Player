# AerooMusic Beta v0.1.0-beta.7

AerooMusic `v0.1.0-beta.7` is the seventh public beta pre-release (`versionName 0.1.0`, `versionCode 7`). It is a pre-release build under active development and is not intended for production use.

## What's New in This Build

- **Startup update notification with Update now / Update later**: when you open AerooMusic and a newer beta is available on GitHub Releases, a global dialog appears over the app. Choose:
  - **Update sekarang** ? downloads the new APK with progress and continues straight to the Android installer (asking for install permission if needed).
  - **Update nanti** ? dismisses the prompt for now; the update remains available from **Settings -> General -> Updates**.
- The launch check runs silently in the background; if you are already on the latest build, no dialog is shown and Home loads normally.
- Manual checks in **Settings -> General -> Updates** still show installed vs latest version, release notes, download progress, and Install button.
- All features from `v0.1.0-beta.7` are included: the global top chart as the primary Trending Now source (mapped to the music service in chart order), the music service charts as fallback, personalized Home mixes and **Saran Untukmu**, user playlists/import, and in-app updates.

## Screenshots

Screenshots below are from the `v0.1.0-beta.3` UI; later builds add the personalized Home hero mixes, taste chip, **Saran Untukmu**, and the chart-driven **Trending Now** list.

| Home — hero playlist card deck | Now Playing |
| --- | --- |
| <img src="https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/docs/screenshots/home-card-deck.jpg" width="340" alt="Home screen with swipeable playlist card deck"> | <img src="https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/docs/screenshots/now-playing.jpg" width="340" alt="Now Playing screen"> |

| Playlist Detail | Search Results |
| --- | --- |
| <img src="https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/docs/screenshots/playlist-detail.jpg" width="340" alt="Playlist detail with play and shuffle actions"> | <img src="https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/docs/screenshots/search-results.jpg" width="340" alt="Search results for Tulus"> |

| Library — Downloads | Queue |
| --- | --- |
| <img src="https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/docs/screenshots/library-downloads.jpg" width="340" alt="Library downloads tab with storage usage"> | <img src="https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/docs/screenshots/queue.jpg" width="340" alt="Queue screen with coming up list"> |

| Lyrics | Settings — Playback |
| --- | --- |
| <img src="https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/docs/screenshots/lyrics.jpg" width="340" alt="Lyrics screen"> | <img src="https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/docs/screenshots/settings-playback.jpg" width="340" alt="Playback settings including equalizer, audio quality, and sleep timer"> |

## Known Limitations

- Startup update prompt depends on GitHub Releases / Atom feed availability; when the check fails silently, manual checks show the error.
- Trending Now depends on the public chart provider and matching each track to the the music service catalog; if the playlist service or matching fails, the app falls back to the the music service charts, and if that also fails the section is hidden.
- Personalized recommendations depend on the music service search/radio results for your liked songs, history, and playlists; if enrichment fails or times out, Saran Untukmu is hidden and Home keeps the standard feed.
- Real-device lock-screen, screen-off playback, and physical headset/Bluetooth controls: **Not yet fully tested**.
- the tag provider-tagged genre-locked queue with a real API key: **Not yet fully tested**.
- Tested primarily on an Android 13 x86_64 emulator; other devices and Android versions are **Not yet fully tested**.
- Only the music service is supported for playback and catalog. Playback, metadata, lyrics, artwork, and recommendations depend on third-party providers and may change or become unavailable.
- This release asset is a **debug** APK, not a production-signed build. Updating over an older beta uses the same debug signing key; if installation fails, uninstall the old build first (local data may be lost).
- Some BitChord features are not wired into the UI yet: crossfade/Automix, Hi-Res sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, backup/sync, listen together.

## Important

This beta may contain bugs, incomplete features, or crashes. Back up your data before installing or updating. Report bugs and feedback via GitHub Issues with your device model, Android version, build tag (`v0.1.0-beta.7`), reproduction steps, and logs if available. Do not include secrets or personal data in reports.
