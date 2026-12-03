const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");
const crypto = require("node:crypto");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function deriveVaultId(channel, identifier, secretCode) {
  return crypto
    .createHash("sha256")
    .update(`mnotes:v1:${channel}:${identifier}:${secretCode}`)
    .digest("hex");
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write user backups or recovery vaults", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const vaultId = deriveVaultId("phone", "+201001234567", "SECRET99");

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backups").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backups").doc("latest").set({
      userId: ALICE_UID,
      email: "alice@gmail.com",
      phoneNumber: "+201001234567",
      deviceLabel: "Pixel",
      exerciseCount: 1,
      supplyCount: 1,
      exercises: [],
      supplies: [],
      settings: {},
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unauthDb.collection("recovery_vaults").doc(vaultId).get());
});

test("Authenticated owner can create, list, and update own backup while rejecting cross-user and ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const backupRef = aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("latest");
  await assertSucceeds(
    backupRef.set({
      userId: ALICE_UID,
      email: "alice@gmail.com",
      phoneNumber: "+201001234567",
      deviceLabel: "M Notes Android",
      exerciseCount: 1,
      supplyCount: 1,
      exercises: [{ name: "Bench Press", hour: 7, minute: 30, isDone: true }],
      supplies: [{ name: "Creatine", note: "5g", isArrived: true }],
      settings: { refreshRate: "HZ_120", ringtoneMode: "PULSATING_CHIME" },
      createdAt: created,
      updatedAt: created,
    })
  );

  // List own subcollection succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").get()
  );

  // Partial update preserving createdAt succeeds
  await assertSucceeds(
    backupRef.update({
      exerciseCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user access fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("backups").doc("latest").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("backups").get()
  );

  // Ghost field & createdAt mutation rejected
  await assertFails(
    backupRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("bad").set({
      userId: ALICE_UID,
      email: "alice@gmail.com",
      phoneNumber: "",
      deviceLabel: "Device",
      exerciseCount: 0,
      supplyCount: 0,
      exercises: [],
      supplies: [],
      settings: {},
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Recovery vault denies list queries, allows exact hash lookup, and restricts mutation to ownerUid", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const vaultId = deriveVaultId("gmail", "alice@gmail.com", "MNOTE2026");

  // Create vault as Alice
  await assertSucceeds(
    aliceDb.collection("recovery_vaults").doc(vaultId).set({
      ownerUid: ALICE_UID,
      recoveryType: "GMAIL",
      maskedHint: "a***@gmail.com",
      exercises: [{ name: "Lat Pulldown", hour: 17, minute: 0, isDone: false }],
      supplies: [{ name: "Water", note: "3L", isArrived: false }],
      settings: { alertDisplayMode: "FULL_SCREEN" },
      createdAt: created,
      updatedAt: created,
    })
  );

  // Listing recovery_vaults is strictly forbidden
  await assertFails(aliceDb.collection("recovery_vaults").get());
  await assertFails(bobDb.collection("recovery_vaults").get());

  // Exact cryptographic lookup with secret code succeeds when signed in
  await assertSucceeds(bobDb.collection("recovery_vaults").doc(vaultId).get());

  // Non-owner cannot overwrite or delete Alice's recovery vault
  await assertFails(
    bobDb.collection("recovery_vaults").doc(vaultId).update({
      maskedHint: "hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("recovery_vaults").doc(vaultId).delete());
});
