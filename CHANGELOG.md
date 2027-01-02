# Changelog

All notable changes to **Soul Mobile** are documented here.
The visible version name restarts at **`v1.0`** for the public open-source & Orion Store launch while keeping Android `versionCode` strictly monotonic (`105`+) so updates continue seamlessly in place.

---

## [v1.3] — 2027-01-02

*Complete `app.soul.mobile` package separation & Watch UI removal (Android `versionCode 108`).*

- **Full package & namespace separation:** renamed Java package, Gradle `namespace`, shortcuts, `tools/` scripts, and `native/pty.c` JNI exports (`Java_app_soul_mobile_Pty_*`) from `app.buddy.assistant` to `app.soul.mobile` (544 files).
- **Removed Watch Buddy UI & startup:** removed Watch pairing section from **Other devices**, stopped counting Watch devices in **Tools** / **Other devices** summaries, stopped starting Bluetooth `WatchLink` on boot/check, and removed Watch-only Bluetooth/battery permission prompts.
- **Audit & string fixes:** fixed 3 wrong `~/.Soul/work` folder path descriptions in `strings.xml` back to `~/.buddy/work`, replaced `com.buddyapps.flappy` example in `SideloadTools.java` with `com.example.myapp`, and updated clipboard labels in **Other devices** to `Soul` / `Soul key`.
- **In-place upgrade:** signed with the same permanent RSA-4096 release key as `v1.0`–`v1.2`. Chats, settings, sign-ins, and Linux data stay intact; re-enable **Accessibility** / **Notification access** once after upgrading due to the new `app.soul.mobile` service class path.

---

## [v1.2] — 2026-12-31

*Stable Antigravity (`agy`) sign-in detection & token storage fix (Android `versionCode 107`).*

- **Fixed false "Something went wrong" after successful Antigravity sign-in:** passes `AGY_CLI_FORCE_FILE_TOKEN_STORAGE=1` to `agy login --no-browser`, `agy models`, `agy logout`, and `run_agy`.
- Added `agy login --status` fallback checks in `Account.java` (`AGY_CHECK`) and `linux/buddy-run` (`agy_signed()`).
- Recognizes `"Signed in as ..."` confirmation directly and avoids the premature 4s error timeout.
- Added debug-only pre-release tag support (`*-debug*`) in `.github/workflows/build-apk.yml` so testing builds never touch Stable releases.
- Signed with the same permanent RSA-4096 release key as `v1.0` and `v1.1` for seamless in-place updates.

---

## [v1.1] — 2026-12-31

*Antigravity (`agy`) sign-in fix (Android `versionCode 106`).*

- **Fixed Antigravity CLI sign-in failure** (`Error: authentication required. Run 'agy login' or 'agy' to log in, then retry`): switched `Account.startLogin()` from `agy -p 'Reply with just: ok'` (which `agy` 1.6.5+ rejects when unauthenticated) to the official `agy login --no-browser` flow (with automatic fallback for older `<1.5.28` binaries).
- Widened the Google OAuth URL matcher in `Account.java` to accept both `/o/oauth2/auth` and `/o/oauth2/v2/auth`.
- Updated Antigravity sign-out to call `agy logout` before clearing the saved token file.
- Signed with the same permanent RSA-4096 release key as `v1.0` so `v1.1` installs right over `v1.0` in place.

---

## [v1.0] — 2026-12-31

*Open-source launch & Orion Store release (Android `versionCode 105`).*

### Signing & Release Channels
- **Permanent in-place update signing:** Stable builds are now signed with a dedicated RSA-4096 release key stored in GitHub Actions Secrets (`SHA-256: 98:16:CC:B1:5E:64:EF:66:67:4D:FD:7A:06:A6:C0:23:12:AA:68:0C:B0:A6:1F:92:96:18:61:9B:18:3F:E1:32`). Future updates install directly over the app without uninstalling.
- **Separate Debug & Stable builds:**
  - **Stable (`Soul Mobile`, `app.soul.mobile`)** published on GitHub Releases (`v1.0`, marked Latest) for Orion Store and auto-updates.
  - **Debug (`Soul Debug`, `app.soul.mobile.debug`)** published as a separate pre-release (`v1.0-debug`) with an amber `DEV` badge icon, persistent debug keystore, separate shortcuts, and automatic update-nag suppression so Debug and Stable install **side by side**.
- **CI safety gates:** Tagged releases fail explicitly if release signing secrets are missing; both APKs are verified with `aapt2`, `apksigner`, package-ID assertions, and the 31-asset integrity check.

### Bug Fixes & Branding
- Fixed `HelperKeys` provider authority in `app/src/full/AndroidManifest.xml` (`app.buddy.assistant.helper` → `${applicationId}.helper`) so Background Mode matches `app.soul.mobile` and side-by-side Debug installs never collide.
- Added `app.soul.mobile.debug` to `Edition.OWN_APPS` so agents never interact with Soul Debug approval cards.
- Fixed Settings → About → **Privacy policy** dead link by adding [`docs/PRIVACY.md`](docs/PRIVACY.md).
- Updated `TerminalActivity` subtitle (`soul linux · alpine`), `SetupActivity` About footer (`Soul Mobile 1.0`), and web UI mock version.
- Fixed swapped Violet/Coral accent labels in `Theme.java` and updated `buddy.apk` / `Soul.apk` strings across all 20 locales to `soul-mobile.apk` (carried into `v1.0`).

### Documentation & Store Readiness
- Added `docs/store/icon-512.png` and refreshed `docs/images/soul-icon.png` with the flat full-bleed Soul orb icon.
- Rewrote `README.md`, `docs/ARCHITECTURE.md`, `docs/GITHUB_ACTIONS_APK.md`, and `docs/IMPLEMENTATION_PLAN.md` to accurately reflect the native Android Java + Gradle/AGP 9.4.1 + NDK + Alpine `proot` architecture.
- Added `docs/ORION_STORE.md`, `docs/PRIVACY.md`, `CONTRIBUTING.md`, `SECURITY.md`, and `CHANGELOG.md`.

---

## Pre-launch history (preserved)

Existing tags (`v0.2.0` through `v1.0.4`) remain published on GitHub Releases and are not deleted:

- **v1.0.4** — Flat adaptive Soul orb icon (no baked rounded square), circular header badge, subtle hairline borders across cards/banners/bottom nav pill, snappier `SplashActivity`, Theme accent label fix, and `soul-mobile.apk` localization fixes.
- **v1.0.3** — Fixed `DNS: transient error` inside `proot` (`Mirrors.java` IPv4+IPv6 DNS + `netd` `/etc/hosts` fallback + automatic retries), `Account.plainError()`, removed committed `__pycache__`, and cleaned 313 inflected branding strings.
- **v1.0.2** — Replaced flattened symlink placeholders with Gradle `Sync` tasks + real guides, fixed POSIX `sh` compatibility in `buddy-progress` and `buddy-update`, added 31-asset CI verification, and rebranded user-facing UI from Buddy to Soul.
- **v1.0.0 – v1.0.1** — Initial Soul Mobile arm64 builds.
- **v0.2.0** — First cloud-built APK release.
