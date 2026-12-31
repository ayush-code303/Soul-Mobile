# Soul Mobile — Architecture

This document describes the actual architecture, build layout, runtime components, and security model of **Soul Mobile** (`v1.0`).

---

## 1. Design Principles

- **100% Native Android (Java):** Lightweight programmatic UI using custom `Theme` tokens, `Ui` building blocks, Geist / Geist Mono typography, and minimal hairline surfaces — zero heavy cross-platform UI frameworks.
- **Embedded Linux runtime (`proot`):** Runs real CLI coding agents inside an isolated Alpine Linux rootfs on the device with no root required.
- **Local-first safety:** Phone control executes exclusively over a `127.0.0.1` MCP server protected by a per-install random token and native Android approval gates.
- **Dual-channel builds:** **Stable** (`app.soul.mobile`) and **Debug** (`app.soul.mobile.debug`) install side by side with distinct signing keys, icons, labels, shortcuts, and provider authorities.

---

## 2. System Overview

```mermaid
flowchart TD
    subgraph UI["Native Android UI (Java)"]
        SPLASH["SplashActivity & OnboardingActivity"]
        MAIN["MainActivity (Chats) / MonitorActivity (Sessions)"]
        CHAT["ChatActivity, TerminalActivity, FilesActivity"]
        SETUP["SetupActivity (Agents, Voice, Appearance, About)"]
        BUBBLE["Floating Bubble Overlay & Approval Cards"]
    end

    subgraph CORE["Android Services & Core"]
        SVC["CoreService & BuddyCore"]
        A11Y["BuddyService (AccessibilityService)"]
        MCP["McpServer (127.0.0.1 + secret token)"]
        BG["Background Helper (Wireless ADB + HelperKeys)"]
        UPD["Updates (GitHub Releases, Stable only)"]
    end

    subgraph LINUX["Embedded Alpine Linux (proot)"]
        RUN["buddy-run / agent wrappers"]
        AGTS["CLI Agents (Claude, Codex, OpenCode, Antigravity, Copilot, Grok, Hermes)"]
        LLM["On-phone Engine (llama.cpp / Vulkan) & LAN Servers"]
        DNS["Mirrors.java (IPv4/IPv6 resolv.conf + netd /etc/hosts)"]
    end

    UI --> SVC
    SVC --> LINUX
    AGTS -->|"Loopback HTTP/JSON-RPC"| MCP
    MCP --> A11Y
    A11Y --> BUBBLE
    SVC --> BG
    SVC --> UPD
```

---

## 3. Source Set & Build Channel Matrix

Defined via `tools/editions.list` and `app/build.gradle.kts` (AGP `9.4.1`):

| Variant | Application ID | App Name | Signing Key | Purpose |
| --- | --- | --- | --- | --- |
| `githubRelease` | `app.soul.mobile` | **Soul Mobile** | `SOUL_KEYSTORE_*` (RSA-4096) | **Stable** — Orion Store & self-updates |
| `githubDebug` | `app.soul.mobile.debug` | **Soul Debug** | `SOUL_DEBUG_KEYSTORE_BASE64` | **Debug** — side-by-side dev & testing |
| `fdroidRelease` | `app.soul.mobile` | Soul Mobile | Unsigned (built by F-Droid) | F-Droid reproducible build |
| `playRelease` | `app.buddy.code` | Companion edition | Upload key | Separate Play variant |

Gradle `Sync` tasks (`syncMainSoulAssets`, `syncFullSoulAssets`, `syncPlaySoulAssets`) stage `linux/`, `third_party/*-LICENSE.txt`, and `docs/GUIDE*.md` directly into generated assets at build time so symlinks can never flatten into broken placeholders.

---

## 4. Platform & Native Configuration

| Setting | Value | Rationale |
| --- | --- | --- |
| **Compile / Target SDK** | API `36` | Modern Android APIs, per-app locales, predictive back |
| **Minimum SDK** | API `30` (Android 11+) | Scoped storage, Wireless debugging, modern Foreground Service APIs |
| **Target ABI** | `arm64-v8a` | Covers modern 64-bit Android phones with lean APK size |
| **Java / Gradle** | JDK `21` / AGP `9.4.1` | Standard CI & Android toolchain |
| **NDK** | `27.2.12479018` | Builds `proot`, `talloc`, `libandroid-shmem`, `pty`, `stt`, `clshim`, and local engine |
| **Native Packaging** | `useLegacyPackaging = true` | Extracts native executables cleanly to `nativeLibraryDir` for `proot` execution |
| **Version source** | `BuildInfo.java` | Single source of truth (`VERSION = "1.0"`, `VERSION_CODE = 105`) |

---

## 5. Key Provider & Security Boundaries

1. **Dynamic authorities:** Both `FilesProvider` (`${applicationId}.files`) and `HelperKeys` (`${applicationId}.helper`) scope their authorities to `${applicationId}`, enabling safe side-by-side Stable/Debug installs and accurate Background Mode IPC.
2. **Loopback isolation:** `McpServer` listens strictly on `127.0.0.1` with a random per-install secret token.
3. **Own-app protection:** `Edition.OWN_APPS` includes `app.soul.mobile` and `app.soul.mobile.debug` so agents cannot click their own approval prompts.
4. **Native approval gates:** High-risk actions (send, post, buy, delete) pause in native Android UI before execution.
5. **No telemetry / no backups:** `android:allowBackup="false"`, zero analytics SDKs, zero ads.
