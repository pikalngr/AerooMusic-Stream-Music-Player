# AerooMusic APK Verification Guide

Verify the file checksum and signing certificate before installing any AerooMusic
APK from GitHub Releases.

## Published release (2026-12-30)

| Tag | Canonical asset | Size (bytes) | SHA-256 | Certificate SHA-256 |
| --- | --- | ---: | --- | --- |
| `v0.1.0-beta.12` (production, current) | `AerooMusic-v0.1.0-beta.12.apk` | 24,091,882 | `0a67819c37abfcccda309dc05232ffebf68fd3096d48c8ec74f8b7ca2e640c1a` | `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173` |
| `v0.1.0-beta.11` (production, superseded) | `AerooMusic-v0.1.0-beta.11.apk` | 24,091,882 | `bc7ea04c14d7c978240712dc8c8aad5baded966578679e1a32ae8be82d0cf480` | `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173` |
| `v0.1.0-beta.10` (production, superseded) | `AerooMusic-v0.1.0-beta.10.apk` | 24,075,498 | `d241662e6c3c13e0c2ab64abf5a5bd32b77bb973436e260d161c1299bc01b2bd` | `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173` |

- Release page:
  `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/tag/v0.1.0-beta.12`
- Canonical download:
  `https://github.com/pikalngr/AerooMusic-Stream-Music-Player/releases/download/v0.1.0-beta.12/AerooMusic-v0.1.0-beta.12.apk`
- Website mirror: `https://aeroomusic.kanaeldev.dpdns.org/` (download links use
  `downloads/AerooMusic-v0.1.0-beta.12.apk?v=20261230f` to bypass older
  Cloudflare-cached copies). GitHub and website downloads were re-hashed and
  matched on 2026-12-30. The current beta.12 asset supersedes beta.11;
  always use the hash above for new installs.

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

Expected certificate for `v0.1.0-beta.9` onward, including beta.12 (production line):

- Must match the production certificate fingerprint published in that release's
  notes and pinned in the app source:
  `215b7f6843a8207c173a22e9c90c26d65ab7168a6de68e6c317b938f1d4fd173`
- It must not be the legacy `CN=Android Debug` certificate.
- Fingerprint comparisons in the app normalize uppercase/lowercase hex and
  colon separators consistently, then require 64 valid hex characters.

Do not rely on the APK filename alone. Expect `Verified using v2` and/or v3
scheme true.

## 3. Verify package metadata

```bash
aapt2 dump badging AerooMusic-<tag>.apk
```

Check `package: name='com.aeroomusic.app'`, expected `versionCode` (beta.12 = 12),
and `versionName='0.1.0'`. The release must not report
`application-debuggable`. Internal debug builds are not public artifacts.

## 4. Install or update

- Beta.10/beta.11 to beta.12 (and later production-signed releases) updates in place; data stays.
  The beta.11 → beta.12 update was verified live on the Android 13 emulator with `adb install -r`.
- Moving from an old debug-signed build to production-signed beta.12 requires
  backup export (if available in the old build), uninstall, clean install, and
  import. See [BETA_INSTALL_GUIDE.md](BETA_INSTALL_GUIDE.md).

## 5. Signing and updater security

- No production keystore, private key, or password is stored in this repository.
  When signing properties and the referenced keystore are absent, Gradle emits
  an unsigned internal-only release APK. Never distribute unsigned artifacts.
- `-PaerooReleaseLine=beta9` builds `versionCode 12` and reads only local
  git-ignored `keystore.properties`. A missing identity file never produces a
  debug-signed public release.
- Required properties: `storeFile`, `storePassword`, `keyAlias`, `keyPassword`.
  Keep both properties files and keystores out of version control; never commit
  or upload them.
- VersionCodes are never reused: beta.1-7 = 1-7, beta.9 = 9, beta.10 = 10, beta.11 = 11, beta.12 = 12.
- The production certificate SHA-256 is pinned in
  `PINNED_PRODUCTION_SIGNER_SHA256` in
  `app/src/main/java/com/aeroomusic/app/update/UpdateSecurity.kt`.
- The updater normalizes fingerprints (case-insensitive, colon/whitespace
  tolerant, strict 64-hex validation). Signer mismatch fails closed and shows
  backup -> uninstall -> install -> import guidance.
- The in-app updater accepts only canonical `AerooMusic-<tag>.apk` release
  assets. Release builds never download `-debug.apk` fallback assets.
- Before offering or installing a downloaded APK, the updater verifies package
  name, release version, versionCode greater than installed, and signer
  certificate compatibility. Invalid files are deleted or rejected with a clear
  error.
- Completed update downloads are copied to public `Download/AerooMusic-<tag>.apk`
  before verification so the file survives uninstall for manual migration.
