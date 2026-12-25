const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_hakim_1";
const BOB_UID = "bob_hakim_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Hakim Player",
    chips: 2500,
    totalWon: 0,
    totalWagered: 0,
    gamesPlayed: 0,
    wins: 0,
    biggestWin: 0,
    currentStreak: 0,
    bestStreak: 0,
    dailyBonusDay: "",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLeaderboard(uid, ts, publicVisible = true) {
  return {
    userId: uid,
    displayName: "Hakim Player",
    chips: 2500,
    wins: 0,
    biggestWin: 0,
    favoriteGame: "NONE",
    publicVisible,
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

test("Unauthenticated users cannot read or write any Hakim Casino data", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauth.collection("leaderboard").where("publicVisible", "==", true).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("rounds").get());
});

test("Owner can create and partially update profile; ghost fields and immutable mutations fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Partial update mirroring HakimRepository.recordRound()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      chips: 3000,
      totalWon: 750,
      totalWagered: 250,
      gamesPlayed: 1,
      wins: 1,
      biggestWin: 750,
      currentStreak: 1,
      bestStreak: 1,
      updatedAt: updated,
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: updated,
    })
  );

  // Reject createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      chips: 3100,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation on /users/{userId} and rounds subcollection", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("rounds").doc("r1").set({
      game: "SLOTS",
      bet: 50,
      payout: 250,
      netChange: 200,
      summary: "Triple 7s • 5x",
      outcome: "WIN",
      createdAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ chips: 999999, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("rounds").get());
  await assertFails(aliceDb.collection("users").get());
});

test("Owner can write immutable game rounds and list own rounds subcollection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("rounds").doc("round_1").set({
      game: "BLACKJACK",
      bet: 100,
      payout: 250,
      netChange: 150,
      summary: "Royal Blackjack • 2.5x",
      outcome: "WIN",
      createdAt: ts,
    })
  );

  // Rounds list query matching HakimRepository.observeRounds()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("rounds").orderBy("createdAt", "desc").limit(25).get()
  );

  // Rounds cannot be updated after creation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("rounds").doc("round_1").update({
      payout: 99999,
    })
  );

  // @DocumentId `id` key is rejected on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("rounds").doc("round_2").set({
      id: "round_2",
      game: "DICE",
      bet: 50,
      payout: 100,
      netChange: 50,
      summary: "High Roll 11",
      outcome: "WIN",
      createdAt: ts,
    })
  );
});

test("Leaderboard enforces publicVisible query filter and owner-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboard(ALICE_UID, ts, true))
  );
  await assertSucceeds(
    bobDb.collection("leaderboard").doc(BOB_UID).set(validLeaderboard(BOB_UID, ts, false))
  );

  // Filtered query matching HakimRepository.observeLeaderboard() succeeds
  await assertSucceeds(
    aliceDb.collection("leaderboard").where("publicVisible", "==", true).limit(50).get()
  );

  // Unfiltered query must fail
  await assertFails(aliceDb.collection("leaderboard").get());

  // Cannot read another user's private leaderboard entry
  await assertFails(aliceDb.collection("leaderboard").doc(BOB_UID).get());

  // Cannot spoof another user's leaderboard entry
  await assertFails(
    aliceDb.collection("leaderboard").doc(BOB_UID).update({
      chips: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
