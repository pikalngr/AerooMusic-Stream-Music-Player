# AerooMusic Beta - Install, Update, and Backup Guide

AerooMusic is distributed as an APK through GitHub Releases. It is not on Google
Play. Beta builds can break, and local data can be lost; export a backup before
uninstalling or switching signing keys.

## Requirements

- Android 8.0 (API 26) or newer.
- Internet connection for catalog, search, streaming, lyrics, and updates.
  Downloaded tracks can play offline.
- Free storage for downloads and the APK.
- Permission to install unknown apps for the browser or file manager you use to
  open the APK (Android 8+).

## 1. Verify the download

Before installing:

1. Read the release notes for the SHA-256 checksum and certificate fingerprint.
2. Follow [RELEASE_VERIFICATION.md](RELEASE_VERIFICATION.md) to check the APK
   checksum and signature.

Certificate expectation for the current release line:

- Production releases from `v0.1.0-beta.9` onward (including current
  `v0.1.0-beta.12`) use the production certificate with SHA-256
  `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`,
  pinned in the app source and published with the release. Never install a
  production-line APK whose certificate does not match this fingerprint.

Unsigned `app-release-unsigned.apk` files and internal test APKs are not public
builds.

Published release checksum:

- `v0.1.0-beta.12` (published 2026-12-30): 24,091,882 bytes, SHA-256
  `0a67819c37abfcccda309dc05232ffebf68fd3096d48c8ec74f8b7ca2e640c1a`,
  production certificate `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`.
  Downloaded update APKs from beta.12+ are saved to the phone's public
  `Download/` folder, so a downloaded update stays available after an uninstall.

## 2. Install on a phone

1. Download the APK from the official Releases page:
   `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases`
2. Open the downloaded APK.
3. If Android blocks installation, allow installs from that app in system
   settings, then return and tap Install.
4. If the **Keamanan & Privasi Android** screen says **"Tidak dapat
   memverifikasi developer aplikasi"** ("Cannot verify the app developer"),
   tap **Tetap install** — not **Tutup**. This is Android's standard sideload
   warning for an app outside Play Store whose developer is not yet enrolled
   in Android Developer Verification; it is not a virus detection. The beta.12
   APK is production-signed; compare the SHA-256 above if you want to verify
   the file. AerooMusic only requests Internet, network state, notifications,
   foreground media playback, wake lock, installer access for updates, and
   legacy Downloads write on Android 8–9; no contacts, SMS, location, camera,
   or microphone.
5. If prompted, allow notifications on Android 13+ so update alerts and
   playback notifications can be shown. Denying only suppresses OS notifications;
   in-app updates still work.

## 3. Install with ADB

```bash
adb install AerooMusic-v0.1.0-beta.12.apk
```

To update an existing production-signed build with the same key:

```bash
adb install -r AerooMusic-v0.1.0-beta.12.apk
```

## 4. Updating from older public betas

Builds signed with a different certificate cannot be installed over each other;
Android rejects them with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. This applies to
old debug-signed beta installs. To move to the production-signed beta.12 line
without losing local data:

1. If the old build has **Settings -> General -> Backup data -> Ekspor backup**,
   export the JSON backup to Downloads or cloud storage first. This file
   contains playlists, liked tracks, recent-play history, and safe preferences.
   Downloaded audio files and provider secrets are not included.
2. Uninstall the old build. Android removes its local data and downloaded audio
   because `allowBackup=false`; keep the backup JSON and re-download audio later.
3. Install the production-signed beta.12 APK.
4. Open **Settings -> General -> Backup data -> Impor backup** and choose the
   saved JSON. Import merges without deleting existing data, de-duplicates
   tracks, and restores portable preferences.
5. Re-download audio and reconfigure any provider settings you used.

Future production-signed releases reuse the same production key and higher
versionCodes, so they update in place with `adb install -r` or the in-app
updater.

## 5. In-app updates

When a newer GitHub pre-release is available, AerooMusic can check at launch or
from **Settings -> General -> Updates**. The updater downloads the canonical
release APK, copies it to the phone's public `Download/` folder as
`AerooMusic-<tag>.apk` so it survives uninstall, and verifies the app-private
copy before opening Android's installer and requesting install permission if
needed.

Release builds accept only `AerooMusic-<tag>.apk`. They never select or download
`-debug.apk` fallback assets. Before offering or opening the installer, the app
verifies package name, expected version, non-downgrade versionCode, and signing
certificate compatibility. The cached APK is re-verified immediately before the
installer opens. Clear messages are shown for a missing asset, corrupt APK,
package/version mismatch, downgrade, or certificate mismatch.

If a new release changes signing keys, the updater refuses to install it and
directs you to export a backup, uninstall, install the new APK, and import the
backup. The downloaded APK remains in the public `Download/` folder for that
manual install.

## 6. Troubleshooting

- **App not installed / update incompatible:** the old and new APKs have
  different signing keys or a lower versionCode. Export a backup first, then
  follow section 4.
- **Install blocked:** grant "Install unknown apps" to the app opening the APK.
- **Update says asset missing:** the selected release has no canonical
  `AerooMusic-<tag>.apk` asset. Retry later or download manually from Releases.
- **Backup import says schema/version not supported:** the file is corrupt, from
  another app, or from an unsupported future backup version. Existing app data
  is left untouched.
- **Playback or search fails:** check internet access; the music service can be
  rate-limited, return HTTP 403, time out, or change without notice.
- **Lyrics or translation unavailable:** lyrics sources and translation are
  third-party; check the connection and try the retry action.
- **Sleep timer did not fire after force-stop:** Android stops the app and its
  media service after a manual force-stop. The timer resumes when the app/service
  starts again; deadlines can be restored from local storage.

## More

- Verification: [RELEASE_VERIFICATION.md](RELEASE_VERIFICATION.md)
- Known issues: [KNOWN_ISSUES.md](KNOWN_ISSUES.md)
- Privacy policy: [../PRIVACY_POLICY.md](../PRIVACY_POLICY.md) - public copy:
  `https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/PRIVACY_POLICY.md`
- Bug reports: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/issues`
