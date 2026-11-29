# HVNIXO BotTalk

Native Android (Kotlin + Jetpack Compose) chat client for the existing Nixo Assistant system.

## Architecture (honest)

- Android app talks to a **local bridge** running on the same phone (`http://127.0.0.1:8765`).
- The Telegram bot token is **never** in the APK — it stays in the agent's `.env` on the phone.
- Bridge endpoints: `POST /send`, `GET /poll?since=N`, `GET /health`.
- `bridge/process.py` answers pending app messages with the same short reply engine the Telegram bot uses. This is a local FAQ/chat engine, **not** a full cloud LLM. Connecting a real agent backend is the next step; the app does not need to change.
- CI: GitHub Actions builds `assembleDebug` and uploads the APK artifact.

## Build

Push to `main`, then download the APK from the Actions run artifact. Local build needs Android SDK + Java 17 + Gradle 8.11 (not available on this phone).

## Status

Skeleton + UI + bridge + CI created. Not yet verified until GitHub Actions runs.

## Two Telegram bots (status honest)

Target model per `PROMPTS/MASTER_BOT_TALK.md`: **Bot A (assistant chat bot; on this device `@NixoAssistantcoolbot`, a.k.a. `@asistent`)** = friendly chat assistant; **Bot B (@ceo)** = professional task/execution agent. Separate token, separate chat, separate history per bot; no message crossing; no token hardcoded in APK; webhook/polling conflicts checked (`getWebhookInfo`: no webhook, pending=0); existing single-bot connection is NOT replaced.

Currently on this device only **one** token is configured (`TELEGRAM_BOT_TOKEN`, bot `@NixoAssistantcoolbot`, used today for Assistant-style chat; `@ceo` is a separate channel bot without a token here). To activate the full two-bot split, add a second token securely (never paste in chat): `CEO_BOT_TOKEN` + `CEO_CHANNEL_ID`, separate inbox. See `@asistent` vs `@ceo` roles in marketing-agent `telegram_manager`.

## Deliverables
- Source ZIP: `hvnixo-bottalk-source.zip`
- APK: `app-debug.apk`
- Skills list: `INSTALLED_SKILLS.md`
- Build/testing report: `BUILD_REPORT.md`
- Saved master prompt: `PROMPTS/MASTER_BOT_TALK.md`
