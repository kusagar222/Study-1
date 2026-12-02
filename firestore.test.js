const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_uid_001";
const OWNER_EMAIL = "kusagarareli222@gmail.com";
const ADMIN_UID = "admin_uid_002";
const ADMIN_EMAIL = "faculty.admin@gmail.com";
const STUDENT_UID = "student_uid_003";
const STUDENT_EMAIL = "learner@gmail.com";
const OTHER_UID = "other_uid_004";
const OTHER_EMAIL = "other.learner@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ownerDb() {
  return testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
}

function spoofedOwnerDb() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore();
}

function adminDb() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
}

function studentDb() {
  return testEnv.authenticatedContext(STUDENT_UID, {
    email: STUDENT_EMAIL,
    email_verified: true,
  }).firestore();
}

function otherDb() {
  return testEnv.authenticatedContext(OTHER_UID, {
    email: OTHER_EMAIL,
    email_verified: true,
  }).firestore();
}

function sampleModule(uid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    title: "Calculus & Linear Algebra",
    subtitle: "Interactive visual notes and problem sets",
    category: "Mathematics",
    url: "https://www.khanacademy.org/math/calculus-1",
    iconKey: "calculate",
    accentColorKey: "cyan",
    badgeText: "CORE",
    openMode: "CHROME_TAB",
    sortOrder: 1,
    published: true,
    featured: true,
    createdBy: uid,
    updatedBy: uid,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

// --- 1. UNAUTHENTICATED DENIAL ---

test("Unauthenticated user: denied all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("study_modules").where("published", "==", true).get());
  await assertFails(db.collection("app_config").doc("global").get());
  await assertFails(db.collection("admin_emails").doc(OWNER_EMAIL).get());
  await assertFails(db.collection("users").doc(STUDENT_UID).get());
});

// --- 2. BOOTSTRAPPED OWNER & EMAIL SPOOFING DEFENSE ---

