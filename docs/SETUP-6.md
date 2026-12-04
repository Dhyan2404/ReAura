# Regain Dhyan 6.0.0 — native Android

This APK uses native Android Views, Java services, a native timer engine and native HTTPS sync. It contains no WebView, HTML or JavaScript runtime. Windows 5.0.0 and extension 10.0.0 remain the companion releases.

## Install and retain your history

1. If v5 is still installed, export a JSON backup in Settings before updating. Keep your connected Windows app or extension available for pairing.
2. Install `Regain-Dhyan-6.0.0.apk` over the previous Dhyan app. The package (`com.dhyan.regain.v4`) and signing certificate are unchanged. Do not uninstall first.
3. Open Settings → Join another device and paste a fresh pairing code from your connected companion. Database ID defaults to `dhyan`. QR payload text is supported; camera scanning is not included in this native release.
4. Alternatively, use Settings → Import previous backup. Existing v5 WebView data is retained on disk but is not read by the new native runtime. The saved native snapshot carries over app boundaries, goal, schedules, AI key and current timer. Full checklist/history requires pairing or backup import. A migrated Pomodoro phase retains its current timer but its old cycle metadata is not present in the snapshot; pair to recover the complete control record.
5. Creating/joining a pairing enables sync. You can disable sync in Settings. Pairing a different space saves a private local pre-pair backup and switches to that space; export a user-accessible backup first if you want to merge guest edits later.

## Turn on the Android capabilities

- **Blocking → Enable blocking permission:** enable the accessibility service. For a sideloaded app, Android may require App info → menu → Allow restricted settings first.
- **Usage access:** needed for measured daily app allowances, usage reports and activity detection.
- **Settings → Floating timer:** allow display over other apps. A timer shows the draggable pause/resume bar after this permission is granted. The × hides the bar; it does not finish the session.
- **Timer notifications:** allow notifications for the persistent timer and its Pause/Continue/Finish controls.
- **Blocking → Enable internet protection:** approve Android's local VPN prompt. Only one VPN can be active. Use this page to stop protection. Android's VPN settings can enable always-on mode if wanted.
- Some manufacturers require allowing background operation in the phone's battery settings. A boot receiver restores the focus service and scheduled reminders, subject to Android's background limits. Reminder delivery can be delayed in idle modes; the timer uses an absolute deadline.

## What changed

- **Blocking is a main navigation tab.** New selected apps default to **0h 0m**, which means blocked immediately, including outside focus sessions.
- App allowances offer **0, 45, 60 or custom minutes**, displayed/edited as hours and minutes. Positive allowances count today's foreground use and reset at local midnight. If Usage access is missing, a selected app with a positive allowance stays blocked until it can be measured.
- The native blocking window reuses the supplied original app's blocked-phone mascot. It explains the boundary and offers Return/Change allowance actions. Essential phone and system functions remain available.
- Per-session app selection is separate from the daily block list. It applies for that focus session, including its paused state. Existing companion `blockedApps` controls are honored.
- Native timer, stopwatch, Pomodoro, short/long breaks, strict deadlines and goal/checklist screens. Goals and durations use hours and minutes.
- A home-screen goal widget shows progress and original mascot states, with **Start/Pause/Resume and Finish** buttons. Add it from Today → Add the goal widget or the Android widget picker. Progress artwork refreshes about every 10 seconds while the service runs; button actions update it immediately. The floating timer updates every second.
- Native weekly tuition editor: weekdays, ordered lessons/breaks, editable activity tags, enable/disable, skip today and delete. The Tuesday/Friday example runs 15:45–20:00 with two 15-minute breaks: **3h 45m** of study. Lessons add a daily checklist goal; optional scheduled credit assumes attendance and excludes breaks and overlapping focus intervals. New schedules do not backfill earlier lessons.
- Live app detection, AI status/errors, manual category correction, usage totals, original sound assets, checklist editing/deletion and dimensional medal art through 2,000 hours.
- Native anonymous Firebase identity, named database selection, pairing codes/QR payloads, connected-device removal, local persistence, backup import/export and conflict-aware writes.

## Internet protection and automatic timing: actual coverage

DNS protection routes the synthetic DNS resolver through a local VPN and forwards DNS using certificate-verified DNS-over-TLS. Adult/malware filtering uses Cloudflare Families; custom blocked domains return a blocked DNS response. Known browser address fields also support a native blocking window. Browser integration depends on app view IDs and may need updates when browsers change.

This is DNS filtering, not inspection of every page: app-specific encrypted DNS, cached addresses, direct IP traffic and another VPN can bypass it. Adult classification comes from the provider and is not guaranteed exhaustive. DNS errors fail closed for intercepted lookups; internet protection can be stopped in Blocking. Full per-app internet packet blocking is not implemented.

Shorts/Reels/feed blocking is local accessibility detection using known YouTube/Instagram view IDs. It requires testing against the versions installed on your phone. It is not a universal content filter for every social app.

Detection samples about every 10 seconds. Android game categories pause focus. Two stable study detections can auto-start/resume a stopwatch. Manual focus is allowed while the phone is idle so studying a book is not automatically discarded; auto-started sessions pause when idle. Strict sessions keep their deadline and exclude detected distraction time from earned credit.

Gemini receives app identity, not screenshots, messages, keystrokes or full browser pages. It cannot reliably distinguish a lecture from gaming inside the same browser based on app identity alone. Correct mixed-use apps in Activity. The encrypted Gemini key from v5 is retained; a new installation needs a key. The default model is `gemini-3.5-flash-lite`, editable in Settings. No key is included in this release archive.

Sync uses polling (about 2 seconds foreground / 10 seconds background, plus request time), not an instant persistent listener. It uses the same records/rules as the existing companions. Pending edits remain local during connection errors. Device clocks should be accurate because conflict ordering uses timestamps.

## Verification and remaining work

Build/signature and 124 automated checks passed. These cover native timer/DNS logic, native engine schedules/Pomodoro, native HTTP pairing/sync, shared contracts and server rules. This environment has no connected Android phone or emulator with device UI access, so installation, native screen rendering, OEM startup, accessibility enforcement, VPN routing and launcher widget interaction still require a phone test.

This is a native rebuild of the requested core flows, **not full original-app feature parity**. The original app's subscription/backend/social features, uninstall resistance, every specialized widget, universal channel filtering, app-level VPN firewall, and camera QR scanner are not included. Its private backend and exact runtime behavior have not been cloned.

## Build from source

Requirements: JDK 17+, Android platform 35 and build-tools 35. No Gradle or npm step is required for the Android APK.

```
python3 build-android.py --platform /path/to/android-35 --build-tools /path/to/build-tools/35.0.0 --output Regain-Dhyan.apk
```

The original private signing files must be restored to `private-signing/` for an update-compatible build. They are intentionally excluded from the source ZIP. A build without that key generates a different signing identity and will not replace the installed app.

Native checks use an external `org.json` JVM test JAR (20240303); Android itself supplies its own JSON classes. See `tests/run-native-tests.py`. Shared regression tests: `npm ci` followed by `npm test`.

References: Android VPN API https://developer.android.com/develop/connectivity/vpn ; Cloudflare Families https://developers.cloudflare.com/1.1.1.1/setup/ ; Firebase REST https://firebase.google.com/docs/firestore/use-rest-api ; Gemini model https://ai.google.dev/gemini-api/docs/models/gemini-3.5-flash-lite .
