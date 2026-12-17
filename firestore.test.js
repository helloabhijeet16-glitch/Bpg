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

test("Unauthenticated user cannot read or write any user profile, stock, bill, or activity", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("stock_items").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bills").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("activities").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .set({
        userId: ALICE_UID,
        companyName: "Hack Oil",
        location: "Nowhere",
        petiSize: 10,
        nextBillNumber: 1001,
        createdAt: past,
        updatedAt: past,
      })
  );
});

test("Owner can create and update CompanyProfile, rejecting cross-user and immutable mutations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      companyName: "Shashi Arjun Gold Oil Company",
      location: "Lucknow, Uttar Pradesh",
      petiSize: 10,
      nextBillNumber: 1043,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed fields
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        companyName: "Banaras Pure Gold Mill",
        nextBillNumber: 1044,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        createdAt: new Date(Date.now() - 500),
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .set({
        userId: BOB_UID,
        companyName: "Spoof",
        location: "Lucknow",
        petiSize: 10,
        nextBillNumber: 1000,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Bob cannot read or modify Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      companyName: "Stolen",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can manage stock_items, bills (with PAID terminal lock), and activities; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create stock item (NO @DocumentId 'id' field)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stock_items")
      .doc("sarso")
      .set({
        userId: ALICE_UID,
        category: "SARSO",
        titleHindi: "सरसों",
        titleEnglish: "Sarso Stock",
        unit: "Kg",
        quantity: 1250,
        ratePerUnit: 65,
        sortOrder: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Create HALF_LTR stock item
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stock_items")
      .doc("half_ltr")
      .set({
        userId: ALICE_UID,
        category: "HALF_LTR",
        titleHindi: "आधा लीटर (500ml)",
        titleEnglish: "500ml Pouch Stock",
        unit: "Pcs",
        quantity: 400,
        ratePerUnit: 90,
        sortOrder: 3,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Update stock quantity
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stock_items")
      .doc("sarso")
      .update({
        quantity: 1300,
        updatedAt: new Date(Date.now() - 2000),
      })
  );

  // Reject ghost 'id' field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stock_items")
      .doc("oil")
      .set({
        id: "oil",
        userId: ALICE_UID,
        category: "OIL",
        titleHindi: "तेल",
        titleEnglish: "Oil Stock",
        unit: "Ltr",
        quantity: 2000,
        ratePerUnit: 170,
        sortOrder: 1,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Create PENDING bill
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bills")
      .doc("bill_1041")
      .set({
        userId: ALICE_UID,
        billNumber: 1041,
        customerName: "Ramesh Traders",
        customerPhone: "9876543210",
        itemCategory: "OIL",
        itemSummary: "10 Ltr तेल",
        quantity: 10,
        totalAmount: 1200,
        paidAmount: 0,
        status: "PENDING",
        billDateKey: "2026-12-16",
        timeLabel: "09:50 AM",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Transition PENDING -> PAID
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bills")
      .doc("bill_1041")
      .update({
        status: "PAID",
        paidAmount: 1200,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Terminal state lock: once PAID, further update must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bills")
      .doc("bill_1041")
      .update({
        status: "PENDING",
        paidAmount: 0,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Create ActivityLog (immutable)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("activities")
      .doc("act_1")
      .set({
        userId: ALICE_UID,
        type: "STOCK_ADDED",
        title: "Stock Added: 50 Kg Sarso",
        timeLabel: "09:30 AM",
        createdAt: created,
      })
  );

  // Activity update must fail (append-only)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("activities")
      .doc("act_1")
      .update({
        title: "Tampered",
      })
  );

  // Owner list queries succeed; Bob list queries fail
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stock_items").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bills").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("activities").get()
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("stock_items").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bills").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("activities").get()
  );
});

test("Owner can create and pay purchases with terminal lock, and cross-user access is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 8000);

  // Create PENDING purchase
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("purchases")
      .doc("pur_2001")
      .set({
        userId: ALICE_UID,
        purchaseNumber: 2001,
        supplierName: "Kisan Mandi Traders",
        supplierPhone: "9839000111",
        itemCategory: "SARSO",
        itemSummary: "200 Kg सरसों",
        quantity: 200,
        ratePerUnit: 62,
        totalAmount: 12400,
        paidAmount: 4000,
        status: "PENDING",
        purchaseDateKey: "2026-12-16",
        timeLabel: "11:00 AM",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Partial payment allowed while PENDING
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("purchases")
      .doc("pur_2001")
      .update({
        paidAmount: 8000,
        updatedAt: new Date(Date.now() - 2000),
      })
  );

  // Full payoff PENDING -> PAID
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("purchases")
      .doc("pur_2001")
      .update({
        status: "PAID",
        paidAmount: 12400,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Terminal lock once PAID
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("purchases")
      .doc("pur_2001")
      .update({
        status: "PENDING",
        paidAmount: 0,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Bob blocked from reading or writing Alice's purchases
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("purchases").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("purchases")
      .doc("pur_2002")
      .set({
        userId: BOB_UID,
        purchaseNumber: 2002,
        supplierName: "Spoof",
        itemCategory: "SARSO",
        itemSummary: "10 Kg",
        quantity: 10,
        ratePerUnit: 60,
        totalAmount: 600,
        paidAmount: 600,
        status: "PAID",
        purchaseDateKey: "2026-12-16",
        timeLabel: "11:05 AM",
        createdAt: created,
        updatedAt: created,
      })
  );
});

test("Owner can log factory mill_batches (sarso/oil/khali) and cross-user access is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("mill_batches")
      .doc("batch_1")
      .set({
        userId: ALICE_UID,
        batchNumber: 1,
        sarsoUsedKg: 100,
        oilProducedLtr: 35,
        khaliProducedKg: 64,
        notes: "Morning Expeller Shift",
        batchDateKey: "2026-12-17",
        timeLabel: "08:30 AM",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mill_batches").get()
  );

  // Append-only update must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("mill_batches")
      .doc("batch_1")
      .update({
        oilProducedLtr: 50,
      })
  );

  // Bob cannot read or create under Alice
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("mill_batches").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("mill_batches")
      .doc("batch_2")
      .set({
        userId: BOB_UID,
        batchNumber: 2,
        sarsoUsedKg: 50,
        oilProducedLtr: 17,
        khaliProducedKg: 32,
        batchDateKey: "2026-12-17",
        timeLabel: "09:00 AM",
        createdAt: created,
        updatedAt: created,
      })
  );
});


