# Orion Store Submission Guide

Checklist and metadata prepared for submitting **Soul Mobile** to **[Orion Store](https://github.com/RookieEnough/Orion-Store)** (catalog: [RookieEnough/Orion-Data](https://github.com/RookieEnough/Orion-Data)).

---

## Submission Rules Verified Against Orion-Data & Orion-Store

1. **Submit from inside the Orion Store app** — open Orion Store → **About → Submit app** and submit without manually editing the generated JSON issue (manual edits are rejected by maintainers).
2. **Real app screenshots are required** — submissions without screenshots are closed until screenshots are provided.
3. **Standalone app icon URL** — must be a direct HTTPS PNG link (not the generic GitHub logo). Ready at:
   `https://raw.githubusercontent.com/ayush-code303/Soul-Mobile/main/docs/store/icon-512.png`
4. **Clean public GitHub Releases** — Orion Store indexes GitHub Releases and picks the APK matching `releaseKeyword`.
   - **Stable** release (`v1.0`, marked **Latest**) contains **only** stable APKs (`soul-mobile.apk` and `soul-mobile-v1.0-arm64.apk`) + `SHA256SUMS`.
   - **Debug** build (`v1.0-debug`, marked **Pre-release**) is kept separate so Orion Store never picks a debug APK.
5. **Open-source license & transparency** — `LICENSE` (Apache-2.0), `THIRD_PARTY_NOTICES.md` (with upstream `buddy-android` and native library attributions), `docs/PRIVACY.md`, `SECURITY.md`, and `CONTRIBUTING.md` are all included.
6. **Persistent signing certificate** — all future Stable releases are signed with the same RSA-4096 release key stored in GitHub Actions Secrets so in-place updates work through Orion Store and Android without uninstalling.
   - Stable SHA-256 fingerprint: `98:16:CC:B1:5E:64:EF:66:67:4D:FD:7A:06:A6:C0:23:12:AA:68:0C:B0:A6:1F:92:96:18:61:9B:18:3F:E1:32`
7. **No AI co-author trailers** in commits (matches Orion Store ecosystem conventions).

---

## Fields to Enter in Orion Store (`About → Submit app`)

| Field | Value |
| --- | --- |
| **Name** | `Soul Mobile` |
| **ID** | `soul-mobile` |
| **Package Name** | `app.soul.mobile` |
| **Author** | `ayush-code303` |
| **Category** | `Productivity` *(or `Tools` / `Development`)* |
| **Platform** | `Android` |
| **Repo URL** | `https://github.com/ayush-code303/Soul-Mobile` |
| **GitHub Repo** | `ayush-code303/Soul-Mobile` |
| **Release Keyword** | `soul-mobile` |
| **Icon URL** | `https://raw.githubusercontent.com/ayush-code303/Soul-Mobile/main/docs/store/icon-512.png` |
| **Description** | `Open-source floating AI assistant and on-device automation workspace for Android. Run multi-provider CLI agents (Claude, Codex, OpenCode, Antigravity, Copilot, Grok, Hermes) or local offline models inside an embedded Alpine Linux environment, with Accessibility phone control, approval cards, voice, routines, and zero ads or tracking.` |

---

## Before Submitting: Capture 3–5 Real Screenshots

Take 3–5 clean screenshots of **Soul Mobile v1.0** on an Android phone and upload them via the in-app **Submit app** form (or commit them to `docs/store/screenshots/` first and link the raw URLs):

1. Chats home screen (showing clean minimal UI and floating nav pill)
2. Active chat with streaming reply or approval card
3. Floating Soul bubble overlay in action
4. Embedded Linux terminal or Agents settings page
5. Settings / Appearance page

> Do not submit placeholder or heavily edited marketing graphics in place of real screenshots — Orion Store maintainers review every submission manually.

---

## Post-Approval Notes

- Orion Data rebuilds its catalog **every 6 hours** and after every approval batch.
- Keep `BuildInfo.VERSION_CODE` strictly increasing on every future release tag (`105`, `106`, …) and keep signing with the same `SOUL_KEYSTORE_*` GitHub Secrets.
- Never publish debug APKs into the non-prerelease `v*` tag — `.github/workflows/build-apk.yml` automatically separates Stable (`vX.Y`) and Debug (`vX.Y-debug` prerelease).
