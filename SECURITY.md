# Security Policy

## Reporting a Vulnerability

If you find a security issue in Soul Mobile (local MCP authentication, approval-gate bypass, `proot` boundary issue, or signing/CI vulnerability), please **do not post exploit details in a public issue**.

Use GitHub's private **Security → Report a vulnerability** advisory flow on [ayush-code303/Soul-Mobile](https://github.com/ayush-code303/Soul-Mobile/security), or open a minimal issue asking for a private contact channel.

## Supported Versions

| Channel | Package ID | Updates |
| --- | --- | --- |
| **Stable (`v1.0`+)** | `app.soul.mobile` | Supported — latest release receives fixes |
| **Debug (`v1.0-debug`+)** | `app.soul.mobile.debug` | Development builds; update to latest tag |
| Pre-launch (`v0.2.0`–`v1.0.4`) | `app.soul.mobile` | Archived; upgrade to `v1.0` |

## Verify Official Release APKs

Compare the signing certificate (`apksigner verify --print-certs <apk>`) against the official SHA-256 fingerprints:

- **Stable (`app.soul.mobile`)** — `98:16:CC:B1:5E:64:EF:66:67:4D:FD:7A:06:A6:C0:23:12:AA:68:0C:B0:A6:1F:92:96:18:61:9B:18:3F:E1:32`
- **Debug (`app.soul.mobile.debug`)** — `A2:4C:22:7E:66:9D:28:02:5B:56:D7:7B:00:E5:2D:C4:8F:39:71:F3:6B:A0:C8:20:18:9B:0D:07:BF:F3:05:20`

Each release also includes a `SHA256SUMS` file covering its APK assets.

## Built-In Safety Boundaries

- **Loopback-only MCP server:** binds strictly to `127.0.0.1` with a random per-install secret token.
- **Native approval gates:** sensitive actions (send, post, buy, delete) pause in native Android UI before execution.
- **Own-app isolation:** Soul Mobile and Soul Debug (`app.soul.mobile`, `app.soul.mobile.debug`) are excluded from agent screen tapping so an agent can never tap its own approval cards.
- **No credential entry:** passwords, OTP codes, and payment forms are handed back to the user.
- **No backups / no trackers:** `android:allowBackup="false"`, no ads, no analytics SDKs.
