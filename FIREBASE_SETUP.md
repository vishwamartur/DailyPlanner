# Firebase services setup

Project: `dayplannerapp-8a0c6`  
Android application ID: `com.example.dailyplanner`

## Android SDK modules included

Firebase BoM 35.3.0 is used for Authentication, Firestore, Storage, Realtime
Database, Cloud Functions, Data Connect, Cloud Messaging, Analytics, Remote
Config, In-App Messaging, App Check (Play Integrity), Crashlytics, Performance
Monitoring and Firebase AI Logic.

Google sign-in uses Android Credential Manager. Phone sign-in uses Firebase SMS
verification. Existing task and stock-note sync remains in Firestore under
`users/{uid}/tasks/{taskId}` and `users/{uid}/stockNotes/{noteId}`.

SDK inclusion does not provision or enable a Firebase product. Each service must
be configured and tested before app code uses it. Firestore remains the primary
planner database; Realtime Database is an optional SDK, not a second source of
truth.

## Provision the existing project

```bash
npm install -g firebase-tools
firebase login
firebase use dayplannerapp-8a0c6
firebase apps:list ANDROID --project dayplannerapp-8a0c6
```

If the Android app does not already exist, register it:

```bash
firebase apps:create ANDROID DailyPlanner --package-name com.example.dailyplanner --project dayplannerapp-8a0c6
```

Use the actual Android App ID returned by Firebase:

```bash
firebase apps:sdkconfig ANDROID <ANDROID_APP_ID> --project dayplannerapp-8a0c6 > app/google-services.json
```

Never guess or hand-author this file. Add debug and release SHA-1/SHA-256
fingerprints in Firebase project settings.

## Authentication

In Firebase Console → Authentication → Sign-in method:
- Enable Google and configure OAuth consent/support details.
- Enable Phone only after reviewing SMS region policy, quotas, abuse controls
  and billing. SMS charges and verification limits apply.
- Add signing fingerprints and test both providers on real devices.

## Firestore and Storage

Inspect existing Firestore database edition, location and data before creating
anything. Deploy checked-in owner-only rules after review:

```bash
firebase deploy --only firestore:rules,firestore:indexes,storage --project dayplannerapp-8a0c6
```

Storage is limited to each user's own `users/{uid}/uploads` directory, files
under 10 MiB, and image/PDF MIME types.

## Remaining service setup

- Create/select a Storage bucket and confirm region and billing.
- Configure FCM and Android notification channels/permission before push use.
- Configure App Check Play Integrity with debug testing first; enforce gradually.
- Enable Crashlytics and Performance Monitoring; add their Gradle plugins and
  validate mapping/symbol upload before relying on dashboards.
- Enable Analytics before Remote Config, In-App Messaging or A/B Testing.
- Provision Functions, Data Connect and AI Logic only when backend resources,
  billing, region, data model and security requirements are ready.
- Realtime Database is an optional alternative; do not mirror planner data into
  it without an explicit consistency strategy.

## Safety and rollout

Never deploy open/test rules, commit service-account keys or OAuth secrets, or
enforce App Check before validating debug and production attestation. Do not
enable production phone OTP without SMS region and cost controls. Test account
deletion, sign-out, export, offline behavior, cross-device sync and user-data
isolation before release. Some products require the Blaze billing plan.

## Firebase Agent Skills

For all Firebase changes, install and use the official Codex skills:

```bash
npx skills add firebase/agent-skills --agent=codex
npx skills update
```

Use the appropriate Firebase skills before changing Firebase configuration,
rules, authentication, database schema or deployment. If the skills are not
available in the environment, install them before performing those operations.
