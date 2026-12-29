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
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

const pastDate = (offsetMs = 5000) => new Date(Date.now() - offsetMs);
const futureDate = () => new Date(Date.now() + 60000);

test("Unauthenticated users cannot read or write any user-scoped collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("studyGoals").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("studyGoals").doc("g1").set({
      title: "Revise Vectors",
      subjectId: "physics",
      targetMinutes: 45,
      priority: "HIGH",
      completed: false,
      targetDate: "2026-12-22",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("UserProfile: valid Kotlin create & update succeed; ghost keys and future timestamps fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hasan",
      examGroup: "PRE_ENGINEERING",
      examTargetDateMillis: Date.UTC(2027, 4, 15),
      dailyTargetMinutes: 180,
      studyStreak: 0,
      lastActiveDay: "2026-12-22",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserves userId & createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      examGroup: "COMPUTER_SCIENCE",
      dailyTargetMinutes: 240,
      studyStreak: 3,
      updatedAt: pastDate(1000),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(500),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Listing /users is forbidden
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyGoals").doc("g1").set({
      title: "STBB Physics Ch 2 Numericals",
      subjectId: "physics",
      chapterTitle: "Scalars and Vectors",
      targetMinutes: 60,
      priority: "HIGH",
      completed: false,
      targetDate: "2026-12-22",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("studyGoals").doc("g1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("studyGoals").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("studyGoals").doc("g1").update({
      completed: true,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("studyGoals").doc("g1").delete()
  );
});

test("ChapterProgress, StudyGoal, QuizReminder, QuizAttempt, ChatMessage, StudyNote Kotlin payloads succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(10000);

  // ChapterProgress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapterProgress").doc("phy_ch1").set({
      chapterId: "phy_ch1",
      subjectId: "physics",
      status: "IN_PROGRESS",
      progressPercent: 45,
      notes: "Dimensions & uncertainty numericals pending.",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapterProgress").doc("phy_ch1").update({
      status: "MASTERED",
      progressPercent: 100,
      notes: "All past paper questions solved.",
      updatedAt: pastDate(1000),
    })
  );

  // List empty or populated subcollection succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("chapterProgress").get());

  // Reject extra `id` field matching @DocumentId trap
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyGoals").doc("g_bad").set({
      id: "g_bad",
      title: "Bad payload",
      subjectId: "physics",
      targetMinutes: 30,
      priority: "LOW",
      completed: false,
      targetDate: "2026-12-22",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // QuizReminder
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizReminders").doc("rem_1").set({
      title: "Daily Physics MCQ Drill",
      subjectId: "physics",
      hour: 19,
      minute: 30,
      enabled: true,
      repeatDaily: true,
      requestCode: 1042,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // QuizAttempt (valid + rejects score > totalQuestions + rejects update)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("qa_1").set({
      subjectId: "physics",
      chapterTitle: "Motion",
      difficulty: "Board Standard",
      score: 4,
      totalQuestions: 5,
      assistantUsed: "JARVIS",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("qa_bad").set({
      subjectId: "physics",
      chapterTitle: "Motion",
      difficulty: "Board Standard",
      score: 6,
      totalQuestions: 5,
      assistantUsed: "JARVIS",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("qa_1").update({
      score: 5,
    })
  );

  // ChatMessageRecord
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_1").set({
      persona: "JARVIS",
      role: "USER",
      text: "Explain projectile motion from STBB Physics Ch 4 simply.",
      subjectId: "physics",
      chapterTitle: "Motion in Two Dimensions",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_future").set({
      persona: "FRIDAY",
      role: "MODEL",
      text: "Future message",
      createdAt: futureDate(),
    })
  );

  // StudyNote
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyNotes").doc("note_1").set({
      title: "Projectile Formulas",
      content: "R = (v0^2 sin 2theta)/g",
      subjectId: "physics",
      sourcePersona: "JARVIS",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // KITAB AI chat & quiz attempt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_kitab").set({
      persona: "KITAB",
      role: "USER",
      text: "Explain STBB Physics Ch 1 measurements.",
      subjectId: "physics",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("qa_kitab").set({
      subjectId: "physics",
      chapterTitle: "Self-Check OMR Sheet",
      difficulty: "Board Pattern",
      score: 14,
      totalQuestions: 17,
      assistantUsed: "KITAB",
      createdAt: ts,
    })
  );

  // CustomChapter create, toggle update, list, cross-user reject, delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customChapters").doc("cc_1").set({
      subjectId: "physics",
      title: "Revise 2024 past paper numericals",
      completed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customChapters").doc("cc_1").update({
      completed: true,
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("customChapters").get());
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("customChapters").doc("cc_1").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("customChapters").doc("cc_1").delete());

  // New examGroup values COMMERCE & HUMANITIES allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hasan",
      examGroup: "COMMERCE",
      examTargetDateMillis: Date.UTC(2027, 4, 15),
      dailyTargetMinutes: 180,
      studyStreak: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      examGroup: "HUMANITIES",
      updatedAt: pastDate(1000),
    })
  );
});
