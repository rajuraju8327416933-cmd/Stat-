# VideoStar Native Android Setup & APK Build Guide

**Package Name:** `com.videostar.app`
**Tech Stack:** Kotlin 2.1, Jetpack Compose, Material 3, MVVM, Android Media3 ExoPlayer, Firebase (Auth, Cloud Firestore, Cloud Storage), Google AdMob (Test Mode)

> **Important Honesty Notice:**
> This project ships with a **development template** (`app/google-services.json.template`) and **official Google AdMob Test IDs**. It does **not** include fake production credentials, and Firebase / AdMob production accounts are **not** connected until you complete the manual steps below.

---

## Step 1: Create & Connect Your Firebase Project

1. Open the [Firebase Console](https://console.firebase.google.com/) and create a new project (e.g., `videostar-dev`).
2. Add an **Android App** with package name:
   ```
   com.videostar.app
   ```
3. Download the generated `google-services.json` file and place it at:
   ```
   app/google-services.json
   ```
   *(Do not commit `app/google-services.json` to public Git repositories.)*
4. Enable these Firebase services in the Console:
   - **Authentication** → Enable **Email/Password** sign-in provider.
   - **Cloud Firestore** → Create database in Production Mode.
   - **Cloud Storage** → Create default storage bucket.

---

## Step 2: Deploy Backend Owner-Only Security Rules

Client-side UI restrictions are **never** trusted alone. Deploy both hardened security rule files and composite indexes via Firebase CLI:

```bash
firebase init firestore storage
# Point firestore.rules -> firebase/firestore.rules
# Point firestore.indexes.json -> firebase/firestore.indexes.json
# Point storage.rules -> firebase/storage.rules

firebase deploy --only firestore:rules,firestore:indexes,storage
```

What the rules enforce on Firebase servers:
- **Only the single authorized Owner Admin** (`request.auth.token.ownerAdmin == true` or `/config/admin.ownerUid`) can upload MP4/thumbnails to Cloud Storage and create, edit, publish, unpublish, or delete documents in `/videos/{videoId}`.
- **Normal users** can only read videos where `status == 'PUBLISHED'`, record their own private watch history (`/users/{uid}/watchHistory`), like published videos atomically, and post comments.
- **`/config/admin`** is strictly read-only (`allow write: if false;`) so no client can ever escalate privileges.

---

## Step 3: Authorize the Single Owner Account

1. In Firebase Console → **Authentication → Users**, create your single Owner account (Email + Password) and copy its **User UID**.
2. Assign the `ownerAdmin: true` custom claim and create `/config/admin` securely from your machine using the provided bootstrap script:
   ```bash
   export GOOGLE_APPLICATION_CREDENTIALS="/path/to/your-firebase-service-account.json"
   node firebase/set-owner-claim.mjs <OWNER_UID> <OWNER_EMAIL>
   ```
   *(Alternatively, create document `config/admin` manually in Firebase Console with fields `ownerUid: "<OWNER_UID>"` and `ownerEmail: "<OWNER_EMAIL>"`.)*

---

## Step 4: Optional Local Firebase Emulator Mode

For offline development without touching a live Firebase project, set in `gradle.properties`:

```properties
videostar.useFirebaseEmulator=true
videostar.emulatorHost=10.0.2.2
```

Then start the emulators:
```bash
firebase emulators:start --only auth,firestore,storage
```

---

## Step 5: Google AdMob Configuration (Test Mode vs Production)

The project is pre-wired with **official Google AdMob Test IDs**:
- Test App ID (`AndroidManifest.xml`): `ca-app-pub-3940256099942544~3347511713`
- Test Banner Unit ID (`app/build.gradle.kts`): `ca-app-pub-3940256099942544/6300978111`
- Test Interstitial Unit ID (`app/build.gradle.kts`): `ca-app-pub-3940256099942544/1033173712`

Before releasing to Google Play:
1. Create an AdMob account and register `com.videostar.app`.
2. Replace the test App ID in `app/src/main/AndroidManifest.xml`.
3. Replace `ADMOB_BANNER_UNIT_ID`, `ADMOB_INTERSTITIAL_UNIT_ID`, and set `ADMOB_USING_TEST_IDS` to `false` for release builds in `app/build.gradle.kts`.

---

## Step 6: Open in Android Studio & Build APK

1. Open this project root folder in **Android Studio Ladybug (2024.2+)** with **JDK 17**.
2. Let Gradle sync (`gradle/libs.versions.toml` resolves all Jetpack Compose, Material 3, Media3 ExoPlayer, Firebase BOM, Coil, and AdMob dependencies).
3. Build a debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   Output: `app/build/outputs/apk/debug/app-debug.apk`
4. Build a signed release APK/AAB:
   Configure a release signing keystore in `app/build.gradle.kts` (via environment variables, never hardcoded passwords) and run:
   ```bash
   ./gradlew assembleRelease
   ```
