const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_lunar_1";
const BOB_UID = "bob_lunar_2";
const ADMIN_UID = "admin_lunar_9";
const VALID_ADMIN_HASH = "440d95df5ae6b5160c1c94dc804ff326ef28fb7b9cd3b25c8557b69448dae7e8";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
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

function validProfilePayload(uid, name = "Alice", points = 0) {
  const now = pastDate(10000);
  return {
    userId: uid,
    visibility: "PUBLIC",
    displayName: name,
    totalCaptures: 0,
    firstPlaces: 0,
    currentStreak: 0,
    bestStreak: 0,
    bestRank: 0,
    allTimePoints: points,
    unlockedTrophies: [],
    createdAt: now,
    updatedAt: now,
  };
}

function validReportPayload(uid, name = "Alice") {
  const now = pastDate(5000);
  return {
    userId: uid,
    displayName: name,
    dateKey: "2026-12-21",
    aiComment: "Ciel nuageux, Lune incertaine.",
    aiConfidence: 32,
    userNote: "Croissant visible en haut à gauche !",
    photoBase64: "dGVzdA==",
    penaltyPoints: 10,
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
  };
}

async function grantCodeAdmin(uid = ADMIN_UID, name = "Admin") {
  const db = testEnv.authenticatedContext(uid).firestore();
  await assertSucceeds(db.collection("admins").doc(uid).set({
    userId: uid,
    displayName: name,
    codeHash: VALID_ADMIN_HASH,
    roleVersion: 2,
    createdAt: pastDate(1000),
  }));
  return db;
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("user_profiles").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("moon_reports").get());
  await assertFails(unauthDb.collection("capture_photos").get());
  await assertFails(unauthDb.collection("game_events").get());
  await assertFails(unauthDb.collection("admins").doc(ALICE_UID).get());
});

test("User profile penalty cannot go below 0 and cross-user write fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "Alice", 20)));
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    allTimePoints: 10,
    updatedAt: pastDate(1000),
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    allTimePoints: -10,
    updatedAt: pastDate(500),
  }));
  await assertFails(bobDb.collection("user_profiles").doc(ALICE_UID).update({
    allTimePoints: 500,
    updatedAt: pastDate(500),
  }));
});

test("Private settings accepts languageCode fr/en/fi and reminderTimes list, rejects invalid inputs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate(5000);
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("settings");
  await assertSucceeds(ref.set({
    notificationsEnabled: true,
    reminderHour: 7,
    reminderMinute: 15,
    reminderTimes: ["07:15", "21:42"],
    languageCode: "fi",
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(ref.update({
    languageCode: "xx",
    updatedAt: pastDate(1000),
  }));
  await assertFails(ref.update({
    reminderTimes: Array.from({ length: 13 }, (_, i) => `${String(i).padStart(2, "0")}:05`),
    updatedAt: pastDate(1000),
  }));
  await assertFails(ref.update({
    reminderTimes: "07:15",
    updatedAt: pastDate(1000),
  }));
});

test("Admin activation via SHA-256 hash & full moon report appeal lifecycle", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();

  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "Alice", 10)));

  const reportRef = aliceDb.collection("moon_reports").doc("rep_alice_1");
  await assertSucceeds(reportRef.set(validReportPayload(ALICE_UID)));

  await assertFails(bobDb.collection("moon_reports").doc("rep_alice_1").get());
  await assertFails(bobDb.collection("moon_reports").get());
  await assertFails(reportRef.update({ status: "APPROVED", updatedAt: pastDate(1000) }));

  await assertFails(bobDb.collection("admins").doc(BOB_UID).set({
    userId: BOB_UID,
    displayName: "Bob",
    codeHash: "0000000000000000000000000000000000000000000000000000000000000000",
    roleVersion: 2,
    createdAt: pastDate(1000),
  }));

  await assertFails(adminDb.collection("admins").doc(ADMIN_UID).set({
    userId: ADMIN_UID,
    displayName: "Admin",
    codeHash: VALID_ADMIN_HASH,
    createdAt: pastDate(1000),
  }));

  await assertSucceeds(adminDb.collection("admins").doc(ADMIN_UID).set({
    userId: ADMIN_UID,
    displayName: "Admin",
    codeHash: VALID_ADMIN_HASH,
    roleVersion: 2,
    createdAt: pastDate(1000),
  }));

  await assertSucceeds(adminDb.collection("moon_reports").get());
  await assertSucceeds(adminDb.collection("moon_reports").doc("rep_alice_1").update({
    status: "APPROVED",
    adminNote: "Croissant lunaire confirmé !",
    updatedAt: pastDate(500),
  }));

  await assertFails(adminDb.collection("moon_reports").doc("rep_alice_1").update({
    status: "REJECTED",
    updatedAt: pastDate(200),
  }));
});

