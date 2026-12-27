const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_EMAIL = "patelhet.0507@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts, overrides = {}) {
  return {
    userId: uid,
    displayName: "Het Patel",
    email: "het@example.com",
    avatarEmoji: "🦚",
    preferredLanguage: "gu",
    proficiencyLevel: 0,
    learningGoal: "Speak confidently",
    dailyTargetMinutes: 10,
    onboardingCompleted: true,
    placementTestCompleted: false,
    xp: 0,
    currentLevel: 0,
    streakDays: 0,
    longestStreak: 0,
    streakFreezes: 1,
    hearts: 5,
    lastActiveDate: "2026-12-23",
    lessonsCompleted: 0,
    wordsLearned: 0,
    dailyXpToday: 0,
    dailyXpDate: "2026-12-23",
    darkTheme: false,
    soundEffects: true,
    gujaratiHints: true,
    subscriptionTier: "free",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(db.collection("leaderboard").get());
});

test("User profile CRUD respects ownership, XP delta bounds, and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Valid XP update (+50)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 50,
      dailyXpToday: 50,
      lessonsCompleted: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Tampered huge XP jump (+5000) blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 5050,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Subscription tier self-escalation blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      subscriptionTier: "pro",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user update blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacker",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 60,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid changelog acknowledgement succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastSeenChangelogVersion: "1.2.0",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Oversized changelog version rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastSeenChangelogVersion: "1".repeat(40),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Empty changelog version rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastSeenChangelogVersion: "",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user changelog acknowledgement blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      lastSeenChangelogVersion: "1.2.0",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Subcollections enforce owner isolation and Kotlin-aligned payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("l0_01").set({
      lessonId: "l0_01",
      levelIndex: 0,
      score: 100,
      xpAwarded: 45,
      attempts: 1,
      perfect: true,
      completed: true,
      completedAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedWords").doc("w_001").set({
      wordId: "w_001",
      word: "Hello",
      gujarati: "નમસ્તે",
      pronunciation: "હેલો",
      favourite: true,
      masteryLevel: 1,
      reviewCount: 1,
      nextReviewAtMs: Date.now() + 86400000,
      updatedAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedWords").doc("w_001").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("xpTransactions").doc("tx_1").set({
      amount: 45,
      source: "lesson",
      description: "Completed Alphabet A-M",
      dateKey: "2026-12-23",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("xpTransactions").doc("tx_1").delete()
  );
});

test("Leaderboard is readable by signed-in users and writable only by owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Het",
      avatarEmoji: "🦚",
      xp: 120,
      weeklyXp: 120,
      monthlyXp: 120,
      streakDays: 3,
      currentLevel: 1,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("leaderboard").get());
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      xp: 200,
      updatedAt: ts,
    })
  );
});

test("Curriculum overrides require verified admin email; spoofed unverified fails", async () => {
  const adminDb = testEnv
    .authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const ts = new Date(Date.now() - 2000);

  const payload = {
    kind: "announcement",
    title: "New Lesson Added",
    gujaratiTitle: "નવો પાઠ ઉમેર્યો",
    levelIndex: 0,
    body: "Practice greetings today!",
    gujaratiBody: "આજે અભિવાદનનો અભ્યાસ કરો!",
    active: true,
    createdBy: "admin_uid",
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(adminDb.collection("curriculumOverrides").doc("ov_1").set(payload));
  await assertFails(
    spoofDb.collection("curriculumOverrides").doc("ov_2").set({ ...payload, createdBy: "spoof_uid" })
  );
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc("other_admin_uid").set({ active: true });
  });
  const otherDb = testEnv
    .authenticatedContext("other_admin_uid", { email: "someone.else@gmail.com", email_verified: true })
    .firestore();
  await assertFails(
    otherDb.collection("curriculumOverrides").doc("ov_3").set({ ...payload, createdBy: "other_admin_uid" })
  );
  await assertFails(
    otherDb.collection("admins").doc("other_admin_uid").get()
  );
  await assertSucceeds(spoofDb.collection("curriculumOverrides").get());
});

test("appConfig/latest allows signed-in read, admin publish, rejects non-admin and http URLs", async () => {
  const adminDb = testEnv
    .authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  const validUpdate = {
    latestVersionCode: 2,
    latestVersionName: "1.1.0",
    title: "UI Overhaul & Streak Saver",
    titleGu: "નવી ડિઝાઇન અને સ્ટ્રીક સેવર",
    releaseNotesEn: "New logo, Google profile photos, and streak alerts!",
    releaseNotesGu: "નવો લોગો, ગૂગલ પ્રોફાઇલ ફોટો અને સ્ટ્રીક એલર્ટ!",
    downloadUrl: "https://ais-pre-u4wyqza3zq6moqlznqkw7f-209682524876.asia-southeast1.run.app",
    forceUpdate: false,
    contentRevision: 1,
    publishedBy: "admin_uid",
    updatedAt: ts,
  };

  await assertSucceeds(adminDb.collection("appConfig").doc("latest").set(validUpdate));
  await assertSucceeds(aliceDb.collection("appConfig").doc("latest").get());
  await assertFails(aliceDb.collection("appConfig").get());
  await assertFails(
    aliceDb.collection("appConfig").doc("latest").set({ ...validUpdate, publishedBy: ALICE_UID })
  );
  await assertFails(
    adminDb.collection("appConfig").doc("latest").set({
      ...validUpdate,
      downloadUrl: "http://insecure.example.com/app.apk",
    })
  );
});

