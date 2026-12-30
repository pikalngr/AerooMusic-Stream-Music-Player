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

Certificate expectations:

- `v0.1.0-beta.1` through `v0.1.0-beta.8` use the legacy beta certificate:
  SHA-256 `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09`
  (`CN=Android Debug`). Beta.8 is a one-time migration bridge release, built
  with `debuggable=false`; it is not the long-term production identity.
- `v0.1.0-beta.9` and later use the distinct production certificate with
  SHA-256 `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`,
  pinned in the app source and published with the release. Never install a
  beta.9+ APK whose certificate does not match this production fingerprint.

Unsigned `app-release-unsigned.apk` files and internal test APKs are not public
builds.

Published release checksums (verified live on 2026-12-30):

- `v0.1.0-beta.9`: 24,075,498 bytes, SHA-256
  `a251ebe4e1e8d974b12cc909d7529bfef23d0b11eb80d9283d41737a4b0fc20c`,
  production certificate `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`.
  Downloaded update APKs from beta.9+ are saved to the phone's public
  `Download/` folder; if you are migrating from the legacy beta.8 build, download
  `AerooMusic-v0.1.0-beta.9.apk` to the phone first so it is available after
  uninstalling beta.8.
- `v0.1.0-beta.8` (legacy bridge): 23,860,629 bytes, SHA-256
  `f04b359299ebfb073c3d6ea25f2dd41cb4ed822d2d19e0c8aa2170101bac71ab`,
  legacy certificate `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09`.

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
   in Android Developer Verification; it is not a virus detection. The beta.9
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
adb install AerooMusic-v0.1.0-beta.9.apk
```

To update an existing production-signed build with the same key:

```bash
adb install -r AerooMusic-v0.1.0-beta.9.apk
```

For old beta.1-beta.7 devices, install the legacy-signed bridge first with
`adb install -r AerooMusic-v0.1.0-beta.8.apk`, then follow section 4.

## 4. Updating from older public betas

Public betas `v0.1.0-beta.1` through `v0.1.0-beta.7` are all signed with the same
legacy certificate as `v0.1.0-beta.8`. Beta.8 can update any of them in place and
keep local data, liked songs, playlists, history, and downloaded audio.

The full path from old betas to the production line:

1. Update to `v0.1.0-beta.8` (same legacy certificate). Data stays intact.
2. In beta.8 open **Settings -> General -> Backup data -> Ekspor backup** and
   save the JSON file somewhere outside the app (for example Downloads or cloud
   storage). This file contains playlists, liked tracks, recent-play history,
   and safe preferences. Downloaded audio files and provider secrets are not
   included.
3. Uninstall beta.8. Android removes its local data and downloaded audio because
   `allowBackup=false`; keep the backup JSON and re-download audio later if you
   want it.
4. Install the production-signed beta.9 APK.
5. Open **Settings -> General -> Backup data -> Impor backup** and choose the
   saved JSON. Import merges without deleting existing data, de-duplicates
   tracks, and restores portable preferences.
6. Re-download audio and sign in/configure any provider settings you used.

Android rejects a production-signed beta.9 installed directly over legacy-signed
beta.8 with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. That is expected. The beta.8
updater also refuses to install beta.9 and shows migration instructions. Do not
uninstall before exporting the backup.

Future production-signed releases reuse the same production key and higher
versionCodes, so they update in place with `adb install -r` or the in-app
updater.

## 5. In-app updates

When a newer GitHub pre-release is available, AerooMusic can check at launch or
from **Settings -> General -> Updates**. The updater downloads the canonical
release APK into app-private storage and opens Android's installer, requesting
install permission if needed.

Release builds accept only `AerooMusic-<tag>.apk`. They never select or download
`-debug.apk` fallback assets. Before offering or opening the installer, the app
verifies package name, expected version, non-downgrade versionCode, and signing
certificate compatibility. The cached APK is re-verified immediately before the
installer opens. Clear messages are shown for a missing asset, corrupt APK,
package/version mismatch, downgrade, or certificate mismatch.

If a new release changes signing keys, the updater refuses to install it and
directs you to export a backup, uninstall, install the new APK, and import the
backup.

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
- **Playback or search fails:** check internet access; YouTube Music access is
  unofficial and can be rate-limited, return HTTP 403, or change without notice.
- **Lyrics or translation unavailable:** lyrics sources are third-party and
  translation needs a working connection; try the retry action.
- **Sleep timer did not fire after force-stop:** Android stops the app and its
  media service after a manual force-stop. The timer resumes when the app/service
  starts again; deadlines can be restored from local storage.

## More

- Signing and migration plan: [SIGNING_MIGRATION.md](SIGNING_MIGRATION.md)
- Verification: [RELEASE_VERIFICATION.md](RELEASE_VERIFICATION.md)
- Known issues: [KNOWN_ISSUES.md](KNOWN_ISSUES.md)
- Privacy policy: [../PRIVACY_POLICY.md](../PRIVACY_POLICY.md) - public copy:
  `https://raw.githubusercontent.com/pikalngr/AerooMusic-Stream-Music-Player/main/PRIVACY_POLICY.md`
- Bug reports: `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/issues`