test("No automatic owner admin and legacy pre-reset admin docs are revoked until valid code", async () => {
  const verifiedOwnerDb = testEnv.authenticatedContext("owner_2", {
    email: "titouanlebastadpoitou34@gmail.com",
    email_verified: true,
  }).firestore();

  // Even the former owner email has NO automatic admin access on sign-in
  await assertFails(verifiedOwnerDb.collection("moon_reports").get());
  await assertFails(verifiedOwnerDb.collection("admins").doc("owner_2").set({
    userId: "owner_2",
    displayName: "Owner",
    roleVersion: 2,
    createdAt: pastDate(1000),
  }));

  // Seed a legacy pre-reset admin record without roleVersion 2
  const legacyUid = "legacy_admin_1";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(legacyUid).set({
      userId: legacyUid,
      displayName: "Legacy Admin",
      codeHash: VALID_ADMIN_HASH,
      createdAt: pastDate(5000),
    });
  });

  const legacyDb = testEnv.authenticatedContext(legacyUid).firestore();
  // Legacy admin is revoked server-side!
  await assertFails(legacyDb.collection("moon_reports").get());
  await assertFails(legacyDb.collection("capture_photos").get());

  // Wrong code cannot upgrade legacy admin doc
  await assertFails(legacyDb.collection("admins").doc(legacyUid).update({
    userId: legacyUid,
    displayName: "Legacy Admin",
    codeHash: "0000000000000000000000000000000000000000000000000000000000000000",
    roleVersion: 2,
    createdAt: pastDate(1000),
  }));
  await assertFails(legacyDb.collection("moon_reports").get());

  // Valid code atomically upgrades legacy admin doc to roleVersion 2 -> access restored!
  await assertSucceeds(legacyDb.collection("admins").doc(legacyUid).update({
    userId: legacyUid,
    displayName: "Legacy Admin",
    codeHash: VALID_ADMIN_HASH,
    roleVersion: 2,
    createdAt: pastDate(500),
  }));
  await assertSucceeds(legacyDb.collection("moon_reports").get());
});

test("Admin bans (permanent & temp expiry) block captures and prevent self-unban", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = await grantCodeAdmin("code_admin_1", "Code Admin");

  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "Alice", 50)));

  // Non-admin cannot forge banStatus update
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    banStatus: "NONE",
    updatedAt: pastDate(500),
  }));

  // Admin applies permanent ban
  await assertSucceeds(adminDb.collection("user_profiles").doc(ALICE_UID).update({
    banStatus: "PERM",
    bannedUntilMs: 0,
    banReason: "Triche",
    updatedAt: pastDate(500),
  }));

  // Permanently banned player cannot post a capture or report
  await assertFails(aliceDb.collection("moon_captures").doc(`2026-12-21_${ALICE_UID}`).set({
    userId: ALICE_UID,
    visibility: "PUBLIC",
    displayName: "Alice",
    dateKey: "2026-12-21",
    monthKey: "2026-12",
    yearKey: "2026",
    moonPhase: "Pleine lune",
    clarityScore: 80,
    aiComment: "Clair",
    points: 100,
    rankBonusApplied: false,
    captureHour: 22,
    capturedAt: pastDate(200),
  }));
  await assertFails(aliceDb.collection("moon_reports").doc("rep_banned").set(validReportPayload(ALICE_UID)));

  // Admin switches to an expired temporary ban -> player can post again!
  await assertSucceeds(adminDb.collection("user_profiles").doc(ALICE_UID).update({
    banStatus: "TEMP",
    bannedUntilMs: Date.now() - 60000,
    updatedAt: pastDate(200),
  }));
  await assertSucceeds(aliceDb.collection("moon_captures").doc(`2026-12-21_${ALICE_UID}`).set({
    userId: ALICE_UID,
    visibility: "PUBLIC",
    displayName: "Alice",
    dateKey: "2026-12-21",
    monthKey: "2026-12",
    yearKey: "2026",
    moonPhase: "Pleine lune",
    clarityScore: 80,
    aiComment: "Clair",
    points: 100,
    rankBonusApplied: false,
    captureHour: 22,
    capturedAt: pastDate(100),
  }));
});

