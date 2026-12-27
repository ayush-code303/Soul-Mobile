# Soul Mobile — Architecture

This document describes the architecture, module boundaries, runtime bridge, and security model for **Soul Mobile**.

---

## 1. Design Principles

- **Clean UI / Engine separation:** Presentation, chat timelines, themes, and companion animations stay decoupled from Android Accessibility, foreground services, and CLI agent processes.
- **Local-first safety:** Phone automation runs exclusively over a local, token-authenticated `127.0.0.1` MCP server with app-level approval gates enforced natively on Android.
- **Multi-provider by design:** One normalized agent event stream supports CLI-based agents (including Google Antigravity CLI) as well as standard HTTP/OpenAI-compatible providers.
- **Cloud-first builds:** Every commit can produce an installable `arm64-v8a` APK via GitHub Actions without needing a local Android Studio setup.

---

## 2. System Overview

```mermaid
flowchart TD
    subgraph UI["Application UI Layer (Flutter / Dart)"]
        CHAT["Chat & Steering Timeline"]
        FIG["Animated Soul Figure & Companion"]
        SET["Settings: Accessibility, Background, Providers"]
        VOX["Voice UI & On-Device VAD"]
    end

    subgraph BRIDGE["Platform Channel Bridge"]
        C_AGENT["soul/agent — Start/Stop, Stream Events, Approvals"]
        C_PHONE["soul/phone — Accessibility Status, Rules, Actions"]
        C_BG["soul/background — Foreground Service, Battery Guides"]
        C_PET["soul/overlay — Floating Companion State & Mood"]
    end

    subgraph NATIVE["Native Android Host (Kotlin + Java)"]
        CORE["Core Service & Run Controller"]
        A11Y["Accessibility Service & Screen Overlay"]
        MCP["Local MCP Server (127.0.0.1 + Token)"]
        GATE["Safety & Approval Gate"]
        BG["Background Execution & Virtual Display"]
        FLOAT["Floating Companion Overlay Service"]
    end

    subgraph RUNTIME["Embedded Agent Runtime"]
        RUNNER["Agent Process Runner & Event Normalizer"]
        AGY["Antigravity CLI Adapter"]
        PROV["Additional CLI & OpenAI-Compatible Adapters"]
    end

    UI --> BRIDGE
    BRIDGE --> NATIVE
    CORE --> RUNTIME
    RUNTIME -->|"Localhost MCP"| MCP
    MCP --> GATE
    GATE --> A11Y
    CORE --> BG
    CORE --> FLOAT
```

---

## 3. Core Subsystems

| Subsystem | Responsibility | Key Interfaces |
| --- | --- | --- |
| **Chat & Timeline UI** | Displays streaming responses, collapsible tool calls, queued steering messages, and interactive approval cards | `soul/agent` |
| **Animated Companion** | Expressive animated figure reflecting agent state (`idle`, `thinking`, `working`, `needs_approval`, `done`, `error`) inside chat and as a floating overlay | `soul/overlay` |
| **Accessibility Engine** | Reads the active window tree, dispatches taps/swipes/text input, highlights guided steps, and stops immediately on user cancel | `soul/phone`, `AccessibilityService` |
| **Local MCP Server** | Exposes phone tools (screen snapshot, tap, type, scroll, launch app, wait) on `127.0.0.1` protected by a random per-install token | HTTP/JSON-RPC loopback |
| **Safety & Approval Gate** | Intercepts high-risk actions (send, post, buy, delete, system changes) and requires explicit user confirmation | Native approval prompt + chat card |
| **Background Execution** | Maintains persistent foreground notification, guides OEM battery exemptions, and supports optional hidden virtual display tasks | `soul/background` |
| **Provider Runtime** | Spawns and normalizes output from Antigravity CLI, other CLI agents, and HTTP/OpenAI-compatible providers | `soul/agent` event stream |
| **Voice Pipeline** | On-device VAD (`silero_vad`), speech-to-text, and optional text-to-speech playback | Local audio stream |

---

## 4. Platform & Build Configuration

| Setting | Target | Rationale |
| --- | --- | --- |
| **Application ID** | `app.soul.mobile` | Clean standalone Android identity |
| **Target ABI** | `arm64-v8a` | Covers modern 64-bit Android devices while keeping APK size lean |
| **Minimum SDK** | API 26 (Android 8.0+) | Modern notification channels, `java.nio.file`, and background service APIs |
| **Java / Kotlin** | JDK 17 / 21 | Standard Android Gradle & GitHub Actions runner compatibility |
| **Native Packaging** | `useLegacyPackaging = true` | Ensures bundled native executables (`proot`, helpers) extract cleanly to `nativeLibraryDir` |
| **NDK** | `27.2.12479018` | Reproducible native builds in CI |

---

## 5. Security Boundaries

1. **Loopback isolation:** The MCP tool server never binds to external interfaces (`0.0.0.0`); it accepts only authenticated localhost requests.
2. **Native enforcement:** Approval checks run in native Android code rather than relying solely on prompt instructions.
3. **Prompt-injection resilience:** On-screen content is treated as untrusted data; destructive or financial actions always pause for user review.
4. **Secret hygiene:** API keys, signing keystores, and auth tokens are never committed to the repository.
