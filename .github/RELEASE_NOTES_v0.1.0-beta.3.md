# AerooMusic Beta v0.1.0-beta.3

AerooMusic `v0.1.0-beta.3` is the third public beta pre-release (`versionName 0.1.0`, `versionCode 3`). It is a pre-release build under active development and is not intended for production use.

## What's New in This Build

- **Create your own playlists**: open **Library → Playlists → Buat playlist**, give the playlist a name and optional description, and it is stored on-device.
- **Add any song to a playlist**: use the overflow menu (⋮) on any song in album/playlist/artist detail → **Add to playlist**, or tap the PlaylistAdd icon on Now Playing. Pick an existing playlist or create a new one on the spot.
- **Manage playlists**: open a playlist from Library to play all/shuffle its songs, remove individual songs from the overflow menu, or delete the playlist from its top bar.
- **Import from the playlist service link**: tap **Impor link** in Library → Playlists and paste a public the playlist service playlist URL (`open.spotify.com/playlist/...` or `spotify:playlist:...`). AerooMusic reads the playlist, matches each song against the music service, and reports how many matched.
- **Import from the music service link**: paste a the music service playlist URL (`music.youtube.com/playlist?list=...`, `youtube.com/watch?...&list=...`, or a raw `PL...` ID). AerooMusic imports the playlist title, description, cover, and songs directly.
- Progress bar, status, and clear error messages are shown in the import modal. Imported playlists persist locally alongside your own playlists.
- **In-app update** (from beta.2) lets you update directly to this build: open **Settings → General → Updates → Cek**, download the newer APK, and install it from within the app.

## Base Features (from v0.1.0-beta.1 / beta.2)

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
- In-app update via GitHub Releases with Atom feed fallback and system installer handoff.
- Saweria support link in **Settings → Developer & Support → Support AerooMusic**.

## Screenshots

Build previews from the `v0.1.0-beta.1` debug build; UI structure is unchanged in beta.3 apart from Library playlist actions and playlist dialogs.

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

- the playlist service import only reads **public** playlists (embed API) and matches songs by title/artist against the music service search; unmatched songs are skipped and counted. Up to 300 tracks per import.
- the music service import depends on the public playlist page; private playlists cannot be imported.
- Real-device lock-screen, screen-off playback, and physical headset/Bluetooth controls: **Not yet fully tested**.
- the tag provider-tagged genre-locked queue with a real API key: **Not yet fully tested** (logic covered by unit tests; key blank in this build).
- Download retry/cancel under slow or failing networks and the search 15-second timeout under slow networks: **Not yet fully tested**.
- Tested primarily on an Android 13 x86_64 emulator; other devices and Android versions: **Not yet fully tested**.
- Only the music service is supported. Playback, metadata, lyrics, and artwork depend on third-party providers and may change or become unavailable.
- Home playlist recommendations depend on the music service shelves; if none are returned, the hero falls back to a single-track card. The carousel does not auto-advance.
- This release asset is a **debug** APK, not a production-signed build. Updating over an older beta uses the same debug signing key; if installation fails, uninstall the old build first (local data may be lost).
- Some BitChord features are not wired into the UI yet: crossfade/Automix, Hi-Res sources, local file library, proxy UI, scrobbling, Discord RPC, album canvas, widgets/quick tile, wear/cast, Google sign-in, backup/sync, listen together.

## Important

This beta may contain bugs, incomplete features, or crashes. Back up your data before installing or updating. Report bugs and feedback via GitHub Issues with your device model, Android version, build tag (`v0.1.0-beta.3`), reproduction steps, and logs if available. Do not include secrets or personal data in reports.
