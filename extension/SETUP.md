# Regain Dhyan 2.1 · original APK patch, Windows and browser

This delivery adds a private Planner, Smart Tracking, shared timers and a forest/lime theme to your productivity suite. The browser extension is version **7.1.0**. Your Firebase project configuration is included. There is no Google sign-in screen in the new suite; devices authenticate silently and pair once.

## Android: this delivery edits your supplied original APK

`Regain-Dhyan-2.1.0-Original-Edited.apk` is rebuilt from your supplied Regain 71.3.2049 APK. Its original compiled blocking/widget code and resources remain. The Groups bottom-tab route opens the injected Planner, Tracking and private-sync suite. This delivery does not include a replacement Source Edition APK.

It uses **`com.dhyan.regain`**, version code 4 and the same personal signing key as the previous builds. It updates the earlier Classic or personal APK; export a personal-suite backup before updating. It is separate from the original installed package **`ai.regainapp`**, whose private app history cannot be imported automatically. Keep the original installed.

**Scope:** this is an experimental navigation/integration patch, not a complete rewrite of the original internals. Original login prompts/backend, dormant Groups classes and original native timer state remain. Original timers are not synced by this patch. Phone launch/blocking and camera scanning still need testing on your actual device. See `docs/ORIGINAL-APK.md`.

## 1. Fix “database (default) does not exist”

The app previously assumed Firestore database `(default)`. A read-only check returned NOT_FOUND for that database in `regain-d1`. Your screenshot shows a Firestore data view, but not its full Database ID; the visible collection `d` is not the Database ID. No database has been deleted, created or migrated by this update.

