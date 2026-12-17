# Daily Planner for Android

A standalone native Android app with a resizable home-screen App Widget, daily/tomorrow task planning, follow-up tracking, local persistence, and scheduled reminder notifications.

## Requirements
- Android Studio Ladybug or newer
- JDK 17
- Android SDK 35

## Build
1. Open this folder in Android Studio.
2. Allow Gradle sync.
3. Run the `app` configuration on an Android 8.0+ device.
4. Long-press the home screen, choose Widgets, and add **Daily Planner**.

## Current functionality
- Add plans and follow-ups.
- Assign a date and normal/high priority.
- Mark tasks complete and delete items.
- See today's tasks, pending follow-ups, and a tomorrow preview.
- Home-screen widget showing today's task progress and pending follow-ups.
- Optional local reminder notification using AlarmManager.
- Local persistence using SharedPreferences; no account or network required.

## Next engineering steps
- Add automated unit and instrumentation tests.
- Replace JSON SharedPreferences storage with Room for larger datasets and migrations.
- Add edit/reschedule flows and follow-up snooze.
- Add widget task-completion controls.
- Rebuild reminder alarms after reboot by persisting/re-registering scheduled alarms.
- Validate widget behavior across launchers and Android OEM battery policies.