test("generatedLevels supports owner-only infinite AI levels beyond level 5", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("generatedLevels").doc("lvl_6").set({
      levelIndex: 6,
      code: "L6",
      title: "Nuance & Diplomacy",
      titleGu: "સૂક્ષ્મતા અને મુત્સદ્દીગીરી",
      subtitle: "C1 persuasion, diplomatic phrasing, and executive clarity",
      subtitleGu: "પ્રભાવશાળી વાતચીત અને ઉચ્ચ સ્તરની અંગ્રેજી",
      gujaratiSupportPercent: 20,
      colorHex: 0xff588157,
      payloadJson: JSON.stringify({ lessons: [] }),
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("generatedLevels").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("generatedLevels").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("generatedLevels").doc("lvl_bad").set({
      levelIndex: 2,
      code: "L2",
      title: "Too low",
      titleGu: "",
      subtitle: "",
      subtitleGu: "",
      gujaratiSupportPercent: 50,
      colorHex: 0xff588157,
      payloadJson: "{}",
      createdAt: ts,
    })
  );
});

test("FCM tokens enforce strict owner isolation and schema validation", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);
  const tokenDocId = "0123456789abcdef0123456789abcdef";

  const validTokenDoc = {
    token: "fcm_sample_token_value_1234567890",
    platform: "android",
    appVersion: "1.3.0",
    versionCode: 4,
    enabledTopics: ["ey_all_releases", "ey_announcements", "ey_new_features"],
    locale: "en-US",
    deviceModel: "Google Pixel 8",
    updatedAt: ts,
  };

  // Unauthenticated cannot read or write tokens
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc(tokenDocId).set(validTokenDoc)
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc(tokenDocId).get()
  );

  // Owner can create, read, list, update, and delete own token
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc(tokenDocId).set(validTokenDoc)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc(tokenDocId).get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fcmTokens").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc(tokenDocId).update({
      enabledTopics: ["ey_all_releases"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read, list, and write are blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc(tokenDocId).get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("fcmTokens").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc(tokenDocId).set(validTokenDoc)
  );

  // Invalid platform or missing required field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc("bad_platform_id").set({
      ...validTokenDoc,
      platform: "ios",
    })
  );
  const { token: _omitted, ...missingToken } = validTokenDoc;
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc("missing_token_id").set(missingToken)
  );

  // Owner can delete token on refresh or sign-out
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc(tokenDocId).delete()
  );
});

test("UserProfile allows owner to update push notification preferences", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      notifReleases: true,
      notifAnnouncements: false,
      notifFeatures: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      notifReleases: "yes",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      notifReleases: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      notifDailyReminders: true,
      notifVocabGrammar: true,
      notifSpeakingListening: false,
      notifStreaksMilestones: true,
      notifWeeklySummary: true,
      notifLessonSuggestions: true,
      notifMaxPerDay: 2,
      quietHoursStart: 22,
      quietHoursEnd: 7,
      preferredStudyHour: 19,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      notifMaxPerDay: 10,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("notificationHistory enforces owner isolation and status-only updates", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);
  const notifId = "ai_notif_001";

  const entry = {
    notificationId: notifId,
    category: "vocab_grammar",
    title: "Quick review for 2 words",
    body: "Spend 2 minutes refreshing your due words before evening.",
    rationale: "2 saved words are due for spaced repetition today.",
    targetRoute: "vocab",
    status: "delivered",
    source: "ai_coach",
    aiModel: "gemini-3.5-flash-lite",
    dedupeKey: "vocab_grammar_2026_12_27",
    scheduledForMs: Date.now() - 2000,
    deliveredAtMs: Date.now() - 1000,
    openedAtMs: 0,
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notificationHistory").doc(notifId).set(entry)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notificationHistory").doc(notifId).set(entry)
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notificationHistory").doc(notifId).get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notificationHistory").doc(notifId).update({
      status: "opened",
      openedAtMs: Date.now() - 100,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notificationHistory").doc(notifId).update({
      title: "Tampered",
      updatedAt: new Date(Date.now() - 50),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notificationHistory").doc(notifId).delete()
  );
});




