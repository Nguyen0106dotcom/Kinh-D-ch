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

test("Unauthenticated user cannot read, list, or write readings or bookmarks", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/readings`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/bookmarks`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/readings`).doc("r1").set({
      userId: ALICE_UID,
      question: "Hỏi về công việc năm nay",
      method: "THREE_COINS",
      primaryHexagramNumber: 1,
      transformedHexagramNumber: 44,
      mutualHexagramNumber: 1,
      lines: [9, 7, 7, 7, 7, 7],
      movingLineIndices: [1],
      notes: "",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: valid DivinationReading create, list, partial update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty subcollection list succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("readings").get());

  // Valid create payload (no @DocumentId 'id' field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_1").set({
      userId: ALICE_UID,
      question: "Khởi sự dự án mới có thuận lợi không?",
      method: "THREE_COINS",
      primaryHexagramNumber: 1,
      transformedHexagramNumber: 44,
      mutualHexagramNumber: 1,
      lines: [9, 7, 7, 7, 7, 7],
      movingLineIndices: [1],
      notes: "Hào Sơ Cửu: Tiềm long vật dụng.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update (only question, notes, updatedAt)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_1").update({
      question: "Khởi sự dự án mới trong quý này",
      notes: "Cần kiên nhẫn chờ thời cơ.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost 'id' field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_2").set({
      id: "reading_2",
      userId: ALICE_UID,
      question: "Hỏi về gia đạo",
      method: "MEI_HUA",
      primaryHexagramNumber: 37,
      transformedHexagramNumber: 37,
      mutualHexagramNumber: 64,
      lines: [7, 8, 7, 8, 7, 7],
      movingLineIndices: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable hexagramNumber mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_1").update({
      primaryHexagramNumber: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid hexagram number (65) or future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_3").set({
      userId: ALICE_UID,
      question: "Test",
      method: "QUICK_CAST",
      primaryHexagramNumber: 65,
      transformedHexagramNumber: 1,
      mutualHexagramNumber: 1,
      lines: [7, 7, 7, 7, 7, 7],
      movingLineIndices: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_4").set({
      userId: ALICE_UID,
      question: "Future timestamp test",
      method: "QUICK_CAST",
      primaryHexagramNumber: 1,
      transformedHexagramNumber: 1,
      mutualHexagramNumber: 1,
      lines: [7, 7, 7, 7, 7, 7],
      movingLineIndices: [],
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Delete succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_1").delete()
  );
});

test("Authenticated owner: valid HexagramBookmark create, partial update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("hex_15").set({
      userId: ALICE_UID,
      hexagramNumber: 15,
      personalNote: "Quẻ Địa Sơn Khiêm - giữ lòng khiêm cung.",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("hex_15").update({
      personalNote: "Cập nhật ghi chú chiêm nghiệm về đức Khiêm.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("hex_15").update({
      hexagramNumber: 16,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("hex_15").delete()
  );
});

test("Cross-user isolation: Alice cannot read, list, create, update, or delete Bob's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).collection("readings").doc("bob_r1").set({
      userId: BOB_UID,
      question: "Bob's private question",
      method: "THREE_COINS",
      primaryHexagramNumber: 11,
      transformedHexagramNumber: 11,
      mutualHexagramNumber: 54,
      lines: [7, 7, 7, 8, 8, 8],
      movingLineIndices: [],
      notes: "Private",
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("readings").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("readings").doc("bob_r1").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("readings").doc("bob_r1").update({
      notes: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("readings").doc("bob_r1").delete());
});
