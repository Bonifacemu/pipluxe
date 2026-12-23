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

function validTradePayload(userId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId,
    pair: "EUR/USD",
    direction: "BUY",
    entryTime: "2026-12-23 08:30",
    exitTime: "2026-12-23 11:45",
    lotSize: 0.5,
    profitLoss: 145.5,
    notes: "Clean breakout retest at London open.",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write any trade", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("trades").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("trades")
      .doc("trade_1")
      .set(validTradePayload(ALICE_UID))
  );
});

test("Owner can create, read, list, update, and delete valid trade", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("trades")
    .doc("trade_1");

  await assertSucceeds(ref.set(validTradePayload(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("trades")
      .orderBy("createdAt", "desc")
      .get()
  );

  // Partial update preserving createdAt and userId
  await assertSucceeds(
    ref.update({
      profitLoss: -62.25,
      direction: "SELL",
      notes: "Stopped out cleanly on news spike.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject mutating immutable createdAt
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject mutating immutable userId
  await assertFails(
    ref.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    ref.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Owner can create trade without optional notes or screenshotUri", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("trades")
      .doc("trade_minimal")
      .set({
        userId: ALICE_UID,
        pair: "GBP/JPY",
        direction: "SELL",
        entryTime: "2026-12-23 09:00",
        exitTime: "2026-12-23 10:15",
        lotSize: 1.25,
        profitLoss: 320.0,
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Invalid trade payloads and document IDs are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("trades");

  // @DocumentId `id` key forbidden
  await assertFails(
    col.doc("trade_with_id").set(validTradePayload(ALICE_UID, { id: "trade_with_id" }))
  );
  // Spoofed userId
  await assertFails(
    col.doc("trade_spoof").set(validTradePayload(BOB_UID))
  );
  // Invalid direction enum
  await assertFails(
    col.doc("trade_bad_dir").set(validTradePayload(ALICE_UID, { direction: "LONG" }))
  );
  // Zero / negative lot size
  await assertFails(
    col.doc("trade_zero_lot").set(validTradePayload(ALICE_UID, { lotSize: 0 }))
  );
  // Future timestamp
  await assertFails(
    col.doc("trade_future").set(
      validTradePayload(ALICE_UID, {
        createdAt: new Date(Date.now() + 60000),
      })
    )
  );
  // Oversized notes
  await assertFails(
    col.doc("trade_big_notes").set(
      validTradePayload(ALICE_UID, { notes: "x".repeat(2001) })
    )
  );
  // Invalid document ID characters
  await assertFails(
    col.doc("bad id!").set(validTradePayload(ALICE_UID))
  );
});

test("Cross-user isolation blocks reading, listing, modifying, or deleting another user's trades", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("trades")
      .doc("bob_trade")
      .set(validTradePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobRef = aliceDb
    .collection("users")
    .doc(BOB_UID)
    .collection("trades")
    .doc("bob_trade");

  await assertFails(bobRef.get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("trades").get()
  );
  await assertFails(
    bobRef.update({ profitLoss: 99999, updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(bobRef.delete());
});

test("Other collections remain closed by default deny", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("trades").get());
  await assertFails(
    aliceDb.collection("admin").doc("config").set({ enabled: true })
  );
});

test("Watchlist enforces owner-only access and strict schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  const validGold = {
    userId: ALICE_UID,
    symbol: "GC=F",
    displayCode: "XAU/USD",
    name: "Gold Futures",
    category: "COMMODITY",
    createdAt: now,
  };

  const aliceRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("watchlist")
    .doc("GC_F");

  // Owner can create, read, list, delete
  await assertSucceeds(aliceRef.set(validGold));
  await assertSucceeds(aliceRef.get());
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .orderBy("createdAt", "desc")
      .get()
  );

  // Unauthenticated and cross-user denied
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("GC_F")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("GC_F")
      .delete()
  );

  // Invalid category or extra ghost field rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("SPX")
      .set({ ...validGold, category: "CRYPTO" })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("NDX")
      .set({ ...validGold, extraField: true })
  );

  // Global stock and Kenyan NSE stock categories accepted
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("AAPL")
      .set({
        userId: ALICE_UID,
        symbol: "AAPL",
        displayCode: "AAPL",
        name: "Apple Inc.",
        category: "STOCK",
        createdAt: now,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("SCOM_KE")
      .set({
        userId: ALICE_UID,
        symbol: "SCOM.KE",
        displayCode: "SCOM",
        name: "Safaricom PLC",
        category: "KENYA_STOCK",
        createdAt: now,
      })
  );

  await assertSucceeds(aliceRef.delete());
});