test("capture_photos are readable only by owner/admin and game_events writable only by admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = await grantCodeAdmin("owner_admin", "Code Admin");

  const photoId = `2026-12-21_${ALICE_UID}`;
  await assertSucceeds(aliceDb.collection("capture_photos").doc(photoId).set({
    captureId: photoId,
    userId: ALICE_UID,
    displayName: "Alice",
    dateKey: "2026-12-21",
    moonPhase: "Croissant",
    clarityScore: 82,
    photoBase64: "dGVzdA==",
    createdAt: pastDate(500),
  }));

  await assertFails(bobDb.collection("capture_photos").doc(photoId).get());
  await assertFails(bobDb.collection("capture_photos").get());
  await assertSucceeds(aliceDb.collection("capture_photos").doc(photoId).get());
  await assertSucceeds(adminDb.collection("capture_photos").get());

  // Events (0-25 cap)
  await assertFails(aliceDb.collection("game_events").doc("ev_1").set({
    title: "Nuit de la Pleine Lune",
    description: "Double défi ce soir !",
    bonusPoints: 25,
    status: "ACTIVE",
    createdBy: ALICE_UID,
    createdAt: pastDate(500),
    updatedAt: pastDate(500),
  }));
  await assertFails(adminDb.collection("game_events").doc("ev_too_high").set({
    title: "Excès de bonus",
    description: "Trop élevé !",
    bonusPoints: 26,
    status: "ACTIVE",
    createdBy: "owner_admin",
    createdAt: pastDate(500),
    updatedAt: pastDate(500),
  }));
  await assertSucceeds(adminDb.collection("game_events").doc("ev_1").set({
    title: "Nuit de la Pleine Lune",
    description: "Défi spécial ce soir !",
    bonusPoints: 25,
    status: "ACTIVE",
    createdBy: "owner_admin",
    createdAt: pastDate(500),
    updatedAt: pastDate(500),
  }));
  await assertSucceeds(bobDb.collection("game_events").get());
});

test("Lunar points: max +3 per capture, cannot forge starting balance, profile edits free for owners", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = await grantCodeAdmin("code_admin_2", "Code Admin");

  // Cannot forge non-zero starting lunarPoints or profileEditCount
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 0),
    lunarPoints: 100,
    profileEditCount: 0,
  }));

  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 0),
    lunarPoints: 0,
    profileEditCount: 0,
  }));

  // First profile edit is FREE
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    displayName: "Séléné",
    avatarIcon: "rocket",
    profileEditCount: 1,
    lunarPoints: 0,
    updatedAt: pastDate(4000),
  }));

  // Subsequent profile/pseudo edits remain FREE for every owner without admin rights
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    displayName: "Astérion",
    avatarIcon: "crown",
    profileEditCount: 2,
    lunarPoints: 0,
    updatedAt: pastDate(3500),
  }));

  // Cannot mint lunarPoints without incrementing totalCaptures
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 60,
    updatedAt: pastDate(3000),
  }));

  // Valid capture increments totalCaptures by 1 and lunarPoints by max +3 (1 base + 2 streak bonus)
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    totalCaptures: 1,
    lunarPoints: 3,
    updatedAt: pastDate(2500),
  }));

  // Trying to mint +10 lunarPoints on a single capture fails!
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    totalCaptures: 2,
    lunarPoints: 13,
    updatedAt: pastDate(2000),
  }));

  // Admin can seed lunar points
  await assertSucceeds(adminDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 65,
    updatedAt: pastDate(1500),
  }));

  // Owner cannot arbitrarily alter lunarPoints during a profile edit
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    displayName: "Lyra",
    profileEditCount: 3,
    lunarPoints: 75,
    updatedAt: pastDate(1000),
  }));

  // Changing avatarIcon or uploading a custom avatarPhotoBase64 is ALWAYS FREE
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    avatarIcon: "stars",
    avatarPhotoBase64: "dGVzdF9hdmF0YXI=",
    updatedAt: pastDate(300),
  }));
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    avatarIcon: "moon",
    avatarPhotoBase64: "",
    updatedAt: pastDate(100),
  }));
});

