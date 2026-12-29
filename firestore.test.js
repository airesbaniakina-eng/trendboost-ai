const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_creator_1";
const BOB_UID = "bob_creator_2";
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

test("Unauthenticated users cannot read or write contents or plannedPosts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("contents").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("contents")
      .doc("c1")
      .set({
        userId: ALICE_UID,
        toolType: "SCRIPT",
        platform: "TIKTOK",
        title: "Test",
        topic: "Fitness",
        output: "Contenu",
        favorite: false,
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("plannedPosts").get()
  );
});

test("Owner can create, list, toggle favorite, update, and delete generated content", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  const contentRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("contents")
    .doc("content_1");

  await assertSucceeds(
    contentRef.set({
      userId: ALICE_UID,
      toolType: "SCRIPT",
      platform: "TIKTOK",
      title: "Hook viral productivité",
      topic: "Productivité matinale",
      output: "Voici un script de 45 secondes...",
      tone: "Dynamique",
      favorite: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List query matching Kotlin repository (orderBy createdAt desc)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("contents")
      .orderBy("createdAt", "desc")
      .get()
  );

  // Verify INSTAGRAM_REELS platform is allowed for generated scripts
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("contents")
      .doc("content_reels")
      .set({
        userId: ALICE_UID,
        toolType: "SCRIPT",
        platform: "INSTAGRAM_REELS",
        title: "Script Reels viral",
        topic: "Éclairage vidéo",
        output: "HOOK (0-3s) ...",
        tone: "Dynamique",
        favorite: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Toggle favorite partial update
  await assertSucceeds(
    contentRef.update({
      favorite: true,
      updatedAt: updated,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    contentRef.update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject ghost field / @DocumentId 'id' on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("contents")
      .doc("content_bad")
      .set({
        id: "content_bad",
        userId: ALICE_UID,
        toolType: "HASHTAGS",
        platform: "BOTH",
        title: "Bad",
        topic: "Topic",
        output: "#viral",
        favorite: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("contents")
      .doc("content_future")
      .set({
        userId: ALICE_UID,
        toolType: "IDEAS",
        platform: "YOUTUBE_SHORTS",
        title: "Future",
        topic: "Topic",
        output: "Idea",
        favorite: false,
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  // Reject invalid toolType enum
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("contents")
      .doc("content_enum")
      .set({
        userId: ALICE_UID,
        toolType: "UNKNOWN",
        platform: "TIKTOK",
        title: "Enum",
        topic: "Topic",
        output: "Out",
        favorite: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(contentRef.delete());
});

test("Cross-user access is denied for contents and plannedPosts", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("contents")
      .doc("bob_c1")
      .set({
        userId: BOB_UID,
        toolType: "DESCRIPTION",
        platform: "TIKTOK",
        title: "Bob Video",
        topic: "Cuisine",
        output: "Desc",
        favorite: false,
        createdAt: created,
        updatedAt: created,
      });
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("plannedPosts")
      .doc("bob_p1")
      .set({
        userId: BOB_UID,
        title: "Bob Post",
        platform: "YOUTUBE_SHORTS",
        scheduledDate: "2026-12-30",
        status: "IDEA",
        notes: "Notes",
        createdAt: created,
        updatedAt: created,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("contents")
      .doc("bob_c1")
      .get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("contents").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("plannedPosts")
      .doc("bob_p1")
      .update({
        status: "PUBLISHED",
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Owner can manage plannedPosts with full validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);
  const postRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("plannedPosts")
    .doc("post_1");

  await assertSucceeds(
    postRef.set({
      userId: ALICE_UID,
      title: "Top 5 outils IA 2027",
      platform: "YOUTUBE_SHORTS",
      scheduledDate: "2026-12-31",
      scheduledTime: "18:30",
      status: "SCRIPTED",
      notes: "Tourner face caméra avec sous-titres dynamiques.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Query matching Kotlin repository
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("plannedPosts")
      .orderBy("scheduledDate", "asc")
      .get()
  );

  // Status update
  await assertSucceeds(
    postRef.update({
      status: "FILMING",
      updatedAt: updated,
    })
  );

  // Full edit update
  await assertSucceeds(
    postRef.update({
      title: "Top 5 outils IA indispensables",
      platform: "TIKTOK",
      scheduledDate: "2027-01-02",
      scheduledTime: "19:00",
      status: "PUBLISHED",
      notes: "Publié avec hashtag #IA",
      updatedAt: updated,
    })
  );

  // Reject invalid date format
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("plannedPosts")
      .doc("post_bad_date")
      .set({
        userId: ALICE_UID,
        title: "Bad Date",
        platform: "TIKTOK",
        scheduledDate: "31/12/2026",
        status: "IDEA",
        notes: "",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject spoofing userId
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("plannedPosts")
      .doc("post_spoof")
      .set({
        userId: BOB_UID,
        title: "Spoof",
        platform: "TIKTOK",
        scheduledDate: "2027-01-02",
        status: "IDEA",
        notes: "",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject shadow field
  await assertFails(
    postRef.update({
      isAdmin: true,
      updatedAt: updated,
    })
  );

  await assertSucceeds(postRef.delete());
});
