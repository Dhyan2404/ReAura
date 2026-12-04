# ReGain Dhyan 5 — validation

Executed in the build environment on 16 October 2026.

| Check | Result |
| --- | --- |
| Node unit tests | 42 passed; 0 failed |
| Firebase emulator rules/pairing checks | 21 passed, including revoked-device access and offline transactions |
| Phone ↔ extension integration using real Firebase SDKs and local emulators | 15 passed; no page errors |
| Phone/desktop/extension UI flow checks | 6 passed, including extension recurring timetable save |
| Android bridge simulation | 6 passed: app selection, game pause, study resume, tuition, absence, key setup |
| Windows automatic-controller UI simulation | 3 passed |
| Stopwatch/Pomodoro UI checks | 3 passed |
| Shared UI + extension bundles | esbuild completed |
| Android Java, resources, DEX, alignment and signing | Completed; APK signature verification passed v2/v3 |
| Windows compact x64 C# executable | Roslyn compilation succeeded against .NET Framework 4.8 and WebView2 references |

The cross-device suite verified phone start, extension pause, phone resume, extension finish, shared Pomodoro break, strict deadline, goal changes, private pairing, and tuition/tag edits in both directions. It uses actual extension scripts with a Chrome API harness, not native installed MV3 certification. The Android bridge tests simulate Usage/Accessibility/native calls; they are not physical Android tests.

A discovered sync defect was fixed before release: running intervals must use Firestore-compatible objects rather than nested arrays. An initial failing test was repeated after the fix and passed. The final source preserves interval timestamps to avoid double-counting tuition and an overlapping manual timer. New schedule tests cover timezone anchoring, weekday repeat, break exclusion, future credit, absence, skip today, overlapping records, snapshots and extension round trips.

Visual review covered the 393px phone layout, scrollable lecture editor, desktop layout, extension home and popup. Low-contrast form labels were corrected. Goal progress and companion states update without a page reload. Detailed monitor/app controls are expandable so the timer stays prominent.

## Native and production acceptance still needed

- Physical Android launcher rendering, draggable overlay touch interactions, Accessibility blocking on current YouTube/Instagram versions, Usage access, Keystore persistence and OEM background/reboot restrictions.
- Physical Windows WebView2 launch, Win32 foreground sampling, startup/tray behavior and native goal-widget rendering.
- Live Gemini API calls with the user's key, selected model access and quota. No paid provider call was performed here.
- Production Firebase pairing and sync after the owner's existing database/auth/rules setup. This task did not deploy backend functions or change production rules.
- Exact original-app behavior: original APK inspection was static. See ORIGINAL-APP-AUDIT-5.md for implemented features and explicit gaps.

`docs/test-results-5.json` contains the check lists. Source includes runnable tests. Native compilation does not certify hardware behavior; no claim of full original-app parity or hundreds of new features is made.
