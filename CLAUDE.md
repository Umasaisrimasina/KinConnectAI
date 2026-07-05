# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## ⛔ Do not implement features yet

The backend (Cognitive Baseline Engine) and the Gemma 3 1B IT / MediaPipe LiteRT conversion are not ready. Per `KinConnect_Android_MVP_Plan.md`, Android UI/feature work is sequenced to start only after those exist, so screens wire to real outputs instead of placeholders that need rework later. **Do not begin implementing any product features (companion chat, medication, routine, emergency, wellness, family voice, etc.) until the user explicitly says the backend/model side is ready and asks for feature work to start.** Scaffolding, config, tooling, and build-system changes are fine; product feature code is not, unless asked.

## Project overview

KinConnectAI is an Android app (package `com.kinconnectai`) for elderly care: an on-device AI daily companion, medication management, cognitive wellness monitoring, emergency detection, and family-connection features, built around Gemma 3 1B IT running fully on-device via MediaPipe/AI Edge (LiteRT). The full product plan, feature scope, and rationale live in `KinConnect_Android_MVP_Plan.md` at the repo root — read it before any feature work.

Phase 1 is Android-only, no backend, no networking. Phase 2 (later) wires up a Firebase backend behind the same repository interfaces used in Phase 1.

## Current project status

- ✅ Android Studio project scaffolded
- ✅ Kotlin + Jetpack Compose
- ✅ Gradle configured
- ✅ Successfully builds and runs on a physical OnePlus Nord CE 4
- ✅ Build Order Step 2 done: accessibility-first Compose theme (high-contrast color scheme, enlarged type scale) — confirmed working on device
- ✅ Build Order Step 3 done: AI Daily Companion chat screen UI shell with stubbed replies — pending user confirmation before Step 4
- 🟡 Gemma 3 1B IT integration will be added separately — `StubGemmaEngine` (canned replies) stands in behind the `GemmaEngine` interface until then
- 🟡 Backend Cognitive Baseline Engine is not ready yet
- 🟡 Wellness data should use stub/local Room data until the backend is available
- ⛔ Do not begin implementing any features beyond the currently-confirmed build-order step

`MainActivity.kt` now launches the companion chat screen (`ui/companion/CompanionScreen.kt`) instead of the default template placeholder. `ui/theme/` holds the real high-contrast/enlarged-type theme. First feature slice exists: `ai/GemmaEngine.kt` + `ai/StubGemmaEngine.kt`, `data/repository/CompanionRepository.kt`, `ui/companion/` (`CompanionModels.kt`, `CompanionViewModel.kt`, `CompanionScreen.kt`). No Room database, MediaPipe/Gemma integration, or backend exist yet — chat history is in-memory only, reset on process death.

**Build Order progress:** Steps 2–3 implemented (see below); waiting on user confirmation before starting Step 4 per the working agreement — implement one numbered step at a time, explain the change, give exact test instructions, and wait for confirmation.

