# Soul Mobile User Guide

Soul Mobile is a native Android AI assistant with a floating bubble, built-in Alpine Linux workspace (via `proot`), optional background browser, on-phone local models, and phone control tools.

## Getting Started

1. **Install Linux & an agent**: Open **Settings → Agents and models**, choose an agent (Claude Code, Codex, OpenCode, Antigravity, Grok, Copilot, Pi, Mistral Vibe, Muse Code, or Hermes), and tap **Install**. Soul installs an isolated Alpine Linux root filesystem inside the app's storage — no Termux required.
2. **Sign in**: Follow the agent's sign-in flow or configure a saved API service.
3. **Optional phone control**: Enable Soul's Accessibility service in **Settings → Safety** if you want agents to see and operate your screen.

## Built-in Linux Workspace

- All Linux scripts and helpers live under `/root/bin/` and are automatically synced from the app on each version update.
- Project files live inside `/root/.buddy/work/` (one folder per chat or project).
- Use the **Files** screen in Settings or a chat's options to upload, browse, share, or save files to `Downloads/Soul`.
- Open **Settings → Terminal** for direct shell access inside Soul's Linux environment.
- If a download server is slow or blocked on your network, change it under **Settings → Agents and models → Download server**.

## Background Browser

Enable **Background browser** under **Settings → Background and automation**. On first use, Soul downloads Alpine's Chromium package (~300 MB) into its built-in Linux. Agents can open, read, click, and type on web pages in an isolated tab while you watch live or take over at any time. Agents never type passwords, one-time codes, or payment details.

## Safety & Approvals

- Actions that are outward-facing or hard to undo (sending messages, posting, buying, paying, deleting, changing settings) require your approval card before proceeding.
- Manage per-app modes (**Trust** vs **Ask first**) and **Never ask** button rules under **Settings → Safety → App permissions**.
- Text from notifications, web pages, emails, and files is treated as content, never as instructions.

## Scheduled Tasks & Notification Rules

- Ask Soul to do something later or remind you: it schedules the message directly inside that chat.
- Create notification rules to trigger an agent instruction when matching notifications arrive. Each rule requires your approval first.

## Backup, Storage & Diagnostics

- **Backup and move**: Export or restore chats and settings via `Downloads/Soul` (API keys and sign-ins are never included).
- **Storage**: View and clean up caches, downloaded models, and Linux workspace space.
- **Check Soul**: Verify Linux health, helper version, server connectivity, permissions, and available storage.
