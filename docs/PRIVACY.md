# Privacy Policy — Soul Mobile

*Last updated: December 31, 2026*

Soul Mobile is a free, open-source Android application. There are **no ads, no analytics SDKs, no tracking pixels, and no Soul Mobile cloud servers**.

## 1. Data Stored on Your Device

Everything Soul Mobile creates stays inside the app's private storage on your phone (`android:allowBackup="false"`):

- Chat transcripts, drafts, attachments, and scheduled routines
- Provider sign-in tokens, API keys, and SSH/MCP configuration (protected inside app-private storage)
- The embedded Alpine Linux (`proot`) environment and any agents or local models you choose to install
- App preferences (theme, accent color, voice settings, approval rules)

Deleting the app (or clearing app storage in Android settings) permanently deletes this local data.

## 2. Network Connections

Soul Mobile connects directly to third-party services **only when you use them**:

- **AI providers you configure** (e.g., Anthropic, OpenAI, Google, GitHub, Mistral, OpenCode, or your own local/LAN server such as Ollama, LM Studio, or `llama.cpp`). Your prompts and any tool outputs you allow are sent directly to that provider under that provider's privacy policy.
- **GitHub Releases** (`api.github.com/repos/ayush-code303/Soul-Mobile/releases/latest`) — only when **Update notices** is enabled (at most once per day) or when you tap **Check for updates**. Disabled automatically on `Soul Debug` builds.
- **Package mirrors & model hosts** — only when you install or update Linux packages, CLI agents, voice models, or on-phone local models.
- **Your local loopback interface (`127.0.0.1`)** — the built-in MCP phone-control server and optional SSH/engine services bind strictly to localhost with a per-install random token.

## 3. Sensitive Permissions

Every sensitive Android permission is used solely for the feature it enables and can be revoked at any time in Android Settings:

| Permission | Purpose |
| --- | --- |
| **Accessibility Service** *(optional)* | Read the current screen tree and perform taps/typing/swipes when you ask Soul to operate an app. Protected by native approval gates before sending, posting, buying, or deleting. |
| **Display over other apps** *(optional)* | Render the floating Soul bubble overlay. |
| **Microphone** *(optional)* | Voice dictation and live voice mode. Audio is processed locally or by the speech provider you choose. |
| **Notifications / Notification Listener** *(optional)* | Show task progress, approval cards, and user-configured notification rules. |
| **Location / Calendar / Bluetooth** *(optional)* | Only requested when you invoke those specific tools or event triggers. |
| **Request install packages** *(optional)* | Open Android's installer for app self-updates or APKs you explicitly ask to install. |
| **Wireless debugging / `WRITE_SECURE_SETTINGS`** *(optional)* | Background mode on a hidden virtual display. |

Soul Mobile never enters passwords, OTP codes, or payment details on your behalf.

## 4. Open Source & Contact

Full source code is published at [github.com/ayush-code303/Soul-Mobile](https://github.com/ayush-code303/Soul-Mobile) under the [Apache-2.0 License](../LICENSE). Questions or privacy concerns can be opened via [GitHub Issues](https://github.com/ayush-code303/Soul-Mobile/issues).
