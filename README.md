<p align="center">
  <img src="docs/images/soul-banner.png" alt="Soul Mobile — Floating AI assistant with on-screen control, browser sign-in, local models, and multi-provider agents" width="100%">
</p>

<p align="center">
  <a href="https://github.com/ayush-code303/Soul-Mobile/releases/latest"><img src="https://img.shields.io/github/v/release/ayush-code303/Soul-Mobile?style=for-the-badge&color=7C6CF6&label=stable" alt="Latest stable release"></a>
  <a href="https://github.com/ayush-code303/Soul-Mobile/actions/workflows/build-apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/ayush-code303/Soul-Mobile/build-apk.yml?branch=main&style=for-the-badge&label=build" alt="Build APK status"></a>
  <img src="https://img.shields.io/badge/Android-11%2B-38BDF8?style=for-the-badge&logo=android&logoColor=white" alt="Android 11+">
  <img src="https://img.shields.io/badge/ABI-arm64--v8a-0EA5E9?style=for-the-badge" alt="arm64-v8a">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-171A24?style=for-the-badge" alt="License: Apache-2.0"></a>
</p>

<h1 align="center">Soul Mobile</h1>

<p align="center">
  <strong>Open-source floating AI assistant and on-device automation workspace for Android — with Accessibility phone control, embedded Alpine Linux agents, local offline models, voice, routines, and zero ads or tracking.</strong>
</p>

<p align="center">
  <a href="https://github.com/ayush-code303/Soul-Mobile/releases/latest/download/soul-mobile.apk"><img src="https://img.shields.io/badge/Download_Stable-soul--mobile.apk-7C6CF6?style=for-the-badge&logo=android&logoColor=white" alt="Download Soul Mobile Stable APK"></a>
  <a href="https://github.com/ayush-code303/Soul-Mobile/releases"><img src="https://img.shields.io/badge/Releases_%26_Debug-GitHub-171A24?style=for-the-badge&logo=github&logoColor=white" alt="All Releases"></a>
</p>

<table align="center">
  <tr>
    <td align="center" width="33%">
      <img src="docs/images/soul-icon.png" alt="Soul Mobile App Icon" width="112"><br>
      <sub><b>Adaptive Orb Icon</b><br>Full-bleed flat orb for any launcher</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/soul-bubble.png" alt="Soul Floating Bubble" width="112"><br>
      <sub><b>Floating Bubble</b><br>Mood-reactive overlay & mini-chat</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/soul-onboarding.png" alt="Soul Launch & Welcome Art" width="112"><br>
      <sub><b>Guided Setup</b><br>Fast animated splash & onboarding</sub>
    </td>
  </tr>
</table>

<p align="center">
  <img src="docs/images/soul-tutorial.png" alt="How Soul works: Chat, Floating Control, and Approval Shield" width="90%"><br>
  <sub>Ask in plain language, watch Soul operate your apps, and approve sensitive actions before anything is sent, posted, bought, or deleted.</sub>
</p>

---

## Downloads (Stable vs Debug)

Soul Mobile publishes **two separate Android builds** that can be installed **side by side** on the same phone:

