# Soul Mobile — Implementation Plan & Status

Roadmap and milestone tracker for **Soul Mobile**.

---

## Phase 1 — Foundation & Cloud CI *(Complete)*

- [x] Native Android Java codebase with `app.soul.mobile` identity (`minSdk 30`, `targetSdk 36`, `arm64-v8a`).
- [x] Automated GitHub Actions pipeline (`.github/workflows/build-apk.yml`) compiling NDK `27.2.12479018` libraries, Qwen4/Vulkan engine, and Gradle APKs.
- [x] Gradle `Sync` asset staging replacing fragile symlinks + 31-asset APK integrity checks in CI.

## Phase 2 — Accessibility, On-Screen Control & Local MCP Server *(Complete)*

- [x] `BuddyService` (`AccessibilityService`) for UI-tree reading and gesture execution.
- [x] Token-authenticated `127.0.0.1` MCP tool server (`McpServer`).
- [x] Mandatory native approval cards for sensitive actions + own-app isolation (`Edition.OWN_APPS`).
- [x] Sideload "Restricted settings" onboarding guidance and instant Stop controls.

## Phase 3 — Background Mode & Embedded Linux *(Complete)*

- [x] Persistent foreground service (`CoreService`) with live notification actions.
- [x] Wireless debugging helper with dynamic `${applicationId}.helper` `HelperKeys` authority.
- [x] Embedded Alpine Linux (`proot`) environment with POSIX `sh` compatible scripts and IPv4/IPv6 + `netd` DNS fallback (`Mirrors.java`).

## Phase 4 — Multi-Provider Agents & Local Models *(Complete)*

- [x] Browser OAuth sign-in & runners for Claude Code, Codex, OpenCode, Antigravity CLI, Grok Build, Copilot CLI, Pi, Mistral Vibe, Muse Code, and Hermes.
- [x] On-phone local model engine + LAN server support (Ollama, LM Studio, `llama.cpp`).

## Phase 5 — Branding, Minimal UI & Dual-Channel Release *(Complete — `v1.0`)*

- [x] Full-bleed flat Soul orb launcher icon, monochrome orb vector, and amber `DEV`-badged Debug icon.
- [x] Minimal UI polish: circular header/Settings badges, subtle hairline card & bottom-nav borders, snappier `SplashActivity`.
- [x] Permanent RSA-4096 Stable signing key + persistent Debug signing key in GitHub Actions Secrets for seamless in-place updates.
- [x] Separate **Stable** (`v1.0`, Latest) and **Debug** (`v1.0-debug`, Pre-release) builds that install side by side.
- [x] Open-source & **Orion Store** readiness docs (`README.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `SECURITY.md`, `docs/PRIVACY.md`, `docs/ORION_STORE.md`, `docs/store/icon-512.png`).

## Next Steps

- [ ] Capture 3–5 real phone screenshots and submit **Soul Mobile `v1.0`** via **Orion Store → About → Submit app**.
- [ ] Optional: add automated JVM unit tests for `Mirrors`, `Updates.compare`, and `HelperKeys` authority formatting.
- [ ] Continue refining localization and on-device UX from community feedback.
