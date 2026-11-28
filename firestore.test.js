const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const HOST_UID = "host_user_1";
const GUEST_UID = "guest_user_2";
const INTRUDER_UID = "intruder_user_3";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validRoomCreatePayload(hostUid = HOST_UID, publicRoom = true) {
  const now = new Date(Date.now() - 2000);
  return {
    hostUid,
    hostName: "امیر",
    hostAvatar: "PEN_MASTER",
    participantUids: [hostUid],
    publicRoom,
    status: "waiting",
    totalRounds: 3,
    timerSeconds: 120,
    roundNumber: 1,
    targetLetter: "م",
    stopPressedRound: 0,
    hostAnswersRound: 0,
    hostAnswers: {},
    guestAnswersRound: 0,
    guestAnswers: {},
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated users cannot read or write users or online_rooms", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(HOST_UID).get());
  await assertFails(unauth.collection("online_rooms").doc("ABC123").get());
  await assertFails(unauth.collection("online_rooms").doc("ABC123").set(validRoomCreatePayload()));
  await assertFails(unauth.collection("online_rooms").get());
});

test("User profile isolation: owner can create/update own profile, cross-user access denied", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(INTRUDER_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    hostDb.collection("users").doc(HOST_UID).set({
      userId: HOST_UID,
      displayName: "امیر",
      avatarId: "CROWN",
      onlineScore: 0,
      onlineWins: 0,
      onlineGames: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial profile stats update succeeds
  await assertSucceeds(
    hostDb.collection("users").doc(HOST_UID).update({
      onlineScore: 150,
      onlineWins: 1,
      onlineGames: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write fails
  await assertFails(intruderDb.collection("users").doc(HOST_UID).get());
  await assertFails(
    intruderDb.collection("users").doc(HOST_UID).update({
      onlineScore: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    hostDb.collection("users").doc(HOST_UID).update({
      onlineScore: 200,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Full online_rooms lifecycle: create, join, start round, stop, both submit answers, finish & terminal lock", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const guestDb = testEnv.authenticatedContext(GUEST_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(INTRUDER_UID).firestore();

  const roomCode = "K4M9P2";
  const hostRoomRef = hostDb.collection("online_rooms").doc(roomCode);
  const guestRoomRef = guestDb.collection("online_rooms").doc(roomCode);

  // Invalid room code rejected
  await assertFails(hostDb.collection("online_rooms").doc("bad_id").set(validRoomCreatePayload()));

  // Extra ghost field or @DocumentId 'id' rejected
  await assertFails(
    hostDb.collection("online_rooms").doc("Z9X8C7").set({
      ...validRoomCreatePayload(),
      id: "Z9X8C7",
    })
  );

  // Host creates room
  await assertSucceeds(hostRoomRef.set(validRoomCreatePayload()));

  // Host cannot join own room as guest
  await assertFails(
    hostRoomRef.update({
      guestUid: HOST_UID,
      guestName: "Self",
      guestAvatar: "LION",
      participantUids: [HOST_UID, HOST_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Guest joins room
  await assertSucceeds(
    guestRoomRef.update({
      guestUid: GUEST_UID,
      guestName: "سارا",
      guestAvatar: "SCHOLAR",
      participantUids: [HOST_UID, GUEST_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Third user cannot read or overwrite joined room
  await assertFails(intruderDb.collection("online_rooms").doc(roomCode).get());
  await assertFails(
    intruderDb.collection("online_rooms").doc(roomCode).update({
      guestUid: INTRUDER_UID,
      guestName: "هکر",
      guestAvatar: "LION",
      participantUids: [HOST_UID, INTRUDER_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Guest cannot start round (Host only)
  await assertFails(
    guestRoomRef.update({
      status: "playing",
      roundNumber: 1,
      targetLetter: "ب",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Host starts round 1
  await assertSucceeds(
    hostRoomRef.update({
      status: "playing",
      totalRounds: 1,
      timerSeconds: 120,
      roundNumber: 1,
      targetLetter: "ا",
      stopPressedRound: 0,
      hostAnswersRound: 0,
      hostAnswers: {},
      guestAnswersRound: 0,
      guestAnswers: {},
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // Guest presses Stop
  await assertSucceeds(
    guestRoomRef.update({
      stopPressedRound: 1,
      stopPressedBy: GUEST_UID,
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Host submits hostAnswers; cannot tamper guestAnswers
  await assertFails(
    hostRoomRef.update({
      guestAnswersRound: 1,
      guestAnswers: { boy_name: "تقلب" },
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    hostRoomRef.update({
      hostAnswersRound: 1,
      hostAnswers: { boy_name: "آرش", fruit: "انار" },
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    guestRoomRef.update({
      guestAnswersRound: 1,
      guestAnswers: { boy_name: "امیر", fruit: "انار" },
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Host marks match finished
  await assertSucceeds(
    hostRoomRef.update({
      status: "finished",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Terminal state lock: no further updates allowed after finished
  await assertFails(
    hostRoomRef.update({
      status: "playing",
      roundNumber: 2,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Query alignment: scoped public waiting rooms & participant queries succeed; unfiltered list fails", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const guestDb = testEnv.authenticatedContext(GUEST_UID).firestore();

  await assertSucceeds(hostDb.collection("online_rooms").doc("PUB111").set(validRoomCreatePayload(HOST_UID, true)));
  await assertSucceeds(hostDb.collection("online_rooms").doc("PRV222").set(validRoomCreatePayload(HOST_UID, false)));

  // Public waiting room query succeeds
  await assertSucceeds(
    guestDb.collection("online_rooms")
      .where("publicRoom", "==", true)
      .where("status", "==", "waiting")
      .limit(15)
      .get()
  );

  // Participant rooms query succeeds
  await assertSucceeds(
    hostDb.collection("online_rooms")
      .where("participantUids", "array-contains", HOST_UID)
      .get()
  );

  // Unfiltered collection scan fails (cannot read private rooms of others)
  await assertFails(guestDb.collection("online_rooms").get());
});
