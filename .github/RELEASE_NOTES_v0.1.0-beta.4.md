# AerooMusic Beta v0.1.0-beta.4

AerooMusic `v0.1.0-beta.4` is the fourth public beta pre-release (`versionName 0.1.0`, `versionCode 4`). It is a pre-release build under active development and is not intended for production use.

## What's New in This Build

- **Personalized Home recommendations**: the dashboard now adapts to what you listen to. A new taste profile is built from enabled sources:
  - Liked songs (strongest weight)
  - Listening history / recently played
  - Your own playlists (created in-app or imported)
- **Personal mixes on Home**: a generated **Made For You** playlist and an artist mix such as **Mix: Bernadya** appear in the hero card deck; opening one shows its full track list and plays like any playlist.
- **"Saran Untukmu" section**: personalized song suggestions based on your favorite artists and radio seeds, with a taste summary line such as *"Karena kamu suka Bernadya, Nadin Amizah, Tulus"*.
- **Modes**: **Familiar** (favorite artists first), **Seimbang** (mix of familiar and new), **Jelajah** (more discovery-first tracks).
- **Tuning modal**: tap the tune icon in the Home header (or **Atur** on the taste chip / Saran Untukmu) to enable or disable personalization, toggle which sources are used (Liked / History / Playlists), and switch discovery mode. Preferences persist on-device.
- Home auto-refreshes recommendations softly when settings change, when you like/unlike a song, or when your playlists change; if enrichment fails or times out it falls back to the normal Home feed.
- All features from `v0.1.0-beta.3` are included: user playlists (create/add/remove/delete), the playlist service and the music service playlist link import, and the in-app updater checking GitHub Releases.

## Screenshots

Screenshots below are from the `v0.1.0-beta.3` UI; `v0.1.0-beta.4` adds the personalized Home hero mixes, taste chip, **Saran Untukmu** row, and the tune modal.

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

- Personalized recommendations depend on the music service search/radio results for your liked songs, history, and playlists; if the provider fails or times out, Home falls back to the standard feed.
- Real-device lock-screen, screen-off playback, and physical headset/Bluetooth controls: **Not yet fully tested**.
- the tag provider-tagged genre-locked queue with a real API key: **Not yet fully tested**.
- Tested primarily on an Android 13 x86_64 emulator; other devices and Android versions are **Not yet fully tested**.
- Only the music service is supported. Playback, metadata, lyrics, artwork, and recommendations depend on third-party providers and may change or become unavailable.
- This release asset is a **debug** APK, not a production-signed build. Updating over an older beta uses the same debug signing key; if installation fails, uninstall the old build first (local data may be lost).
- Some BitChord features are not wired into the UI yet: crossfade/Automix, Hi-Res sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, backup/sync, listen together.

## Important

This beta may contain bugs, incomplete features, or crashes. Back up your data before installing or updating. Report bugs and feedback via GitHub Issues with your device model, Android version, build tag (`v0.1.0-beta.4`), reproduction steps, and logs if available. Do not include secrets or personal data in reports.
