# KinConnect AI — Android-Only MVP Build Plan

Phase 1 = App only, no backend. Phase 2 = wire up Firebase backend later.
Everything here assumes: **Kotlin + Jetpack Compose**, Gemma 3 1B IT already integrated via MediaPipe/AI Edge.

---

## 1. Dev Workflow — Claude Code/VS Code + Android Studio

**Sequencing matters:** the backend pipeline (Steps 1–11, including the Cognitive Baseline Engine) and the Gemma/MediaPipe LiteRT conversion (Step 13) must be built and working *before* Android UI work begins — not in parallel with it. Android development starts only once there's an already-converted, already-working model and database to build against, so the wellness screen and Gemma integration are wired to real outputs from day one instead of placeholders that need rework later.

**Simplest working setup (recommended, once the backend/model side is ready):**

1. **Write code in VS Code with Claude Code.** It handles Kotlin, Gradle files, Compose UI, everything — just like any other codebase. No need to write code inside Android Studio.
2. **Open the same project folder in Android Studio only to run it.** Android Studio's real value for you is the emulator manager, Logcat, and one-click "Run" — not the editor itself. So: edit in VS Code, hit Run in Android Studio.
3. **Fastest loop once the project builds:** skip Android Studio entirely for quick tests —
   ```bash
   ./gradlew assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   This installs straight onto a real phone (enable Developer Options → USB Debugging). Good for quick "does it run" checks. Use Android Studio's emulator + Logcat only when you need to actually debug a crash or inspect UI layout live.

**Rule of thumb:** Claude Code writes/edits files → `./gradlew assembleDebug` for a fast sanity check → Android Studio only when you need the emulator or step-through debugging.

**One-time setup needed regardless of editor:**
- Android Studio installed (it bundles the Android SDK + platform tools, which you need either way)
- A physical Android device (faster & more reliable than emulator for on-device LLM testing — emulators struggle with Gemma's memory/GPU needs) OR an emulator with ≥4GB RAM allocated

---

## 2. Project Structure

```
kinconnect-android/
├── app/
│   ├── src/main/java/com/kinconnect/
│   │   ├── ai/                  → Gemma/MediaPipe wrapper (already built)
│   │   ├── data/
│   │   │   ├── local/           → Room database (entities, DAOs)
│   │   │   └── repository/      → single source of truth per feature
│   │   ├── ui/
│   │   │   ├── companion/       → daily AI chat screen
│   │   │   ├── medication/      → med reminders + CV confirmation
│   │   │   ├── routine/         → daily routine screen
│   │   │   ├── emergency/       → SOS screen
│   │   │   ├── wellness/        → cognitive trend / mood screens
│   │   │   ├── familyvoice/     → voice reminders
│   │   │   └── theme/           → accessibility-first Compose theme
│   │   └── MainActivity.kt
│   └── build.gradle.kts
└── build.gradle.kts
```

Keep every feature in its own `ui/<feature>` + `data/repository` pair. This matters later — when Firebase comes in, you only touch the repository layer, not the UI.

---

## 3. Feature Status Legend

- ✅ **BUILD REAL** — build this now, fully functional offline
- 🟡 **HARDCODE** — fake/mock data or canned logic for now, wire up real backend/AI later
- ⛔ **SKIP FOR MVP** — cut from hackathon scope, mention only in pitch deck

---

## 4. Feature-by-Feature Plan

### 4.1 AI Daily Companion
- ✅ Voice-first chat UI, large text/buttons, TTS output using Gemma 3 1B IT (already integrated)
- ✅ Speech-to-text input via Android `SpeechRecognizer`
- 🟡 "Personalized greetings" — hardcode 3–4 greeting templates with name substitution, no real personalization logic yet
- 🟡 Multiple regional languages — pick **one language** for the demo; hardcode a language toggle UI (non-functional) to show the *intent*

### 4.2 Family Voice Assistant
- 🟡 **Fully hardcode for MVP.** Real voice cloning is out of scope for a hackathon (needs a TTS voice-cloning API and consent flow).
  - Pre-record 3–5 sample reminder audio clips yourself ("Good morning Dad, don't forget your BP medicine") and play them back on schedule.
  - This demos the *concept* perfectly without needing real cloning infra.

### 4.3 Cognitive Wellness Monitoring
- ✅ This is your headline feature, and it's built real end-to-end:
  - Build the real UI: wellness score, trend graph, weekly summary card
  - The UI reads real daily cognitive feature data — `vocabulary_score`, `sentence_complexity`, `response_latency`, `emotion`, `speech_clarity`, `story_repeat_score`, `medicine_adherence`, `routine_completion`, `social_engagement` — along with the longitudinal baseline/trend output, both produced by the backend's Cognitive Baseline Engine (built in Steps 10–11 of the backend roadmap, running on-device after the Step 13 LiteRT conversion)
  - This data reaches the app via the Room database, once the backend's SQLite schema is ported/mirrored into Room — the wellness screen is a real read of real computed data, not just a single live Gemma score layered on top of fake history

### 4.4 Smart Medication Management
- ✅ Reminder scheduling (WorkManager or AlarmManager) — real
- ✅ Reminder UI + "mark as taken" — real
- 🟡 Pill identification via computer vision — hardcode: use ML Kit to just detect *that a pill is in frame* (real), but skip actual drug-recognition/database matching (fake: always returns "Pill confirmed ✅" once something is detected)
- ⛔ Drug interaction checking — skip entirely, needs a real medical database

### 4.5 Daily Routine Assistant
- ✅ Routine list + reminders (meals, hydration, exercise, sleep) — real, stored in Room
- 🟡 "Automatically adapts based on behavior" — hardcode a simple rule (e.g. if 2 reminders missed, bump next reminder's priority) rather than real adaptive ML

### 4.6 Emergency Detection
- ✅ Manual SOS button + voice command ("Call my daughter", "I fell") using Android SpeechRecognizer keyword matching — real, straightforward to build
- 🟡 Automatic fall/inactivity detection via sensors — hardcode: add a "Simulate Fall" debug button that triggers the same alert flow, for demo purposes, instead of real accelerometer-pattern detection (real sensor-based detection is a rabbit hole)

### 4.7 Emotional Well-being Companion
- ✅ Daily mood check-in UI (tap an emoji / short voice note) — real
- ✅ Gemma-generated encouragement responses — real, this is a natural extension of your companion chat
- 🟡 Games/storytelling/music — hardcode 1 simple game (e.g. a static trivia or memory-recall Q&A generated by a few canned Gemma prompts) rather than building a full games module

### 4.8 Accessibility Assistant
- ✅ Large buttons, high contrast theme, adjustable text size — real, and cheap to build well in Compose (do this properly, it's a big "visual wow" for judges)
- ✅ STT/TTS — real (already needed for companion chat, reuse it)
- 🟡 Real-time captions for arbitrary audio — hardcode to only caption your own app's AI voice output, not external calls

### 4.9 Healthcare Communication Assistant (pharmacy/IVR calls)
- ⛔ **Skip for MVP.** This needs call-audio interception (`CallScreeningService`/`AccessibilityService` over phone calls) which is complex, permission-heavy, and risky to get working in hackathon time. Mention only as a roadmap slide with a mockup screenshot.

### 4.10 Caregiver Dashboard
- 🟡 Build as a **separate React web app reading hardcoded/local JSON** for now (no live sync yet since there's no backend in Phase 1). Once Firebase is added in Phase 2, swap the JSON for real Firestore reads — no UI rework needed if you design the data shape now to match what Firestore will look like later.

### 4.11 Health Record Management
- ⛔ Skip for MVP — low demo impact relative to effort, just a form/file storage feature.

### 4.12 AI Health Insights (predictive analytics)
- ⛔ Skip real predictive modeling. If you want to show it in the pitch, hardcode one static "insight card" (e.g. "Hydration reminders missed 3x this week — consider more frequent prompts") generated by a canned Gemma prompt over the hardcoded wellness data.

### 4.13 Family Connection Hub
- ⛔ Skip video calling/photo albums (huge scope, not your differentiator). Optionally hardcode a static "Memory Timeline" screen with 3–4 sample photos + captions to visually support the Memory Timeline AI™ pitch.

### 4.14 Privacy & Ethical AI
- ✅ This one's actually easy to make "real" and it's a strong talking point: since Gemma runs fully on-device, you *genuinely* have local processing — say so explicitly in the demo. Add a simple consent toggle screen (real UI, doesn't need backend).

---

## 5. Recommended Build Order (fastest path to a demoable app)

**Backend first, then Android:** the full backend pipeline (Steps 1–11, including the Cognitive Baseline Engine) and the Gemma/MediaPipe LiteRT conversion (Step 13) need to be complete and working *before* Android UI work starts. The Android app is built against an already-working, already-converted model and database — not a placeholder — so there's no rework later when wiring up the wellness screen.

1. Complete backend Steps 1–11 (Cognitive Baseline Engine) and Step 13 (LiteRT conversion) first
2. Project scaffold + accessibility-first Compose theme (large text, high contrast)
3. Gemma/MediaPipe chat screen (your AI Daily Companion) — you've already done the model integration, so this is mostly UI wiring
4. Medication reminders (WorkManager/AlarmManager + Room) — real, straightforward, high demo value
5. Cognitive Wellness screen reading real baseline/trend data (Room, mirrored from backend schema) + live Gemma-scored "today" data point
6. Emergency SOS (manual button + voice command + "simulate fall" debug trigger)
7. Family Voice reminders using pre-recorded audio clips
8. Mood check-in + Gemma encouragement responses
9. Caregiver dashboard (React, reading local JSON)
10. Polish accessibility + consent screen last — cheap, high visual payoff

---

## 6. Core Gradle Dependencies (Phase 1, no backend yet)

```kotlin
dependencies {
    implementation("androidx.compose.ui:ui:<latest>")
    implementation("androidx.compose.material3:material3:<latest>")
    implementation("com.google.mediapipe:tasks-genai:0.10.27") // Gemma 3 1B IT
    implementation("androidx.room:room-runtime:<latest>")
    implementation("androidx.room:room-ktx:<latest>")
    ksp("androidx.room:room-compiler:<latest>")
    implementation("androidx.work:work-runtime-ktx:<latest>") // reminders/scheduling
    implementation("com.google.mlkit:object-detection:<latest>") // pill-in-frame detection
    implementation("androidx.camera:camera-camera2:<latest>")
    implementation("androidx.camera:camera-lifecycle:<latest>")
    implementation("androidx.camera:camera-view:<latest>")
}
```
No networking libraries needed yet (Retrofit/Firebase come in Phase 2).

---

## 7. Phase 2 Preview (backend, do this only after the app works standalone)

- Swap Room repositories for Firebase Firestore repositories (keep the same interface so UI doesn't change)
- Add Firebase Auth for family/caregiver login
- Add Firebase Cloud Messaging for real push alerts to caregivers
- Caregiver React dashboard switches from local JSON → Firestore reads
- Optional: Firebase Cloud Function (Python) for real cognitive-trend scoring across multiple users' data over time

---

## 8. What To Say Out Loud In The Demo/Pitch

Be upfront (judges respect this far more than pretending everything is real):
> "Gemma 3 1B IT runs fully on-device for the companion chat and the cognitive wellness scoring — the daily feature data, the longitudinal baseline, and the trend history are all real, produced by our Cognitive Baseline Engine running on-device after LiteRT conversion. Family voice reminders use pre-recorded clips rather than live voice cloning for this demo."
