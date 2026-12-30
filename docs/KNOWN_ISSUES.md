# AerooMusic Beta - Known Issues and Test Gaps

This list covers the published beta release (`v0.1.0-beta.9`,
production-signed). Items are known limitations or unverified flows, not a
promise that everything else is perfect.

## Distribution and signing

- `v0.1.0-beta.9` and later use the production key. Its certificate SHA-256
  `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173` is pinned
  in `PINNED_PRODUCTION_SIGNER_SHA256`; the keystore itself stays offline outside
  the repository. Without local `keystore.properties`, Gradle emits an unsigned
  internal-only release APK.
- `-PaerooReleaseLine=beta9` builds `versionCode 9` and reads only
  `keystore.properties`. A missing selected file never falls back to a debug
  signing identity.
- Published release (GitHub pre-release, mirrored on the website):
  `v0.1.0-beta.9`: `AerooMusic-v0.1.0-beta.9.apk`, 24,075,498 bytes, SHA-256
  `a4473a9246f0aaafe8080d40b83e7eda0f19923f2cf668fc89ba00ef4f0d3195`,
  production certificate `215b...f4fd173`. Republished on 2026-12-30 with the
  Search timeout/fallback and Trending Now fixes; GitHub and website downloads
  were re-hashed and matched.
- Older debug-signed builds cannot update in place to production-signed beta.9;
  Android rejects them with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. Export a
  backup from the old build if its screen offers one, uninstall, install beta.9,
  and import. Downloaded audio is not part of the backup and must be downloaded
  again.
- Completed update downloads are copied to public `Download/AerooMusic-<tag>.apk`
  before verification: MediaStore on Android 10+ and legacy public Downloads
  with `WRITE_EXTERNAL_STORAGE` (maxSdkVersion 28) on Android 8-9. A failed
  signature check still leaves the APK in Downloads for manual installation;
  installation continues from the verified app-private copy.
- Release builds are not minified (`isMinifyEnabled=false`) until shrinking
  rules are verified. This is deliberate.
- Debug APKs are internal test builds and never public artifacts.

## Installation warning (Android Developer Verification)

- On Android devices with developer verification active, the system installer
  can show the screen `Keamanan & Privasi Android — Tidak dapat memverifikasi
  developer aplikasi` with `Tetap install` and `Tutup`. This is Android's
  standard sideloading warning for an APK outside Play Store/participating
  stores whose developer is not enrolled in Android Developer Verification
  (which started applying in Indonesia and several other countries in 2026).
  It is **not** a virus or malware detection.
- Tapping `Tetap install` continues the install; `Tutup` cancels it. The website
  download section, install steps, FAQ, and the published GitHub release notes
  explain the exact dialog, state that it is not a virus warning, and tell users
  to tap `Tetap install`.
- AerooMusic beta.9 is production-signed and declares only: Internet, network
  state, notifications, foreground service (media playback), wake lock, request
  install packages (for in-app updates), and legacy write-external-storage with
  `maxSdkVersion=28` (Android 8-9 only, for saving downloaded updates to public
  Downloads). It does not request contacts, SMS, call logs, location, camera,
  microphone, or broad file access.
- The OS dialog cannot be suppressed by app code. Permanent removal requires
  enrolling `com.aeroomusic.app` with Google Android Developer Verification /
  Play Console, verifying the developer identity, and uploading an APK signed
  with the production key to register the signing certificate. That enrollment
  requires the owner's Google account and identity verification and has not
  been completed here.

## Backup and restore

- Export/import covers user playlists, liked tracks, recent-play history (max
  60), and safe preferences only. Backups are capped at 2 MB and validated with
  a strict versioned schema.
- Downloaded audio media, saved lyrics/translation caches, provider tokens or
  secrets, visitor data, sleep timer deadlines, recent search history, avatar
  local paths, and caches are excluded. Uninstalling removes downloaded audio;
  re-download it after import.
- Import merges without deleting existing data: same-ID playlists combine
  tracks, duplicate tracks are skipped by provider identity, and imported safe
  preferences overwrite matching settings. Playlist metadata such as title and
  description keeps the existing local value on ID collisions.
- Backup codec, validation, dedupe, merge, and clean-install restoration are
  covered by JVM unit tests. The SAF export/import flow was exercised end-to-end
  on the Android 13 emulator with an older production-candidate install,
  uninstall, production beta.9 install, and import restoring preferences,
  liked/recent tracks, and playlists; downloaded audio was correctly excluded.

## Updater

- Release builds accept only canonical `AerooMusic-<tag>.apk` assets and never
  download `-debug.apk`. Debug builds may use a legacy `-debug.apk` fallback for
  internal releases.
- Downloads are verified before being offered and re-verified before the
  installer opens: package name, semver/versionCode, versionCode greater than
  installed, and signer certificate equality with the installed app (or pinned
  production certificate).
- An APK signed with a different key fails closed. Android also rejects it with
  `INSTALL_FAILED_UPDATE_INCOMPATIBLE`.