**Step 3 scoping decision:** the plan's Step 3 assumes Gemma/MediaPipe is already integrated ("mostly UI wiring"). Since it isn't yet, the user chose to build the full chat UI (message list, text input, send button, hardcoded greeting templates) behind the `CompanionRepository`/`GemmaEngine` seam, with replies coming from a canned/stubbed response function for now. Real STT/TTS voice input/output (also part of the plan's ✅ scope for this feature) was explicitly deferred, not built in this pass — the chat is text-only today.

## Build order

Sequencing matters — backend and model work come before Android UI work, not in parallel:

1. Complete backend Steps 1–11 (Cognitive Baseline Engine) and Step 13 (LiteRT conversion) first — outside this repo
2. ✅ **Done** — Project scaffold + accessibility-first Compose theme (large text, high contrast). Implemented in `ui/theme/Color.kt`, `Theme.kt`, `Type.kt`: fixed high-contrast color scheme (no dynamic/wallpaper color) and a type scale enlarged ~25-40% over Material3 stock defaults.
3. ✅ **Done** — Gemma/MediaPipe chat screen (AI Daily Companion). Since Gemma isn't integrated yet, built as: `ui/companion/CompanionScreen.kt` (message list + text input + send button) + `CompanionViewModel.kt` (MVVM state) → `data/repository/CompanionRepository.kt` (hardcoded greeting templates, name substitution) → `ai/GemmaEngine.kt` interface with `ai/StubGemmaEngine.kt` (canned replies) standing in for real inference. Voice input/output (STT/TTS) deferred — text-only for now.
4. Medication reminders (WorkManager/AlarmManager + Room)
5. Cognitive Wellness screen reading real baseline/trend data (Room, mirrored from backend schema) + live Gemma-scored "today" data point
6. Emergency SOS (manual button + voice command + "simulate fall" debug trigger)
7. Family Voice reminders using pre-recorded audio clips
8. Mood check-in + Gemma encouragement responses
9. Caregiver dashboard (separate React app, reading local JSON)
10. Polish accessibility + consent screen last

Dev loop once the project builds: edit in VS Code/Claude Code → `./gradlew assembleDebug` for a fast sanity check → open the same project in Android Studio only when you need the emulator, Logcat, or step-through debugging (not for editing).

## Folder architecture

Target layout (build out incrementally as features land — most of this doesn't exist yet):

```
app/src/main/java/com/kinconnectai/
├── ai/                  → Gemma/MediaPipe wrapper (exists: GemmaEngine interface + StubGemmaEngine placeholder)
├── data/
│   ├── local/           → Room database (entities, DAOs) — not created yet
│   └── repository/      → single source of truth per feature (exists: CompanionRepository)
├── ui/
│   ├── companion/       → AI daily chat screen (exists: CompanionModels, CompanionViewModel, CompanionScreen)
│   ├── medication/      → med reminders + CV confirmation
│   ├── routine/         → daily routine screen
│   ├── emergency/       → SOS screen
│   ├── wellness/        → cognitive trend / mood screens
│   ├── familyvoice/     → voice reminders
│   └── theme/           → accessibility-first Compose theme (exists today)
└── MainActivity.kt
```

Convention: every feature gets its own `ui/<feature>` + a matching `data/repository` pair. This is intentional — when Firebase comes in for Phase 2, only the repository layer changes, not the UI.

## Feature Status Legend

- ✅ **BUILD REAL** — build this now, fully functional offline
- 🟡 **HARDCODE** — fake/mock data or canned logic for now, wire up real backend/AI later
- ⛔ **SKIP FOR MVP** — cut from hackathon scope, mention only in pitch deck

Applied per feature in the plan doc:

| Feature | Status notes |
|---|---|
| AI Daily Companion | ✅ voice-first chat, STT/TTS via Gemma. 🟡 hardcoded greeting templates, 🟡 non-functional language toggle (pick one language for demo) |
| Family Voice Assistant | 🟡 fully hardcoded — pre-recorded audio clips played on schedule, no real voice cloning |
| Cognitive Wellness Monitoring | ✅ headline feature, built real end-to-end: UI reads real feature data (`vocabulary_score`, `sentence_complexity`, `response_latency`, `emotion`, `speech_clarity`, `story_repeat_score`, `medicine_adherence`, `routine_completion`, `social_engagement`) plus baseline/trend output from the backend's Cognitive Baseline Engine, via Room once the backend SQLite schema is mirrored |
| Smart Medication Management | ✅ reminder scheduling + "mark as taken". 🟡 pill-in-frame detection via ML Kit only, always returns "confirmed" (no real drug recognition). ⛔ drug interaction checking |
| Daily Routine Assistant | ✅ routine list + reminders in Room. 🟡 "adapts based on behavior" is a simple hardcoded rule (e.g. bump priority after 2 missed reminders), not real adaptive ML |
| Emergency Detection | ✅ manual SOS + voice command keyword matching. 🟡 fall/inactivity detection hardcoded as a "Simulate Fall" debug button instead of real sensor detection |
| Emotional Well-being Companion | ✅ mood check-in UI, ✅ Gemma encouragement responses. 🟡 games/storytelling hardcoded to one canned Q&A game |
| Accessibility Assistant | ✅ large buttons/high contrast/adjustable text, ✅ STT/TTS (reused from companion). 🟡 captions hardcoded to only the app's own AI voice output |
| Healthcare Communication Assistant | ⛔ skip entirely — call-audio interception is too complex/risky for hackathon scope |
| Caregiver Dashboard | 🟡 separate React web app reading hardcoded/local JSON, no live sync in Phase 1 |
| Health Record Management | ⛔ skip — low demo impact relative to effort |
| AI Health Insights | ⛔ skip real predictive modeling; at most one static hardcoded insight card |
| Family Connection Hub | ⛔ skip video calling/photo albums; optionally a static hardcoded "Memory Timeline" screen |
| Privacy & Ethical AI | ✅ genuinely real — Gemma runs fully on-device, worth stating explicitly in the demo. Simple consent toggle screen |

## Coding conventions

- Kotlin + Jetpack Compose throughout; no XML layouts.
- One feature = one `ui/<feature>` package + one matching `data/repository` entry — don't put feature UI directly under `ui/` or split a feature's repository logic elsewhere.
- Repository layer is the seam for Phase 2: design repository interfaces now so swapping the Room implementation for a Firestore implementation later doesn't require UI changes.
- Accessibility is a first-class concern, not an afterthought: large text/buttons and high-contrast theming belong in `ui/theme/` and should be reused by every screen, not reimplemented per feature.
- Match a feature's legend status (✅/🟡/⛔) when implementing it — a 🟡 feature should be built as a deliberately simple/canned stand-in, not silently upgraded to full real logic (that's scope creep against the MVP plan), and not left half-wired either.
- No networking libraries (Retrofit/Firebase) in Phase 1 — don't introduce network calls until Phase 2 is explicitly underway.

## Android architecture (MVVM + Repository)

- **UI (Compose)** — `ui/<feature>` screens are stateless composables driven by a ViewModel's exposed state; no direct data access from composables.
- **ViewModel** — one per feature/screen, owns UI state, talks only to that feature's repository (not directly to Room/DAOs or the AI wrapper).
- **Repository** — `data/repository`, one per feature, is the single source of truth. In Phase 1 it wraps Room; in Phase 2 the same interface will wrap Firestore instead. UI and ViewModels depend on the repository interface, never on the underlying data source directly.
- **Local data (Room)** — `data/local` holds entities and DAOs. The wellness feature's schema is meant to mirror the backend's SQLite schema once that exists, so the on-device Room database and the backend's Cognitive Baseline Engine output stay compatible.
- **AI wrapper** — `ai/` isolates the Gemma/MediaPipe (`tasks-genai`) integration behind its own interface so companion chat, wellness scoring, and mood encouragement all call through one wrapper rather than touching MediaPipe APIs directly.

## Tech stack

- Kotlin (2.2.10), Jetpack Compose, Material3
- Gradle version catalog (`gradle/libs.versions.toml`) — Compose BOM `2026.02.01`, AGP `9.2.1`
- `minSdk = 31`, `targetSdk = 36`, `compileSdk = 36`; Java/Kotlin compatibility target 11
- Planned (not yet added to `app/build.gradle.kts`):
  - `com.google.mediapipe:tasks-genai` — on-device Gemma 3 1B IT inference
  - `androidx.room:room-runtime` / `room-ktx` / `room-compiler` (KSP) — local persistence
  - `androidx.work:work-runtime-ktx` — reminders/scheduling
  - `com.google.mlkit:object-detection` — pill-in-frame detection
  - `androidx.camera:camera-camera2` / `camera-lifecycle` / `camera-view` — CameraX
- Phase 2 additions (not started): Retrofit/Firebase Firestore, Firebase Auth, Firebase Cloud Messaging
- Caregiver dashboard is a separate React web app (not in this repo), reading local JSON in Phase 1 and Firestore in Phase 2

## Commands

Build and install (fastest local loop — no need to open Android Studio for this):
```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Standard Gradle tasks:
```bash
./gradlew build                # full build
./gradlew test                  # JVM unit tests (app/src/test)
./gradlew connectedAndroidTest   # instrumented tests on a device/emulator (app/src/androidTest)
./gradlew lint                   # Android lint
```

Run a single JVM test class:
```bash
./gradlew test --tests "com.kinconnectai.ExampleUnitTest"
```

Note: the plain shell in this environment has no system Java on `PATH`. If `./gradlew` fails with "Unable to locate a Java Runtime", point `JAVA_HOME` at Android Studio's bundled JBR before running Gradle:
```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```
