# Changelog

All notable published releases of **English Yatra** are documented in this file.

This project follows [Semantic Versioning](https://semver.org/) (`MAJOR.MINOR.PATCH`).  
Only releases that have been verified and published for users appear in the release sections below. Unpublished development work must never be listed as a published release.

---

## [1.3.0] - 2026-12-27 — Immersive 3D Experience & Tactile Motion

### New Features
- **Interactive 3D Flashcard Review:** Vocabulary flashcards now flip with perspective depth and support natural swipe-right (**Easy**) and swipe-left (**Again**) gestures with subtle haptic feedback, directional color cues, and calm spark celebrations.
- **3D Drag-to-Tilt Achievement Medallions:** Unlocked badges in **Achievements** and the badge unlock popup render as sculptural beveled brass medallions that tilt smoothly as you drag them.
- **Live Audio Waveforms:** Speaking Practice adds concentric reactive halo rings and a smooth 11-bar waveform, and Bilingual Stories adds a **Listen / Stop** toggle with an animated reading strip.

### UI/UX Changes
- **Cinematic Open-Journal Opening:** Launch opens with a layered linen journal swinging open under soft warm light over a deep forest canopy; returning learners enjoy a quicker launch, and tapping skips anytime.
- **Dimensional Dashboard & Goal Ring:** The Continue Learning hero card now responds gently to touch with perspective tilt, warm shifting rim light, and a subtle open-journal motif, while the Daily Goal Ring adds recessed depth and a sweeping light sheen.
- **Celebration Sparks & Typing Motion:** Lesson completions and new badges celebrate with muted botanical and brass sparks, and Mitra AI Tutor uses a calm undulating three-dot typing indicator instead of a spinner.
- **Reduced Motion Support:** All new 3D tilts, particle bursts, and wave animations automatically calm down or turn off when your device's reduced-motion setting is enabled.

---

## [1.2.0] - 2026-12-27 — Quiet Sanctuary Redesign & What's New

### New Features
- **In-App What's New Experience:** A calm highlight sheet greets signed-in learners after each new release, summarizing what changed with a quick **Got it** action and direct link to full release history.
- **Release History Timeline:** Browse every past release in reverse chronological order from **Settings** or **More**, complete with category filters and expandable notes.
- **Cross-Device Read Sync:** Acknowledging a release syncs to your Google account so you will not see the same announcement again across phones or tablets.

### UI/UX Changes
- **Warm Quiet Sanctuary Palette:** Refreshed light mode on warm ivory with deep botanical forest, muted sage, warm terracotta, and slate-teal accents, paired with a soothing espresso-charcoal dark theme.
- **Editorial Typography:** Bundled **Instrument Serif** display headings, **Lora** reading prose for stories and vocabulary examples, and **DM Sans** body text alongside crisp **Noto Sans Gujarati**.
- **New Botanical Art & Minimal Emblem:** Replaced bright cartoon graphics with a calm botanical landscape illustration, a minimalist open-journal emblem, and a serene opening transition.
- **Cleaner Navigation & Reading Surfaces:** Switched inactive bottom/rail icons to outlined variants for clearer focus, refined story paragraphs, and softened vocabulary flashcards and lesson cards.

### Bug Fixes
- **Reliable Google Sign-In Handling:** Restored smooth auto sign-in and ensured dismissing the sign-in sheet no longer displays an error message.
- **AI Tutor & Smart Tools Access:** Resolved app verification token errors so AI Tutor, Roleplay Studio, and Smart Tools respond reliably.

---

## [1.1.0] - 2026-12-25 — Live Updates, Advancing Levels & Community

### New Features
- **Automatic In-App Update Checks:** Detects new releases on launch and offers HTTPS APK download progress with smooth in-app installation.
- **Infinite Advancing Levels (L6+):** After completing the foundational track, learners can generate new, progressively challenging AI levels beyond Level 5.
- **Study Circles:** Create or join small learning groups using an invite code to track weekly XP together and send cheers.
- **Reward Shop:** Spend earned gems on streak freezes, heart refills, and profile avatar frames.

### Improvements
- **Streak-Saver Notifications:** Added gentle daily reminders alongside evening (9 PM) and final (11 PM) streak-protection alerts that stay silent once your streak is safe for the day.
- **Home Screen Word-of-the-Day Widget:** Practice a fresh English–Gujarati word right from your Android home screen.
- **Voice & Bilingual Audio Practice:** Smoother pronunciation listening and Gujarati voice playback controls.

### Security & Performance
- **Stricter Cloud Access Rules:** Enforced owner-only protection for generated levels and verified-owner checks for live updates and curriculum announcements.

---

## [1.0.0] - 2026-12-23 — Initial Release of English Yatra

### New Features
- **Levels 0–5 Curriculum:** Structured Gujarati-to-English lessons with gradually tapering Gujarati support from beginner foundations to fluent conversation.
- **Vocabulary & Flashcards:** Searchable dictionary with pronunciation hints, favourites, and spaced-repetition flashcards.
- **Bilingual Stories & Mistakes Clinic:** Guided reading stories with slower audio playback and focused drills for common Gujarati-to-English mistakes.
- **AI Tutor & Roleplay Studio:** Interactive bilingual tutor and real-life conversation scenarios (workplace, travel, interviews, and daily life).
- **Speaking Practice & Assessments:** Microphone-based speaking drills, placement test, level exams, and shareable completion certificates.
- **Gamification & Cloud Sync:** XP, streaks, hearts, achievements, leaderboard, progress analytics, adaptive font scaling, and Google Sign-In cloud sync.

### Performance & Security
- **Per-User Data Isolation:** Every learner's progress, saved words, and history are scoped strictly to their signed-in account.

---

## Mandatory Release Workflow

For every future release cycle:

1. Record only **actual, verified changes** implemented for users in clear, non-technical language.
2. Add the new version section at the top of `CHANGELOG.md` following Semantic Versioning (`MAJOR.MINOR.PATCH`).
3. Add the matching release entry to `app/src/main/assets/changelog.json` (`"published": true` only once the release is ready to ship; keep drafts `"published": false`).
4. Update the fallback `versionCode` / `versionName` in `app/build.gradle.kts` when bumping the version.
5. Verify the **What's New** modal, **Release History** timeline, and unit tests (`./gradlew :app:testDebugUnitTest`).
6. Confirm the new release notes appear cleanly after deployment before marking the release complete.
