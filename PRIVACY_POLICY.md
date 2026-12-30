# AerooMusic Privacy Policy

Effective date: 30 December 2026

AerooMusic is a personal music player for Android. It has no developer-operated account system, analytics, advertising SDK, or crash-reporting service. This policy describes what the app stores on your device and which third-party services it contacts so it can work.

## Data stored on your device

The following stays in the app's private storage (settings, local database, cache, and app-specific files) and is not uploaded by AerooMusic:

- Display name and profile photo you choose
- Liked songs, playlists, recently played tracks, search history, and queue state
- Downloaded audio files, saved lyrics/translation caches, and saved poster images
- Playback preferences: speed, skip silence, equalizer preset, audio quality, sleep timer deadline, dynamic colors, personalization settings, and update dismissal
- The anonymous playback visitor identifier returned by YouTube Music's web client

You can erase this local data by clearing AerooMusic's storage in Android Settings or uninstalling the app. Downloaded tracks and saved posters in shared storage can be removed from your gallery/files app.

## Local backup files

The **Settings -> General -> Backup data** feature lets you export a versioned JSON file to a location you choose through Android's document picker. The file contains your playlists, liked songs, recent-play history, display name, and portable playback/home preferences. It deliberately excludes YouTube visitor data, provider tokens or secrets, sleep-timer deadlines, recent search history, avatar file paths, caches, and downloaded audio files. Importing a backup merges its contents on-device and does not upload anything. You control the exported file and where it is stored or shared.

## Network requests and third parties

AerooMusic talks directly to third-party services from your device to provide its features:

- **YouTube Music (unofficial web/InnerTube endpoints):** catalog, search, home shelves, radio, stream URLs, and metadata. The app is not affiliated with YouTube or Google. Requests are subject to Google's terms and privacy policy.
- **Lyrics providers:** the app may query public lyric sources (for example lrc.red, BiniLyrics, BetterLyrics, LyricsPlus, Unison, YouTube captions, YouTube Music, KuGou, LRCLIB, Genius) with the track title, artist, album, and video ID to find timed or plain lyrics.
- **Lyrics translation:** when you tap Translate in the lyrics screen, the lyric lines are sent to Google's translation service to return translated text. Translations may be cached on your device.
- **Spotify public playlist metadata:** the Home "Trending Now" section may read Spotify's public Top 50 Indonesia playlist metadata and match tracks against YouTube Music.
- **Last.fm (optional):** if the build is configured with a Last.fm API key, track/artist names are sent to Last.fm for genre tags and similarity data used by auto queue. Without a key, this is skipped.
- **Artwork and poster covers:** cover images are downloaded from the URLs supplied in track metadata; the poster editor also downloads the current cover to draw your poster.
- **GitHub Releases:** the app checks the public GitHub Releases API/Atom feed for newer beta builds. Update downloads come from GitHub. No analytics identifiers are sent.

These services receive your IP address and request data under their own privacy policies. AerooMusic sends no account credentials and has no Google or Spotify sign-in. Other third-party libraries bundled in the app are listed through their respective open-source notices.

## Permissions

- **INTERNET / ACCESS_NETWORK_STATE:** load catalog, streams, lyrics, artwork, translations, and updates.
- **FOREGROUND_SERVICE / FOREGROUND_SERVICE_MEDIA_PLAYBACK:** keep playback and the media notification alive when the app is in the background.
- **POST_NOTIFICATIONS:** show the playback notification (Android 13+).
- **WAKE_LOCK:** keep playback and sleep-timer work reliable.
- **REQUEST_INSTALL_PACKAGES:** open the system installer for a beta APK you choose to download from GitHub Releases.

Saved posters use Android MediaStore on Android 10+ and app-specific external storage on older versions. Sharing a poster hands a temporary content URI to the app you pick in the Android share sheet.

## Data sharing and retention

AerooMusic does not sell data and has no server that collects it. Nothing is shared with other apps unless you explicitly tap Share and choose a destination. Local data remains until you clear it or uninstall the app. Translation and lyric caches are bounded and may be evicted by Android.

## Children

AerooMusic is not directed at children under 13 and does not knowingly collect personal information from them.

## Changes and contact

Changes to this policy will be published in the AerooMusic repository. Questions or requests can be opened at:
https://github.com/pikalngr/AerooMusic-Stream-Music-Player/issues

AerooMusic is an unofficial personal project. YouTube Music, Spotify, Last.fm, Google, and other names are trademarks of their respective owners.