test("Bootstrapped owner can create, update, and delete study modules; unverified spoof fails", async () => {
  const db = ownerDb();
  const payload = sampleModule(OWNER_UID);

  await assertSucceeds(db.collection("study_modules").doc("mod_calc").set(payload));

  // Partial update mirroring Kotlin repository updateStudyModule
  await assertSucceeds(
    db.collection("study_modules").doc("mod_calc").update({
      title: "Advanced Calculus Hub",
      published: false,
      updatedBy: OWNER_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / @DocumentId 'id' injection
  await assertFails(
    db.collection("study_modules").doc("mod_ghost").set({
      ...sampleModule(OWNER_UID),
      id: "mod_ghost",
    })
  );

  // Reject unsafe javascript: URL
  await assertFails(
    db.collection("study_modules").doc("mod_xss").set(
      sampleModule(OWNER_UID, { url: "javascript:alert(1)" })
    )
  );

  // Reject future tampered timestamp
  await assertFails(
    db.collection("study_modules").doc("mod_future").set(
      sampleModule(OWNER_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Spoofed email (email_verified: false) MUST fail
  await assertFails(
    spoofedOwnerDb().collection("study_modules").doc("mod_spoof").set(sampleModule("spoof_uid"))
  );

  await assertSucceeds(db.collection("study_modules").doc("mod_calc").delete());
});

// --- 3. DYNAMIC ADMIN EMAIL GOVERNANCE & STUDENT ISOLATION ---

test("Owner can grant admin email; delegated admin can modify modules but cannot edit admin_emails", async () => {
  const ts = new Date(Date.now() - 5000);

  // Owner adds faculty.admin@gmail.com as ADMIN
  await assertSucceeds(
    ownerDb().collection("admin_emails").doc(ADMIN_EMAIL).set({
      email: ADMIN_EMAIL,
      role: "ADMIN",
      label: "Physics Dept",
      addedBy: OWNER_UID,
      addedByEmail: OWNER_EMAIL,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Delegated admin can check own role doc and list admin roster
  await assertSucceeds(adminDb().collection("admin_emails").doc(ADMIN_EMAIL).get());
  await assertSucceeds(adminDb().collection("admin_emails").get());

  // Delegated admin can create and update study modules
  await assertSucceeds(
    adminDb().collection("study_modules").doc("mod_phys").set(sampleModule(ADMIN_UID, { category: "Physics" }))
  );

  // Delegated admin CANNOT escalate themselves to OWNER or add another admin
  await assertFails(
    adminDb().collection("admin_emails").doc(ADMIN_EMAIL).update({
      role: "OWNER",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    adminDb().collection("admin_emails").doc("hacker@gmail.com").set({
      email: "hacker@gmail.com",
      role: "ADMIN",
      label: "Unauthorized",
      addedBy: ADMIN_UID,
      addedByEmail: ADMIN_EMAIL,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Owner cannot delete bootstrapped owner email
  await assertFails(ownerDb().collection("admin_emails").doc(OWNER_EMAIL).delete());

  // Owner can revoke delegated admin
  await assertSucceeds(ownerDb().collection("admin_emails").doc(ADMIN_EMAIL).delete());
});

test("Students can only query published modules, cannot view drafts, and cannot mutate modules or roles", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("study_modules").doc("pub_1").set(sampleModule(OWNER_UID, { published: true }));
    await db.collection("study_modules").doc("draft_1").set(sampleModule(OWNER_UID, { published: false }));
  });

  const sDb = studentDb();
  // Filtered published query matches Kotlin repository -> SUCCEEDS
  await assertSucceeds(sDb.collection("study_modules").where("published", "==", true).get());
  await assertSucceeds(sDb.collection("study_modules").doc("pub_1").get());

  // Unfiltered query or draft doc get -> FAILS
  await assertFails(sDb.collection("study_modules").get());
  await assertFails(sDb.collection("study_modules").doc("draft_1").get());

  // Student cannot create/update/delete modules
  await assertFails(sDb.collection("study_modules").doc("hack").set(sampleModule(STUDENT_UID)));
  await assertFails(sDb.collection("study_modules").doc("pub_1").delete());

  // Student can check ONLY their own email role doc (returns non-existent), cannot read others or list
  await assertSucceeds(sDb.collection("admin_emails").doc(STUDENT_EMAIL).get());
  await assertFails(sDb.collection("admin_emails").doc(ADMIN_EMAIL).get());
  await assertFails(sDb.collection("admin_emails").get());
});

// --- 4. GLOBAL APP CONFIG ---

test("App config global: admin writes, students get only (no list/delete)", async () => {
  const ts = new Date(Date.now() - 5000);
  await assertSucceeds(
    ownerDb().collection("app_config").doc("global").set({
      appTitle: "StudyGlass",
      welcomeHeadline: "Learn in Liquid Clarity",
      announcementText: "Midterm prep modules live now!",
      announcementActive: true,
      maintenanceMode: false,
      defaultPortalUrl: "https://www.khanacademy.org",
      updatedBy: OWNER_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(studentDb().collection("app_config").doc("global").get());
  await assertFails(studentDb().collection("app_config").get());
  await assertFails(
    studentDb().collection("app_config").doc("global").update({
      appTitle: "Hacked",
      updatedBy: STUDENT_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

// --- 5. USER PROFILES & BOOKMARKS (STRICT PII & OWNERSHIP ISOLATION) ---

test("User profiles and bookmarks strictly isolated per user", async () => {
  const ts = new Date(Date.now() - 5000);
  const sDb = studentDb();
  const oDb = otherDb();

  // Student creates own profile
  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Aarav Learner",
      email: STUDENT_EMAIL,
      modulesOpenedCount: 0,
      preferredBrowser: "CHROME_TAB",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student updates own profile
  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).update({
      modulesOpenedCount: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Other user cannot read/list/update student profile (PII isolation)
  await assertFails(oDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(oDb.collection("users").get());
  await assertFails(oDb.collection("users").doc(STUDENT_UID).update({ displayName: "Spoof" }));

  // Student creates & lists own bookmarks
  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).collection("bookmarks").doc("pub_1").set({
      moduleId: "pub_1",
      bookmarked: true,
      completed: false,
      openCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(sDb.collection("users").doc(STUDENT_UID).collection("bookmarks").get());
  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).collection("bookmarks").doc("pub_1").update({
      completed: true,
      openCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user bookmark access denied
  await assertFails(oDb.collection("users").doc(STUDENT_UID).collection("bookmarks").get());
  await assertFails(oDb.collection("users").doc(STUDENT_UID).collection("bookmarks").doc("pub_1").get());
});
