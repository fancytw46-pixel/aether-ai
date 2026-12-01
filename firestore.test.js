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

function buildConversationPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    title: "Quantum Computing Chat",
    personaId: "balanced",
    modelId: "gemini-3.8-flash",
    lastMessagePreview: "Explain qubits simply",
    pinned: false,
    messageCount: 2,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function buildMessagePayload(uid, overrides = {}) {
  return {
    userId: uid,
    role: "user",
    text: "Explain qubits simply",
    hasImageAttachment: false,
    modelId: "",
    createdAt: new Date(Date.now() - 1000),
    ...overrides,
  };
}

test("Unauthenticated user cannot list, read, or write conversations or messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("conversations").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("conv_1")
      .set(buildConversationPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("conv_1")
      .collection("messages")
      .get()
  );
});

test("Owner can create, list, update, and delete conversations and messages matching Kotlin models", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const convRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("conversations")
    .doc("conv_1");

  // List empty collection succeeds (must not reference existing() in allow list)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversations").get()
  );

  // Create conversation (no @DocumentId `id` field)
  await assertSucceeds(convRef.set(buildConversationPayload(ALICE_UID)));

  // Create message after parent exists
  const msgRef = convRef.collection("messages").doc("msg_1");
  await assertSucceeds(msgRef.set(buildMessagePayload(ALICE_UID)));

  // Create conversation + initial message atomically via WriteBatch
  const batch = aliceDb.batch();
  const batchConvRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("conversations")
    .doc("conv_batch");
  const batchMsgRef = batchConvRef.collection("messages").doc("msg_batch_1");
  batch.set(batchConvRef, buildConversationPayload(ALICE_UID));
  batch.set(batchMsgRef, buildMessagePayload(ALICE_UID));
  await assertSucceeds(batch.commit());

  // Allowed partial updates on conversation
  await assertSucceeds(
    convRef.update({
      pinned: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    convRef.update({
      title: "Updated Title",
      lastMessagePreview: "New preview",
      messageCount: 3,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    convRef.update({
      personaId: "coder",
      modelId: "gemini-3.5-flash-lite",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Allowed message text edit
  await assertSucceeds(
    msgRef.update({
      text: "Updated prompt text",
      modelId: "",
    })
  );

  // Delete message & conversation
  await assertSucceeds(msgRef.delete());
  await assertSucceeds(convRef.delete());
});

test("Cross-user isolation blocks Bob from reading or writing Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("conv_1")
      .set(buildConversationPayload(ALICE_UID));
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("conv_1")
      .collection("messages")
      .doc("msg_1")
      .set(buildMessagePayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceConv = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("conversations")
    .doc("conv_1");

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("conversations").get()
  );
  await assertFails(aliceConv.get());
  await assertFails(aliceConv.update({ title: "Hijacked", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceConv.delete());
  await assertFails(aliceConv.collection("messages").get());
  await assertFails(
    aliceConv.collection("messages").doc("msg_2").set(buildMessagePayload(BOB_UID))
  );
});

test("Security bounds reject ghost fields, @DocumentId id, future timestamps, invalid enums, and immutable tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const convRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("conversations")
    .doc("conv_sec");

  // Reject ghost field / @DocumentId `id`
  await assertFails(
    convRef.set(buildConversationPayload(ALICE_UID, { id: "conv_sec" }))
  );
  await assertFails(
    convRef.set(buildConversationPayload(ALICE_UID, { isAdmin: true }))
  );
  // Reject invalid personaId & modelId
  await assertFails(
    convRef.set(buildConversationPayload(ALICE_UID, { personaId: "hacker" }))
  );
  await assertFails(
    convRef.set(buildConversationPayload(ALICE_UID, { modelId: "gemini-1.5-pro" }))
  );
  // Reject future timestamp
  await assertFails(
    convRef.set(
      buildConversationPayload(ALICE_UID, {
        createdAt: new Date(Date.now() + 60000),
      })
    )
  );
  // Reject orphaned message (parent conversation does not exist)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("nonexistent_conv")
      .collection("messages")
      .doc("msg_orphan")
      .set(buildMessagePayload(ALICE_UID))
  );

  // Valid create, then test immutable tampering
  await assertSucceeds(convRef.set(buildConversationPayload(ALICE_UID)));
  await assertFails(
    convRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    convRef.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
