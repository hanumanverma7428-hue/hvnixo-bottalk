# Build & Testing Report — HVNIXO BotTalk

Date: 2026-11-29

## Build
- CI: GitHub Actions `build.yml`, `gradle assembleDebug`, Java 17 + Gradle 8.11.
- Last verified **success** run: https://github.com/hanumanverma7428-hue/hvnixo-bottalk/actions/runs/46261393142
- Debug APK artifact `bottalk-debug-apk`, ~16 MB, downloaded + verified. Local copy `app-debug.apk`.
- AAB release + release signing **not** configured (not requested; no keystore in repo).

## Tests
- Kotlin compile passes on CI.
- CI build **failure reproduced once** (missing Compose compiler plugin), fixed, re-verified success.
- Telegram bridge local test: `/health`, `/status`, `/send`, `/poll`, `/process` round-trip OK.
- Telegram manager: **17/17 unit tests pass** (mocked API, no real posts).
- **Not run on a physical Android device** (not available on this phone); no UI automated tests. Honestly reported.

## Known limitations
- App currently uses a **local bridge + local short-engine replies**, not a full cloud LLM agent.
- **Two-bot system not fully active**: only one Telegram token is configured here. CEO/second bot needs its own token in secure env. Existing single-bot connection not replaced.
- No internet-tested release build; debug build only.
