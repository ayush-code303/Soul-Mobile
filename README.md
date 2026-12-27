# Soul Mobile

**Soul** is an open-source Android AI mobile automation assistant with an expressive animated companion, on-screen Accessibility control, background execution, and multi-provider agent support.

> **Status:** Early Development (Phase 1) — Project foundation, architecture, and cloud APK build pipeline in progress.

## Key Features

- **Conversational Agent Chat** — Clean mobile chat UI with collapsible tool-call steps, message steering while the agent is working, and explicit approval cards before sensitive actions (Send, Post, Buy, Delete).
- **Animated Soul Figure & Floating Overlay** — Reactive companion character that visually reflects agent states (`idle`, `thinking`, `working`, `needs_approval`, `sleeping`) both inside the app and as a floating overlay across Android.
- **Accessibility & On-Screen Control** — Native Android `AccessibilityService` to read on-screen UI trees, tap, type, scroll, and launch apps, protected by mandatory confirmation rules and an instant Stop control.
- **Background Execution** — Persistent foreground service, OEM battery-optimization guidance, and optional hidden virtual display mode so tasks keep running without taking over your screen.
- **Antigravity & Multi-Provider AI** — Designed to run with Google Antigravity CLI, Claude Code, Codex, OpenCode, Grok, GitHub Copilot, Pi, local models (Ollama / LM Studio), and OpenAI-compatible APIs.
- **Voice & Hands-Free Mode** — On-device voice activity detection (VAD), dictation, and optional spoken replies.
- **Teams, Routines & MCP** — Local `127.0.0.1` MCP tool server (token-protected), reusable task routines, and multi-agent team workflows.
- **Cloud APK Builds** — Automated GitHub Actions workflow compiles installable `arm64-v8a` APKs without requiring Android Studio locally.

## Documentation

- **[Architecture](docs/ARCHITECTURE.md)** — System layers, platform channel bridge, native runtime design, and security model.
- **[Implementation Plan](docs/IMPLEMENTATION_PLAN.md)** — Phased roadmap from initial skeleton and CI builds to full automation and release signing.
- **[GitHub Actions APK Build Guide](docs/GITHUB_ACTIONS_APK.md)** — How to build, sign, and download APKs via GitHub Actions.

## Project Structure

```text
Soul-Mobile/
├── .github/workflows/     # Automated CI & APK build workflows
├── docs/                  # Architecture, roadmap, and build documentation
├── app/                   # Android/Flutter application source
│   ├── lib/               # UI, chat, animated companion, settings, state
│   └── android/           # Native Kotlin/Java host, Accessibility, MCP, services
├── runtime/               # Embedded Linux runner scripts & provider bridges
├── native/                # Native C/NDK sources (proot, shmem, pty helpers)
└── third_party/           # Upstream native dependencies and notices
```

## Security Model

- **Local-only tool server:** Phone control tools bind strictly to `127.0.0.1` with a per-install random token.
- **User-in-the-loop approvals:** Sensitive apps and actions (messages, payments, deletions) require explicit user approval before execution.
- **No credential entry:** Passwords, OTPs, and payment details are always handed back to the user.

## License

See [LICENSE](LICENSE) and third-party notices in the repository for licensing terms.
