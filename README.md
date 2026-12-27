# Soul Mobile (Soul)

> **Status:** Planning Phase — Architecture, integration roadmap, and CI APK build plan complete. Implementation has not started yet.

**Soul** is a unified Android AI mobile automation assistant combining the strengths of two open-source agent repositories:

- **[Buddy Android](../buddy-android-main)** *(Apache-2.0)* — Native Android Java agent runtime with embedded Alpine Linux (`proot`), local MCP phone-control server (`127.0.0.1`), multi-provider CLI runners (**Antigravity CLI**, Claude Code, Codex, OpenCode, Grok Build, GitHub Copilot CLI, Pi, Mistral Vibe, Muse Code, Hermes), Background Mode (hidden virtual display via Wireless debugging), Teams, Routines, Voice, and local on-device models.
- **[DSH Go](../dsh-Go-main)** *(AGPL-3.0)* — Cross-platform Flutter/Kotlin assistant client featuring **animated companion figures/pets** (floating home-screen overlay + Live2D Companion Room), polished chat UI with collapsible tool steps, OEM-aware Background Running guides, Shizuku/ADB + Accessibility phone control, custom themes, Voice/VAD (`sherpa_onnx` + `silero_vad`), Plugin Market, and remote host control.

## Planned Core Capabilities

| Capability | Source Reuse | Notes |
| --- | --- | --- |
| **Chat & Steering UI** | DSH Go (`app/lib/`) + Buddy (`ChatActivity`, `ChatCards`) | Collapsible tool-call steps, queued messages, approval cards before sensitive actions (Send / Pay / Delete) |
| **Animated Soul Figure / Pets** | DSH Go (`app/lib/pets/`, `app/android/.../pet/`, `app/lib/companion/`) | Reactive animated character (idle, thinking, working, needs-approval, sleeping) inside chat and as a floating home-screen overlay |
| **Accessibility & On-Screen Control** | Buddy (`Screen.java`, `ScreenLayer.java`, `McpLocal.java`) + DSH Go (`phone/`) | Read screen, tap, type, scroll, open apps, guided "Show me how" overlay, and mandatory approval gates for sensitive apps |
| **Background Running** | Buddy (`BackgroundMode.java`, `CoreService.java`) + DSH Go (`CompanionAlwaysOnService.kt`) | Hidden virtual display (Wireless debugging / Shizuku), persistent foreground service, OEM battery optimization shortcuts |
| **Antigravity & Multi-Provider AI** | Buddy (`linux/buddy-agy`, `linux/buddy-run`, `Providers.java`) + DSH Go providers | Support Google Antigravity CLI, Claude Code, Codex, OpenCode, Grok, Copilot, Pi, Ollama/LM Studio, and OpenAI-compatible APIs |
| **Voice & Live Interaction** | DSH Go (`sherpa_onnx`, `silero_vad.onnx`, `voice/`) + Buddy (`Voice.java`) | On-device VAD, dictation, spoken replies |
| **Teams, Routines & MCP** | Buddy (`Team.java`, `McpServer.java`, `DueTasks.java`) + DSH Go (`plugins/`) | Multi-agent workflows, reusable task routines, custom MCP server management |
| **Cloud APK Builds (No Android Studio)** | GitHub Actions workflow | Automated `arm64-v8a` APK builds with optional release signing via repository secrets |

## Documentation

- **[Architecture & Repository Analysis](docs/ARCHITECTURE.md)** — Deep dive into both source codebases, recommended merge strategy, component mapping, SDK reconciliation, and licensing notes.
- **[Implementation Plan](docs/IMPLEMENTATION_PLAN.md)** — Phased execution roadmap with concrete migration steps, risks, and verification criteria.
- **[GitHub Actions APK Build Guide](docs/GITHUB_ACTIONS_APK.md)** — How Soul Mobile builds APKs entirely in the cloud without Android Studio, including signing secrets and release flow.

## Repository Layout (Target)

```text
Soul-Mobile/
├── .github/workflows/     # Automated CI & APK build workflows
├── docs/                  # Architecture, integration plan, and build guides
├── app/                   # Unified Flutter/Android UI (adapted from DSH Go)
│   └── android/           # Native Kotlin/Java host combining Buddy + DSH Go services
├── runtime/               # Embedded Linux (proot), buddy-run, buddy-agy, MCP bridge
├── native/                # C/NDK sources (proot, talloc, libandroid-shmem, pty helper)
└── third_party/           # Upstream native submodules and license notices
```

## License Notice

This project combines code from:

- **buddy-android** — Licensed under **Apache-2.0**.
- **dsh-go** — Licensed under **AGPL-3.0**.

Because `dsh-go` is AGPL-3.0, the combined **Soul Mobile** application must comply with **AGPL-3.0** obligations (disclosing source code for the combined work and any network-accessible modifications). All third-party notices and upstream attributions will be preserved during integration.
