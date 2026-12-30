# AerooMusic Beta - Known Issues and Test Gaps

This list covers the published beta release (`v0.1.0-beta.12`,
production-signed). Items are known limitations or unverified flows, not a
promise that everything else is perfect.

## Distribution and signing

- Production releases from `v0.1.0-beta.9` onward use the production key. Its certificate SHA-256
  `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173` is pinned
  in `PINNED_PRODUCTION_SIGNER_SHA256`; the keystore itself stays offline outside
  the repository. Without local `keystore.properties`, Gradle emits an unsigned
  internal-only release APK.
- `-PaerooReleaseLine=beta9` builds `versionCode 12` and reads only
  `keystore.properties`. A missing selected file never falls back to a debug
  signing identity.
- Published release (GitHub pre-release, mirrored on the website):
  `v0.1.0-beta.12`: `AerooMusic-v0.1.0-beta.12.apk`, 24,091,882 bytes, SHA-256
  `0a67819c37abfcccda309dc05232ffebf68fd3096d48c8ec74f8b7ca2e640c1a`,
  production certificate `215b...f4fd173`. Published on 2026-12-30 for the
  hardened Search HTTP 403 guest-identity recovery and bounded network
  timeouts, with the beta.11 Play All queue/playlist order fix carried forward;
  GitHub and website downloads are re-hashed and matched.
- Older debug-signed builds cannot update in place to production-signed beta.12;
  Android rejects them with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. Export a
  backup from the old build if its screen offers one, uninstall, install beta.12,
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
- AerooMusic beta.12 is production-signed and declares only: Internet, network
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
  uninstall, production beta install, and import restoring preferences,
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
- Live in-app update QA from production-signed beta.9 to the published
  `v0.1.0-beta.10` release passed on the Android 13 emulator: the app detected
  beta.10 from GitHub Releases, offered the update, downloaded the canonical
  beta.10 APK, verified the production signer and versionCode 10, and opened
  the system installer in place. Beta.12 installed in place over production
  beta.11 with `adb install -r` on the Android 13 emulator, preserving the
  production signing chain; the in-app updater from beta.11 to beta.12 uses the
  same signer-compatible verification path (unit-tested) and was not separately
  repeated as a live in-app download. Earlier QA with a legacy test build also
  verified beta.9 update notification delivery and public-Downloads saving.
- Signer-compatible verification and migration refusal are unit-tested
  (`UpdateSecurityTest` 17, `UpdateRepositoryParsingTest` 9). Fixtures cover
  API/Atom parsing, canonical release asset selection, debug-asset exclusion,
  malformed metadata, 404, corrupt/incomplete APK, package/signer/downgrade
  failures, and migration messaging.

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
- Update notification tap-to-dialog was verified on the Android 13 emulator
  against published releases; tapping the `app_updates` notification opens
  MainActivity and the in-app update dialog showing installed and latest
  versions with the published release notes. Worker scheduling on a physical
  device and background delivery after deep Doze are not separately measured.

## Search, Trending, and catalog

- AerooMusic uses unofficial music-service endpoints for catalog, search, home,
  and streams. Access can be rate-limited, return HTTP 403, time out, or change
  without notice. There is no guarantee of stable online streaming.
- Search timeout/fallback fix: the UI search budget is 75 seconds (raised from
  45 seconds in beta.12), the primary catalog search is bounded to 12 seconds,
  and a stalled, timed-out, network-failed, or forbidden primary search falls
  through to the lightweight client. Unit coverage: `SearchFallbackPolicyTest` 3.
- Search HTTP 403 guest-identity recovery (this build): the lightweight guest
  config expires after 6 hours, and a forced refresh always mints a fresh
  visitor id even if the initial config fetch fails or returns the same stale
  id; the rejected visitor id is never reused. On HTTP 401/403 the client
  retries with the fresh identity, then retries once without visitor data if
  still rejected (two bounded recovery steps). Config calls time out at 6
  seconds and request calls at 15 seconds (`InterruptedIOException` maps to the
  timeout error). Unit coverage: `AnonymousWebConfigTest` 4. Live check on the
  production-signed beta.12 release APK (Android 13 x86_64 emulator): installed
  over production beta.11 with `adb install -r`; Search returned results for
  `sekian`, `tulus`, and after force-stop cold start `pamungkas`, with no 403,
  timeout, or crash. Physical-device verification remains outstanding (phone
  disconnected).
- Queue Play All fix (carried from beta.11): playlist playback runs in a fixed playlist
  mode with auto-queue refills disabled, so Play All / Shuffle keeps the
  playlist order across skips and off-playlist radio/genre songs are not
  appended for short playlists. Append jobs are serialized instead of cancelling
  pending playlist tracks, and next() waits briefly for the next item to
  resolve. Covered by `PlaybackQueueControllerTest` 5 and the existing queue
  suites (23 tests). Equalizer/queue playback itself was not re-tested live on
  the emulator because streaming extraction failed on the emulator network
  (`no playable clients`), which is an emulator/network limitation.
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
  published beta.12 build.

## Physical-device test gaps

- Physical-device verification of the final beta.12 build, cellular/mobile-data
  behavior, lock-screen/Bluetooth controls, screen-off battery behavior, and
  background notification scheduling remain unverified (test phone
  disconnected).
- Android versions other than the Android 13 x86_64 emulator were not tested
  for the final build; API 26-28 runtime storage behavior is unverified.

## Privacy and platform

- Privacy policy: [../PRIVACY_POLICY.md](../PRIVACY_POLICY.md).
- The app is an unofficial independent project and is not affiliated with its
  upstream data providers.