1. Open [Firebase Console](https://console.firebase.google.com/), project **regain-d1 → Firestore Database**. Select the database you already created. Copy its **Database ID** or the complete URL of its **Data** tab.
2. In the personal suite or Windows app, go to **Settings → Connect your devices → Database connection**. The extension has the same section in Settings. Paste the ID or Data-tab URL and choose **Save and reconnect**. Use `(default)` only if that exact database exists. `study-data` is a test fixture, not your known database name.
3. In Firebase, select that **same database → Rules**. Paste `firebase/firestore.rules` (also supplied as `Regain-Dhyan-Firestore.rules.txt`) and publish it. This version adds rules for QR sessions; publish the updated rules even if older pairing worked.
4. In **Authentication → Sign-in method**, enable **Anonymous**. No email/password, Google sign-in screen or manually supplied UID is needed. The app uses a silent device identity to keep data private. Leave automatic anonymous-user cleanup off for persistent devices.
5. Choose **Save and reconnect** or **Retry sync**. Wait for **Synced** before creating a QR.

The selected ID is saved locally and included in QR link data. The QR automatically selects the same database on joining devices. The client cannot discover project databases using the public Firebase configuration alone, and it cannot publish rules or enable providers. Production connection remains unverified until your actual ID and project settings are supplied.

This suite uses **Cloud Firestore**, not your configured Realtime Database endpoint. Keep existing data; do not delete/recreate a database to address a client selection error. Never publish public read/write rules. You can send the full Firebase Data-tab URL or the Database ID for help selecting it; no password or administrator key is needed.

## 2. Install Android and enable the features you want

1. Install the Original Edited APK. It requires Android 8+, a current Android System WebView, and an ARM64 phone for the retained native libraries.
2. In the personal suite's **Blocks**, enable **blocking permission** in Accessibility settings. Some sideloaded apps require App info → Allow restricted settings first.
3. Enable **Usage access** to collect foreground app duration and enforce daily allowances.
4. Enable **Display over other apps** for the floating timer ring and block reminders. Allow notifications for its ongoing timer notification.
5. Choose distracting apps, daily minutes, Shorts/Reels protection and the widget size. Start a short test focus session before using strict mode.

In the edited original, tap **Planner** in the original bottom navigation to open the suite. **Settings → Original Regain controls** returns to the original app. Original services retain their own permission/settings flow. Enable either original or shared blocking deliberately; enabling both can cause duplicate overlays or enforcement.

The new widget is a draggable floating overlay, with a timer, streak and shortcuts. It is not a launcher home-screen AppWidget. Shorts/Reels detection uses visible native view IDs, which can change after YouTube or Instagram updates. Daily app limits require Usage access. System settings, home and emergency calling remain available. Strict mode is a self-control feature; it cannot prevent uninstalling, disabling services or changing system permissions.

## 3. Update the PC extension

1. Export a backup from your current extension's Settings first. Keep a copy of your original extension directory.
2. Extract `Dhyan-Study-Glass-Extension.zip` into a permanent directory.
3. For an existing unpacked installation, replace the files in its **existing directory**, then press **Reload** at `chrome://extensions` (or `edge://extensions`). Keeping the same directory/extension identity preserves its stored data. Do not remove the extension first.
4. For a new installation, enable Developer mode, choose **Load unpacked**, and select the directory containing `manifest.json`.
5. Pin the extension. Its toolbar button opens a small timer popup; **Open dashboard** opens the full interface. Existing countdown, Pomodoro, stopwatch, strict mode, site rules, study links, history, focus tools and transparent ring code are retained.

Smart Tracking is enabled on upgrade. It measures foreground browser activity with idle detection. Existing browser history and preferences remain in local extension storage. Stored legacy Gemini credentials are removed; AI now uses your backend. After updating, reopen existing website tabs so their injected widget loads the new code.

## 4. One unique QR connects multiple devices

1. On a connected device with the data you want to share, open **Settings → Connect your devices → Create device QR**. In the original APK, first open **Planner** to reach the added suite.
2. On each other device, open the same section and choose **Scan QR**, granting camera access when asked. Or choose **Read QR image** to open a saved image containing the entire QR.
3. Review the database shown, then select **Connect this device**. Repeat with the **same QR** on your phone, extension and Windows companion, including simultaneous joins. Connected devices appear below.
4. One QR accepts up to **eight new devices**, expires after **ten minutes**, and closes early when you select **Done linking**. Connected devices stay linked after closure or expiry. Create another QR to add more later.
5. If no camera is available, use **Copy link data** on the source device and paste it on the joining device. Full link data carries the database; a bare code uses the database already selected on the receiver.

No camera frame is uploaded: decoding occurs locally. Scanning fills a review form and does not connect until you choose Connect. QR-image import is tested; live cameras on Android and Windows remain device acceptance checks. The QR grants access to your private space while valid, so share it only with your own devices. The link does not contain your Gemini key, passwords or Firebase login token.

Joining merges local records into the target space using their latest revision. Newer joining-device settings can replace shared settings, so review blockers after pairing. Existing cloud data is not erased when changing the selected database. Old caches are retained by the app. Export a JSON backup before clearing storage or uninstalling; if every device identity is lost, recovery requires that backup or Firebase administrator access.

## 5. Enable Gemini on your backend

The provided key was successfully tested with a synthetic classification request. It is **not** included in the new extension, APK, Windows package or source archive. No AI endpoint has been deployed to your Firebase project yet. A `.env` file compiled into an extension or Android app would still expose a key; the key belongs on the server.

Use the source archive on your PC:

1. Install Node.js 22 and the Firebase CLI dependencies: run `npm ci` in the project, then `npm ci --prefix backend`.
2. Run `npx firebase login` using your own Google account locally. Do not send that account password or a service-account key here.
3. Once your phone and browser are paired, copy **Private space ID** from Settings. Copy `backend/.env.example` to **`backend/.env.regain-d1`** and replace `ALLOWED_SPACE_ID` with that exact ID. Set `FIRESTORE_DATABASE_ID` to the exact database selected in the app. Keep the provided `GEMINI_MODEL` unless you intentionally change it.
4. Run `npx firebase functions:secrets:set GEMINI_API_KEY --project regain-d1`. Paste your Gemini key into the CLI's secret prompt. The key is stored in Secret Manager.
5. Publish rules to the selected database as in step 1, then run `npx firebase deploy --only functions:regainAI --project regain-d1`. For CLI rules deployment, configure the matching database explicitly in `firebase.json`; its supplied default is for local tests, not an instruction to create `(default)`. If Firebase requires billing for Functions/Secret Manager, complete that in your own console before deploying. Deployment can incur Firebase/Gemini usage charges.
6. In the extension, use **Test backend**, or open the planner and generate a plan. A successful plan is labeled **Gemini suggestion**. Until deployment works, planning and classification use local fallbacks and display the backend error.

The app calls `https://asia-southeast1-regain-d1.cloudfunctions.net/regainAI`. Access requires a valid Firebase device token, membership in your space, and the server's matching `ALLOWED_SPACE_ID`. Limits are 12 calls/minute and 200 calls/day for that space. Requests above these limits fall back locally or show a clear error. Gemini receives task titles/availability for planning, bounded app/domain/title metadata for classification, or aggregate totals for insights. It does not receive screenshots, screen text, passwords or message contents from the new Android code. Browser page titles can contain sensitive text; switch AI off in settings if you do not want that metadata sent.

## 6. Windows companion

Extract `Regain-Dhyan-Windows.zip` fully and run **Regain-Dhyan-Windows/Regain-Dhyan.exe**. Keep all extracted files together. This is a portable 64-bit Windows application using Electron 44.7.2, without a commercial publisher signature. Updating the extracted application preserves data in its existing Windows profile location.

Windows includes the same personal planner, tracking dashboard and shared timer. Website enforcement and browser tracking run in the extension. The Windows app does not measure or block other Windows programs.

## What synchronizes

- Personal-suite active focus/break timers, task lists, schedules and focus records.
- Shared Android app block entries and browser site/feed preferences. Each platform enforces the entries it supports.
- Theme, tracking/AI preferences, daily activity aggregates, classification corrections and AI insights.
- Android foreground app totals and browser foreground domain totals in the shared dashboard.

Original native timers, original backend history, original widgets/settings and accounts **do not** participate in this schema. Use the personal suite's timer for cross-device focus.

The extension keeps its sync document separate from its dashboard. Android receives live changes while its suite is running; a force-closed/background-killed Android process has no always-on Firebase sync service. Its accessibility/overlay services enforce the latest local configuration. Reopen the suite to catch up. Windows sync requires the app to be running. Offline edits queue locally and reconcile when connected; simultaneous edits to one record use timestamp/revision ordering. Keep automatic device clocks enabled.

Activity totals represent observed foreground device time, not proof of attention or learning. Phone and browser usage can overlap and is added as device-time. AI classifications are estimates and can be corrected. Focus-session time is shown separately from observed activity. Raw browser URLs and page titles are excluded from the shared activity aggregates, though the original browser tracker keeps local page metadata for its own UI.

## Validation and remaining checks

Completed for 2.1: 20 unit tests; 20 Firebase rules/pairing check groups, including concurrent joins and QR expiry/closure; extension API-harness workflows covering QR-image import, three-device joining, named-database selection, restart persistence, two-way tasks and strict timers; injected Java compilation and original patched APK compilation/signing. Earlier tests also covered offline pairing workflows and a synthetic Gemini classification. See `docs/VALIDATION.md` for precise scope.

Physical Android behavior, original-app launch/navigation, OEM overlay restrictions, native MV3 suspension/restarts and Windows launch need device testing. Full Chrome could not launch in this environment; the API harness is not equivalent to native MV3 validation. Production Firebase and backend activation are still pending.

## Source and rebuild

Run `npm ci`, `npm ci --prefix backend`, then `npm run build`. Client bundles are built locally; no remotely hosted scripts or client Gemini key are required. Run `npm test` for unit tests.

Compile the injected Java classes with JDK 17+, Python 3, Android platform 35 and build-tools 35. The intermediate APK stays in `build/`; it is not the delivered app:

```
python build-android.py --platform /path/to/android-sdk/platforms/android-35 --build-tools /path/to/android-sdk/build-tools/35.0.0
```

Then rebuild the original APK with Apktool 3.0.3 and the exact supplied input:

```
python patch-original.py --apk /path/to/Regain_Dhyan.apk --apktool /path/to/apktool.jar --build-tools /path/to/android-sdk/build-tools/35.0.0 --output /path/to/Regain-Dhyan-2.1.0-Original-Edited.apk
```

The patch script verifies expected bytecode anchors and refuses an unknown layout. It is not a universal APK editor. The archive contains our patch/integration source, not the original obfuscated application source. The original APK is not included in the source archive.

**Keep `private-signing/` private.** It contains your APK signing-key backup and password, needed for future updates. Do not publish the source ZIP as-is. No Gemini secret or Firebase administrator credentials are included.

To package Windows, copy `desktop/` into the official Electron runtime's `resources/app/`, then copy `shared/index.html`, `shared/style.css`, and `shared/app.bundle.js` to `resources/app/web/`. Retain the runtime's supplied licenses. Rename `electron.exe` to `Regain-Dhyan.exe`.

Official references: [Firebase anonymous auth](https://firebase.google.com/docs/auth/web/anonymous-auth), [Firestore rules](https://firebase.google.com/docs/firestore/security/get-started), [Functions secrets](https://firebase.google.com/docs/functions/config-env), [Chrome offscreen documents](https://developer.chrome.com/docs/extensions/reference/api/offscreen), [Gemini API keys](https://ai.google.dev/gemini-api/docs/api-key).
