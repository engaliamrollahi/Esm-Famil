const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');

function loadModule(name) {
  try {
    return require(name);
  } catch {
    return require(
      require.resolve(name, {
        paths: [
          __dirname,
          '/usr/local/lib/node_modules',
          '/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules',
        ],
      }),
    );
  }
}

const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = loadModule('@firebase/rules-unit-testing');

const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  query,
  where,
  orderBy,
  limit,
  getDocs,
  Timestamp,
} = loadModule('firebase/firestore');

const PROJECT_ID = 'gen-lang-client-0496105921';
const DATABASE_ID = 'ai-studio-android-47a6433b-f2ba-4489-8f54-cb1959be61f1';

function parseEmulatorHost() {
  const raw = process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085';
  const [host, portStr] = raw.split(':');
  return { host, port: Number(portStr || 8085) };
}

function nowTs() {
  return Timestamp.fromDate(new Date(Date.now() - 1000));
}

function makeUserProfile(uid, overrides = {}) {
  const ts = nowTs();
  return {
    userId: uid,
    displayName: `Player ${uid}`,
    email: `${uid}@example.com`,
    photoUrl: 'https://example.com/avatar.jpg',
    customPhotoBase64: '',
    avatarId: 'ADULT_MAN',
    totalWins: 0,
    totalCareerScore: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makePlayerEntry(uid, overrides = {}) {
  return {
    uid,
    name: `Player ${uid}`,
    avatarId: 'ADULT_MAN',
    photoUrl: '',
    customPhotoBase64: '',
    totalScore: 0,
    lastRoundScore: 0,
    submittedRound: 0,
    answers: {},
    ...overrides,
  };
}

function makeRoom(roomCode, hostUid, overrides = {}) {
  const ts = nowTs();
  return {
    roomCode,
    hostUid,
    hostName: `Host ${hostUid}`,
    status: 'waiting',
    gameVariant: 'CLASSIC',
    roundNumber: 0,
    totalRounds: 3,
    timerSeconds: 90,
    targetLetter: '',
    secondaryTargetLetter: '',
    selectedRefereeId: 'AUTO',
    refereeName: 'Auto Referee',
    stoppedByUid: '',
    stoppedByName: '',
    memberUids: [hostUid],
    players: {
      [hostUid]: makePlayerEntry(hostUid, { name: `Host ${hostUid}` }),
    },
    verdicts: {},
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makeDailyEntry(uid, dateKey = '2026-11-30', overrides = {}) {
  const ts = nowTs();
  return {
    userId: uid,
    dateKey,
    displayName: `Player ${uid}`,
    avatarId: 'ADULT_MAN',
    photoUrl: '',
    customPhotoBase64: '',
    targetLetter: 'م',
    categoryIds: ['boy_name', 'girl_name', 'food', 'city', 'animal'],
    score: 45,
    validCount: 5,
    elapsedSeconds: 38,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

test('Firestore security rules: private users & 12-player online rooms', async (t) => {
  const { host, port } = parseEmulatorHost();
  const testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      databaseId: DATABASE_ID,
      rules: fs.readFileSync('firestore.rules', 'utf8'),
      host,
      port,
    },
  });

  t.after(async () => {
    await testEnv.cleanup();
  });

  await testEnv.clearFirestore();

  const alice = testEnv.authenticatedContext('alice').firestore();
  const bob = testEnv.authenticatedContext('bob').firestore();
  const carol = testEnv.authenticatedContext('carol').firestore();
  const unauth = testEnv.unauthenticatedContext().firestore();

  await t.test('User profiles: strictly private to owner and bounded', async () => {
    await assertFails(getDoc(doc(unauth, 'users/alice')));
    await assertFails(setDoc(doc(unauth, 'users/alice'), makeUserProfile('alice')));

    await assertSucceeds(setDoc(doc(alice, 'users/alice'), makeUserProfile('alice')));

    await assertFails(getDoc(doc(bob, 'users/alice')));
    await assertFails(updateDoc(doc(bob, 'users/alice'), { displayName: 'Hacked' }));

    await assertFails(
      updateDoc(doc(alice, 'users/alice'), {
        userId: 'bob',
        updatedAt: nowTs(),
      }),
    );

    await assertSucceeds(
      updateDoc(doc(alice, 'users/alice'), {
        displayName: 'Alice Updated',
        customPhotoBase64: 'YWJjMTIz',
        updatedAt: nowTs(),
      }),
    );
  });

  await t.test('Online room create, query isolation, 12-player join limit, and leave', async () => {
    await assertFails(setDoc(doc(unauth, 'online_rooms/ROOM01'), makeRoom('ROOM01', 'alice')));
    await assertFails(getDoc(doc(unauth, 'online_rooms/ROOM01')));

    await assertFails(setDoc(doc(alice, 'online_rooms/bad1'), makeRoom('bad1', 'alice')));
    await assertFails(setDoc(doc(bob, 'online_rooms/ROOM01'), makeRoom('ROOM01', 'alice')));

    await assertSucceeds(setDoc(doc(alice, 'online_rooms/ROOM01'), makeRoom('ROOM01', 'alice')));

    await assertFails(getDocs(collection(alice, 'online_rooms')));

    const aliceRooms = await assertSucceeds(
      getDocs(query(collection(alice, 'online_rooms'), where('memberUids', 'array-contains', 'alice'))),
    );
    assert.equal(aliceRooms.size, 1);

    const bobRoomsBefore = await assertSucceeds(
      getDocs(query(collection(bob, 'online_rooms'), where('memberUids', 'array-contains', 'bob'))),
    );
    assert.equal(bobRoomsBefore.size, 0);

    await assertSucceeds(getDoc(doc(bob, 'online_rooms/ROOM01')));
    await assertSucceeds(
      updateDoc(doc(bob, 'online_rooms/ROOM01'), {
        memberUids: ['alice', 'bob'],
        'players.bob': makePlayerEntry('bob'),
        updatedAt: nowTs(),
      }),
    );

    await assertFails(
      updateDoc(doc(bob, 'online_rooms/ROOM01'), {
        'players.alice': makePlayerEntry('alice', { totalScore: 999 }),
        updatedAt: nowTs(),
      }),
    );

    let members = ['alice', 'bob'];
    for (let i = 3; i <= 12; i++) {
      const uid = `p${i}`;
      const ctxDb = testEnv.authenticatedContext(uid).firestore();
      members = [...members, uid];
      await assertSucceeds(
        updateDoc(doc(ctxDb, 'online_rooms/ROOM01'), {
          memberUids: members,
          [`players.${uid}`]: makePlayerEntry(uid),
          updatedAt: nowTs(),
        }),
      );
    }

    const p13 = testEnv.authenticatedContext('p13').firestore();
    await assertFails(
      updateDoc(doc(p13, 'online_rooms/ROOM01'), {
        memberUids: [...members, 'p13'],
        'players.p13': makePlayerEntry('p13'),
        updatedAt: nowTs(),
      }),
    );

    const p12 = testEnv.authenticatedContext('p12').firestore();
    const withoutP12 = members.filter((id) => id !== 'p12');
    const roomSnap = await getDoc(doc(alice, 'online_rooms/ROOM01'));
    const nextPlayers = { ...roomSnap.data().players };
    delete nextPlayers.p12;
    await assertSucceeds(
      updateDoc(doc(p12, 'online_rooms/ROOM01'), {
        memberUids: withoutP12,
        players: nextPlayers,
        updatedAt: nowTs(),
      }),
    );
  });

  await t.test('Referee selection, STOP broadcast, answers, and verdict enforcement', async () => {
    await assertSucceeds(
      updateDoc(doc(alice, 'online_rooms/ROOM01'), {
        selectedRefereeId: 'bob',
        refereeName: 'Player bob',
        status: 'playing',
        roundNumber: 1,
        targetLetter: 'م',
        updatedAt: nowTs(),
      }),
    );

    await assertFails(
      updateDoc(doc(carol, 'online_rooms/ROOM01'), {
        stoppedByUid: 'carol',
        stoppedByName: 'Carol',
        updatedAt: nowTs(),
      }),
    );

    const p3 = testEnv.authenticatedContext('p3').firestore();
    await assertSucceeds(
      updateDoc(doc(p3, 'online_rooms/ROOM01'), {
        stoppedByUid: 'p3',
        stoppedByName: 'Player p3',
        updatedAt: nowTs(),
      }),
    );

    await assertFails(
      updateDoc(doc(bob, 'online_rooms/ROOM01'), {
        stoppedByUid: 'bob',
        stoppedByName: 'Player bob',
        updatedAt: nowTs(),
      }),
    );

    await assertSucceeds(
      updateDoc(doc(bob, 'online_rooms/ROOM01'), {
        'players.bob': makePlayerEntry('bob', { submittedRound: 1, answers: { NAME: 'مریم' } }),
        updatedAt: nowTs(),
      }),
    );

    await assertSucceeds(
      updateDoc(doc(alice, 'online_rooms/ROOM01'), {
        status: 'results',
        updatedAt: nowTs(),
      }),
    );

    await assertFails(
      updateDoc(doc(p3, 'online_rooms/ROOM01'), {
        verdicts: { 'bob|NAME': true },
        updatedAt: nowTs(),
      }),
    );
    await assertFails(
      updateDoc(doc(alice, 'online_rooms/ROOM01'), {
        verdicts: { 'bob|NAME': false },
        updatedAt: nowTs(),
      }),
    );

    await assertSucceeds(
      updateDoc(doc(bob, 'online_rooms/ROOM01'), {
        verdicts: { 'bob|NAME': true },
        updatedAt: nowTs(),
      }),
    );

    await assertSucceeds(
      updateDoc(doc(alice, 'online_rooms/ROOM01'), {
        status: 'finished',
        updatedAt: nowTs(),
      }),
    );
    await assertFails(
      updateDoc(doc(bob, 'online_rooms/ROOM01'), {
        'players.bob': makePlayerEntry('bob', { submittedRound: 2 }),
        updatedAt: nowTs(),
      }),
    );
    await assertFails(deleteDoc(doc(bob, 'online_rooms/ROOM01')));
    await assertSucceeds(deleteDoc(doc(alice, 'online_rooms/ROOM01')));
  });

  await t.test('Daily challenge global leaderboard: zero-trust bounds, ownership, and ranked queries', async () => {
    const dateKey = '2026-11-30';
    await assertFails(setDoc(doc(unauth, `daily_leaderboard/${dateKey}/entries/alice`), makeDailyEntry('alice', dateKey)));
    await assertFails(getDocs(query(collection(unauth, `daily_leaderboard/${dateKey}/entries`), orderBy('score', 'desc'), limit(100))));

    // Reject invalid dateKey format
    await assertFails(setDoc(doc(alice, 'daily_leaderboard/bad-date/entries/alice'), makeDailyEntry('alice', 'bad-date')));

    // Reject impersonation & wrong categoryIds count
    await assertFails(setDoc(doc(bob, `daily_leaderboard/${dateKey}/entries/alice`), makeDailyEntry('alice', dateKey)));
    await assertFails(
      setDoc(
        doc(alice, `daily_leaderboard/${dateKey}/entries/alice`),
        makeDailyEntry('alice', dateKey, { categoryIds: ['boy_name', 'girl_name'] }),
      ),
    );
    await assertFails(
      setDoc(
        doc(alice, `daily_leaderboard/${dateKey}/entries/alice`),
        makeDailyEntry('alice', dateKey, { score: 9999 }),
      ),
    );

    // Valid submissions from Alice and Bob
    await assertSucceeds(setDoc(doc(alice, `daily_leaderboard/${dateKey}/entries/alice`), makeDailyEntry('alice', dateKey, { score: 40, elapsedSeconds: 50 })));
    await assertSucceeds(setDoc(doc(bob, `daily_leaderboard/${dateKey}/entries/bob`), makeDailyEntry('bob', dateKey, { score: 50, elapsedSeconds: 32 })));

    // Alice cannot overwrite Bob's entry
    await assertFails(updateDoc(doc(alice, `daily_leaderboard/${dateKey}/entries/bob`), { score: 10, updatedAt: nowTs() }));

    // Alice can update her own entry (preserving userId, dateKey, createdAt)
    await assertSucceeds(
      updateDoc(doc(alice, `daily_leaderboard/${dateKey}/entries/alice`), {
        score: 50,
        elapsedSeconds: 25,
        updatedAt: nowTs(),
      }),
    );

    // Ranked query succeeds for signed-in users
    const boardSnap = await assertSucceeds(
      getDocs(query(collection(carol, `daily_leaderboard/${dateKey}/entries`), orderBy('score', 'desc'), limit(100))),
    );
    assert.equal(boardSnap.size, 2);
  });
});
