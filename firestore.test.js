const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Marwan Guide",
    preferredLanguage: "en",
    currentStopOrder: 1,
    autoNarrate: true,
    tourSeeded: true,
    visitedStopIds: ["stop_01"],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validStop(uid, ts) {
  return {
    userId: uid,
    orderIndex: 1,
    titleEn: "Al-Sayeda Nafisa Mosque",
    titleAr: "مسجد السيدة نفيسة",
    subtitleEn: "Start Point of El Ashraf Street",
    subtitleAr: "نقطة البداية في شارع الأشراف",
    eraEn: "Abbasid / Modern Revival",
    eraAr: "العصر العباسي / التجديد الحديث",
    descriptionEn: "Historic shrine and mosque marking the beginning of the street.",
    descriptionAr: "مقام ومسجد تاريخي يمثل بداية مسار شارع الأشراف.",
    narrationEn: "Welcome to our tour starting at Al-Sayeda Nafisa!",
    narrationAr: "أهلاً بكم في جولتنا من أمام مسجد السيدة نفيسة!",
    mapX: 0.53,
    mapY: 0.19,
    heroDrawableKey: "stop_01_sayeda_nafisa",
    heroCustomUri: "",
    heroHidden: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validMedia(uid, stopId, ts) {
  return {
    userId: uid,
    stopId: stopId,
    mediaType: "LANGUAGE_FILE",
    titleEn: "Bilingual Script",
    titleAr: "النص ثنائي اللغة",
    captionEn: "Guide notes",
    captionAr: "ملاحظات المرشد",
    uri: "",
    mimeType: "text/plain",
    languageCode: "bilingual",
    textContent: "EN: Welcome!\nAR: أهلاً بكم!",
    orderIndex: 0,
    createdAt: ts,
    updatedAt: ts,
  };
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write any user profile, stop, or media", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("stops").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("stops").doc("stop_01").set(validStop(ALICE_UID, ts))
  );
});

test("Authenticated owner can create, update, list, and delete profile, stops, and media", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "ar",
      currentStopOrder: 3,
      updatedAt: updated,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stops").doc("stop_01").set(validStop(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stops").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stops").doc("stop_01").update({
      titleEn: "Al-Sayeda Nafisa Mosque (Updated)",
      updatedAt: updated,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stops")
      .doc("stop_01")
      .collection("media")
      .doc("media_01")
      .set(validMedia(ALICE_UID, "stop_01", created))
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stops")
      .doc("stop_01")
      .collection("media")
      .get()
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stops")
      .doc("stop_01")
      .collection("media")
      .doc("media_01")
      .update({
        textContent: "Updated bilingual transcript",
        updatedAt: updated,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stops")
      .doc("stop_01")
      .collection("media")
      .doc("media_01")
      .delete()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stops").doc("stop_01").delete()
  );
});

test("Security bounds reject cross-user access, ghost fields, future timestamps, and orphan media", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stops").doc("stop_01").set(validStop(ALICE_UID, created))
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("stops").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("stops").doc("stop_01").update({
      titleEn: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow/ghost field & @DocumentId 'id' field rejected
  const withGhost = { ...validStop(ALICE_UID, created), id: "stop_02" };
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("stops").doc("stop_02").set(withGhost)
  );

  // Future timestamp rejected
  const futureTs = new Date(Date.now() + 60000);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("stops").doc("stop_03").set(validStop(ALICE_UID, futureTs))
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("stops").doc("stop_01").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Orphan media creation without parent stop rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stops")
      .doc("missing_stop")
      .collection("media")
      .doc("media_orphan")
      .set(validMedia(ALICE_UID, "missing_stop", created))
  );
});
