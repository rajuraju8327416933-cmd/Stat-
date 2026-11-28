/**
 * VideoStar Owner Admin Bootstrap Script
 *
 * Assigns the single authorized Owner Admin custom claim (`ownerAdmin: true`)
 * AND writes the read-only `/config/admin` document in Cloud Firestore.
 *
 * USAGE (Run locally on your workstation — NEVER embed service account keys in the Android APK):
 *   1. Download a Firebase Admin SDK service account JSON from Firebase Console > Project Settings > Service Accounts.
 *   2. Export GOOGLE_APPLICATION_CREDENTIALS="/path/to/service-account.json"
 *   3. Run:
 *        node firebase/set-owner-claim.mjs <OWNER_FIREBASE_UID> <OWNER_EMAIL>
 */

import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { getFirestore, FieldValue } from 'firebase-admin/firestore';

const [ownerUid, ownerEmail] = process.argv.slice(2);

if (!ownerUid || !ownerEmail) {
  console.error('Usage: node firebase/set-owner-claim.mjs <OWNER_FIREBASE_UID> <OWNER_EMAIL>');
  process.exit(1);
}

initializeApp({
  credential: applicationDefault(),
});

async function main() {
  const auth = getAuth();
  const db = getFirestore();

  await auth.setCustomUserClaims(ownerUid, { ownerAdmin: true });

  await db.doc('config/admin').set(
    {
      ownerUid,
      ownerEmail,
      updatedAt: FieldValue.serverTimestamp(),
    },
    { merge: true }
  );

  console.log(`Owner admin privileges granted to UID ${ownerUid} (${ownerEmail}).`);
  console.log('The owner must sign out and sign back in to refresh their Firebase ID token.');
}

main().catch((err) => {
  console.error('Failed to assign owner admin claim:', err);
  process.exit(1);
});
