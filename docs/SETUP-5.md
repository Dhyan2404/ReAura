# ReGain Dhyan 5 — tuition, widgets and visible activity

Install the Android APK, replace the compact Windows folder, and reload the unpacked extension from its new ZIP. All three use the existing private data contract and default Firestore database `dhyan`.

## Android update

`Regain-Dhyan-5.0.0.apk` is version code 50, package `com.dhyan.regain.v4`, signed with the recovered v4 certificate. Install it over v4 without clearing data. It does not replace the unrelated original `ai.regainapp` APK or v3. Keep a backup before changing installed versions.

1. Open Regain. In the activity strip, grant Usage access. Enable Regain's Accessibility service for selected app and short-feed blocking.
2. Settings → App blocking & advanced boundaries → Allow floating widget grants Display over other apps. Enable notifications for lesson reminders. Your phone's battery settings may also need to allow background operation.
3. Long-press an empty launcher area → Widgets → Regain daily goal. The resizable purple card shows progress, remaining goal time and character states. It opens the app when tapped. Android launchers may cache an old widget preview; remove and re-add the old widget if necessary.
4. The floating timer bar appears for a session. Tap the green control to pause/resume, drag to move, tap the center for controls, or tap × to hide the bar while the timer continues. Strict countdowns retain their deadline.
5. Open the activity strip → Gemini key. Save your key and supported model once on this phone. Android Keystore encrypts it; it is excluded from sync and backups. No API key is embedded in the APK. Existing Windows keys remain in their protected Windows store. The phone's direct classification works without deploying the optional Firebase AI function.

The activity strip shows current app, category, confidence, last check, provider/key errors and timer state. The selected controller samples about every ten seconds while its service runs. Stable study/productive activity can start/resume a stopwatch; distraction, idle and unknown activity pause eligible timers. For mixed-use apps such as browsers and YouTube, Android app identity cannot establish what is on screen. Use category corrections; no screenshots, messages, passwords, keystrokes or browser queries are read by the Android monitor. Corrections are estimates applying to that app, not proof of studying. One paired device is the automatic timer controller; choose another explicitly when switching study devices. Manual override suspends automatic control for fifteen minutes.

## Tuition and lecture timetable

Planner → Tuition & lectures → + Schedule starts with Tuesday and Friday:

| Interval | Activity | Goal credit |
| --- | --- | --- |
| 15:45–17:00 | Tuition | 75 min |
| 17:00–17:15 | Break | 0 |
| 17:15–18:30 | Tuition | 75 min |
| 18:30–18:45 | Break | 0 |
| 18:45–20:00 | Tuition | 75 min |

Edit the name, repeat days, timezone, individual interval times, and tags such as Self study, Online lecture, Physics revision or your own text. Intervals must be ordered, nonoverlapping and within the same calendar day. Up to 24 intervals are supported. The preset contains 225 study minutes and 30 break minutes.

The plan adds a dated daily checklist item automatically. With “Automatically credit scheduled attendance” enabled, elapsed lesson time contributes to the daily goal; future time and breaks do not. This is **assumed scheduled attendance**, separate from app detection. Mark an individual lesson absent to remove its credit, restore it, or skip today without deleting future repeats. Disable auto credit for a plan-only timetable. Completing the checklist itself does not create extra study minutes.

Upcoming intervals remain editable. A lesson already recorded preserves its start/end snapshot. Changing repeat days, disabling or deleting the template stops further accrual; previously saved history remains. New schedules do not credit lectures that had already begun before creation. If every device was off or the service was killed, previous days are not silently backfilled. At least one app/service/browser must run for live recording. The extension checks tuition in its background activity alarm, approximately every 30 seconds; Android/Windows reconcile approximately every ten seconds. Current-day elapsed lessons can catch up when an app is reopened.

Recurring times use the schedule's named timezone, so a device in another timezone follows the same lesson. Goal reports group saved sessions by the viewing device's local day. New manual timer sessions preserve their actual running intervals to prevent tuition double credit. Older imported sessions without interval history use their recorded duration ending at the saved finish time as an approximation.

## Custom boundaries

Today → Session apps & activity tag → Choose apps selects the next session's Android block list. Both stopwatch and countdown keep that selection, including automatic pauses; finishing the session releases its boundary. The regular block list remains saved separately. Existing daily app allowances, scheduled focus windows, YouTube Shorts, Instagram Reels and optional home-feed blocking remain available. Short-feed checks use local visible view IDs and may need updates when YouTube/Instagram layouts change. Phone, emergency calling, the launcher and system settings remain accessible.

## Windows and extension

Extract the whole Windows ZIP into a permanent folder and run `Regain-Dhyan.exe`; do not run it inside the ZIP. This compact build uses .NET Framework 4.8 and the installed Microsoft Evergreen WebView2 Runtime. The runtime and user data consume additional disk space. It retains the v4 data folder, protected API key and startup entry. Closing the main window keeps the tray process active; Quit stops tracking. The goal widget now uses a purple progress ring, changing characters and a timer control. Window title and app metadata classification is visible in Activity; Windows does not block native processes in this release.

For the extension, extract its ZIP, open Chrome's extensions page, enable Developer mode and load the extracted folder. For an existing unpacked installation, replace its files at the same path and click Reload to preserve its extension identity and data. The new home page includes the tuition editor and dynamic goal companion; advanced site, channel, Shorts, Reels, feed, allowance and focus-profile tools remain available. Native Windows app blocking is distinct from extension website blocking.

Pair devices using Settings → Connected devices. Existing pairings and timers are retained; new devices start private until paired. Firebase Anonymous Authentication must be enabled, database `dhyan` must exist, and the provided rules must be deployed there. This build does not deploy or alter your live Firebase project. Sync tests used local emulators. Unknown AI failures never count as proof of study.

## What was verified

See VALIDATION-5.md for executed tests and ORIGINAL-APP-AUDIT-5.md for the feature comparison. The Android package and Windows executable compile, but this environment cannot perform hardware acceptance on your phone or Windows PC. Accessibility enforcement, launcher rendering, overlays, reboot behavior, OEM battery restrictions, Win32 sampling and live Gemini quota still need device verification. The original APK was inspected statically; this is not a claim that every feature or hidden backend behavior of the original has been reproduced.
