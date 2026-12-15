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
const ADMIN_UID = "admin_999";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = () => new Date(Date.now() - 5000);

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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("quizzes").where("published", "==", true).get());
  await assertFails(unauthDb.collection("leaderboard").where("totalPoints", ">=", 0).get());
  await assertFails(unauthDb.collection("announcements").where("active", "==", true).get());
});

test("User profile isolation, shadow update rejection, and bounded stats update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate();

  const validProfile = {
    userId: ALICE_UID,
    displayName: "Alice Scholar",
    email: "alice@example.com",
    bio: "Physics enthusiast",
    totalPoints: 0,
    quizzesAttempted: 0,
    quizzesCompleted: 0,
    bestScore: 0,
    averageScore: 0,
    currentStreak: 0,
    longestStreak: 0,
    completedCategories: [],
    unlockedAchievements: [],
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile));

  // Cross-user PII read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: pastDate() }));

  // Shadow update with ghost field or role escalation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      isAdmin: true,
      updatedAt: pastDate(),
    })
  );

  // Legitimate profile edit succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      bio: "Loves astrophysics",
      updatedAt: pastDate(),
    })
  );

  // Legitimate bounded stats update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalPoints: 150,
      quizzesAttempted: 1,
      quizzesCompleted: 1,
      bestScore: 95,
      averageScore: 95,
      currentStreak: 1,
      longestStreak: 1,
      lastQuizDate: "2026-12-14",
      completedCategories: ["Physics"],
      unlockedAchievements: ["first_quiz"],
      updatedAt: pastDate(),
    })
  );

  // Excessive point jump (> 5000) rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalPoints: 99999,
      updatedAt: pastDate(),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Quiz attempts are owner-scoped and immutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("att_1").set({
      userId: ALICE_UID,
      quizId: "quiz_physics_1",
      quizTitle: "Classical Mechanics",
      category: "Physics",
      difficulty: "MEDIUM",
      score: 80,
      totalMarks: 100,
      correctCount: 4,
      incorrectCount: 1,
      unansweredCount: 0,
      totalQuestions: 5,
      percentage: 80,
      timeTakenSeconds: 95,
      performanceLevel: "Very Good!",
      createdAt: ts,
    })
  );

  // Owner list succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
  // Bob denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
  // Update rejected (immutable)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("att_1").update({ score: 100 })
  );
});

test("Notifications allow owner read, read-status update, and block cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      userId: ALICE_UID,
      title: "Achievement Unlocked!",
      message: "You completed your first quiz.",
      type: "ACHIEVEMENT",
      read: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({
      read: true,
      updatedAt: pastDate(),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());
});

test("Leaderboard enforces filtered query, non-PII schema, and anti-tamper points", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Alice",
      totalPoints: 200,
      quizzesCompleted: 2,
      currentStreak: 2,
      bestScore: 90,
      badgesCount: 2,
      updatedAt: ts,
    })
  );

  // Filtered query succeeds, unfiltered query fails
  await assertSucceeds(aliceDb.collection("leaderboard").where("totalPoints", ">=", 0).get());
  await assertFails(aliceDb.collection("leaderboard").get());

  // Bob cannot modify Alice's leaderboard score
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      totalPoints: 0,
      updatedAt: pastDate(),
    })
  );

  // Alice cannot jump 10000 points at once
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      totalPoints: 10000,
      updatedAt: pastDate(),
    })
  );
});

test("Quizzes & Questions RBAC, Email Spoofing prevention, and playCount bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: "juttburhan386@gmail.com",
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "juttburhan386@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = pastDate();

  // Spoofed unverified email cannot create announcement or featured quiz
  await assertFails(
    spoofedAdminDb.collection("announcements").doc("ann_1").set({
      title: "Fake Admin",
      body: "Spoof",
      authorId: "spoof_1",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Normal user cannot mark quiz as featured
  await assertFails(
    aliceDb.collection("quizzes").doc("quiz_1").set({
      creatorId: ALICE_UID,
      creatorName: "Alice",
      title: "AI Quantum Quiz",
      description: "Test quantum basics",
      category: "Physics",
      difficulty: "HARD",
      durationMinutes: 10,
      totalMarks: 50,
      questionCount: 1,
      published: true,
      featured: true,
      dailyChallenge: false,
      aiGenerated: true,
      playCount: 0,
      ratingAvg: 0,
      ratingCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Normal user creating own non-featured quiz succeeds
  await assertSucceeds(
    aliceDb.collection("quizzes").doc("quiz_1").set({
      creatorId: ALICE_UID,
      creatorName: "Alice",
      title: "AI Quantum Quiz",
      description: "Test quantum basics",
      category: "Physics",
      difficulty: "HARD",
      durationMinutes: 10,
      totalMarks: 50,
      questionCount: 1,
      published: true,
      featured: false,
      dailyChallenge: false,
      aiGenerated: true,
      playCount: 0,
      ratingAvg: 0,
      ratingCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Creator adds question
  await assertSucceeds(
    aliceDb.collection("quizzes").doc("quiz_1").collection("questions").doc("q_1").set({
      quizId: "quiz_1",
      creatorId: ALICE_UID,
      published: true,
      prompt: "What is Planck's constant symbol?",
      type: "MCQ",
      options: ["h", "c", "G", "k"],
      correctIndices: [0],
      explanation: "h denotes Planck's constant.",
      marks: 10,
      orderIndex: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered published query succeeds; unfiltered query fails for normal users
  await assertSucceeds(bobDb.collection("quizzes").where("published", "==", true).get());
  await assertFails(bobDb.collection("quizzes").get());

  // Bob can increment playCount by +1 on published quiz, but cannot edit title or jump playCount by +100
  await assertSucceeds(
    bobDb.collection("quizzes").doc("quiz_1").update({
      playCount: 1,
      ratingAvg: 5,
      ratingCount: 1,
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    bobDb.collection("quizzes").doc("quiz_1").update({
      playCount: 100,
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    bobDb.collection("quizzes").doc("quiz_1").update({
      title: "Hijacked Quiz",
      updatedAt: pastDate(),
    })
  );

  // Verified Admin can feature quiz and post announcement
  await assertSucceeds(
    adminDb.collection("quizzes").doc("quiz_1").update({
      featured: true,
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_1").set({
      title: "Daily Physics Marathon",
      body: "Double streak points today!",
      authorId: ADMIN_UID,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("announcements").where("active", "==", true).get());
});
