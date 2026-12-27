# Soul Mobile — Architecture & Source Repository Analysis

This document analyzes both source repositories (`buddy-android-main` and `dsh-Go-main`) and defines how **Soul Mobile** merges them cleanly without rewriting core capabilities from scratch.

---

## 1. Source Repository Comparison

| Dimension | `buddy-android-main` (Buddy) | `dsh-Go-main` (DSH Go) |
| --- | --- | --- |
| **Primary Stack** | Native Android **Java** (335+ `.java` files) + embedded Alpine Linux (`proot`) | **Flutter / Dart** (`^3.13.4`) + **Kotlin** Android host + Ubuntu `proot` runtime |
| **License** | Apache-2.0 (+ GPL-2.0 `proot`, LGPL-3.0 `talloc`, BSD-3 `libandroid-shmem`) | AGPL-3.0 |
| **Android Build** | Gradle Kotlin DSL, AGP `9.4.1`, `compileSdk = 36`, `targetSdk = 36`, Java 1.8 (JDK 21 in CI), NDK `27.2.12479018` | Flutter Gradle Plugin, `compileSdk = flutter.compileSdkVersion`, `minSdk = 26`, `targetSdk = 28` (Termux-style for rootfs exec), Java 17 |
| **AI Providers / Agents** | **Antigravity CLI (`linux/buddy-agy`)**, Claude Code, Codex, OpenCode, Grok Build, Copilot CLI, Pi, Mistral Vibe, Muse Code, Hermes, Ollama/LM Studio, llama.cpp local models | DeepSeek Harness (`0.3.0-rc.2`), DeepSeek API, any OpenAI-compatible third-party provider |
| **Phone Control** | Native `AccessibilityService` (`Screen.java`, `ScreenLayer.java`), local MCP server on `127.0.0.1` (`McpLocal.java`, `McpServer.java`), mandatory approval gates (`Approvals.java`, `ScreenApprovalActivity.java`) | Accessibility + Shizuku/ADB (`app/lib/phone/`, `app/android/.../phone/`), confirmation modes |
| **Background Mode** | Hidden virtual display via Wireless debugging (`BackgroundMode.java`), foreground core service (`CoreService.java`) | Persistent foreground service (`CompanionAlwaysOnService.kt`), OEM battery optimization guides, optional silent-audio / location keep-alive |
| **Animated Companion / UI** | Floating chat bubble, Material UI, themeable native chat views | Animated pets (**Deepy**, **Whale Girl**), floating home-screen pet overlay (`pet/`), Live2D Companion Room (`companion/`), custom themes, adaptive tablet layouts |
| **Voice & Speech** | Cloud dictation + `Voice.java`, `VoiceBar.java`, `VoiceWaves.java`, `EndOfSpeech.java` | On-device `sherpa_onnx` + `silero_vad.onnx` + `smart-turn-v3.2-cpu.onnx` |
| **Extras** | Teams (`Team.java`), Routines (`DueTasks.java`), Browser automation (`Browser.java`), Wear OS watch app, SSH, Tailscale remote control | Plugin Market, Connectors & MCP UI, Tavern, Workshop, E2E encrypted replay share links |

---

## 2. Recommended Merge Strategy

Because Buddy is pure **Android Java** and DSH Go is **Flutter + Android Kotlin**, there are two possible merge paths:

| Option | Approach | Pros | Cons |
| --- | --- | --- | --- |
| **Option A (Recommended)** | **DSH Go Flutter Shell + Buddy Java/Linux Engine** — Use DSH Go's Flutter app as the UI/presentation shell (chat, animated Soul figure/pets, companion room, settings, voice) and integrate Buddy's Java services, Accessibility/MCP server, `proot` Linux runtime, and multi-provider runners (`buddy-run`, `buddy-agy`, etc.) into the Android host module behind Flutter MethodChannels/EventChannels. | Reuses DSH Go's best-in-class animated pets & modern chat UI **and** Buddy's superior multi-provider agent engine (including **Antigravity CLI**), local MCP phone tools, Background Mode, and Teams. | Requires bridging Flutter ↔ Buddy Java services and reconciling Android Gradle / `targetSdk` settings. |
| **Option B** | **Buddy Native Java Shell + Imported Pet/Animation Assets** — Keep Buddy's pure Java Gradle project and re-implement DSH Go's floating pet overlay, Companion Room, and modern UI in Java/XML. | Simpler single-language Gradle build, smaller APK size, no Flutter toolchain needed in CI. | Loses direct reuse of DSH Go's Dart UI, Riverpod state, Live2D Companion Room, and Flutter theme system; much more manual UI rewrite work. |

**Decision for Soul Mobile:** Plan around **Option A** — **Flutter UI Shell (DSH Go) + Unified Native Android Agent Core (Buddy + DSH Go Kotlin services)** — while keeping the architecture modular so native Android phone-control and agent execution remain completely decoupled from the UI layer.

---

## 3. Target System Architecture

