const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_yash";
const ADMIN_EMAIL = "yashkhera8678@gmail.com";
const MEMBER_UID = "member_alice";
const OTHER_UID = "member_bob";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_user", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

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

test("Unauthenticated users cannot read or write any Geek Room collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("members").where("chapterId", "==", "bvimr").get());
  await assertFails(db.collection("member_contacts").get());
  await assertFails(db.collection("meetings").where("chapterId", "==", "bvimr").get());
  await assertFails(db.collection("events").where("chapterId", "==", "bvimr").get());
  await assertFails(db.collection("projects").where("chapterId", "==", "bvimr").get());
});

test("Member can register own profile as MEMBER but cannot escalate to CORE or assign admin status", async () => {
  const aliceDb = testEnv.authenticatedContext(MEMBER_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("members").doc(MEMBER_UID).set({
      chapterId: "bvimr",
      userId: MEMBER_UID,
      displayName: "Alice Verma",
      tier: "MEMBER",
      chapterRole: "Member",
      domain: "APP_DEV",
      status: "ACTIVE",
      skills: ["Kotlin", "Compose"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Escalation blocked
  await assertFails(
    aliceDb.collection("members").doc("evil_uid").set({
      chapterId: "bvimr",
      userId: "evil_uid",
      displayName: "Evil Escalator",
      tier: "CORE",
      chapterRole: "President",
      domain: "APP_DEV",
      status: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Updating tier blocked for non-admin
  await assertFails(
    aliceDb.collection("members").doc(MEMBER_UID).update({
      tier: "CORE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Split PII isolation: member_contacts strictly restricted to owner and verified admin", async () => {
  const aliceDb = testEnv.authenticatedContext(MEMBER_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const spoofDb = spoofedAdminContext().firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("member_contacts").doc(MEMBER_UID).set({
      userId: MEMBER_UID,
      email: "alice@example.edu",
      phone: "+91-9999999999",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read & unverified spoofed admin read must fail
  await assertFails(bobDb.collection("member_contacts").doc(MEMBER_UID).get());
  await assertFails(bobDb.collection("member_contacts").get());
  await assertFails(spoofDb.collection("member_contacts").doc(MEMBER_UID).get());

  // Verified admin succeeds
  await assertSucceeds(adminDb.collection("member_contacts").doc(MEMBER_UID).get());
  await assertSucceeds(adminDb.collection("member_contacts").get());
});

test("Attendance self check-in requires LIVE meeting and matching checkInCode", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(MEMBER_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    adminDb.collection("meetings").doc("mtg_1").set({
      chapterId: "bvimr",
      title: "All-Hands Kickoff",
      agenda: "Semester roadmap",
      meetingDateLabel: "Fri, 4:00 PM",
      venue: "Seminar Hall B",
      meetingType: "ALL_HANDS",
      checkInCode: "GR4821",
      status: "LIVE",
      createdByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Wrong code denied
  await assertFails(
    aliceDb.collection("attendance").doc(`mtg_1_${MEMBER_UID}`).set({
      chapterId: "bvimr",
      meetingId: "mtg_1",
      meetingTitle: "All-Hands Kickoff",
      memberUid: MEMBER_UID,
      memberName: "Alice Verma",
      domain: "APP_DEV",
      status: "PRESENT",
      checkInMethod: "CODE",
      submittedCode: "WRONG1",
      markedByUid: MEMBER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Matching code succeeds
  await assertSucceeds(
    aliceDb.collection("attendance").doc(`mtg_1_${MEMBER_UID}`).set({
      chapterId: "bvimr",
      meetingId: "mtg_1",
      meetingTitle: "All-Hands Kickoff",
      memberUid: MEMBER_UID,
      memberName: "Alice Verma",
      domain: "APP_DEV",
      status: "PRESENT",
      checkInMethod: "CODE",
      submittedCode: "GR4821",
      markedByUid: MEMBER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Events & assignments: admin creates, assigned member updates only task status/description", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(MEMBER_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    adminDb.collection("events").doc("evt_hack").set({
      chapterId: "bvimr",
      title: "CodeKshetra 2.0",
      description: "Flagship 24h hackathon",
      eventDateLabel: "Feb 15, 2027",
      venue: "BVIMR Auditorium",
      eventType: "HACKATHON",
      status: "PLANNING",
      leadUid: ADMIN_UID,
      leadName: "Yash Khera",
      progressPercent: 35,
      createdByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("event_assignments").doc("asgn_1").set({
      chapterId: "bvimr",
      eventId: "evt_hack",
      eventTitle: "CodeKshetra 2.0",
      memberUid: MEMBER_UID,
      memberName: "Alice Verma",
      roleTitle: "Mobile App Lead",
      taskDescription: "Build participant QR pass view",
      contributionStatus: "ASSIGNED",
      assignedByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Assigned member can update task status & description
  await assertSucceeds(
    aliceDb.collection("event_assignments").doc("asgn_1").update({
      contributionStatus: "IN_PROGRESS",
      taskDescription: "UI finished, wiring live check-in",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Another member cannot modify Alice's assignment
  await assertFails(
    bobDb.collection("event_assignments").doc("asgn_1").update({
      contributionStatus: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered chapter queries succeed; unfiltered fail
  await assertSucceeds(aliceDb.collection("events").where("chapterId", "==", "bvimr").get());
  await assertFails(aliceDb.collection("events").get());
});
