const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-homigoca-77c1f44a-35ee-4390-9f30-238ba44656d6";
const ALICE_UID = "alice_patient_001";
const BOB_UID = "bob_patient_002";
const NURSE_UID = "sana_nurse_pro_001";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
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

test("Unauthenticated users: denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("app_config").doc("bootstrap").get());
  await assertFails(db.collection("service_zones").where("environmentMode", "==", "DEMO").get());
  await assertFails(db.collection("accounts").doc(ALICE_UID).get());
  await assertFails(db.collection("patients").where("ownerAccountUid", "==", ALICE_UID).get());
  await assertFails(db.collection("professionals").doc(NURSE_UID).get());
  await assertFails(db.collection("audit_events").doc("evt_1").set({
    actorUid: ALICE_UID,
    portalMode: "PATIENT",
    action: "ILLEGAL",
    screenId: "PA-01",
    targetEntity: "app",
    outcome: "DENIED",
    demoRecord: true,
    createdAt: pastDate(),
  }));
});

test("Idempotent bootstrap & service zones: create-once succeeds, overwrite/delete fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("app_config").doc("bootstrap").set({
    schemaVersion: 1,
    environmentMode: "DEMO",
    initializedByUid: ALICE_UID,
    initializedAt: pastDate(),
    supportedLanguages: ["en", "ur"],
    demoBannerNotice: "DEMO PROTOTYPE: Fictional data only.",
  }));

  // Reading bootstrap directly succeeds; listing app_config fails
  await assertSucceeds(bobDb.collection("app_config").doc("bootstrap").get());
  await assertFails(bobDb.collection("app_config").get());

  // Cannot update or delete bootstrap
  await assertFails(bobDb.collection("app_config").doc("bootstrap").update({
    environmentMode: "PRODUCTION",
  }));
  await assertFails(aliceDb.collection("app_config").doc("bootstrap").delete());

  // Seed a service zone and query via environmentMode filter
  await assertSucceeds(aliceDb.collection("service_zones").doc("ict-islamabad").set({
    code: "ICT-ISB",
    cityName: "Islamabad",
    provinceOrTerritory: "Islamabad Capital Territory",
    regulatorName: "IHRA",
    activeStatus: "PILOT_DEMO",
    environmentMode: "DEMO",
    createdByUid: ALICE_UID,
    createdAt: pastDate(),
  }));
  await assertSucceeds(bobDb.collection("service_zones").where("environmentMode", "==", "DEMO").get());
  await assertFails(bobDb.collection("service_zones").get());
});

test("Account lifecycle & consents: owner CRUD, immutable guards, shadow field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  // Create valid patient account (null optionals omitted)
  await assertSucceeds(aliceDb.collection("accounts").doc(ALICE_UID).set({
    uid: ALICE_UID,
    portalMode: "PATIENT",
    activePortal: "PATIENT",
    registeredPortals: ["PATIENT"],
    displayName: "Ayesha Khan",
    phoneChannel: "SMS",
    phoneVerificationMode: "DEMO_SIMULATED",
    identityStatus: "NOT_SUBMITTED",
    languageCode: "en",
    environmentMode: "DEMO",
    createdAt: created,
    updatedAt: created,
  }));

  // Partial update succeeds while preserving createdAt/uid/environmentMode
  await assertSucceeds(aliceDb.collection("accounts").doc(ALICE_UID).update({
    phoneE164Masked: "+92 3** ***4567",
    cnicMasked: "*****-*******-3",
    identityStatus: "MANUAL_REVIEW_PENDING",
    updatedAt: pastDate(500),
  }));

  // Reject immutable field tampering & unexpected shadow field & future timestamp
  await assertFails(aliceDb.collection("accounts").doc(ALICE_UID).update({
    createdAt: pastDate(100),
    updatedAt: pastDate(100),
  }));
  await assertFails(aliceDb.collection("accounts").doc(ALICE_UID).update({
    isAdmin: true,
    updatedAt: pastDate(100),
  }));
  await assertFails(aliceDb.collection("accounts").doc(ALICE_UID).update({
    languageCode: "ur",
    updatedAt: new Date(Date.now() + 60000),
  }));

  // Cross-user access & account delete blocked
  await assertFails(bobDb.collection("accounts").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("accounts").doc(ALICE_UID).delete());

  // Consents subcollection: create & list own consents succeed; update/delete blocked
  await assertSucceeds(
    aliceDb.collection("accounts").doc(ALICE_UID).collection("consents").doc("c_tos_v1").set({
      accountUid: ALICE_UID,
      category: "TERMS_OF_SERVICE",
      granted: true,
      consentVersion: "v1.0-pk",
      languageCode: "en",
      recordedAt: pastDate(),
    })
  );
  await assertSucceeds(aliceDb.collection("accounts").doc(ALICE_UID).collection("consents").get());
  await assertFails(
    aliceDb.collection("accounts").doc(ALICE_UID).collection("consents").doc("c_tos_v1").update({
      granted: false,
    })
  );
  await assertFails(bobDb.collection("accounts").doc(ALICE_UID).collection("consents").get());
});

