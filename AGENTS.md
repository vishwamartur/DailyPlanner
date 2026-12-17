# DailyPlanner — agent instructions

## Product and engineering principles
- Keep everyday flows fast, uncomplicated and accessible.
- Preserve the local-first architecture: core functionality must work without an account, backend or network connection.
- Store planner tasks and paint inventory notes locally unless the owner explicitly approves a future storage migration.
- Protect user data; never silently discard or overwrite existing tasks, follow-ups or stock records.
- Preserve the existing application ID `com.example.dailyplanner` unless the owner explicitly requests a package-name change.
- Validate changes with the Android build and relevant tests; never claim success without checking the result.

## Current architecture
- Native Kotlin Android application.
- SharedPreferences JSON persistence in `PlannerStore`.
- Local reminders, boot receiver and home-screen widget.
- No Firebase SDKs, cloud sync, authentication or remote backend.
