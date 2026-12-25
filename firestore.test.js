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
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "www.durgadevi2000@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write academy collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("enquiries").get());
  await assertFails(db.collection("announcements").get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(
    db.collection("enquiries").doc("enq_1").set({
      userId: ALICE_UID,
      fullName: "Alice",
      mobile: "9876543210",
      email: "alice@example.com",
      interestedItem: "English Master Course - Beginner",
      requestType: "APPLY",
      message: "Hello",
      status: "NEW",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User can create own profile without ADMIN role and cannot read other profiles", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Student",
      email: "alice@example.com",
      mobile: "9876543210",
      role: "STUDENT",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      fullName: "Evil Bob",
      email: "bob@example.com",
      mobile: "9876543210",
      role: "ADMIN",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());
});

test("Enquiry ownership, status lockdown, and query alignment", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();

  await assertSucceeds(
    aliceDb.collection("enquiries").doc("enq_1").set({
      userId: ALICE_UID,
      fullName: "Alice Student",
      mobile: "9876543210",
      email: "alice@example.com",
      interestedItem: "Starter Package - ₹3,500/month",
      requestType: "ACCOUNTING",
      message: "Need GST support",
      status: "NEW",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject extra @DocumentId field 'id'
  await assertFails(
    aliceDb.collection("enquiries").doc("enq_2").set({
      id: "enq_2",
      userId: ALICE_UID,
      fullName: "Alice",
      mobile: "9876543210",
      email: "alice@example.com",
      interestedItem: "Advanced Excel",
      requestType: "ENQUIRE",
      message: "Extra id test",
      status: "NEW",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered own query succeeds; unfiltered fails for non-admin
  await assertSucceeds(aliceDb.collection("enquiries").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("enquiries").get());
  await assertFails(bobDb.collection("enquiries").doc("enq_1").get());

  // Spoofed unverified admin rejected
  await assertFails(spoofedAdminDb.collection("enquiries").get());

  // Verified admin can list all and update status
  await assertSucceeds(adminDb.collection("enquiries").get());
  await assertSucceeds(
    adminDb.collection("enquiries").doc("enq_1").update({
      status: "CONTACTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Client requests prevent payment spoofing and allow owner document notes only", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertSucceeds(
    aliceDb.collection("client_requests").doc("req_1").set({
      userId: ALICE_UID,
      clientName: "Alice Enterprises",
      packageOrService: "Growth Package",
      documentNote: "Invoices ready",
      adminNote: "",
      status: "REQUESTED",
      paymentStatus: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner cannot mark payment VERIFIED
  await assertFails(
    aliceDb.collection("client_requests").doc("req_1").update({
      paymentStatus: "VERIFIED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner can update documentNote
  await assertSucceeds(
    aliceDb.collection("client_requests").doc("req_1").update({
      documentNote: "Shared October invoice list",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can mark INVOICED / VERIFIED and COMPLETED
  await assertSucceeds(
    adminDb.collection("client_requests").doc("req_1").update({
      status: "COMPLETED",
      paymentStatus: "VERIFIED",
      adminNote: "Reconciliation completed",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner locked out once COMPLETED
  await assertFails(
    aliceDb.collection("client_requests").doc("req_1").update({
      documentNote: "Post-close edit",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Only verified admin can issue certificates or publish announcements", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertFails(
    aliceDb.collection("certificates").doc("cert_1").set({
      userId: ALICE_UID,
      recipientName: "Alice",
      courseTitle: "Tally Prime",
      certificateCode: "LPA-FAKE",
      issuedDateText: "2026-12-25",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("certificates").doc("cert_1").set({
      userId: ALICE_UID,
      recipientName: "Alice",
      courseTitle: "Tally Prime",
      certificateCode: "LPA-2026-001",
      issuedDateText: "2026-12-25",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("announcements").doc("ann_1").set({
      title: "Fake",
      body: "Fake body",
      category: "GENERAL",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_1").set({
      title: "Admissions Open",
      body: "English Master batches are open.",
      category: "ADMISSION",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("announcements").get());
  await assertSucceeds(aliceDb.collection("certificates").where("userId", "==", ALICE_UID).get());
});
