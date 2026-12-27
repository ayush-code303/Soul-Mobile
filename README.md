<p align="center">
  <img src="docs/images/soul-banner.png" alt="Soul Mobile — Floating AI assistant with on-screen control, browser sign-in, local models, and multi-provider agents" width="100%">
</p>

<p align="center">
  <a href="https://github.com/ayush-code303/Soul-Mobile/releases/latest"><img src="https://img.shields.io/github/v/release/ayush-code303/Soul-Mobile?style=for-the-badge&color=7C6CF6&label=release" alt="Latest release"></a>
  <a href="https://github.com/ayush-code303/Soul-Mobile/actions/workflows/build-apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/ayush-code303/Soul-Mobile/build-apk.yml?branch=main&style=for-the-badge&label=build" alt="Build APK status"></a>
  <img src="https://img.shields.io/badge/Android-11%2B-38BDF8?style=for-the-badge&logo=android&logoColor=white" alt="Android 11+">
  <img src="https://img.shields.io/badge/ABI-arm64--v8a-0EA5E9?style=for-the-badge" alt="arm64-v8a">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-171A24?style=for-the-badge" alt="License: Apache-2.0"></a>
</p>

<h1 align="center">Soul Mobile</h1>

<p align="center">
  <strong>A floating AI chat bubble and full on-device mobile automation assistant for Android — with browser sign-in, Accessibility control, background mode, local offline models, voice, teams, and routines.</strong>
</p>

<p align="center">
  <a href="https://github.com/ayush-code303/Soul-Mobile/releases/latest/download/soul-mobile.apk"><img src="https://img.shields.io/badge/Download_APK-soul--mobile.apk-7C6CF6?style=for-the-badge&logo=android&logoColor=white" alt="Download Soul Mobile APK"></a>
  <a href="https://github.com/ayush-code303/Soul-Mobile/releases"><img src="https://img.shields.io/badge/All_Releases-GitHub-171A24?style=for-the-badge&logo=github&logoColor=white" alt="All Releases"></a>
</p>

<table align="center">
  <tr>
    <td align="center" width="33%">
      <img src="docs/images/soul-icon.png" alt="Soul Mobile App Icon" width="120"><br>
      <sub><b>App Icon</b><br>Frosted obsidian Soul orb</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/soul-bubble.png" alt="Soul Floating Bubble" width="120"><br>
      <sub><b>Floating Bubble</b><br>Mood-reactive glass spirit overlay</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/soul-onboarding.png" alt="Soul Launch & Welcome Art" width="120"><br>
      <sub><b>Splash & Welcome</b><br>Animated launch orb & setup guide</sub>
    </td>
  </tr>
</table>

<p align="center">
  <img src="docs/images/soul-tutorial.png" alt="How Soul works: Chat, Floating Control, and Approval Shield" width="90%"><br>
  <sub>Guided onboarding & tutorial: ask in plain language, watch Soul operate your apps, and approve sensitive actions before anything is sent, posted, bought, or deleted.</sub>
</p>

---

## Install on Android

1. Download the latest APK: **[soul-mobile.apk](https://github.com/ayush-code303/Soul-Mobile/releases/latest/download/soul-mobile.apk)** *(or check [All Releases](https://github.com/ayush-code303/Soul-Mobile/releases) / [Actions Artifacts](https://github.com/ayush-code303/Soul-Mobile/actions/workflows/build-apk.yml))*.
2. Install on a **64-bit Android 11+ (`arm64-v8a`)** phone.
3. Open **Soul Mobile** — the animated launch screen takes you directly into the step-by-step **Setup Guide**:
   - Pick your AI agent (or start free with **OpenCode** / a **Local model**).
   - Enable **Accessibility** (on Android 13+, tap **App info → ⋮ → Allow restricted settings** if the switch is greyed out).
   - Sign in right in your browser (Claude, ChatGPT, Google Antigravity, Grok, GitHub Copilot) — Soul picks up the callback automatically.
   - Run your first task!

## What Soul Mobile Can Do

| Feature | Details |
| --- | --- |
| **Uses your apps safely** | Reads the screen, taps, types, scrolls, and opens apps over a local `127.0.0.1` MCP tool server — no PC, no root required. |
| **Asks before sensitive actions** | Mandatory **Approve / Change / Deny** cards before anything is sent, posted, bought, or deleted. |
| **Animated Splash & Floating Bubble** | Glowing orb launch screen, mood-reactive glass floating bubble (`idle`, `thinking`, `paused`, `active`, `alert`), and expandable inline mini-chat panel. |
| **Browser Sign-In & Auto-Connections** | Supports **Claude Code**, **Codex**, **OpenCode** (free models, no account), **Google Antigravity CLI**, **Grok Build**, **GitHub Copilot CLI**, **Pi**, **Mistral Vibe**, **Muse Code**, and **Hermes**. |
| **Local Offline Models & Servers** | Download **Gemma 4**, **Qwen3.5**, or **Qwen4 35B-A3B** directly on-phone via the built-in engine, or connect to **Ollama**, **LM Studio**, or **llama.cpp** on your PC. |
| **Background Mode & Browser** | Run tasks on a hidden virtual display via Wireless debugging (or in the built-in background browser) while keeping your foreground screen free. |
| **Teams, Routines & Voice** | Coordinate multiple agents in one chat, save reusable task routines, talk via voice with spoken replies, and inspect/diagnose everything in **Check & Integrity**. |
| **Self-Updating Cloud Builds** | GitHub Actions builds the native NDK libs (`proot`, `talloc`, `libandroid-shmem`, `pty`, `stt`, `clshim`, engine) and publishes `soul-mobile.apk` to GitHub Releases. |

## Documentation

- **[Architecture](docs/ARCHITECTURE.md)** — Runtime architecture, platform boundaries, and security model.
- **[Implementation Plan](docs/IMPLEMENTATION_PLAN.md)** — Roadmap and module checklist.
- **[GitHub Actions APK Build Guide](docs/GITHUB_ACTIONS_APK.md)** — Cloud APK compilation, signing secrets, and auto-download releases.

## Project Structure

```text
Soul-Mobile/
├── .github/workflows/     # Native NDK + Gradle APK build & Release workflow
├── app/                   # Android application (full agent UI, bubble, onboarding, engine)
├── native/                # C/NDK sources (proot, talloc, shmem, pty, stt, clshim)
├── linux/                 # Embedded Alpine Linux agent runners (including Antigravity)
├── third_party/           # Upstream native components & license texts
├── tools/                 # Edition matrix, engine builder, checks & build scripts
└── docs/                  # Brand artwork, architecture, roadmap & CI build guides
```

## Security Model

- **Local-only MCP server:** Phone tools listen strictly on `127.0.0.1` with a random per-install secret token.
- **Native approval gates:** Messaging, shopping, and financial actions pause for user confirmation before tapping Send, Pay, or Delete.
- **No password entry:** Passwords, OTP codes, and payment details are always handed back to the user.

## License & Notices

Licensed under [Apache-2.0](LICENSE). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and [third_party/README.md](third_party/README.md) for bundled component licenses and upstream source attributions (including `proot` GPL-2.0, `talloc` LGPL-3.0, `libandroid-shmem` BSD-3-Clause, `jlatexmath`, and Geist fonts).
