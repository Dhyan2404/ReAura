# Regain Dhyan 3.0 · personal app

This release replaces the Classic patch with the standalone personal app you requested. It does not start the original Regain application or depend on its login/backend. It uses package com.dhyan.regain and the same signing certificate as the earlier supplied builds.

## Android

1. Install Regain-Dhyan-3.0.0.apk over the previous Dhyan build. Do not uninstall first: the added suite's WebView data and pairing may survive the update. The original Regain native history is not imported.
2. Open Blocks. Allow Accessibility for Shorts/Reels and selected-app blocking, Usage access for app-time totals, Display over other apps for the timer ring, and notifications for reminders. Android may also require allowing restricted settings for a sideloaded accessibility app.
3. On Samsung, add Regain Dhyan to Never sleeping apps if you want continuous background sync. Force-stop stops background work until you open the app again.
4. Long-press the Android home screen → Widgets → Regain Dhyan to add the daily goal widget. The floating ring is separate; tap it for controls or drag it.

Focus timer, stopwatch, Pomodoro, breaks, daily goal, tasks, schedules, app selections, shared website boundaries and activity totals use the shared data store. Pomodoro starts the break automatically. After the break, the next focus round waits for Continue unless automatic rounds are enabled in Settings. Sound selection/volume is saved with preferences, but playback remains on the device where you press Play.

## Windows: native apps, Steam games and browser use

1. Fully extract Regain-Dhyan-3.0.0-Windows.zip into a permanent folder. Run Regain-Dhyan.exe. Keep the supporting files beside it.
2. Open Settings → Your desktop, connected. Tracking, start with Windows, the floating goal/timer widget, and Gemini estimates are enabled by default. Starting once registers Windows startup. Move the folder only after disabling startup, then re-enable it from the new location.
3. Closing the window keeps the program in the system tray. Quit from the tray stops tracking and syncing. Pause tracking is available in Settings and the tray.
4. Paste your existing Gemini API key once into the Windows settings field. It is stored through Windows protected storage. It is never synced or included in a backup. Alternatively, provide GEMINI_API_KEY in the environment used to start the app.

The Windows helper reads the foreground executable, app description, window title, idle state, and game installation path every two seconds. Steam/Epic/GOG/Riot/Xbox paths help detect native games. It excludes locked, sleeping and five-minute-idle periods and creates a local recent-activity timeline. It does not record every background process as active use. An enterprise Windows policy that blocks PowerShell or Add-Type may prevent the helper; the app shows a tracking error instead of inventing data. No execution policy is changed.

Gemini estimates activity from app metadata. It does not inspect screens or prove what you learned. When enabled and a key is configured, app/window metadata is sent to Google for classification. Shared records contain app names, durations and categories; Windows window titles stay out of shared records. Windows browser-container time and extension domain time can overlap, so totals are labelled device-time.

## Extension update

1. Back up the current unpacked extension folder.
2. Extract Regain-Dhyan-Extension-8.0.0.zip. Replace files inside your existing unpacked extension folder, preserving that folder's location.
3. In chrome://extensions, press Reload. If installing in a new location, use Developer mode → Load unpacked and choose the folder containing manifest.json. A new installation may require pairing again.
4. Existing blocking, tracking, timer and overlay scripts are retained. The shared suite adds task/settings sync, all-device activity and QR pairing.

## Connect the actual Firebase database

Your public Firebase configuration for regain-d1 is included. No email/password login is used. Enable Firebase Authentication → Anonymous once.

The app uses Cloud Firestore. The Realtime Database URL is a different Firebase product and cannot stand in for a Firestore Database ID. Creating a collection named regain does not create a database named regain.

1. In Firebase Console → regain-d1 → Firestore Database, open the actual database's Data tab.
2. In app Settings → Database connection, enter that database's exact Database ID or paste the complete Data-tab URL. Use (default) only if a database with that exact name exists. The live ID was not supplied in this session; this release cannot guess it.
3. Publish Regain-Dhyan-3.0.0-Firestore.rules.txt to that selected database's Rules tab.
4. Wait for Synced. Generate one QR in Settings, then scan/import it on the extension and other devices. The same QR accepts up to eight new devices, expires in ten minutes and can be closed early. It carries the selected database ID.

Online changes use Firestore listeners and an offline outbox. They are not a promise of zero latency. All devices must be paired to the same space and database and allowed to run. Device clocks should be correct. Concurrent changes to different records merge. Concurrent edits to the same record use the latest timestamp/revision; this is not a character-by-character collaborative editor. Strict sessions cannot be cancelled early through the shared rules. Do not publish test-mode open rules.

## Gemini for Android and the extension

Windows can call Gemini from its private main process after you save the key. Android and the extension use the included private Firebase function. No shared client key is bundled.

In the source folder, install Node.js 22+, then:

```
cd backend
npm ci
cd ..
npm ci
npx firebase login
npx firebase use regain-d1
npx firebase functions:secrets:set GEMINI_API_KEY
```

Paste your existing key into the secret prompt, not into source code. Create backend/.env.regain-d1:

```
ALLOWED_SPACE_ID=the_private_space_id_shown_in_app_settings
FIRESTORE_DATABASE_ID=your_actual_firestore_database_id
GEMINI_MODEL=gemini-3.5-flash-lite
```

Then deploy:

```
npx firebase deploy --only functions:regainAI --project regain-d1
```

Cloud Functions may require Firebase's billing-enabled plan. Publish database rules in the console for the selected database, or configure firebase.json explicitly for that database before deploying rules. The function only permits the configured space and its members and applies request quotas. Local usage recording and local planning work when AI is unavailable; AI errors are shown rather than labelled as successful Gemini output.

## What was verified

- APK built and APK signature verified; package/version and launcher manifest checked.
- 27 unit tests, including native tracking intervals, midnight/idle handling, stopwatch adapter and deterministic Pomodoro phase transitions.
- Browser UI: five mobile screens, countdown, stopwatch, Pomodoro/long-break behavior, saved preferences, task completion, schedules, block lists and backups.
- Firebase emulators: private membership/rules, QR enrollment, offline recovery, multi-device tasks and strict-timer protection, two-way stopwatch controls, shared goal edits and Pomodoro break transitions. Browser extension scripts run through a Chrome API harness; this does not reproduce native MV3 worker suspension or actual DNR enforcement.

Physical Android startup/accessibility/overlays and Windows executable/PowerShell/startup behavior were not run in this Linux environment. The earlier Classic crash's exact cause remains undiagnosed without logcat; this APK avoids its startup path by using the standalone application. The real Firebase project and deployed Gemini backend were not configured or verified here.

Source builds generate a new signing key unless you supply the existing signing material. Signing secrets are intentionally omitted from the source archive. Use package-release.py with an official Electron Windows x64 ZIP to reproduce Windows/extension packaging.
