# AerooMusic Beta v0.1.0-beta.9 — Production-signed update

AerooMusic `v0.1.0-beta.9` is the production-signed beta (`versionName 0.1.0`, `versionCode 9`). It includes every fix from the beta.8 QA cycle plus the Trending Now navigation fix and app-update notifications.

## Download

- Asset: `AerooMusic-v0.1.0-beta.9.apk` (release build, `debuggable=false`, production-signed)
- Size: `24075450` bytes
- SHA-256: `27fe2637a58e7d80187ca7c38e8c28127d3571acde3e3425c49ff9a2f54d2824`
- Signing certificate SHA-256: `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173` (DN `CN=Pikal Nugraha, OU=AerooMusic, O=KanaelDev, L=Kuningan, ST=Jawa Barat, C=ID`)
- Verify with `docs/RELEASE_VERIFICATION.md` before installing.

## Upgrade path

- **From beta.1–beta.7:** update to `v0.1.0-beta.8` first, export a backup in **Settings -> General -> Backup data**, then uninstall beta.8, install beta.9, and import the backup.
- **From beta.8:** beta.9 uses a new production key, so export a backup first, uninstall beta.8, install beta.9, and import. Downloaded audio is not included and must be downloaded again.
- **After beta.9:** later production-signed builds update in place.

## Highlights in beta.9

### Fixed

- **Trending Now navigation fixed:** tapping the Home Trending tile or Trending Now "See all" now opens a dedicated ranked **Trending Now** screen instead of jumping to Library. The screen shows the 20-track chart with Play all / Shuffle, per-track play, and loading/empty/error/offline states.
- **Search 403 regression fixed:** signed-out Search bootstraps a live music.youtube.com guest identity, sends an explicit browser User-Agent, keeps the guest visitor separate from the signed-in visitor, refreshes and retries once on HTTP 401/403, and falls back to the lightweight InnerTube client only if recovery fails.
- **Localized durations fixed:** dotted Indonesian durations (`3.33`) and localized `Lagu` rows no longer show as artist `Lagu` or duration `0:00`; unknown durations are hidden instead of displayed as zero.
- **Home/refresh and provider stability:** typed provider errors, provider-neutral 403 message, redacted failure logs.

### New

- **App-update notifications:** Android notification channel `app_updates`, Android 13+ notification permission prompt after onboarding, WorkManager periodic background update check (15-minute minimum, network-constrained, immediate check on permission grant), per-release-tag dedupe, and tap-to-open update dialog. Foreground update checks also publish the same notification.
- **Production updater hardening:** canonical `AerooMusic-<tag>.apk` only, package/version/non-downgrade/signer verification, content-length checks, and beta.8 migration guidance when a production-signed release is detected.

### Also included from beta.8

- Upgraded Now Playing with ambient cover palettes, swipe-down dismiss, lyric preview, and next-track preview.
- Word-synced lyrics with translation toggle.
- 9:16 Share Poster editor.
- Home Quick Access tiles (Liked, Recent, Trending, For You).
- Backup export/import (playlists, liked songs, recent history, safe preferences; downloaded audio excluded).
- Service-owned sleep timer persistence.

## Verification

- **Unit tests:** 104 tests across 17 suites, 0 failures. Includes `UpdateNotificationPolicyTest` (5), `UpdateRepositoryParsingTest` (8), `UpdateSecurityTest` (17), `SearchDurationParsingTest` (4), `AnonymousWebConfigTest` (3), `BackupCodecTest` (11), `AutoQueueEngineTest` (11), and `CoreLogicTest` (7).
- **Build:** signed production beta.9 release (`-PaerooReleaseLine=beta9`, `versionCode 9`) builds cleanly. APK is 24,075,450 bytes, package `com.aeroomusic.app`, `versionCode 9`, `versionName 0.1.0`, non-debuggable, v2 signature verified with production certificate SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`.
- **Emulator QA (Android 13 x86_64):** clean install completed onboarding; notification permission prompt shown; channel `app_updates` created; WorkManager update job scheduled; both Trending entry points opened the new Trending screen with 20 ranked tracks and Play all/Shuffle; Search returned results without 403; no app fatal exception in logcat.
- **Live update QA:** with the GitHub release published, the beta.8 QA build checks GitHub Releases, detects beta.9, verifies the canonical asset, and posts the update notification; tapping it opens the in-app update dialog. Details in `docs/KNOWN_ISSUES.md` and `CHANGELOG.md`.

## Notes

- This is a pre-release beta. Back up your data before switching from beta.8. Downloaded audio is not part of the backup.
- Update notifications are delivered by WorkManager polling (Android's minimum periodic interval is 15 minutes) plus foreground checks; they are near-real-time, not instant server push. True instant push would require FCM/backend infrastructure.
- The repository hosts release assets and docs; application source code is not published.