test("Patient profiles & filtered list query: owner isolation enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(8000);

  await assertSucceeds(aliceDb.collection("patients").doc("pat_alice_self").set({
    ownerAccountUid: ALICE_UID,
    fullName: "Ayesha Khan",
    relationshipToOwner: "SELF",
    ageBand: "ADULT",
    preferredLanguage: "en",
    passportReady: true,
    identityStatus: "MANUAL_REVIEW_PENDING",
    cnicMasked: "*****-*******-3",
    environmentMode: "DEMO",
    createdAt: created,
    updatedAt: created,
  }));

  // Filtered query matching Kotlin repository succeeds; unfiltered list fails
  await assertSucceeds(aliceDb.collection("patients").where("ownerAccountUid", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("patients").get());
  await assertFails(bobDb.collection("patients").where("ownerAccountUid", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("patients").doc("pat_alice_self").get());
});

test("Professional private profile & audit events: private address protected, audit append-only", async () => {
  const nurseDb = testEnv.authenticatedContext(NURSE_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(5000);

  await assertSucceeds(nurseDb.collection("professionals").doc(NURSE_UID).set({
    ownerAccountUid: NURSE_UID,
    legalName: "Sana Tariq, RN",
    selectedRoles: ["REGISTERED_NURSE"],
    registrationScopeNote: "Account registration does not grant clinical practice without verified credentials.",
    realFacePhotoAttached: true,
    facePhotoUriHint: "picker://demo_face_photo",
    serviceZones: ["ICT-ISB"],
    languages: ["en", "ur"],
    yearsExperience: 6,
    profileSummary: "Home nursing care specialist within PNMC scope.",
    privateAddressConfidential: "House 14, Street 9, F-8/3, Islamabad",
    verificationStatus: "INCOMPLETE",
    environmentMode: "DEMO",
    createdAt: created,
    updatedAt: created,
  }));

  // Patient cannot read professional's private record containing residential address
  await assertFails(aliceDb.collection("professionals").doc(NURSE_UID).get());
  await assertFails(aliceDb.collection("professionals").get());

  // Audit event creation succeeds; mutation & deletion blocked
  await assertSucceeds(nurseDb.collection("audit_events").doc("evt_pro_001").set({
    actorUid: NURSE_UID,
    portalMode: "PROFESSIONAL",
    action: "PRO_IDENTITY_SAVED",
    screenId: "PR-04",
    targetEntity: `professionals/${NURSE_UID}`,
    outcome: "SUCCESS",
    demoRecord: true,
    createdAt: pastDate(),
  }));
  await assertSucceeds(nurseDb.collection("audit_events").where("actorUid", "==", NURSE_UID).get());
  await assertFails(nurseDb.collection("audit_events").doc("evt_pro_001").update({ outcome: "DENIED" }));
  await assertFails(nurseDb.collection("audit_events").doc("evt_pro_001").delete());
  await assertFails(aliceDb.collection("audit_events").doc("evt_pro_001").get());
});
