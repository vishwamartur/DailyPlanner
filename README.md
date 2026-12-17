# Daily Planner for Android

A standalone native Android app with daily planning, follow-up tracking, paint stock/order notes, local persistence, reminders, and a home-screen widget.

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
- Add plans and follow-ups with date and normal/high priority.
- Mark tasks complete and delete items.
- See today's tasks, pending follow-ups, and a tomorrow preview.
- Track paint stock and purchase orders for Asian Paints, Birla Opus, and other brands.
- Record product name, variant/shade/pack size, stock remaining, stock status, quantity to order, and supplier notes.
- Highlight low-stock and out-of-stock products; mark an item as order placed.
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
