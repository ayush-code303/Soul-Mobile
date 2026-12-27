# Building Soul Mobile APKs via GitHub Actions

Because Android Studio is not installed locally, **Soul Mobile** will build every APK in the cloud using **GitHub Actions** (`ubuntu-latest`). After each push or manual trigger, you can download the installable `arm64-v8a` APK directly from the workflow run's **Artifacts** (or **Releases** on tagged versions).

---

## Planned Workflow Overview (`.github/workflows/build-apk.yml`)

The workflow will be based on the best parts of both source repositories:
- From `buddy-android-main/.github/workflows/build.yml`: JDK 21, Gradle caching, NDK `27.2.12479018` build for `proot`/`talloc`/`libandroid-shmem`, and optional base64 keystore signing.
- From `dsh-Go-main/.github/workflows/release-apk.yml`: Flutter setup, `arm64-v8a` APK packaging, and SHA-256 checksum generation.

### Workflow Steps

1. **Checkout repository** (with `submodules: true` for `third_party/proot` and `third_party/libandroid-shmem`).
2. **Setup Java (Temurin 21)** & **Gradle cache**.
3. **Setup Flutter** (pinned to match `app/pubspec.yaml` Dart SDK).
4. **Install Android NDK `27.2.12479018`** and build native helper libraries (`native/build.sh`).
5. **Decode optional signing keystore** from GitHub repository secrets (if absent, builds a debug-signed / unsigned APK suitable for immediate testing).
6. **Run checks** (`flutter analyze` / `flutter test` — fast verification before the heavier APK compile).
7. **Build `arm64-v8a` APK** (`flutter build apk --release --target-platform android-arm64`).
8. **Remove temporary keystore files** (`if: always()`).
9. **Generate `SHA256SUMS`** and **upload APK artifact** (`actions/upload-artifact`).
10. **Attach to GitHub Release** automatically when pushing a tag like `v0.1.0`.

---

## Optional Signing Secrets (For In-Place Updates)

Without these secrets, GitHub Actions can still build a **debug APK** that installs fine on your phone. To build a **signed release APK** that updates in place without uninstalling your chats/settings, add these repository secrets under **GitHub → Settings → Secrets and variables → Actions**:

| Secret Name | Purpose |
| --- | --- |
| `SOUL_KEYSTORE_BASE64` | Base64-encoded contents of your `.jks` release keystore |
| `SOUL_KEYSTORE_PASSWORD` | Password for the keystore |
| `SOUL_KEY_ALIAS` | Key alias (e.g. `soul`) |
| `SOUL_KEY_PASSWORD` | Password for the key (can match keystore password) |

> **Tip:** Never commit `.jks`, `key.properties`, or API keys to Git. Keep them exclusively in GitHub Secrets.

---

## How to Generate a Release Keystore (Later, One-Time)

When you're ready for signed release builds, you can generate a keystore with `keytool` (included with any JDK):

```bash
keytool -genkeypair -v -keystore soul-release.jks -alias soul -keyalg RSA -keysize 2048 -validity 10000
```

Then base64-encode it (PowerShell):

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("soul-release.jks")) | Set-Clipboard
```

Paste the clipboard value into the `SOUL_KEYSTORE_BASE64` GitHub Secret.

---

## How to Download & Install the Built APK

1. Open your **Soul-Mobile** repository on GitHub.
2. Go to the **Actions** tab and click the latest **Build APK** run.
3. Under **Artifacts**, download `soul-mobile-arm64-apk`.
4. Extract the `.apk` on your Android phone (Android 11+, 64-bit) and tap to install.
5. For Accessibility permission on a sideloaded APK: **App info → ⋮ → Allow restricted settings**, then enable **Soul** in Accessibility settings.
