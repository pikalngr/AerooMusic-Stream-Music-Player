# AerooMusic Beta v0.1.0-beta.5

AerooMusic `v0.1.0-beta.5` is the fifth public beta pre-release (`versionName 0.1.0`, `versionCode 5`). It is a pre-release build under active development and is not intended for production use.

## What's New in This Build

- **Trending Now now uses real the music service charts**: the Home **Trending Now** list is populated from the the music service `FEmusic_charts` page and the **Trending 20 Indonesia** chart (region ID), instead of an arbitrary slice of Home shelves. Chart order is preserved.
- **Fixed unrelated "Saran Untukmu" recommendations**: recommendations no longer fall back to generic Trending tracks when taste enrichment fails or times out. The section now only shows songs matched to your favorite artists or radio seeds derived from your taste; if nothing relevant is available, the section is hidden.
- **More reliable personalization**: favorite-artist searches and seed radios run concurrently with their own 18-second timeout, so partial results are kept instead of discarding everything; recommendations consider up to three favorite artists and up to three taste seeds, with seeds prioritized by favorite-artist weight.
- **Taste fallback behavior**: if the provider fails or times out, Home keeps the standard feed (hero playlists, recent, library shelves) without showing off-taste suggestions.
- All features from `v0.1.0-beta.4` are included: personalized Home (Liked / History / Playlists sources, **Familiar / Seimbang / Jelajah** modes, generated **Made For You** and artist mixes), user playlists, the playlist service and the music service playlist link import, and the in-app updater checking GitHub Releases.

## Screenshots

Screenshots below are from the `v0.1.0-beta.3` UI; `v0.1.0-beta.5` updates Home with the real the music service chart Trending Now list and fixes Saran Untukmu.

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

- Personalized recommendations depend on the music service search/radio results for your liked songs, history, and playlists; if the provider fails or times out, **Saran Untukmu** is hidden and Home keeps the standard feed.
- **Trending Now** comes from the music service charts for the configured region (Indonesia); if the chart page fails to load, the section is omitted rather than showing fabricated trending rows.
- Real-device lock-screen, screen-off playback, and physical headset/Bluetooth controls: **Not yet fully tested**.
- the tag provider-tagged genre-locked queue with a real API key: **Not yet fully tested**.
- Tested primarily on an Android 13 x86_64 emulator; other devices and Android versions are **Not yet fully tested**.
- Only the music service is supported. Playback, metadata, lyrics, artwork, and recommendations depend on third-party providers and may change or become unavailable.
- This release asset is a **debug** APK, not a production-signed build. Updating over an older beta uses the same debug signing key; if installation fails, uninstall the old build first (local data may be lost).
- Some BitChord features are not wired into the UI yet: crossfade/Automix, Hi-Res sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, backup/sync, listen together.

## Important

This beta may contain bugs, incomplete features, or crashes. Back up your data before installing or updating. Report bugs and feedback via GitHub Issues with your device model, Android version, build tag (`v0.1.0-beta.5`), reproduction steps, and logs if available. Do not include secrets or personal data in reports.
