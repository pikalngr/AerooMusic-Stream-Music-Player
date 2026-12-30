# AerooMusic Beta v0.1.0-beta.8 — Migration Bridge

AerooMusic `v0.1.0-beta.8` is the legacy-signed migration bridge (`versionName 0.1.0`, `versionCode 8`) for users on beta.1–beta.7. It is a pre-release, not the final production identity.

## Download

- Asset: `AerooMusic-v0.1.0-beta.8.apk` (release build, `debuggable=false`, signed with the legacy beta.1–7 certificate)
- Size: `23860629` bytes
- SHA-256: `f04b359299ebfb073c3d6ea25f2dd41cb4ed822d2d19e0c8aa2170101bac71ab`
- Signing certificate SHA-256: `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09`
- Verify with `docs/RELEASE_VERIFICATION.md` before installing.

## Migration path — read first

1. **From beta.1–beta.7:** install beta.8 directly over the existing app. It uses the same legacy certificate, so Android updates in place and keeps playlists, liked songs, history, downloads, and settings.
2. **Before moving to beta.9:** open **Settings -> General -> Backup data -> Ekspor backup** in beta.8 and save the JSON file outside the app. The backup contains playlists, liked songs, recent history, and safe preferences. **Downloaded audio is not included in the backup.**
3. Uninstall beta.8, install production-signed **beta.9** (`AerooMusic-v0.1.0-beta.9.apk`), then use **Impor backup** in Settings. Re-download audio afterward.
4. Beta.8 cannot install beta.9 in place because the signing key changes. Later production-signed builds reuse the production key and update in place.

## Included in beta.8

- **Now Playing upgrade:** per-track ambient cover palette, animated glows, swipe-down dismiss, lyric preview row, next-track preview, and poster share entry.
- **Word-synced lyrics:** karaoke active-line sweep, auto-scroll, tap-to-seek, source attribution, and Indonesian/English translation toggle.
- **Share Poster editor:** 9:16 1080x1920 PNG export with Focus/Card/Minimal layouts and Gradient/Cover/Solid backgrounds.
- **Home Quick Access:** tiles for Liked, Recent, Trending, and For You personalization.
- **Backup export/import:** versioned JSON backup for playlists, liked tracks, recent history, and safe preferences with validation, dedupe, and merge preservation.
- **Updater security:** release builds accept only canonical `AerooMusic-<tag>.apk` assets, never `-debug.apk`; package, version, non-downgrade, and signer certificate are verified before install.
- **Stabilization:** typed provider errors, provider-neutral 403 message, redacted failure logs, service-owned sleep timer persistence.

This beta.8 bridge candidate predates the later Search 403/duration fixes, the Trending Now navigation fix, and app-update notifications; those are included in production-signed beta.9.

## Verification

- Builds: signed legacy beta.8 release (`-PaerooReleaseLine=beta8`, `versionCode 8`) and signed production beta.9 release (`-PaerooReleaseLine=beta9`, `versionCode 9`) both assemble; beta.8 is non-debuggable, package `com.aeroomusic.app`, v2 signature verified with legacy signer `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09`.
- Emulator (Android 13 x86_64): beta.7 updated in place with legacy beta.8; `firstInstallTime` unchanged, preferences/download index/audio byte-identical, app launched without fatal exception.
- Emulator migration e2e: direct beta.8 -> production beta.9 install rejected with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`; SAF backup export, uninstall, beta.9 install, and SAF import restored identical preferences, liked tracks, recent tracks, and playlists (only export timestamp differed). Downloaded audio was excluded as documented.
- JVM unit tests at bridge build time: 99 tests across 16 suites, 0 failures.
- Not verified for beta.8: duration/Search 403 fixes, Trending navigation, and update notifications (all shipped in beta.9).
