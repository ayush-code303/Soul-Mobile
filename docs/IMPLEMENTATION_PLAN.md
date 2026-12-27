# Soul Mobile — Implementation Plan

This roadmap breaks down the integration of **Buddy Android** (`buddy-android-main`) and **DSH Go** (`dsh-Go-main`) into **Soul Mobile** (`Soul-Mobile`) in clear, testable phases.

> **Current Status:** Phase 0 (Planning & Documentation) — Ready to initialize GitHub repository and start Phase 1 once confirmed.

---

## Phase 0 — Repository & CI Foundation *(Now)*

- [x] Analyze `buddy-android-main` and `dsh-Go-main` source trees, build configs, and workflows.
- [x] Create `README.md`, `docs/ARCHITECTURE.md`, `docs/IMPLEMENTATION_PLAN.md`, and `docs/GITHUB_ACTIONS_APK.md`.
- [ ] Create GitHub repository named `Soul-Mobile` and push initial planning commit.
- [ ] Decide final package ID (e.g., `app.soul.mobile`) and confirm AGPL-3.0 licensing.
- [ ] Confirm first build target: **Option A** (DSH Go Flutter shell + Buddy Java/Linux engine).

---

## Phase 1 — Base Project Skeleton & Cloud APK Build

**Goal:** A compiling, installable skeleton APK built automatically by GitHub Actions (no Android Studio needed).

1. Bring in `dsh-Go-main/app/` as the initial Flutter app skeleton in `Soul-Mobile/app/`.
2. Update app identity, launcher icons, and branding from `DSH Go` → **Soul** (`app.soul.mobile`).
3. Bring in `buddy-android-main/native/` and `third_party/` submodules (`proot`, `libandroid-shmem`).
4. Add `.github/workflows/build-apk.yml` (see [GITHUB_ACTIONS_APK.md](GITHUB_ACTIONS_APK.md)) to compile a debug/unsigned `arm64-v8a` APK on GitHub Actions.
5. **Milestone:** First green GitHub Actions run producing a downloadable `soul-mobile-arm64.apk`.

---

## Phase 2 — Accessibility, On-Screen Control & Local MCP Server

**Goal:** Soul can read the phone screen, tap, type, scroll, and enforce approval cards.

1. Port Buddy's core accessibility and MCP Java files into `app/android/app/src/main/java/app/buddy/assistant/` (keeping original package or refactoring cleanly behind a thin adapter):
   - `Screen.java`, `ScreenLayer.java`, `ScreenCall.java`, `ScreenTurn.java`
   - `McpLocal.java`, `McpServer.java`, `McpServers.java`
   - `Approvals.java`, `ApprovalOrder.java`, `ScreenApprovalActivity.java`
2. Register the `AccessibilityService` and overlay permissions in `AndroidManifest.xml`.
3. Connect DSH Go's Flutter phone-control UI (`app/lib/phone/`) to Buddy's Accessibility/MCP engine via a `soul/phone` `MethodChannel`.
4. Add a clear onboarding & Settings screen for:
   - Accessibility enablement (including "Restricted settings" guidance for sideloaded APKs)
   - App safety rules (Ask first for messaging/shopping/banking vs Auto)
   - Emergency Stop button
5. **Milestone:** Soul reads screen state, executes safe taps/types, and prompts approval before sensitive actions.

---

## Phase 3 — Background Running & Keep-Alive

**Goal:** Soul stays reliable in the background and can run tasks without hijacking your foreground screen.

1. Integrate Buddy's `CoreService.java` and `BackgroundMode.java` (hidden virtual display via Wireless debugging / Shizuku).
2. Integrate DSH Go's `CompanionAlwaysOnService.kt` foreground service and OEM battery optimization guides (Xiaomi, vivo, OPPO, OnePlus, Samsung, etc.).
3. Unify settings under **Settings › Background Running**:
   - Persistent notification toggle
   - Battery optimization exemption shortcut
   - Background virtual display setup guide (with live preview card in chat)
