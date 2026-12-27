<p align="center">
  <img src="docs/images/soul-banner.png" alt="Soul Mobile — Floating AI companion with on-screen control, background mode, and multi-provider agents" width="100%">
</p>

<p align="center">
  <a href="https://github.com/ayush-code303/Soul-Mobile/releases/latest"><img src="https://img.shields.io/github/v/release/ayush-code303/Soul-Mobile?style=for-the-badge&color=7C6CF6&label=release" alt="Latest release"></a>
  <a href="https://github.com/ayush-code303/Soul-Mobile/actions/workflows/build-apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/ayush-code303/Soul-Mobile/build-apk.yml?branch=main&style=for-the-badge&label=build" alt="Build APK status"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-38BDF8?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/ABI-arm64--v8a-0EA5E9?style=for-the-badge" alt="arm64-v8a">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-171A24?style=for-the-badge" alt="License: AGPL-3.0"></a>
</p>

<h1 align="center">Soul Mobile</h1>

<p align="center">
  <strong>An open-source Android AI mobile automation assistant with a reactive floating companion, Accessibility phone control, background execution, and multi-provider agents.</strong>
</p>

<p align="center">
  <a href="https://github.com/ayush-code303/Soul-Mobile/releases/latest/download/soul-mobile.apk"><img src="https://img.shields.io/badge/Download_APK-soul--mobile.apk-7C6CF6?style=for-the-badge&logo=android&logoColor=white" alt="Download Soul Mobile APK"></a>
  <a href="https://github.com/ayush-code303/Soul-Mobile/releases"><img src="https://img.shields.io/badge/All_Releases-GitHub-171A24?style=for-the-badge&logo=github&logoColor=white" alt="All Releases"></a>
</p>

<table align="center">
  <tr>
    <td align="center" width="50%">
      <img src="docs/images/soul-icon.png" alt="Soul Mobile App Icon" width="140"><br>
      <sub><b>Soul App Icon</b><br>Frosted obsidian orb with violet-cyan glow</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/images/soul-bubble.png" alt="Soul Floating Bubble Icon" width="140"><br>
      <sub><b>Floating Companion Bubble</b><br>Always-on overlay reacting to live agent state</sub>
    </td>
  </tr>
</table>

---

## Install on Android

1. Download the latest APK directly: **[soul-mobile.apk](https://github.com/ayush-code303/Soul-Mobile/releases/latest/download/soul-mobile.apk)** *(or check [All Releases](https://github.com/ayush-code303/Soul-Mobile/releases) / [Actions Artifacts](https://github.com/ayush-code303/Soul-Mobile/actions/workflows/build-apk.yml))*.
2. Install on a 64-bit Android 8.0+ (`arm64-v8a`) device.
3. On Android 13+, to enable Accessibility for a sideloaded APK: open **Settings → Setup & Controls → App Info → ⋮ → Allow restricted settings**, then enable **Soul** in **Accessibility**.

## Key Features

- **Conversational Agent Chat** — Clean mobile chat UI with collapsible tool-call steps, Emergency Stop, and explicit approval cards before sensitive actions (Send, Post, Buy, Delete).
- **Floating Bubble & Animated Companion** — Draggable edge-snapping floating bubble overlay (`SYSTEM_ALERT_WINDOW`) paired with multi-state animated sprites (`idle`, `thinking`, `working`, `needs_approval`, `happy`, `sleeping`, `error`).
- **Accessibility & On-Screen Control** — Native Android `AccessibilityService` to read visible UI trees, tap, type, scroll, and launch apps, protected by mandatory confirmation rules and secret-field protection.
- **Background Execution** — Persistent foreground service with live status notification, Stop action, and battery-optimization shortcuts so tasks stay alive across app switches.
- **Live OpenAI-Compatible & Local Models** — Built-in tool-calling agent client connecting OpenAI, DeepSeek, OpenRouter, Ollama, or LM Studio straight to Soul's local phone-control server.
- **Antigravity & CLI Runtime Adapters** — Includes embedded runtime scripts (`runtime/soul-agy`, prompts, and profile helpers) for CLI-based agent setups.
- **Local MCP Tool Server** — On-device `127.0.0.1` token-authenticated JSON-RPC MCP server exposing screen reading, gesture, app launch, and safety-gated automation tools.
- **Quick Routines & Cloud Builds** — One-tap routine prompts and automated GitHub Actions builds producing signed or debug-signed `arm64-v8a` APKs with `SHA256SUMS`.

## Documentation

- **[Architecture](docs/ARCHITECTURE.md)** — System layers, platform channel bridge, native runtime design, and security model.
- **[Implementation Plan](docs/IMPLEMENTATION_PLAN.md)** — Phased roadmap from foundation to full automation and release signing.
- **[GitHub Actions APK Build Guide](docs/GITHUB_ACTIONS_APK.md)** — How to build, sign, tag releases, and download APKs via GitHub Actions.

## Project Structure

```text
Soul-Mobile/
├── .github/workflows/     # Automated CI, APK build & GitHub Release workflow
├── docs/                  # Architecture, roadmap, build guides & brand images
├── app/                   # Android + Flutter application
│   ├── assets/            # Brand icons, floating bubble & animated companion sprites
│   ├── lib/               # UI, chat, companion animations, agent client, settings
│   └── android/           # Native Kotlin host, Accessibility, MCP, overlay & services
├── runtime/               # Embedded runner scripts & provider adapters
└── native/                # Native C/NDK helpers (proot, shmem, pty, stt)
```

## Security Model

- **Local-only tool server:** Phone control tools bind strictly to `127.0.0.1` with a per-install random Bearer token.
- **User-in-the-loop approvals:** Sensitive apps and actions (messages, payments, deletions, coordinate taps) require explicit approval before execution.
- **No credential entry:** Passwords, OTPs, and payment fields are automatically detected and handed back to the user.

## License & Notices

See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for applicable licensing terms and notices.
