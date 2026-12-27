<p align="center">
  <img src="docs/images/soul-banner.png" alt="Soul Mobile — Floating AI companion with on-screen control, background mode, and multi-provider agents" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-7C6CF6?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/ABI-arm64--v8a-38BDF8?style=for-the-badge" alt="arm64-v8a">
  <img src="https://img.shields.io/badge/CI-GitHub%20Actions-171A24?style=for-the-badge&logo=githubactions&logoColor=white" alt="GitHub Actions CI">
</p>

<h1 align="center">Soul Mobile</h1>

<p align="center">
  <strong>An open-source Android AI mobile automation assistant with a reactive floating companion, Accessibility phone control, background execution, and multi-provider agents.</strong>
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

## Key Features

- **Conversational Agent Chat** — Clean mobile chat UI with collapsible tool-call steps, message steering while the agent is working, and explicit approval cards before sensitive actions (Send, Post, Buy, Delete).
- **Floating Bubble & Animated Companion** — Interactive floating bubble overlay (`SYSTEM_ALERT_WINDOW`) paired with multi-state animated figures (`idle`, `thinking`, `working`, `needs_approval`, `happy`, `sleeping`, `error`).
- **Accessibility & On-Screen Control** — Native Android `AccessibilityService` to read on-screen UI trees, tap, type, scroll, and launch apps, protected by mandatory confirmation rules and an instant Stop control.
- **Background Execution** — Persistent foreground service with live status notification, OEM battery-optimization guidance, and optional background execution mode so tasks stay alive across app switches.
- **Antigravity & Multi-Provider AI** — Built to connect with Google Antigravity CLI, Claude Code, Codex, OpenCode, Grok, GitHub Copilot, Pi, local models (Ollama / LM Studio), and OpenAI-compatible HTTP APIs.
- **Local MCP Tool Server** — On-device `127.0.0.1` token-authenticated MCP server exposing structured screen reading, gesture, app launch, and safety-gated automation tools.
- **Voice & Routines** — On-device voice hooks, reusable automation routines, and quick-action commands.
- **Cloud APK Builds** — Automated GitHub Actions workflow compiles installable `arm64-v8a` APKs without requiring Android Studio locally.

## Documentation

- **[Architecture](docs/ARCHITECTURE.md)** — System layers, platform channel bridge, native runtime design, and security model.
- **[Implementation Plan](docs/IMPLEMENTATION_PLAN.md)** — Phased roadmap from foundation to full automation and release signing.
- **[GitHub Actions APK Build Guide](docs/GITHUB_ACTIONS_APK.md)** — How to build, sign, and download APKs via GitHub Actions.

## Project Structure

```text
Soul-Mobile/
├── .github/workflows/     # Automated CI & APK build workflows
├── docs/                  # Architecture, roadmap, build guides & brand images
├── app/                   # Android + Flutter application
│   ├── assets/            # Brand icons, floating bubble & animated companion sprites
│   ├── lib/               # UI, chat, companion animations, providers, settings
│   └── android/           # Native Kotlin/Java host, Accessibility, MCP, overlay & services
├── runtime/               # Embedded runner scripts & provider adapters
└── native/                # Native C/NDK helpers (proot, shmem, pty, stt)
```

## Security Model

- **Local-only tool server:** Phone control tools bind strictly to `127.0.0.1` with a per-install random token.
- **User-in-the-loop approvals:** Sensitive apps and actions (messages, payments, deletions) require explicit user approval before execution.
- **No credential entry:** Passwords, OTPs, and payment details are always handed back to the user.

## License & Notices

See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for applicable licensing terms and notices.
