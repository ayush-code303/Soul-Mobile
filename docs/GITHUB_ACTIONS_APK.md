# Building Soul Mobile APKs with GitHub Actions

Soul Mobile builds **both Stable and Debug** `arm64-v8a` APKs automatically in the cloud via **GitHub Actions** (`ubuntu-latest`, `.github/workflows/build-apk.yml`).

---

## Triggers

- Push to `main` (builds both APKs as downloadable workflow artifacts)
- Pull requests (verification build)
- Tag push matching `v*` (builds both APKs, verifies signatures and assets, and publishes **Stable** to `vX.Y` and **Debug** to `vX.Y-debug` prerelease)
- Manual run via **Actions → Build APK → Run workflow**

---

## Build Outputs (Stable vs Debug)

| Channel | Gradle Task | Package ID | Artifact Name | Release Destination |
| --- | --- | --- | --- | --- |
| **Stable** *(Store)* | `assembleGithubRelease` | `app.soul.mobile` | `soul-mobile-stable-arm64-apk` | `v<tag>` (**Latest**, clean for Orion Store) |
| **Debug** *(Dev)* | `assembleGithubDebug` | `app.soul.mobile.debug` | `soul-mobile-debug-arm64-apk` | `v<tag>-debug` (**Pre-release**, installs side by side) |

### Verification Gates in CI

1. Compiles native libraries (`proot`, `talloc`, `libandroid-shmem`, `pty`, `stt`, `clshim`) and the on-phone local model engine (`Qwen4 / Vulkan`) with NDK `27.2.12479018`.
2. **Enforces release signing** on tagged/published releases (`SOUL_KEYSTORE_BASE64` must be present — prevents ever shipping an ephemeral-key APK that breaks in-place updates).
3. Verifies APK badging, signing certificate (`apksigner verify --print-certs`), and confirms exact package IDs (`app.soul.mobile` vs `app.soul.mobile.debug`).
4. Verifies all **31 required embedded assets** (`assets/linux/*`, `assets/linux-edition/GUIDE.md`, `assets/third_party/*`) are present, non-truncated, and free of leaked test files.
5. Generates `SHA256SUMS` separately for `dist-stable/` and `dist-debug/`.

---

## Signing Secrets (Configured for In-Place Updates)

Stored encrypted under **Settings → Secrets and variables → Actions**:

| Secret Name | Purpose |
| --- | --- |
| `SOUL_KEYSTORE_BASE64` | Permanent RSA-4096 Stable release keystore (`soul-release.jks`) |
| `SOUL_KEYSTORE_PASSWORD` | Stable keystore password |
| `SOUL_KEY_ALIAS` | Stable key alias (`soul`) |
| `SOUL_KEY_PASSWORD` | Stable key password |
| `SOUL_DEBUG_KEYSTORE_BASE64` | Persistent RSA-2048 Debug keystore (`soul-debug.jks`) |

> **Never commit `.jks`, `.keystore`, or password files to Git.**

Public certificate fingerprints:
- **Stable (`app.soul.mobile`):** `98:16:CC:B1:5E:64:EF:66:67:4D:FD:7A:06:A6:C0:23:12:AA:68:0C:B0:A6:1F:92:96:18:61:9B:18:3F:E1:32`
- **Debug (`app.soul.mobile.debug`):** `A2:4C:22:7E:66:9D:28:02:5B:56:D7:7B:00:E5:2D:C4:8F:39:71:F3:6B:A0:C8:20:18:9B:0D:07:BF:F3:05:20`

---

## Release Naming & Auto-Downloaders

- Stable fixed download URL (Orion Store & built-in updater):
  `https://github.com/ayush-code303/Soul-Mobile/releases/latest/download/soul-mobile.apk`
- Stable versioned archive: `soul-mobile-<tag>-arm64.apk`
- Debug fixed download URL: `soul-mobile-debug.apk` (attached only to `<tag>-debug` prereleases)
- Debug versioned archive: `soul-mobile-<tag>-debug-arm64.apk`
