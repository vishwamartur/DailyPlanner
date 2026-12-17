# DailyPlanner — agent instructions

## Firebase is the backend

This project uses Firebase project `dayplannerapp-8a0c6`. For every task involving Firebase (Authentication, Google sign-in, phone OTP, Cloud Firestore, rules, indexes, CLI setup, or Firebase configuration):

1. Always inspect and use the relevant official Firebase Agent Skill before changing code or project configuration.
2. Install/update the official skills in this repository's Codex environment with:
   ```bash
   npx skills add firebase/agent-skills --agent=codex
   npx skills update
   ```
3. Use the focused skills:
   - `firebase-basics` for CLI authentication, project selection, Android app registration, and `google-services.json`.
   - `firebase-auth-basics` for Firebase Authentication and provider setup.
   - `firebase-firestore` for Firestore database, Android SDK, data modeling, and indexes.
   - `firestore-rules-creation` for Firestore Security Rules.
4. Prefer Firebase CLI and Firebase MCP tools for project operations. Never fabricate Firebase app IDs, client IDs, credentials, SHA fingerprints, database IDs, or deployment results.
5. Never commit service-account private keys, OAuth client secrets, debug tokens, or user credentials. Treat `google-services.json` as project configuration (not a private key), but only add the real file downloaded from the specified Firebase project.
6. Firestore data must be scoped under the authenticated user's UID. Rules must default-deny and validate document fields; never deploy permissive test rules.
7. Do not enable phone authentication until the project owner has reviewed SMS region policy and cost/abuse controls. Do not claim provider setup, app registration, or a successful build unless verified.
8. Preserve the existing application ID `com.example.dailyplanner` unless the user explicitly requests a package-name change.

## Current Firebase target

- Project ID: `dayplannerapp-8a0c6`
- Android application ID: `com.example.dailyplanner`
- Required providers: Google and Phone
- Database: Cloud Firestore (inspect existing database edition/location before creating or changing it)
