# Daily Planner for Android

A native Android planner for daily tasks, customer follow-ups, paint inventory and purchase-order notes. The refreshed interface uses a premium glass-inspired visual system with translucent surfaces, soft gradients, rounded cards and an adaptive launcher icon.

## Requirements
- JDK 17
- Android SDK Platform 36
- Android Gradle Plugin 8.9.1 / Gradle 8.11.1
- Android 8.0 (API 26) or newer

## Build
1. Open this repository in Android Studio.
2. Install Android SDK Platform 36 and Build Tools 36.0.0.
3. Sync Gradle and run the `app` configuration on a device or emulator.
4. Long-press the home screen, choose Widgets, and add **Daily Planner**.

## Current functionality
- Daily dashboard with task completion progress and summary metrics.
- Add plans and follow-ups with date, priority and optional reminder.
- Mark tasks complete and delete items.
- Today, tomorrow and custom-date schedule views.
- Track paint stock and purchase-order notes for Asian Paints, Birla Opus and other brands.
- Record product, variant/shade/pack size, stock remaining, status, order quantity and supplier notes.
- Prioritize out-of-stock and low-stock products; mark orders as placed.
- Home-screen widget and local reminder notifications.
- Local SharedPreferences persistence; no account or network required.

## Design and platform support
- Glass-inspired cards and gradient dashboard, with accessible text contrast and touch targets.
- Adaptive launcher icon with Android themed monochrome icon support.
- Edge-to-edge system-bar insets and modern navigation-bar treatment.
- Compiles and targets API 36, with minimum API 26 support. Android 17 (API 37) runtime behavior still requires device/emulator validation; targeting API 36 does not replace Android 17 compatibility testing.

## Next engineering steps
- Add automated unit and instrumentation tests.
- Replace JSON SharedPreferences storage with Room for larger datasets and migrations.
- Add edit/reschedule flows and follow-up snooze.
- Add widget task-completion controls.
- Rebuild reminder alarms after reboot.
- Validate on Android 17 and representative OEM launchers.

## Data storage, backup and restore
- Tasks, follow-ups and paint stock/order notes are stored locally on the device in the app's private SharedPreferences file (`daily_planner.xml`).
- Android Auto Backup is enabled for this data, including cloud backup and device-to-device transfer.
- On a supported Android setup, reinstalling the app or setting up a replacement device can restore the backed-up data automatically when the same Google account is used and Android backup/restore is enabled.
- Restore is controlled by Android and may happen during device setup or first install; it is not guaranteed to be immediate or available on every OEM/device.
- Uninstalling normally deletes the app's local private data. If Android backup is disabled, unavailable, or has not completed a backup, the data cannot be recovered automatically. For important business inventory records, keep a separate export/backup option as an additional safeguard.

## Firebase backend (in progress)

The Android codebase is prepared for Firebase project `dayplannerapp-8a0c6` and keeps the existing application ID `com.example.dailyplanner`.

- Firebase Authentication dependencies are configured.
- Google sign-in uses Android Credential Manager and exchanges the Google ID token with Firebase Authentication.
- Phone sign-in uses Firebase SMS OTP verification. Phone numbers must be entered in E.164 format (for example, `+919876543210`). SMS rates may apply.
- After sign-in, task and paint-stock data syncs to UID-scoped Firestore paths: `users/{uid}/tasks/{taskId}` and `users/{uid}/stockNotes/{noteId}`.
- SharedPreferences remains the offline cache. When a user's cloud collection is empty, the current local collection is uploaded on first sync; when cloud data exists, it becomes the local copy.

### Firebase project provisioning (required once)

The repository does not contain a generated `google-services.json` yet. Register the Android app in the existing Firebase project using an authenticated Firebase CLI session:

```bash
npx -y firebase-tools@latest login
npx -y firebase-tools@latest apps:create ANDROID DailyPlanner --package-name com.example.dailyplanner --project dayplannerapp-8a0c6
# Copy the Android App ID printed above into the next command:
npx -y firebase-tools@latest apps:sdkconfig ANDROID <ANDROID_APP_ID> --project dayplannerapp-8a0c6 > app/google-services.json
```

Then enable **Google** and **Phone** providers in Firebase Console → Authentication → Sign-in method. Add the app's SHA-1 and SHA-256 signing-certificate fingerprints (debug and release as applicable). Configure an SMS region allowlist before enabling production phone OTP. Google sign-in also requires the project's generated Web OAuth client ID, supplied through `google-services.json`.

Before using Firestore, inspect the project's existing database and edition. Create/select the appropriate database and deploy owner-only Firestore rules for the UID-scoped paths above. Do not use open/test rules. The Google Services Gradle plugin is applied when `app/google-services.json` exists; this keeps CI builds possible before project registration is completed.

**Provisioning and live authentication are not yet verified.** Do not treat the Firebase backend as production-ready until the Android app is registered, the real config file is present, providers and Firestore are enabled, security rules are deployed, and sign-in plus cross-device sync have been tested.
