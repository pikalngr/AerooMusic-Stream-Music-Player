# AerooMusic Beta - Known Issues and Test Gaps

This list covers the published beta release (`v0.1.0-beta.9`, production-signed, and
its legacy-signed migration bridge `v0.1.0-beta.8`). Items are known
limitations or unverified flows, not a promise that everything else is perfect.

## Distribution and signing

- Public betas `v0.1.0-beta.1` through `v0.1.0-beta.7` were signed with the
  legacy Android debug certificate (SHA-256
  `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09`).
  `v0.1.0-beta.8` is the published non-debuggable migration bridge release using
  that same legacy certificate so all old betas can update in place with data
  intact.
- `v0.1.0-beta.9` and later use the distinct production key. Its certificate
  SHA-256
  `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173` is pinned
  in `PINNED_PRODUCTION_SIGNER_SHA256`; the keystore itself stays offline outside
  the repository. Without local `keystore.properties`, Gradle emits an unsigned
  internal-only release APK.
- Gradle uses separate identity files: `legacy-keystore.properties` for beta.8
  (default `-PaerooReleaseLine=beta8`, versionCode 8) and `keystore.properties`
  for beta.9 (`-PaerooReleaseLine=beta9`, versionCode 9). A missing selected file
  never falls back to the other identity.
- Published releases (both GitHub pre-releases, mirrored on the website):
  - `v0.1.0-beta.8`: `AerooMusic-v0.1.0-beta.8.apk`, 23,860,629 bytes, SHA-256
    `f04b359299ebfb073c3d6ea25f2dd41cb4ed822d2d19e0c8aa2170101bac71ab`, legacy
    certificate `9c77...e905c09`.
  - `v0.1.0-beta.9`: `AerooMusic-v0.1.0-beta.9.apk`, 24,075,498 bytes, SHA-256
    `a251ebe4e1e8d974b12cc909d7529bfef23d0b11eb80d9283d41737a4b0fc20c`,
    production certificate `215b...f4fd173`. This asset was republished on
    2026-12-30 with the public-Downloads update fix; public downloads from GitHub
    and the website were re-hashed and matched.
- Android cannot update legacy-signed beta.8 to production-signed beta.9 in
  place. Users must export a backup in beta.8, keep the JSON, uninstall, install
  beta.9, and import. Downloaded audio is not part of the backup and must be
  downloaded again. Old beta.1-7 users should update to published beta.8 first
  so they get the backup screen and hardened updater; the old beta updater cannot
  show the new verification guidance.
- The beta.8 updater recognizes the pinned production certificate and shows the
  export -> uninstall -> install beta.9 -> import flow instead of offering a
  direct install. A malformed or different fingerprint is rejected.
- The published legacy beta.8 build saves update downloads only in app-private
  storage (the old code cannot be changed retroactively), so its downloaded APK
  disappears on uninstall. For migration from beta.8, download
  `AerooMusic-v0.1.0-beta.9.apk` manually from GitHub Releases or the website
  before uninstalling. Newer builds (beta.9+) publish completed update APKs to
  the public `Download/` folder so future downloaded updates survive uninstall.
- Release builds are not minified (`isMinifyEnabled=false`) until shrinking
  rules are verified. This is deliberate.
- Release binaries must never be signed with the debug key beyond the beta.8
  bridge. Debug APKs are internal test builds.

## Installation warning (Android Developer Verification)

- On Android devices with developer verification active, the system installer
  can show the screen `Keamanan & Privasi Android — Tidak dapat memverifikasi
  developer aplikasi` with `Tetap install` and `Tutup`. This is Android's
  standard sideloading warning for an APK outside Play Store/participating
  stores whose developer is not enrolled in Android Developer Verification
  (which started applying in Indonesia and several other countries in 2026).
  It is **not** a virus or malware detection.
- Tapping `Tetap install` continues the install; `Tutup` cancels it. Users who
  only tap `Tutup` may think the app was blocked. The website download section,
  install steps, FAQ, and the published GitHub release notes now explicitly
  explain the exact dialog, state that it is not a virus warning, and tell users
  to tap `Tetap install`.
- AerooMusic beta.9 is production-signed (certificate SHA-256
  `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`) and
  declares only: Internet, network state, notifications, foreground service
  (media playback), wake lock, request install packages (for in-app updates),
  and legacy write-external-storage with `maxSdkVersion=28` (Android 8-9 only,
  for saving downloaded updates to public Downloads). It does not request
  contacts, SMS, call logs, location, camera, microphone, or broad file access.
- The OS dialog cannot be suppressed by app code. Permanent removal requires
  enrolling `com.aeroomusic.app` with Google Android Developer Verification /
  Play Console, verifying the developer identity, and uploading an APK signed
  with the production key to register the signing certificate. That enrollment
  requires the owner's Google account and identity verification and has not
  been completed here. The app continues to be distributed as a signed APK
  outside Play Store until then.

## Backup and restore

- Export/import covers user playlists, liked tracks, recent-play history (max
  60), and safe preferences only. Backups are capped at 2 MB and validated with
  a strict versioned schema.
- Downloaded audio media, saved lyrics/translation caches, provider tokens or
  secrets, YouTube visitor data, sleep timer deadlines, recent search history,
  avatar local paths, and caches are excluded. Uninstalling removes downloaded
  audio; re-download it after import.
