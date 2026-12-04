# ReGain Dhyan 4 — install and connect

## Windows (compact x64 build)

Extract the entire Windows ZIP into a permanent folder, then run Regain-Dhyan.exe. Do not run the EXE inside the ZIP. This build uses .NET Framework 4.8 and Microsoft's shared Evergreen WebView2 Runtime instead of bundling Electron/Chromium. If the startup message reports a missing runtime, install Evergreen WebView2 from https://developer.microsoft.com/microsoft-edge/webview2/ and reopen. Windows 10/11 x64 is the target. The runtime and user data are additional disk space beyond the ZIP.

First launch registers the current user's Windows startup entry. Settings → Your desktop, connected shows startup, helper, sample, AI and storage status. Closing the window keeps tracking/sync running in the tray; Quit stops it. Keep the folder in place. Disable the old v3 app's startup and quit its tray instance to avoid two trackers. This is a new engine and uses a separate RegainDhyan4 data folder; import a v3 backup or pair it to the existing space to restore shared records.

Paste your Gemini key once in Windows Settings. DPAPI protects it for your Windows account; it is excluded from backups and sync. The previous key is not embedded in these files. Configure an API project with access/quota for gemini-3.5-flash-lite. Ten-second checks are attempted while active and no request is in flight; provider delays, outages and quota limits can lengthen the interval. Unknown evidence remains unknown. No screenshots or keystrokes are captured. Window titles are sent for classification when enabled; synced activity contains app names and durations, not window titles. Incognito/InPrivate titles are omitted when detectable.

Enable automatic study timing and choose “Use this PC as controller” after sync connects. The first available PC can claim an empty controller setting atomically. Only the designated controller controls automatic timers. Study/productive estimates require at least 70% confidence and ten seconds of stability. Gaming, idle/lock and unknown activity pause an eligible stopwatch/countdown; stable study resumes an automatically paused session. A strict focus boundary keeps its deadline while excluded time does not earn credit. Settings offers a fifteen-minute manual override. Switch controller explicitly if replacing a PC.

Public app-identity research is cached for seven days, with source URLs visible in the PC activity section. Generic browser identity does not prove study and is not promoted by public app research. Local application and title heuristics are estimates. Correct categories in Activity → category corrections. Source totals can overlap: browser-tab time and Windows browser-container time are shown separately as device-time.

## Android

Install Regain-Dhyan-4.0.0.apk. This build has package **com.dhyan.regain.v4** and installs beside v3. The prior signing key was absent from the recovered source, so this APK cannot safely replace the old package. Keep the old app until your backup/pairing is verified. In the new app, import the old backup or join its existing space with a fresh QR. Avoid running both Android trackers once migrated.

Use Settings → App blocking & advanced boundaries to grant Usage access, Accessibility, overlay and notification permissions as needed. Add the new home-screen goal widget through Android's Widgets picker. Some Android versions require allowing restricted settings for sideloaded Accessibility services. Battery restrictions and force-stop can suspend background execution; they cannot be bypassed by this app. Timer deadlines reconcile when a client resumes.

## Extension 9

Back up your unpacked extension folder. Replace its files with the new extension ZIP while preserving its folder location, then press Reload at chrome://extensions. For a fresh install enable Developer mode → Load unpacked → select the folder containing manifest.json. The toolbar popup and home page are goal-first. Advanced existing blocking tools remain under Settings → Advanced tools. No Google/email/password sign-in screen is used.

## Firebase database and cross-device pairing

Fresh installs select Firestore database **dhyan** in project **regain-d1**. Existing explicitly saved database IDs remain selected; changing this default does not migrate or create a cloud database.

1. Enable Firebase Authentication → Anonymous.
2. Create/select the Firestore database named dhyan. Publish the included Regain-Dhyan-4.0.0-Firestore.rules.txt to that exact database's Rules tab. Keep the private rules; do not use open test rules. For another existing database, enter its exact ID or Data-tab URL in Settings → Database connection.
3. Wait for Synced on the device holding your data. Create its device QR and join from Windows/phone/extension. One QR admits up to eight devices, expires in ten minutes, and can be closed early.
4. In Connected devices, name the current device or remove another one. Removal denies future reads/writes and invalidates unused invitations issued by that device; already downloaded data cannot be remotely erased. Rejoining requires a fresh valid invitation.

Server rules and backend deployment to the user's live Firebase project have **not** been performed in this environment. The supplied Firebase web configuration is public client configuration, not administrator authorization. Live sync and revocation require the rules above to be published. Phone/extension Gemini requires the supplied backend to be deployed with its secret; local planning and Windows's private-key classification work independently.

## Optional phone/extension Gemini backend

The source includes backend/ and firebase.json. Use Firebase CLI authenticated to regain-d1, a Functions-compatible billing plan, and the project console. From the source folder run `npm --prefix backend ci`, set the GEMINI_API_KEY Functions secret with `firebase functions:secrets:set GEMINI_API_KEY --project regain-d1`, then `firebase deploy --only functions --project regain-d1`. When prompted, set FIRESTORE_DATABASE_ID to dhyan, ALLOWED_SPACE_ID to the private space ID shown in app Settings, and GEMINI_MODEL to gemini-3.5-flash-lite. These commands must be run by the project administrator; do not put the key in client files. Follow backend/package.json and backend/index.js for environment/space restrictions. The backend enforces active membership and request quotas. Windows uses its own protected key.

## What synchronization means

Online edits use Firestore listeners and a durable offline outbox. Stopwatch, Pomodoro phases, breaks, goals, tasks, schedules and activity aggregates share record identities. Independent records merge; concurrent edits to the same record use timestamp/revision ordering. This is not character-by-character co-editing or a guarantee of zero latency. Sleep, OS restrictions, disabled clients and disconnected devices delay updates. Sound choice/volume sync; sound playback is local to the device where Play was pressed.

## Backup and rollback

Export a backup in Settings before migration. v3 and v4 Android coexist; Windows4 also has separate local storage. The extension's existing folder preserves its identity when reloaded in place. Keep the separate private Android signing backup for future v4 updates; do not distribute that archive with public source or installers.