test("Spotify link grants +10 lunar points strictly once and admin can adjust lunar/ranking points", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = await grantCodeAdmin("code_admin_3", "Code Admin");

  // Cannot forge spotifyBonusClaimed or spotifyLinked on create
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 50),
    lunarPoints: 10,
    spotifyLinked: true,
    spotifyBonusClaimed: true,
  }));

  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 50),
    lunarPoints: 0,
    spotifyLinked: false,
    spotifyBonusClaimed: false,
  }));

  // First Spotify link with wrong bonus (+20) fails
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    spotifyLinked: true,
    spotifyBonusClaimed: true,
    spotifyDisplayName: "Alice SP",
    lunarPoints: 20,
    updatedAt: pastDate(4000),
  }));

  // First Spotify link claiming exact +10 lunar points succeeds!
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    spotifyLinked: true,
    spotifyBonusClaimed: true,
    spotifyDisplayName: "Alice SP",
    spotifyCurrentTrack: "Clair de Lune",
    spotifyCurrentArtist: "Debussy",
    spotifyCurrentTrackId: "12345trackId",
    spotifyCurrentTrackUrl: "https://open.spotify.com/track/12345",
    spotifyCurrentPreviewUrl: "https://p.scdn.co/mp3-preview/sample",
    spotifyUpdatedAtMs: Date.now(),
    lunarPoints: 10,
    updatedAt: pastDate(3500),
  }));

  // Playback sync keeping lunarPoints unchanged succeeds
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    spotifyCurrentTrack: "Fly Me To The Moon",
    spotifyCurrentArtist: "Frank Sinatra",
    spotifyCurrentTrackId: "67890trackId",
    spotifyCurrentPreviewUrl: "https://p.scdn.co/mp3-preview/sample2",
    spotifyUpdatedAtMs: Date.now(),
    updatedAt: pastDate(3000),
  }));

  // Cannot revert spotifyBonusClaimed to false to farm the bonus again
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    spotifyLinked: false,
    spotifyBonusClaimed: false,
    updatedAt: pastDate(2500),
  }));

  // Unlinking leaves spotifyBonusClaimed true
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    spotifyLinked: false,
    spotifyDisplayName: "",
    spotifyCurrentTrack: "",
    spotifyCurrentArtist: "",
    spotifyCurrentTrackUrl: "",
    updatedAt: pastDate(2000),
  }));

  // Re-linking cannot claim +10 lunar points a second time!
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    spotifyLinked: true,
    spotifyBonusClaimed: true,
    spotifyDisplayName: "Alice SP",
    lunarPoints: 20,
    updatedAt: pastDate(1500),
  }));

  // Re-linking WITHOUT claiming bonus succeeds
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    spotifyLinked: true,
    spotifyDisplayName: "Alice SP",
    updatedAt: pastDate(1200),
  }));

  // Admin can add/remove lunarPoints AND remove ranking points (allTimePoints)
  await assertSucceeds(adminDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 25,
    allTimePoints: 30,
    updatedAt: pastDate(800),
  }));
  await assertSucceeds(adminDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 0,
    allTimePoints: 0,
    updatedAt: pastDate(400),
  }));

  // Admin cannot set negative points
  await assertFails(adminDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: -5,
    allTimePoints: 0,
    updatedAt: pastDate(200),
  }));
});

