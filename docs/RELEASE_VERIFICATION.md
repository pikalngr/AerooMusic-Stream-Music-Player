# AerooMusic APK Verification Guide

Verify the file checksum and signing certificate before installing any AerooMusic
APK from GitHub Releases.

## Published releases (2026-12-30)

| Tag | Canonical asset | Size (bytes) | SHA-256 | Certificate SHA-256 |
| --- | --- | ---: | --- | --- |
| `v0.1.0-beta.9` (production) | `AerooMusic-v0.1.0-beta.9.apk` | 24,075,498 | `a251ebe4e1e8d974b12cc909d7529bfef23d0b11eb80d9283d41737a4b0fc20c` | `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173` |
| `v0.1.0-beta.8` (legacy bridge) | `AerooMusic-v0.1.0-beta.8.apk` | 23,860,629 | `f04b359299ebfb073c3d6ea25f2dd41cb4ed822d2d19e0c8aa2170101bac71ab` | `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09` |

- Release pages:
  `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/tag/v0.1.0-beta.9`
  and `.../releases/tag/v0.1.0-beta.8`.
- Canonical downloads:
  `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.9/AerooMusic-v0.1.0-beta.9.apk`
  and the equivalent `v0.1.0-beta.8` URL.
- Website mirror: `https://aeroomusic.kanaeldev.dpdns.org/` (download links use
  `downloads/AerooMusic-v0.1.0-beta.9.apk?v=20261230b` to bypass an older
  Cloudflare-cached copy of the previous beta.9 asset). Both GitHub and website
  downloads were re-hashed and matched on 2026-12-30. The beta.9 asset was
  republished at 24,075,498 bytes / `a251...fc20c`; the earlier 24,075,450-byte
  `27fe...2824` build is superseded and should not be used for new installs.

Note: on Android devices with developer verification active, installing any
sideloaded APK whose developer is not enrolled in Android Developer
Verification shows the system screen `Keamanan & Privasi Android — Tidak dapat
memverifikasi developer aplikasi` with `Tetap install` / `Tutup`. That is a
sideloading developer-verification warning, not a malware detection; tap
`Tetap install` after verifying the checksum and certificate above. Enrolling
`com.aeroomusic.app` and its production signing certificate in the Google
Android Developer Console is required to remove that OS warning permanently.

## 1. Verify SHA-256 checksum

Download the APK from the official release page:

`https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases`

Compare the file hash with the SHA-256 published in the release notes.

**Windows (PowerShell):**

```powershell
Get-FileHash -Algorithm SHA256 .\AerooMusic-<tag>.apk
```

**Linux:**

```bash
sha256sum AerooMusic-<tag>.apk
```

**macOS:**

```bash
shasum -a 256 AerooMusic-<tag>.apk
```

The output must match exactly (case-insensitive). If it does not match, delete
the file and download it again from the official release.

## 2. Verify the APK signature

**Android SDK `apksigner` (recommended):**

```powershell
& "D:\AI-Projects\A1\Farm\android-sdk\build-tools\36.0.0\apksigner.bat" verify --verbose --print-certs .\AerooMusic-<tag>.apk
```

Generic:

```bash
apksigner verify --verbose --print-certs AerooMusic-<tag>.apk
```

Generic `keytool` alternative:

```bash
keytool -printcert -jarfile AerooMusic-<tag>.apk
```

Expected certificate by release line:

- `v0.1.0-beta.1` through `v0.1.0-beta.8` (legacy migration line):
  - DN: `C=US, O=Android, CN=Android Debug`
  - SHA-256:
    `9c77b250266dee2ca46c89bc956c016d6c46e5ca637fc02cb64579ce8e905c09`
  - Beta.8 is a non-debuggable release bridge using this legacy key. It is not
    the long-term production identity.
- `v0.1.0-beta.9` and later (production line):
  - Must match the distinct production certificate fingerprint published in that
    release's notes and pinned in the app source:
    `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`
  - It must not be the legacy `CN=Android Debug` certificate above.
  - Fingerprint comparisons in the app normalize uppercase/lowercase hex and
    colon separators consistently, then require 64 valid hex characters.

Do not rely on the APK filename alone. Expect `Verified using v2` and/or v3
scheme true.

## 3. Verify package metadata

```bash
aapt2 dump badging AerooMusic-<tag>.apk
```

Check `package: name='com.aeroomusic.app'`, expected `versionCode` (beta.8 = 8,
beta.9 = 9), and `versionName='0.1.0'`. The release must not report
`application-debuggable`. Internal debug builds are not public artifacts.

## 4. Install or update

- Beta.1 through beta.7 can update directly to beta.8 in place; data stays.
- Beta.8 to beta.9 production requires backup export, uninstall, clean install,
  and import. See [BETA_INSTALL_GUIDE.md](BETA_INSTALL_GUIDE.md) and
  [SIGNING_MIGRATION.md](SIGNING_MIGRATION.md).

## 5. Signing and updater security

- No production keystore, private key, or password is stored in this repository.
  When signing properties and the referenced keystore are absent, Gradle emits
  an unsigned internal-only release APK. Never distribute unsigned artifacts.
- Gradle isolates signing identities by release line: default
  `-PaerooReleaseLine=beta8` builds `versionCode 8` and reads only local
  git-ignored `legacy-keystore.properties`; `-PaerooReleaseLine=beta9` builds
  `versionCode 9` and reads only local git-ignored `keystore.properties`.
  A missing identity file never falls back to the other key.
- Required properties: `storeFile`, `storePassword`, `keyAlias`, `keyPassword`.
  Keep both properties files and keystores out of version control; never commit
  or upload them.
- VersionCodes are never reused: beta.1-7 = 1-7, beta.8 = 8, beta.9 = 9.
- Beta.8 must use the legacy certificate above and build the release variant
  (`debuggable=false`).
- Beta.9 uses the distinct production keystore. Its public certificate SHA-256
  is pinned in `PINNED_PRODUCTION_SIGNER_SHA256` in
  `app/src/main/java/com/aeroomusic/app/update/UpdateSecurity.kt`.
- The updater normalizes fingerprints (case-insensitive, colon/whitespace
  tolerant, strict 64-hex validation). A beta.8 install that sees the pinned
  production-signed beta.9 refuses install and shows the backup -> uninstall ->
  install beta.9 -> import migration instructions.
- The in-app updater accepts only canonical `AerooMusic-<tag>.apk` release
  assets. Release builds never download `-debug.apk` fallback assets.
- Before offering or installing a downloaded APK, the updater verifies package
  name, release version, versionCode greater than installed, and signer
  certificate compatibility. Invalid files are deleted or rejected with a clear
  error.
- Release asset naming: canonical `AerooMusic-<tag>.apk` only for public
  releases. Legacy `AerooMusic-<tag>-debug.apk` assets may only be used by
  internal debug builds.
