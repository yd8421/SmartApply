const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write any RemotePulse collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("resumes").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("applications").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      dailyGoal: 5,
      retentionDays: 30,
      autoDeleteOld: false,
      filtersConfigured: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("UserProfile: owner create with workspaceName & preferredExperienceLevel, validation, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      workspaceName: "Alice Remote Studio",
      preferredExperienceLevel: "SENIOR",
      targetRoles: ["AI / ML / Agent Developer", "Golang / Backend"],
      onboardingCompleted: true,
      technicalVersatility: "Built distributed Go + Kotlin microservices",
      versatilityTags: ["Kotlin", "Go", "Kubernetes"],
      preferredCategories: ["Software & Engineering", "DevOps & Cloud"],
      preferredJobTypes: ["Full-Time"],
      preferredRegion: "Worldwide",
      dailyGoal: 8,
      retentionDays: 60,
      autoDeleteOld: true,
      filtersConfigured: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      workspaceName: "Alice Staff Search",
      preferredExperienceLevel: "STAFF_LEAD",
      targetRoles: ["Staff Engineer"],
      retentionDays: 30,
      autoDeleteOld: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid preferredExperienceLevel rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredExperienceLevel: "SUPER_GURU",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject ghost field
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      dailyGoal: 5,
      retentionDays: 30,
      autoDeleteOld: false,
      filtersConfigured: false,
      isAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      dailyGoal: 10,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("BaseResume & TailoredResume: spectrum, experienceLevel, healthStatus validation & @DocumentId rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("resumes")
      .doc("res_1")
      .set({
        userId: ALICE_UID,
        title: "Senior Android & Cloud Engineer",
        fileName: "resume_2026.txt",
        rawText: "Senior Android Engineer with 7+ years delivering Kotlin, Jetpack Compose, Docker, Agile CI/CD, and automated testing systems across remote teams.",
        experienceLevel: "SENIOR",
        extractedSkills: ["Kotlin", "Jetpack Compose", "Docker", "Agile", "Unit Testing"],
        spectrumCategories: ["CORE_DOMAIN", "TOOLS_PLATFORMS", "METHODOLOGY_COLLAB", "QUALITY_IMPACT"],
        healthStatus: "READY",
        auditIssues: [],
        summary: "Senior mobile & systems engineer.",
        primaryResume: true,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Invalid experienceLevel rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("resumes")
      .doc("res_invalid_level")
      .set({
        userId: ALICE_UID,
        title: "Invalid Level Resume",
        fileName: "bad.txt",
        rawText: "Valid resume text with enough characters for testing validation.",
        experienceLevel: "NINJA",
        extractedSkills: ["Kotlin"],
        spectrumCategories: ["CORE_DOMAIN"],
        healthStatus: "MISALIGNED",
        auditIssues: ["Narrow skill spectrum."],
        primaryResume: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Invalid healthStatus rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("resumes")
      .doc("res_invalid_health")
      .set({
        userId: ALICE_UID,
        title: "Invalid Health Resume",
        fileName: "bad2.txt",
        rawText: "Valid resume text with enough characters for testing validation.",
        experienceLevel: "MID",
        extractedSkills: ["Kotlin"],
        spectrumCategories: ["CORE_DOMAIN"],
        healthStatus: "PERFECT",
        auditIssues: [],
        primaryResume: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject payload containing redundant `id` key
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("resumes")
      .doc("res_bad")
      .set({
        id: "res_bad",
        userId: ALICE_UID,
        title: "Bad Resume",
        fileName: "bad.txt",
        rawText: "Some resume text here that is long enough.",
        experienceLevel: "MID",
        extractedSkills: ["Kotlin"],
        spectrumCategories: ["CORE_DOMAIN"],
        healthStatus: "MISALIGNED",
        primaryResume: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  // List query succeeds for owner, fails for other user
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("resumes").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("resumes").get()
  );

  // Saved custom resume create & list
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tailoredResumes")
      .doc("tail_1")
      .set({
        userId: ALICE_UID,
        baseResumeId: "res_1",
        jobId: "remotive_9981",
        jobTitle: "Senior Kotlin Remote Engineer",
        companyName: "Stripe",
        jobUrl: "https://remotive.com/remote-jobs/9981",
        tailoredSummary: "Custom resume highlighting remote payments & Kotlin experience.",
        highlightedSkills: ["Kotlin", "Coroutines", "Distributed Systems"],
        customizedBullets: ["Architected resilient offline-first payment sync engine."],
        versatilityBridgeNote: "Leveraged Go backend experience to bridge server integration requirement.",
        fullMarkdownText: "# Custom Resume\n\n## Summary\n...",
        estimatedMatchScore: 92,
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("JobApplication: round tracking, outcome feedback, status validation, and old-job dismissal", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("applications")
      .doc("app_google_1")
      .set({
        userId: ALICE_UID,
        jobId: "remotive_101",
        jobTitle: "Staff Android Engineer (Remote)",
        companyName: "Google",
        jobUrl: "https://careers.google.com/jobs/101",
        sourceName: "Remotive",
        remoteScope: "USA Remote",
        salaryText: "$180k - $240k",
        tailoredResumeId: "tail_1",
        matchScore: 91,
        appliedDateKey: "2026-11-30",
        appliedAtEpochMs: Date.now() - 5000,
        rounds: [
          { title: "Recruiter Phone Screen", status: "COMPLETED", roundOrder: 1, done: true, insightTip: "Clarify scope clearly." },
          { title: "Technical Coding Screen", status: "IN_PROGRESS", roundOrder: 2, done: false, insightTip: "Practice DSA graphs & trees." },
          { title: "System Design Interview", status: "YET_TO_START", roundOrder: 3, done: false, insightTip: "Discuss trade-offs and scaling." },
        ],
        totalCompanyRounds: 3,
        activeRoundTitle: "Technical Coding Screen",
        activeRoundStatus: "IN_PROGRESS",
        roundTitlesExtracted: true,
        outcomeStatus: "ACTIVE",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Update round status to REJECTED with positive reaffirmation feedback
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("applications")
      .doc("app_google_1")
      .update({
        rounds: [
          { title: "Recruiter Phone Screen", status: "COMPLETED", roundOrder: 1, done: true, insightTip: "Clarify scope clearly." },
          { title: "Technical Coding Screen", status: "REJECTED", roundOrder: 2, done: false, insightTip: "Practice DSA graphs & trees." },
          { title: "System Design Interview", status: "YET_TO_START", roundOrder: 3, done: false, insightTip: "Discuss trade-offs and scaling." },
        ],
        activeRoundTitle: "Technical Coding Screen",
        activeRoundStatus: "REJECTED",
        outcomeStatus: "REJECTED",
        failedRoundTitle: "Technical Coding Screen",
        outcomeFeedback: "Reaching Google's technical screen is a strong achievement. Focus on dry-running edge cases and speaking through time complexity.",
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Invalid outcomeStatus must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("applications")
      .doc("app_google_1")
      .update({
        outcomeStatus: "MAYBE",
        updatedAt: new Date(Date.now() - 100),
      })
  );

  // Invalid round status must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("applications")
      .doc("app_google_1")
      .update({
        activeRoundStatus: "INVALID_STATUS",
        updatedAt: new Date(Date.now() - 100),
      })
  );

  // Future timestamp must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("applications")
      .doc("app_future")
      .set({
        userId: ALICE_UID,
        jobTitle: "Future Role",
        companyName: "FutureCo",
        appliedDateKey: "2026-11-30",
        appliedAtEpochMs: Date.now(),
        rounds: [{ title: "Round 1", status: "IN_PROGRESS", roundOrder: 1, done: false }],
        activeRoundTitle: "Round 1",
        activeRoundStatus: "IN_PROGRESS",
        roundTitlesExtracted: false,
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  // Bob cannot delete Alice's application; Alice can delete/dismiss her own old application
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("applications")
      .doc("app_google_1")
      .delete()
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("applications")
      .doc("app_google_1")
      .delete()
  );
});