test("Player card customization supports up to 200 trophies and enforces Shop cosmetic ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = await grantCodeAdmin("code_admin_4", "Code Admin");
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "Alice", 10)));

  const manyTrophies = Array.from({ length: 200 }, (_, i) => `trophy_${i}`);
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardTheme: "violet",
    cardBio: "Chasseuse d'éclipses en UTC+1",
    featuredTrophyId: "trophy_0",
    favoriteTrackTitle: "Clair de Lune",
    favoriteTrackArtist: "Claude Debussy",
    favoriteTrackUrl: "https://open.spotify.com/track/123",
    favoriteTrackPreviewUrl: "https://audio-ssl.itunes.apple.com/sample.m4a",
    countryCode: "FR",
    unlockedTrophies: manyTrophies,
    updatedAt: pastDate(1000),
  }));

  // Cannot equip unowned Shop backdrop or theme or icon
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    appBackdrop: "nebula",
    updatedAt: pastDate(950),
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardTheme: "aurora",
    updatedAt: pastDate(940),
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    avatarIcon: "comet",
    updatedAt: pastDate(930),
  }));

  // Cannot claim Shop item without paying exact lunarPoints
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    unlockedShopItems: ["backdrop_nebula"],
    appBackdrop: "nebula",
    updatedAt: pastDate(920),
  }));

  // Admin gives 20 lunarPoints -> buying backdrop_nebula (15 pts) leaves exact 5 lunarPoints!
  await assertSucceeds(adminDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 20,
    updatedAt: pastDate(910),
  }));
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 5,
    unlockedShopItems: ["backdrop_nebula"],
    appBackdrop: "nebula",
    updatedAt: pastDate(905),
  }));

  // Switching back to midnight and re-equipping owned backdrop_nebula succeeds for free
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    appBackdrop: "midnight",
    updatedAt: pastDate(902),
  }));
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    appBackdrop: "nebula",
    updatedAt: pastDate(901),
  }));

  // Reject favoriteTrackTitle > 120 chars
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    favoriteTrackTitle: "a".repeat(121),
    updatedAt: pastDate(900),
  }));

  // Reject invalid cardTheme
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardTheme: "neon_invalid",
    updatedAt: pastDate(800),
  }));

  // Reject invalid countryCode
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    countryCode: "FRANCE",
    updatedAt: pastDate(700),
  }));

  // Reject cardBio > 100 chars
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardBio: "a".repeat(101),
    updatedAt: pastDate(600),
  }));

  // Reject > 205 trophies
  const tooManyTrophies = Array.from({ length: 206 }, (_, i) => `trophy_${i}`);
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    unlockedTrophies: tooManyTrophies,
    updatedAt: pastDate(400),
  }));

  // Owner can post countryCode on moon_captures (country-only heatmap) & self-delete all owned docs
  await assertSucceeds(aliceDb.collection("moon_captures").doc(`2026-12-22_${ALICE_UID}`).set({
    userId: ALICE_UID,
    visibility: "PUBLIC",
    displayName: "Alice",
    dateKey: "2026-12-22",
    monthKey: "2026-12",
    yearKey: "2026",
    moonPhase: "Gibbeuse",
    clarityScore: 90,
    aiComment: "Magnifique",
    points: 110,
    rankBonusApplied: false,
    captureHour: 22,
    countryCode: "FR",
    capturedAt: pastDate(200),
  }));
  await assertSucceeds(aliceDb.collection("moon_captures").doc(`2026-12-22_${ALICE_UID}`).delete());
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).delete());
});