| Build | App Name | Package ID | Purpose | Download |
| --- | --- | --- | --- | --- |
| **Stable** *(Store)* | **Soul Mobile** | `app.soul.mobile` | Production release for everyday use, **Orion Store**, and auto-updates | [soul-mobile.apk](https://github.com/ayush-code303/Soul-Mobile/releases/latest/download/soul-mobile.apk) |
| **Debug** *(Dev)* | **Soul Debug** *(amber `DEV` icon)* | `app.soul.mobile.debug` | Testing changes without touching Stable chats or settings | [Pre-releases (`v*-debug`)](https://github.com/ayush-code303/Soul-Mobile/releases) / [Actions Artifacts](https://github.com/ayush-code303/Soul-Mobile/actions/workflows/build-apk.yml) |

> **In-place updates:** Starting with **`v1.0`**, every Stable release is signed with the same permanent RSA-4096 certificate (`SHA-256: 98:16:CC:B1:5E:64:EF:66:67:4D:FD:7A:06:A6:C0:23:12:AA:68:0C:B0:A6:1F:92:96:18:61:9B:18:3F:E1:32`) and uses a strictly increasing `versionCode` (`105`+). Updates install right over the previous version with no uninstall required. *(If you previously installed an older pre-launch build `v0.2.0`–`v1.0.4`, uninstall once to move to the permanent `v1.0` signing key.)*

---

## Install on Android

1. Download **[soul-mobile.apk](https://github.com/ayush-code303/Soul-Mobile/releases/latest/download/soul-mobile.apk)** *(or install via Orion Store once listed — see [Orion Store Guide](docs/ORION_STORE.md))*.
2. Install on a **64-bit Android 11+ (`arm64-v8a`)** phone.
3. Open **Soul Mobile** and follow the setup guide:
   - Pick your AI agent (or start free with **OpenCode** / an on-phone **Local model**).
   - Optionally enable **Accessibility** *(on Android 13+, open **App info → ⋮ → Allow restricted settings** if the switch is greyed out)*.
   - Sign in through your browser (Claude, ChatGPT, Google Antigravity, Grok, GitHub Copilot) — Soul handles the callback automatically.

---

## Features

| Feature | Details |
| --- | --- |
| **Safe on-screen control** | Reads the UI tree, taps, types, scrolls, and launches apps over a token-authenticated `127.0.0.1` MCP server — no PC or root required. |
| **Mandatory approval gates** | Pauses for **Approve / Change / Deny** before sending, posting, buying, or deleting. |
| **Embedded Alpine Linux runtime** | Runs CLI agents (`proot` + `talloc` + `libandroid-shmem`) directly on-device with built-in terminal tabs, file browser, and DNS fallback. |
| **Multi-provider agents** | Supports **Claude Code**, **Codex**, **OpenCode**, **Google Antigravity CLI**, **Grok Build**, **GitHub Copilot CLI**, **Pi**, **Mistral Vibe**, **Muse Code**, and **Hermes**. |
| **Local offline models** | Download **Gemma 4**, **Qwen3.5**, or **Qwen4** via the bundled engine, or connect to **Ollama**, **LM Studio**, or `llama.cpp` on your network. |
| **Background mode & browser** | Execute tasks on a hidden virtual display via Wireless debugging or in the built-in background browser. |
| **Voice, teams & routines** | Dictation, spoken replies, multi-agent team chats, scheduled tasks, notification rules, and **Check & Integrity** diagnostics. |
| **Minimal, calm UI** | Clean circular badges, subtle hairline card borders, compact floating bottom nav pill, dark/light/AMOLED themes, and 6 accent colors. |

---

## Documentation

- **[User Guide](docs/GUIDE.md)** — Using Soul Mobile, permissions, agents, and troubleshooting.
- **[Architecture](docs/ARCHITECTURE.md)** — Native Java/NDK architecture, source sets, and security boundaries.
- **[GitHub Actions APK Build Guide](docs/GITHUB_ACTIONS_APK.md)** — Dual Stable/Debug CI builds, signing secrets, and releases.
- **[Orion Store Submission Guide](docs/ORION_STORE.md)** — Requirements checklist, store icon, and metadata fields.
- **[Privacy Policy](docs/PRIVACY.md)** — Local-only storage, network destinations, and permission explanations.
- **[Implementation Plan](docs/IMPLEMENTATION_PLAN.md)** — Completed milestones and roadmap.
- **[Changelog](CHANGELOG.md)** · **[Contributing](CONTRIBUTING.md)** · **[Security Policy](SECURITY.md)**

---

## Project Structure

```text
Soul-Mobile/
├── .github/workflows/     # Dual Stable + Debug NDK/Gradle build & Release pipeline
├── app/                   # Native Android Java app (main, full, github, fdroid, debug)
├── native/                # C/NDK sources (proot, talloc, shmem, pty, stt, clshim)
├── linux/                 # Embedded Alpine Linux runners & agent prompts
├── third_party/           # Upstream native components & license texts
├── tools/                 # Edition matrix, engine builder, strings & integrity tests
└── docs/                  # Guides, architecture, privacy, Orion Store assets & images
```

---

## Security & Privacy

- **Zero ads or telemetry:** no analytics SDKs, no ads, no Soul Mobile servers, `android:allowBackup="false"`.
- **Loopback-only MCP server:** binds strictly to `127.0.0.1` with a random per-install secret token.
- **Own-app isolation:** neither `app.soul.mobile` nor `app.soul.mobile.debug` can ever tap its own approval cards.
- **No credential entry:** passwords, OTP codes, and payment details are always handed back to the user.

---

## License & Notices

Licensed under the [Apache License 2.0](LICENSE). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and [third_party/README.md](third_party/README.md) for upstream attributions (including `buddy-android`, `proot` GPL-2.0, `talloc` LGPL-3.0, `libandroid-shmem` BSD-3-Clause, `jlatexmath`, `sherpa-onnx`, and Geist fonts).