- Import merges without deleting existing data: same-ID playlists combine
  tracks, duplicate tracks are skipped by provider identity, and imported safe
  preferences overwrite matching settings. Playlist metadata such as title and
  description keeps the existing local value on ID collisions.
- Backup codec, validation, dedupe, merge, and clean-install restoration are
  covered by JVM unit tests. The SAF export/import flow was exercised end-to-end
  on the Android 13 emulator (export from beta.8, uninstall, production beta.9
  install, import restored preferences, liked/recent tracks, and playlists;
  downloaded audio was correctly excluded). A full physical-device migration
  remains unverified because uninstalling deletes app data on the test phone.

## Updater

- Release builds accept only canonical `AerooMusic-<tag>.apk` assets and never
  download `-debug.apk`. Debug builds may use a legacy `-debug.apk` fallback for
  internal releases.
- Downloads are verified before being offered and re-verified before the
  installer opens: package name, semver/versionCode, versionCode greater than
  installed, and signer certificate equality with the installed app (or pinned
  production certificate for the migration message).
- An APK signed with a different key fails closed. Android also rejects it with
  `INSTALL_FAILED_UPDATE_INCOMPATIBLE`.
- Completed update downloads are copied to the public `Download/` folder as
  `AerooMusic-<tag>.apk` before verification: MediaStore on Android 10+ and
  legacy public Downloads with `WRITE_EXTERNAL_STORAGE` (maxSdkVersion 28) on
  Android 8-9. A failed signature check still leaves the APK in Downloads for
  manual migration; installation continues from the verified app-private copy.
- Live updater/notification QA against the published `v0.1.0-beta.9` release
  passed on the Android 13 emulator: a legacy beta.8 QA build detected beta.9
  from GitHub Releases, posted the update notification, opened the update dialog
  from the notification tap, downloaded the canonical beta.9 APK to 100%, and
  then showed the expected signing-migration instructions instead of installing.
  With the public-Downloads fix QA build, the same flow saved the APK to
  `/sdcard/Download/AerooMusic-v0.1.0-beta.9.apk` (24,075,450 bytes at QA time,
  MediaStore row `Download/`), and the internal updates folder was empty.
- A later production-signed in-place update remains unverified until a newer
  production release exists; signer-compatible verification and migration
  refusal are unit-tested (`UpdateSecurityTest` 17, `UpdateRepositoryParsingTest`
  9). Fixtures cover API/Atom parsing, canonical beta.9 asset selection,
  debug-asset exclusion, malformed metadata, 404, corrupt/incomplete APK,
  package/signer/downgrade failures, and the migration message.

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
  dialog showing installed `v0.1.0-beta.8` and latest `v0.1.0-beta.9` with the
  published release notes. Worker scheduling on a physical device and background
  delivery after deep Doze are not separately measured.
- Emulator QA run: Trending navigation fix verified on production beta.9 (both
  Home tile and "See all" open dedicated Trending screen; 20 tracks load; Play
  all/Shuffle present). Search `Tulus` returned results including `Teh Hijau` /
  `3:33` with no 403 on production beta.9. Physical-device QA for the final
  beta.9 build was not possible (phone disconnected).

## Online provider and playback

- AerooMusic uses unofficial YouTube Music InnerTube access for catalog, search,
  and streams. Access can be rate-limited, return HTTP 403, time out, or change
  without notice. There is no guarantee of stable online streaming.
- Physical QA was performed on an Infinix X6873 (Android 16) with beta.8
  `versionCode 8` over Wi-Fi while airplane mode was enabled. Search returned
  results for `Hindia` and `Tulus`. Cellular/mobile-data playback and updater
  transport remain unverified, as do lock-screen controls, Bluetooth/headset
  controls, and screen-off battery behavior. Final beta.9 physical-device QA
  remains pending phone reconnection.
- Search HTTP 403 regression root cause and fix: earlier physical beta.8 QA
  showed `The music service refused this request (403).` on one attempt while
  later attempts succeeded. Investigation found the signed-out primary Search
  path used stale `WEB_REMIX_VERSION` `1.20250101.01.00`, never bootstrapped
  anonymous guest config/visitor data, sent no explicit browser User-Agent, and
  had no signed-out 401/403 recovery. Live host probes of stale/live version,
  visitor data, and User-Agent combinations all returned HTTP 200, so the exact
  server-side trigger was not live-reproduced. The fix (live music.youtube.com
  guest config/visitor/API key, explicit User-Agent, separate guest visitor, one
  401/403 refresh-and-retry, and Search-specific Forbidden fallback) shipped in
  production beta.9 and passed clean-install Android 13 emulator QA (`Tulus`
  returned results including `Teh Hijau` / `3:33`, no 403). Unit coverage:
  `AnonymousWebConfigTest` 3.
- Localized duration fix: `hl=id` responses use dotted durations (`3.33`,
  `3.55`) and the localized type word `Lagu`; the parser now accepts dotted
  durations and localized type words and hides unknown durations instead of
  showing `0:00`. Shipped in production beta.9; unit coverage:
  `SearchDurationParsingTest` 4.
- The primary stream resolver falls back to NewPipe after certain primary
  failures. A fallback failure can mask the original error or add latency.
- Home feed may be sparse when online shelves or Trending fail; local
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

## Privacy and platform

- Privacy policy: [../PRIVACY_POLICY.md](../PRIVACY_POLICY.md).
- The app is not affiliated with YouTube, Google, Spotify, or Last.fm.
