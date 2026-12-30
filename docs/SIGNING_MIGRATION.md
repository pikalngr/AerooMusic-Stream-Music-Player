# AerooMusic Signing Migration and Backup

This document records the verified signing history, the beta.8 -> beta.9
migration plan, and production certificate pinning for public GitHub Releases.
No Google Play release is involved. The production keystore exists locally
outside this repository; no private key, keystore, or password is stored in the
repository or committed.

## 1. Verified certificate history

Public releases `v0.1.0-beta.1` through `v0.1.0-beta.7` were checked directly from
their APK assets. All seven share one signer:

- Signer DN: `C=US, O=Android, CN=Android Debug`
- Certificate SHA-256:
  `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09`
- Package: `com.aeroomusic.app`
- Public versionCodes: `1` through `7` (versionName `0.1.0`)

Because the certificate is identical across every old beta, one in-place
migration release can update all of them without uninstalling.

## 2. Decision: beta.8 bridge, beta.9 production

### `v0.1.0-beta.8` - migration bridge

- `versionCode 8`, `versionName 0.1.0`, tag `v0.1.0-beta.8`.
- Release build type (`debuggable=false`), signed with the legacy beta
  certificate above so beta.1 through beta.7 update in place and keep their
  data.
- Asset name: `AerooMusic-v0.1.0-beta.8.apk`.
- Ships backup export/import and the verified updater.
- This is a bridge release only. The legacy key is the Android debug key and is
  not the long-term production identity. Do not continue the public release
  line on it after beta.8.

### `v0.1.0-beta.9` - production identity

- `versionCode 9`, `versionName 0.1.0`, tag `v0.1.0-beta.9` when built with
  `-PaerooReleaseLine=beta9`.
- Must be signed with the distinct, stable production keystore kept offline
  outside the repository.
- Asset name: `AerooMusic-v0.1.0-beta.9.apk`.
- Production certificate SHA-256 pinned in
  `PINNED_PRODUCTION_SIGNER_SHA256` in
  `app/src/main/java/com/aeroomusic/app/update/UpdateSecurity.kt`:
  `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`
  (lowercase hex without separators). Fingerprints are normalized by removing
  colons/whitespace and lowercasing before a strict 64-hex validation, so
  uppercase or colon-separated copies compare consistently. Never commit a
  private key, keystore, or password.
- Gradle isolates the signing identities: the default `aerooReleaseLine=beta8`
  builds `versionCode 8` and reads only local git-ignored
  `legacy-keystore.properties`; `-PaerooReleaseLine=beta9` builds
  `versionCode 9` and reads only local git-ignored `keystore.properties`. A
  missing or incomplete file yields an unsigned internal-only release; it never
  falls back to the other identity.
- Android cannot update a legacy-signed beta.8 in place with a
  production-signed beta.9. The migration path is: export backup in beta.8,
  keep the JSON file, uninstall beta.8, install beta.9, import the backup.
- The beta.8 updater recognizes the pinned production certificate, refuses to
  install beta.9 directly, and shows that migration flow. Future
  production-signed builds use the same production key and higher versionCodes,
  so they update in place.

Never reuse a published versionCode. The sequence is beta.1-7 = 1-7,
beta.8 = 8, beta.9 = 9, and later releases increase from there.

## 3. Why beta.8 first

Users on beta.1 through beta.7 have no backup export and an older updater.
Publishing beta.9 directly would make Android reject their in-place update with
`INSTALL_FAILED_UPDATE_INCOMPATIBLE`. Publishing beta.8 first gives every old
user a working in-place update, a local backup/export screen, and an updater
that verifies certificates and shows migration instructions for beta.9.

Publish beta.8 and keep it available as the migration step before publishing
beta.9. Release notes and TikTok/website links for beta.9 must still point old
beta users to beta.8 for backup first.

## 4. Backup export and import

Location: **Settings -> General -> Backup data**.

- Export: creates a versioned UTF-8 JSON file in a location chosen through the
  Android Storage Access Framework. Data included: user playlists, liked
  tracks, recent-play history (up to 60 tracks), and safe preferences
  (appearance toggles, playback speed, skip silence, equalizer preset, audio
  quality, profile name, home personalization toggles, discovery mode).
- Import: validates the complete schema before changing anything, then merges
  atomically. Existing data is never deleted. Playlists with the same ID merge
  their tracks; duplicate tracks, liked songs, and recent plays are skipped by
  provider track identity. Imported safe preferences replace the matching
  preferences.
