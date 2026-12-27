# Building Soul Mobile APKs with GitHub Actions

Soul Mobile builds installable Android APKs directly in the cloud using **GitHub Actions** (`ubuntu-latest`) — no local Android Studio installation is required.

---

## How the Workflow Works (`.github/workflows/build-apk.yml`)

Triggers automatically on:
- Pushes to `main`
- Pull requests
- Tags matching `v*` (also attaches the APK to a GitHub Release)
- Manual trigger via **Actions → Build APK → Run workflow**

### Build Pipeline Steps

1. **Checkout source** (with submodules if present).
2. **Setup Java (Temurin 21)** and **Gradle cache**.
3. **Decode optional release signing keystore** from repository secrets (falls back to debug signing when secrets are absent).
4. **Build `arm64-v8a` APK** with Gradle / Flutter depending on the active module configuration.
5. **Clean up temporary keystore files** (`if: always()`).
6. **Generate `SHA256SUMS`** and upload the APK as a workflow artifact (`soul-mobile-arm64-apk`).
7. **Publish to GitHub Releases** automatically on `v*` tags.

---

## Optional Signing Secrets (For In-Place Updates)

Without these secrets, GitHub Actions builds a debug-signed APK you can install directly on your phone. To build a release-signed APK that updates in place without clearing app data, add these secrets under **Settings → Secrets and variables → Actions**:

| Secret Name | Description |
| --- | --- |
| `SOUL_KEYSTORE_BASE64` | Base64-encoded `.jks` release keystore |
| `SOUL_KEYSTORE_PASSWORD` | Keystore password |
| `SOUL_KEY_ALIAS` | Key alias (e.g., `soul`) |
| `SOUL_KEY_PASSWORD` | Key password (can match keystore password) |

Generate a keystore once on any machine with JDK installed:

```bash
keytool -genkeypair -v -keystore soul-release.jks -alias soul -keyalg RSA -keysize 2048 -validity 10000
```

Base64-encode it on Windows PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("soul-release.jks")) | Set-Clipboard
```

> **Security:** Never commit `.jks`, `.keystore`, `key.properties`, or API keys to Git.

---

## Downloading & Installing Your APK

### Auto-Download Latest Release (Recommended)
- Direct download URL: `https://github.com/ayush-code303/Soul-Mobile/releases/latest/download/soul-mobile.apk`
- Every `v*` git tag (e.g. `v0.2.0`) automatically attaches:
  - `soul-mobile.apk` *(fixed name for auto-downloaders)*
  - `soul-mobile-<tag>-arm64.apk` *(versioned archive)*
  - `SHA256SUMS`

### Actions Artifacts (Every Push)
1. Open the **Soul-Mobile** repository on GitHub.
2. Go to the **Actions** tab and open the latest **Build APK** run.
3. Under **Artifacts**, download `soul-mobile-arm64-apk`.
4. Extract and install the `.apk` on your Android device (Android 8.0+, `arm64-v8a`).
5. On Android 13+, to enable Accessibility for a sideloaded app: open **App info → ⋮ → Allow restricted settings**, then enable **Soul** in **Accessibility settings**.
