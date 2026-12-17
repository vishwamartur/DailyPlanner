# Daily Planner for Android

A native, local-first Android planner for daily tasks, customer follow-ups, paint inventory and purchase-order notes. The interface uses a premium glass-inspired visual system with translucent surfaces, soft gradients, rounded cards and an adaptive launcher icon.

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
- Local SharedPreferences persistence; no account, backend or network connection required.

## Design and platform support
- Glass-inspired cards and gradient dashboard, with accessible text contrast and touch targets.
- Adaptive launcher icon with Android themed monochrome icon support.
- Edge-to-edge system-bar insets and modern navigation-bar treatment.
- Compiles and targets API 36, with minimum API 26 support. Android 17 (API 37) runtime behavior still requires device/emulator validation; targeting API 36 does not replace Android 17 compatibility testing.

## Data storage, backup and restore
- Tasks, follow-ups and paint stock/order notes are stored locally on the device in the app's private SharedPreferences file (`daily_planner.xml`).
- Android Auto Backup is enabled for this data, including cloud backup and device-to-device transfer.
- On a supported Android setup, reinstalling the app or setting up a replacement device can restore the backed-up data automatically when the same Google account is used and Android backup/restore is enabled.
- Restore is controlled by Android and may happen during device setup or first install; it is not guaranteed to be immediate or available on every OEM/device.
- Uninstalling normally deletes the app's local private data. If Android backup is disabled, unavailable, or has not completed a backup, the data cannot be recovered automatically. For important business inventory records, keep a separate export/backup option as an additional safeguard.

## Next engineering steps
- Add automated unit and instrumentation tests.
- Add manual JSON export/import with validation and recovery safeguards.
- Replace JSON SharedPreferences storage with Room for larger datasets and migrations.
- Add edit/reschedule flows and follow-up snooze.
- Add widget task-completion controls.
- Rebuild reminder alarms after reboot.
- Validate on Android 17 and representative OEM launchers.
