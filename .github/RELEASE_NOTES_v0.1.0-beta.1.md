# AerooMusic Beta Release

AerooMusic `v0.1.0-beta.1` is an early beta release for testing and feedback. It is a pre-release build under active development and is not intended for production use.

## What's New

- the music service catalog and streaming with one Media3 `MediaSessionService` for background playback (BitChord InnerTubeX resolver + NewPipe fallback).
- Home hero playlist recommendations as a swipeable card-deck carousel (up to 8 playlist cards from the music service home shelves), opening playlist detail with Play all / Shuffle.
- Full queue actions: play all, play next, move up/down, remove from queue, add to queue, clear queue, shuffle, repeat.
- Auto queue locked to the anchor genre via the tag provider when configured, with the music service radio + same-artist "Auto mix" fallback when the tag provider is unavailable.
- Persistent liked tracks, recent history, playlists, settings, and sleep timer; Library tabs for Playlists / Liked / Artists / Albums / Downloads.
- Offline downloads with quality ceiling, storage size, per-track progress, failed state, Retry, Cancel, and Remove; downloaded tracks play offline.
- Search improvements: stale-result guard, 15-second timeout, genre chips/recents submit, offline error state with Retry.
- Playback tweaks (skip silence, speed 0.5x–2.0x, equalizer presets, audio quality ceiling, sleep timer) re-applied on player ready and audio-session change.
- Synced lyrics when timestamps are available, plain untimed lyrics fallback.
- Dark-first emerald/teal UI with mint/aqua accent, glass cards/dialogs, motion tuning, 48 dp touch targets, notification permission request on Android 13+.

## Screenshots

Captured on an Android 13 x86_64 emulator from the `v0.1.0-beta.1` debug build.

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

- Real-device lock-screen, screen-off playback, and physical headset/Bluetooth controls: **Not yet fully tested**.
- the tag provider-tagged genre-locked queue with a real API key: **Not yet fully tested** (logic covered by unit tests; key blank in this build).
- Download retry/cancel under slow or failing networks and the search 15-second timeout under slow networks: **Not yet fully tested**.
- Tested primarily on an Android 13 x86_64 emulator; other devices and Android versions: **Not yet fully tested**.
- Only the music service is supported. Playback, metadata, lyrics, and artwork depend on third-party providers and may change or become unavailable.
- Home playlist recommendations depend on the music service shelves; if none are returned, the hero falls back to a single-track card. The carousel does not auto-advance.
- This release asset is a **debug** APK, not a production-signed build.
- 7 lint warnings remain (mostly Gradle version-catalog suggestions); 0 lint errors.
- Some BitChord features are not wired into the UI yet: crossfade/Automix, Hi-Res sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, backup/sync, listen together.

## Important

This beta may contain bugs, incomplete features, or crashes. Back up your data before installing or updating. Report bugs and feedback via GitHub Issues with your device model, Android version, build tag (`v0.1.0-beta.1`), reproduction steps, and logs if available. Do not include secrets or personal data in reports.
