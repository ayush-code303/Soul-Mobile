# Contributing to Soul Mobile

Thanks for helping improve **Soul Mobile**!

## Development Setup

Soul Mobile is a native Android **Java** application built with **Gradle (AGP 9.4.1)**, **Java 21**, and **Android NDK `27.2.12479018`** targeting `arm64-v8a` (Android 11+, `minSdk 30`, `compileSdk 36`).

### Fetch pinned native sources

```bash
git clone --depth 1 --branch v5.1.107.102 https://github.com/termux/proot.git third_party/proot
git clone --depth 1 --branch v0.7 https://github.com/termux/libandroid-shmem.git third_party/libandroid-shmem
```

### Build native libraries & engine

```bash
ANDROID_NDK_HOME="$ANDROID_HOME/ndk/27.2.12479018" native/build.sh
ANDROID_NDK_HOME="$ANDROID_HOME/ndk/27.2.12479018" tools/engine_for_gradle.sh
```

### Build APKs

```bash
./gradlew assembleGithubDebug      # Soul Debug (app.soul.mobile.debug) — installs beside Stable
./gradlew assembleGithubRelease    # Soul Mobile Stable (app.soul.mobile)
```

Use **Debug** builds for local testing and experimentation so your **Stable** data stays untouched.

## Checks Before Opening a PR

```bash
python3 tools/strings_check.py github
python3 tools/strings_check.py fdroid
python3 tools/strings_check.py play
```

Also ensure:
- All modified XML files parse cleanly with no UTF-8 BOM.
- Inline `<script>` changes in `app/src/main/assets/web/index.html` pass `node --check`.
- Never commit keystores (`.jks`, `.keystore`), passwords, API tokens, or `__pycache__/` files.
- Never lower `VERSION_CODE` in `app/src/main/java/app/buddy/assistant/BuildInfo.java`.
- Keep changes focused and preserve existing internal identifiers (`app.buddy.assistant`, `~/.buddy`, `buddy-run`, `ssh buddy`).
- **No AI co-author trailers** in commit messages.

## Bug Reports & Feature Requests

Open an issue on [GitHub Issues](https://github.com/ayush-code303/Soul-Mobile/issues) with:
- Android version & phone model
- Build channel (`Stable` or `Debug`) and version (from **Settings → About**)
- Steps to reproduce or diagnostic output from **Settings → About → Check & Integrity**

## License

By contributing, you agree that your contributions are licensed under the [Apache License 2.0](LICENSE).
