# DailyPlanner Development Roadmap

This roadmap tracks the planned evolution of DailyPlanner, a simple, reliable Android planner with local-first storage and practical paint-shop inventory notes.

## Product principles
- Keep everyday flows fast and uncomplicated.
- Local-first: core features work without an internet connection.
- Protect user data with clear backup, restore, and export paths.
- Prefer reliable Android platform APIs and accessible UI.
- Ship in small increments; every phase must pass CI and regression checks.

## Current baseline
- [x] Native Kotlin Android app with task and follow-up lists.
- [x] Date selection, priority, completion, and delete actions.
- [x] Reminders and notification receiver.
- [x] Home-screen widget for today's tasks and progress.
- [x] Paint stock/order notes with Asian Paints, Birla Opus, and Other brands.
- [x] Quick stock-note entry with optional details.
- [x] Android Auto Backup configuration for planner SharedPreferences.
- [ ] Verify cloud backup and reinstall restore on a physical device.

## Phase 1 — Data safety and reliability
- [ ] Add manual Export Backup to a user-selected file (JSON).
- [ ] Add Import Backup with preview, validation, and merge/replace choice.
- [ ] Add backup versioning and schema migration support.
- [ ] Handle malformed or partially corrupted backup files safely.
- [ ] Add confirmation and recovery safeguards before destructive import/clear actions.
- [ ] Add automated tests for task and stock persistence, serialization, and migration.
- [ ] Verify Android Auto Backup behavior on supported Android devices and document limitations.
- [ ] Add a visible last-backup/export status and a simple reminder to export periodically.

**Acceptance:** A user can export all tasks, follow-ups, and stock notes; reinstall or move devices; and restore from a validated backup without silent data loss.

## Phase 2 — Paint inventory workflow
- [ ] Add stock-note search and filters by brand and status.
- [ ] Add edit/update for existing stock notes.
- [ ] Add quick quantity adjustment and reorder quantity presets.
- [ ] Add low-stock and out-of-stock dashboard counts.
- [ ] Add supplier details and purchase/order reference fields.
- [ ] Add order lifecycle: needed → ordered → received.
- [ ] Add received quantity and date, while retaining order history.
- [ ] Add optional minimum-stock threshold per product.
- [ ] Add CSV export for inventory and order notes.

**Acceptance:** The user can quickly identify what is low/out of stock, record an order, and mark it received without losing the previous order context.

## Phase 3 — Planner and reminders
- [ ] Edit, reschedule, and duplicate tasks/follow-ups.
- [ ] Add reminder snooze and mark-as-done actions from notifications.
- [ ] Re-register scheduled reminders after device reboot.
- [ ] Handle exact-alarm and notification permissions gracefully across Android versions.
- [ ] Add recurring tasks only after a clear, simple UX is designed.
- [ ] Add widget refresh and interaction regression tests.

**Acceptance:** Reminders remain dependable through reboot, app updates, and permission changes; task changes are available from the main app and supported notification/widget actions.

## Phase 4 — UX and accessibility
- [ ] Test layouts on compact phones, large phones, and tablets.
- [ ] Verify dark/light theme contrast and dynamic font scaling.
- [ ] Improve TalkBack labels, focus order, and touch target sizes.
- [ ] Add empty states and helpful validation messages.
- [ ] Keep stock-note creation to the essential fields by default.
- [ ] Add optional undo for accidental delete/completion actions.

**Acceptance:** Core flows remain clear and usable with larger fonts, screen readers, and different screen sizes.

## Phase 5 — Storage architecture
- [ ] Evaluate migration from SharedPreferences JSON to Room database.
- [ ] Define entities, indexes, DAO boundaries, and migration strategy.
- [ ] Migrate existing tasks and stock notes without data loss.
- [ ] Add repository layer and database tests.
- [ ] Keep export/import format independent from internal database schema.

**Acceptance:** Existing user data migrates once, safely, and all core features continue working offline.

## Phase 6 — Release readiness
- [ ] Add Gradle wrapper and pin build tooling.
- [ ] Add unit tests and Android instrumentation smoke tests.
- [ ] Add CI checks for debug build, tests, lint, and artifact upload.
- [ ] Verify app install, upgrade, backup, restore, notifications, and widget on real devices.
- [ ] Review permissions, exported components, backup rules, and privacy behavior.
- [ ] Prepare app icon, screenshots, privacy policy, versioning, and release notes.
- [ ] Create signed release build and document signing-key backup.

**Acceptance:** A reproducible release build passes CI and a documented physical-device test checklist.

## Suggested delivery order
1. Phase 1 data safety — highest priority because planner and business stock records matter.
2. Phase 2 inventory workflow — highest day-to-day business value.
3. Phase 3 reminders and planner reliability.
4. Phase 4 accessibility and polish.
5. Phase 5 Room migration when test coverage and migration plan are ready.
6. Phase 6 release readiness alongside the earlier phases.

## Definition of done for every feature
- [ ] UI stays simple and consistent with existing app patterns.
- [ ] Works offline unless explicitly documented otherwise.
- [ ] Handles empty, invalid, and failure states.
- [ ] Does not silently discard existing data.
- [ ] Includes tests or a documented manual verification checklist.
- [ ] CI passes and the README is updated when behavior changes.

## Notes and non-goals
- Android Auto Backup is best-effort and depends on Android/device/account backup settings; it is not a substitute for a user-controlled export.
- Uninstalling can remove local app data. Manual export/import is planned as an additional recovery path.
- Cloud sync and multi-user access are not in the initial scope. They should be considered only if there is a clear need and a secure account/sync design.


## Firebase backend integration

Source scaffolding added on the feature branch; remote Firebase provisioning and end-to-end validation remain outstanding.

- [ ] Install official Firebase agent skills in the local Codex environment with `npx skills add firebase/agent-skills --agent=codex`.
- [ ] Authenticate Firebase CLI and confirm access to project `dayplannerapp-8a0c6`.
- [ ] Register Android app `com.example.dailyplanner` and retrieve the real `app/google-services.json`.
- [ ] Configure debug/release SHA-1 and SHA-256 fingerprints and verify Google OAuth client configuration.
- [ ] Enable Google Authentication provider.
- [ ] Enable Phone Authentication provider and set an SMS region allowlist / abuse controls.
- [ ] Inspect existing Firestore databases, edition, and location; select or provision the correct database.
- [ ] Author and deploy owner-only Firestore rules for `users/{uid}/tasks` and `users/{uid}/stockNotes`.
- [ ] Verify Gradle build with the real Firebase config file.
- [ ] Verify Google sign-in, phone OTP, local-first migration, cloud writes, offline behavior, and cross-device sync on a physical device.
- [ ] Add Firestore rules tests and authentication/sync automated tests to CI.