```mermaid
flowchart TD
    subgraph UI["Soul Flutter UI Layer (from DSH Go)"]
        CHAT["Chat & Steering Timeline"]
        ANIM["Animated Soul Figure / Pets (In-App + Overlay)"]
        SETTINGS["Settings: Accessibility, Background, Providers"]
        VOICE["Voice UI & On-Device VAD (sherpa_onnx)"]
    end

    subgraph BRIDGE["Platform Channel Bridge (Flutter ↔ Android)"]
        MC_AGENT["soul/agent — Start/Stop, Stream Events, Approvals"]
        MC_PHONE["soul/phone — Accessibility Status, Permissions, Overlay"]
        MC_BG["soul/background — Virtual Display, Battery Guides, Keep-Alive"]
        MC_PET["soul/pet — Floating Overlay State & Mood Sync"]
    end

    subgraph NATIVE["Unified Android Host (Kotlin + Buddy Java)"]
        CORE["CoreService + RunControl (from Buddy)"]
        A11Y["Screen.java + ScreenLayer.java (AccessibilityService)"]
        MCP["McpLocal.java / McpServer.java (127.0.0.1 + token)"]
        BG["BackgroundMode.java + CompanionAlwaysOnService.kt"]
        APPROVAL["Approvals.java / Safety Gate"]
        OVERLAY["Floating Pet & Bubble Service (DSH Go pet/ + Buddy bubble)"]
    end

    subgraph RUNTIME["Embedded Linux Runtime (proot)"]
        RUN["buddy-run (Agent Output Normalizer)"]
        AGY["buddy-agy (Antigravity CLI)"]
        OTHERS["claude · codex · opencode · grok · copilot · pi · hermes"]
        DSH["Optional DSH Harness / OpenAI-Compatible Bridge"]
    end

    UI --> BRIDGE
    BRIDGE --> NATIVE
    CORE --> RUNTIME
    RUNTIME -->|"Localhost MCP (127.0.0.1)"| MCP
    MCP --> APPROVAL
    APPROVAL --> A11Y
    CORE --> BG
    CORE --> OVERLAY
```

---

## 4. Key Component Reuse Map

| Soul Module | Reused Files / Folders | Origin |
| --- | --- | --- |
| **Chat, Theme, L10n, Adaptive Layout** | `app/lib/ui/`, `app/lib/state/`, `app/lib/themes/`, `app/lib/l10n/` | `dsh-Go-main` |
| **Animated Soul Figure & Floating Pet** | `app/lib/pets/`, `app/assets/pets/`, `app/lib/companion/`, `app/android/.../pet/` | `dsh-Go-main` |
| **Phone Control UI & Shizuku Bridge** | `app/lib/phone/`, `app/android/.../phone/` | `dsh-Go-main` |
| **Accessibility Service & Action Guard** | `Screen.java`, `ScreenLayer.java`, `ScreenCall.java`, `ScreenTurn.java`, `Approvals.java`, `ApprovalOrder.java` | `buddy-android-main` |
| **Local MCP Server (Phone Tools)** | `McpLocal.java`, `McpServer.java`, `McpServers.java`, `McpStdio.java` | `buddy-android-main` |
| **Background Mode (Virtual Display)** | `BackgroundMode.java`, `CoreService.java`, `CoreNotice.java` + `CompanionAlwaysOnService.kt` | Both |
| **Antigravity & Multi-Provider Runners** | `linux/buddy-agy`, `linux/buddy-run`, `linux/buddy-copilot`, `linux/buddy-hermes`, `linux/buddy-vibe`, `Providers.java`, `Connections.java` | `buddy-android-main` |
| **Teams & Routines** | `Team.java`, `TeamEffort.java`, `TeamUi.java`, `DueTasks.java`, `Auto.java`, `AutoPlan.java` | `buddy-android-main` |
| **Voice & VAD** | `app/android/app/src/main/assets/speech/` (`silero_vad.onnx`, `smart-turn-v3.2-cpu.onnx`), `app/lib/voice/` + `Voice.java` | Both |
| **Native `proot` & PTY Layer** | `native/build.sh`, `native/pty.c`, `native/talloc-config.h`, `third_party/` | `buddy-android-main` |

---

## 5. Critical Technical Reconciliations

1. **`targetSdk` Conflict (`28` vs `36`)**
   - `dsh-Go` targets API **28** deliberately so Android 10+ W^X restrictions don't block executing binaries inside the extracted `rootfs`.
   - `buddy-android` targets API **36** and executes `proot` / helpers extracted from `jniLibs` using `useLegacyPackaging = true`.
   - **Resolution:** Start by unifying on Buddy's **`useLegacyPackaging = true`** model with `minSdk = 26` and verify all `proot` / CLI binaries execute cleanly under the chosen `targetSdk` (prefer `targetSdk = 34–36` if all binaries run through `proot` / `jniLibs`, otherwise temporarily keep `28` for sideloaded testing and document the trade-off).
2. **Java Version Alignment**
   - Buddy uses Java 8 source compatibility (built with JDK 21 in CI); DSH Go uses Java 17.
   - **Resolution:** Standardize the Android Gradle build on **JDK 17 or 21** with `sourceCompatibility = JavaVersion.VERSION_17` and `targetCompatibility = JavaVersion.VERSION_17`.
3. **NDK & Native Libraries**
   - Buddy pins **NDK `27.2.12479018`** for `proot`, `talloc`, `libandroid-shmem`, and `pty`.
   - DSH Go ships `libonnxruntime.so` (via `sherpa_onnx` 1.13.4) and uses `pickFirsts += "**/libonnxruntime.so"`.
   - **Resolution:** Keep `pickFirsts` for `libonnxruntime.so`, `useLegacyPackaging = true`, and build Buddy's native libs with NDK `27.2.12479018` in GitHub Actions.
4. **Package Name & App Identity**
   - Use a fresh, clean Android package ID (e.g. `app.soul.mobile` or `com.soul.mobile`) so Soul installs cleanly side-by-side with Buddy and DSH Go during testing.
5. **Licensing (Important)**
   - Combining **Apache-2.0** (`buddy-android`) and **AGPL-3.0** (`dsh-go`) makes the combined repository subject to **AGPL-3.0**. Keep `LICENSE` and `THIRD_PARTY_NOTICES.md` accurate from day one.