test("Tiered 100+ cosmetics enforce exact lunar pricing, cardFrame ownership, and 200-item cap", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = await grantCodeAdmin("code_admin_5", "Code Admin");

  // Cannot start with paid theme, frame, or exclusive avatar at creation
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 0),
    cardFrame: "r3_cosmic_prism",
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 0),
    cardTheme: "r1_indigo_dusk",
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 0),
    avatarIcon: "r2_phoenix",
  }));

  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 10),
    cardTheme: "gold",
    cardFrame: "none",
  }));

  // Cannot equip unowned cardFrame, tiered theme, or tiered avatar
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardFrame: "r3_cosmic_prism",
    updatedAt: pastDate(900),
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardTheme: "r1_indigo_dusk",
    updatedAt: pastDate(890),
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    avatarIcon: "r2_phoenix",
    updatedAt: pastDate(880),
  }));

  // Admin seeds 100 lunar points
  await assertSucceeds(adminDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 100,
    updatedAt: pastDate(850),
  }));

  // Forged price (paying 5 instead of 15 for theme_r1_indigo_dusk) fails
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 95,
    unlockedShopItems: ["theme_r1_indigo_dusk"],
    cardTheme: "r1_indigo_dusk",
    updatedAt: pastDate(840),
  }));

  // Buying theme_r1_indigo_dusk (15 pts) succeeds -> 85 lunarPoints
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 85,
    unlockedShopItems: ["theme_r1_indigo_dusk"],
    cardTheme: "r1_indigo_dusk",
    updatedAt: pastDate(830),
  }));

  // Buying frame_r3_cosmic_prism (50 pts) succeeds -> 35 lunarPoints
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 35,
    unlockedShopItems: ["theme_r1_indigo_dusk", "frame_r3_cosmic_prism"],
    cardFrame: "r3_cosmic_prism",
    updatedAt: pastDate(820),
  }));

  // Buying avatar_r2_phoenix (30 pts) succeeds -> 5 lunarPoints
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 5,
    unlockedShopItems: ["theme_r1_indigo_dusk", "frame_r3_cosmic_prism", "avatar_r2_phoenix"],
    avatarIcon: "r2_phoenix",
    updatedAt: pastDate(810),
  }));

  // Free starter frame switch and re-equip of owned frame succeed without spending lunar points
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardFrame: "lunar_thin",
    updatedAt: pastDate(800),
  }));
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardFrame: "r3_cosmic_prism",
    updatedAt: pastDate(790),
  }));

  // Exceeding 200 unlockedShopItems fails
  const tooManyShop = Array.from({ length: 201 }, (_, i) => `theme_r1_item_${i}`);
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    unlockedShopItems: tooManyShop,
    updatedAt: pastDate(780),
  }));

  // Exact buyShopItem auto-equip + milestone trophy transaction works cleanly even when unlockedShopItems starts absent
  const claireUid = "claire_shop_test";
  const claireDb = testEnv.authenticatedContext(claireUid).firestore();
  await assertSucceeds(claireDb.collection("user_profiles").doc(claireUid).set(validProfilePayload(claireUid, "Claire", 0)));
  await assertSucceeds(adminDb.collection("user_profiles").doc(claireUid).update({
    lunarPoints: 50,
    updatedAt: pastDate(750),
  }));
  await assertSucceeds(claireDb.collection("user_profiles").doc(claireUid).update({
    lunarPoints: 35,
    unlockedShopItems: ["avatar_r1_comet"],
    avatarIcon: "r1_comet",
    avatarPhotoBase64: "",
    unlockedTrophies: ["card_stylist", "shop_first_buy"],
    updatedAt: pastDate(740),
  }));
});

