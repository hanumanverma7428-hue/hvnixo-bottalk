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
