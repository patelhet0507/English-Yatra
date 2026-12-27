# English Yatra — અંગ્રેજી યાત્રા

A bilingual **Gujarati → English** learning Android app built with Kotlin, Jetpack Compose, Material 3, and Firebase. Designed with a calm sage, warm cream, and terracotta palette, **English Yatra** helps Gujarati speakers master everyday and professional English through structured lessons, voice practice, AI roleplay, and smart progress tracking.

---

## Highlights & Features

- **Structured + Infinite Advancing Levels**
  - Built-in progressive curriculum from **Level 0 (Foundations)** through **Level 5 (Fluency)** with gradually tapering Gujarati support.
  - Dynamically generates new, increasingly advanced levels (`L6+`) as learners progress, powered by **Firebase AI Logic (Gemini)**.
- **Interactive Lessons, Stories & Assessments**
  - Bite-sized lessons, bilingual stories, level assessments, and a **Mistakes Clinic** for targeted review.
  - Printable/shareable completion certificates and a **Home Screen Word-of-the-Day Widget**.
- **Voice Practice & Roleplay Studio**
  - Real-time speech recognition with live audio-level waveform feedback, pronunciation practice, and natural bilingual Text-to-Speech (Gujarati & English).
  - Real-world conversation roleplays (interviews, travel, cafe, workplace, and more).
- **AI Tutor & Smart Learning Tools**
  - Bilingual English–Gujarati tutor, grammar coach, sentence translator, and vocabulary builder with saved word flashcards.
- **Motivating Gamification & Social Learning**
  - Daily XP goals, streak tracking & streak freezes, gems, achievements, **Reward Shop**, **Study Circles**, and a live **Leaderboard**.
  - **Dynamic Mood Logo**: The animated app mascot shifts across five live moods (`Celebrating`, `Happy`, `Calm`, `Worried`, `Urgent`) based on daily XP and streak status.
- **Streak-Protection Notifications**
  - Daily reminder, evening warning (9 PM), and final streak-saver alert (11 PM) with Doze-friendly rescheduling and quick Android settings shortcuts.
- **Google Account Sync & Access Control**
  - Google Sign-In via Jetpack **Credential Manager** syncing your profile photo, progress, words, and streaks in **Cloud Firestore** with per-user security rules.
  - Owner-restricted **Admin Studio** for live announcements, content updates, and report moderation.
- **Automatic In-App GitHub Releases Updater**
  - Checks [`patelhet0507/English-Yatra` Releases](https://github.com/patelhet0507/English-Yatra/releases) on launch and automatically prompts users with live download progress and in-app APK installation.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, adaptive Compact / Medium / Expanded navigation (`NavigationBar` & `NavigationRail`)
- **Architecture:** MVVM with `ViewModel`, Kotlin Coroutines, and `StateFlow` (`collectAsStateWithLifecycle`)
- **Backend & AI:** Firebase Authentication (Google Sign-In via Credential Manager), Cloud Firestore, Firebase App Check, Firebase AI Logic (`Firebase.ai`)
- **Media & Utilities:** Coil, Android `SpeechRecognizer` & `TextToSpeech`, `AlarmManager`, `FileProvider`, `AppWidgetProvider`
- **CI/CD:** GitHub Actions (`.github/workflows/android-release.yml`)

---

## Project Structure

```text
├── .github/workflows/
│   └── android-release.yml      # Auto-builds APK & publishes GitHub Release on push to main
├── app/
│   ├── build.gradle.kts         # App dependencies, signing configs, dynamic CI versioning
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/
│       │   ├── MainActivity.kt
│       │   ├── core/            # Auth, GitHubReleaseUpdater, AppUpdateManager, Speech, Reminders, Widgets
│       │   ├── data/            # Firestore models, repositories, curriculum catalog, Gemini tutor
│       │   └── ui/              # Theme, reusable components, ViewModels, 20 Compose screens
│       └── res/                 # Vector drawables, adaptive launcher icon, notification icons, XML
├── firestore.rules              # Zero-trust Firestore security rules
├── firestore.test.js            # Security rules emulator tests
└── firebase-blueprint.json      # Firestore schema blueprint
```

---

## Automatic Builds & In-App Updates (CI/CD)

Every push to `main` triggers **`.github/workflows/android-release.yml`**, which:
1. Increments `APP_VERSION_CODE` and `APP_VERSION_NAME` (`1.0.<run_number + 1>`).
2. Builds a signed APK and uploads it as a release asset on **GitHub Releases**.
3. The Android app detects the new release automatically on startup (no manual admin intervention required), downloads the APK over HTTPS with progress, and launches Android's installer.

### Required GitHub Repository Secrets

Add these under **Settings → Secrets and variables → Actions → Repository secrets**:

1. **`GOOGLE_SERVICES_JSON`** *(Required)*  
   Full JSON contents of your Firebase `google-services.json` for `com.aistudio.englishyatra.kxmpzq`.

2. **App Signing Secrets** *(Choose one option so every update installs cleanly over the previous version)*:
   - **Option A — Release Upload Keystore (Recommended):**
     - `RELEASE_KEYSTORE_BASE64`: Base64-encoded `.jks` keystore file (alias `upload`)
     - `STORE_PASSWORD`: Keystore password
     - `KEY_PASSWORD`: Key password
   - **Option B — Debug Keystore:**
     - `DEBUG_KEYSTORE_BASE64`: Base64-encoded `debug.keystore` (alias `androiddebugkey`, password `android`)

   *If no signing secret is provided, the workflow generates and caches a fallback `debug.keystore` automatically.*

> **Note for Google Sign-In:** Make sure the **SHA-1** certificate fingerprint of whichever keystore you use in GitHub Actions is added in **Firebase Console → Project Settings → Your Android app → Add fingerprint**.

> **Distribution Note:** Direct in-app APK downloading and installation is intended for direct/sideloaded APK distribution outside Google Play. For Google Play Store releases, use Play Store distribution instead of self-updating APKs.

---

## Local Build & Rules Testing

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew :app:testDebugUnitTest

# Test Firestore security rules (with Firebase Emulator)
node --test firestore.test.js
```