test("Admin-exclusive cosmetics and admin_guardian bonus trophy are strictly restricted to verified admins", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = await grantCodeAdmin(ADMIN_UID, "SuperAdmin");

  // Non-admin cannot create profile with admin cosmetics or admin_guardian trophy
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 0),
    cardTheme: "admin_sovereign",
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 0),
    cardFrame: "admin_royal_halo",
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 0),
    avatarIcon: "admin_shield",
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).set({
    ...validProfilePayload(ALICE_UID, "Alice", 0),
    unlockedTrophies: ["admin_guardian"],
  }));

  // Normal create succeeds
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "Alice", 0)));

  // Non-admin cannot update to admin cosmetics or grant admin_guardian trophy
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardTheme: "admin_sovereign",
    updatedAt: pastDate(500),
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    cardFrame: "admin_royal_halo",
    updatedAt: pastDate(490),
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    avatarIcon: "admin_shield",
    updatedAt: pastDate(480),
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    unlockedTrophies: ["admin_guardian"],
    updatedAt: pastDate(470),
  }));

  // Verified admin creates profile normally, then can equip admin cosmetics + unlock admin_guardian (even alongside 200 regular trophies)
  await assertSucceeds(adminDb.collection("user_profiles").doc(ADMIN_UID).set(validProfilePayload(ADMIN_UID, "SuperAdmin", 0)));
  const twoHundredPlusAdmin = [
    ...Array.from({ length: 200 }, (_, i) => `trophy_${i}`),
    "admin_guardian",
  ];
  await assertSucceeds(adminDb.collection("user_profiles").doc(ADMIN_UID).update({
    cardTheme: "admin_sovereign",
    cardFrame: "admin_royal_halo",
    avatarIcon: "admin_shield",
    unlockedTrophies: twoHundredPlusAdmin,
    updatedAt: pastDate(400),
  }));
});

test("Verified admin can self-give points and shop cosmetics and ban any player including null optional fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = await grantCodeAdmin(ADMIN_UID, "SuperAdmin");

  // Create Admin's own profile and Alice's profile
  await assertSucceeds(adminDb.collection("user_profiles").doc(ADMIN_UID).set(validProfilePayload(ADMIN_UID, "SuperAdmin", 0)));
  await assertSucceeds(aliceDb.collection("user_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "Alice", 10)));

  // Non-admin cannot self-give lunarPoints or unlockedShopItems
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    lunarPoints: 500,
    allTimePoints: 1000,
    updatedAt: pastDate(500),
  }));
  await assertFails(aliceDb.collection("user_profiles").doc(ALICE_UID).update({
    unlockedShopItems: ["backdrop_nebula", "theme_aurora"],
    updatedAt: pastDate(490),
  }));

  // Verified admin CAN self-give lunarPoints and allTimePoints on their own document!
  await assertSucceeds(adminDb.collection("user_profiles").doc(ADMIN_UID).update({
    lunarPoints: 500,
    allTimePoints: 1000,
    updatedAt: pastDate(450),
  }));

  // Verified admin CAN self-give shop cosmetics + milestone trophies on their own document!
  await assertSucceeds(adminDb.collection("user_profiles").doc(ADMIN_UID).update({
    unlockedShopItems: ["backdrop_nebula", "theme_aurora", "frame_r3_cosmic_prism"],
    unlockedTrophies: ["admin_guardian", "shop_first_buy", "shop_collector_3"],
    updatedAt: pastDate(440),
  }));

  // Seed legacy/null optional fields on a target player and verify admin can still TEMP ban, PERM ban, and unban cleanly
  const legacyTargetUid = "legacy_target_1";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("user_profiles").doc(legacyTargetUid).set({
      ...validProfilePayload(legacyTargetUid, "LegacyUser", 25),
      lunarPoints: null,
      profileEditCount: null,
      avatarIcon: "",
    });
  });

  await assertSucceeds(adminDb.collection("user_profiles").doc(legacyTargetUid).update({
    banStatus: "TEMP",
    bannedUntilMs: Date.now() + 3600000,
    banReason: "Abus",
    updatedAt: pastDate(400),
  }));
  await assertSucceeds(adminDb.collection("user_profiles").doc(legacyTargetUid).update({
    banStatus: "PERM",
    bannedUntilMs: 0,
    banReason: "",
    updatedAt: pastDate(300),
  }));
  await assertSucceeds(adminDb.collection("user_profiles").doc(legacyTargetUid).update({
    banStatus: "NONE",
    bannedUntilMs: 0,
    banReason: "",
    updatedAt: pastDate(200),
  }));
});