- Validation: backup format/version must match, file size is capped at 2 MB,
  unknown or missing fields are rejected, types and bounds are checked, and
  corrupt JSON returns a clear error without changing data.
- Deliberately excluded: YouTube visitor data, provider tokens/secrets, sleep
  timer deadlines, recent search history, profile avatar local path,
  onboarding state, caches, and all downloaded audio media.

**Downloaded audio is not included in the backup.** Only song metadata is
saved. After uninstalling the old app, downloaded audio files are removed by
Android and must be downloaded again. Save the backup JSON somewhere outside
the app (for example Downloads or cloud storage) before uninstalling.

## 5. Updater security

- Release builds accept only the exact canonical asset
  `AerooMusic-<tag>.apk`. They never select or download `-debug.apk` assets.
  Debug builds retain the exact legacy `-debug.apk` fallback for internal test
  releases.
- Atom fallback has no debug URL in release builds. API parsing ignores debug
  and unrelated `.apk` assets.
- Before an APK is offered or installed, the updater verifies:
  - package name is `com.aeroomusic.app`;
  - `versionName` matches the release tag's semantic version;
  - for beta tags, `versionCode` matches the beta number;
  - `versionCode` is greater than the installed app (no downgrade or reinstall);
  - APK signer certificate set equals the installed app's signer certificate
    set (or a pinned production certificate for the migration message).
- Downloads are capped at 150 MB, must be a ZIP/APK header, and are re-verified
  again immediately before the system installer is opened.
- Clear failures are shown for missing release asset, unacceptable asset,
  download failure, unknown/corrupt APK, package mismatch, version mismatch,
  downgrade/same version, missing signature, signature mismatch, and required
  signing-key migration.

The legacy-to-production transition is not abrupt: beta.8 can read and export
all user data, and its updater recognizes the pinned production certificate and
refuses a production-signed beta.9 with a message instructing backup export
(Settings -> General -> Backup data), uninstall, beta.9 install, and backup
import. All certificate comparisons normalize uppercase/lowercase hex and colon
separators consistently; malformed fingerprints fail closed.

## 6. Manual steps for the maintainer

### Build the beta.8 migration asset

1. Provide the legacy beta signing key locally (the existing debug keystore at
   `C:\Users\pikal\.android\debug.keystore` has the verified fingerprint). Put
   `storeFile`, `storePassword`, `keyAlias`, and `keyPassword` in a local
   git-ignored `legacy-keystore.properties` (not `keystore.properties`), or
   sign the unsigned release APK offline. Never commit or upload these values.
2. Run `gradlew :app:assembleRelease` (default `-PaerooReleaseLine=beta8`).
3. Verify with `apksigner verify --verbose --print-certs`: certificate SHA-256
   must be `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09`,
   and `aapt2 dump badging` must show `versionCode='8'`, `versionName='0.1.0'`,
   and no `application-debuggable`.
4. Rename/copy the verified artifact to `AerooMusic-v0.1.0-beta.8.apk`, publish
   it manually as a GitHub pre-release only after approval, and put its size
   and SHA-256 in the release notes.

### Prepare beta.9

1. Use the existing offline production keystore and keep it backed up outside
   the repository. Do not create or replace it from build scripts.
2. Verify the production certificate fingerprint is still
   `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`,
   already pinned in `PINNED_PRODUCTION_SIGNER_SHA256`.
3. Configure local git-ignored `keystore.properties` with the production
   keystore path/alias/passwords. Run
   `gradlew :app:assembleRelease -PaerooReleaseLine=beta9` and verify the
   production certificate SHA-256 above, package `com.aeroomusic.app`,
   `versionCode='9'`, `versionName='0.1.0'`, and non-debuggable flag.
   Do not distribute an unsigned `app-release-unsigned.apk`; if Gradle warns
   that `keystore.properties` is missing, signing was not applied.
4. Publish `AerooMusic-v0.1.0-beta.9.apk` with explicit instructions: export a
   backup from beta.8, keep the JSON, uninstall beta.8, install beta.9, then
   import the backup and re-download audio.

## 7. Local validation performed

- Unit tests: 105 tests across 17 suites, 0 failures (87 tests / 15 suites via
  `testDebugUnitTest`, including `BackupCodecTest` 11, `UpdateSecurityTest` 17
  with production certificate pinning and migration cases,
  `UpdateRepositoryParsingTest` 9, `UpdateNotificationPolicyTest` 5,
  `SearchDurationParsingTest` 4, `AnonymousWebConfigTest` 3; plus 18 tests /
  2 suites via `:domain:queue:test`).
