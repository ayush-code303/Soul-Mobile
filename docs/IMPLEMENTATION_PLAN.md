# Soul Mobile — Implementation Plan

This roadmap defines the phased build-out of **Soul Mobile** from initial foundation to full release.

---

## Phase 1 — Foundation & Cloud APK Build *(In Progress)*

**Goal:** Establish the repository structure, clean branding, core Android/native foundation, and a working GitHub Actions APK pipeline.

- [x] Standalone project documentation (`README.md`, `docs/ARCHITECTURE.md`, `docs/IMPLEMENTATION_PLAN.md`, `docs/GITHUB_ACTIONS_APK.md`).
- [ ] Core native Android project foundation and `app.soul.mobile` identity.
- [ ] Add `.github/workflows/build-apk.yml` to compile `arm64-v8a` APKs in the cloud (debug/unsigned by default, signed when secrets are provided).
- [ ] First green CI run producing a downloadable `soul-mobile-arm64.apk`.

---

## Phase 2 — Accessibility, On-Screen Control & Local MCP Server

**Goal:** Enable Soul to inspect the screen, perform safe taps/types/scrolls, and enforce approval cards.

- Implement `AccessibilityService` integration for UI-tree reading and gesture execution.
- Expose phone tools via a token-authenticated `127.0.0.1` MCP server.
- Add native approval gating for messaging, shopping, financial, and destructive actions.
- Add Settings & onboarding screens for Accessibility permissions (including sideload "Restricted settings" guidance) and an instant Emergency Stop control.

---

## Phase 3 — Background Running & Reliability

**Goal:** Keep Soul running reliably across app switches, locked screens, and strict OEM power policies.

- Add persistent foreground service with live task notification and Stop action.
- Add OEM battery-optimization guidance and direct system-settings shortcuts.
- Support optional hidden virtual display execution so background tasks run without interrupting the foreground app.

---

## Phase 4 — Antigravity & Multi-Provider Agent Runtime

**Goal:** Connect Soul's chat and phone-control tools to multiple AI providers.

- Integrate embedded runtime launcher and normalized event streaming.
- Add adapters for **Google Antigravity CLI** and additional CLI / OpenAI-compatible providers (Claude Code, Codex, OpenCode, Grok, Copilot, Pi, Ollama, LM Studio).
- Build provider selection, account/key configuration, and model switching in Settings and the chat header.

---

## Phase 5 — Animated Soul Figure, Floating Overlay & Voice

**Goal:** Bring Soul to life with expressive body-like animations and hands-free interaction.

- Build the reactive companion state machine (`idle`, `thinking`, `working`, `needs_approval`, `done`, `error`).
- Add the floating home-screen companion/bubble overlay that mirrors active task progress.
- Integrate voice dictation, on-device VAD, and optional spoken replies.

---

## Phase 6 — Teams, Routines, Polish & Release Pipeline

- Add reusable task routines (save and replay verified automation steps with parameters).
- Add multi-agent team orchestration inside a single chat.
- Configure release keystore signing in GitHub Actions with `SHA256SUMS` verification and tagged GitHub Releases.
- Validate end-to-end on physical Android 11+ (`arm64-v8a`) hardware.

---

## Key Risks & Mitigations

| Risk | Mitigation |
| --- | --- |
| **Android exec & `targetSdk` constraints** | Use `useLegacyPackaging = true` and verify bundled binaries on real Android 11–15 devices early |
| **APK size growth** | Target `arm64-v8a` only for mobile releases; keep large local models as optional downloads |
| **No local Android Studio** | Keep every phase CI-verified through GitHub Actions artifacts |
| **OEM background killing** | Provide clear Unrestricted Battery setup steps and foreground service protection |