- Live updater/notification QA against the published `v0.1.0-beta.9` release
  passed on the Android 13 emulator: a legacy test build detected beta.9 from
  GitHub Releases, posted the update notification, opened the update dialog from
  the notification tap, downloaded the canonical beta.9 APK to 100%, and the
  public-Downloads QA build saved the APK to
  `/sdcard/Download/AerooMusic-v0.1.0-beta.9.apk` (MediaStore `Download/`) even
  when the signature migration check refused install.
- A later production-signed in-place update remains unverified until a newer
  production release exists; signer-compatible verification and migration
  refusal are unit-tested (`UpdateSecurityTest` 17, `UpdateRepositoryParsingTest`
  9). Fixtures cover API/Atom parsing, canonical beta.9 asset selection,
  debug-asset exclusion, malformed metadata, 404, corrupt/incomplete APK,
  package/signer/downgrade failures, and migration messaging.

## Update notifications

- Update notifications use WorkManager periodic polling (minimum 15 minutes,
  network-connected constraint) plus foreground checks; they are near-real-time
  within Android scheduling limits, not instant server push. True push would
  require FCM/backend infrastructure not present in this repository.
- Android 13+ requires the user to grant notification permission after
  onboarding; denying it leaves the in-app update dialog and Settings flow
  working, only OS notifications are suppressed.
- Notifications are deduplicated per release tag in SharedPreferences; a
  different/newer tag notifies again.
- Live delivery was verified against published `v0.1.0-beta.9`: notification id
  2560 posted on channel `app_updates` (importance 4), title `Update AerooMusic
  tersedia`, text `Versi v0.1.0-beta.9 sudah tersedia. Ketuk untuk membuka
  pembaruan.` Tapping the notification opened MainActivity and the in-app update
  dialog showing installed and latest versions with the published release notes.
  Worker scheduling on a physical device and background delivery after deep Doze
  are not separately measured.

## Search, Trending, and catalog

- AerooMusic uses unofficial music-service endpoints for catalog, search, home,
  and streams. Access can be rate-limited, return HTTP 403, time out, or change
  without notice. There is no guarantee of stable online streaming.
- Search timeout/fallback fix (this build): the UI search budget is 45 seconds,
  the primary catalog search is bounded to 12 seconds, and a stalled, timed-out,
  network-failed, or forbidden primary search falls through to the lightweight
  client. Unit coverage: `SearchFallbackPolicyTest` 3.
- Trending Now shows a global top chart resolved to playable catalog tracks,
  with a fallback chart if the primary chart cannot be loaded. If neither loads
  the section is omitted. The Home Trending tile and Trending Now "See all"
  open the dedicated ranked `TrendingScreen` with 20 tracks, Play all, and
  Shuffle.
- Localized dotted durations (`3.33`, `3.55`) and localized type words are
  parsed correctly; unknown durations are hidden instead of showing `0:00`.
  Unit coverage: `SearchDurationParsingTest` 4.
- The primary stream resolver falls back to a secondary resolver after certain
  failures. A fallback failure can mask the original error or add latency.
- Home feed may be sparse when online shelves or trending fail; local
  personalization rows can still appear. The app does not show fake tracks.

## Lyrics and translation

- Lyrics come from community/third-party sources and may be missing, mis-timed,
  or unavailable for some tracks.
- Translation failure shows a message; a successful translation path remains
  unverified (translation failed on the test emulator).
- Word-level karaoke highlighting depends on the source providing word timings.
  Line-synced sources highlight the active line only.

## Downloads, poster, and sharing

- Failed downloads mark the item FAILED with Retry; a leftover `.part` file may
  remain until a retry replaces it.
- Poster export renders a 1080x1920 PNG with cover and metadata only (no lyrics).
- Saving posters uses MediaStore on Android 10+ and app-specific external
  storage plus FileProvider on older versions; API 26-28 runtime storage and
  sharing were not tested on real hardware.
- Android's share chooser depends on installed apps on the user's device.

## Sleep timer and settings

- The timer is owned by the playback `MediaSessionService`, persisted locally,
  restored after process/activity recreation, and stops after a manual
  force-stop until the app/service starts again.
- Equalizer, playback speed, skip silence, queue reorder, shuffle, and repeat are
  wired and build-tested; not all were re-tested individually on the final
  published beta.9 build.

## Physical-device test gaps

- Physical-device verification of the final beta.9 build, cellular/mobile-data
  behavior, lock-screen/Bluetooth controls, screen-off battery behavior, and
  background notification scheduling remain unverified (test phone
  disconnected).
- Android versions other than the Android 13 x86_64 emulator were not tested
  for the final build; API 26-28 runtime storage behavior is unverified.

## Privacy and platform

- Privacy policy: [../PRIVACY_POLICY.md](../PRIVACY_POLICY.md).
- The app is an unofficial independent project and is not affiliated with its
  upstream data providers.