4. **Milestone:** Long-running tasks survive app switching and screen lock, and virtual display mode runs apps in parallel.

---

## Phase 4 — Antigravity & Multi-Provider Agent Runtime

**Goal:** Run Google Antigravity CLI and other providers directly from Soul.

1. Port Buddy's `linux/` runtime scripts (`buddy-run`, `buddy-agy`, `buddy-copilot`, `buddy-hermes`, `buddy-vibe`, `system-prompt.md`, `lite-prompt.md`).
2. Integrate `Providers.java`, `Connections.java`, `RunControl.java`, and `LinuxRuns.java`.
3. Wire provider selection into Soul's Flutter chat header & Settings:
   - **Antigravity CLI** (Google account)
   - **Claude Code** / **Codex** / **OpenCode** / **Grok Build** / **Copilot CLI** / **Pi**
   - **Custom OpenAI-compatible APIs** (DeepSeek, OpenRouter, Ollama, LM Studio)
4. Stream normalized agent events from `buddy-run` into DSH Go's collapsible Timeline / Chat UI over `soul/agent` `EventChannel`.
5. **Milestone:** End-to-end prompt → Antigravity CLI (or OpenCode/API) → local MCP phone tool → streamed result in Soul chat.

---

## Phase 5 — Animated Soul Figure, Floating Overlay & Voice

**Goal:** Give Soul its signature animated body/companion feel across the app and home screen.

1. Reuse DSH Go's pet engine (`app/lib/pets/`, `app/android/.../pet/`) and assets (`app/assets/pets/`).
2. Drive Soul's animated states directly from `RunControl` / `buddy-run` events:
   - `idle` — calm breathing / resting
   - `thinking` — planning / waiting on model
   - `working` — tapping, typing, or calling MCP tools
   - `needs_approval` — waving / pulsing when waiting on user OK
   - `done` / `error` — celebratory / alert feedback
3. Add a unified **Floating Soul Bubble/Pet Overlay** toggle combining DSH Go's floating pet and Buddy's quick chat bubble.
4. Integrate voice dictation & on-device VAD (`sherpa_onnx` + `silero_vad.onnx`) with optional spoken replies.
5. **Milestone:** Soul reacts visually in real time to every agent step both inside the chat and floating over other apps.

---

## Phase 6 — Teams, Routines, Polish & Release Pipeline

1. Port Buddy's **Teams** (`Team.java`, `TeamUi.java`) and **Routines** (`DueTasks.java`, `AutoPlan.java`) as optional modules.
2. Add Simple Mode toggle (inspired by DSH Go) so users can hide unused panels (Companion Room, Tavern, etc.).
3. Configure signed release APKs in GitHub Actions with `SOUL_KEYSTORE_BASE64` secrets and SHA-256 checksums.
4. Write end-to-end user setup guide and test on physical Android 11+ (`arm64-v8a`) device.

---

## Key Risks & Mitigations

| Risk | Impact | Mitigation |
| --- | --- | --- |
| **Android `targetSdk` / `proot` exec rules** | Linux CLI binaries could fail to execute on Android 10–15 | Reuse Buddy's `useLegacyPackaging = true` + `jniLibs` packaging first; test on real device in Phase 2/4. |
| **Large APK size** | Bundling Flutter + `sherpa_onnx` + `proot` + assets increases download size | Ship `arm64-v8a` APK only (drop `x86_64` from release builds) and make large local models optional downloads. |
| **No local Android Studio** | Cannot run local Gradle/emulator debugging | Rely on GitHub Actions CI for every build, keep modules small, and test compiled APKs directly on your phone. |
| **Merged dependency conflicts** | Duplicate `libonnxruntime.so` or AndroidX clashes | Use `pickFirsts` and keep Flutter's native deps cleanly isolated from Buddy's plain Java core. |
| **License compliance** | Combined Apache-2.0 + AGPL-3.0 code | Distribute Soul Mobile under AGPL-3.0 with preserved upstream notices. |