- Builds: signed legacy beta.8 release (`-PaerooReleaseLine=beta8`,
  `versionCode 8`) and signed production beta.9 release
  (`-PaerooReleaseLine=beta9`, `versionCode 9`) both assemble cleanly.
- Published beta.8: `AerooMusic-v0.1.0-beta.8.apk`, 23,860,629 bytes, SHA-256
  `f04b359299ebfb073c3d6ea25f2dd41cb4ed822d2d19e0c8aa2170101bac71ab`, legacy v2
  signer `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09`.
- Published beta.9: `AerooMusic-v0.1.0-beta.9.apk`, 24,075,498 bytes, SHA-256
  `a251ebe4e1e8d974b12cc909d7529bfef23d0b11eb80d9283d41737a4b0fc20c`, production
  v2 signer `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`
  (republished 2026-12-30 with public-Downloads update saving; the previous
  24,075,450-byte `27fe...2824` build is superseded).
  Both report package `com.aeroomusic.app`, expected versionCode 8/9, versionName
  `0.1.0`, and no debuggable flag. Both are published as GitHub pre-releases and
  live on the website; public downloads were re-hashed and matched. The
  protected pre-fix beta.9 candidate `build/release-candidates/AerooMusic-v0.1.0-beta.9.apk`
  (23,860,629 bytes, SHA-256 `1eda10b3...`) remains untouched as a historical
  reference and was not published.
- Emulator migration e2e: direct `adb install -r` of production beta.9 over
  legacy beta.8 was rejected with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`.
  Beta.8 exported a backup via SAF (85,437 bytes; no tokens, cookies, provider
  secrets, or audio); beta.8 was uninstalled, production beta.9 installed, and
  the backup imported through SAF. Re-exported backup data matched the original
  exactly for preferences, liked tracks, recent tracks, and playlists (13 prefs,
  3 liked, 60 recent, 4 playlists); only the export timestamp differed.
  Downloaded audio was correctly absent after import and must be downloaded
  again, as warned in the Backup data screen.
- Live updater and notification e2e (2026-12-30): legacy beta.8 QA build with
  notification permission granted detected published `v0.1.0-beta.9` from
  GitHub Releases and posted notification id 2560 on channel `app_updates`
  (importance 4). Tapping it opened the update dialog (`Terpasang:
  v0.1.0-beta.8`, `Terbaru: v0.1.0-beta.9`, published release notes). `Update
  sekarang` downloaded the canonical `AerooMusic-v0.1.0-beta.9.apk` to 100% and
  then displayed the expected signing-migration message rather than installing:
  `Rilis produksi beta.9 memakai kunci tanda tangan baru dan tidak bisa
  memperbarui beta.8 langsung. Ekspor backup di Settings > General > Backup
  data, uninstall AerooMusic beta.8, install APK beta.9, lalu impor backup di
  Settings > General > Backup data.` With the public-Downloads fix QA build,
  the downloaded APK was also saved to `/sdcard/Download/AerooMusic-v0.1.0-beta.9.apk`
  (24,075,450 bytes at QA time; MediaStore `Download/`, internal updates folder
  empty) despite the migration verification failure.
- Production beta.9 clean emulator install (Android 13 x86_64): completed
  onboarding, loaded live Home, opened the dedicated Trending Now screen from
  both Home entry points (`20 lagu sedang naik`, Play all / Acak), and Search
  `Tulus` returned `Teh Hijau` / `3:33` with no HTTP 403. No app `FATAL
  EXCEPTION` in logcat. Channel `app_updates` created and WorkManager job
  scheduled.
- Emulator (Android 13 x86_64): installed beta.7 (`versionCode 7`) updated in
  place with a locally built, non-debuggable beta.8 release APK signed with the
  legacy certificate. `firstInstallTime` stayed unchanged; `versionCode` became
  8. Datastore preferences, download index, and downloaded audio remained
  byte-identical. App launched `MainActivity` with no fatal exception. A
  same-version APK signed with a different temporary test key was rejected by
  Android with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`; the installed app and its
  data were unchanged.
- Not tested end-to-end: subsequent production-signed in-place update (requires
  a later production-signed release), full physical beta.8 -> beta.9 migration
  (uninstall would delete app data), physical-device QA of final beta.9,
  cellular/mobile transport, and stable online streaming.
